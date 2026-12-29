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
     every round; a round whose cuts break the build is undone and retried file by file, and
     a cut that still breaks it is kept (listed as kept_dead).

The same run always gives the same tree, byte for byte; `assemble --check DIR` rebuilds it and
reports any difference, so a tree cannot be edited by hand and still claim to be the run's.

`architect check-tree DIR` compiles a tree alone and holds it to what the run proved of its
hybrids: every root case with the run's root oracles, compared with the original through the
boundary's observers; every published member of the original still published (drop_api
aside); no overridable hook bypassed; and the target's goals measured on the tree itself, with
dead code now a goal (0 removable dead methods).
"""
import fnmatch
import os
import re
import shutil
import subprocess
import tempfile

from architect import architecture, canon, concerns, coverage, hotspot, quality
from architect.javatext import code_mask

VERSION = "assemble-1"
CODE = canon.sha256_file(__file__)[:12] + quality.CODE    # caches follow the code
SRC = os.path.join("src", "main", "java")


# ---------------------------------------------------------------- Java text, minimally lexed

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
    # Javadoc, comments and annotations right above belong to the method: only lines that hold
    # nothing but a comment, or nothing but annotations (never a line with another member's code)
    k = ln
    while k > 0:
        a0, b0 = starts[k - 1], starts[k]
        prev = text[a0:b0].strip()
        code = "".join(text[j] for j in range(a0, b0) if mask[j]).strip()
        if prev and not code and (prev.startswith("/*") or prev.startswith("*") or prev.startswith("//")):
            k -= 1                                   # comment only
        elif code.startswith("@") and not any(mask[j] and text[j] in ";{}=" for j in range(a0, b0)):
            k -= 1                                   # annotations only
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
    res = {"original": [], "rewritten": [], "new": [], "replaced": []}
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
        if rel in res["new"] or rel in res["replaced"]:
            raise concerns.ScanError(f"{rel}: two new sources have the same name")
        if os.path.exists(dst):
            # an in-place leaf's whole class (§17.12): the leaf gate checked that it keeps the
            # original's published shape, so the new source replaces the original file
            if rel in res["rewritten"]:
                raise concerns.ScanError(f"{rel}: glue rewrites a class whose whole source a leaf replaces")
            res["original"].remove(rel)
            _write(dst, text)
            res["replaced"].append(rel)
            continue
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


def line_ranges(classes_dir, cls):
    """{method sig: (first line, last line)} from the LineNumberTable, for the methods that
    have one."""
    return {sig: (v["lines"][0], v["lines"][-1]) for sig, v in coverage.probes(classes_dir, cls).items() if v["lines"]}


def first_lines(classes_dir, cls):
    """{method sig: first source line of its code}."""
    return {k: v[0] for k, v in line_ranges(classes_dir, cls).items()}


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
    # or a subtype overrides it (its @Override would no longer compile)
    if any(sig in ix.get(s, {}).get("methods", {}) for s in concerns._supers(ix, c)):
        return False
    return not any(sig in v.get("methods", {}) and c in concerns._supers(ix, d)
                   for d, v in ix.items() if d != c)


def _removable_dead(ix, dead):
    """The dead methods that can go. One that a dead method which stays calls (the private helper of
    a public write(int) that only the JDK would call) has to stay with it."""
    can = [x for x in dead if _removable(ix, x)]
    stays = sorted(set(dead) - set(can))
    return sorted(set(can) - architecture.closure(ix, architecture._subtypes(ix), stays)) if can and stays else can


def _apply(edits, out, work, removed):
    """Apply a round's edits; if the tree no longer compiles, undo them and apply them one file
    at a time, keeping each only if the tree still compiles (removals are an optimisation: a
    cut that breaks the build is recorded as kept_dead, never forced)."""
    def do(batch):
        saved = {p: (canon.read_text(p) if os.path.exists(p) else None) for p, _, _, _ in batch}
        for p, t, _, _ in batch:
            if t is None:
                os.remove(p)
            else:
                _write(p, t)
        try:
            compile_tree(out, os.path.join(work, "trial"))
            return True
        except hotspot.GateError:
            for p, t in saved.items():
                _write(p, t)
            return False
    if not edits:
        return False
    if do(edits):
        kept = edits
    else:
        kept = [e for e in edits if do([e])]
        for e in edits:
            if e not in kept:
                removed["kept_dead"] += e[2] + e[3]
    for _, _, mids, cls in kept:
        removed["methods"] += mids
        removed["classes"] += cls
    return bool(kept)


def prune(cache, out, excluded=(), rounds=10):
    """Remove dead code from the tree under out (module doc). Returns what was removed."""
    removed = {"methods": [], "classes": [], "kept_dead": []}
    work = tempfile.mkdtemp(prefix="architect-assemble-")
    try:
        for _ in range(rounds):
            classes = compile_tree(out, os.path.join(work, "classes"))
            ix, ms, acc = _measure(cache, classes, excluded)
            dead = _removable_dead(ix, ms["dead_methods"])
            by_class = {}
            for mid in dead:
                by_class.setdefault(concerns.split_mid(mid)[0], []).append(mid)
            edits = []              # (path, new text or None for delete, [removed mids], [removed classes])
            for c, mids in sorted(by_class.items()):
                path = os.path.join(out, SRC, c.replace(".", os.sep) + ".java")
                if not os.path.exists(path):
                    continue
                lines = first_lines(classes, c)
                text = canon.read_text(path)
                done = []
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
                    done.append(mid)
                if done:
                    edits.append((path, text, done, []))
            # dead package-private classes whose simple name no remaining source names in code
            # (javac inlines constants, and kept dead members still name types)
            after = {p: t for p, t, _, _ in edits}
            texts = {}
            for dp, _, fs in os.walk(os.path.join(out, SRC)):
                for f in sorted(fs):
                    if f.endswith(".java"):
                        p = os.path.join(dp, f)
                        t = after.get(p) or canon.read_text(p)
                        texts[p] = "".join(ch if m else " " for ch, m in zip(t, code_mask(t)))
            for c in ms["dead_classes"]:
                path = os.path.join(out, SRC, c.replace(".", os.sep) + ".java")
                if acc.get(c, 0) & 0x0001 or not os.path.exists(path):
                    continue
                simple = re.compile(r"\b" + re.escape(c.rsplit(".", 1)[-1]) + r"\b")
                if any(simple.search(t) for p, t in texts.items() if p != path):
                    continue
                edits.append((path, None, [], [c]))
            changed = _apply(edits, out, work, removed)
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
            mp = os.path.join(out, "assembly.json")
            man_a = canon.load(mp) if os.path.exists(mp) else None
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
    man = {"version": VERSION, "run": os.path.basename(run.dir), "hybrid": tree["hybrid"], "target": rel,
           "files": {"original": len(files["original"]), "rewritten": len(files["rewritten"]), "new": len(files["new"]), "replaced": len(files["replaced"])},
           "removed": removed, "sources": tree_files(os.path.join(out, SRC))}
    canon.dump(os.path.join(out, "assembly.json"), man)
    return {"result": "assembled", "dir": out, "removed_methods": len(removed["methods"]),
            "removed_classes": len(removed["classes"]), "kept_dead": removed["kept_dead"], "files": man["files"]}


def check_tree(run, d, target_file=None):
    """`architect check-tree DIR [--target FILE]` (module doc). FILE holds the tree to a target
    the run has not adopted (a run without one, or a stricter one); it may not be looser
    than the adopted target."""
    from architect import machine, target
    ins = machine.inputs(run)
    work = tempfile.mkdtemp(prefix="architect-check-tree-")
    try:
        classes = compile_tree(d, os.path.join(work, "classes"))
        odir = machine.oracle_dir(run, ins, sorted({run.p(f) for s in run.roots()["statements"].values()
                                                    for f in s["oracle_sources"]}), classes, [classes])
        roots = run.roots()
        cases, now, orig, gen = [], {}, {}, {}
        groups = machine._root_cases(run)
        for ocls, cs, name in groups:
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
        if target_file:
            raw = canon.load(target_file)
            probs = target.validate(raw)
            # the run's edition of the rules, unless the file states one (§18.7)
            new = target.normalized({"rules": t["rules"] if t else 1, **raw} if isinstance(raw, dict) else raw)
            _, osum = machine.original_summary(run, ins, new)
            probs += target.looser(t, new, osum) if t else target.looser(target.normalized({"rules": new["rules"]}), new, osum, first=True)
            if probs:
                raise machine.Rejected("target", probs)
            t, rel = new, os.path.abspath(target_file)
        t = t or target.normalized({})
        excluded = sorted(t.get("drop_api", {}))
        o, _, _ = quality.of_hybrid(run.cache, ins["classes"], None, {"nodes": {}}, machine.recompiled(run, ins))
        ix, ms, acc = _measure(run.cache, classes, excluded)
        orig_ix = concerns.index(run.cache, ins["classes"])
        removed_api = quality.compare_api(o, ms, excluded)
        hooks = quality.bypassed_hooks(orig_ix, ix, o["api_methods"], quality.class_access(run.cache, ins["classes"]))
        dead = _removable_dead(ix, ms["dead_methods"])
        from architect import adequacy, treecheck
        suite = treecheck.suite(run, ins, classes, t, work)
        reach = treecheck.changed_entries(run, ins, classes, sorted({c[1] for _, cs, _ in groups for c in cs}
                                                                    | set(run.boundary()["entries"])))
        diff = treecheck.differential(run, ins, odir, classes, groups, t.get("differential_seeds", 0), machine.observers(run),
                                      reach={e for e in reach if any(c[1] == e for _, cs, _ in groups for c in cs)})
        rec = treecheck.recorded(run, ins, odir, classes, t, work, machine.observers(run), groups, reach)
        neg = treecheck.negative_control(run, ins, odir, d, classes, groups, now, {f["root"] for f in failing},
                                         t.get("differential_seeds", 0),
                                         machine.observers(run), t.get("negative_control", 3))
        cov = treecheck.tree_coverage(run, ins, odir, classes, groups, t, work, machine.observers(run),
                                      rec.get("_rows", []), rec.get("_scripts"), rec.get("_ocls"))
        mut = treecheck.tree_mutation(run, ins, odir, d, classes, groups, now, {f["root"] for f in failing}, t, work,
                                      machine.observers(run), cov, rec, t.get("tree_mutants", 0))
        adq = None
        if t.get("min_kill") is not None or t.get("min_oracle_kill") is not None:
            adq = adequacy.run(run, t.get("adequacy_sample", adequacy.LIMIT), t.get("differential_seeds", 0))
        problems = []
        design = _design(run, d, classes, t) if t.get("design_check") else None
        if design:
            problems += design["problems"]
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
        if suite["status"] == "fail" and suite["broken"]:
            problems.append(f"{len(suite['broken'])} test(s) of the original's suite pass on the original but not on "
                            f"the tree: {[b['test'] for b in suite['broken'][:5]]}")
        problems += suite.get("problems", [])
        if diff["status"] == "fail":
            problems.append(f"{diff['differences']} perturbed case(s) of {diff['variants']} differ from the original"
                            + (f"; {diff['not_run']} could not be run after cases that did not terminate"
                               if diff.get("not_run") else ""))
        for k, what in (("recorded", "recorded call(s) of the original's tests"),
                        ("reuse", "call(s) made again on the same objects"),
                        ("reuse_roots", "root case(s) made twice on the same objects"),
                        ("perturbed", "perturbed recorded call(s)")):
            x = rec.get(k, {})
            if x.get("differences") or x.get("not_run"):
                problems.append(f"{x['differences']} {what} of {x['cases']} differ from the original"
                                + (f"; {x['not_run']} could not be run" if x.get("not_run") else ""))
        if neg["status"] == "fail":
            problems.append("negative control: the tree changed code, but no root reaches any of it" if not neg["sites"]
                            and not neg["planted"] and neg["unreached"] == neg["changed"] else
                            f"negative control: none of {neg['planted']} bug(s) planted in the tree's changed code was "
                            "caught by the roots, the comparison or the perturbed cases: the checks do not reach it"
                            if neg["planted"] else f"negative control: none of the {neg['sites']} site(s) in the "
                            "tree's changed code gave a mutant that compiles")
        for k, part in (("min_line_coverage", "line_rate"), ("min_branch_coverage", "branch_rate")):
            if t.get(k) is not None and (cov["changed"][part] or 0) < t[k]:
                problems.append(f"{part} {cov['changed'][part]} of the tree's changed code is below the target's {k} {t[k]}")
        if t.get("min_tree_kill") is not None and (mut.get("score") or 0) < t["min_tree_kill"]:
            problems.append(f"tree mutation score {mut.get('score')} is below the target's min_tree_kill {t['min_tree_kill']} "
                            f"({len(mut.get('survivors', []))} surviving mutants)")
        if adq is not None:
            for k, rate in (("min_kill", "kill_rate"), ("min_oracle_kill", "oracle_kill_rate")):
                if t.get(k) is not None and (adq[rate] or 0) < t[k]:
                    problems.append(f"{rate} {adq[rate]} of the roots is below the target's {k} {t[k]} "
                                    f"({len(adq['survivors'])} surviving mutants: add cases in a wave)")
        from architect import structure
        _, so = machine.original_summary(run, ins)
        tf = sorted(structure.overlay(os.path.join(d, SRC)).values())
        sn = {**quality.summary(ms), **structure.summary(structure.methods(
            structure.match(structure.measure(run.cache, tf, ins["jar"]), set(ms["live"])), set(ms["live"])))}
        return {"result": "pass" if not problems else "fail", "problems": problems, "target": rel,
                "roots": per_root, "failing": failing, "compare_with_original": cmp,
                "measures": {"original": so, "tree": sn}, "api_removed": removed_api, "hooks_bypassed": hooks,
                "dead": dead, "suite": suite, "differential": diff,
                "recorded": {k: v for k, v in rec.items() if not k.startswith("_")},
                "coverage": {k: cov[k] for k in ("all", "changed")}, "tree_mutation": mut,
                "negative_control": {k: neg.get(k) for k in ("status", "planted", "caught", "sites", "changed", "unreached",
                                                               "uncaught")},
                "adequacy": None if adq is None else {k: adq[k] for k in ("sampled", "viable", "counts", "kill_rate",
                                                                       "oracle_kill_rate", "survivors", "probe_killed")},
                "unsupported": t.get("unsupported", {}), **({"design": design} if design else {})}
    finally:
        shutil.rmtree(work, ignore_errors=True)


def kept(d, t):
    """The classes of a tree that its target leaves as they are on purpose (keep_old)."""
    return {f[:-5].replace("/", ".") for f in tree_files(os.path.join(d, SRC)) if f.endswith(".java")
            and any(fnmatch.fnmatchcase(f[:-5].replace("/", "."), p) for p in t.get("keep_old", []))}


def _design(run, d, classes, t):
    """§18 on the tree itself: what the analyzers find, and what the panel said of this code."""
    from architect import analyzers, baseline, feedback, machine, review
    found = analyzers.analyze(run.cache, os.path.join(d, SRC), classes)
    measured = t.get("rules", 1) >= baseline.EDITION        # against the original, rule by rule (§18.12)
    if measured:
        found = found + baseline.marks(feedback.sources(os.path.join(d, SRC)))
    found = analyzers.without(found, kept(d, t))
    rec = review.current(run, canon.digest_obj(tree_files(os.path.join(d, SRC))))
    v = rec["verdict"] if rec else None
    left = [x for x in found if not v or x["key"] not in v["granted"]]
    excepted, within = len(found) - len(left), None
    if measured:
        more, left = baseline.over(left, machine._original(run, machine.inputs(run), t))
        within = len(found) - excepted - sum(more.values())
        probs = [f"{r} finds {n} more than in the original, neither fixed nor excepted by the panel" for r, n in sorted(more.items())]
    else:
        probs = [f"{len(left)} analyzer finding(s) neither fixed nor excepted by the panel: {[x['key'] for x in left[:5]]}"] if left else []
    share = t.get("analyzer_share") if measured else None
    if share is not None:               # much better than the original (§18.13): excepted findings count too
        original = machine._original(run, machine.inputs(run), t)
        kept_, cap = sum(baseline.left(found, original).values()), baseline.allowed(original, share)
        if kept_ > cap:
            probs.append(f"{kept_} of the original's {len(original)} analyzer finding(s) are left, more than the {cap} that may be (a share of {share:g})")
    if v is None:
        probs.append("no design panel has judged this code (`architect review`)")
    elif not v["accepted"]:
        probs.append(f"the design panel did not accept this code: {v['problems'][:5]}")
    out = {"findings": len(found), "excepted": excepted, "rules": analyzers.rules(left),
           "accepted": bool(v and v["accepted"]), "accepts": v["accepts"] if v else None,
           "exceptions": {k: rec["exceptions"][k] for k in v["granted"]} if v else {}, "problems": probs}
    # only where it is measured: the report of a run under an older edition stays as it is on file
    out = dict(out, within_original=within) if measured else out
    return dict(out, original=len(original), left_of_original=kept_, allowed=cap, share=share) if share is not None else out


# ---------------------------------------------------------------- the tree's report

def _tally_text(x):
    return (f"differences: {x['differences']}; agreeing: {x['ok']}, of which compared exactly because no root "
            f"oracle can judge them: {x['exact_ok']}; left open by the roots: {x['free']}; "
            f"outside the roots' domain: {x['outside']}; not replayable on the original: {x['not_replayable']}; "
            f"not terminating on both: {x['hangs']}; not run: {x['not_run']}")


def _report_md(r, run_name):
    """REPORT.md of a tree: every number in it comes from check-tree's result (§17.11)."""
    from architect import recorder
    c, su, df, a = r["compare_with_original"], r["suite"], r["differential"], r["adequacy"]
    o, n = r["measures"]["original"], r["measures"]["tree"]
    L = [f"# Check report: {run_name}", "",
         "Generated by `architect report`; do not edit. `architect report DIR --check` regenerates it and",
         "fails if it differs. Cite numbers from here, never by hand.", "",
         f"**Result: {r['result'].upper()}**", ""]
    L += [f"* {p}" for p in r["problems"]] + ([""] if r["problems"] else [])
    L += ["## Behaviour against the original", "",
          f"* Root statements: {len(r['roots'])}; failing on the tree: {len(r['failing'])}.",
          f"* Root cases: {c['cases']}; differences from the original: {c['differences']}; left open by the roots: {c['free']}."]
    if su["status"] in ("pass", "fail"):
        L.append(f"* The original's test suite: {su['tests']} tests in {su['classes']} classes; {su['passing_on_original']} pass on "
                 f"the original, {su['passing_on_tree']} of those pass on the tree"
                 + (f"; excused by the target: {len(su['excused'])}" if su["excused"] else "")
                 + (f"; test files that no longer compile: {', '.join(su['uncompiled'])}" if su["uncompiled"] else "")
                 + (f"; test files that do not compile even on the original: {', '.join(su['uncompiled_on_original'])}"
                    if su["uncompiled_on_original"] else "") + ".")
    else:
        L.append(f"* The original's test suite: not run ({su['why']}).")
    if df.get("variants"):
        L.append(f"* Perturbed root cases ({df['seeds']} seeds, on the {df['entries_reaching_changes']} entries that reach "
                 f"changed code): {df['variants']}; differences: {df['differences']}; outside the roots' domain: "
                 f"{df['outside']}; left open: {df['free']}; not terminating on both: {df['hangs']}; not run: "
                 f"{df['not_run']}.")
    cv, tm = r.get("coverage"), r.get("tree_mutation") or {}
    if cv:
        for k, what in (("changed", "the tree's new or changed code"), ("all", "all of the tree's code")):
            x = cv[k]
            L.append(f"* Coverage of {what} by these checks: lines {x['lines'][0]} of {x['lines'][1]}, "
                     f"branch outcomes {x['branches'][0]} of {x['branches'][1]}.")
    if tm.get("mutants"):
        L.append(f"* Mutants of the tree's changed code: {tm['mutants']} (of {tm['sites']} sites); caught: {tm['killed']} "
                 f"(roots {tm['by']['roots']}, comparison {tm['by']['comparison']}, recorded calls {tm['by']['recorded']}, "
                 f"the original's suite {tm['by']['suite']}); on lines no check runs: {tm['not_covered']}.")
        for sv in tm["survivors"]:
            L.append(f"  * survives: {sv['file']}:{sv['line']} `{sv['from']}` -> `{sv['to']}` in `{sv['code']}`")
    rc = r.get("recorded") or {}
    rr = rc.get("recorded", {})
    if rr.get("cases") is not None:
        drop = sum(rr["dropped"].values())
        L.append(f"* Calls the original's tests make at the boundary, recorded and replayed: {rr['calls']} "
                 f"calls recorded; {rr['cases']} distinct cases on {rr['entries']} entries"
                 + (f" (calls left out: {drop}; " + ", ".join(f"{k} {v}" for k, v in rr["dropped"].items()) + ")"
                    if drop else "") + "; " + _tally_text(rr) + "."
                 + (f" {rr['capped_tests']} tests make more than {recorder.MAX_PER_TEST} calls: only the first "
                    f"{recorder.MAX_PER_TEST} of each were recorded." if rr.get("capped_tests") else ""))
    for k, what in (("reuse", "The same recorded calls made a second time on the same objects"),
                    ("reuse_roots", "Root cases made twice on the same objects"),
                    ("perturbed", "Recorded calls with one value perturbed")):
        x = rc.get(k)
        if x and x.get("cases"):
            L.append(f"* {what}: {x['cases']}; " + _tally_text(x) + ".")
    nc = r.get("negative_control") or {}
    if nc.get("planted"):
        L.append(f"* Negative control: {nc['planted']} bug(s) planted in the tree's changed code that roots reach, "
                 f"{nc['caught']} caught "
                 "by these checks" + (": " + "; ".join(f"`{u['file']}:{u['line']}` {u['from']} -> {u['to']} not caught"
                                                      for u in nc["uncaught"]) if nc["uncaught"] else "") + "."
                 + (f" Changed methods no root reaches: {nc['unreached']} of {nc['changed']}." if nc.get("unreached") else ""))
    L.append(f"* Published members removed: {len(r['api_removed'])}; overridable hooks no longer called: "
             f"{len(r['hooks_bypassed'])}; removable dead methods: {len(r['dead'])}.")
    L += [f"  * hook: `{h}`" for h in r["hooks_bypassed"]]
    if a:
        k = a["counts"]
        L += ["", "## How much the roots catch (seeded mutants of the original)", "",
              f"* Sampled {a['sampled']}, viable {a['viable']}, stillborn {k['stillborn']}, excluded {k['excluded']}.",
              f"* Killed: {k['killed-by-oracle'] + k['killed-by-comparison']} ({a['kill_rate']}); by the root oracles alone: "
              f"{k['killed-by-oracle']} ({a['oracle_kill_rate']}); told apart only by perturbed cases (the roots "
              f"miss them; not equivalent): {k['killed-by-probe']}; survived both: {k['survived']}."]
        if a["probe_killed"]:
            L += ["* Missed by the roots, told apart by a perturbed case (add such an input):", ""]
            L += [f"  * `{m['file']}:{m['line']}` `{m['from']}` -> `{m['to']}`: `{m['code']}`; e.g. "
                  f"`{m['example'][0]['entry'].split('(')[0].rsplit('.', 1)[-1]}({', '.join(m['example'][0]['args'])})`"
                  for m in a["probe_killed"]]
        if a["survivors"]:
            L += ["", "* Survived both. Not shown equivalent: a claim that one is needs a case or an argument per mutant:", ""]
            L += [f"  * `{m['file']}:{m['line']}` `{m['from']}` -> `{m['to']}`: `{m['code']}`" for m in a["survivors"]]
    ds = r.get("design")
    if ds:
        L += ["", "## Design", "",
              f"* Outside analyzers (PMD, CPD, SpotBugs, Checkstyle): {ds['findings']} finding(s), {ds['excepted']} excepted "
              "by the panel because the API or the behaviour forces them."
              + (f" {ds['within_original']} are within what each rule finds in the original, which is the measure (DESIGN.md §18.12): "
                 + ("no exception was needed for them." if ds.get("share") is not None else "they were not required to go.")
                 if ds.get("within_original") is not None else "")
              + (f" Of the {ds['original']} the original has, {ds['left_of_original']} are left; at most {ds['allowed']} may be, a share of "
                 f"{ds['share']:g} (DESIGN.md §18.13)." if ds.get("share") is not None else ""),
              "* Design panel: " + ("not held on this code." if ds["accepts"] is None else
                                    f"{'accepted' if ds['accepted'] else 'not accepted'}; {ds['accepts']} of 3 reviewers "
                                    "accept the design.")]
        L += [f"  * left: {k}: {n}" for k, n in ds["rules"].items()]
        L += [f"  * excepted: {k} ({why})" for k, why in sorted(ds["exceptions"].items())]
    if r["unsupported"]:
        L += ["", "## Not supported (declared in the target)", ""]
        L += [f"* {k}: {v}" for k, v in sorted(r["unsupported"].items())]
    L += ["", "## Measures", "", "| measure | original | tree |", "|---|---:|---:|"]
    L += [f"| {k} | {o[k]} | {n[k]} |" for k in sorted(o)]
    return "\n".join(L) + "\n"


