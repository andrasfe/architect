"""The clean standalone tree of a finished run, and its check (DESIGN.md §17.8).

A run's state is not a deliverable: its code is spread over nodes/, glue rewrites are text
surgery applied at build time, and the old code the new structure no longer reaches is still
there. `architect assemble OUT` writes the system the tree describes as one plain source tree
and removes what nothing can reach, deterministically:

  1. export: every original source file with the frozen glue's method rewrites applied, and
     the new classes (glue, leaves, direct witnesses) beside them; nothing of the harness,
     the oracles or the run's state;
  2. prune: methods of top-level classes that the published API cannot reach (quality.live),
     when they are private, static, or package-private and override nothing; then package-
     private top-level classes nothing live names; then imports nothing uses. Constructors,
     fields and nested classes are kept (removing one can change what javac generates);
  3. repeat until nothing changes, compiling the tree alone (no original jar behind it) after
     every round, so a removal that breaks the build is caught at once.

The same run always gives the same tree, byte for byte; `assemble --check DIR` rebuilds it and
reports any difference, so a tree cannot be edited by hand and still claim to be the run's.

`architect check-tree DIR` compiles a tree alone and holds it to what the run proved of its
hybrids: every root case with the run's root oracles, compared with the original through the
boundary's observers; every published member of the original still published (drop_api
aside); no overridable hook bypassed; and the target's goals measured on the tree itself, with
dead code now a goal (0 removable dead methods).
"""
import os
import re
import shutil
import subprocess
import tempfile

from architect import architecture, canon, concerns, hotspot, quality

VERSION = "assemble-1"
SRC = os.path.join("src", "main", "java")


# ---------------------------------------------------------------- Java text, minimally lexed

def code_mask(text):
    """For each character: True when it is code (not in a comment, string or char literal)."""
    mask = [True] * len(text)
    i, n = 0, len(text)
    while i < n:
        c = text[i]
        if text.startswith("//", i):
            j = text.find("\n", i)
            j = n if j < 0 else j
            mask[i:j] = [False] * (j - i)
            i = j
        elif text.startswith("/*", i):
            j = text.find("*/", i + 2)
            j = n if j < 0 else j + 2
            mask[i:j] = [False] * (j - i)
            i = j
        elif c in "\"'":
            j = i + 1
            while j < n and text[j] != c:
                j += 2 if text[j] == "\\" else 1
            j = min(j + 1, n)
            mask[i:j] = [False] * (j - i)
            i = j
        else:
            i += 1
    return mask


def _line_starts(text):
    out = [0]
    for i, c in enumerate(text):
        if c == "\n":
            out.append(i + 1)
    return out


def _depths(text, mask):
    """Brace depth before each character (code braces only)."""
    d, out = 0, [0] * (len(text) + 1)
    for i, c in enumerate(text):
        out[i] = d
        if mask[i]:
            if c == "{":
                d += 1
            elif c == "}":
                d -= 1
    out[len(text)] = d
    return out


def _match_brace(text, mask, i):
    d = 0
    for j in range(i, len(text)):
        if not mask[j]:
            continue
        if text[j] == "{":
            d += 1
        elif text[j] == "}":
            d -= 1
            if d == 0:
                return j
    return None


def remove_method(text, name, first_line):
    """Remove the declaration of top-level member method `name` whose code starts at
    `first_line` (1-based, from the class file's LineNumberTable), with its Javadoc and
    annotations. Returns the new text, or None when the declaration cannot be found safely
    (then nothing is removed)."""
    mask = code_mask(text)
    starts = _line_starts(text)
    depth = _depths(text, mask)
    pat = re.compile(r"\b" + re.escape(name) + r"\s*\(")
    head = None
    for ln in range(min(first_line, len(starts)) - 1, -1, -1):
        a, b = starts[ln], starts[ln + 1] if ln + 1 < len(starts) else len(text)
        if depth[a] != 1:
            continue
        m = next((m for m in pat.finditer(text, a, b) if mask[m.start()]), None)
        if m:
            head = (ln, m.start())
            break
        if any(mask[k] and text[k] in ";}" for k in range(a, b)) and ln < first_line - 1:
            return None           # passed the end of the previous member: not found
    if head is None:
        return None
    ln, pos = head
    brace = next((k for k in range(pos, len(text)) if mask[k] and text[k] in "{;"), None)
    if brace is None or text[brace] != "{":
        return None
    end = _match_brace(text, mask, brace)
    if end is None:
        return None
    a = starts[ln]
    if text[a:pos].strip() and not re.match(r"^\s*[\w<>\[\],.?@$\s]*$", text[a:pos]):
        return None
    e = text.find("\n", end)
    e = len(text) if e < 0 else e + 1
    if text[end + 1:e].strip() and not text[end + 1:e].strip().startswith("//"):
        return None
    # Javadoc, comments and annotations right above belong to the method
    k = ln
    while k > 0:
        prev = text[starts[k - 1]:starts[k]].strip()
        if prev.startswith("@") or prev.startswith("*") or prev.startswith("/**") or prev.startswith("/*") \
                or prev.startswith("//") or prev.endswith("*/"):
            k -= 1
        else:
            break
    a = starts[k]
    # one blank line goes with it, so the file keeps its spacing
    if a > 0 and text[starts[k - 1]:a].strip() == "" and k - 1 >= 0:
        a = starts[k - 1]
    return text[:a] + text[e:]


