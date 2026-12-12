"""Lean in the loop (DESIGN.md §17.18): statements that elaborate, and leaf proofs the kernel checks.

A run that sets `"lean": "checked"` in run.json holds its Lean files to more than the textual
trust rule (gates.forbid):

* **elaborate**: every root statement and every node contract is compiled by Lean against the
  pinned jvm2lean's model (`JVM`) and architect's own library (`lean/ArchLib*`). It must define
  `Stmt.body : Architect.World → JVM.Heap → Prop`. A file imports `JVM...`, architect's library
  `ArchLib...` (lean/ArchLib, namespace `Architect`) and the files it lists under `depends`, each
  as `Architect.<file stem>` (gates.statement_files). So a statement means one thing, whichever
  directory it is in.
* **prove** (a leaf with `"proof"` in its proposal): jvm2lean converts the leaf's classes, as they
  are in the hybrid, to Lean (`--package ArchH`). architect writes a table that maps each entry
  of the node to its converted method (module `Table`). The proof file must prove
  `Architect.HoldsOnCode Stmt.body Code.table Code.entries`: the contract holds in every heap,
  for every input, in every program in which the node's entries run as that bytecode does. The
  kernel checks it, and it may use only Lean's three standard axioms. `Architect.holds_of_code`
  carries it over to the hybrid when each entry is a static method whose code names no other
  class, method or field, in a class that needs no initialisation. architect checks that on the
  class files and on the converted code before it grants anything. A proved leaf contract is G4.

Everything is compiled with `lean -o` straight, with LEAN_PATH set: no lake, no network. Results
are cached under $ARCHITECT_CACHE/lean by the digest of every input.
"""
import os
import re
import shutil
import subprocess
import tempfile

from architect import canon, gates, jvm2lean

LIB_DIR = os.path.join(jvm2lean.REPO_ROOT, "lean")
LIB_MODULES = ["ArchLib/Basic", "ArchLib/Obs", "ArchLib/Tactics", "ArchLib/Recorded", "ArchLib"]
STD_AXIOMS = {"propext", "Classical.choice", "Quot.sound"}
BODY_TYPE = "Architect.World → JVM.Heap → Prop"
TIMEOUT = int(os.environ.get("ARCHITECT_LEAN_SECONDS", "1800"))
# memos follow the checker's own code and the trust rule it applies (gates.forbid)
CODE = canon.digest_obj([canon.sha256_file(os.path.abspath(__file__)), canon.sha256_file(gates.__file__)])[:12]
# instructions whose operands are numbers the converter gives classes, methods or fields: a
# method using one means something else in another program (DESIGN.md §3.2)
ID_INSTRS = ("getstatic", "putstatic", "getfield", "putfield", "invokestatic", "invokespecial",
             "invokevirtual", "invokeinterface", "invokedynamic", "new", "anewarray", "multianewarray",
             "checkcast", "instanceof", "ldc_class")


class LeanError(Exception):
    """Lean or jvm2lean's converter is missing or broken on this machine (not a rejection)."""


def enabled(run):
    return run.config.get("lean") == "checked"


def lean_bin():
    return shutil.which("lean")


def available():
    """(ok, why): Lean of the checkout's toolchain, and the checkout's model built."""
    root = jvm2lean.checkout_dir()
    if not root or not os.path.isdir(root):
        return False, "no jvm2lean checkout at the pin (scripts/setup-jvm2lean.sh)"
    head = jvm2lean._head(root)
    if head != jvm2lean.pin()["commit"]:
        return False, (f"the jvm2lean checkout {root} is at {str(head)[:12]}, not at the run's pin "
                       f"{jvm2lean.pin()['commit'][:12]} (JVM2LEAN_COMMIT=... scripts/setup-jvm2lean.sh)")
    dirty = subprocess.run(["git", "-C", root, "status", "--porcelain", "--untracked-files=no"],
                           capture_output=True, text=True).stdout.strip()
    if dirty:
        return False, f"the jvm2lean checkout {root} has local changes: the model must be the pin's"
    if not lean_bin():
        return False, "lean is not on PATH (SETUP_LEAN=1 scripts/setup-jvm2lean.sh, then its env file)"
    want = canon.read_text(os.path.join(root, "lean-toolchain")).strip().rsplit(":", 1)[-1].lstrip("v")
    have = subprocess.run([lean_bin(), "--version"], capture_output=True, text=True).stdout
    if want not in have:
        return False, f"lean on PATH is {have.strip()[:60]}; the checkout needs {want}"
    if not os.path.exists(os.path.join(root, ".lake", "build", "lib", "lean", "JVM.olean")):
        return False, "the checkout's JVM library is not built (scripts/setup-jvm2lean.sh)"
    return True, "ok"


