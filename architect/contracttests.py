"""The run's cases as the tree's own tests (`architect tests DIR [--check]`, DESIGN.md §17.16).

check-tree holds a tree to the run's cases with architect's harness. A tree that leaves the
run should carry them as plain tests its own build runs, with no architect behind it. This
writes them, deterministically, to DIR/src/test-contracts:

  java/architect/contracts/ContractCases.java   a Java 8 runner (decode, call, judge, encode
                                                through observers), the harness's rules
  java/architect/contracts/ContractTest.java    JUnit 4: one test per group
  java/architect/harness/Oracle.java            the oracle interface, and the oracles' sources
  resources/architect/contracts/                index.tsv, one .tsv per group, observers.txt
  contracts.json                                what was written, with counts and digests

Groups: every root statement (its cases on the entries it names, judged by its oracle and
compared with the original's outcomes, which are recorded in the file), and every leaf of the
tree below the root (its contract's cases, judged by the contract's oracle; a child entry has
no original to compare with). Entries the tree no longer has (pruned by assemble, or a tree
whose design differs from the run's) are left out and counted.

Before writing, every case runs on the tree with architect's harness, and must pass (a tree
that fails a case gets no tests: check-tree is where that is reported). After writing, the
generated runner runs every group on the tree, and its outcome for every case must be the
harness's, byte for byte: the runner cannot drift from the harness unnoticed. With the
target's test_libs (JUnit 4), the JUnit class runs too and must pass.

`--check` rebuilds the directory and reports any difference, like `assemble --check`.
"""
import os
import re
import shutil
import subprocess
import tempfile

from architect import canon, concerns, hotspot

VERSION = "contract-tests-1"
DIR = os.path.join("src", "test-contracts")
HERE = os.path.dirname(os.path.abspath(__file__))
RUNTIME = [os.path.join(HERE, "suite", "contracts", f) for f in ("ContractCases.java", "ContractTest.java")]
ORACLE = os.path.join(os.path.dirname(HERE), "harness", "src", "architect", "harness", "Oracle.java")
RES = "resources/architect/contracts"


def _has(ix, entry):
    """Whether the tree's classes have the entry (declared, or inherited from a scanned type)."""
    owner, rest = entry[:entry.index("(")].rsplit(".", 1)[0], entry[entry.rindex(".", 0, entry.index("(")) + 1:]
    todo, seen = [owner], set()
    while todo:
        c = todo.pop(0)
        if c in seen or c not in ix:
            continue
        seen.add(c)
        if rest in ix[c]["methods"]:
            return True
        todo += ([ix[c]["super"]] if ix[c]["super"] else []) + ix[c]["interfaces"]
    return False


def groups(run, ins):
    """[{name, mode, oracle_class, oracle_sources, cases}]: the root statements, then the
    leaves below the root, in a fixed order."""
    from architect import machine
    roots = run.roots()
    gen = {}
    for ocls, cs, name in machine._root_cases(run):
        gen[ocls, name.split("@")[0]] = cs
    out = []
    for rid, st in sorted(roots["statements"].items(), key=lambda kv: (len(kv[0]), kv[0])):
        cs = gen[st.get("oracle_class", roots["oracle_class"]), machine.stmt_cases(st)]
        out.append({"name": rid, "mode": "compare", "oracle_class": st.get("oracle_class", roots["oracle_class"]),
                    "oracle_sources": sorted(st["oracle_sources"]),
                    "cases": [c for c in cs if c[1] in st["entries"]]})
    tree = run.tree()
    for nid, n in sorted(tree["nodes"].items(), key=lambda kv: (len(kv[0]), kv[0])):
        if n["status"] != "leaf" or not n.get("parent"):
            continue
        c = n["contract"]
        out.append({"name": nid, "mode": "contract", "oracle_class": c["oracle_class"],
                    "oracle_sources": sorted(c["oracle_sources"]),
                    "cases": hotspot.generate(canon.load(run.p(c["cases"])), run.config["seed"])})
    return out


def _package(path):
    m = re.search(r"^\s*package\s+([\w.]+)\s*;", canon.read_text(path), re.M)
    return m.group(1) if m else ""


