"""Everything that runs on HotSpot: pinned inputs, compiling a hybrid, running cases.

HotSpot is the reference for observable behaviour. Running a contract's oracle on HotSpot
is evidence, but on its own it does not reach G2: G2 also needs the jvm2lean model to agree
on the same sample (grades.py). Results here are recorded either way.
"""
import os
import random
import struct
import re
import shutil
import subprocess
import tempfile
import time
import urllib.request
import zipfile

from architect import canon, javatext

HERE = os.path.dirname(os.path.abspath(__file__))
HARNESS_SRC = os.path.join(os.path.dirname(HERE), "harness", "src")


class GateError(Exception):
    """A gate could not run (as opposed to: it ran and said no)."""


class InitError(GateError):
    """The harness stopped because a class of the program under test failed to initialize."""


def _run(cmd, cwd=None, timeout=1800):
    r = subprocess.run(cmd, cwd=cwd, capture_output=True, text=True, timeout=timeout)
    return r.returncode, r.stdout + _quiet(r.stderr)


def _quiet(err):
    """stderr without the JVM's "Picked up JAVA_TOOL_OPTIONS ..." banners. They name the
    machine's settings (a proxy port that changes per session), and javap's output is parsed and
    cached: a banner appended to it became part of the last method's listing, so one cache saw
    a method as changed and another did not."""
    return "".join(l for l in err.splitlines(True) if not l.startswith("Picked up "))


_JAVA_VERSION = {}


def java_version():
    """`javac -version`, asked once per process and PATH (it was asked about 30 times a step)."""
    path = os.environ.get("PATH", "")
    if path not in _JAVA_VERSION:
        rc, out = _run(["javac", "-version"])
        _JAVA_VERSION[path] = out.strip().splitlines()[-1] if rc == 0 else None
    return _JAVA_VERSION[path]


# ---------------------------------------------------------------- pinned inputs

def _retry_delay(err, attempt):
    """Seconds to wait before retrying a download: what a rate-limiting server asks for
    (HTTP 429 or 503 with Retry-After, capped at 5 minutes), at least 30 s, doubling, for those;
    1, 2, 4, 8 s for other errors."""
    code = getattr(err, "code", None)
    if code in (429, 503):
        after = (getattr(err, "headers", None) or {}).get("Retry-After", "")
        wait = int(after) if str(after).strip().isdigit() else 30 * 2 ** attempt
        return min(max(wait, 30), 300)
    return 2 ** attempt


def fetch(cache, item):
    """Download a pinned input once; refuse it unless its SHA-256 matches."""
    path = os.path.join(cache, "inputs", item["sha256"][:16], os.path.basename(item["url"]))
    if not os.path.exists(path):
        os.makedirs(os.path.dirname(path), exist_ok=True)
        # a name of its own: two runs that share a cache would write into each other's file
        fd, tmp = tempfile.mkstemp(prefix=os.path.basename(path) + ".part", dir=os.path.dirname(path))
        os.close(fd)
        urls = [item["url"]]
        if item["url"].startswith("https://repo1.maven.org/maven2/"):
            # the same bytes from Maven Central's mirror (repo1 rate-limits some networks); the
            # pin below decides either way
            urls.append(item["url"].replace("https://repo1.maven.org/", "https://maven-central.storage-download.googleapis.com/"))
        for attempt in range(5):
            try:
                req = urllib.request.Request(urls[attempt % len(urls)], headers={"User-Agent": "architect"})
                with urllib.request.urlopen(req, timeout=300) as r, open(tmp, "wb") as f:
                    shutil.copyfileobj(r, f)
                break
            except OSError as e:
                if attempt == 4:
                    os.remove(tmp)
                    raise
                time.sleep(_retry_delay(e, attempt))
        os.replace(tmp, path)
    got = canon.sha256_file(path)
    if got != item["sha256"]:
        raise GateError(f"{item['url']}: sha256 {got} does not match the pin {item['sha256']}")
    return path


def unpack(cache, jar):
    d = os.path.join(cache, "unpacked", canon.sha256_file(jar)[:16])
    if not os.path.isdir(d):
        os.makedirs(os.path.dirname(d), exist_ok=True)
        tmp = tempfile.mkdtemp(prefix=os.path.basename(d) + ".part", dir=os.path.dirname(d))      # never shared: see fetch
        try:
            with zipfile.ZipFile(jar) as z:
                z.extractall(tmp)
            os.rename(tmp, d)
        except OSError:
            if not os.path.isdir(d):        # else another process unpacked it first
                raise
        finally:
            shutil.rmtree(tmp, ignore_errors=True)
    return d


# ---------------------------------------------------------------- compiling

def compile_harness(cache):
    out = os.path.join(cache, "harness")
    srcs = sorted(os.path.join(dp, f) for dp, _, fs in os.walk(HARNESS_SRC) for f in fs if f.endswith(".java"))
    stamp = canon.digest_obj([canon.sha256_file(s) for s in srcs] + [java_version()])
    with canon.building(cache, out):
        if canon.load(os.path.join(out, ".stamp.json"), {}).get("digest") != stamp:
            shutil.rmtree(out, ignore_errors=True)
            os.makedirs(out)
            rc, log = _run(["javac", "-nowarn", "-encoding", "UTF-8", "-d", out] + srcs)
            if rc:
                raise GateError("harness does not compile:\n" + log)
            canon.dump(os.path.join(out, ".stamp.json"), {"digest": stamp})
    return out


