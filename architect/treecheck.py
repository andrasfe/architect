"""More checks of a finished tree against the original (DESIGN.md §17.11), used by check-tree.

  * suite: the original's own test suite, compiled against the tree alone and against the
    original jar, run with the framework jars the target pins (`test_libs`). Every test that
    passes on the original must pass on the tree, unless the target's `tests` names it with a
    reason. A test that no longer compiles against the tree counts as failing; only the test
    methods javac rejects are left out, the rest of their class still runs (§17.21).
  * differential: the root cases, perturbed (strings swapped for other strings the cases and
    the original's constants use, or cut, extended, prefixed with "-"; integers moved by one,
    to 0 or -1; booleans flipped; string array elements the same way), `differential_seeds`
    rounds with seeds from the run's. Each variant runs on the original and on the tree with
    the root oracles. A variant whose outcome the roots leave open (free) or that is outside
    their domain on the original (pre) is reported but does not fail; any other difference
    does. Only cases on entries that can reach code the tree changed are perturbed.

Both are deterministic: the same run, tree and target give the same variants and verdicts.
"""
import collections
import os
import random
import re
import shutil
import subprocess

from architect import architecture, canon, concerns, hotspot

VERSION = "treecheck-1"   # also seeds the perturbations: changing it redraws every variant
RUNNER = os.path.join(os.path.dirname(os.path.abspath(__file__)), "suite", "SuiteRunner.java")


# ---------------------------------------------------------------- the original's suite

def _javac(cp, out, srcs):
    os.makedirs(out, exist_ok=True)
    return subprocess.run(["javac", "-J-Duser.language=en", "-Xmaxerrs", "1000000", "-nowarn", "-g", "-encoding", "UTF-8",
                           "--release", "8", "-Xlint:-options",
                           "-cp", os.pathsep.join(cp), "-d", out] + srcs, capture_output=True, text=True)


def _members_tool(cache):
    """architect/suite/Members.java compiled (the methods that hold given lines of a file)."""
    tool = os.path.join(os.path.dirname(os.path.abspath(__file__)), "suite", "Members.java")
    d = os.path.join(cache, "members-tool", canon.digest_obj([canon.sha256_file(tool), hotspot.java_version()])[:16])
    if not os.path.exists(os.path.join(d, "Members.class")):
        tmp = f"{d}.part{os.getpid()}"
        os.makedirs(tmp, exist_ok=True)
        r = subprocess.run(["javac", "-nowarn", "-d", tmp, tool], capture_output=True, text=True)
        if r.returncode:
            raise hotspot.GateError("Members.java does not compile:\n" + (r.stdout + r.stderr)[-2000:])
        try:
            os.replace(tmp, d)
        except OSError:
            if not os.path.exists(os.path.join(d, "Members.class")):
                raise
    return d


def _prune(cache, path, lines):
    """Blank out the test methods of the file at `path` that hold any of `lines` (line breaks
    kept, so javac's line numbers stay right). Returns their names, or [] when an error is
    outside every method or inside one that is not a test (a setUp, a helper, an override the
    tests rely on): then the whole file is left out, as before."""
    r = subprocess.run(["java", "-cp", _members_tool(cache), "Members", path] + [str(x) for x in sorted(lines)],
                       capture_output=True, text=True)
    rows = [ln.split("\t") for ln in r.stdout.splitlines() if ln.count("\t") == 3]
    if r.returncode or not rows or any(x[3] != "test" for x in rows):
        return []
    with open(path, encoding="utf-8") as f:
        text = f.read()
    # javac's offsets count UTF-16 units; Python's count code points
    at, u = [], 0
    for i, ch in enumerate(text):
        at.append(u)
        u += 2 if ord(ch) > 0xFFFF else 1
    index = {v: i for i, v in enumerate(at)}
    index[u] = len(text)
    spans = []
    for name, a, b, _ in rows:
        if int(a) not in index or int(b) not in index:
            return []
        spans.append((name, index[int(a)], index[int(b)]))
    covered = set()
    for _, a, b in spans:
        covered |= set(range(a, b))
    for ln in lines:            # every error line must lie inside a blanked test
        start = sum(len(x) + 1 for x in text.split("\n")[:ln - 1])
        if not any(a <= start + k < b for _, a, b in spans for k in range(len(text.split("\n")[ln - 1]) + 1)):
            return []
    for _, a, b in sorted(spans, key=lambda x: -x[1]):
        text = text[:a] + re.sub(r"[^\n]", " ", text[a:b]) + text[b:]
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)
    return sorted({n for n, _, _ in spans})


def _compile_tests(tests_dir, cp, out, pruned=None, cache=None):
    """Compile every test source; files javac rejects are left out and named. Returns
    (classes dir, [files that do not compile]). With `pruned` (a dict) and `cache`, a file
    whose errors all lie inside test methods keeps its other methods: those methods are left
    out instead of the whole file (DESIGN.md §17.21) and named in `pruned` (file: [methods])."""
    orig = sorted(os.path.join(dp, f) for dp, _, fs in os.walk(tests_dir) for f in fs if f.endswith(".java"))
    # as UTF-8: a source in another encoding (Commons Codec's tests are ISO-8859-1) reads as
    # canon.read_text reads it, rather than failing to compile and silently dropping its tests
    utf = out.rstrip("/\\") + "-src"
    shutil.rmtree(utf, ignore_errors=True)
    srcs, back = [], {}
    for f in orig:
        g = os.path.join(utf, os.path.relpath(f, tests_dir))
        os.makedirs(os.path.dirname(g), exist_ok=True)
        with open(g, "w", encoding="utf-8", newline="\n") as h:
            h.write(canon.read_text(f))
        srcs.append(g)
        back[g] = f
    bad = set()
    for _ in range(40):
        shutil.rmtree(out, ignore_errors=True)
        if not [s for s in srcs if s not in bad]:
            os.makedirs(out)
            return out, sorted(os.path.relpath(back[b], tests_dir).replace(os.sep, "/") for b in bad)
        r = _javac(cp, out, [s for s in srcs if s not in bad])
        if r.returncode == 0:
            return out, sorted(os.path.relpath(back[b], tests_dir).replace(os.sep, "/") for b in bad)
        errs = re.findall(r"^(/[^:\n]+\.java):(\d+): error", r.stdout + r.stderr, re.M)
        hit = {m for m, _ in errs if m in srcs}
        if not hit - bad:
            raise hotspot.GateError("the original's tests do not compile:\n" + (r.stdout + r.stderr)[-3000:])
        for m in sorted(hit - bad):
            names = _prune(cache, m, {int(n) for f, n in errs if f == m}) if pruned is not None and cache else []
            if names:
                rel = os.path.relpath(back[m], tests_dir).replace(os.sep, "/")
                pruned[rel] = sorted(set(pruned.get(rel, [])) | set(names))
            else:
                bad.add(m)
    raise hotspot.GateError("the original's tests do not compile after leaving out 40 rounds of files")