def unused_imports(text):
    """Remove single-type imports whose simple name the rest of the file never uses."""
    lines = text.split("\n")
    body = "\n".join(l for l in lines if not l.startswith("import "))
    mask_body = code_mask(body)
    code = "".join(c if m else " " for c, m in zip(body, mask_body))
    javadoc = "".join(c for c, m in zip(body, mask_body) if not m)
    out = []
    for l in lines:
        m = re.match(r"^import\s+(?!static\b)([\w.]+)\.(\w+)\s*;\s*$", l)
        if m and not re.search(r"\b" + m.group(2) + r"\b", code) and not re.search(r"\b" + m.group(2) + r"\b", javadoc):
            continue
        out.append(l)
    return "\n".join(out)


# ---------------------------------------------------------------- export

def export(run, tree, plan, sources_dir, out):
    """Write the system a tree describes as a plain source tree under out/src/main/java."""
    res = {"original": [], "rewritten": [], "new": []}
    root = os.path.join(out, SRC)
    for dp, _, fs in sorted(os.walk(sources_dir)):
        for f in sorted(fs):
            if not f.endswith(".java"):
                continue
            src = os.path.join(dp, f)
            rel = os.path.relpath(src, sources_dir)
            cls = rel[:-5].replace(os.sep, ".")
            text = canon.read_text(src)
            if cls in plan["rewrites"]:
                text = hotspot.rewrite_methods(text, plan["rewrites"][cls])
                res["rewritten"].append(rel)
            else:
                res["original"].append(rel)
            _write(os.path.join(root, rel), text)
    for src in plan["sources"]:
        text = canon.read_text(src)
        m = re.search(r"^\s*package\s+([\w.]+)\s*;", text, re.M)
        rel = os.path.join(*(m.group(1).split(".") if m else []), os.path.basename(src))
        dst = os.path.join(root, rel)
        if os.path.exists(dst):
            raise concerns.ScanError(f"{rel}: a new class has the name of an original one")
        _write(dst, text)
        res["new"].append(rel)
    return {k: sorted(v) for k, v in res.items()}


def _write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)


def compile_tree(out, classes):
    srcs = sorted(os.path.join(dp, f) for dp, _, fs in os.walk(os.path.join(out, SRC)) for f in fs if f.endswith(".java"))
    shutil.rmtree(classes, ignore_errors=True)
    os.makedirs(classes)
    r = subprocess.run(["javac", "-nowarn", "-g", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options",
                        "-d", classes] + srcs, capture_output=True, text=True)
    if r.returncode:
        raise hotspot.GateError("the tree does not compile on its own:\n" + (r.stdout + r.stderr)[-4000:])
    return classes


def first_lines(classes_dir, cls):
    """{method sig: first source line of its code} from the LineNumberTable (javap -l)."""
    path = os.path.join(classes_dir, cls.replace(".", os.sep) + ".class")
    r = subprocess.run(["javap", "-l", "-p", "-s", path], capture_output=True, text=True)
    out, cur, name = {}, None, None
    for line in r.stdout.splitlines():
        s = line.strip()
        if line.startswith("  ") and not line.startswith("   ") and s.endswith(";") and "(" in s:
            tok = concerns.strip_generics(s[:-1]).split("(")[0].split()[-1]
            name = "<init>" if "." in tok else tok
            cur = None
        elif s.startswith("descriptor:") and name:
            cur = name + s.split(":", 1)[1].strip()
            name = None
        elif cur and s.startswith("line "):
            n = int(s.split()[1].rstrip(":"))
            out[cur] = min(out.get(cur, n), n)
    return out


# ---------------------------------------------------------------- prune

def _measure(cache, classes, excluded):
    ix = concerns.index(cache, classes)
    cc = architecture.cc_index(cache, classes)
    acc = quality.class_access(cache, classes)
    return ix, quality.measure(ix, cc, lambda c: architecture._code(cache, classes, c), acc, excluded), acc


