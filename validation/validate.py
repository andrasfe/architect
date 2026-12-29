#!/usr/bin/env python3
"""Does a design measure see planted defects, and leave edits alone that change nothing? (DESIGN.md §18.11)

    python3 validation/validate.py                      the pointers, one plant of each kind on three designs: a quick look
    python3 validation/validate.py --all                every plant on record (CI); the quick look once passed a rule that fails here
    python3 validation/validate.py --all --analyzers    the outside analyzers too
    ... --write                                         and put the result on record in validation/results.json

Plant.java edits finished designs of this repository: D_* makes a design worse in a known way, N_* leaves it as
good as it was. Which edits are used is on record (plants.json): each compiled and gave the original's test
results when it was chosen. The three kinds added for the pointers change no code that runs. Every edit is
measured as an agent sees it, by the feedback between the design and the edited design (feedback.delta):
  worse   something new was found      better   something is gone and nothing new was found
criteria.json says what a measure claims to see and what it has to reach, and which of that was fixed beforehand:
  sees      worse in at least 80% of the edits of a defect it claims
  inverted  better in more than 10% of the edits of any defect: it rewards a worse design
  neutral   reacts to at most 5% of the neutral edits
A planted defect is one the author of Plant.java calls a defect. Passing shows that a measure works as it
claims. It does not show that reviewers care, or that a design with fewer hits is better.
Exits 1 when a rule that is shown to agents reacts to neutral edits, does not see what it claims, or
changed its verdict against the record.
"""
import argparse
import concurrent.futures
import json
import os
import random
import re
import shutil
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(HERE)
sys.path.insert(0, REPO)
from architect import analyzers, assemble, canon, feedback, hotspot, pointers, structure  # noqa: E402

DESIGNS = {
    "csv_with": "measurements/unseen-library/results/with-architect",
    "csv_without": "measurements/unseen-library/results/without-architect",
    "cli_design2": "refactored/commons-cli-design2/src/main/java",
    **{f"json_{x}": f"measurements/unseen-library-2/results/{x}" for x in ("a1", "a2", "a3", "b1", "b2", "b3")},
}
FEW = ("csv_without", "json_b3", "cli_design2")
ADDED = ("D_loosened", "D_leftover", "D_retyped")       # for the pointers; not in the pilot's list
PER = 3
TOOLS = ("pmd", "cpd", "spotbugs", "checkstyle")