def _runner(cache, libs):
    key = canon.digest_obj([VERSION, canon.sha256_file(RUNNER), [canon.sha256_file(x) for x in libs],
                            hotspot.java_version()])[:16]
    d = os.path.join(cache, "suite-runner", key)
    if not os.path.exists(os.path.join(d, "SuiteRunner.class")):
        r = _javac(libs, d, [RUNNER])
        if r.returncode:
            raise hotspot.GateError("the suite runner does not compile against test_libs (JUnit 4 is needed):\n"
                                    + (r.stdout + r.stderr)[-2000:])
    return d


def _test_classes(classes_dir, tests_dir):
    acc = _access(classes_dir)
    out = []
    for c, fl in sorted(acc.items()):
        if "$" in c or not fl & 0x0001 or fl & 0x0600:      # public, not abstract or an interface
            continue
        if re.search(r"(Test|Tests|TestCase)$", c.rsplit(".", 1)[-1]):
            from architect import classfile
            info = classfile.read(os.path.join(classes_dir, *c.split(".")) + ".class")
            if info["super"] == "java.lang.Object" and \
                    any(n == "suite" and d.startswith("()") and f & 0x0008 for n, d, f in info["methods"]) and \
                    not any(n.startswith("test") for n, _, _ in info["methods"]):
                continue        # a JUnit 3 suite that only gathers other test classes (AllTests)
            out.append(c)
    return out


def _access(classes_dir):
    import struct
    res = {}
    for dp, _, fs in os.walk(classes_dir):
        for f in fs:
            if not f.endswith(".class"):
                continue
            p = os.path.join(dp, f)
            with open(p, "rb") as h:
                b = h.read()
            # walk the constant pool to the access flags
            i, n = 10, struct.unpack(">H", b[8:10])[0]
            k = 1
            while k < n:
                tag = b[i]
                if tag == 1:
                    i += 3 + struct.unpack(">H", b[i + 1:i + 3])[0]
                elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
                    i += 5
                elif tag in (5, 6):
                    i += 9
                    k += 1
                elif tag in (7, 8, 16, 19, 20):
                    i += 3
                elif tag == 15:
                    i += 4
                else:
                    raise hotspot.GateError(f"{p}: unknown constant pool tag {tag}")
                k += 1
            res[os.path.relpath(p, classes_dir)[:-6].replace(os.sep, ".")] = struct.unpack(">H", b[i:i + 2])[0]
    return res


def _run_suite(cache, cp, classes, work):
    lst = os.path.join(work, "classes.txt")
    with open(lst, "w") as f:
        f.write("\n".join(classes) + "\n")
    out = os.path.join(work, "results.tsv")
    try:
        r = subprocess.run(["java", "-cp", os.pathsep.join(cp), "SuiteRunner", lst, out], capture_output=True, text=True,
                           timeout=3600)
        rc, log = r.returncode, (r.stdout + r.stderr)[-2000:]
    except subprocess.TimeoutExpired:
        rc, log = "timeout", "the suite did not finish within an hour"
    res = {}
    if os.path.exists(out):
        for line in canon.read_text(out).splitlines():
            v, c, m, x = (line.split("\t") + ["-"] * 4)[:4]
            res[f"{c}#{m}"] = v if v != "FAIL" else f"FAIL:{x}"
    seen = {k.split("#")[0] for k in res}
    return res, rc, log, sorted(set(classes) - seen)


def suite(run, ins, tree_classes, t, work):
    """The original's suite on the original and on the tree (module doc)."""
    import fnmatch
    if not ins.get("tests"):
        return {"status": "none", "why": "the run has no test_sources input"}
    if not t.get("test_libs"):
        return {"status": "not-run", "why": "the target names no test_libs (the original's test framework jars)"}
    libs = [hotspot.fetch(run.cache, x) for x in t["test_libs"]]
    runner = _runner(run.cache, libs)
    o_cls, o_uncompiled = _compile_tests(ins["tests"], [ins["jar"]] + libs, os.path.join(work, "tests-orig"))
    pruned = {}
    n_cls, uncompiled = _compile_tests(ins["tests"], [tree_classes] + libs, os.path.join(work, "tests-tree"),
                                       pruned, run.cache)
    names = _test_classes(o_cls, ins["tests"])
    orig, o_rc, o_log, o_silent = _run_suite(run.cache, [runner, o_cls, ins["tests"], ins["jar"]] + libs, names, os.path.join(work, "tests-orig"))
    now, n_rc, n_log, _ = _run_suite(run.cache, [runner, n_cls, ins["tests"], tree_classes] + libs,
                     [c for c in names if os.path.exists(os.path.join(n_cls, c.replace(".", os.sep) + ".class"))],
                     os.path.join(work, "tests-tree"))
    excused = t.get("tests", {})

    def ok_excused(test):
        return any(fnmatch.fnmatchcase(test, p) or fnmatch.fnmatchcase(test.split("#")[0], p) for p in excused)
    passing = sorted(k for k, v in orig.items() if v == "PASS")
    broken = sorted(k for k in passing if now.get(k) != "PASS" and not ok_excused(k))
    excused_hits = sorted(k for k in passing if now.get(k) != "PASS" and ok_excused(k))
    problems = []
    if o_rc != 0 or not orig and names:
        problems.append(f"the suite did not run through on the original (exit {o_rc}): {o_log[-500:]}")
    if n_rc != 0:
        problems.append(f"the suite did not run through on the tree (exit {n_rc}): {n_log[-500:]}")
    if o_silent:
        problems.append(f"test classes with no result on the original: {o_silent[:5]}")
    return {"status": "fail" if broken or problems else "pass", "problems": problems, "classes": len(names),
            "uncompiled_on_original": o_uncompiled, "tests": len(orig), "passing_on_original": len(passing),
            "failing_on_original": sorted(k for k, v in orig.items() if v.startswith("FAIL")),
            "broken": [{"test": k, "now": now.get(k, "not run")} for k in broken],
            "excused": excused_hits, "uncompiled": uncompiled,
            # test methods that no longer compile against the tree, left out one by one: they
            # count as broken above (not run), the rest of their class still runs
            "uncompiled_methods": pruned,
            "passing_on_tree": sum(1 for k in passing if now.get(k) == "PASS")}


