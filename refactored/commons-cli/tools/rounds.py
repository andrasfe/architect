"""Measured design rounds on this tree (a stand-in for architect's improve loop until a run can
hold a design that edits inside the original classes).

Every step but one is code. A round is:

  1. measure: the goals of design-target.json on the current tree, and the gap (architect's
     formula: the sum over unmet goals of how far each is over its budget, relative to it);
  2. rank: the parts that miss a goal, worst first (`measure` prints them);
  3. change: the one creative step. Someone copies the tree, changes the code for the worst
     part, and runs `accept` on the copy;
  4. accept: the copy must pass every check (mvn test with the original suite and the new
     tests, the new public-behaviour tests on the 1.4 jar, and `architect check-tree` with
     architect-target.json: roots, the original's suite, perturbed cases, API, hooks, dead
     code), and the goals must satisfy architect's gate target: no met goal becomes unmet, no
     unmet goal moves further from its budget, and the gap gets smaller;
  5. keep or discard: `accept --record` copies an accepted change into the tree and appends the
     round to rounds.jsonl; a rejected one is recorded too, with its reasons.

The run stops (plateau) when two rounds in a row are not accepted, as architect's loop does.

    ARCHITECT_CACHE=... python3 tools/rounds.py measure [DIR]
    ARCHITECT_CACHE=... python3 tools/rounds.py accept DIR --goal G --why TEXT [--record]
"""
import argparse
import datetime
import glob
import json
import os
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
TREE = os.path.dirname(HERE)
ROOT = os.path.dirname(os.path.dirname(TREE))
sys.path.insert(0, ROOT)
sys.path.insert(0, HERE)

import measure as M  # noqa: E402
from architect import architecture as A, assemble, concerns, machine, quality  # noqa: E402
from architect.state import Run  # noqa: E402

RUN = os.path.join(ROOT, "runs", "commons-cli")
LOG = os.path.join(TREE, "rounds.jsonl")
JAR = None


def _srcs(d):
    return sorted(glob.glob(os.path.join(d, "**", "*.java"), recursive=True))


def values(run, src):
    """Every measured number of one version, from its class files."""
    entries = json.load(open(run.p("boundary.json")))["entries"]
    ins = machine.inputs(run)
    orig = M.build(_srcs(ins["sources"]))
    cls = M.build(_srcs(src))
    _, oc, _, _ = M.measure(run.cache, orig, entries)
    _, tc, tck, tcy = M.measure(run.cache, cls, entries)
    oix, oms, oacc = assemble._measure(run.cache, orig, [])
    ix, ms, _ = assemble._measure(run.cache, cls, [])
    cc = A.cc_index(run.cache, cls)
    common = sorted(set(oc) & set(tc))
    s = quality.summary(ms)
    methods = []
    for m in quality.live(ix, ms["api_methods"]):
        c, sig = concerns.split_mid(m)
        methods.append([cc.get(c, {}).get(sig, [1])[0], f"{c.rsplit('.', 1)[1]}.{sig.split('(')[0]}"])
    methods.sort(key=lambda x: (-x[0], x[1]))
    return {
        "entry_cost": sum(tc[e]["cost"] for e in common),
        "entries_costlier": sum(tc[e]["cost"] > oc[e]["cost"] * 1.1 for e in common),
        "live_cc": s["live_cc"], "max_cc": s["max_cc"],
        "median_wmc": A._median([v["wmc"] for v in tck.values()]),
        "median_cbo": A._median([v["cbo"] for v in tck.values()]),
        "lcom4_over_1": s["lcom4_over_1"], "clone_groups": s["clone_groups"], "forwarders": s["forwarders"],
        "cycles": len(tcy), "classes": s["classes"],
        "hooks_bypassed": len(quality.bypassed_hooks(oix, ix, oms["api_methods"], oacc)),
        "api_removed": len(quality.compare_api(oms, ms)),
        "_methods": methods,
        "_classes": sorted(([c.rsplit('.', 1)[1], v["wmc"]] for c, v in tck.items()), key=lambda x: (-x[1], x[0]))[:12],
    }


def original_values(run):
    return values(run, machine.inputs(run)["sources"])


def counted(target, v):
    """Methods the max_cc goal counts: all live ones but those the target exempts, each with the
    design review's reason (a flat dispatch whose every split was rejected or vetoed)."""
    ex = target.get("exempt", {}).get("max_cc", {})
    return [m for m in v["_methods"] if m[1] not in ex]


def goals(target, v, orig):
    out = []
    v = dict(v, max_cc=max((m[0] for m in counted(target, v)), default=0))
    for k, b in sorted(target["budgets"].items()):
        bud = orig[k] if b == "original" else b
        val = v[k]
        met = val <= bud
        out.append({"goal": k, "value": val, "budget": bud, "met": met, "over": 0 if met else val - bud})
    return out


def gap(gs):
    return round(sum(g["over"] / max(g["budget"] or 0, 1) for g in gs if not g["met"]), 6)


def ranked(target, v):
    """The parts that miss a goal, worst first: methods over max_cc, then classes by WMC."""
    b = target["budgets"].get("max_cc")
    over = [m for m in counted(target, v) if b is not None and b != "original" and m[0] > b]
    return {"methods_over_max_cc": over, "largest_classes": v["_classes"][:6]}


