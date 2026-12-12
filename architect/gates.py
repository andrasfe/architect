"""Deterministic gates. Each returns a dict with a "status"; none of them uses judgement.

Statuses: "pass" / "fail" (the gate ran), "refuted" (HotSpot found a counterexample),
"unavailable" (the gate needs a jvm2lean capability this machine or pin lacks; see
jvm2lean.py). Only "fail" and "refuted" reject; "unavailable" leaves the obligation at G1.
"""
import json
import os
import re
import subprocess
import zipfile

from architect import canon, hotspot, jvm2lean

# ---------------------------------------------------------------- forbidden constructs
# The textual half of jvm2lean's trust rule, the same list as its scripts/forbid.py (the
# kernel-level half, `lake exe audit`, runs with the Lean gates when they are available).
FORBIDDEN = ["sorry", "sorryAx", "admit", "axiom", "native_decide", "bv_decide", "ofReduceBool", "trustCompiler",
             "implemented_by", "extern", "csimp", "unsafe", "opaque",
             # metaprogramming: a statement or proof file has no use for it, and it can hide the above
             "elab", "elab_rules", "macro", "macro_rules", "syntax", "run_cmd", "run_elab", "run_meta",
             "initialize", "builtin_initialize", "skipKernelTC", "run_tac", "set_option",
             # syntax extensions: a notation in an imported file changes how a later file parses
             # (`notation "Stmt.body" => ...` stood in for a contract: §17.18)
             "notation", "infix", "infixl", "infixr", "prefix", "postfix", "binder_predicate",
             "declare_syntax_cat", "instance", "scoped",
             # code that registers itself with Lean (an @[command_elab] def added Proof.holds
             # unchecked by the kernel and wrote files: fourth review, §17.18); Lean's own API is
             # reachable through JVM, so no statement or proof may name it at all
             "attribute", "Lean", "IO", "unsafe", "partial", "implemented_by", "extern",
             # compiled code run by a tactic (`decide +native`), and its axiom (fifth review)
             "native", "reduceBool"]
# Lean syntax words (tokens, and first words of commands, terms, tactics...: lean.syntax_words)
# that a statement or proof may use. A word list of what is forbidden was never complete (six
# reviews found `simproc`, `type_of%`, `1#eval`, ...); this is the list of what is allowed, and
# every other syntax word Lean knows is rejected.
SYNTAX_ALLOWED = frozenset("""
    import open namespace end section variable universe def theorem abbrev structure inductive
    where noncomputable private protected example termination_by decreasing_by in
    Prop Type Sort fun let have show from if then else match with at by
    intro intros exact apply refine rfl simp simp_all dsimp omega decide by_cases cases rcases
    obtain induction constructor unfold rw rewrite calc exists left right contradiction exfalso
    assumption trivial split next case all_goals any_goals first repeat try focus skip subst
    specialize generalize revert clear injection funext congr change arun
    none null str spec true false
""".split())
_SYNTAX_WORD_END = re.compile(r"[\w'!?]")


def unlisted_syntax(paths, base, words):
    """Violations: Lean syntax words (`words`, from lean.syntax_words) outside SYNTAX_ALLOWED."""
    bad = []
    banned = sorted(w for w in words if w not in SYNTAX_ALLOWED and re.search("[A-Za-z]", w))
    pat = re.compile("|".join(r"(?<![A-Za-z0-9_'])" + re.escape(w) + (r"(?![A-Za-z0-9_'!?])" if _SYNTAX_WORD_END.match(w[-1]) else "")
                              for w in sorted(banned, key=len, reverse=True))) if banned else None
    for p in sorted(paths):
        try:
            code = strip_lean(canon.read_text(p))
        except LexError as e:
            bad.append(f"{os.path.relpath(p, base)}: cannot be read safely: {e}")
            continue
        for ln, line in enumerate(code.split("\n"), 1):
            for m in (pat.finditer(line) if pat else ()):
                bad.append(f"{os.path.relpath(p, base)}:{ln}: Lean syntax `{m.group(0)}` is not on the allowed list")
    return bad