def report(run, d, target_file=None, check=False):
    """`architect report DIR [--target FILE] [--check]`: check-tree's result as DIR/REPORT.md and
    DIR/report.json. With check, compare the files there with a fresh result instead."""
    r = check_tree(run, d, target_file)
    if r["target"] and os.path.isabs(r["target"]):
        r["target"] = os.path.basename(r["target"])
    md = _report_md(r, os.path.basename(run.dir))
    pj, pm = os.path.join(d, "report.json"), os.path.join(d, "REPORT.md")
    if check:
        diff = []
        if not os.path.exists(pm) or canon.read_text(pm) != md:
            diff.append("REPORT.md")
        if not os.path.exists(pj) or canon.digest_obj(canon.load(pj)) != canon.digest_obj(r):
            diff.append("report.json")
        out = {"result": "same" if not diff else "differs", "differences": diff, "check": r["result"]}
        if diff:
            import difflib
            old = canon.read_text(pm).splitlines() if os.path.exists(pm) else []
            out["diff"] = "\n".join(difflib.unified_diff(old, md.splitlines(), "REPORT.md (in the tree)",
                                                          "REPORT.md (fresh)", lineterm=""))
        return out
    _write(pm, md)
    canon.dump(pj, r)
    return {"result": "reported", "check": r["result"], "problems": r["problems"], "files": [pm, pj]}