# ---------------------------------------------------------------- differential

def _split_top(s):
    out, depth, cur = [], 0, ""
    for ch in s:
        if ch == "," and depth == 0:
            out.append(cur)
            cur = ""
            continue
        depth += ch == "{"
        depth -= ch == "}"
        cur += ch
    if cur:
        out.append(cur)
    return out


def _perturb(v, pool, rnd):
    """One argument changed, or None when it is of a kind not perturbed (objects, doubles)."""
    if v.startswith("S") or v == "N":
        s = hotspot.dec_value(v) if v != "N" else None
        choice = rnd.randrange(6)
        if choice == 0 or s is None:
            return rnd.choice(pool) if pool else hotspot.enc_str("")
        if choice == 1:
            return hotspot.enc_str(s[1:])
        if choice == 2:
            return hotspot.enc_str(s + (rnd.choice(s) if s else "a"))
        if choice == 3:
            return hotspot.enc_str("-" + s)
        if choice == 4:
            return hotspot.enc_str("")
        return "N"
    if v[:1] in "IJ" and re.fullmatch(r"[IJ]-?\d+", v):
        x = int(v[1:])
        return v[0] + str(rnd.choice([x + 1, x - 1, 0, -1]))
    if re.fullmatch(r"Z[01]", v):
        return "Z" + ("0" if v == "Z1" else "1")
    m = re.fullmatch(r"V(\[*Ljava/lang/String;)\{(.*)\}", v)
    if m:
        items = _split_top(m.group(2)) if m.group(2) else []
        k = rnd.randrange(3)
        if k == 0 and items:
            i = rnd.randrange(len(items))
            items[i] = _perturb(items[i], pool, rnd) or items[i]
        elif k == 1 and items:
            del items[rnd.randrange(len(items))]
        else:
            items.insert(rnd.randrange(len(items) + 1), rnd.choice(pool) if pool else hotspot.enc_str("-"))
        return "V" + m.group(1) + "{" + ",".join(items) + "}"
    return None


def show(v):
    """An encoded argument as a person reads it: strings quoted, string arrays as lists."""
    m = re.fullmatch(r"V\[*Ljava/lang/String;\{(.*)\}", v)
    if m:
        return "[" + ", ".join(show(x) for x in (_split_top(m.group(1)) if m.group(1) else [])) + "]"
    if v == "N":
        return "null"
    if re.fullmatch(r"S(?:[0-9a-f]{4})*", v):
        return '"' + hotspot.dec_value(v) + '"'
    if re.fullmatch(r"[IJ]-?\d+", v):
        return v[1:]
    return v


def _string_pool(cases, sources):
    """Strings the root cases pass, and the string literals of the original's sources."""
    from architect import assemble
    pool = set()
    for c in cases:
        for v in c[2:]:
            if re.fullmatch(r"S(?:[0-9a-f]{4})*", v):
                pool.add(v)
            for inner in re.findall(r"(?<![0-9a-fA-Z])S(?:[0-9a-f]{4})+", v):
                pool.add(inner)
    for dp, _, fs in os.walk(sources):
        for f in sorted(fs):
            if f.endswith(".java"):
                text = canon.read_text(os.path.join(dp, f))
                for m in re.finditer(r'"((?:[^"\\\n]|\\.)*)"', text):
                    lit = m.group(1)
                    if len(lit) <= 40 and "\\" not in lit:
                        pool.add(hotspot.enc_str(lit))
    return sorted(pool)


def changed_entries(run, ins, tree_classes, entries):
    """Entries whose closure on the original runs a method that the tree changed or removed:
    its bytecode listing (constants, slots and owners included) compared with the original
    recompiled by this javac."""
    from architect import machine
    o = concerns.index(run.cache, ins["classes"])
    base = machine.recompiled(run, ins)(sorted({architecture.top(c) for c in o}))
    n = concerns.index(run.cache, tree_classes)
    changed = set()
    for c, v in o.items():
        if not os.path.exists(os.path.join(base, c.replace(".", os.sep) + ".class")):
            changed |= {f"{c}.{sig}" for sig in v["methods"]}
            continue
        bc = architecture._code(run.cache, base, c)
        nc = architecture._code(run.cache, tree_classes, c) if c in n else {}
        for sig in v["methods"]:
            if sig not in nc or bc.get(sig) != nc[sig]:
                changed.add(f"{c}.{sig}")
    subs, memo = architecture._subtypes(o), {}
    return {e for e in entries if concerns.split_mid(e)[0] in o and
            architecture.closure(o, subs, [e], memo) & changed}


NOT_RUN = "FAIL:not run (an earlier case did not terminate)"
HANG = "FAIL:did not terminate"


def _run_all(cache, cp, cases, ocls, tag, obs, restarts=50, scripts=None):
    """run_cases, run again from the case after one that did not terminate (the harness stops
    there), up to `restarts` times; what is still not run keeps its "not run" verdict."""
    res = dict(hotspot.run_cases(cache, cp, cases, ocls, tag, obs, scripts))
    for _ in range(restarts):
        rest = [c for c in cases if res[c[0]][3:4] == (NOT_RUN,)]
        if not rest:
            break
        res.update(hotspot.run_cases(cache, cp, rest, ocls, tag, obs, scripts))
    return res