def _need():
    ok, why = available()
    if not ok:
        raise LeanError(why)
    return jvm2lean.checkout_dir()


def _run_lean(args, path, cwd):
    env = {**os.environ, "LEAN_PATH": os.pathsep.join(path)}
    try:
        r = subprocess.run([lean_bin()] + args, capture_output=True, text=True, cwd=cwd, env=env, timeout=TIMEOUT)
    except subprocess.TimeoutExpired:
        return 1, f"lean did not finish in {TIMEOUT} s"
    return r.returncode, (r.stdout + r.stderr)


def _compile(src_root, modules, out, path):
    """Compile `modules` (relative paths without .lean, in dependency order) from src_root into
    out. Returns (ok, messages)."""
    for m in modules:
        os.makedirs(os.path.dirname(os.path.join(out, m)) or out, exist_ok=True)
        code, msg = _run_lean(["-o", os.path.join(out, m + ".olean"), os.path.join(src_root, m + ".lean")],
                              path + [out], src_root)
        if code:
            return False, f"{m.replace('/', '.')}: " + _errors(msg)
    return True, ""


def _errors(msg):
    lines = [l for l in msg.splitlines() if "error" in l or l.startswith("  ")]
    return "\n".join((lines or msg.splitlines())[:40])[-4000:]


def _lean_root():
    return os.path.join(_need(), ".lake", "build", "lib", "lean")


def library(cache):
    """architect's Lean library, compiled against the pinned model; returns its output dir."""
    root = _need()
    files = {m: canon.sha256_file(os.path.join(LIB_DIR, m + ".lean")) for m in LIB_MODULES}
    key = canon.digest_obj([jvm2lean.pin()["commit"], files, _version()])[:20]
    out = os.path.join(cache, "lean", "lib", key)
    if not os.path.exists(os.path.join(out, "ArchLib.olean")):
        work = out + ".part"
        shutil.rmtree(work, ignore_errors=True)
        os.makedirs(work)
        ok, msg = _compile(LIB_DIR, LIB_MODULES, work, [os.path.join(root, ".lake", "build", "lib", "lean")])
        if not ok:
            shutil.rmtree(work, ignore_errors=True)
            raise LeanError("architect's Lean library does not compile against the pinned jvm2lean:\n" + msg)
        shutil.rmtree(out, ignore_errors=True)
        os.replace(work, out)
    return out


def _version():
    return subprocess.run([lean_bin(), "--version"], capture_output=True, text=True).stdout.strip()


_IMPORT = re.compile(r"^\s*import\s+(.+)$", re.M)


def imports(text):
    out = []
    for m in _IMPORT.finditer(gates.strip_lean(text)):
        out += m.group(1).split()
    return out


def _stage(base, lean_rel, depends):
    """Write the statement and its depends into a fresh source root: depends as
    Architect/<stem>.lean, the statement as Main.lean. Returns (root, modules in dependency order) or raises ValueError."""
    root = tempfile.mkdtemp(prefix="architect-lean-")
    os.makedirs(os.path.join(root, "Architect"))
    texts, stems = {}, {}
    for d in depends:
        stem = os.path.splitext(os.path.basename(d))[0]
        if not re.fullmatch(r"[A-Za-z][A-Za-z0-9_]*", stem):
            raise ValueError(f"{d}: a Lean file's name must be a Lean identifier")
        if stem in stems:
            raise ValueError(f"{d} and {stems[stem]} have the same name; depends are imported as Architect.<name>")
        stems[stem] = d
        texts[f"Architect/{stem}"] = canon.read_text(os.path.join(base, d))
    texts["Main"] = canon.read_text(os.path.join(base, lean_rel))
    for m, t in texts.items():
        with open(os.path.join(root, m + ".lean"), "w", encoding="utf-8") as f:
            f.write(t)
    order = _order(texts, set(texts))
    return root, order