def _sources(run, gs):
    """{path under java/: source file}: the oracle interface and every oracle source, by its
    package. Two different files may not land on one path."""
    out = {"architect/harness/Oracle.java": ORACLE}
    for f in RUNTIME:
        out["architect/contracts/" + os.path.basename(f)] = f
    for g in gs:
        for s in g["oracle_sources"]:
            p = run.p(s)
            rel = (_package(p).replace(".", "/") + "/" if _package(p) else "") + os.path.basename(p)
            if rel in out and canon.sha256_file(out[rel]) != canon.sha256_file(p):
                raise hotspot.GateError(f"two different oracle sources would be {rel}: {out[rel]} and {p}")
            out[rel] = p
    return out


def _line(c, want):
    return "\t".join([c[0]] + list(want) + c[1:])


def build(run, d, out):
    """Write the tests for the tree at d into out (a src/test-contracts directory). Returns
    the summary (contracts.json) or raises Rejected with what is wrong."""
    from architect import assemble, machine, target
    ins = machine.inputs(run)
    work = tempfile.mkdtemp(prefix="architect-tests-")
    try:
        classes = assemble.compile_tree(d, os.path.join(work, "classes"))
        ix = concerns.index(run.cache, classes)
        gs = groups(run, ins)
        obs = machine.observers(run)
        problems, summary = [], {"version": VERSION, "run": run.config.get("name", os.path.basename(run.dir)),
                                 "groups": [], "cases": 0, "left_out": 0}
        files, index = {}, []
        for k, g in enumerate(gs):
            keep = [c for c in g["cases"] if _has(ix, c[1])]
            gone = sorted({c[1] for c in g["cases"]} - {c[1] for c in keep})
            odir = machine.oracle_dir(run, ins, [run.p(s) for s in g["oracle_sources"]], classes, [classes, ins["jar"]])
            now = hotspot.run_cases(run.cache, [odir, classes], keep, g["oracle_class"], "tests-tree", obs) if keep else {}
            orig = (hotspot.run_cases(run.cache, [odir, ins["jar"]], keep, g["oracle_class"], "tests-orig", obs)
                    if keep and g["mode"] == "compare" else {})
            lines, fails = [], []
            for c in keep:
                got = now[c[0]]
                want = orig[c[0]] if g["mode"] == "compare" else ("-", "-", "-", "-")
                if got[3].startswith("FAIL") or g["mode"] == "compare" and not hotspot.free(want, got) and want[:3] != got[:3]:
                    fails.append({"case": c[0], "entry": c[1], "want": list(want), "got": list(got)})
                lines.append(_line(c, want))
            if fails:
                problems.append(f"{g['name']}: {len(fails)} case(s) fail on the tree, e.g. {fails[:2]}")
            fname = f"{k:03d}-{g['name']}.tsv"
            files[f"{RES}/{fname}"] = "\n".join(lines) + "\n" if lines else ""
            index.append("\t".join([g["name"], g["oracle_class"], fname, g["mode"]]))
            summary["groups"].append({"name": g["name"], "mode": g["mode"], "oracle_class": g["oracle_class"],
                                      "cases": len(keep), "left_out": len(g["cases"]) - len(keep),
                                      "entries_absent": gone})
            summary["cases"] += len(keep)
            summary["left_out"] += len(g["cases"]) - len(keep)
        if problems:
            raise machine.Rejected("tests", problems)
        files[f"{RES}/index.tsv"] = "\n".join(index) + "\n"
        files[f"{RES}/observers.txt"] = "".join(o + "\n" for o in obs if "()" in o)
        srcs = _sources(run, gs)
        shutil.rmtree(out, ignore_errors=True)
        for rel, text in sorted(files.items()):
            _write(os.path.join(out, rel), text)
        for rel, src in sorted(srcs.items()):
            _write(os.path.join(out, "java", rel), canon.read_text(src))
        summary["files"] = {rel: canon.sha256_file(os.path.join(out, rel))
                            for rel in sorted([f"java/{r}" for r in srcs] + list(files))}
        _verify(run, out, classes, gs, ins, work, summary)
        canon.dump(os.path.join(out, "contracts.json"), summary)
        return summary
    finally:
        shutil.rmtree(work, ignore_errors=True)


def _write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)


def _javac(cp, dest, srcs):
    os.makedirs(dest, exist_ok=True)
    return subprocess.run(["javac", "-J-Duser.language=en", "-nowarn", "-g", "-encoding", "UTF-8", "--release", "8",
                           "-Xlint:-options", "-cp", os.pathsep.join(cp), "-d", dest] + srcs,
                          capture_output=True, text=True)