def differential(run, ins, odir, tree_classes, groups, seeds, obs, reach=None, tree_cp=None, tag="diff"):
    """Perturbed root cases on the original and the tree (module doc). `reach`: the entries to
    perturb (default: those reaching code the tree changed); `tree_cp`: the classpath of the
    version compared (default: the tree's classes alone)."""
    if not seeds:
        return {"status": "skipped", "variants": 0}
    allc = [c for _, cs, _ in groups for c in cs]
    if reach is None:
        reach = changed_entries(run, ins, tree_classes, sorted({c[1] for c in allc}))
    pool = _string_pool(allc, ins["sources"])
    totals = {"variants": 0, "free": 0, "outside": 0, "differences": 0, "hangs": 0, "not_run": 0}
    examples, outside = [], []
    for k in range(1, seeds + 1):
        for gi, (ocls, cs, name) in enumerate(groups):
            rnd = random.Random(f"{run.config['seed']}:{VERSION}:{k}:{name}")
            seen, var = set(), []
            for c in cs:
                if c[1] not in reach:
                    continue
                args = list(c[2:])
                idx = [i for i, v in enumerate(args) if _perturb(v, pool, random.Random(0)) is not None]
                if not idx:
                    continue
                i = rnd.choice(idx)
                args[i] = _perturb(args[i], pool, rnd)
                key = (c[1], tuple(args))
                if key in seen:
                    continue
                seen.add(key)
                var.append([f"c{len(var)}", c[1]] + args)
            if not var:
                continue
            a = _run_all(run.cache, [odir, ins["jar"]], var, ocls, "diff", obs)
            b = _run_all(run.cache, [odir] + (tree_cp or [tree_classes]), var, ocls, tag, obs)
            totals["variants"] += len(var)
            for c in var:
                x, y = a.get(c[0]), b.get(c[0])
                vx, vy = (x[3] if len(x) > 3 else ""), (y[3] if len(y) > 3 else "")
                if NOT_RUN in (vx, vy):
                    totals["not_run"] += 1
                    continue
                if vx.startswith(HANG) and vy.startswith(HANG):
                    totals["hangs"] += 1          # both versions loop: the same behaviour
                    continue
                if hotspot.free(x, y):
                    totals["free"] += 1
                    continue
                if x[:3] == y[:3]:
                    continue
                d = {"entry": c[1], "args": [show(v) for v in c[2:]],
                     "original": [str(hotspot.dec_value(x[1])), x[0], x[2]], "tree": [str(hotspot.dec_value(y[1])), y[0], y[2]]}
                if vx == "pre":
                    totals["outside"] += 1
                    if len(outside) < 5:
                        outside.append(d)
                else:
                    totals["differences"] += 1
                    if len(examples) < 10:
                        examples.append(d)
    return dict(totals, status="fail" if totals["differences"] or totals["not_run"] else "pass", seeds=seeds,
                entries_reaching_changes=len(reach), examples=examples, outside_examples=outside)


# ---------------------------------------------------------------- negative control

def changed_methods(run, ins, tree_classes):
    """Methods of the tree that are new or whose bytecode differs from the original
    recompiled by this javac (the code the tree's checks have to vouch for)."""
    from architect import machine
    n = concerns.index(run.cache, tree_classes)
    o = concerns.index(run.cache, ins["classes"])
    base = machine.recompiled(run, ins)(sorted({architecture.top(c) for c in o}))
    out = set()
    for c, v in n.items():
        if c not in o or not os.path.exists(os.path.join(base, c.replace(".", os.sep) + ".class")):
            out |= {f"{c}.{sig}" for sig in v["methods"]}
            continue
        bc = architecture._code(run.cache, base, c)
        nc = architecture._code(run.cache, tree_classes, c)
        out |= {f"{c}.{sig}" for sig in v["methods"] if bc.get(sig) != nc.get(sig)}
    return out


def _tree_digest(d):
    return canon.digest_obj(sorted([os.path.relpath(os.path.join(dp, f), d), canon.sha256_file(os.path.join(dp, f))]
                                   for dp, _, fs in os.walk(d) for f in fs))


def _mutant(run, rel, text, off, a, b, tdig, tree_classes):
    """The tree with token a at offset off of file rel swapped for b, compiled against the
    tree's classes: the mutant's class directory, or None when it does not compile. Cached."""
    mtext = text[:off] + b + text[off + len(a):]
    key = canon.digest_obj([VERSION, "neg", rel, mtext, hotspot.java_version(), tdig])[:20]
    mdir = os.path.join(run.cache, "negative-control", key)
    if not os.path.isdir(mdir):
        tmp = f"{mdir}.part{os.getpid()}"
        shutil.rmtree(tmp, ignore_errors=True)
        s = os.path.join(tmp, "src", rel)
        os.makedirs(os.path.dirname(s))
        with open(s, "w", encoding="utf-8", newline="\n") as f:
            f.write(mtext)
        r = _javac([tree_classes], os.path.join(tmp, "classes"), [s])
        if r.returncode:
            os.makedirs(os.path.join(tmp, "stillborn"))
        try:
            os.replace(tmp, mdir)
        except OSError:
            shutil.rmtree(tmp, ignore_errors=True)
    return None if os.path.isdir(os.path.join(mdir, "stillborn")) else os.path.join(mdir, "classes")


