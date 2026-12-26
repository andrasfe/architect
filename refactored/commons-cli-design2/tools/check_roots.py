"""Check this source tree against the run it came from (runs/commons-cli-design2): compile it alone,
run every root case of the run on it with the run's root oracles, and compare each outcome with
the original Commons CLI 1.4 through the boundary's observers, as architect's end-to-end gate
does for a hybrid. Only this tree's classes are on the classpath (no original jar to fall back
on), so every class a case touches comes from here.

    ARCHITECT_CACHE=... python3 refactored/commons-cli-design2/tools/check_roots.py [--run runs/commons-cli-design2]

Exit 0 when every root holds and nothing differs from the original.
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

from architect import hotspot, machine  # noqa: E402
from architect.state import Run  # noqa: E402


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--run", default=os.path.join(os.path.dirname(TOP), "runs", "commons-cli-design2"))
    args = ap.parse_args()
    run = Run(args.run)
    ins = machine.inputs(run)
    out = tempfile.mkdtemp(prefix="cli-tree-")
    srcs = sorted(glob.glob(os.path.join(TOP, "commons-cli-design2", "src", "main", "java", "**", "*.java"), recursive=True))
    r = subprocess.run(["javac", "-nowarn", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options", "-d", out] + srcs,
                       capture_output=True, text=True)
    if r.returncode:
        print(r.stderr[-3000:])
        return 1
    odir = machine._root_oracle(run, ins, out)
    roots = run.roots()
    cases, now, orig, gen = [], {}, {}, {}
    for ocls, cs, name in machine._root_cases(run):
        cases += cs
        now.update(hotspot.run_cases(run.cache, [odir, out], cs, ocls, "roots", machine.observers(run)))
        orig.update(hotspot.run_cases(run.cache, [odir, ins["jar"]], cs, ocls, "roots", machine.observers(run)))
        gen[ocls, name.split("@")[0]] = (cs, name)
    bad = 0
    for rid, st in sorted(roots["statements"].items(), key=lambda kv: int(kv[0][1:])):
        cs, name = gen[st.get("oracle_class", roots["oracle_class"]), machine.stmt_cases(st)]
        mine = [c for c in cs if c[1] in st["entries"]]
        ids = {c[0] for c in mine}
        s = hotspot.summarize(mine, {k: v for k, v in now.items() if k in ids}, run.config["seed"], name)
        ok = s["status"] == "pass" and s["sample"]["satisfied_pre"] > 0
        bad += not ok
        print(f"{rid}: {'holds' if ok else 'FAILS'} ({len(mine)} cases)" + ("" if ok else " " + json.dumps(s)[:600]))
    cmp = hotspot.compare(cases, orig, now)
    print(f"compared with the original: {cmp['status']}, {cmp['cases']} cases, {cmp['free']} left open, "
          f"{cmp['differences']} differences")
    for d in cmp["examples"]:
        print("  ", json.dumps(d)[:400])
    return 0 if bad == 0 and cmp["status"] == "same" and not cmp["unencodable"] else 1


if __name__ == "__main__":
    sys.exit(main())