def excess(target, v):
    """Complexity above the max_cc budget, summed over methods: the tie-break when a round brings
    some, but not all, of the most complex methods under the budget (the gap sees only the maximum)."""
    b = target["budgets"].get("max_cc")
    return sum(m[0] - b for m in counted(target, v) if isinstance(b, int) and m[0] > b)


def load_target():
    return json.load(open(os.path.join(TREE, "design-target.json")))


def cmd_measure(run, d):
    t = load_target()
    o = original_values(run)
    v = values(run, os.path.join(d, "src", "main", "java"))
    gs = goals(t, v, o)
    print(f"gap {gap(gs)}, complexity above max_cc {excess(t, v)}")
    for g in gs:
        print(f"  {g['goal']:18} {g['value']:>6} budget {g['budget']:>6}  {'met' if g['met'] else 'UNMET'}")
    print("other numbers:", {k: x for k, x in v.items() if not k.startswith("_") and k not in t["budgets"]})
    print("worst parts:", json.dumps(ranked(t, v)))
    return 0


def checks(run, d):
    """Every check a change must pass; [] when all pass."""
    probs = []
    r = subprocess.run(["mvn", "-q", "-B"] + (["-s", os.environ["MVN_SETTINGS"]] if os.environ.get("MVN_SETTINGS") else [])
                       + ["clean", "test"], cwd=d, capture_output=True, text=True)
    if r.returncode:
        probs.append("mvn test failed: " + (r.stdout + r.stderr)[-1500:])
    jar = os.path.join(run.cache, "inputs")
    jars = glob.glob(os.path.join(RUN, ".cache", "inputs", "*", "commons-cli-1.4.jar")) or \
        glob.glob(os.path.join(jar, "*", "commons-cli-1.4.jar"))
    if jars:
        r = subprocess.run(["sh", os.path.join(d, "tools", "new_tests_on_original.sh"), jars[0]], capture_output=True, text=True)
        if r.returncode:
            probs.append("new public-behaviour tests fail on 1.4: " + (r.stdout + r.stderr)[-800:])
    else:
        probs.append("commons-cli-1.4.jar not found in the run's cache: the new tests were not run on 1.4")
    res = assemble.check_tree(run, d, os.path.join(d, "architect-target.json"))
    if res["result"] != "pass":
        probs += ["check-tree: " + p for p in res["problems"]]
    return probs


def cmd_accept(run, d, goal, why, record, review=False):
    t = load_target()
    o = original_values(run)
    before = values(run, os.path.join(TREE, "src", "main", "java"))
    after = values(run, os.path.join(d, "src", "main", "java"))
    gb, ga = goals(t, before, o), goals(t, after, o)
    reasons = []
    for x, y in zip(gb, ga):
        if x["met"] and not y["met"]:
            reasons.append(f"{y['goal']} was met ({x['value']} <= {x['budget']}) and is now {y['value']}")
        if not x["met"] and y["over"] > x["over"]:
            reasons.append(f"{y['goal']} moved further from its budget: {x['value']} -> {y['value']} (budget {y['budget']})")
    xb, xa = excess(t, before), excess(t, after)
    if xa > xb:
        reasons.append(f"complexity above the max_cc budget grew: {xb} -> {xa}")
    if not review and (gap(ga) > gap(gb) or gap(ga) == gap(gb) and xa >= xb):
        reasons.append(f"no progress: gap {gap(gb)} -> {gap(ga)}, complexity above max_cc {xb} -> {xa}")
    if not reasons:
        reasons = checks(run, d)
    ok = not reasons
    entry = {"time": datetime.datetime.now(datetime.timezone.utc).isoformat(timespec="seconds"),
             "kind": "review" if review else "round", "goal": goal, "why": why,
             "accepted": ok, "reasons": reasons, "gap": [gap(gb), gap(ga)], "excess": [xb, xa],
             "budgets": t["budgets"],
             "before": {k: v for k, v in before.items() if not k.startswith("_")},
             "after": {k: v for k, v in after.items() if not k.startswith("_")}}
    print(json.dumps(entry, indent=1))
    if record:
        with open(LOG, "a") as f:
            f.write(json.dumps(entry, sort_keys=True) + "\n")
        if ok:
            src, dst = os.path.join(d, "src"), os.path.join(TREE, "src")
            shutil.rmtree(dst)
            shutil.copytree(src, dst)
    return 0 if ok else 20


def main():
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest="cmd", required=True)
    s = sub.add_parser("measure")
    s.add_argument("dir", nargs="?", default=TREE)
    for name in ("accept", "review"):
        # review: a fix the design review asked for; it must pass every check and the ratchet,
        # but need not shrink the gap
        s = sub.add_parser(name)
        s.add_argument("dir")
        s.add_argument("--goal", required=True)
        s.add_argument("--why", required=True)
        s.add_argument("--record", action="store_true")
    a = ap.parse_args()
    run = Run(RUN)
    if a.cmd == "measure":
        return cmd_measure(run, os.path.abspath(a.dir))
    return cmd_accept(run, os.path.abspath(a.dir), a.goal, a.why, a.record, review=a.cmd == "review")


if __name__ == "__main__":
    sys.exit(main())