def _order(texts, local):
    """Modules in an order where each comes after the local modules it imports (`local`: every
    module of the source root, compiled or to compile)."""
    out, seen = [], set()

    def visit(m, stack):
        if m in seen:
            return
        if m in stack:
            raise ValueError(f"import cycle through {m}")
        for i in imports(texts[m]):
            dep = i.replace(".", "/")
            if dep in texts:
                visit(dep, stack | {m})
            elif dep in local:
                pass
            elif not (i == "JVM" or i.startswith("JVM.") or i == "ArchLib" or i.startswith("ArchLib.")):
                raise ValueError(f"{m}: imports {i}; a statement may import JVM, ArchLib and its depends (as Architect.<name>)")
        seen.add(m)
        out.append(m)
    for m in sorted(texts):
        visit(m, frozenset())
    return out


def elaborate(cache, base, lean_rel, depends):
    """Gate elaborate for one statement. {"status": "elaborated"|"fail", ...}; LeanError when
    this machine cannot run Lean."""
    lib = library(cache)
    try:
        key = canon.digest_obj(["elaborate-v1", CODE, jvm2lean.pin()["commit"], lib, lean_rel, list(depends),
                                canon.sha256_file(os.path.join(base, lean_rel)),
                                [canon.sha256_file(os.path.join(base, d)) for d in depends]])[:24]
    except FileNotFoundError as e:
        return {"status": "fail", "why": f"missing file: {e.filename}"}
    memo = os.path.join(cache, "lean", "elaborate", key + ".json")
    if os.path.exists(memo):
        return canon.load(memo)
    viol = gates.forbid([os.path.join(base, lean_rel)] + [os.path.join(base, d) for d in depends], base)
    if viol["violations"]:
        return {"status": "fail", "why": viol["violations"]}
    try:
        root, order = _stage(base, lean_rel, depends)
    except ValueError as e:
        return {"status": "fail", "why": str(e)}
    chk = tempfile.mkdtemp(prefix="architect-elab-check-")
    try:
        out = os.path.join(root, ".out")
        ok, msg = _compile(root, order, out, [_lean_root(), lib])
        if ok:
            # the check is written only now, apart from the files it checks, and reads the
            # compiled environment, not the files' text
            text, nonce = _check_file(["ArchLib", "Main"], "Stmt.body", _WANT["body"],
                                      ["Stmt.body", "Architect.World", "JVM.Heap"])
            with open(os.path.join(chk, "Check.lean"), "w", encoding="utf-8") as f:
                f.write(text)
            code, cmsg = _run_lean([os.path.join(chk, "Check.lean")], [_lean_root(), lib, out], chk)
            got = None if code else _read_check(cmsg, nonce)
            mods = {"Main"} | {"Architect." + os.path.splitext(os.path.basename(d))[0] for d in depends}
            if got is None:
                res = {"status": "fail", "why": "Stmt.body is not a " + BODY_TYPE + ":\n" + _errors(cmsg)}
            elif (got[0].get("Stmt.body") not in mods or not got[0].get("Architect.World", "").startswith("ArchLib")
                  or not _in_model(got[0].get("JVM.Heap"))):
                res = {"status": "fail", "why": f"Stmt.body or its type comes from elsewhere: {got[0]}"}
            elif got[1] - STD_AXIOMS:
                res = {"status": "fail", "why": f"Stmt.body depends on axioms {sorted(got[1] - STD_AXIOMS)}"}
            else:
                res = {"status": "elaborated"}
        else:
            res = {"status": "fail", "why": msg}
    finally:
        shutil.rmtree(root, ignore_errors=True)
        shutil.rmtree(chk, ignore_errors=True)
    os.makedirs(os.path.dirname(memo), exist_ok=True)
    canon.dump(memo, res)
    return res