def rewrite_methods(source, methods):
    """Replace the bodies of methods given by their exact header line (up to and including the
    opening brace's line). Each header must occur exactly once. Deterministic text surgery."""
    for header, body in sorted(methods.items()):
        n = source.count(header)
        if n != 1:
            raise GateError(f"method header occurs {n} times, need exactly 1: {header}")
        found = javatext.block(source, source.index(header) + len(header))   # braces in literals and comments don't count
        if found is None:
            raise GateError(f"no method body after the header: {header}")
        brace, end = found
        indent = " " * 8
        source = source[:brace + 1] + "\n" + "".join(indent + l + "\n" for l in body.split("\n")) + "    " + source[end:]
    return source


# rewrite_methods lives here and finds a body's end with javatext
REWRITER = canon.digest_obj([canon.sha256_file(f) for f in (__file__, javatext.__file__)])[:12]
_SHA = {}


def _sha_file(p):
    """sha256 of a file, remembered per process by path, size and mtime (compile_hybrid's key
    reads every rewritten source on every call)."""
    st = os.stat(p)
    k = (p, st.st_size, st.st_mtime_ns)
    if k not in _SHA:
        _SHA[k] = canon.sha256_file(p)
    return _SHA[k]


def compile_hybrid(cache, base_jar, sources_dir, plan):
    """Compile the new and rewritten classes of a hybrid.

    plan = {"sources": [abs paths of .java], "rewrites": {"pkg.Class": {header: body}}}
    Returns (classes_dir, {class name: sha256 of its class file}). The directory is keyed by
    the digest of everything that went in, so the same plan is compiled once.
    """
    # the key holds what is compiled: each rewritten class's source file by content (and the
    # rewriter's version), not only the plan, so a cache that outlives a change of the sources
    # or of rewrite_methods never hands back classes compiled from other text
    srcs_of = {cls: os.path.join(sources_dir, cls.replace(".", "/") + ".java") for cls in plan["rewrites"]}
    ins = {"jar": _sha_file(base_jar), "javac": java_version(), "rewriter": REWRITER,
           "sources": sorted([os.path.basename(s), _sha_file(s)] for s in plan["sources"]),
           "rewrites": {c: [_sha_file(srcs_of[c]), m] for c, m in sorted(plan["rewrites"].items())}}
    key = canon.digest_obj(ins)[:20]
    out = os.path.join(cache, "hybrids", key)
    classes = os.path.join(out, "classes")
    with canon.building(cache, classes):
        if not os.path.isdir(classes):
            work = f"{out}.part{os.getpid()}"      # one per process: concurrent builds never share it
            shutil.rmtree(work, ignore_errors=True)
            os.makedirs(os.path.join(work, "classes"))
            srcs = list(plan["sources"])
            for cls, methods in sorted(plan["rewrites"].items()):
                with open(srcs_of[cls], encoding="utf-8") as f:
                    text = rewrite_methods(f.read(), methods)
                dst = os.path.join(work, "src", cls.replace(".", "/") + ".java")
                os.makedirs(os.path.dirname(dst), exist_ok=True)
                with open(dst, "w", encoding="utf-8") as f:
                    f.write(text)
                srcs.append(dst)
            if srcs:
                rc, log = _run(["javac", "-nowarn", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options",
                                "-cp", base_jar, "-d", os.path.join(work, "classes")] + sorted(srcs))
                if rc:
                    shutil.rmtree(work, ignore_errors=True)
                    raise GateError("hybrid does not compile:\n" + log[-4000:])
            try:
                os.replace(work, out)
            except OSError:
                if not os.path.isdir(classes):
                    raise
                shutil.rmtree(work, ignore_errors=True)    # another process finished the same build first
    hashes = {}
    for dp, _, fs in os.walk(classes):
        for f in fs:
            if f.endswith(".class"):
                p = os.path.join(dp, f)
                hashes[os.path.relpath(p, classes)[:-6].replace(os.sep, ".")] = canon.sha256_file(p)
    return classes, dict(sorted(hashes.items()))


def compile_oracles(cache, oracle_srcs, classpath):
    if not oracle_srcs:
        return None
    classpath = [compile_harness(cache)] + list(classpath)
    key = canon.digest_obj([canon.sha256_file(s) for s in oracle_srcs] + classpath)[:20]
    out = os.path.join(cache, "oracles", key)
    with canon.building(cache, out):
        if not os.path.isdir(out):
            work = out + ".part"
            shutil.rmtree(work, ignore_errors=True)
            os.makedirs(work)
            rc, log = _run(["javac", "-nowarn", "-encoding", "UTF-8", "-cp", os.pathsep.join(classpath), "-d", work]
                           + sorted(oracle_srcs))
            if rc:
                shutil.rmtree(work, ignore_errors=True)
                raise GateError("oracle does not compile:\n" + log[-4000:])
            os.replace(work, out)
    return out


