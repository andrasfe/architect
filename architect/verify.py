"""`architect status --check`: the CI gate of DESIGN.md §16.8 layer 1. It recomputes what
the state files claim and fails if anything was edited by hand or drifted:

  * every frozen statement's digest (roots.lock, tree.lock) and its checker's digest, and
    the digest of every frozen source file (glue, witnesses, leaves);
  * the approval of roots.lock covers the statements, the boundary and run.json; under the
    automatic policy (the default) it was made by architect and is in the run log, under the
    opt-in human policies it is a signed commit (or a merged pull request) touching only
    roots.lock; the same for downgrades.json, which an automatic run may not have;
  * every grade, recomputed from the gate results recorded with it;
  * against a base revision: the grade ratchet, and that what was frozen there still is: the
    roots, their checks, the boundary and run.json only grew, and the log continues the
    base's. The files of a branch can all agree with each other, and replay, around roots the
    branch weakened; only the base knows better;
  * no forbidden construct in any Lean file of the run;
  * with --full: the whole run replayed from its log and its records, in a scratch copy, on
    HotSpot, and every state file compared byte for byte with the committed one. Nothing an
    agent or a person wrote into a state file survives that.
"""
import os
import shutil
import subprocess
import tempfile

from architect import canon, gates, grades, journal, jvm2lean, machine, plans, review
from architect.state import Run

STATE = ("roots.lock", "tree.lock", "grades.lock", "budget.json", "runlog.jsonl")


def _toplevel(run):
    r = subprocess.run(["git", "-C", run.dir, "rev-parse", "--show-toplevel"], capture_output=True, text=True)
    return r.stdout.strip() or run.dir


def _text_at(run, base, name):
    rel = os.path.relpath(run.p(name), _toplevel(run))
    r = subprocess.run(["git", "-C", run.dir, "show", f"{base}:{rel}"], capture_output=True, text=True, encoding="utf-8")
    return r.stdout if r.returncode == 0 else None


def _at(run, base, name):
    t = _text_at(run, base, name)
    return None if t is None else canon.json.loads(t)


def against_base(run, base):
    """(problems, notes): what the run on `base` had frozen and this one no longer has
    (§6.3). Once split work has begun there, a root is never changed or dropped, the inputs
    only grow as `architect grow` grows them, and the log only gets longer."""
    r = subprocess.run(["git", "-C", run.dir, "rev-parse", "--verify", "--quiet", f"{base}^{{commit}}"], capture_output=True)
    if r.returncode:
        return [f"base {base}: no such revision here, so nothing can be compared with it (fetch it first)"], []
    old = _at(run, base, "roots.lock")
    if old is None:
        return [], [f"no roots.lock on {base}: nothing was frozen there"]
    if not machine.progressed(_at(run, base, "tree.lock")):
        return [], [f"no split work on {base} yet: its roots may still change"]
    roots = run.roots()
    if roots is None:
        return [f"roots.lock: gone, but split work has begun on {base}"], []
    out = []
    def pinned(lock, st):
        return dict({k: v for k, v in st.items() if k != "tier"}, oracle_class=st.get("oracle_class", lock["oracle_class"]))
    for rid, st in sorted(old["statements"].items()):
        now = roots["statements"].get(rid)
        if now is None:
            out.append(f"{rid}: a root on {base}, dropped here")
            continue
        a, b = pinned(old, st), pinned(roots, now)
        diff = sorted(k for k in set(a) | set(b) if a.get(k) != b.get(k))
        if diff:
            out.append(f"{rid}: not the root frozen on {base} ({', '.join(diff)} changed)")
    out += machine.boundary_changes(_at(run, base, "boundary.json") or {}, run.boundary())
    was = _at(run, base, "run.json") or {}
    diff = sorted(k for k in set(was) | set(run.config) if k != "human_gate" and was.get(k) != run.config.get(k))
    if diff:
        out.append(f"run.json: {', '.join(diff)} changed")
    ev = {e["id"]: e for e in canon.load(run.p("harvest", "evidence.json"), {"evidence": []})["evidence"]}
    out += [f"evidence {e['id']} changed or was removed"
            for e in (_at(run, base, "harvest/evidence.json") or {"evidence": []})["evidence"] if ev.get(e["id"]) != e]
    log = (_text_at(run, base, "runlog.jsonl") or "").splitlines()
    mine = canon.read_text(run.p("runlog.jsonl")).splitlines() if os.path.exists(run.p("runlog.jsonl")) else []
    if mine[:len(log)] != log:
        k = next((i for i, x in enumerate(log) if i >= len(mine) or mine[i] != x), 0)
        out.append(f"runlog.jsonl: step {k + 1} is not the one on {base}; a log only grows (if {base} has moved on, "
                   "merge it and do this branch's steps again on top)")
    return [f"base: {x}; what was frozen never changes: that is a new run, in a new directory (§6.3)"
            if not x.startswith("runlog") else f"base: {x}" for x in out], []