def _oleans(dirs):
    """Digest of every compiled module under dirs."""
    out = {}
    for d in dirs:
        for r, _, fs in os.walk(d):
            for f in fs:
                if f.endswith((".olean", ".ilean")):
                    p = os.path.join(r, f)
                    out[p] = canon.sha256_file(p)
    return out


def _in_model(mod):
    return bool(mod) and (mod == "JVM" or mod.startswith("JVM."))


_WANT = {
    "body": "Expr.forallE `w (mkConst ``Architect.World) "
            "(Expr.forallE `h (mkConst ``JVM.Heap) (mkSort Level.zero) .default) .default",
    "holds": "mkApp3 (mkConst ``Architect.HoldsOnCode) (mkConst `Stmt.body) (mkConst `Code.table) "
             "(mkConst `Code.entries)",
}


def _check_file(imports_, name, want, names):
    """A check, run inside Lean on the compiled modules, that does not parse anything the
    checked files wrote: it looks `name` up in the environment, compares its type with the
    expression `want` built from constant names, and reports the module each of `names` comes
    from and the axioms `name` depends on. Every line it reports carries a fresh nonce, which
    the checked files, compiled before it existed, cannot print."""
    nonce = os.urandom(8).hex()
    body = "\n".join([
        "import Lean", *[f"import {m}" for m in imports_],
        "open Lean Elab Command Meta in",
        "run_cmd liftTermElabM do",
        "  let env ← getEnv",
        "  let origin (n : Name) : String := match env.getModuleIdxFor? n with",
        "    | some i => (env.header.moduleNames[i.toNat]!).toString",
        "    | none => \"-\"",
        f"  let some ci := env.find? `{name} | throwError \"architect: no {name}\"",
        f"  let want := {want}",
        f"  unless ← isDefEq ci.type want do throwError m!\"architect: {name} has type {{ci.type}}\"",
        f"  for n in [{', '.join('`' + n for n in names)}] do",
        f"    logInfo m!\"architect-{nonce}-origin {{n}} {{origin n}}\"",
        f"  let ax ← collectAxioms `{name}",
        f"  logInfo m!\"architect-{nonce}-axioms {{ax.toList}}\"",
        f"  logInfo \"architect-{nonce}-ok\"", ""])
    return body, nonce


def _read_check(msg, nonce):
    """(origins, axioms) from a check's messages, or None when it did not finish."""
    if f"architect-{nonce}-ok" not in msg:
        return None
    origins = dict(re.findall(r"architect-" + nonce + r"-origin (\S+) (\S+)", msg))
    m = re.search(r"architect-" + nonce + r"-axioms \[([^\]]*)\]", msg)
    if not m:
        return None
    return origins, {a.strip() for a in m.group(1).split(",") if a.strip()}


# ---------------------------------------------------------------------------------- leaf proofs

def jvm_name(entry):
    """architect's entry `a.b.C.m(desc)ret` -> jvm2lean's `a/b/C.m:(desc)ret`."""
    head, desc = entry.split("(", 1)
    owner, name = head.rsplit(".", 1)
    return f"{owner.replace('.', '/')}.{name}:({desc}"


def _converted_methods(code_text):
    """{jvm2lean method name: (namespace path, code block text)} from a generated Code file."""
    out = {}
    for m in re.finditer(r'namespace («[^»]*»|\S+)\n/-- Bytecode of `([^`]+)`. -/\ndef code : Array JVM.Instr := #\[(.*?)\]\ndef method : JVM.Method := (.*?)\n',
                         code_text, re.S):
        out[m.group(2)] = (m.group(1), m.group(3), m.group(4))
    return out