def shadowing(odir, dirs):
    """Classes an oracle directory defines that a program directory defines too: placed first
    on the classpath, such an oracle class would replace the program's own, and every check
    would test the oracle's code instead of the program's."""
    if not odir:
        return []
    mine = {os.path.relpath(os.path.join(dp, f), odir) for dp, _, fs in os.walk(odir) for f in fs if f.endswith(".class")}
    return sorted(c[:-6].replace(os.sep, ".") for c in mine if any(d and os.path.exists(os.path.join(d, c)) for d in dirs))


# ---------------------------------------------------------------- invoking members (javap)

_INVOKE = re.compile(r"\b(invoke\w+|getstatic|putstatic|getfield|putfield|new|anewarray|multianewarray|checkcast|instanceof|ldc_w|ldc2_w|ldc)\s+#\d+(?:,\s*\d+)?\s+//\s+(\w+)\s+(\S+)")


_JAVAP_OUT = {}


def _javap(path):
    """`javap -c -p -s` of one class file, kept in memory by the file's content: the same
    class is read at every step of a run, and each javap is a JVM start."""
    key = (canon.sha256_file(path), os.environ.get("PATH", ""))   # without -v the output names no path
    if key not in _JAVAP_OUT:
        rc, out = _run(["javap", "-c", "-p", "-s", path])
        if rc:
            raise GateError(f"javap failed on {path}:\n{out}")
        _JAVAP_OUT[key] = out
    return _JAVAP_OUT[key]


def constructor_types(classes_dir, cls):
    """The classes the public constructors of `cls` take (from javap), so code that may throw
    `cls` can build one: e.g. Commons Math's MathIllegalArgumentException(Localizable, Object...)."""
    path = os.path.join(classes_dir, cls.replace(".", os.sep) + ".class")
    if not os.path.exists(path):
        return set()
    rc, out = _run(["javap", "-public", path])
    if rc:
        raise GateError(f"javap failed on {path}:\n{out}")
    types = set()
    for m in re.finditer(r"public " + re.escape(cls) + r"\(([^)]*)\)", out):
        for t in m.group(1).split(","):
            t = t.strip().replace("...", "").replace("[]", "")
            if "." in t:
                types.add(t)
    return types


def superclass(dirs, cls):
    """The superclass of `cls`, read with javap from the first of `dirs` that has its class
    file; None for a class in none of them (a JDK class) or for java.lang.Object's subclasses."""
    for d in dirs:
        f = os.path.join(d, cls.replace(".", os.sep) + ".class")
        if os.path.exists(f):
            rc, out = _run(["javap", f])
            if rc:
                raise GateError(f"javap failed on {f}:\n{out}")
            m = re.search(r"\bclass\s+[\w.$]+(?:<[^{]*?>)?\s+extends\s+([\w.$]+)", out)
            return m.group(1) if m and m.group(1) != "java.lang.Object" else None
    return None


def is_throwable(classes_dir, cls):
    """Whether `cls` (in the unpacked subject `classes_dir`, or the JDK) extends Throwable,
    read from the class files' superclass chain with javap."""
    seen = set()
    while cls and cls not in seen:
        if cls == "java.lang.Throwable":
            return True
        if cls == "java.lang.Object":
            return False
        seen.add(cls)
        f = os.path.join(classes_dir, cls.replace(".", os.sep) + ".class")
        rc, out = _run(["javap", f if os.path.exists(f) else cls])
        if rc:
            return False
        m = re.search(r"\bclass\s+[\w.$]+(?:<[^{]*?>)?\s+extends\s+([\w.$]+)", out)
        cls = m.group(1) if m else "java.lang.Object"
    return False


def _strip_pool(line):
    """A javap instruction without its constant-pool indices, and without the padding javap
    adds after them to align the comments (it depends on the indices' width)."""
    return re.sub(r"#\d+(,\s*\d+)?\s*", "# ", line).rstrip()


def _listed_name(member, cls):
    """The name a listing keys a member header of `cls` by ('public int a$b(int);' -> 'a$b'):
    the whole name, since a$x and b$x are two methods. A constructor, which javap prints with
    the class's full name, keeps the last part of that name."""
    if "static {}" in member:
        return "<clinit>"
    m = re.search(r"([^\s(]+)\(", member)
    if not m:
        return member
    name = m.group(1)
    return re.split(r"[.$]", name)[-1] if name == cls or "." in name else name


def methods_code(classes_dir, cls):
    """{method 'name(desc)ret': its bytecode listing with constant-pool indices removed}, to
    tell which methods of a rewritten class really changed."""
    out = _javap(os.path.join(classes_dir, cls.replace(".", os.sep) + ".class"))
    code, current, sig_next = {}, None, False
    for line in out.splitlines():
        s = line.strip()
        if sig_next and s.startswith("descriptor:"):
            current = current + s.split(":", 1)[1].strip()
            code[current] = []
            sig_next = False
            continue
        if line.startswith("  ") and not line.startswith("    ") and s.endswith(";"):
            current = _listed_name(s, cls)
            sig_next = True
            continue
        if current in code:
            code[current].append(_strip_pool(s))
    anon = _anon_names(classes_dir, cls)
    return {k: anon("\n".join(_canonical_offsets(v))) for k, v in code.items()}