def negative_control(run, ins, odir, tree_dir, tree_classes, groups, tree_now, tree_failing, seeds, obs, n=3):
    """Plant bugs in the tree's own new or changed code and check that the tree's checks catch
    them (§17.13): a self-test of check-tree, since a check that cannot fail proves nothing.
    Sites are operators on source lines of the changed or new methods that root entries reach
    (adequacy.sites), drawn with the run's seed; changed methods no root reaches cannot be
    vouched for by these checks and are counted (`unreached`) instead; each mutant is the tree
    with that one token swapped. It is caught when a root fails that passes on the tree
    (`tree_failing` aside), or a root case's outcome differs from the tree's own (`tree_now`),
    or else when a perturbed case (`seeds` rounds) differs from the original. Outcomes outside
    the roots' domain never count. Fails when no viable mutant is caught, or none of the
    sites compiles, or the tree changed code and no root reaches any of it; the uncaught ones
    are listed (an equivalent mutant can survive, so one survivor alone is not a failure).
    Skipped only when the tree changed no method."""
    from architect import adequacy, assemble, machine
    if n <= 0:
        return {"status": "skipped", "planted": 0}
    src = os.path.join(tree_dir, assemble.SRC)
    ix = concerns.index(run.cache, tree_classes)
    subs, memo = architecture._subtypes(ix), {}
    changed = changed_methods(run, ins, tree_classes)
    entries = sorted({c[1] for _, cs, _ in groups for c in cs})
    by_method = {}
    for e in entries:
        if concerns.split_mid(e)[0] in ix:
            for x in architecture.closure(ix, subs, [e], memo) & changed:
                by_method.setdefault(x, set()).add(e)
    lines, ranges = {}, {}
    for mid in sorted(by_method):
        c, sig = concerns.split_mid(mid)
        if c not in ranges:
            ranges[c] = assemble.line_ranges(tree_classes, c)
        if sig in ranges[c]:
            rel = architecture.top(c).replace(".", "/") + ".java"
            lo, hi = ranges[c][sig]
            for ln in range(lo, hi + 1):
                lines.setdefault(rel, {}).setdefault(ln, set()).add(mid)
    sites, texts = [], {}
    for rel in sorted(lines):
        p = os.path.join(src, rel)
        if os.path.exists(p):
            texts[rel] = canon.read_text(p)
            sites += [(rel, off, a, b) for off, a, b in adequacy.sites(texts[rel], lines[rel])]
    rnd = random.Random(f"{run.config['seed']}:{VERSION}:negative-control")
    rnd.shuffle(sites)
    roots = run.roots()
    tdig = _tree_digest(tree_classes)
    out, tried = [], 0
    for rel, off, a, b in sites:
        if len(out) >= n or tried >= 10 * n:
            break
        tried += 1
        text = texts[rel]
        mcls = _mutant(run, rel, text, off, a, b, tdig, tree_classes)
        if mcls is None:
            continue
        ln = text.count("\n", 0, off) + 1
        reach = set().union(*(by_method[m] for m in lines[rel][ln]))
        rec = {"file": rel, "line": ln, "from": a, "to": b, "code": text.splitlines()[ln - 1].strip()[:160]}
        now, cases, gen = {}, [], {}
        for ocls, cs, name in groups:
            mine = cs if any(c[1] in reach for c in cs) else []
            gen[ocls, name.split("@")[0]] = mine
            if mine:
                cases += mine
                now.update(hotspot.run_cases(run.cache, [odir, mcls, tree_classes], mine, ocls, "neg", obs))
        failing = []
        for rid, st in sorted(roots["statements"].items(), key=lambda kv: (len(kv[0]), kv[0])):
            cs = [c for c in gen.get((st.get("oracle_class", roots["oracle_class"]), machine.stmt_cases(st)), [])
                  if c[1] in st["entries"]]
            if rid not in tree_failing and cs and \
                    hotspot.summarize(cs, {c[0]: now[c[0]] for c in cs}, run.config["seed"], rid)["status"] != "pass":
                failing.append(rid)
        cmp = hotspot.compare(cases, {c[0]: tree_now[c[0]] for c in cases}, now)
        if failing:
            rec["caught_by"], rec["roots"] = "roots", failing
        elif cmp["status"] != "same":
            rec["caught_by"] = "comparison"
        else:
            d = differential(run, ins, odir, mcls, groups, seeds, obs, reach=reach, tree_cp=[mcls, tree_classes],
                             tag="neg-diff") if seeds and reach else {"differences": 0}
            rec["caught_by"] = "differential" if d["differences"] else None
        out.append(rec)
    caught = [r for r in out if r["caught_by"]]
    # skipped: nothing changed, or the reached changed code has no operator to swap
    status = "skipped" if not changed or (by_method and not sites) else ("pass" if caught else "fail")
    return {"status": status, "planted": len(out), "caught": len(caught), "sites": len(sites),
            "changed": len(changed), "unreached": len(changed) - len(by_method),
            "uncaught": [r for r in out if not r["caught_by"]], "mutants": out}


# ---------------------------------------------------------------- recorded cases (§17.15)

REUSE_PER_ENTRY = 20      # root cases per entry made twice on the same objects


def _params(entry):
    """The parameter descriptors of an entry (without the receiver)."""
    desc = entry[entry.index("(") + 1:entry.index(")")]
    out, i = [], 0
    while i < len(desc):
        j = i
        while desc[j] == "[":
            j += 1
        j = desc.index(";", j) + 1 if desc[j] == "L" else j + 1
        out.append(desc[i:j])
        i = j
    return out

def _oracles_of(run):
    """{entry: [oracle class...]}: every root statement's oracle that names the entry."""
    roots, out = run.roots(), {}
    for rid, st in sorted(roots["statements"].items(), key=lambda kv: (len(kv[0]), kv[0])):
        for e in st["entries"]:
            oc = st.get("oracle_class", roots["oracle_class"])
            if oc not in out.setdefault(e, []):
                out[e].append(oc)
    return out


def _cannot_judge(v):
    """A verdict on the original that says the oracle could not judge the case (it threw on
    objects it did not build), or that the case could not be built at all."""
    return v.startswith("FAIL") and not v.startswith(HANG) and v != NOT_RUN