def _removable(ix, mid):
    c, sig = concerns.split_mid(mid)
    if c != architecture.top(c) or sig.startswith("<"):
        return False
    m = ix[c]["methods"][sig]
    fl = set(m["flags"])
    if {"synthetic", "bridge", "abstract", "native"} & fl:
        return False
    if "private" in fl or "static" in fl:
        return True
    if "public" in fl or "protected" in fl:
        return False                 # may implement or override something outside the program
    # package-private instance method: removable unless a supertype in the program declares it
    return not any(sig in ix.get(s, {}).get("methods", {}) for s in concerns._supers(ix, c))


def prune(cache, out, excluded=(), rounds=10):
    """Remove dead code from the tree under out (module doc). Returns what was removed."""
    removed = {"methods": [], "classes": [], "kept_dead": []}
    work = tempfile.mkdtemp(prefix="architect-assemble-")
    try:
        for _ in range(rounds):
            classes = compile_tree(out, os.path.join(work, "classes"))
            ix, ms, acc = _measure(cache, classes, excluded)
            dead = [x for x in ms["dead_methods"] if _removable(ix, x)]
            changed = False
            by_class = {}
            for mid in dead:
                by_class.setdefault(concerns.split_mid(mid)[0], []).append(mid)
            for c, mids in sorted(by_class.items()):
                path = os.path.join(out, SRC, c.replace(".", os.sep) + ".java")
                if not os.path.exists(path):
                    continue
                lines = first_lines(classes, c)
                text = canon.read_text(path)
                # bottom-up, so earlier line numbers stay valid
                for mid in sorted(mids, key=lambda x: -lines.get(concerns.split_mid(x)[1], 0)):
                    sig = concerns.split_mid(mid)[1]
                    if sig not in lines:
                        continue
                    new = remove_method(text, sig.split("(")[0], lines[sig])
                    if new is None:
                        removed["kept_dead"].append(mid)
                        continue
                    text = new
                    removed["methods"].append(mid)
                    changed = True
                _write(path, text)
            live_refs = set()
            alive = set(quality.live(ix, sorted(set(ms["api_methods"]))))
            for mid in alive:
                c, sig = concerns.split_mid(mid)
                live_refs.add(architecture.top(c))
                for x in architecture.class_refs(ix, c).get(sig, ()):
                    live_refs.add(architecture.top(x))
                for x in architecture.class_refs(ix, c).get("", ()):
                    live_refs.add(architecture.top(x))
            for c in ms["dead_classes"]:
                path = os.path.join(out, SRC, c.replace(".", os.sep) + ".java")
                if c in live_refs or acc.get(c, 0) & 0x0001 or not os.path.exists(path):
                    continue
                os.remove(path)
                removed["classes"].append(c)
                changed = True
            if not changed:
                break
        for dp, _, fs in os.walk(os.path.join(out, SRC)):
            for f in sorted(fs):
                if f.endswith(".java"):
                    p = os.path.join(dp, f)
                    t = canon.read_text(p)
                    u = unused_imports(t)
                    if u != t:
                        _write(p, u)
        compile_tree(out, os.path.join(work, "classes"))
    finally:
        shutil.rmtree(work, ignore_errors=True)
    removed["kept_dead"] = sorted(set(removed["kept_dead"]) - set(removed["methods"]))
    return {k: sorted(v) for k, v in removed.items()}


def tree_files(out):
    """{relative path: sha256} of every file of a tree (what --check compares)."""
    res = {}
    for dp, _, fs in os.walk(out):
        for f in fs:
            p = os.path.join(dp, f)
            rel = os.path.relpath(p, out)
            if rel.split(os.sep)[0] in (".git", "target"):
                continue
            res[rel.replace(os.sep, "/")] = canon.sha256_file(p)
    return dict(sorted(res.items()))


# ---------------------------------------------------------------- run level