def _policy_value(run, rel, rev):
    r = subprocess.run(["git", "-C", run.dir, "show", f"{rev}:{rel}"], capture_output=True, text=True)
    try:
        return canon.json.loads(r.stdout).get("human_gate", "automatic") if r.returncode == 0 else None
    except ValueError:
        return None


def _person_approved_before(run, top, sha):
    """Did any version of roots.lock before commit `sha` carry a person's approval?"""
    rel = os.path.relpath(run.p("roots.lock"), top)
    log = subprocess.run(["git", "-C", run.dir, "log", "--format=%H", f"{sha}^", "--", rel],
                         capture_output=True, text=True)
    for c in log.stdout.split():
        r = subprocess.run(["git", "-C", run.dir, "show", f"{c}:{rel}"], capture_output=True, text=True)
        try:
            a = canon.json.loads(r.stdout).get("approval") if r.returncode == 0 else None
        except ValueError:
            a = None
        if a and a.get("by") != machine.AUTOMATIC_BY:
            return True
    return False


def _left_a_person(run):
    """A run that a person approved under an opt-in human gate leaves it only by that
    person's signed commit: otherwise an agent could switch it to automatic and approve
    itself. The commit that last changed human_gate from signed-commit or github-merge to
    automatic, if the roots.lock before it carried a person's approval, must be signed."""
    if not machine.automatic(run):
        return []
    top = _toplevel(run)
    rel = os.path.relpath(run.p("run.json"), top)
    log = subprocess.run(["git", "-C", run.dir, "log", "--first-parent", "--format=%H", "--", rel],
                         capture_output=True, text=True)
    for sha in log.stdout.split():                 # newest first
        now, before = _policy_value(run, rel, sha), _policy_value(run, rel, sha + "^")
        if now == "automatic" and before in ("signed-commit", "github-merge"):
            if not _person_approved_before(run, top, sha):
                return []                          # no person ever approved: nothing of theirs is undone
            ok, why = gates.git_human_gate(run.dir, run.p("run.json"), "gate-policy", at=sha)
            return [] if ok else [f"run.json: {sha[:12]} switched a person-approved run to automatic "
                                  f"without their signed commit ({why})"]
    return []


def _gate_policy(run):
    """A run on the weaker gate (`human_gate: github-merge`) must have been put on it by the
    strong one: the commit that introduced that value in run.json (on the first-parent line)
    is a signed commit touching only run.json and roots.lock (DESIGN.md §16.5). A merge on
    GitHub cannot switch a run to merges, or the weak gate would authorise itself. Checked
    from history on every verify, approved or not."""
    if run.config.get("human_gate") != "github-merge":
        return []
    rel = os.path.relpath(run.p("run.json"), _toplevel(run))
    log = subprocess.run(["git", "-C", run.dir, "log", "--first-parent", "--format=%H", "--", rel],
                         capture_output=True, text=True)
    shas = log.stdout.split()
    if log.returncode or not shas:
        return ["run.json: human_gate is github-merge, but run.json is not committed, so no one signed that policy off"]

    def value(rev):
        r = subprocess.run(["git", "-C", run.dir, "show", f"{rev}:{rel}"], capture_output=True, text=True)
        try:
            return canon.json.loads(r.stdout).get("human_gate", "signed-commit") if r.returncode == 0 else None
        except ValueError:
            return None
    intro = None
    for sha in shas:                               # newest first: the last commit that set the value
        if value(sha) == "github-merge" and value(sha + "^") != "github-merge":
            intro = sha
            break
    if intro is None:
        return ["run.json: cannot find the commit that set human_gate to github-merge"]
    ok, why = gates.git_human_gate(run.dir, run.p("run.json"), "gate-policy", at=intro)
    return [] if ok else [f"run.json: human_gate was set to github-merge in {intro[:12]} without a signed commit ({why})"]