def judge(run, ins, odir, version_cp, rows, scripts_file, obs, tag, oracles=None):
    """Cases (rows [entry, arg...]) on the original and on a version, with every root oracle
    that names the entry (`oracles`: one given oracle class per row instead, where its X
    objects need that one). Where oracles judge the original's outcome, a case is left open
    (free) only if all of them leave it open, outside the domain only if all of them say so,
    and any other difference, or a refutation on the version alone, counts. Where none can
    judge it, both versions run with the oracle only providing objects, and must agree
    exactly. A case the original cannot even build is counted not replayable, never as
    agreeing. Returns totals and examples."""
    by = _oracles_of(run)
    ocs = [[oracles[i]] if oracles else by.get(r[0], []) for i, r in enumerate(rows)]
    groups = {}
    for i, r in enumerate(rows):
        for oc in ocs[i]:
            groups.setdefault(oc, []).append([f"c{i}"] + r)
    res = collections.defaultdict(list)
    for ocls, cs in sorted(groups.items()):
        a = _run_all(run.cache, [odir, ins["jar"]], cs, ocls, "rec", obs, scripts=scripts_file)
        b = _run_all(run.cache, [odir] + version_cp, cs, ocls, tag, obs, scripts=scripts_file)
        for c in cs:
            res[int(c[0][1:])].append((a[c[0]], b[c[0]]))
    tot = {"cases": len(rows), "ok": 0, "exact_ok": 0, "free": 0, "outside": 0, "unjudged": 0, "not_replayable": 0,
           "differences": 0, "hangs": 0, "not_run": 0}
    examples, exact = [], {}
    for i, r in enumerate(rows):
        c = [f"c{i}"] + r
        pairs = res.get(i, [])
        if any(NOT_RUN in (x[3], y[3]) for x, y in pairs):
            tot["not_run"] += 1
            continue
        judged = [(x, y) for x, y in pairs if not _cannot_judge(x[3])]
        if not judged:
            exact.setdefault(ocs[i][0] if ocs[i] else None, []).append(c)
            continue
        if any(x[3].startswith(HANG) or y[3].startswith(HANG) for x, y in judged):
            _count(c, judged[0], "hangs" if all(x[3].startswith(HANG) and y[3].startswith(HANG) for x, y in judged)
                   else "differences", tot, examples)
            continue
        ran = [(x, y) for x, y in judged if x[3] != "pre"]
        if not ran:
            tot["outside"] += 1
        elif all(hotspot.free(x, y) for x, y in ran):
            tot["free"] += 1
        elif any(not hotspot.free(x, y) and (x[:3] != y[:3] or y[3].startswith("FAIL") and not x[3].startswith("FAIL"))
                 for x, y in ran):
            _count(c, next((x, y) for x, y in ran if not hotspot.free(x, y) and (x[:3] != y[:3] or y[3] != x[3])),
                   "differences", tot, examples)
        else:
            tot["ok"] += 1
    for ocls, cs in sorted(exact.items(), key=lambda kv: kv[0] or ""):
        prov = "~" + ocls if ocls else None
        a = _run_all(run.cache, [odir, ins["jar"]] if ocls else [ins["jar"]], cs, prov, "rec", obs, scripts=scripts_file)
        b = _run_all(run.cache, ([odir] if ocls else []) + version_cp, cs, prov, tag, obs, scripts=scripts_file)
        tot["unjudged"] += len(cs)
        for c in cs:
            x, y = a[c[0]], b[c[0]]
            if NOT_RUN in (x[3], y[3]):
                tot["not_run"] += 1
            elif x[3].startswith("FAIL") and not x[3].startswith(HANG):
                tot["not_replayable"] += 1          # the original cannot build it: not a case
            elif x[3].startswith(HANG) or y[3].startswith(HANG):
                _count(c, (x, y), "hangs" if x[3].startswith(HANG) and y[3].startswith(HANG) else "differences",
                       tot, examples)
            elif x[:3] == y[:3] and not y[3].startswith("FAIL"):
                tot["ok"] += 1
                tot["exact_ok"] += 1
            else:
                _count(c, (x, y), "differences", tot, examples)
    return tot, examples


def _count(c, xy, what, tot, examples):
    tot[what] += 1
    x, y = xy
    if what == "differences" and len(examples) < 10:
        examples.append({"entry": c[1], "args": [show(v) for v in c[2:]],
                         "original": [str(hotspot.dec_value(x[1])), x[0], x[2], x[3]],
                         "tree": [str(hotspot.dec_value(y[1])), y[0], y[2], y[3]]})


def outcomes(run, cp, rows, oracles, scripts_file, obs, tag):
    """The outcomes of cases on one version, each run with its oracle only providing objects:
    {row index: (outcome, value, identity)} (to compare a mutant with the tree)."""
    groups = {}
    for i, r in enumerate(rows):
        groups.setdefault(oracles[i], []).append([f"c{i}"] + r)
    out = {}
    for ocls, cs in sorted(groups.items(), key=lambda kv: kv[0] or ""):
        res = _run_all(run.cache, cp, cs, "~" + ocls if ocls else None, tag, obs, scripts=scripts_file)
        out.update({int(k[1:]): v[:3] if NOT_RUN != v[3] else ("not run",) for k, v in res.items()})
    return out