# words that start names of escape hatches: unsafeBaseIO, unsafeIO, dbgTrace, dbg_trace ...
_PREFIX = re.compile(r"(?<![A-Za-z0-9'])(unsafe|dbg)[A-Za-z0-9_']*")
# any #-command (#eval runs code while the file compiles; it rewrote the check file)
# (whatever comes before it: Lean reads `1#eval` as `1` and a new #eval command; 65#32 stays)
_HASH = re.compile(r"#[A-Za-z_]+!?")
# `_` separates words here: `command_elab` holds `elab`
_FORBID = re.compile(r"(?<![A-Za-z0-9'])(" + "|".join(FORBIDDEN) + r")(?![A-Za-z0-9'])")
_ATTR = re.compile(r"@\[")


class LexError(ValueError):
    """A Lean file architect cannot read safely (fail closed: such a file is rejected)."""


def _ident_char(c):
    return c.isalnum() or c in "_'!?" or c in "ₐₑₒₓₔₕₖₗₘₙₚₛₜᵢᵣᵤᵥᵦᵧᵨᵩᵪ"


def strip_lean(text):
    """The code of a Lean file without comments and literals, so that the trust rule's words
    are found only where Lean reads them as code. Fails closed (LexError) on what it cannot
    read the way Lean does: unterminated comments or literals, raw strings (r"..."),
    interpolated strings (s!"..."), braces inside a string (an interpolating macro reads them
    as code), and a quote that starts no character literal. Comments and string literals
    become blanks that keep the line count; a character literal becomes ' '; in «…» every character
    that cannot be in a plain name becomes _."""
    out, i, n = [], 0, len(text)

    def line():
        return text.count("\n", 0, i) + 1

    while i < n:
        c = text[i]
        prev = text[i - 1] if i else " "
        if text.startswith("/-", i):
            depth, j = 1, i + 2
            while depth:
                if j >= n:
                    raise LexError(f"line {line()}: unterminated comment")
                if text.startswith("/-", j):
                    depth, j = depth + 1, j + 2
                elif text.startswith("-/", j):
                    depth, j = depth - 1, j + 2
                else:
                    j += 1
            out.append(" " + "\n" * text.count("\n", i, j))
            i = j
        elif text.startswith("--", i):
            while i < n and text[i] != "\n":
                i += 1
        elif c == '"':
            if prev == "!":
                raise LexError(f"line {line()}: interpolated string")
            j = i + 1
            while True:
                if j >= n:
                    raise LexError(f"line {line()}: unterminated string")
                if text[j] == "\\":
                    j += 2
                    continue
                if text[j] == '"':
                    break
                if text[j] in "{}":
                    raise LexError(f"line {line()}: a brace inside a string (write it as \\x7b or \\x7d)")
                j += 1
            out.append('""' + "\n" * text.count("\n", i, j))
            i = j + 1
        elif c == "r" and not _ident_char(prev) and i + 1 < n and text[i + 1] in '"#':
            raise LexError(f"line {line()}: raw string literal")
        elif c == "'" and not _ident_char(prev):
            # a character literal: 'c', '\n', '\'', '\x41', 'A'
            j = i + 1
            if j < n and text[j] == "\\":
                k = text[j + 1:j + 2]
                j += {"x": 4, "u": 6}.get(k, 2)
            else:
                j += 1
            if j >= n or text[j] != "'" or "\n" in text[i:j]:
                raise LexError(f"line {line()}: a quote that starts no character literal")
            out.append("' '")
            i = j + 1
        elif c == "«":
            j = text.find("»", i)
            if j < 0 or "\n" in text[i:j]:
                raise LexError(f"line {line()}: unterminated «identifier»")
            # the name itself stays visible (`«Lean».Elab` names Lean)
            out.append("«" + re.sub(r"[^\w']", "_", text[i + 1:j]) + "»")
            i = j + 1
        else:
            out.append(c)
            i += 1
    return "".join(out)


def forbid(paths, base):
    bad = []
    for p in sorted(paths):
        try:
            code = strip_lean(canon.read_text(p))
        except LexError as e:
            bad.append(f"{os.path.relpath(p, base)}: cannot be read safely: {e}")
            continue
        for ln, line in enumerate(code.split("\n"), 1):
            for m in _FORBID.finditer(line):
                before = line[:m.start()]
                if m.group(1) == "opaque" and (before.rstrip().endswith("|") or before.endswith("«")):
                    continue
                bad.append(f"{os.path.relpath(p, base)}:{ln}: forbidden `{m.group(1)}`")
            for m in _PREFIX.finditer(line):
                bad.append(f"{os.path.relpath(p, base)}:{ln}: forbidden `{m.group(0)}`")
            if _ATTR.search(line):
                bad.append(f"{os.path.relpath(p, base)}:{ln}: forbidden attribute `@[`")
            for m in _HASH.finditer(line):
                bad.append(f"{os.path.relpath(p, base)}:{ln}: forbidden `{m.group(0)}`")
    return {"status": "fail" if bad else "pass", "files": len(paths), "violations": bad}