def _verify(run, out, classes, gs, ins, work, summary):
    """Run the written tests on the tree: the runner's outcome for every case must be the
    harness's, and every group must pass (module doc)."""
    from architect import machine, target, treecheck
    jdir = os.path.join(out, "java")
    srcs = sorted(os.path.join(dp, f) for dp, _, fs in os.walk(jdir) for f in fs
                  if f.endswith(".java") and f != "ContractTest.java")
    tc = os.path.join(work, "test-classes")
    r = _javac([classes], tc, srcs)
    if r.returncode:
        raise machine.Rejected("tests", ["the generated tests do not compile with javac --release 8 against the tree:\n"
                                         + (r.stdout + r.stderr)[-2000:]])
    res = os.path.join(out, "resources")
    got_file = os.path.join(work, "outcomes.tsv")
    p = subprocess.run(["java", "-cp", os.pathsep.join([tc, res, classes]), "architect.contracts.ContractCases", got_file],
                       capture_output=True, text=True, timeout=7200)
    if p.returncode:
        raise machine.Rejected("tests", ["the generated tests fail on the tree:\n" + p.stdout[-2000:] + p.stderr[-1000:]])
    got = {}
    for line in canon.read_text(got_file).splitlines():
        f = line.split("\t")
        got[f[0], f[1]] = tuple(f[2:6])
    obs = machine.observers(run)
    drift = []
    for g in gs:
        keep = [c for c in g["cases"] if (g["name"], c[0]) in got]
        if not keep:
            continue
        odir = machine.oracle_dir(run, ins, [run.p(s) for s in g["oracle_sources"]], classes, [classes, ins["jar"]])
        now = hotspot.run_cases(run.cache, [odir, classes], keep, g["oracle_class"], "tests-tree", obs)
        drift += [(g["name"], c[0], now[c[0]], got[g["name"], c[0]]) for c in keep if tuple(now[c[0]]) != got[g["name"], c[0]]]
    if drift or sum(1 for _ in got) != summary["cases"]:
        raise machine.Rejected("tests", [f"the generated runner disagrees with architect's harness on {len(drift)} case(s) "
                                         f"(ran {len(got)} of {summary['cases']}): {drift[:3]}"])
    summary["runner"] = "agrees with the harness on every case"
    t, _ = target.adopted(run)
    libs = [hotspot.fetch(run.cache, x) for x in (t or {}).get("test_libs", [])]
    if not libs:
        summary["junit"] = "not run (the target names no test_libs)"
        return
    r = _javac([tc, classes] + libs, tc, [os.path.join(jdir, "architect", "contracts", "ContractTest.java")])
    if r.returncode:
        raise machine.Rejected("tests", ["ContractTest does not compile against test_libs:\n" + (r.stdout + r.stderr)[-2000:]])
    runner = treecheck._runner(run.cache, libs)
    res_run, rc, log, silent = treecheck._run_suite(run.cache, [runner, tc, res, classes] + libs,
                                                    ["architect.contracts.ContractTest"], os.path.join(work))
    bad = sorted(k for k, v in res_run.items() if v != "PASS")
    if rc or bad or silent or len(res_run) != len(gs):
        raise machine.Rejected("tests", [f"ContractTest under JUnit: exit {rc}, {len(res_run)} of {len(gs)} tests ran, "
                                         f"not passing: {bad[:5]} {log[-500:]}"])
    summary["junit"] = f"{len(res_run)} tests pass"


def tests(run, d, check=False):
    """`architect tests DIR [--check]` (module doc)."""
    from architect import machine
    dest = os.path.join(d, DIR)
    if not check:
        return build(run, d, dest)
    tmp = tempfile.mkdtemp(prefix="architect-tests-check-")
    try:
        s = build(run, d, os.path.join(tmp, "t"))
        mine = _listing(os.path.join(tmp, "t"))
        theirs = _listing(dest) if os.path.isdir(dest) else {}
        diff = sorted(k for k in set(mine) | set(theirs) if mine.get(k) != theirs.get(k))
        if diff:
            raise machine.Rejected("tests", [f"{DIR} differs from what the run generates: {diff[:10]}"])
        return {**s, "check": "same"}
    finally:
        shutil.rmtree(tmp, ignore_errors=True)


def _listing(root):
    return {os.path.relpath(os.path.join(dp, f), root): canon.sha256_file(os.path.join(dp, f))
            for dp, _, fs in os.walk(root) for f in fs}