def assemble(run, out, check=False):
    """`architect assemble OUT` (module doc). With check: rebuild in a scratch directory and
    compare with OUT's src/main/java and assembly.json; returns the differences."""
    from architect import machine, target
    tree = run.tree()
    if not tree or not tree["nodes"]:
        raise machine.Rejected("state", "no tree yet: nothing to assemble")
    open_ = sorted(n for n, v in tree["nodes"].items() if v["status"] == "open")
    if open_:
        raise machine.Rejected("state", f"nodes {', '.join(open_)} are open: their adapters are not the design; "
                                        "assemble a run whose `next` says done (or plateau)")
    if check:
        tmp = tempfile.mkdtemp(prefix="architect-assemble-check-")
        try:
            assemble(run, tmp)
            a, b = tree_files(os.path.join(out, SRC)), tree_files(os.path.join(tmp, SRC))
            diff = sorted(f for f in set(a) | set(b) if a.get(f) != b.get(f))
            man_a = canon.load(os.path.join(out, "assembly.json"))
            man_b = canon.load(os.path.join(tmp, "assembly.json"))
            if man_a != man_b:
                diff.append("assembly.json")
            return {"result": "same" if not diff else "differs", "differences": diff}
        finally:
            shutil.rmtree(tmp, ignore_errors=True)
    ins = machine.inputs(run)
    t, rel = target.adopted(run)
    excluded = sorted((t or {}).get("drop_api", {}))
    if os.path.isdir(os.path.join(out, SRC)):
        shutil.rmtree(os.path.join(out, SRC))
    files = export(run, tree, machine._plan(run, tree), ins["sources"], out)
    removed = prune(run.cache, out, excluded)
    man = {"version": VERSION, "run": os.path.basename(run.dir), "hybrid": tree["hybrid"],
           "log_steps": len(run.log_entries()), "target": rel,
           "files": {"original": len(files["original"]), "rewritten": len(files["rewritten"]), "new": len(files["new"])},
           "removed": removed, "sources": tree_files(os.path.join(out, SRC))}
    canon.dump(os.path.join(out, "assembly.json"), man)
    return {"result": "assembled", "dir": out, "removed_methods": len(removed["methods"]),
            "removed_classes": len(removed["classes"]), "kept_dead": removed["kept_dead"], "files": man["files"]}


def check_tree(run, d):
    """`architect check-tree DIR` (module doc)."""
    from architect import machine, target
    ins = machine.inputs(run)
    work = tempfile.mkdtemp(prefix="architect-check-tree-")
    try:
        classes = compile_tree(d, os.path.join(work, "classes"))
        odir = machine.oracle_dir(run, ins, sorted({run.p(f) for s in run.roots()["statements"].values()
                                                    for f in s["oracle_sources"]}), classes, [classes])
        roots = run.roots()
        cases, now, orig, gen = [], {}, {}, {}
        for ocls, cs, name in machine._root_cases(run):
            cases += cs
            now.update(hotspot.run_cases(run.cache, [odir, classes], cs, ocls, "tree", machine.observers(run)))
            orig.update(hotspot.run_cases(run.cache, [odir, ins["jar"]], cs, ocls, "roots", machine.observers(run)))
            gen[ocls, name.split("@")[0]] = (cs, name)
        per_root, failing = {}, []
        for rid, st in sorted(roots["statements"].items(), key=lambda kv: (len(kv[0]), kv[0])):
            cs, name = gen[st.get("oracle_class", roots["oracle_class"]), machine.stmt_cases(st)]
            mine = [c for c in cs if c[1] in st["entries"]]
            ids = {c[0] for c in mine}
            s = hotspot.summarize(mine, {k: v for k, v in now.items() if k in ids}, run.config["seed"], name)
            per_root[rid] = {"status": s["status"], "cases": len(mine), "pinned": hotspot.pinned(s)}
            if s["status"] != "pass" or hotspot.pinned(s) == 0:
                failing.append({"root": rid, "counterexamples": s["counterexamples"][:3]})
        cmp = hotspot.compare(cases, orig, now)
        t, rel = target.adopted(run)
        t = t or target.normalized({})
        excluded = sorted(t.get("drop_api", {}))
        o, _, _ = quality.of_hybrid(run.cache, ins["classes"], None, {"nodes": {}}, machine.recompiled(run, ins))
        ix, ms, acc = _measure(run.cache, classes, excluded)
        orig_ix = concerns.index(run.cache, ins["classes"])
        removed_api = quality.compare_api(o, ms, excluded)
        hooks = quality.bypassed_hooks(orig_ix, ix, o["api_methods"], quality.class_access(run.cache, ins["classes"]))
        dead = [x for x in ms["dead_methods"] if _removable(ix, x)]
        problems = []
        if failing:
            problems.append(f"{len(failing)} root(s) fail on the tree")
        if cmp["status"] != "same":
            problems.append(f"{cmp['differences']} case(s) differ from the original")
        if cmp["unencodable"]:
            problems.append(f"outcomes that cannot be compared: {cmp['unencodable'][:3]}")
        if removed_api:
            problems.append(f"{len(removed_api)} published member(s) of the original are gone: {removed_api[:5]}")
        if hooks:
            problems.append(f"{len(hooks)} overridable hook(s) no longer called: {hooks[:5]}")
        if dead:
            problems.append(f"{len(dead)} removable dead method(s): {dead[:5]}")
        so = quality.summary(o)
        sn = quality.summary(ms)
        return {"result": "pass" if not problems else "fail", "problems": problems, "target": rel,
                "roots": per_root, "failing": failing, "compare_with_original": cmp,
                "measures": {"original": so, "tree": sn}, "api_removed": removed_api, "hooks_bypassed": hooks,
                "dead": dead}
    finally:
        shutil.rmtree(work, ignore_errors=True)
