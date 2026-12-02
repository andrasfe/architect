"""Deterministic gates. Each returns a dict with a "status"; none of them uses judgement.

Statuses: "pass" / "fail" (the gate ran), "refuted" (HotSpot found a counterexample),
"unavailable" (the gate needs a jvm2lean capability this machine or pin lacks; see
jvm2lean.py). Only "fail" and "refuted" reject; "unavailable" leaves the obligation at G1.
"""
import os
import re
import subprocess
import zipfile

from architect import canon, hotspot, jvm2lean

# ---------------------------------------------------------------- forbidden constructs
# The textual half of jvm2lean's trust rule, the same list as its scripts/forbid.py (the
# kernel-level half, `lake exe audit`, runs with the Lean gates when they are available).
FORBIDDEN = ["sorry", "admit", "axiom", "native_decide", "bv_decide", "ofReduceBool", "trustCompiler",
             "implemented_by", "extern", "csimp", "unsafe", "opaque"]
_FORBID = re.compile(r"(?<![\w.'])(" + "|".join(FORBIDDEN) + r")(?![\w'])")


def strip_lean(text):
    """Remove comments (nested block comments, line comments) and string literals."""
    out, i, n, depth = [], 0, len(text), 0
    while i < n:
        if text.startswith("/-", i):
            depth += 1
            i += 2
        elif depth and text.startswith("-/", i):
            depth -= 1
            i += 2
        elif depth:
            out.append("\n" if text[i] == "\n" else "")
            i += 1
        elif text.startswith("--", i):
            while i < n and text[i] != "\n":
                i += 1
        elif text[i] == '"':
            i += 1
            while i < n and text[i] != '"':
                i += 2 if text[i] == "\\" else 1
            i += 1
            out.append('""')
        else:
            out.append(text[i])
            i += 1
    return "".join(out)


def forbid(paths, base):
    bad = []
    for p in sorted(paths):
        code = strip_lean(canon.read_text(p))
        for ln, line in enumerate(code.split("\n"), 1):
            for m in _FORBID.finditer(line):
                before = line[:m.start()]
                if m.group(1) == "opaque" and (before.rstrip().endswith("|") or before.endswith("«")):
                    continue
                bad.append(f"{os.path.relpath(p, base)}:{ln}: forbidden `{m.group(1)}`")
    return {"status": "fail" if bad else "pass", "files": len(paths), "violations": bad}


# ---------------------------------------------------------------- statements and digests

_IMPORT = re.compile(r"^\s*import\s+(\S+)", re.M)


def statement_files(base, stmt):
    """The statement's Lean file and the architect Lean files it depends on. Every import must
    be either jvm2lean's trusted model (JVM.*), Lean's own library, or a listed dependency.
    A statement may not import generated code (Gen.*): it may not mention one program."""
    files = [stmt["lean"]] + list(stmt.get("depends", []))
    problems = []
    allowed_modules = {os.path.splitext(d)[0].replace("/", ".").split("lean.", 1)[-1] for d in stmt.get("depends", [])}
    for f in files:
        for mod in _IMPORT.findall(canon.read_text(os.path.join(base, f))):
            top = mod.split(".")[0]
            if top == "Gen":
                problems.append(f"{f}: imports generated code {mod}: a frozen statement may not mention a particular program")
            elif top in ("JVM", "Init", "Std", "Lean"):
                continue
            elif not any(mod.endswith(a.split(".")[-1]) for a in allowed_modules):
                problems.append(f"{f}: imports {mod}, which is not a listed dependency")
    return files, problems


def statement_digest(base, files, pin):
    """Interim statement digest (gap G-5, architect side): SHA-256 over the normalised source of
    the statement and every architect Lean file it depends on, plus the jvm2lean pin. It is
    conservative: any textual change, even to a comment, changes it, so no change can slip
    through. It will be replaced by the digest of the elaborated term (DESIGN.md §6.1) when a
    Lean backend is available; the kind is recorded so that switch is explicit."""
    return canon.digest_obj({
        "kind": "source-closure-v1",
        "jvm2lean": pin["commit"],
        "files": {f: canon.sha256_text(canon.normalized_text(os.path.join(base, f))) for f in sorted(files)},
    })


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
        code = strip_lean(canon.read_text(os.path.join(base, f)))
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
        parts = [q for q in e["quote"].split(" … ")]
        if all(_norm(q) in _norm(window) for q in parts):
            results[e["id"]] = "ok"
        else:
            bad.append(f"{e['id']}: quote not found at {e['file']}:{a}-{b}")
    return {"status": "fail" if bad else "pass", "entries": results, "violations": bad, "unavailable": unavailable}


# ---------------------------------------------------------------- bytecode shape

def _is_jdk(owner):
    return owner.startswith(("java.", "javax.", "jdk.", "sun."))


def references_only(classes_dir, classes, allowed, methods=None, what="code"):
    """Every class `classes` (or the given methods of them) refers to is a JDK class, or in
    `allowed`. This is how 'glue calls nothing but its children's interfaces' and 'a leaf does
    not call old code' are checked: on class files, mechanically (DESIGN.md §5.2)."""
    bad = []
    for cls in sorted(classes):
        ms = None if methods is None else methods.get(cls)
        for method, owner in sorted(hotspot.references(classes_dir, cls, ms)):
            if owner == "java.lang.invoke.<indy>":
                bad.append(f"{cls}.{method}: invokedynamic is not allowed in {what} in this slice")
            elif not _is_jdk(owner) and owner not in allowed and owner.split("$")[0] not in allowed:
                bad.append(f"{cls}.{method}: refers to {owner}, which {what} may not use")
    return {"status": "fail" if bad else "pass", "violations": bad}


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
    """A Lean or model gate. Runs only if the pinned jvm2lean provides what it needs; until the
    gate is wired to those capabilities it reports 'unavailable' either way (never a guess)."""
    ok, _ = jvm2lean.gate_status(gate)
    r = jvm2lean.unavailable(gate)
    if ok:
        r["missing"] = []
        r["note"] = "capabilities present; this gate is not wired in architect yet"
    return r


def git_human_gate(repo_dir, path):
    """The last commit that changed `path` must be signed (git %G? = G or U) and touch only that
    file (DESIGN.md §16.5). Returns (ok, why)."""
    r = subprocess.run(["git", "-C", repo_dir, "log", "-1", "--format=%H %G?", "--", path],
                       capture_output=True, text=True)
    if r.returncode or not r.stdout.strip():
        return False, f"{path} is not committed"
    sha, sig = r.stdout.split()
    if sig not in ("G", "U"):
        return False, f"commit {sha[:12]} that last changed {os.path.basename(path)} is not signed (git %G? = {sig})"
    files = subprocess.run(["git", "-C", repo_dir, "show", "--name-only", "--format=", sha],
                           capture_output=True, text=True).stdout.split()
    top = subprocess.run(["git", "-C", repo_dir, "rev-parse", "--show-toplevel"], capture_output=True, text=True).stdout.strip()
    want = os.path.relpath(os.path.abspath(path), top)
    if files != [want]:
        return False, f"commit {sha[:12]} touches {files}, a human gate commit must touch only {want}"
    return True, f"signed commit {sha[:12]}"