def recorded(run, ins, odir, tree_classes, t, work, obs, groups=(), reach=None):
    """More cases from real use, replayed on the original and on the tree (§17.15):

    * recorded: the calls the original's own tests make at the boundary;
    * reuse: each of them made a second time on the same objects, and each root case built
      from an oracle's objects (X) made twice on the same objects (one Options parsed twice);
    * perturbed: `differential_seeds` rounds of the recorded cases with one value argument
      perturbed as in the differential (objects stay as recorded).

    Perturbed cases and root reuse are limited to entries that reach code the tree changed
    (`reach`) where given. Recorded cases are skipped without test sources or test_libs.
    Fails on any difference that the roots do not leave open, or a case not run."""
    from architect import recorder
    rec = recorder.from_suite(run, ins, t, work)
    out = {"status": "pass"}
    scripts = {}
    rows = []
    if rec is None:
        out["recorded"] = {"status": "skipped", "why": "the run has no test sources or the target names no test_libs"}
    else:
        scripts.update(rec["scripts"])
        rows = rec["rows"]
    again = recorder.reuse(rows, scripts)
    xrows, xocls = [], []
    for ocls, cs, _ in groups:
        per = {}
        for c in cs:
            if (reach is None or c[1] in reach) and per.get(c[1], 0) < REUSE_PER_ENTRY:
                r = recorder.reuse_x([c[1:]], scripts)
                if r:
                    per[c[1]] = per.get(c[1], 0) + 1
                    xrows += r
                    xocls.append(ocls)
    pert = []
    seeds = t.get("differential_seeds", 0)
    if rows and seeds:
        pool = _string_pool([["", ""] + r[1:] for r in rows], ins["sources"])
        seen = {tuple(r) for r in rows}
        for k in range(1, seeds + 1):
            rnd = random.Random(f"{run.config['seed']}:{VERSION}:{k}:recorded")
            for r in rows:
                if reach is not None and r[0] not in reach:
                    continue
                ps = _params(r[0])
                ps = ["L"] * (len(r) - 1 - len(ps)) + ps          # an instance entry's receiver first
                idx = [i for i, v in enumerate(r[1:]) if not v.startswith("Y") and _perturb(v, pool, random.Random(0)) is not None
                       and (v != "N" or ps[i] == "Ljava/lang/String;")]
                if not idx:
                    continue
                i = rnd.choice(idx)
                v = list(r)
                v[1 + i] = _perturb(v[1 + i], pool, rnd)
                if tuple(v) not in seen:
                    seen.add(tuple(v))
                    pert.append(v)
    sf = recorder.write_scripts(os.path.join(work, "scripts.tsv"), scripts)
    bad = 0
    for name, rs, oc in (("recorded", rows, None), ("reuse", again, None), ("reuse_roots", xrows, xocls),
                         ("perturbed", pert, None)):
        if name == "recorded" and rec is None:
            continue
        tot, ex = judge(run, ins, odir, [tree_classes], rs, sf, obs, "rec-tree", oc)
        out[name] = {**tot, "examples": ex}
        bad += tot["differences"] + tot["not_run"]
    if rec is not None:
        out["recorded"].update({"calls": rec["calls"], "entries": len({r[0] for r in rows}), "dropped": rec["dropped"],
                                "scripts": len(rec["scripts"])})
    out["status"] = "fail" if bad else "pass"
    # every case above, for coverage and for mutants of the tree (each with the oracle class
    # that provides its X objects, if any)
    out["_rows"] = rows + again + pert + xrows
    out["_ocls"] = [None] * (len(rows) + len(again) + len(pert)) + xocls
    out["_scripts"] = sf
    return out


# ---------------------------------------------------------------- coverage of the tree (§17.15)

def tree_coverage(run, ins, odir, tree_classes, groups, t, work, obs, rec_rows=(), scripts=None, rec_ocls=None):
    """Lines and branch outcomes of the tree's classes that the checks run: the original's
    suite on the tree, the root cases (each group with its oracle, as end-to-end runs them),
    and the recorded cases. Over all of the tree's methods and over the changed ones (the
    code the tree vouches for). Returns the summaries."""
    from architect import coverage, recorder
    ix = concerns.index(run.cache, tree_classes)
    pr = coverage.all_probes(run.cache, tree_classes, ix)
    lines, taken = set(), set()
    props = [("architect.observers", _obs_file(work, obs))] if obs else []

    def add(res):
        lines.update(res[0])
        taken.update(res[1])
    if ins.get("tests") and t.get("test_libs"):
        libs = [hotspot.fetch(run.cache, x) for x in t["test_libs"]]
        runner = _runner(run.cache, libs)
        n_cls, _ = _compile_tests(ins["tests"], [tree_classes] + libs, os.path.join(work, "cov-tests"), {}, run.cache)
        o_cls, _ = _compile_tests(ins["tests"], [ins["jar"]] + libs, os.path.join(work, "cov-tests-orig"))
        names = [c for c in _test_classes(o_cls, ins["tests"])
                 if os.path.exists(os.path.join(n_cls, c.replace(".", os.sep) + ".class"))]
        lst = os.path.join(work, "cov-classes.txt")
        with open(lst, "w") as f:
            f.write("\n".join(names) + "\n")
        add(coverage.run(run.cache, pr, [runner, n_cls, ins["tests"], tree_classes] + libs, "SuiteRunner",
                         [lst, recorder.OUT]))
    for i, (ocls, cs, _) in enumerate(groups):
        cf = os.path.join(work, f"cov-cases-{i}.tsv")
        with open(cf, "w", encoding="utf-8", newline="\n") as f:
            f.write("".join("\t".join(c) + "\n" for c in cs))
        sf = hotspot.scripts_file(run.cache, cs)       # recorded calls a root case group may name (§17.17)
        add(coverage.run(run.cache, pr, [odir, tree_classes], "architect.harness.Main",
                         [cf, recorder.OUT, ocls], props + ([("architect.scripts", sf)] if sf else [])))
    by = {}
    for i, r in enumerate(rec_rows):
        by.setdefault((rec_ocls or [None] * len(rec_rows))[i], []).append([f"c{i}"] + r)
    for k, (ocls, cs) in enumerate(sorted(by.items(), key=lambda kv: kv[0] or "")):
        cf = os.path.join(work, f"cov-recorded-{k}.tsv")
        with open(cf, "w", encoding="utf-8", newline="\n") as f:
            f.write("".join("\t".join(c) + "\n" for c in cs))
        add(coverage.run(run.cache, pr, ([odir] if ocls else []) + [tree_classes], "architect.harness.Main",
                         [cf, recorder.OUT, "~" + ocls if ocls else "-"],
                         props + ([("architect.scripts", scripts)] if scripts else [])))
    changed = changed_methods(run, ins, tree_classes)
    return {"all": coverage.summary(pr, lines, taken), "changed": coverage.summary(pr, lines, taken, changed),
            "lines_hit": lines, "probes": pr}


def _obs_file(work, obs):
    p = os.path.join(work, "observers.txt")
    with open(p, "w", encoding="utf-8") as f:
        f.write("\n".join(o for o in obs if "()" in o) + "\n")
    return p


# ---------------------------------------------------------------- mutation of the tree (§17.15)