# ---------------------------------------------------------------- statements and digests

_IMPORT = re.compile(r"^\s*import\s+(\S+)", re.M)


def module_of(path):
    """The Lean module name of an architect statement file: Architect.<file stem>."""
    return "Architect." + os.path.splitext(os.path.basename(path))[0]


def statement_files(base, stmt):
    """The statement's Lean file and the architect Lean files it depends on. Every import must
    be jvm2lean's trusted model (JVM.*), architect's own library (ArchLib.*, lean/; a run with
    "lean": "checked" compiles statements against it, DESIGN.md §17.18) or exactly the module of
    a listed dependency, so the
    digest covers everything the statement means. Generated code (Gen.*) is refused: a frozen
    statement may not mention a particular program. Lean's own libraries are refused too: a
    statement needs no metaprogramming."""
    files = [stmt["lean"]] + list(stmt.get("depends", []))
    problems = []
    modules = {}
    for d in stmt.get("depends", []):
        if module_of(d) in modules:
            problems.append(f"two dependencies are both module {module_of(d)}")
        modules[module_of(d)] = d
    for f in files:
        for mod in _IMPORT.findall(canon.read_text(os.path.join(base, f))):
            top = mod.split(".")[0]
            if top == "Gen":
                problems.append(f"{f}: imports generated code {mod}: a frozen statement may not mention a particular program")
            elif top == "JVM" or mod == "Init" or top == "ArchLib":
                continue
            elif mod not in modules:
                problems.append(f"{f}: imports {mod}, which is not exactly the module of a listed dependency")
    return files, problems


def archlib_digest(base, files):
    """The digest of architect's Lean library (lean/ArchLib*) when one of the files imports it,
    else None: what a statement means depends on the definitions it uses, so they are pinned with
    it (DESIGN.md §17.18)."""
    if not any(m.split(".")[0] == "ArchLib" for f in files for m in _IMPORT.findall(canon.read_text(os.path.join(base, f)))):
        return None
    root = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "lean")
    fs = sorted(os.path.relpath(os.path.join(dp, f), root) for dp, _, names in os.walk(root) for f in names if f.endswith(".lean"))
    return canon.digest_obj({f: canon.sha256_text(canon.normalized_text(os.path.join(root, f))) for f in fs})


def statement_digest(base, files, pin):
    """Interim statement digest (gap G-5, architect side): SHA-256 over the normalised source of
    the statement and every architect Lean file it depends on, plus the jvm2lean pin. It is
    conservative: any textual change, even to a comment, changes it, so no change can slip
    through. It will be replaced by the digest of the elaborated term (DESIGN.md §6.1) when a
    Lean backend is available; the kind is recorded so that switch is explicit."""
    lib = archlib_digest(base, files)
    return canon.digest_obj({
        "kind": "source-closure-v1",
        "jvm2lean": pin["commit"],
        "files": {f: canon.sha256_text(canon.normalized_text(os.path.join(base, f))) for f in sorted(files)},
        **({"archlib": lib} if lib else {}),
    })


def id_free(text, ids):
    """Text with node ids blanked, so a contract that names its node (a namespace, a comment)
    has the same content under new ids. Blanked is every word made of a prefix the given ids
    use followed by digits (N1, N27 for ids N0, N1, ...), and every given id, so ids of
    withdrawn or not yet created nodes are blanked too."""
    if not ids:
        return text
    pre = sorted({m.group(1) for m in (re.match(r"^([A-Za-z_]+)\d+$", i) for i in ids) if m})
    alts = [re.escape(i) for i in sorted(ids, key=len, reverse=True)] + [re.escape(p) + r"\d+" for p in pre]
    return re.sub(r"\b(" + "|".join(alts) + r")\b", "\u00a7id", text)