def _anon_names(classes_dir, cls, depth=0, self_name=None):
    """A function that replaces each reference to an anonymous class of `cls` (Outer$1,
    Outer$2$1, ...) by a digest of that class's own bytecode, nested anonymous classes
    included. javac numbers anonymous classes in source order, so rewriting one method that
    drops or adds one renames those of the methods after it; their code is the same. A method
    that comes to use anonymous-class code that differs still differs, since the digest is of
    the code. String constants (javap's `// String` comments) are left as they are."""
    slash = cls.replace(".", "/")
    pat = re.compile("(" + re.escape(slash) + "|" + re.escape(cls) + r")((?:\$\d+)+)\b")
    memo = {}

    def digest(suffix):
        if suffix not in memo:
            name = slash + suffix
            path = os.path.join(classes_dir, name.replace("/", os.sep) + ".class")
            if name == self_name:
                memo[suffix] = "$SELF"
            elif depth > 6 or not os.path.exists(path):
                memo[suffix] = "$?" + suffix
            else:
                text = "\n".join(_strip_pool(l.strip()) for l in _javap(path).splitlines()
                                  if not l.startswith("Compiled from"))
                text = _anon_names(classes_dir, cls, depth + 1, name)(text)
                memo[suffix] = "$anon:" + canon.digest_obj(text)[:16]
        return memo[suffix]

    def one(line):
        code, sep, rest = line.partition("// String")
        return pat.sub(lambda m: digest(m.group(2)), code) + sep + rest

    def sub(text):
        return "\n".join(one(l) for l in text.split("\n"))
    return sub


_BRANCH = re.compile(r"^(if\w*|goto(_w)?|jsr(_w)?)$")


def _canonical_offsets(lines):
    """A method's listing with byte offsets replaced by instruction numbers and ldc_w read as
    ldc. The same code assembles to other offsets when the constant pool grows past 256
    entries (ldc becomes the wider ldc_w), which a rewrite of another method of the class can
    cause; that is not a change of this method."""
    ins = [re.match(r"^(\d+): (\w+)(.*)$", s) for s in lines]
    index, k, depth = {}, 0, 0
    for s, m in zip(lines, ins):
        if depth:
            depth -= s.startswith("}")
            continue
        if m:
            index[m.group(1)] = str(k)
            k += 1
            depth += m.group(2) in ("tableswitch", "lookupswitch")
    at = lambda o: "@" + index.get(o, "?" + o)
    out, depth = [], 0
    for s, m in zip(lines, ins):
        if depth:
            if s.startswith("}"):
                depth = 0
            else:
                s = re.sub(r"^(\S+): (\d+)$", lambda q: f"{q.group(1)}: {at(q.group(2))}", s)
            out.append(s)
            continue
        if m:
            op, rest = m.group(2), m.group(3)
            if op == "ldc_w":
                op = "ldc"
            if _BRANCH.match(op):
                rest = re.sub(r"(\s+)(\d+)$", lambda q: q.group(1) + at(q.group(2)), rest)
            depth = op in ("tableswitch", "lookupswitch")
            code_, sep, comment = f"{index[m.group(1)]}: {op}{rest}".partition("//")
            s = re.sub(r"\s+", " ", code_) + sep + comment   # the comment holds string constants
        else:
            s = re.sub(r"^(\d+)\s+(\d+)\s+(\d+)(\s)", lambda q: f"{at(q.group(1))} {at(q.group(2))} {at(q.group(3))}{q.group(4)}", s)
        out.append(s)
    return out


# the bootstraps javac emits for lambdas, method references and string concatenation; their
# behaviour is the JDK's and fixed, so the code they run is the handles among their arguments
INDY_BOOTSTRAPS = ("java.lang.invoke.LambdaMetafactory.metafactory", "java.lang.invoke.LambdaMetafactory.altMetafactory",
                   "java.lang.invoke.StringConcatFactory.makeConcatWithConstants",
                   "java.lang.invoke.StringConcatFactory.makeConcat")
_HANDLE_OP = {"invokeStatic": "invokestatic", "invokeVirtual": "invokevirtual", "invokeInterface": "invokeinterface",
              "invokeSpecial": "invokespecial", "newInvokeSpecial": "invokespecial", "getStatic": "getstatic",
              "putStatic": "putstatic", "getField": "getfield", "putField": "putfield"}
_BOOTSTRAPS = {}


def _bootstraps(path):
    """{bootstrap index: (bootstrap method 'owner.name', [(REF kind, owner, member, desc)] of
    its method-handle arguments)} of one class file (javap -v), kept by content."""
    key = canon.sha256_file(path)
    if key not in _BOOTSTRAPS:
        rc, out = _run(["javap", "-v", "-p", path])
        if rc:
            raise GateError(f"javap failed on {path}:\n{out}")
        table, cur = {}, None
        parts = out.split("\nBootstrapMethods:\n", 1)
        for line in (parts[1].splitlines() if len(parts) == 2 else []):
            st = line.strip()
            if line and not line.startswith(" "):
                break
            m = re.match(r"^(\d+): #\d+ REF_\w+ (\S+?):", st)
            if m and line.startswith("  ") and not line.startswith("   "):
                cur = int(m.group(1))
                table[cur] = (m.group(2).replace("/", "."), [])
                continue
            h = re.match(r"^#\d+ REF_(\w+) (\S+?)\.([\w$<>]+):(\S+)$", st)
            if h and cur is not None:
                table[cur][1].append((h.group(1), h.group(2).replace("/", "."), h.group(3), h.group(4)))
        _BOOTSTRAPS[key] = table
    return _BOOTSTRAPS[key]