def reformat(src):
    """Neutral: two-space indents, no blank lines, no line comments standing alone."""
    for f in pointers.java_files(src):
        out = []
        for line in canon.read_text(f).split("\n"):
            s = line.lstrip(" ")
            if s.strip() and not s.startswith("//"):
                k = len(line) - len(s)
                out.append(" " * (k // 2 if not s.startswith("*") else (k - 1) // 2 + 1) + s)
        write(f, "\n".join(out) + "\n")


def write(path, text):
    with open(path, "w", encoding="utf-8", newline="") as f:
        f.write(text)


def plants(cache, src, name, on_record):
    """{kind: [candidate]} of the edits to run on one design."""
    r = subprocess.run(["java", "-cp", structure.tool(cache, os.path.join(HERE, "Plant.java")), "Plant", src],
                       capture_output=True, text=True, encoding="utf-8")
    if r.returncode:
        raise SystemExit(f"Plant.java failed on {name}:\n{r.stderr[-2000:]}")
    by = {}
    for line in r.stdout.split("\n"):
        if line:
            c = json.loads(line)
            by.setdefault(c["op"], {})[c["site"]] = c
    out = {}
    for op, sites in on_record.items():
        lost = [s for s in sites if op != "N_reformat" and s not in by.get(op, {})]
        if lost:
            raise SystemExit(f"{name}: {op} at {lost[0]} is on record and Plant.java no longer makes it")
        out[op] = [by[op][s] if op != "N_reformat" else {"op": op, "site": s} for s in sites]
    for op in ADDED:
        some = [c for _, c in sorted(by.get(op, {}).items())]
        random.Random(f"{name}/{op}").shuffle(some)
        out[op] = some[:PER]
    return out


def edit(cand, src, dst):
    shutil.copytree(src, dst)
    if cand["op"] == "N_reformat":
        return reformat(dst)

    def there(f):
        return os.path.join(dst, os.path.relpath(os.path.realpath(f), src))
    per = {}
    for f, start, end, text in cand["edits"]:
        per.setdefault(f, set()).add((start, end, text))
    for f, es in per.items():
        b = canon.read_text(f)
        for start, end, text in sorted(es, reverse=True):
            b = b[:start] + text + b[end:]
        write(there(f), b)
    for f in cand["del"]:
        os.remove(there(f))
    for f, text in cand["new"].items():
        if text.startswith("RENAME:"):
            os.rename(there(f), os.path.join(os.path.dirname(there(f)), os.path.basename(text)))
        else:
            write(there(f), text)


def look(cache, root, original, with_tools):
    """(findings by measure, sources) of the tree in root/src/main/java."""
    src = os.path.join(root, assemble.SRC)
    classes = assemble.compile_tree(root, os.path.join(root, "classes"))
    out = {r: [] for r in pointers.STATUS}
    for x in pointers.find(cache, src, classes, original, every=True):
        out[x["rule"]].append(x)
    if with_tools:
        found = analyzers.analyze(cache, src, classes)
        out.update({t: [x for x in found if x["tool"] == t] for t in TOOLS}, findings=found)
    return out, feedback.sources(src)


def measure(cache, base, src, was, was_src, cand, with_tools):
    """{measure: "worse" | "better" | "same"} of one edit."""
    root = tempfile.mkdtemp(prefix="architect-plant-")
    try:
        os.makedirs(os.path.dirname(os.path.join(root, assemble.SRC)))
        edit(cand, src, os.path.join(root, assemble.SRC))
        now, now_src = look(cache, root, src, with_tools)
    except hotspot.GateError as e:
        raise SystemExit(f"{base}: {cand['op']} at {cand['site']}: {e}")
    finally:
        shutil.rmtree(root, ignore_errors=True)
    res = {}
    for m in now:
        d = feedback.delta(was[m], now[m], was_src, now_src)
        res[m] = "worse" if d["new"] else "better" if d["gone"] else "same"
    return res


def judge(rows, criteria):
    """{measure: {"per_kind": {kind: [worse, better, edits]}, "sees", "misses", "inverted", "neutral", "pass"}}"""
    kinds, out = sorted({op for op, _ in rows}), {}
    for m in sorted(rows[0][1]):
        per = {k: [sum(r[m] == w for op, r in rows if op == k) for w in ("worse", "better")] + [sum(op == k for op, _ in rows)]
               for k in kinds}
        claims = criteria["claims"][m]
        sees = [k for k in claims if per[k][0] >= criteria["sees"] * per[k][2]]
        inverted = [k for k in kinds if k[0] == "D" and per[k][1] > criteria["inverted"] * per[k][2]]
        neutral = [sum(per[k][0] + per[k][1] for k in kinds if k[0] == "N"), sum(per[k][2] for k in kinds if k[0] == "N")]
        out[m] = {"per_kind": per, "sees": sees, "misses": [k for k in claims if k not in sees], "inverted": inverted,
                  "neutral": neutral, "pass": len(sees) == len(claims) and not inverted
                  and neutral[0] <= criteria["neutral"] * neutral[1]}
    return out


def main():
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("--all", action="store_true", help="every plant on record on all nine designs")
    ap.add_argument("--analyzers", action="store_true", help="measure the outside analyzers too")
    ap.add_argument("--write", action="store_true", help="write validation/results.json")
    ap.add_argument("--jobs", type=int, default=max(2, (os.cpu_count() or 2) // 4))
    a = ap.parse_args()
    cache = os.environ.get("ARCHITECT_CACHE") or os.path.join(REPO, ".cache-architect")
    criteria, chosen = canon.load(os.path.join(HERE, "criteria.json")), canon.load(os.path.join(HERE, "plants.json"))
    names = sorted(DESIGNS) if a.all else FEW
    rows = []
    with tempfile.TemporaryDirectory(prefix="architect-designs-") as tmp:
        tmp = os.path.realpath(tmp)
        with concurrent.futures.ThreadPoolExecutor(a.jobs) as ex:
            def base(name):
                root = os.path.join(tmp, name)
                src = os.path.join(root, assemble.SRC)
                shutil.copytree(os.path.join(REPO, DESIGNS[name]), src)
                for f in pointers.java_files(src):
                    write(f, re.sub(r"\r\n?", "\n", canon.read_text(f)))
                was, was_src = look(cache, root, src, a.analyzers)
                return name, src, was, was_src, plants(cache, src, name, chosen[name])
            work = [(name, src, was, was_src, c) for name, src, was, was_src, by in ex.map(base, names)
                    for op, cs in sorted(by.items()) for c in (cs if a.all else cs[:1])]
            done = ex.map(lambda w: (w[4]["op"], measure(cache, *w, a.analyzers)), work)
            rows = list(done)
    res = judge(rows, criteria)
    kinds = sorted({op for op, _ in rows})
    print(f"{len(rows)} edits of {len(names)} designs; each cell: worse/better of all edits of the kind\n")
    print("| measure | " + " | ".join(k[2:] for k in kinds) + " | verdict |\n|---|" + "---:|" * len(kinds) + "---|")
    for m, r in res.items():
        why = [f"misses {', '.join(x[2:] for x in r['misses'])}"] if r["misses"] else []
        why += [f"better under {', '.join(x[2:] for x in r['inverted'])}"] if r["inverted"] else []
        why += [f"reacts to {r['neutral'][0]} of {r['neutral'][1]} neutral edits"] if r["neutral"][0] else []
        print(f"| {m} | " + " | ".join(f"{r['per_kind'][k][0]}/{r['per_kind'][k][1]} of {r['per_kind'][k][2]}" for k in kinds)
              + f" | {'pass' if r['pass'] else 'FAIL'}{': ' + '; '.join(why) if why else ''} |")
    path = os.path.join(HERE, "results.json")
    if a.write:
        canon.dump(path, {"edits": len(rows), "designs": list(names), "thresholds": {k: criteria[k] for k in ("sees", "inverted", "neutral")}, "versions": {
            "pointers": pointers.VERSION, "feedback": feedback.VERSION, **{t: v["url"].rsplit("/", 1)[-1] for t, v in analyzers.TOOLS.items()}},
            "measures": res})
    was = {} if a.write else (canon.load(path, {}) or {}).get("measures", {})
    bad = [f"{m}: shown to agents, and {'reacts to neutral edits' if r['neutral'][0] > criteria['neutral'] * r['neutral'][1] else 'misses what it claims'}"
           for m, r in res.items() if pointers.STATUS.get(m) == "shown" and (r["misses"] or r["neutral"][0] > criteria["neutral"] * r["neutral"][1])]
    bad += [f"{m}: on record as {'pass' if was[m]['pass'] else 'fail'}, now {'pass' if r['pass'] else 'fail'}"
            for m, r in res.items() if a.all and m in was and m in pointers.STATUS and was[m]["pass"] != r["pass"]]
    print("\n" + ("\n".join(bad) if bad else "every rule that is shown sees what it claims and leaves neutral edits alone"))
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