def content_digest(base, lean, depends, pin, ids=()):
    """A digest of what a contract says, not where it is or which node carries it: the
    statement's content, its dependencies' contents (sorted), and the pin, with node ids
    blanked. Lessons, nogoods and budgets are keyed by it (DESIGN.md §14.5)."""
    def h(f):
        return canon.sha256_text(id_free(canon.normalized_text(os.path.join(base, f)), ids))
    lib = archlib_digest(base, [lean] + list(depends))
    return canon.digest_obj({"kind": "content-v2", "jvm2lean": pin["commit"], "lean": h(lean),
                             "depends": sorted(h(f) for f in depends), **({"archlib": lib} if lib else {})})


def check_digest(base, files):
    """Digest of an executable mirror (oracle sources, case spec). Changing how a frozen
    statement is checked is a change too, so it is pinned next to the statement."""
    return canon.digest_obj({f: canon.sha256_text(canon.normalized_text(os.path.join(base, f))) for f in sorted(files)})


def subject_class_names(classes_dir):
    names = set()
    for dp, _, fs in os.walk(classes_dir):
        for f in fs:
            if f.endswith(".class") and "$" not in f and f != "module-info.class":
                names.add(f[:-6])
    return names


def mentions(base, files, allowed, subject_names):
    """Names of subject classes a Lean statement mentions that it may not (DESIGN.md §3.8)."""
    bad = []
    for f in files:
        try:
            code = strip_lean(canon.read_text(os.path.join(base, f)))
        except LexError as e:
            bad.append(f"{f}: cannot be read safely: {e}")
            continue
        idents = set(re.findall(r"[A-Za-z_][A-Za-z0-9_]*", code))
        for name in sorted(idents & subject_names - allowed):
            bad.append(f"{f}: mentions internal class {name}")
    return {"status": "fail" if bad else "pass", "violations": bad}


# ---------------------------------------------------------------- evidence

def _norm(text):
    lines = []
    for line in text.split("\n"):
        line = re.sub(r"^(/\*\*?|\*/|\*|//)\s?", "", line.strip())
        lines.append(line.strip())
    return re.sub(r"\s+", " ", " ".join(lines)).strip()


def evidence(entries, roots_for):
    """Each quote must really be at the cited lines (the rule of jvm2lean's check_evidence.py).
    `roots_for(source)` gives the unpacked directory for "main"/"test", or None when that
    source is not available here (then the entry is "unavailable", not failed)."""
    results, bad, unavailable = {}, [], []
    for e in entries:
        root = roots_for(e.get("source", "main"))
        if root is None:
            results[e["id"]] = "unavailable"
            unavailable.append(e["id"])
            continue
        if isinstance(root, str) and root.endswith(".zip"):
            with zipfile.ZipFile(root) as z:
                text = z.read(e["file"]).decode("utf-8")
        else:
            path = os.path.join(root, e["file"])
            if not os.path.exists(path):
                bad.append(f"{e['id']}: no file {e['file']}")
                continue
            text = canon.read_text(path)
        if e.get("lines"):
            a, b = e["lines"]
            window = "\n".join(text.split("\n")[a - 1:b])
        else:
            a, b, window = 1, text.count("\n") + 1, text    # a JDK quote: the whole file of the pinned JDK
        parts = [_norm(q) for q in e["quote"].split(" … ")]
        if not all(parts):
            bad.append(f"{e['id']}: empty quote or quote fragment")
            continue
        hay, at, ok = _norm(window), 0, True
        for q in parts:                   # the fragments, in this order
            i = hay.find(q, at)
            if i < 0:
                ok = False
                break
            at = i + len(q)
        if ok:
            results[e["id"]] = "ok"
        else:
            bad.append(f"{e['id']}: quote not found (in order) at {e['file']}:{a}-{b}")
    return {"status": "fail" if bad else "pass", "entries": results, "violations": bad, "unavailable": unavailable}


# ---------------------------------------------------------------- bytecode shape

# Reflection and dynamic loading would let code reach classes no bytecode reference names.
REFLECTIVE = {
    ("java.lang.Class", m) for m in ("forName", "getMethod", "getMethods", "getDeclaredMethod", "getDeclaredMethods",
                                     "getField", "getFields", "getDeclaredField", "getDeclaredFields",
                                     "getConstructor", "getConstructors", "getDeclaredConstructor",
                                     "getDeclaredConstructors", "newInstance", "getClassLoader")
}
REFLECTIVE_OWNERS = ("java.lang.reflect.", "java.lang.invoke.", "java.lang.ClassLoader", "java.net.URLClassLoader",
                     "sun.misc.Unsafe", "jdk.internal.")