def references(classes_dir, cls, methods=None, typed=False):
    """What a class's bytecode refers to, as {(method, owner, member)}: invocations, field
    accesses, `new`, casts, instanceof and class constants (ldc). `member` is the method or
    field name ("" for a class reference). With `methods` (names with descriptors,
    'name(desc)ret') only those methods are looked at. With `typed`, each is
    (method, owner, member, op) and a method's member carries its descriptor ('exp(D)D'),
    so one overload can be told from another."""
    path = os.path.join(classes_dir, cls.replace(".", os.sep) + ".class")
    out = _javap(path)
    refs, current, sig_next = set(), None, False
    for line in out.splitlines():
        s = line.strip()
        if sig_next and s.startswith("descriptor:"):
            current = (current or "") + s.split(":", 1)[1].strip()
            sig_next = False
            continue
        if line.startswith("  ") and not line.startswith("    ") and s.endswith(";"):
            current = _listed_name(s, cls)
            sig_next = True
            continue
        m = _INVOKE.search(s)
        if not m or current is None:
            continue
        if methods is not None and current not in methods:
            continue
        op, kind, target = m.groups()
        if kind == "InvokeDynamic":
            # a lambda, method reference or string concatenation: what it calls is in the
            # bootstrap table, so every method handle among the bootstrap's arguments counts as
            # a reference (a leaf cannot call old code through Old::m unseen). The bootstrap
            # itself is the JDK's and fixed; any other bootstrap is reported as <indy> and is
            # not admitted.
            bsm, handles = _bootstraps(path).get(int(target.lstrip("#").split(":", 1)[0]), ("?", []))
            if bsm not in INDY_BOOTSTRAPS:
                refs.add((current, "java.lang.invoke.<indy>", bsm) + (("invokedynamic",) if typed else ()))
                continue
            for ref_kind, h_owner, h_member, h_desc in handles:
                refs.add((current, h_owner, h_member + (h_desc if typed else "")) +
                         ((_HANDLE_OP.get(ref_kind, "invokestatic"),) if typed else ()))
            continue
        if op.startswith("ldc") and kind != "class":
            continue                     # a string or number constant
        member = ""
        if kind == "class":
            owner = target
        else:
            name_part = target.split(":")[0]
            if "." in name_part:
                owner, member = name_part.rsplit(".", 1)
            else:
                owner, member = cls.replace(".", "/"), name_part
            if typed and kind in ("Method", "InterfaceMethod") and ":" in target:
                member = member.strip('"') + target.split(":", 1)[1]
        owner = owner.strip('"')
        member = member.strip('"')
        if owner.startswith("["):
            owner = owner.lstrip("[")
            if not owner.startswith("L"):
                continue
            owner = owner[1:].rstrip(";")
        refs.add((current, owner.replace("/", "."), member) + ((op,) if typed else ()))
    return refs


def jdk_classes(cache, names):
    """Which of these class names the JDK's own loaders define (the runtime image), asked of
    the JVM itself, not guessed from a package prefix."""
    names = sorted(set(names))
    if not names:
        return set()
    harness = compile_harness(cache)
    r = subprocess.run(["java", "-cp", harness, "architect.harness.JdkClasses"], input="\n".join(names) + "\n",
                       capture_output=True, text=True, timeout=300)
    if r.returncode:
        raise GateError("JdkClasses failed:\n" + r.stderr[-2000:])
    return {l.strip() for l in r.stdout.splitlines() if l.strip()}


def compile_alone(cache, base_jar, classpath, sources):
    """Compile only these sources (against the hybrid) and return the class names they
    produce, so a gate can see every class a node really adds, inner classes included."""
    key = canon.digest_obj([canon.sha256_file(s) for s in sorted(sources)] + list(classpath) + [java_version()])[:20]
    out = os.path.join(cache, "alone", key)
    with canon.building(cache, out):
        if not os.path.isdir(out):
            work = out + ".part"
            shutil.rmtree(work, ignore_errors=True)
            os.makedirs(work)
            rc, log = _run(["javac", "-nowarn", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options",
                            "-cp", os.pathsep.join(list(classpath) + [base_jar]), "-d", work] + sorted(sources))
            if rc:
                shutil.rmtree(work, ignore_errors=True)
                raise GateError("does not compile on its own:\n" + log[-4000:])
            os.replace(work, out)
    names = []
    for dp, _, fs in os.walk(out):
        for f in fs:
            if f.endswith(".class"):
                names.append(os.path.relpath(os.path.join(dp, f), out)[:-6].replace(os.sep, "."))
    return sorted(names)


# ---------------------------------------------------------------- cases

def enc_str(s):
    return "S" + "".join(f"{ord(c):04x}" for c in s) if s is not None else "N"


