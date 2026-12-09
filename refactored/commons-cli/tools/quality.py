"""Branch coverage (OpenClover) and mutation score (PIT) of this tree's main code, measured by
the whole test suite, checked against TARGET.md's goals 9 and 10. Both tools are Apache-2.0
and run from the pom's `quality` profile.

    python3 tools/quality.py [--settings MAVEN_SETTINGS] [--survivors] [--no-run]

Exit 0 when branch coverage >= 90% and the mutation score >= 90%.
"""
import argparse
import collections
import os
import subprocess
import sys
import xml.etree.ElementTree as ET

TREE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BRANCH_GOAL, MUTATION_GOAL = 0.90, 0.90


def mvn(settings, *goals):
    cmd = ["mvn", "-q", "-B", "-P", "quality"] + (["-s", settings] if settings else []) + list(goals)
    r = subprocess.run(cmd, cwd=TREE, capture_output=True, text=True)
    if r.returncode:
        sys.exit(r.stdout[-3000:] + r.stderr[-3000:])


def coverage():
    root = ET.parse(os.path.join(TREE, "target", "site", "clover", "clover.xml")).getroot()
    rows, tot = {}, collections.Counter()
    for f in root.iter("file"):
        if "/src/main/" not in (f.get("path") or ""):
            continue
        m = {k: int(v) for k, v in f.find("metrics").attrib.items() if v.isdigit()}
        rows[f.get("name")] = m
        for k in ("conditionals", "coveredconditionals", "statements", "coveredstatements"):
            tot[k] += m.get(k, 0)
    return rows, tot


def mutations():
    root = ET.parse(os.path.join(TREE, "target", "pit-reports", "mutations.xml")).getroot()
    out = []
    for m in root.iter("mutation"):
        out.append({"status": m.get("status"), "class": m.findtext("mutatedClass"), "method": m.findtext("mutatedMethod"),
                     "line": m.findtext("lineNumber"), "what": m.findtext("description")})
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--settings")
    ap.add_argument("--survivors", action="store_true")
    ap.add_argument("--no-run", action="store_true", help="read the last reports only")
    args = ap.parse_args()
    if not args.no_run:
        mvn(args.settings, "clean", "clover:setup", "test", "clover:clover")
        mvn(args.settings, "test-compile", "org.pitest:pitest-maven:mutationCoverage")
    rows, tot = coverage()
    branch = tot["coveredconditionals"] / max(tot["conditionals"], 1)
    stmt = tot["coveredstatements"] / max(tot["statements"], 1)
    ms = mutations()
    killed = sum(m["status"] in ("KILLED", "TIMED_OUT", "MEMORY_ERROR") for m in ms)
    score = killed / max(len(ms), 1)
    print(f"branch coverage {tot['coveredconditionals']}/{tot['conditionals']} = {branch:.1%} (goal {BRANCH_GOAL:.0%}); "
          f"statements {stmt:.1%}")
    print(f"mutation score {killed}/{len(ms)} = {score:.1%} (goal {MUTATION_GOAL:.0%})")
    per = collections.defaultdict(collections.Counter)
    for m in ms:
        per[m["class"].rsplit(".", 1)[1]][m["status"] in ("KILLED", "TIMED_OUT", "MEMORY_ERROR")] += 1
    for c, n in sorted(per.items(), key=lambda kv: -kv[1][False]):
        if n[False]:
            print(f"   {c:34} {n[False]:3} of {n[True] + n[False]:3} mutants live")
    if args.survivors:
        for m in sorted(ms, key=lambda m: (m["class"], int(m["line"]))):
            if m["status"] not in ("KILLED", "TIMED_OUT", "MEMORY_ERROR"):
                print(f"{m['class'].rsplit('.', 1)[1]}:{m['line']} {m['method']} {m['status']}: {m['what']}")
    return 0 if branch >= BRANCH_GOAL and score >= MUTATION_GOAL else 1


if __name__ == "__main__":
    sys.exit(main())