def references_only(cache, classes_dir, classes, allowed, methods=None, what="code", entry=None):
    """Every class `classes` (or the given methods of them) refers to is a JDK class (one the
    JDK's own loaders define) or in `allowed`, and no reflection or dynamic loading is used.
    This is how 'glue calls nothing but its children's interfaces' and 'a leaf does not call
    old code' are checked: on class files, mechanically (DESIGN.md §5.2).

    `entry(owner, member)`, if given, may admit one more kind of reference: a static call of
    a settled boundary entry (`member` with its descriptor, e.g. 'exp(D)D', DESIGN.md §5.2a).
    It returns None to admit it, or the reason it is not admitted. Admitted calls are listed
    under "uses"."""
    refs = []
    for cls in sorted(classes):
        ms = None if methods is None else methods.get(cls)
        refs += [(cls,) + r for r in sorted(hotspot.references(classes_dir, cls, ms, typed=True))]
    return judge(cache, refs, allowed, what, entry)


def judge(cache, refs, allowed, what="code", entry=None):
    """The verdict of `references_only` on references (cls, method, owner, member, op)."""
    owners = {r[2] for r in refs if r[2] not in allowed and r[2] != "java.lang.invoke.<indy>"}
    jdk = hotspot.jdk_classes(cache, owners)
    bad, uses = [], set()
    for cls, method, owner, member, op in refs:
        if owner == "java.lang.invoke.<indy>":
            bad.append(f"{cls}.{method}: invokedynamic with bootstrap {member or '?'} is not admitted in {what}: "
                       "only javac's lambda, method-reference and string-concatenation bootstraps are")
        elif (owner, member.split("(")[0]) in REFLECTIVE or owner.startswith(REFLECTIVE_OWNERS):
            bad.append(f"{cls}.{method}: uses {owner}.{member.split('(')[0]} (reflection or dynamic loading), "
                       f"which {what} may not use")
        elif owner not in allowed and owner not in jdk:
            why = entry(owner, member) if entry and op == "invokestatic" else ""
            if why is None:
                uses.add(f"{owner}.{member}")
            elif why:
                bad.append(f"{cls}.{method}: calls {owner}.{member}, which {what} may not use ({why})")
            else:
                bad.append(f"{cls}.{method}: refers to {owner}, which {what} may not use")
    return {"status": "fail" if bad else "pass", "violations": sorted(set(bad)), "uses": sorted(uses)}


def classes_match(produced, declared):
    """A node's sources may produce only its declared classes and their nested classes."""
    extra = [c for c in produced if c not in declared and c.split("$")[0] not in declared]
    missing = [c for c in declared if c not in produced]
    v = [f"{c} is produced but not declared" for c in extra] + [f"{c} is declared but not produced" for c in missing]
    return {"status": "fail" if v else "pass", "violations": v}


def method_key(header_sig):
    """'owner.name(desc)ret' -> ('owner', 'name(desc)ret')."""
    paren = header_sig.index("(")
    dot = header_sig.rindex(".", 0, paren)
    return header_sig[:dot], header_sig[dot + 1:]


def types_in(sig):
    """Classes named in an entry signature: its owner and every L...; in its descriptor."""
    owner, rest = method_key(sig)
    return {owner} | {t.replace("/", ".") for t in re.findall(r"L([^;]+);", rest)}


# ---------------------------------------------------------------- jvm2lean-backed gates

def lean_gate(gate):
    """A jvm2lean gate that does not run in this step: "unavailable", with every capability it
    needs listed as missing, as on a machine with nothing. It does not depend on the machine,
    so a run's records replay the same anywhere. A gate architect has wired runs only once a
    run enables it (`architect evidence`; machine.enabled): the model gate is machine._model_*.
    The Lean gates are not wired yet; `architect capabilities` shows what this machine has."""
    return jvm2lean.baseline(gate)