def enc_double(x):
    """D + the raw IEEE bits in hex (as the harness writes doubles): exact, NaN and -0.0 too."""
    return "D" + struct.pack(">d", float(x)).hex()


def dec_value(v):
    if v == "N":
        return None
    if re.fullmatch(r"D[0-9a-f]{1,16}", v):
        return struct.unpack(">d", int(v[1:], 16).to_bytes(8, "big"))[0]
    if re.fullmatch(r"G-?[0-9]+", v):
        return int(v[1:])
    if v.startswith("I") or v.startswith("J"):
        return int(v[1:])
    if v.startswith("S"):
        h = v[1:]
        return "".join(chr(int(h[i:i + 4], 16)) for i in range(0, len(h), 4))
    return v


def _strings(alphabet, max_len, rnd):
    n = rnd.randint(0, max_len)
    return "".join(rnd.choice(alphabet) for _ in range(n))


_DESC = {"int": "I", "long": "J", "double": "D", "boolean": "Z"}


def _desc(kind):
    if isinstance(kind, dict) and "array" in kind:
        return "[" + _desc(kind["array"])
    if kind not in _DESC:
        raise GateError(f"array of {kind}: arrays hold int, long, double, boolean or arrays of these")
    return _DESC[kind]


def _arg(kind, dom, rnd):
    """One argument of a case: kinds int, long, double, boolean, str, str!, {"one_of": [...]}
    bigint (a BigInteger drawn from domain bigints), (encoded values), and {"array": kind, "min_len": a, "max_len": b, "null_rate": r}."""
    if isinstance(kind, dict) and "one_of" in kind:
        return rnd.choice(kind["one_of"])
    if isinstance(kind, dict) and "array" in kind:
        if kind.get("null_rate") and rnd.random() < kind["null_rate"]:
            return "N"
        n = rnd.randint(kind.get("min_len", 0), kind.get("max_len", 8))
        return "V" + _desc(kind["array"]) + "{" + ",".join(_arg(kind["array"], dom, rnd) for _ in range(n)) + "}"
    if kind in ("str", "str!"):
        if kind == "str" and dom.get("null") and rnd.random() < dom.get("null_rate", 0.1):
            return "N"
        return enc_str(_strings(dom["alphabet"], dom["max_len"], rnd))
    if kind == "int":
        return "I" + str(rnd.choice(dom["ints"]))
    if kind == "long":
        return "J" + str(rnd.choice(dom["longs"]))
    if kind == "double":
        return enc_double(rnd.choice(dom["doubles"]))
    if kind == "boolean":
        return "Z" + str(rnd.randint(0, 1))
    if kind == "bigint":
        return "G" + str(rnd.choice(dom["bigints"]))
    raise GateError(f"unknown argument kind {kind}")


# Recorded call scripts that cases name (Y<id>.<j>, Scripts.java, §17.15/§17.17), by content:
# generate() registers the scripts of a spec under ids derived from their steps, and run_cases
# writes the ones its cases name into the harness's scripts file. An id is a digest of the
# steps, so a case names exactly one script content wherever it is run, and cached results stay
# keyed by what ran.
SCRIPTS = {}
_YTOK = re.compile(r"(^|[{,])Y([A-Za-z0-9_-]+)\.")


def script_id(steps):
    return "s" + canon.digest_obj(steps)[:16]


def script_ids(cases):
    """The script ids the cases' arguments name, sorted."""
    return sorted({m.group(2) for c in cases for a in c[2:] if a[:1] in "YV" for m in _YTOK.finditer(a)})


def scripts_file(cache, cases, extra=None):
    """The harness's scripts file for these cases: the registered scripts they name, then the
    lines of `extra` (a scripts file of recorded calls, §17.15); None if neither."""
    named = script_ids(cases)
    have = {x.split("\t", 1)[0] for x in canon.read_lines(extra) if x} if extra else set()
    unknown = [i for i in named if i not in SCRIPTS and i not in have]
    if unknown:
        # a case would fail to build on every version alike and pass unnoticed: never run it so
        raise GateError(f"cases name recorded scripts this process does not have: {unknown[:3]}")
    ids = [i for i in named if i in SCRIPTS]
    if not ids:
        return extra
    lines = [("\t".join([i, str(j)] + list(step))) for i in ids for j, step in enumerate(SCRIPTS[i])]
    if extra:
        lines += [x for x in canon.read_lines(extra) if x]
    text = "".join(x + "\n" for x in lines)
    path = os.path.join(cache, "scripts", canon.digest_obj(text)[:20] + ".tsv")
    with canon.building(cache, path):
        if not os.path.exists(path):
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path + ".part", "w", encoding="utf-8", newline="\n") as f:
                f.write(text)
            os.replace(path + ".part", path)
    return path