def verify(run, base=None, full=False):
    if os.path.exists(run.p(journal.DIR)):
        # only reported: a check that put the journal's copy back would check that copy, not the files here
        return {"ok": False, "notes": [], "problems": [
            f"{journal.DIR}/: a step ({journal.pending(run.dir)}) is running or did not finish; if none is running, "
            "`architect next` puts the state back as it was before it"]}
    problems, notes = [], []
    pin = jvm2lean.pin()
    if base:
        p, n = against_base(run, base)
        problems += p
        notes += n
    roots = run.roots()
    if roots is None:
        return {"ok": not problems, "problems": problems, "notes": notes + ["no roots.lock yet: nothing is frozen"]}
    if machine.gate_policy(run) not in machine.GATE_POLICIES:
        problems.append(f"run.json: unknown human_gate {machine.gate_policy(run)!r} (one of {', '.join(machine.GATE_POLICIES)})")
    if roots.get("jvm2lean") != pin["commit"]:
        problems.append(f"roots.lock was made against jvm2lean {roots.get('jvm2lean')}, architect.lock pins {pin['commit']}: "
                        "moving the pin re-digests every statement and needs a re-approval")
    lean = []
    for rid, st in sorted(roots["statements"].items()):
        files = [st["lean"]] + st.get("depends", [])
        lean += files
        if gates.statement_digest(run.dir, files, pin) != st["digest"]:
            problems.append(f"{rid}: statement changed (digest mismatch); a frozen statement never changes silently (§6.3)")
        if gates.check_digest(run.dir, st["oracle_sources"] + [machine.stmt_cases(st)]) != st["check_digest"]:
            problems.append(f"{rid}: its executable check (oracle or cases) changed")
    problems += _gate_policy(run) + _left_a_person(run)
    ok, why = machine.roots_approved(run)
    notes.append(f"roots.lock: {why}")
    tree = run.tree() or {"nodes": {}, "hybrid": 0, "format": machine.STATE_FORMAT}
    if tree.get("format", 1) != machine.STATE_FORMAT:
        problems.append(f"tree.lock has state format {tree.get('format', 1)}, this architect reads {machine.STATE_FORMAT}")
        return {"ok": False, "problems": problems, "notes": notes}
    progressed = machine.progressed(tree)
    if (roots.get("approval") or progressed) and not ok:
        if (not progressed and run.config.get("human_gate") == "github-merge" and roots.get("approval")
                and os.environ.get("ARCHITECT_DEFAULT_BRANCH_PUSH") != "true"):
            notes.append(f"roots.lock: approval prepared, not yet signed off ({why}); "
                         "squash-merging its pull request on GitHub is the sign-off")
        else:
            problems.append(f"roots.lock approval invalid or missing: {why}")
    if os.path.exists(run.p("downgrades.json")) and machine.automatic(run):
        problems.append("downgrades.json: an automatic run never lowers a grade, so it takes no downgrade entries")
    elif os.path.exists(run.p("downgrades.json")):
        dok, dwhy = machine.human_gate(run, run.p("downgrades.json"), "downgrade")
        if not dok:
            problems.append(f"downgrades.json: {dwhy}")
    for nid, n in sorted(tree["nodes"].items()):
        if n["status"] == "withdrawn":
            continue
        c = n["contract"]
        if c.get("kind") == "child":
            files = [c["lean"]] + c.get("depends", [])
            lean += files
            if gates.statement_digest(run.dir, files, pin) != c.get("digest"):
                problems.append(f"{nid}: frozen contract changed (digest mismatch)")
            if gates.check_digest(run.dir, c["oracle_sources"] + [c["cases"]]) != c.get("check_digest"):
                problems.append(f"{nid}: the executable check of its contract changed")
        for part in ([n["glue"]] if n["status"] == "frozen" else []) + ([n["impl"]] if n["impl"]["kind"] != "old" else []):
            want = part.get("source_digests", {})
            if sorted(want) != sorted(part.get("sources", [])):
                problems.append(f"{nid}: frozen sources are not all pinned")
            for path, d in sorted(want.items()):
                if not os.path.exists(run.p(path)):
                    problems.append(f"{nid}: missing frozen source {path}")
                elif canon.sha256_text(canon.normalized_text(run.p(path))) != d:
                    problems.append(f"{nid}: frozen source {path} changed")
        if n["status"] == "frozen" and not os.path.isdir(run.p(n["split"]["proposal"])):
            problems.append(f"{nid}: the record of its split ({n['split']['proposal']}) is missing")
        if n["parent"] and n["parent"] not in tree["nodes"]:
            problems.append(f"{nid}: unknown parent {n['parent']}")
    gl = run.grades()
    for k, g in sorted(machine.regrade(gl).items()):
        if gl["obligations"][k]["grade"] != g:
            problems.append(f"{k}: grade {gl['obligations'][k]['grade']} does not follow from its recorded gates ({g})")
    problems += _network_marks(run, tree, gl)
    problems += gates.forbid(sorted({run.p(x) for x in lean}), run.dir)["violations"]
    problems += _targets(run) + _plans(run) + _reviews(run)
    k = tree.get("hybrid", 0)
    if run.hybrid(k) is None:
        problems.append(f"tree.lock names hybrid {k}, but hybrids/{k}.json is missing")
    if base:
        old = _at(run, base, "grades.lock")
        if old is None:
            notes.append(f"no grades.lock on {base}: ratchet starts here")
        else:
            problems += [f"ratchet: {b}" for b in grades.ratchet(old, gl, machine.downgrades(run))]
    if full:
        p, n = replay_compare(run)
        problems += p
        notes += n
    return {"ok": not problems, "problems": problems, "notes": notes}