# The files a human-gate commit may touch, per kind of gate (DESIGN.md §16.5), relative to the
# run directory. A commit for that gate must touch the gate's own file and nothing outside its set.
HUMAN_GATES = {
    "roots": ["roots.lock", "run.json"],          # the approval covers run.json too
    "downgrade": ["downgrades.json"],
    "relaxation": ["roots.lock", "relaxations/*"],
    "new-root": ["roots.lock", "harvest/statements/*", "harvest/evidence.json", "harvest/statements.json"],
    "triage": ["triage/*"],
    "gate-policy": ["run.json", "roots.lock", "runlog.jsonl"],   # a new gate policy, alone or with the approval
                                                                 # it covers (an automatic one is logged)
}


def outside_gate(files, run_rel, kind):
    """The files of a commit (paths from the repository root) that a `kind` gate may not
    touch; an empty commit counts as touching nothing allowed."""
    import fnmatch
    import glob
    base = glob.escape(os.path.normpath(run_rel)) if run_rel not in ("", ".") else ""
    allowed = [os.path.normpath(os.path.join(base, x)) if base else x for x in HUMAN_GATES[kind]]
    return [f for f in files if not any(fnmatch.fnmatchcase(f, a) for a in allowed)]


def _last_gate_commit(repo_dir, path, kind, at=None):
    """The last commit that changed `path` (or the commit `at`), checked to be one plain
    commit touching only the files declared for this kind of gate. Returns (sha, sig, None)
    or (None, None, why)."""
    repo_dir = os.path.realpath(repo_dir)
    path = os.path.realpath(path)
    git = ["git", "-c", "log.showSignature=false", "-C", repo_dir]
    which = ["-1", at] if at else ["-1"]
    # first-parent: a merge that brings back an older version of the file is itself the last
    # change (and is rejected as a merge), not hidden by git's history simplification
    r = subprocess.run(git + ["log", *which, "--first-parent", "--no-show-signature", "--format=%H%x00%G?%x00%P", "--", path],
                       capture_output=True, text=True)
    if r.returncode or not r.stdout.strip():
        return None, None, f"{path} is not committed"
    sha, sig, par = r.stdout.strip().split("\0")
    parents = par.split()
    if len(parents) > 1:
        return None, None, f"commit {sha[:12]} that last changed {os.path.basename(path)} is a merge; a human gate is one plain commit"
    out = subprocess.run(git + ["show", "--no-show-signature", "--name-only", "--no-renames", "-z", "--format=", sha],
                         capture_output=True, text=True).stdout
    files = [f for f in out.split("\0") if f.strip("\n")]
    files = [f.lstrip("\n") for f in files]
    top = os.path.realpath(subprocess.run(["git", "-C", repo_dir, "rev-parse", "--show-toplevel"],
                                          capture_output=True, text=True).stdout.strip())
    want = os.path.relpath(path, top)
    if want not in files:
        return None, None, f"commit {sha[:12]} does not touch {want}"
    outside = outside_gate(files, os.path.relpath(repo_dir, top), kind)
    if outside:
        return None, None, (f"commit {sha[:12]} touches {outside}, outside what a {kind} gate may touch "
                            f"({', '.join(HUMAN_GATES[kind])})")
    return sha, sig, None


def git_human_gate(repo_dir, path, kind="roots", at=None):
    """The last commit that changed `path` must have a good signature (git %G? = G), not be
    a merge, include `path`, and touch only files declared for this kind of gate (DESIGN.md
    §16.5). Returns (ok, why)."""
    sha, sig, why = _last_gate_commit(repo_dir, path, kind, at)
    if sha is None:
        return False, why
    if sig != "G":
        return False, (f"commit {sha[:12]} that last changed {os.path.basename(path)} has no good signature from a "
                       f"trusted key (git %G? = {sig}; trust comes from the git/gpg configuration of the checker)")
    return True, f"signed commit {sha[:12]}"


def _github_repo(repo_dir):
    if os.environ.get("GITHUB_REPOSITORY"):
        return os.environ["GITHUB_REPOSITORY"]
    url = subprocess.run(["git", "-C", repo_dir, "remote", "get-url", "origin"], capture_output=True, text=True).stdout.strip()
    return github_repo_of(url)