def _spec_scripts(spec):
    """{name in the spec: id}: the spec's scripts, registered (module comment above SCRIPTS)."""
    out = {}
    for name, steps in sorted(spec.get("scripts", {}).items()):
        if not re.fullmatch(r"[A-Za-z0-9_-]+", name) or not isinstance(steps, list) or not steps:
            raise GateError(f"script {name!r}: a name of letters, digits, '_' or '-', and a list of steps")
        for st in steps:
            if not isinstance(st, list) or not st or not all(isinstance(x, str) for x in st):
                raise GateError(f"script {name!r}: a step is [entry or '=', argument...]")
            if any(x[:1] in "YV" and _YTOK.search(x) for x in st[1:]):
                raise GateError(f"script {name!r}: a step names another script (use R<j> for this script's steps)")
        steps = [list(st) for st in steps]
        out[name] = script_id(steps)
        SCRIPTS[out[name]] = steps
    return out


def generate(spec, seed):
    """Cases from a spec (see examples/*/harvest/cases.json). A pure function of (spec, seed).
    A spec's `scripts` ({name: [[entry or "=", arg...], ...]}) are recorded call scripts its
    literal cases name as Y<name>.<j>; the cases name them by content (script_id)."""
    rnd = random.Random(f"{seed}:{canon.digest_obj(spec)}")
    dom = spec["domain"]
    cases = []
    ids = _spec_scripts(spec)

    def lit_arg(x):
        if x[:1] == "d":           # a literal double may be written d<decimal> (d0.1, dNaN, d-0.0, dInfinity)
            return enc_double(x[1:])
        if x[:1] in "YV":         # a script reference, also as an array element
            def sub(m):
                if m.group(2) not in ids:
                    raise GateError(f"a case names script {m.group(2)!r}, which the spec does not have")
                return m.group(1) + "Y" + ids[m.group(2)] + "."
            return _YTOK.sub(sub, x)
        return x
    for lit in spec.get("literal", []):
        cases.append([lit["sig"]] + [lit_arg(x) for x in lit["args"]])
    for e in spec["entries"]:
        recvs = e.get("receivers", [None])
        for i in range(spec["samples_per_entry"]):
            row = [e["sig"]]
            r = recvs[i % len(recvs)]
            if r is not None:
                row.append(r)
            for kind in e["args"]:
                row.append(_arg(kind, dom, rnd))
            cases.append(row)
    return [[f"c{i}"] + row for i, row in enumerate(cases)]


def run_cases(cache, classpath, cases, oracle_class=None, tag="run", observers=(), scripts=None):
    """Run cases on HotSpot; returns {case id: (outcome, value, identity, verdict)}. A returned
    object of a type with `observers` (no-argument methods, owner.name(descriptor)) is
    encoded through them, so versions with different internals compare (DESIGN.md §5.6).
    `scripts`: the file of recorded call scripts that Y arguments name (Scripts.java, §17.15)."""
    harness = compile_harness(cache)
    stamp = canon.load(os.path.join(harness, ".stamp.json"))["digest"]
    observers = [o for o in observers if "()" in o]      # in the boundary's order
    scripts = scripts_file(cache, cases, scripts)
    key = canon.digest_obj([stamp, classpath, cases, oracle_class] + ([observers] if observers else [])
                           + ([canon.sha256_file(scripts)] if scripts else []))[:20]
    d = os.path.join(cache, "runs", f"{tag}-{key}")
    os.makedirs(d, exist_ok=True)
    cf, of = os.path.join(d, "cases.tsv"), os.path.join(d, "out.tsv")
    with canon.building(cache, of):
        if not os.path.exists(of):
            with open(cf, "w", encoding="utf-8") as f:
                for c in cases:
                    f.write("\t".join(c) + "\n")
            cp = os.pathsep.join([harness] + classpath)
            obs = []
            if observers:
                obf = os.path.join(d, "observers.txt")
                with open(obf, "w", encoding="utf-8") as f:
                    f.write("\n".join(observers) + "\n")
                obs = [f"-Darchitect.observers={obf}"]
            if scripts:
                obs.append(f"-Darchitect.scripts={scripts}")
            rc, log = _run(["java", "-Xss8m", "-XX:-OmitStackTraceInFastThrow"] + obs + ["-cp", cp, "architect.harness.Main",
                            cf, of + ".part", oracle_class or "-"])
            if rc not in (0, 3):
                init = re.search(r'^Exception in thread "main" java\.lang\.ExceptionInInitializerError\b', log, re.M)
                raise (InitError if init else GateError)("harness failed:\n" + log[-4000:])
            os.replace(of + ".part", of)
    res = {}
    for line in canon.read_lines(of):
        f = line.rstrip("\n").split("\t")
        res[f[0]] = tuple(f[1:5])
    for c in cases:       # after a call that did not terminate, the rest were not run
        res.setdefault(c[0], ("-", "-", "-", "FAIL:not run (an earlier case did not terminate)"))
    return res


def run_mutant(cache, classpath, cases, *args, **kw):
    """run_cases on a mutant of a program that runs these cases itself. A mutant whose class no
    longer initializes stops the harness: then every case fails, which is what the mutant did.
    Any other harness failure still raises."""
    try:
        return run_cases(cache, classpath, cases, *args, **kw)
    except InitError:
        return {c[0]: ("-", "-", "-", "FAIL:a class of the mutant does not initialize") for c in cases}