def _targets(run):
    """Every target file was adopted by `architect target`, as it is now (§17.1)."""
    logged = {e["file"]: e["digest"] for e in run.log_entries() if e["cmd"] == "target"}
    d = run.p("targets")
    have = sorted(f"targets/{f}" for f in os.listdir(d)) if os.path.isdir(d) else []
    out = [f"{f}: not adopted by `architect target` (a target is never written by hand)" for f in have if f not in logged]
    out += [f"{f}: adopted, but missing" for f in sorted(logged) if f not in have]
    out += [f"{f}: changed since it was adopted; a new target is adopted as a new file, and only if stricter"
            for f in have if f in logged and canon.digest_obj(canon.load(run.p(f)))[:16] != logged[f]]
    return out


def _plans(run):
    """The likely changes and every comparison of plans were logged by `architect plans`, are as they were, and
    the choice follows from the judges' orders (§18.14)."""
    log = {e["file"]: e for e in run.log_entries() if e["cmd"] in ("changes", "plans")}
    d = run.p("plans")
    have = sorted(f"plans/{f}" for f in os.listdir(d)) if os.path.isdir(d) else []
    out = [f"{f}: not logged by `architect plans` (a comparison is never written by hand)" for f in have if f not in log]
    out += [f"{f}: logged, but missing" for f in sorted(log) if f not in have]
    changes = canon.load(run.p(plans.FILE)) if plans.FILE in have else None
    for f in have:
        if f in log:
            rec = canon.load(run.p(f))
            if canon.digest_obj(rec)[:16] != log[f]["digest"]:
                out.append(f"{f}: changed since it was put on file")
            if f != plans.FILE:
                bad = plans.problems_of(rec, changes, f)
                out += bad or ([] if rec["choice"]["chosen"] == log[f]["chosen"] else [f"{f}: the log says something else about it"])
    return out


def _reviews(run):
    """Every panel record was logged by `architect review`, is as it was, and says what its
    scores and votes give (§18.4). Whether the panel sat cannot be checked: its answers do not replay."""
    log = {e["file"]: e for e in review.logged(run)}
    d = run.p("reviews")
    have = sorted(f"reviews/{f}" for f in os.listdir(d)) if os.path.isdir(d) else []
    out = [f"{f}: not logged by `architect review` (a verdict is never written by hand)" for f in have if f not in log]
    out += [f"{f}: logged, but missing" for f in sorted(log) if f not in have]
    for f in have:
        if f in log:
            rec = canon.load(run.p(f))
            if canon.digest_obj(rec)[:16] != log[f]["digest"]:
                out.append(f"{f}: changed since the panel sat")
            elif rec["tree"] != log[f]["tree"] or rec["verdict"]["accepted"] != log[f]["accepted"]:
                out.append(f"{f}: the log says something else about it")
            out += review.problems_of(rec, f)
    return out