def github_repo_of(url):
    """owner/name of a GitHub remote URL (https, ssh, scp-like), or of the local git proxy of
    a cloud session (http://...@127.0.0.1:PORT/git/owner/name); None otherwise."""
    u = url.strip().rstrip("/")
    u = u[:-4] if u.lower().endswith(".git") else u
    m = (re.fullmatch(r"(?i)(?:https?|ssh|git)://(?:[^@/]+@)?github\.com(?::\d+)?/([\w.-]+/[\w.-]+)", u)
         or re.fullmatch(r"(?i)[\w.-]+@github\.com:([\w.-]+/[\w.-]+)", u)
         or re.fullmatch(r"https?://(?:[^@/]+@)?(?:127\.0\.0\.1|localhost)(?::\d+)?/git/([\w.-]+/[\w.-]+)", u))
    return m.group(1) if m else None


def _gh_api(path):
    env = dict(os.environ)
    if "GH_TOKEN" not in env and env.get("GITHUB_TOKEN"):
        env["GH_TOKEN"] = env["GITHUB_TOKEN"]
    try:
        r = subprocess.run(["gh", "api", path], capture_output=True, text=True, env=env, timeout=60)
    except (OSError, subprocess.TimeoutExpired) as e:
        return None, str(e)
    if r.returncode:
        return None, (r.stderr or r.stdout).strip()[-300:]
    try:
        return json.loads(r.stdout), None
    except ValueError as e:
        return None, f"GitHub's answer is not JSON ({e})"


def github_merge_gate(repo_dir, path, kind="roots", at=None):
    """The weaker human gate a run may choose (`run.json` `human_gate: github-merge`): the last
    commit that changed `path` is one plain commit, touching only the gate's files, that GitHub
    made and signed when a pull request was merged (committer web-flow, verified). It shows
    that an account with merge rights merged it; it cannot tell a person from an agent holding
    that person's token, which is why the driving agent must never merge such a PR. A good
    local signature (%G? = G) is accepted too. Returns (ok, why)."""
    sha, sig, why = _last_gate_commit(repo_dir, path, kind, at)
    if sha is None:
        return False, why
    if sig == "G":
        return True, f"signed commit {sha[:12]}"
    repo = _github_repo(repo_dir)
    if not repo:
        return False, "cannot tell which GitHub repository this is (no origin, no GITHUB_REPOSITORY)"
    c, err = _gh_api(f"repos/{repo}/commits/{sha}")
    if c is None:
        return False, f"commit {sha[:12]}: GitHub could not be asked ({err})"
    v = c.get("commit", {}).get("verification", {})
    if not (v.get("verified") and v.get("reason") == "valid" and (c.get("committer") or {}).get("login") == "web-flow"):
        return False, f"commit {sha[:12]} was not made and signed by GitHub (verification {v.get('reason')})"
    prs, err = _gh_api(f"repos/{repo}/commits/{sha}/pulls")
    merged = [p for p in (prs or []) if p.get("merged_at") and p.get("merge_commit_sha") == sha]
    if not merged:
        return False, f"commit {sha[:12]} is not the merge of a pull request ({err or 'none found'})"
    n = merged[0]["number"]
    pr, err = _gh_api(f"repos/{repo}/pulls/{n}")
    info, err2 = _gh_api(f"repos/{repo}")
    if pr is None or info is None:
        return False, f"pull request #{n}: GitHub could not be asked ({err or err2})"
    if pr.get("base", {}).get("ref") != info.get("default_branch"):
        return False, f"pull request #{n} was merged into {pr.get('base', {}).get('ref')}, not the default branch"
    if (pr.get("head") or {}).get("sha") == sha:
        return False, f"pull request #{n} was not merged by GitHub (its merge commit is its own head, {sha[:12]})"
    files, err = _gh_api(f"repos/{repo}/pulls/{n}/files?per_page=100")
    if files is None:
        return False, f"pull request #{n}: its files could not be read ({err})"
    top = os.path.realpath(subprocess.run(["git", "-C", repo_dir, "rev-parse", "--show-toplevel"],
                                          capture_output=True, text=True).stdout.strip())
    outside = outside_gate([f["filename"] for f in files], os.path.relpath(os.path.realpath(repo_dir), top), kind)
    if outside:
        return False, f"pull request #{n} touches {outside}, outside what a {kind} gate may touch"
    who = (pr.get("merged_by") or {}).get("login", "?")
    return True, f"squash merge of pull request #{n} by {who} on GitHub (commit {sha[:12]}, signed by GitHub)"