def summarize(cases, results, seed, generator):
    """Counts of an oracle run, and up to five failures as counterexamples."""
    fails, ok, pre, free = [], 0, 0, 0
    by_id = {c[0]: c for c in cases}
    for cid, (outcome, value, ident, verdict) in sorted(results.items(), key=lambda kv: int(kv[0][1:])):
        if verdict == "ok":
            ok += 1
        elif verdict == "free":
            free += 1
        elif verdict == "pre":
            pre += 1
        elif verdict.startswith("FAIL"):
            c = by_id[cid]
            fails.append({"entry": c[1], "args": [str(dec_value(a)) if a[0] in "SNIJ" else a for a in c[2:]],
                          "outcome": outcome, "value": str(dec_value(value)), "identity": ident, "reason": verdict[5:]})
    sample = {"generator": generator, "seed": seed, "cases": len(cases), "satisfied_pre": ok + free + len(fails)}
    # what a sample pins: admitted cases whose outcome the contract decides. A free case is
    # admitted but decides nothing, and is not compared with the original either, so a
    # contract whose admitted cases are all free checks nothing at all (vacuous, §7.2)
    return {"status": "refuted" if fails else "pass", "sample": sample, "ok": ok, "free": free, "vacuous": pre,
            "counterexamples": fails[:5], "failures": len(fails)}


def pinned(summary):
    """Admitted cases whose outcome the contract decides (ok or failed, not free)."""
    return summary["ok"] + summary["failures"]


def free(original, now):
    """Whether the case's outcome is left open by the contract: the oracle says so on the
    original and on the new version. Free on one side only is itself a difference."""
    return all(r is not None and len(r) > 3 and r[3] == "free" for r in (original, now))


def compare(cases, a, b, observable_messages=False):
    """Compare two program versions case by case, through observers only: outcome, returned
    value by content, identity relation to the arguments, exception class. Exception messages
    and stack traces are not compared (unobservable by default, DESIGN.md §9.4), and neither is
    a case whose outcome the roots leave open (verdict "free", §7.2)."""
    diffs, unencodable = [], sorted({v[1] for v in list(a.values()) + list(b.values()) if v[1].startswith("?")})
    by_id = {c[0]: c for c in cases}
    skipped = 0
    for cid in sorted(a, key=lambda k: int(k[1:])):
        if free(a[cid], b.get(cid)):        # a is the original
            skipped += 1
            continue
        x, y = a[cid][:3], b.get(cid, ("?", "?", "?"))[:3]
        if x != y:
            c = by_id[cid]
            diffs.append({"entry": c[1], "args": [str(dec_value(v)) if v[0] in "SNIJ" else v for v in c[2:]],
                          "before": [str(dec_value(x[1])), x[0], x[2]], "after": [str(dec_value(y[1])), y[0], y[2]]})
    return {"status": "differ" if diffs else "same", "cases": len(a), "free": skipped, "differences": len(diffs),
            "examples": diffs[:5], "unencodable": unencodable}


# ---------------------------------------------------------------- tracing (§14.2)

TRACE_TIMEOUT_S = 600      # under the debugger the call runs interpreted and stops at every event

def trace(cache, classpath, case, targets, oracle_class=None):
    """The calls one case makes at the targets (Trace.java), as a list of
    {index, parent, node, role, entry, args}. Pure function of its inputs, cached."""
    harness = compile_harness(cache)
    stamp = canon.load(os.path.join(harness, ".stamp.json"))["digest"]
    key = canon.digest_obj([stamp, classpath, case, targets, oracle_class])[:20]
    d = os.path.join(cache, "traces", key)
    os.makedirs(d, exist_ok=True)
    of = os.path.join(d, "calls.tsv")
    with canon.building(cache, of):
        if not os.path.exists(of):
            cf, tf = os.path.join(d, "case.tsv"), os.path.join(d, "targets.tsv")
            with open(cf, "w", encoding="utf-8") as f:
                f.write("\t".join(case) + "\n")
            with open(tf, "w", encoding="utf-8") as f:
                for t in targets:
                    f.write("\t".join(t) + "\n")
            cp = os.pathsep.join([harness] + list(classpath))
            try:
                sf = scripts_file(cache, [case])
                rc, log = _run(["java"] + ([f"-Darchitect.scripts={sf}"] if sf else []) + ["-cp", harness, "architect.harness.Trace", cf, tf, of + ".part", cp]
                               + ([oracle_class] if oracle_class else []), timeout=TRACE_TIMEOUT_S + 60)
            except subprocess.TimeoutExpired:
                raise GateError(f"the traced call did not finish within {TRACE_TIMEOUT_S} s")
            if rc:
                raise GateError("tracer failed:\n" + log[-4000:])
            ran = canon.read_text(of + ".part.run").split("\t") if os.path.exists(of + ".part.run") else []
            if len(ran) < 2 or ran[1] == "D":       # a trace is kept only if the call ran to its end
                raise GateError("the traced call did not run to its end (" +
                                ("it did not terminate" if len(ran) >= 2 else "the harness stopped on it") + ")")
            os.replace(of + ".part", of)
    calls = []
    for line in canon.read_lines(of):
        f = line.split("\t")
        calls.append({"index": int(f[0]), "parent": int(f[1]), "node": f[2], "role": f[3], "entry": f[4], "args": f[5:]})
    return calls