def tree_mutation(run, ins, odir, tree_dir, tree_classes, groups, tree_now, tree_failing, t, work, obs, cov, rec, n):
    """Mutation testing of the tree itself: `n` mutants drawn with the run's seed from every
    operator (adequacy.sites) on the lines of the tree's new or changed methods, each the tree
    with that one token swapped. A mutant on a line no check runs (coverage) survives as "not
    covered" without being run. Otherwise it is killed, cheapest check first, by: a root that
    passes on the tree failing; a root case's outcome differing from the tree's; a recorded,
    reused, perturbed recorded or reused root case's outcome differing from the tree's; a test
    of the original's suite that passes on the tree failing. Returns the score (killed / viable) and the
    survivors with their source lines. Deterministic."""
    from architect import adequacy, assemble, machine, recorder
    if n <= 0:
        return {"status": "skipped", "mutants": 0}
    src = os.path.join(tree_dir, assemble.SRC)
    changed = changed_methods(run, ins, tree_classes)
    lines, texts = {}, {}
    for mid in sorted(changed):
        c, sig = concerns.split_mid(mid)
        rng = assemble.line_ranges(tree_classes, c).get(sig)
        if rng:
            rel = architecture.top(c).replace(".", "/") + ".java"
            lines.setdefault(rel, set()).update(range(rng[0], rng[1] + 1))
    sites = []
    for rel in sorted(lines):
        p = os.path.join(src, rel)
        if os.path.exists(p):
            texts[rel] = canon.read_text(p)
            sites += [(rel, off, a, b) for off, a, b in adequacy.sites(texts[rel], lines[rel])]
    rnd = random.Random(f"{run.config['seed']}:{VERSION}:tree-mutation")
    rnd.shuffle(sites)
    roots = run.roots()
    tdig = _tree_digest(tree_classes)
    hit = {(architecture.top(c).replace(".", "/") + ".java", ln) for c, ln in cov["lines_hit"]} if cov else None
    suite_base = rec_base = None
    out, tried = [], 0
    for rel, off, a, b in sites:
        if len(out) >= n or tried >= 4 * n:
            break
        tried += 1
        text = texts[rel]
        ln = text.count("\n", 0, off) + 1
        rec_ = {"file": rel, "line": ln, "from": a, "to": b, "code": text.splitlines()[ln - 1].strip()[:160]}
        if hit is not None and (rel, ln) not in hit:
            mcls = _mutant(run, rel, text, off, a, b, tdig, tree_classes)
            if mcls is None:
                continue
            rec_["killed_by"] = None
            rec_["not_covered"] = True
            out.append(rec_)
            continue
        mcls = _mutant(run, rel, text, off, a, b, tdig, tree_classes)
        if mcls is None:
            continue
        cp = [mcls, tree_classes]
        now, cases = {}, []
        for ocls, cs, name in groups:
            cases += cs
            now.update(hotspot.run_cases(run.cache, [odir] + cp, cs, ocls, "mut", obs))
        failing = []
        gen = {(ocls, name.split("@")[0]): cs for ocls, cs, name in groups}
        for rid, st in sorted(roots["statements"].items(), key=lambda kv: (len(kv[0]), kv[0])):
            cs = [c for c in gen.get((st.get("oracle_class", roots["oracle_class"]), machine.stmt_cases(st)), [])
                  if c[1] in st["entries"]]
            if rid not in tree_failing and cs and \
                    hotspot.summarize(cs, {c[0]: now[c[0]] for c in cs}, run.config["seed"], rid)["status"] != "pass":
                failing.append(rid)
        if failing:
            rec_["killed_by"], rec_["roots"] = "roots", failing[:5]
        elif hotspot.compare(cases, {c[0]: tree_now[c[0]] for c in cases}, now)["status"] != "same":
            rec_["killed_by"] = "comparison"
        else:
            rec_["killed_by"] = None
            if rec and rec.get("_rows"):
                # against the tree's own outcomes, as the roots and the comparison are
                if rec_base is None:
                    rec_base = outcomes(run, [odir, tree_classes], rec["_rows"], rec["_ocls"], rec["_scripts"], obs, "mut-rec")
                now_r = outcomes(run, [odir] + cp, rec["_rows"], rec["_ocls"], rec["_scripts"], obs, "mut-rec")
                if any(now_r[i] != v for i, v in rec_base.items()):
                    rec_["killed_by"] = "recorded"
            if not rec_["killed_by"] and ins.get("tests") and t.get("test_libs"):
                libs = [hotspot.fetch(run.cache, x) for x in t["test_libs"]]
                runner = _runner(run.cache, libs)
                if suite_base is None:
                    n_cls, _ = _compile_tests(ins["tests"], [tree_classes] + libs, os.path.join(work, "mut-tests"), {}, run.cache)
                    o_cls, _ = _compile_tests(ins["tests"], [ins["jar"]] + libs, os.path.join(work, "mut-tests-orig"))
                    names = [c for c in _test_classes(o_cls, ins["tests"])
                             if os.path.exists(os.path.join(n_cls, c.replace(".", os.sep) + ".class"))]
                    base, _, _, _ = _run_suite(run.cache, [runner, n_cls, ins["tests"], tree_classes] + libs, names,
                                               _fresh(work, "mut-suite-tree"))
                    suite_base = (n_cls, names, {k for k, v in base.items() if v == "PASS"})
                n_cls, names, passing = suite_base
                res, _, _, _ = _run_suite(run.cache, [runner, n_cls, ins["tests"]] + cp + libs, names,
                                          _fresh(work, "mut-suite"))
                broke = sorted(k for k in passing if res.get(k) != "PASS")
                if broke:
                    rec_["killed_by"], rec_["tests"] = "suite", broke[:3]
        out.append(rec_)
    killed = [r for r in out if r["killed_by"]]
    return {"status": "done", "mutants": len(out), "killed": len(killed), "sites": len(sites),
            "not_covered": sum(1 for r in out if r.get("not_covered")),
            "score": round(len(killed) / len(out), 4) if out else None,
            "by": {k: sum(1 for r in killed if r["killed_by"] == k) for k in ("roots", "comparison", "recorded", "suite")},
            "survivors": [r for r in out if not r["killed_by"]]}


def _fresh(work, name):
    d = os.path.join(work, name)
    shutil.rmtree(d, ignore_errors=True)
    os.makedirs(d)
    return d
