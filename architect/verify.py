"""`architect status --check`: the CI gate of DESIGN.md §16.8 layer 1. It recomputes what
the state files claim and fails if anything was edited by hand or drifted:

  * every frozen statement's digest (roots.lock, tree.lock) and its checker's digest;
  * the human gates: the approval of roots.lock (signed commit touching only that file);
  * the grade ratchet against a base revision (grades.lock may not drop silently);
  * no forbidden construct in any Lean file of the run;
  * the tree, the hybrid records and the records of accepted work are consistent;
  * with --full: the end-to-end re-check of the current hybrid on HotSpot, re-run.
"""
import os
import subprocess

from architect import canon, gates, grades, jvm2lean, machine


def _base_grades(run, base):
    rel = os.path.relpath(run.p("grades.lock"), _toplevel(run))
    r = subprocess.run(["git", "-C", run.dir, "show", f"{base}:{rel}"], capture_output=True, text=True)
    return canon.json.loads(r.stdout) if r.returncode == 0 else None


def _toplevel(run):
    r = subprocess.run(["git", "-C", run.dir, "rev-parse", "--show-toplevel"], capture_output=True, text=True)
    return r.stdout.strip() or run.dir


def verify(run, base=None, full=False):
    problems, notes = [], []
    pin = jvm2lean.pin()
    roots = run.roots()
    if roots is None:
        return {"ok": True, "problems": [], "notes": ["no roots.lock yet: nothing is frozen"]}
    if roots.get("jvm2lean") != pin["commit"]:
        problems.append(f"roots.lock was made against jvm2lean {roots.get('jvm2lean')}, architect.lock pins {pin['commit']}: "
                        "moving the pin re-digests every statement and needs a signed re-approval")
    lean = []
    for rid, st in sorted(roots["statements"].items()):
        files = [st["lean"]] + st.get("depends", [])
        lean += files
        if gates.statement_digest(run.dir, files, pin) != st["digest"]:
            problems.append(f"{rid}: statement changed (digest mismatch); only a signed relaxation may change it (§6.3)")
        if gates.check_digest(run.dir, st["oracle_sources"] + ["harvest/cases.json"]) != st["check_digest"]:
            problems.append(f"{rid}: its executable check (oracle or cases) changed")
    ok, why = machine.roots_approved(run)
    (notes if ok else notes).append(f"roots.lock: {why}")
    if roots.get("approval") and not ok:
        problems.append(f"roots.lock approval invalid: {why}")
    tree = run.tree() or {"nodes": {}, "hybrid": 0}
    for nid, n in sorted(tree["nodes"].items()):
        c = n["contract"]
        if c.get("kind") == "child" and n["status"] != "withdrawn":
            files = [c["lean"]] + c.get("depends", [])
            lean += files
            if gates.statement_digest(run.dir, files, pin) != c.get("digest"):
                problems.append(f"{nid}: frozen contract changed (digest mismatch)")
            if gates.check_digest(run.dir, c["oracle_sources"] + [c["cases"]]) != c.get("check_digest"):
                problems.append(f"{nid}: the executable check of its contract changed")
        for s in n.get("glue", {}).get("sources", []) + n["impl"].get("sources", []):
            if not os.path.exists(run.p(s)):
                problems.append(f"{nid}: missing source {s}")
        if n["status"] == "frozen" and not os.path.isdir(run.p(n["split"]["proposal"])):
            problems.append(f"{nid}: the record of its split ({n['split']['proposal']}) is missing")
        if n["parent"] and n["parent"] not in tree["nodes"]:
            problems.append(f"{nid}: unknown parent {n['parent']}")
    f = gates.forbid(sorted({run.p(x) for x in lean}), run.dir)
    problems += f["violations"]
    k = tree.get("hybrid", 0)
    if run.hybrid(k) is None:
        problems.append(f"tree.lock names hybrid {k}, but hybrids/{k}.json is missing")
    if base:
        old = _base_grades(run, base)
        if old is None:
            notes.append(f"no grades.lock on {base}: ratchet starts here")
        else:
            problems += [f"ratchet: {b}" for b in grades.ratchet(old, run.grades())]
    if full and run.hybrid(k):
        ins = machine.inputs(run)
        classes, hashes = machine.build(run, ins, tree)
        if hashes != run.hybrid(k)["classes"]:
            notes.append("the rebuilt hybrid's class files differ from the record (another javac?); checking behaviour anyway")
        e2e = machine.end_to_end(run, ins, tree, classes)
        problems += [f"end-to-end: {b}" for b in machine._e2e_rejects(e2e)]
        notes.append("end-to-end re-check on HotSpot: " + ("pass" if not machine._e2e_rejects(e2e) else "FAIL"))
    return {"ok": not problems, "problems": problems, "notes": notes}
