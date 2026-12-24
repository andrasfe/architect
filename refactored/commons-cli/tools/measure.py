"""Measure this source tree against the original Commons CLI 1.4 with architect's own metrics
(architect/architecture.py): per boundary entry, the summed cyclomatic complexity of every
method it may run (cost) and the classes it touches (footprint); the CK metrics of every class;
and the class dependency cycles. Both trees are compiled by the same javac, so the numbers
compare like with like. These are the numbers of TARGET.md's goals 1-5.

    ARCHITECT_CACHE=... python3 refactored/commons-cli/tools/measure.py [--json]
"""
import argparse
import glob
import json
import os
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
TOP = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.dirname(TOP))

from architect import architecture as A, concerns, machine  # noqa: E402
from architect.state import Run  # noqa: E402


def build(srcs):
    out = tempfile.mkdtemp(prefix="cli-measure-")
    r = subprocess.run(["javac", "-nowarn", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options", "-d", out] + srcs,
                       capture_output=True, text=True)
    if r.returncode:
        sys.exit(r.stderr[-3000:])
    return out


def cycles(ix):
    g = {}
    for c in ix:
        for used in A.class_refs(ix, c).values():
            for o in used:
                if A.top(o) != A.top(c) and A.top(o) in {A.top(x) for x in ix}:
                    g.setdefault(A.top(c), set()).add(A.top(o))
    return [sorted(s) for s in A._sccs(g) if len(s) > 1]


def measure(cache, d, entries):
    ix, cc = concerns.index(cache, d), A.cc_index(cache, d)
    costs = A.entry_costs(ix, cc, [e for e in entries if A.top(e.split("(")[0].rsplit(".", 1)[0]) in ix])
    tops = sorted({A.top(c) for c in ix if not c.endswith("package-info")})
    return ix, costs, A.ck(ix, cc, tops), cycles(ix)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--run", default=os.path.join(os.path.dirname(TOP), "runs", "commons-cli"))
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--all", action="store_true", help="list every entry whose cost changed")
    args = ap.parse_args()
    run = Run(args.run)
    ins = machine.inputs(run)
    entries = json.load(open(run.p("boundary.json")))["entries"]
    orig_dir = build(sorted(glob.glob(os.path.join(ins["sources"], "**", "*.java"), recursive=True)))
    tree_dir = build(sorted(glob.glob(os.path.join(TOP, "commons-cli", "src", "main", "java", "**", "*.java"), recursive=True)))
    _, oc, ock, ocy = measure(run.cache, orig_dir, entries)
    _, tc, tck, tcy = measure(run.cache, tree_dir, entries)
    common = sorted(set(oc) & set(tc))
    worse = sorted((e for e in common if tc[e]["cost"] > oc[e]["cost"] * 1.10), key=lambda e: tc[e]["cost"] - oc[e]["cost"], reverse=True)
    med = lambda ck, k: A._median([v[k] for v in ck.values()])
    rep = {
        "cost": [sum(oc[e]["cost"] for e in common), sum(tc[e]["cost"] for e in common)],
        "footprint": [sum(oc[e]["footprint"] for e in common), sum(tc[e]["footprint"] for e in common)],
        "entries": len(common),
        "worse_10pct": [[e, oc[e]["cost"], tc[e]["cost"]] for e in worse],
        "better": sum(tc[e]["cost"] < oc[e]["cost"] for e in common),
        "median": {k: [med(ock, k), med(tck, k)] for k in A.METRICS},
        "classes": [len(ock), len(tck)],
        "cycles": [ocy, tcy],
        "ck": {"original": ock, "tree": tck},
    }
    if args.json:
        print(json.dumps(rep, indent=1, sort_keys=True))
        return 0
    print(f"entries {rep['entries']}: cost {rep['cost'][0]} -> {rep['cost'][1]}, footprint {rep['footprint'][0]} -> {rep['footprint'][1]}, "
          f"{rep['better']} cheaper, {len(worse)} more than 10% costlier")
    shown = [e for e in common if tc[e]["cost"] != oc[e]["cost"]] if args.all else [e for e, _, _ in rep["worse_10pct"]]
    for e in sorted(shown, key=lambda e: oc[e]["cost"] - tc[e]["cost"]):
        print(f"   {oc[e]['cost']:4} -> {tc[e]['cost']:4}  {e.replace('org.apache.commons.cli.', '')[:110]}")
    print(f"classes {rep['classes'][0]} -> {rep['classes'][1]}; medians (original -> tree): " +
          ", ".join(f"{k} {v[0]} -> {v[1]}" for k, v in rep["median"].items()))
    print(f"cycles: original {len(ocy)} {[len(s) for s in ocy]}, tree {len(tcy)} {[len(s) for s in tcy]}")
    for s in tcy:
        print("   ", " ".join(x.rsplit(".", 1)[1] for x in s))
    big = sorted(tck.items(), key=lambda kv: -kv[1]["wmc"])[:12]
    print("largest WMC in tree:", ", ".join(f"{c.rsplit('.', 1)[1]} {v['wmc']}" for c, v in big))
    return 0


if __name__ == "__main__":
    sys.exit(main())