def prove_leaf(cache, run_dir, contract, proof, classes_dir, leaf_classes, entries, class_info):
    """Gate prove for a leaf. contract: {"lean", "depends"} (run-relative); proof: {"lean",
    "depends"?} (run-relative); classes_dir: the hybrid's classes; leaf_classes: the leaf's
    classes (dotted); entries: the node's interface (architect form); class_info: {cls: {"static_fields":
    n, "clinit": bool, "super": name, "interfaces": [..], "static": {entry: bool}}} read from the
    class files. Returns {"status": "proved"|"fail"|"unavailable", ...}."""
    why = []
    by_cls = {}
    for e in entries:
        owner = e.split("(", 1)[0].rsplit(".", 1)[0]
        by_cls.setdefault(owner, []).append(e)
    for owner, es in sorted(by_cls.items()):
        ci = class_info.get(owner)
        if ci is None:
            why.append(f"{owner}: not one of the leaf's classes")
            continue
        if ci["clinit"] or ci["static_fields"] or ci["super"] != "java.lang.Object" or ci["interfaces"]:
            why.append(f"{owner}: has static state, a superclass or interfaces (its initialisation may do "
                       "something, so a proof about its bytecode does not carry over: DESIGN.md §17.18)")
        for e in es:
            if not ci["static"].get(e):
                why.append(f"{e}: not a static method (instance entries are not proved yet: §17.18)")
    if why:
        return {"status": "unavailable", "why": why}
    lib = library(cache)
    root = jvm2lean.checkout_dir()
    key = canon.digest_obj(["prove-v1", CODE, jvm2lean.pin()["commit"], lib, contract, proof,
                            {c: canon.sha256_file(os.path.join(classes_dir, *c.split(".")) + ".class") for c in leaf_classes},
                            [canon.sha256_file(os.path.join(run_dir, f)) for f in
                             [contract["lean"]] + contract.get("depends", []) + [proof["lean"]] + proof.get("depends", [])],
                            sorted(entries)])[:24]
    memo = os.path.join(cache, "lean", "prove", key + ".json")
    if os.path.exists(memo):
        return canon.load(memo)
    work = tempfile.mkdtemp(prefix="architect-prove-")
    try:
        res = _prove(work, root, lib, run_dir, contract, proof, classes_dir, leaf_classes, entries)
    finally:
        shutil.rmtree(work, ignore_errors=True)
    os.makedirs(os.path.dirname(memo), exist_ok=True)
    canon.dump(memo, res)
    return res