def _network_marks(run, tree, gl):
    """An obligation whose accepted record found network code must say it is unverified (it
    caps the grade at G1, §16.9); the mark cannot be removed by editing grades.lock."""
    out = []
    for k, o in sorted(gl["obligations"].items()):
        n = tree["nodes"].get(o["node"])
        if n is None or o["kind"] not in ("contract", "realizability"):
            continue
        net = None
        if n["impl"].get("proposal"):                       # a leaf: its own record
            c = canon.load(run.p(n["impl"]["proposal"], "check.json")) or {}
            net = c.get("gates", {}).get("concerns", {}).get("network")
        elif n.get("extension_scan") is not None:           # a subsystem an extension added
            net = n["extension_scan"]["network"]
        elif n["parent"]:                                   # a witness: its parent's split record
            sp = tree["nodes"][n["parent"]].get("split", {}).get("proposal")
            c = canon.load(run.p(sp, "check.json")) if sp else None
            net = ((c or {}).get("gates", {}).get("concerns", {}).get("children", {}).get(o["node"], {}) or {}).get("network")
        if net is None:
            out.append(f"{k}: the record it was accepted from has no concern scan")
        elif bool(net) != bool(o.get("unverified")):
            out.append(f"{k}: its record found network code {net}, but grades.lock "
                       f"{'does not mark' if net else 'marks'} it unverified")
    return out


def _strip_state(d):
    for f in STATE:
        if os.path.exists(os.path.join(d, f)):
            os.remove(os.path.join(d, f))
    for sub in ("hybrids", "lessons"):
        shutil.rmtree(os.path.join(d, sub), ignore_errors=True)
    nodes = os.path.join(d, "nodes")
    if os.path.isdir(nodes):
        for n in os.listdir(nodes):
            for sub in os.listdir(os.path.join(nodes, n)):
                if sub != "records":
                    shutil.rmtree(os.path.join(nodes, n, sub), ignore_errors=True)


def _files(d):
    out = {}
    for dp, dns, fs in os.walk(d):
        dns[:] = [x for x in dns if x not in (".cache", "work")]
        for f in fs:
            if f == machine.ASSIGNMENT:
                continue
            with open(os.path.join(dp, f), "rb") as fh:
                out[os.path.relpath(os.path.join(dp, f), d)] = fh.read()
    return out