def _prove(work, root, lib, run_dir, contract, proof, classes_dir, leaf_classes, entries):
    # 1. the leaf's classes, as compiled in the hybrid, converted by the pinned converter
    cls_in = os.path.join(work, "classes")
    for c in leaf_classes:
        src = os.path.join(classes_dir, *c.split(".")) + ".class"
        dst = os.path.join(cls_in, *c.split(".")) + ".class"
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copyfile(src, dst)
    conv = os.path.join(work, "conv")
    os.makedirs(conv)
    from architect import model
    lift = "^(" + "|".join(re.escape(c.replace(".", "/")) + r"\." for c in leaf_classes) + ")"
    cmd = [model.jdk_bin("java"), "-Xmx6g", "-XX:ActiveProcessorCount=3",
           "--add-exports", "java.base/jdk.internal.classfile.components=ALL-UNNAMED",
           "--add-opens", "java.base/java.lang=ALL-UNNAMED", "--add-opens", "java.base/java.lang.reflect=ALL-UNNAMED",
           "--add-opens", "java.base/java.lang.invoke=ALL-UNNAMED",
           "-cp", os.path.join(root, "out", "tools"), "jvm2lean.Main", "convert", cls_in, conv, "architect-leaf",
           "--lift-only", lift, "--package", "ArchH"]
    r = subprocess.run(cmd, capture_output=True, text=True, env=model._env(), timeout=TIMEOUT)
    if r.returncode:
        raise LeanError("jvm2lean's converter failed on the leaf's classes:\n" + (r.stdout + r.stderr)[-3000:])
    pkg = os.path.join(conv, "ArchH")
    # 2. each entry's converted method, and the check that its code names no program id
    table, mods, bad = [], set(), []
    for e in sorted(entries):
        jn = jvm_name(e)
        owner = jn.split(".", 1)[0]
        stem = owner.replace("/", "_").replace("$", "_S_")
        code_file = os.path.join(pkg, "Code", stem + ".lean")
        if not os.path.exists(code_file):
            return {"status": "fail", "why": f"{e}: the converter wrote no code for {owner}"}
        ms = _converted_methods(canon.read_text(code_file))
        if jn not in ms:
            return {"status": "fail", "why": f"{e}: not among the converted methods of {owner}"}
        ns, code, meth = ms[jn]
        used = sorted({i for i in ID_INSTRS if re.search(r"\." + i + r"\b", code)})
        if re.search(r"\.unsupported\b", code) or "code_p" in meth:
            bad.append(f"{e}: its code has instructions the model cannot run (or is split into parts); "
                       "a proof about it could hold vacuously (§17.18)")
        if used or "handlers" in meth:
            bad.append(f"{e}: its code uses {used or 'exception handlers'}, which name classes, methods or fields by "
                       "the converter's numbers; a proof about it would not carry over to the hybrid (§17.18)")
        table.append((jn, f"ArchH.{stem}.{ns}.method"))
        mods.add(stem)
    if bad:
        return {"status": "unavailable", "why": bad}
    # 3. the source root: converted modules, the table, the contract, the proof, the check
    src = os.path.join(work, "src")
    os.makedirs(os.path.join(src, "ArchH", "Code"))
    os.makedirs(os.path.join(src, "ArchH", "Lift"))
    os.makedirs(os.path.join(src, "Architect"))
    order = []
    for stem in sorted(mods):
        for part in ("Code", "Lift"):
            f = os.path.join(pkg, part, stem + ".lean")
            if os.path.exists(f):
                shutil.copyfile(f, os.path.join(src, "ArchH", part, stem + ".lean"))
                order.append(f"ArchH/{part}/{stem}")
    tbl = ["import ArchLib"] + [f"import ArchH.Code.{s}" for s in sorted(mods)]
    tbl += ["", "namespace Code", "/-- Each entry of the node, and the method the leaf's bytecode has for it. -/",
            "def table : String → Option JVM.Method"]
    tbl += [f"  | {canon.json.dumps(jn)} => some {ref}" for jn, ref in table]
    tbl += ["  | _ => none", "", "def entries : List String := [" + ", ".join(canon.json.dumps(jn) for jn, _ in table) + "]",
            "end Code", ""]
    with open(os.path.join(src, "Table.lean"), "w", encoding="utf-8") as f:
        f.write("\n".join(tbl))
    cstems = {os.path.splitext(os.path.basename(d))[0] for d in contract.get("depends", [])}
    pstems = [os.path.splitext(os.path.basename(d))[0] for d in proof.get("depends", [])]
    clash = sorted((cstems & set(pstems)) | {x for x in pstems if pstems.count(x) > 1})
    if clash:
        return {"status": "fail", "why": f"the proof's depends {clash} have the names of other depends; rename them"}
    texts = {}
    for d in contract.get("depends", []) + proof.get("depends", []):
        stem = os.path.splitext(os.path.basename(d))[0]
        texts[f"Architect/{stem}"] = canon.read_text(os.path.join(run_dir, d))
    texts["Contract"] = canon.read_text(os.path.join(run_dir, contract["lean"]))
    texts["Proof"] = canon.read_text(os.path.join(run_dir, proof["lean"]))
    viol = gates.forbid([os.path.join(run_dir, f) for f in [proof["lean"]] + proof.get("depends", [])
                         + [contract["lean"]] + contract.get("depends", [])], run_dir)
    if viol["violations"]:
        return {"status": "fail", "why": viol["violations"]}
    # the proof may not (re)define what it is checked against: Stmt (the contract), Code (the
    # table), Architect (ArchLib), ArchH (the converted code), JVM (the model)
    for d in [proof["lean"]] + proof.get("depends", []):
        t = canon.read_text(os.path.join(run_dir, d))
        hit = re.search(r"^\s*namespace\s+(_root_\.)?(Stmt|Code|Architect|ArchH|JVM)\b|"
                        r"\b(def|theorem|lemma|abbrev|instance|structure|inductive|class|opaque|axiom|example|noncomputable\s+def)"
                        r"\s+(_root_\.)?(Stmt|Code|Architect|ArchH|JVM)\.", t, re.M)
        if hit:
            return {"status": "fail", "why": f"{d}: declares into a namespace it is checked against ({hit.group(0).strip()}); "
                                              "a proof's own declarations go in its own namespace (e.g. Proof)"}
    for m, t in texts.items():
        with open(os.path.join(src, m + ".lean"), "w", encoding="utf-8") as f:
            f.write(t)
    local = set(texts) | {"Table"} | {f"ArchH/{p}/{s}" for s in mods for p in ("Code", "Lift")}
    for m in texts:
        for i in imports(texts[m]):
            dep = i.replace(".", "/")
            if dep not in local and not any(i == p or i.startswith(p + ".") for p in ("JVM", "ArchLib")):
                return {"status": "fail", "why": f"{m}: imports {i}; a proof may import JVM, ArchLib, Contract, "
                                                  "Table, ArchH.Code.*, ArchH.Lift.* and its depends (Architect.<name>)"}
    try:
        rest = _order({**texts, "Table": "\n".join(tbl)}, local)
    except ValueError as e:
        return {"status": "fail", "why": str(e)}
    rest = [m for m in rest if m not in order]
    trusted = order + [m for m in rest if m in ("Table", "Contract") or m.split("/")[-1] in cstems and m.startswith("Architect/")]
    proofs = [m for m in rest if m not in trusted]
    out = os.path.join(work, "out")
    # what the proof is checked against compiles first; its outputs (and the library's) must be
    # the same bytes after the proof's files have compiled
    ok, msg = _compile(src, trusted, out, [_lean_root(), lib])
    if not ok:
        return {"status": "fail", "why": msg}
    before = _oleans([out, lib])
    ok, msg = _compile(src, proofs, out, [_lean_root(), lib])
    if not ok:
        return {"status": "fail", "why": msg}
    # the check is written only now, in a directory of its own, after every file it checks has
    # compiled; it reads the compiled environment (not the files' text): Proof.holds must have
    # the contract's type, built from the names Stmt.body (from the contract), Code.table and
    # Code.entries (from the table) and Architect.HoldsOnCode (from ArchLib)
    chk = os.path.join(work, "check")
    os.makedirs(chk)
    text, nonce = _check_file(["ArchLib", "Contract", "Table", "Proof"], "Proof.holds", _WANT["holds"],
                              ["Proof.holds", "Stmt.body", "Code.table", "Code.entries", "Architect.HoldsOnCode"])
    with open(os.path.join(chk, "Check.lean"), "w", encoding="utf-8") as f:
        f.write(text)
    code, msg = _run_lean([os.path.join(chk, "Check.lean")], [_lean_root(), lib, out], chk)
    got = None if code else _read_check(msg, nonce)
    changed = sorted(k for k, v in _oleans([out, lib]).items() if before.get(k, v) != v)
    if changed:
        return {"status": "fail", "why": f"compiling the proof changed what it is checked against: {changed}"}
    if got is None:
        return {"status": "fail", "why": "the proof does not prove the leaf's contract "
                                          "(Proof.holds : Architect.HoldsOnCode Stmt.body Code.table Code.entries):\n" + _errors(msg)}
    origins, ax = got
    want = {"Stmt.body": {"Contract"} | {"Architect." + c for c in cstems}, "Code.table": {"Table"},
            "Code.entries": {"Table"}, "Architect.HoldsOnCode": {"ArchLib.Basic"}}
    off = {n: origins.get(n) for n, ok_ in want.items() if origins.get(n) not in ok_}
    if off:
        return {"status": "fail", "why": f"the names the proof is checked against come from elsewhere: {off}"}
    if ax - STD_AXIOMS:
        return {"status": "fail", "why": f"the proof depends on axioms {sorted(ax - STD_AXIOMS)}"}
    return {"status": "proved", "theorem": "Proof.holds : Architect.HoldsOnCode Stmt.body Code.table Code.entries",
            "axioms": sorted(ax), "entries": [jn for jn, _ in table], "kernel": _version(),
            "jvm2lean": jvm2lean.pin()["commit"]}