def replay_compare(run):
    """Replay the run from its log, using only its inputs and the records of accepted work, and
    compare every resulting file with the committed one (DESIGN.md §16.4)."""
    problems, notes = [], []
    tmp = tempfile.mkdtemp(prefix="architect-replay-")
    try:
        d = os.path.join(tmp, "run")
        shutil.copytree(run.dir, d, ignore=shutil.ignore_patterns(".cache", "work", machine.ASSIGNMENT))
        _strip_state(d)
        r = Run(d)
        r.cache = run.cache
        r.replaying = True
        approval = (run.roots() or {}).get("approval")
        entries = run.log_entries()
        last_h = max((e["step"] for e in entries if e["cmd"] == "harvest"), default=None)
        regrow = [e["step"] for e in entries if e["cmd"] in ("harvest", "extend")]
        for e in entries:
            cmd = e["cmd"]
            # what a later extension adds is not there yet at this step
            later = [x for x in entries if x["cmd"] == "extend" and x["step"] > e["step"]]
            r.hidden_roots = {rid for x in later for rid in x["roots"]}
            r.hidden_entries = {en for x in later for en in x["entries"]}
            r.hidden_boundary = {k: {v for x in later for v in x.get("boundary", {}).get(k, [])}
                                 for k in ("types", "exceptions", "observers")}
            r.hidden_boundary = {k: v for k, v in r.hidden_boundary.items() if v}
            r.hidden_targets = {x["file"] for x in entries if x["cmd"] == "target" and x["step"] > e["step"]}
            try:
                if cmd == "harvest" and e["step"] != last_h:
                    # an earlier harvest, decided on inputs that have changed since: the later
                    # one overwrites all it wrote, so only its log line is reproduced
                    r.log({k: v for k, v in e.items() if k != "step"})
                elif cmd == "harvest":
                    machine.harvest(r)
                    if approval and not machine.automatic(r):
                        roots = r.roots()
                        roots["approval"], roots["status"] = approval, "approved"
                        r.write("roots.lock", roots)
                elif cmd == "extend" and last_h is not None and e["step"] < last_h:
                    # an extension a later harvest decided again from scratch: its line only
                    r.log({k: v for k, v in e.items() if k != "step"})
                elif cmd == "extend":
                    machine.extend(r)
                    if approval and not machine.automatic(r):
                        # a person approved the grown roots: their approval, as on file
                        roots = r.roots()
                        roots["approval"], roots["status"] = approval, "approved"
                        r.write("roots.lock", roots)
                elif cmd == "approve" and (any(x > e["step"] for x in regrow) or not machine.automatic(r)):
                    # it approved roots that a later harvest or extension replaced (recorded on
                    # inputs that have grown since), or the run has since opted into a person's
                    # gate, whose approval the harvest step above restored: its line as logged
                    r.log({k: v for k, v in e.items() if k != "step"})
                    if machine.automatic(r) and r.roots():
                        roots = r.roots()
                        roots["approval"] = {k: v for k, v in e.items() if k not in ("cmd", "what", "step")}
                        roots["status"] = "approved"
                        r.write("roots.lock", roots)
                elif cmd == "approve":
                    machine.approve_roots(r, e["by"])
                elif cmd in ("freeze", "leaf"):
                    rec = r.p(e["record"])
                    c = machine.check(r, e["node"], rec)
                    if not c["passed"]:
                        problems.append(f"replay step {e['step']}: the record {e['record']} no longer passes "
                                        f"({c['rejected_by']}: {str(c['explanation'])[:300]})")
                        break
                    machine.apply(r, e["node"], rec, c)
                elif cmd == "evidence":
                    machine.evidence(r, e["gates"], e.get("model_slice") or 0)
                elif cmd == "climb":
                    machine.climb(r, e["event_at"], e["explanation"], e["lesson"])
                elif cmd == "revisit":
                    machine.revisit(r, e["node"], e["why"], e.get("goal"))
                elif cmd == "target":
                    machine.adopt_target(r, canon.load(r.p(e["file"])))
                elif cmd == "changes":
                    machine.record_changes(r, canon.load(r.p(e["file"])))
                elif cmd == "plans":
                    machine.record_plans(r, canon.load(r.p(e["file"])))
                elif cmd == "review":
                    machine.record_review(r, canon.load(r.p(e["file"])))
                elif cmd == "reopen":
                    machine.reopen(r, e["node"], e.get("goal"), e.get("veto"))
                else:
                    problems.append(f"replay step {e['step']}: unknown command {cmd}")
                    break
            except machine.Rejected as x:
                problems.append(f"replay step {e['step']} ({cmd}): rejected by {x.gate}: {str(x.detail)[:300]}")
                break
        if problems:
            return problems, notes
        a, b = _files(run.dir), _files(d)
        for f in sorted(set(a) | set(b)):
            if f not in b:
                problems.append(f"replay: {f} is in the run but the replay does not produce it")
            elif f not in a:
                problems.append(f"replay: the replay produces {f}, which the run lacks")
            elif a[f] != b[f]:
                if f.startswith("hybrids/"):
                    x, y = canon.json.loads(a[f]), canon.json.loads(b[f])
                    if x.get("javac") != y.get("javac"):
                        for h in (x, y):
                            h.pop("classes", None)
                            h.pop("javac", None)
                        if x == y:
                            notes.append(f"replay: {f}: same behaviour; class files not compared (built by {canon.json.loads(a[f]).get('javac')}, now {canon.json.loads(b[f]).get('javac')})")
                            continue
                problems.append(f"replay: {f} differs from what the run's log and records produce")
        notes.append(f"replayed {len(run.log_entries())} logged step(s) from inputs and records")
    finally:
        if os.environ.get("ARCHITECT_KEEP_REPLAY"):     # to look at what a failing replay produced
            notes.append(f"replay kept in {tmp}")
        else:
            shutil.rmtree(tmp, ignore_errors=True)
    return problems, notes
