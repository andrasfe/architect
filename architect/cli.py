"""architect: the orchestrator's command line (DESIGN.md §16).

Built to be driven by a coding agent (e.g. Claude Code) or a person. Every command prints a
short human summary, or one JSON object with --json, and exits with a stable code:

    0   ok (a step was done, or nothing is left to do)
    10  waiting for the driving agent: a creative step (propose / implement) at a node
    11  waiting for a person's sign-off (only under the opt-in human_gate policies; the
        default, automatic, never stops here)
    12  a node's budget is spent: the run stops
    20  a submission or a step was rejected by a gate (state unchanged; reasons printed)
    1   error (bad usage, a broken state file, a tool that is missing)

Typical loop (CLAUDE.md):  architect next  ->  do the step  ->  architect submit  -> repeat.
"""
import argparse
import os
import shutil
import sys
import tempfile

from architect import architecture, canon, explain, jvm2lean, machine, verify
from architect.state import Run

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
EXAMPLE = os.path.join(REPO, "examples", "commons-lang3-replace")


def _out(args, obj, human, code):
    if args.json:
        print(canon.json.dumps(dict(obj, exit=code), ensure_ascii=False, sort_keys=True))
    else:
        print(human)
    return code


def _short(x, n=600):
    s = x if isinstance(x, str) else canon.json.dumps(x, ensure_ascii=False)
    return s if len(s) <= n else s[:n] + " …"


def _human_action(a):
    act = a.get("action") or a.get("result")
    if act == "work":
        par = (f"\n  the open nodes {', '.join(a['open'])} are independent: you may `architect assign <node> "
               f"--worktree DIR` each to a subagent, then `architect submit <node> <step> --from DIR`") \
            if len(a.get("open", [])) > 1 else ""
        return (f"next: a creative step at {a['node']} (legal now: {', '.join(a['open'])}).\n"
                f"  write {a['workdir']}proposal.json and its files, then `architect submit {a['node']} propose` "
                f"(a split) or `architect submit {a['node']} implement` (a leaf). See AGENTS.md." + par
                + (f"\n  first: {a['first']}" if "first" in a else ""))
    if act == "await-human":
        return f"waiting for a human: {a['why']}\n  {a['how']}"
    if act == "replay":
        return f"next: replay the record {a['record']} ({a['step']} at {a['node']}); `architect run` does it"
    if act == "harvest":
        return "next: `architect harvest` (or `architect run`)"
    if act == "approve":
        return f"next: architect approves the roots itself ({a['why']}); `architect run` does it"
    if act == "extend":
        return f"next: the run grows ({a['why']}); `architect run` does it"
    if act == "extended":
        return f"grew the run by {', '.join(a['roots'])}" + (f"; new open node {a['node']}" if a.get("node") else "")
    if act == "approved":
        return f"roots approved automatically by architect (digest {a['approval']['digest'][:12]})"
    if act == "evidence":
        return f"next: gather jvm2lean's evidence ({a['why']}); `architect run` or `architect evidence` does it"
    if act == "error":
        return "stopped: " + a["why"]
    if act == "done":
        return "done: " + a["why"]
    if act == "review":
        return f"next: a design review ({a['why']})\n  {a['how']}"
    if act == "budget":
        return f"stopped: the budget of {', '.join(a['nodes'])} is spent"
    if act in ("improve", "plateau"):
        lines = [("next: improve the design toward its target" if act == "improve" else "stopped at a plateau")
                 + f" ({a['why']})"]
        for g in a["unmet"]:
            lines.append((f"  {g['goal']}: {_over_original(g)}" if "over_rules" in g else f"  {g['goal']}: {_share(g)}" if "share" in g
                          else f"  {g['goal']}: {g['value']} (budget {g['budget']})") +
                         (f"  e.g. {', '.join(map(str, g['detail'][:3]))}" if g["detail"] else ""))
        if act == "improve":
            lines.append(f"  {a['how']}")
        return "\n".join(lines)
    return _short(a)


def cmd_next(run, args):
    a = machine.decide(run)
    if a["action"] == "work" and run.config.get("design_check") is not False and not any(
            e["cmd"] in ("target", "freeze", "leaf") for e in run.log_entries()):
        a["first"] = "no design is chosen yet: compare plans (`architect plans`), then adopt the target (AGENTS.md)"
    code = machine.EXIT[{"work": "await-proposal"}.get(a["action"], a["action"]) if a["action"] in
                        ("work", "await-human", "budget", "done", "error", "improve", "plateau", "review") else "ok"]
    return _out(args, a, _human_action(a), code)


def cmd_status(run, args):
    if args.check:
        v = verify.verify(run, base=args.base, full=args.full)
        human = ("state is consistent" if v["ok"] else "STATE CHECK FAILED:\n  " + "\n  ".join(v["problems"])) + \
            ("\n  " + "\n  ".join(v["notes"]) if v["notes"] else "")
        return _out(args, v, human, 0 if v["ok"] else 20)
    tree, gl = run.tree(), run.grades()
    a = machine.decide(run)
    st = {"next": a, "nodes": {}, "grades": {k: o["grade"] for k, o in sorted(gl["obligations"].items())},
          "hybrid": tree["hybrid"] if tree else None, "budget": run.budget()}
    lines = []
    if tree:
        ng = machine.grades.node_grades(gl)
        for nid, n in sorted(tree["nodes"].items()):
            st["nodes"][nid] = {"status": n["status"], "parent": n["parent"], "impl": n["impl"]["kind"], "grade": ng.get(nid)}
            lines.append(f"  {nid:4} {n['status']:9} impl={n['impl']['kind']:8} grade={ng.get(nid, '-')}  parent={n['parent'] or '-'}")
    roots = run.roots()
    human = (f"roots: {', '.join(f'{r}={g}' for r, g in st['grades'].items() if r.startswith('root:'))}\n"
             f"hybrid: {st['hybrid']}\nnodes:\n" + "\n".join(lines) + "\n" + _human_action(a)) if roots else _human_action(a)
    return _out(args, st, human, 0)


def cmd_harvest(run, args):
    r, key = machine.step(run) if machine.decide(run)["action"] == "harvest" else ({"result": "rejected", "gate": "state", "explanation": "roots.lock exists already"}, "rejected")
    return _out(args, r, _short(r, 2000), machine.EXIT[key])


def cmd_approve(run, args):
    gate = getattr(args, "gate", None)
    if (gate or machine.gate_policy(run)) == "automatic":
        if args.by not in (None, machine.AUTOMATIC_BY):
            return _out(args, {"result": "rejected", "gate": "state", "explanation": "an automatic run is approved by architect"},
                        f"rejected: an automatic run is approved by {machine.AUTOMATIC_BY}, not {args.by}", 20)
    elif not args.by:
        return _out(args, {"result": "rejected", "gate": "state", "explanation": "--by NAME: the person who approves"},
                    "rejected: --by NAME is required (the person who approves)", 20)
    if gate and machine.progressed(run.tree()):
        return _out(args, {"result": "rejected", "gate": "state", "explanation": "split work has begun"},
                    "rejected: split work has begun, so the gate policy can no longer change", 20)
    if gate:
        cfg = canon.load(run.p("run.json"))
        cfg["human_gate"] = gate
        canon.dump(run.p("run.json"), cfg)
        run.config = cfg
    if machine.automatic(run):
        d = machine.decide(run)
        r, key = machine.step(run) if d["action"] in ("approve", "harvest") else \
            ({"result": "rejected", "gate": "state", "explanation": d.get("why", "nothing to approve")}, "rejected")
        msg = _human_action(r) if key == "ok" else _short(r, 2000)
        if gate and key == "ok":
            msg += ("\nIf a person approved this run under an opt-in gate, the switch needs their signed commit:  "
                    f"git add {run.rel(run.p('run.json'))} {run.rel(run.p('roots.lock'))} "
                    f"{run.rel(run.p('runlog.jsonl'))} && git commit -S -m 'switch to automatic approvals'")
        return _out(args, r, msg, machine.EXIT[key])
    a = machine.approve_roots(run, args.by)
    if getattr(args, "gate", None):
        nxt = (f"Now commit these two files, signed (a gate switch needs your own signature):  "
               f"git add {run.rel(run.p('roots.lock'))} {run.rel(run.p('run.json'))} && git commit -S -m 'approve roots'")
    elif run.config.get("human_gate") == "github-merge":
        nxt = (f"Now commit only this file in a pull request; the person signs off by squash-merging it on GitHub "
               f"(never merge it yourself): {run.rel(run.p('roots.lock'))}")
    else:
        nxt = f"Now commit only this file, signed:  git add {run.rel(run.p('roots.lock'))} && git commit -S -m 'approve roots'"
    msg = f"roots.lock approved by {args.by} (statements digest {a['digest'][:12]}).\n" + nxt
    return _out(args, {"result": "approved", "approval": a}, msg, 0)


def cmd_check(run, args):
    d = os.path.abspath(args.dir) if args.dir else run.p("nodes", args.node, "work")
    c = machine.check(run, args.node, d, advise=True)
    human = "PASS: all gates" if c["passed"] else f"REJECTED by {c['rejected_by']}: {_short(c['explanation'], 3000)}"
    return _out(args, c, human + _feedback(c), 0 if c["passed"] else 20)


def _over_original(g):
    """Goal analyzer_findings under the fourth edition (§18.12), in words."""
    over = ", ".join(f"{r} {now} (the original: {was})" for r, (now, was) in g["over_rules"].items())
    return (f"{sum(now - was for now, was in g['over_rules'].values())} more than in the original: {over}" if over
            else "no rule finds more than in the original") + \
        f"; {g['as_in_original']} finding(s) within what the original has need no exception"


def _share(g):
    """Goal analyzer_share (§18.13), in words."""
    return (f"{g['value']} of the {g['original']} finding(s) the analyzers have on the original are left (counted per rule), "
            f"and at most {g['budget']} may be: a share of {g['share']:g}. " + ("That is met" if g["met"] else
            f"{g['over']} more have to go: fix them in the code. No exception of the panel lowers this count, and a mark "
            "that silences an analyzer is a finding itself"))


def _feedback(r):
    from architect import feedback
    s = feedback.text(r.get("feedback"))
    return "\n" + s if s else ""


def cmd_submit(run, args):
    if args.from_:
        machine.take_work(run, args.node, args.from_)
    r = machine.submit(run, args.node, args.step, author=args.author)
    if r["result"] in ("frozen", "leaf"):
        _commit(run, args, f"architect: {args.step} {args.node} accepted ({r['result']}, hybrid {r['hybrid']})")
        return _out(args, r, f"accepted: {r['result']} at {r['node']}; hybrid {r['hybrid']}" + _feedback(r) + "\n" + _human_action(machine.decide(run)), 0)
    if r["result"] == "unavailable":
        return _out(args, r, f"{args.step}: unavailable here: {r['why']}\n  " + "\n  ".join(r["issues"]), 20)
    hint = f"\n`architect explain {args.node}` locates the contract the failure points to" if r.get("gate") == "end-to-end" else ""
    return _out(args, r, f"REJECTED by {r.get('gate')}: {_short(r.get('explanation'), 3000)}\n(state unchanged; see nodes/{args.node}/work/check.json){hint}{_feedback(r)}", 20)


def cmd_explain(run, args):
    d = os.path.abspath(args.dir) if args.dir else None
    r = explain.explain(run, args.node, d)
    human = f"{r['verdict']}: {r['advice']}"
    if r.get("climb"):
        human += f"\n  {r['climb']['command']}"
    return _out(args, r, human, 0)


def cmd_climb(run, args):
    lesson = canon.json.loads(args.lesson)
    if args.explanation == "auto":
        e = explain.explain(run, args.node)
        if not e.get("climb"):
            return _out(args, {"result": "rejected", "gate": "explain", "explanation": e["advice"], "explain": e},
                        f"no climb: {e['advice']}", 20)
        args.explanation = ",".join(e["climb"]["explanation"])
        args.node = e["climb"]["from"]
    r = machine.climb(run, args.node, [x for x in args.explanation.split(",") if x], lesson)
    if r["result"] == "climbed":
        _commit(run, args, f"architect: climb from {args.node} to {r['target']}")
        return _out(args, r, f"withdrew the split of {r['target']} ({', '.join(r['withdrawn'])}); hybrid {r['hybrid']}", 0)
    return _out(args, r, r["why"], 11)


def cmd_grow(run, args):
    r = machine.grow(run, os.path.abspath(args.wave))
    _commit(run, args, f"architect grow: {', '.join(r['roots'])}")
    return _out(args, dict(r, result="extended"),
                f"grew the run by {', '.join(r['roots'])} ({r['entries']} new entries)"
                + (f"; new open node {r['node']}" if r.get("node") else "") + f"; hybrid {r['hybrid']}", 0)


def cmd_revisit(run, args):
    r = machine.revisit(run, args.node, args.why, args.goal)
    why = f"toward goal {args.goal}" if args.goal else "for cost"
    _commit(run, args, f"architect: revisit {args.node} {why}")
    return _out(args, r, f"withdrew the split of {args.node} ({', '.join(r['withdrawn']) or 'no children'}) {why}; "
                         f"it is a nogood there now; hybrid {r['hybrid']}", 0)


def cmd_scan(run, args):
    r = machine.node_scan(run, machine.inputs(run), run.tree(), args.node)
    lines = [f"{c}  (e.g. {ms[0]})" for c, ms in r["concerns"].items()]
    return _out(args, r, f"{args.node}: {r['methods']} reachable old methods, {len(lines)} concern(s)\n  " +
                "\n  ".join(lines), 0)


def cmd_assign(run, args):
    r = machine.assign(run, args.node, args.worktree)
    return _out(args, r, f"{args.node} is assigned to the worktree {r['worktree']}; its run is {r['run']}.\n"
                         f"  there, write only under nodes/{args.node}/work/ and iterate with `architect check {args.node}`;\n"
                         f"  then, here: `architect submit {args.node} <step> --from {r['worktree']}`", 0)


def cmd_run(run, args):
    def show(r):
        if not args.json:
            print("·", _short({k: v for k, v in r.items() if k not in ("contract", "lessons", "interface", "impl")}, 300))
    results, key = machine.run_loop(run, args.max_steps, show)
    if any(r.get("result") in ("harvested", "approved", "extended", "frozen", "leaf", "evidence") for r in results):
        _commit(run, args, f"architect run: {len(results)} step(s)")
    last = results[-1] if results else {}
    return _out(args, {"steps": results, "stopped": key}, _human_action(last) if "action" in last else f"stopped: {key}", machine.EXIT[key])


def cmd_evidence(run, args):
    r = machine.evidence(run, args.gates.split(",") if args.gates else None, args.model_slice)
    _commit(run, args, f"architect evidence: {', '.join(r['gates'])}")
    up = "\n  ".join(f"{k}: {a} -> {b}" for k, (a, b) in sorted(r["raised"].items()))
    return _out(args, r, f"jvm2lean gates in use: {', '.join(r['gates'])}; hybrid {r['hybrid']}; "
                         f"{len(r['raised'])} grade(s) raised" + (f"\n  {up}" if up else ""), 0)


def cmd_capabilities(run, args):
    caps = jvm2lean.capabilities()
    gates_ = {g: jvm2lean.gate_status(g) for g in jvm2lean.manifest()["gates"]}
    lines = [f"jvm2lean pin {jvm2lean.pin()['commit'][:12]}  checkout: {jvm2lean.checkout_dir() or '(ARCHITECT_JVM2LEAN not set)'}"]
    for n, c in caps.items():
        iss = f"  {jvm2lean.ISSUES}{c['issue']}" if c["issue"] else ""
        lines.append(f"  {'yes' if c['ok'] else 'no ':3} {n:22} {c['why']}{iss}")
    lines.append("gates (what DESIGN.md asks of jvm2lean):")
    for g, (ok, missing) in gates_.items():
        lines.append(f"  {'available' if ok else 'unverified':10} {g}" + (f"  (missing: {', '.join(missing)})" if missing else ""))
    wired = {g: jvm2lean.wired_status(g) for g in jvm2lean.wired_gates()}
    lines.append("wired in architect (run by every step of a run that enabled them with `architect evidence`):")
    for g, (ok, missing) in wired.items():
        lines.append(f"  {'runs here' if ok else 'missing':10} {g}" + (f"  (missing: {', '.join(missing)})" if missing else ""))
    if run is not None:
        lines.append(f"this run uses: {', '.join(machine.enabled(run)) or 'none yet'}")
    return _out(args, {"capabilities": caps, "gates": {g: {"available": ok, "missing": m} for g, (ok, m) in gates_.items()},
                       "wired": {g: {"available": ok, "missing": m} for g, (ok, m) in wired.items()},
                       "enabled": machine.enabled(run) if run is not None else None},
                "\n".join(lines), 0)


def cmd_metrics(run, args):
    """Architecture rules and metrics of the current hybrid against the original
    (architecture.py): what CI attaches to every pull request."""
    tree = run.tree()
    if not tree or not run.boundary():
        return _out(args, {"result": "nothing", "why": "no tree yet"}, "nothing to measure yet: no tree", 0)
    ins = machine.inputs(run)
    classes = machine.build(run, ins, tree)[0] if tree["nodes"] else None
    rep = architecture.report(run.cache, ins["classes"], classes, tree, run.boundary()["entries"],
                              machine.recompiled(run, ins))
    title = args.title or os.path.basename(os.path.abspath(run.dir))
    md = architecture.markdown(rep, title)
    if args.markdown:
        with open(args.markdown, "a", encoding="utf-8") as f:
            f.write(md + "\n")
    if args.out:
        canon.dump(args.out, rep)
    code = 20 if rep["rules"] else 0
    return _out(args, {"summary": rep["summary"], "rules": rep["rules"], "nodes": rep["nodes"]}, md, code)


def cmd_target(run, args):
    """§17.1: adopt a target design (checked, defaults filled in, only ever stricter)."""
    r = machine.adopt_target(run, os.path.abspath(args.file))
    _commit(run, args, f"architect: adopt target {r['file']}")
    return _out(args, r, f"adopted {r['file']}" + (f" (the {r['inherited_roots']} roots approved before it are "
                                                     "not held to its spec goals)" if r["inherited_roots"] else ""), 0)


def cmd_plans(run, args):
    """§18.14: the likely changes (no files), or the comparison of several plans; one is chosen."""
    if not args.files:
        r = machine.ask_changes(run, args.model)
        _commit(run, args, "architect: likely changes")
        return _out(args, r, f"wrote {r['file']}: a design is judged by what these would touch" +
                    "".join(f"\n  {c['id']}: {c['change']}" for c in r["changes"]), 0)
    r = machine.compare_plans(run, [os.path.abspath(f) for f in args.files], args.model)
    _commit(run, args, f"architect: plan {r['chosen']} chosen")
    return _out(args, r, f"chosen: {r['chosen']} ({'all' if r['unanimous'] else 'not all'} {len(r['judges'])} judges put it first); {r['file']}" +
                "".join(f"\n  {' > '.join(j['order'])}: {j['why']}" for j in r["judges"]) +
                "\nits weakest point, by each judge:" + "".join(f"\n  {w}" for w in r["weakest"]) +
                "\nBuild it whole: the first target takes its modules and keep_old from it.", 0)


def cmd_review(run, args):
    """§18.2: the panel of three reviewers on the finished design."""
    if args.list:
        found, due, base = machine.review_list(run)
        canon.dump(args.list, {x["key"]: "" for x in found})
        how = "Fix what can be fixed; for the rest state why the API, the behaviour or the original's tests rule a fix out, " \
              "then `architect review --exceptions` it"
        if base is None:
            return _out(args, {"result": "listed", "file": args.list, "findings": found}, f"wrote {args.list}: {len(found)} finding(s) left. {how}", 0)
        over = ", ".join(f"{r} +{n}" for r, n in base["over_rules"].items())
        return _out(args, dict(base, result="listed", file=args.list, findings=found, due=due),
                    f"wrote {args.list}: {due} finding(s) due, because a rule finds more than in the original ({over or 'none'}); the file "
                    f"names the {len(found)} that may be the new ones. {base['as_in_original']} more are within what the original has: "
                    f"they need no exception. {how}", 0)
    r = machine.hold_review(run, canon.load(args.exceptions) if args.exceptions else {}, args.model)
    _commit(run, args, f"architect: design review {r['file']} ({'accepted' if r['accepted'] else 'rejected'})")
    ok = r["accepted"] and not r["refused"]
    return _out(args, r, f"{'ACCEPTED' if r['accepted'] else 'NOT ACCEPTED'} by the panel ({r['accepts']} of {machine.review.PANEL} "
                         f"reviewers accept the design); {r['file']}" + "".join(f"\n  {p}" for p in r["problems"])
                + (f"\nexceptions granted: {len(r['granted'])}; refused: {len(r['refused'])}" if r["granted"] or r["refused"] else "")
                + "".join(f"\n  refused, fix it: {k}" for k in r["refused"]), 0 if ok else 20)


def cmd_reopen(run, args):
    """§17.3: reopen a leaf for a round of improvement toward an unmet goal."""
    r = machine.reopen(run, args.node, args.goal, args.veto)
    why = f"goal {args.goal}" if args.goal else f"veto: {args.veto}"
    _commit(run, args, f"architect: reopen {args.node} ({why})")
    return _out(args, r, f"reopened {args.node} ({why}): it is open again; implement or split it", 0)


def cmd_audit(run, args):
    """§17: every goal of the target design on the current hybrid, read-only."""
    if not run.roots() or not run.tree():
        return _out(args, {"result": "nothing", "why": "no roots yet"}, "nothing to audit yet: harvest first", 0)
    a = machine.audit(run)
    lines = [f"target: {a['target']}   gap: {a['gap']}", "", "| goal | now | budget | |", "|---|---:|---:|---|"]
    for g in a["goals"]:
        lines.append(f"| {g['goal']} | {g['value']} | {'-' if g['budget'] is None else g['budget']} | "
                     f"{'met' if g['met'] else 'UNMET'} |")
    lines += [x for g in a["goals"] if "over_rules" in g for x in ("", f"analyzer_findings: {_over_original(g)}")]
    lines += [x for g in a["goals"] if "share" in g for x in ("", f"analyzer_share: {_share(g)}")]
    if a["measures"]:
        o, n = a["measures"]["original"], a["measures"]["now"]
        lines += ["", "| measure | original | now |", "|---|---:|---:|"]
        lines += [f"| {k} | {o[k]} | {n[k]} |" for k in sorted(o)]
    if a.get("since_first_round"):
        lines += ["", f"trade-offs over {len(a['rounds'])} improvement round(s):", "",
                  "| goal | at the first round | now |", "|---|---:|---:|"]
        lines += [f"| {k} | {v[0]} | {v[1]} |" for k, v in sorted(a["since_first_round"].items())]
    lines += ["", f"spec goals cover {a['spec_covers']} of {a['boundary_entries']} entries"]
    for g in a["goals"]:
        if not g["met"] and g["detail"]:
            lines += ["", f"{g['goal']}:"] + [f"- {x}" for x in g["detail"][:10]] + \
                ([f"- ... and {g['more']} more"] if g["more"] else [])
    if a["plan"]:
        lines += ["", f"plan {a['plan']['plan']} ({a['plan']['file']}): the code has {a['plan']['classes'] - len(a['plan']['missing'])} of its "
                      f"{a['plan']['classes']} classes" + (f"; not {', '.join(a['plan']['missing'][:10])}" if a["plan"]["missing"] else "")]
    if a["pointers"]:
        lines += ["", f"design pointers ({len(a['pointers'])}; questions, no goal counts them):"] + \
            [f"- {x['key']} (line {x['line']})" for x in a["pointers"][:20]] + \
            ([f"- ... and {len(a['pointers']) - 20} more"] if len(a["pointers"]) > 20 else [])
    md = "\n".join(lines) + "\n"
    if args.markdown:
        with open(args.markdown, "a", encoding="utf-8") as f:
            f.write(f"### Target: {args.title or os.path.basename(os.path.abspath(run.dir))}\n\n" + md + "\n")
    if args.out:
        canon.dump(args.out, a)
    return _out(args, {k: v for k, v in a.items() if k != "entries"}, md, 20 if a["unmet"] else 0)


def cmd_candidates(run, args):
    """§17.4: candidate splits of a node, computed from the code (advice, not a gate)."""
    from architect import candidates
    ins = machine.inputs(run)
    tree = run.tree()
    if not tree or args.node not in tree["nodes"]:
        return _out(args, {"result": "rejected", "gate": "state", "explanation": f"no node {args.node}"},
                    f"no node {args.node}", 20)
    classes = machine.build(run, ins, tree)[0]
    r = candidates.analyse(run.cache, ins["classes"], classes, tree, args.node, machine.recompiled(run, ins),
                           args.threshold)
    lines = [f"{args.node}: {r['entries']} entries; kernel (code most of them run): {r['kernel']['methods']} methods, "
             f"cc {r['kernel']['cc']}, in {', '.join(c.split('.')[-1] for c in r['kernel']['classes'])}"]
    small = [c for c in r["clusters"] if c["trivial"]]
    if small:
        lines.append(f"  {len(small)} trivial clusters (complexity 2 or less, e.g. accessors): "
                     + ", ".join(c["id"] for c in small))
    for c in r["clusters"]:
        if c["trivial"]:
            continue
        lines.append(f"  {c['id']}: {len(c['entries'])} entries, {c['methods']} methods, cc {c['cc']}, classes "
                     f"{', '.join(x.split('.')[-1] for x in c['classes'][:8])}"
                     + (f"; writes {', '.join(c['writes_static'][:4])}" if c["writes_static"] else "")
                     + (f"; shares state with {', '.join(c['shares_state_with'])}" if c["shares_state_with"] else ""))
        lines += [f"      {e}" for e in c["entries"][:6]] + ([f"      ... {len(c['entries']) - 6} more"] if len(c["entries"]) > 6 else [])
    if r["clones"]:
        lines.append(f"  clone groups: " + "; ".join(" = ".join(g) for g in r["clones"][:5]))
    lines.append("  " + r["how"])
    return _out(args, r, "\n".join(lines), 0)


def cmd_assemble(run, args):
    """§17.8: the clean standalone tree of a finished run (dead code pruned, reproducible)."""
    from architect import assemble
    r = assemble.assemble(run, os.path.abspath(args.out), check=args.check)
    if args.check:
        return _out(args, r, "the tree is what the run assembles" if r["result"] == "same" else
                    "the tree differs from what the run assembles:\n  " + "\n  ".join(r["differences"][:20]),
                    0 if r["result"] == "same" else 20)
    return _out(args, r, f"assembled {args.out}: {r['files']['original']} original, {r['files']['rewritten']} rewritten, {r['files'].get('replaced', 0)} replaced by in-place leaves, "
                         f"{r['files']['new']} new files; removed {r['removed_methods']} dead methods and "
                         f"{r['removed_classes']} dead classes" + (f"; {len(r['kept_dead'])} dead methods could not be "
                                                                    "removed safely" if r["kept_dead"] else ""), 0)


def cmd_children(run, args):
    """§17.15: each child's contract oracle on the calls the node's glue really makes at it."""
    from architect import children
    tree = run.tree()
    n = tree["nodes"].get(args.node)
    if not n or n["status"] != "frozen":
        return _out(args, {"result": "error", "error": f"{args.node} is not a frozen split"},
                    f"{args.node} is not a frozen split", 1)
    ins = machine.inputs(run)
    classes, _ = machine.build(run, ins, tree)
    r = children.check(run, ins, tree, args.node, classes)
    lines = []
    for kid, v in r["children"].items():
        lines.append(f"{kid}: {v['cases']} recorded calls; ok {v['ok']}, left open {v['free']}, outside the contract "
                     f"{v['pre_count']}, refuted {v['refuted_count']}, not judged {v['unjudged']}"
                     + (f"; not replayable: {sum(v['dropped'].values())}" if v["dropped"] else ""))
    return _out(args, dict(r, result=r["status"]), "\n".join(lines), 0 if r["status"] == "pass" else 20)


def cmd_adequacy(run, args):
    """§17.9: seeded source mutants of the original against the root cases and oracles."""
    from architect import adequacy
    r = adequacy.run(run, args.limit, args.probe)
    if args.out:
        canon.dump(os.path.abspath(args.out), r)
    k = r["counts"]
    pct = (lambda x: "n/a" if x is None else f"{100 * x:.1f}%")
    lines = [f"{r['sampled']} of {r['sites']} mutation sites sampled: {r['viable']} viable, "
             f"{k['stillborn']} stillborn, {k['excluded']} excluded",
             f"killed {k['killed-by-oracle'] + k['killed-by-comparison']} ({pct(r['kill_rate'])}): "
             f"{k['killed-by-oracle']} by the root oracles ({pct(r['oracle_kill_rate'])}), "
             f"{k['killed-by-comparison']} only by the comparison with the original; {k['survived']} survived"
             + (f"; {k['killed-by-probe']} more told apart by perturbed cases (not equivalent: add those inputs)"
                if args.probe else "")]
    lines += [f"  probe: {m['file']}:{m['line']} {m['from']} -> {m['to']}   e.g. {m['example'][0]['entry'].split('.')[-1].split('(')[0]}"
              f"{m['example'][0]['args']}" for m in r["probe_killed"][:20]]
    lines += [f"  survived: {m['file']}:{m['line']} {m['from']} -> {m['to']}   {m['code']}" for m in r["survivors"][:40]]
    return _out(args, r, "\n".join(lines), 0)


def cmd_scaffold(run, args):
    """§17.10: the mechanical part of a wave from the original's bytecode and Javadoc."""
    from architect import scaffold
    if not args.classes:
        raise machine.Rejected("syntax", "scaffold needs --classes")
    if args.recorded:
        r = scaffold.recorded(run, args.classes.split(","), os.path.abspath(args.out), args.name, args.root, args.evidence,
                              args.force, args.target)
        return _out(args, r, f"scaffolded {r['dir']}: root {r['root']} on {r['entries']} entries, {r['cases']} recorded "
                             f"cases ({r['scripts']} scripts) from {r['calls']} calls the original's tests make; left out "
                             f"{r['left_out'] or 'none'}; {len(r['not_called'])} new entries no test calls left out; {r['evidence']} evidence (gate: {r['evidence_check']}). "
                             "Nothing to write: `grow` it.", 0 if r["evidence_check"] == "pass" else 20)
    r = scaffold.scaffold(run, args.classes.split(","), os.path.abspath(args.out), args.name, args.root, args.evidence,
                          args.force)
    return _out(args, r, f"scaffolded {r['dir']}: {r['entries']} entries, {r['types']} types, {r['exceptions']} "
                         f"exceptions, roots {', '.join(r['roots'])}, {r['evidence']} Javadoc evidence "
                         f"(gate: {r['evidence_check']}); {len(r['without_javadoc'])} entries without Javadoc. "
                         "Write the statements, oracle and cases (scaffold.json lists hints), then `grow`.", 0)


def cmd_report(run, args):
    """§17.11: check-tree's result written into the tree as REPORT.md and report.json."""
    from architect import assemble
    r = assemble.report(run, os.path.abspath(args.dir), args.target, args.check)
    if args.check:
        ok = r["result"] == "same" and r["check"] == "pass"
        return _out(args, r, ("the report is current" if r["result"] == "same" else
                              "the report differs from a fresh check: " + ", ".join(r["differences"])
                              + ("\n" + r["diff"] if r.get("diff") else ""))
                    + f"; the tree's check: {r['check']}", 0 if ok else 20)
    return _out(args, r, f"wrote {', '.join(r['files'])}: check {r['check']}" +
                "".join(f"\n  {p}" for p in r["problems"]), 0 if r["check"] == "pass" else 20)


def cmd_tests(run, args):
    """§17.16: the run's cases written into a tree as its own tests (src/test-contracts)."""
    from architect import contracttests
    r = contracttests.tests(run, os.path.abspath(args.dir), check=args.check, target_file=args.target)
    absent = sum(1 for g in r["groups"] if g["entries_absent"])
    return _out(args, r, (f"{contracttests.DIR} is what the run generates; " if args.check else f"wrote {contracttests.DIR}: ")
                + f"{len(r['groups'])} groups, {r['cases']} cases ({r['left_out']} left out: {absent} group(s) name entries "
                f"the tree does not have); runner {r['runner']}; JUnit: {r['junit']}", 0)


def cmd_check_tree(run, args):
    """§17.8: hold a standalone tree to what the run proved of its hybrids."""
    from architect import assemble
    r = assemble.check_tree(run, os.path.abspath(args.dir), args.target)
    c = r["compare_with_original"]
    o, n = r["measures"]["original"], r["measures"]["tree"]
    lines = [f"{'PASS' if r['result'] == 'pass' else 'FAIL'}: {len(r['roots'])} roots, {c['cases']} cases, "
             f"{c['differences']} differences from the original ({c['free']} left open)"]
    lines += [f"  {p}" for p in r["problems"]]
    su, df = r["suite"], r["differential"]
    lines.append(f"  original suite: " + (f"{su['passing_on_tree']} of {su['passing_on_original']} tests that pass on the "
                                         f"original pass on the tree" if su["status"] in ("pass", "fail") else su["why"]))
    lines.append(f"  differential: {df['variants']} perturbed cases, {df.get('differences', 0)} differences, "
                 f"{df.get('outside', 0)} outside the roots' domain, {df.get('free', 0)} left open")
    if r["adequacy"]:
        a = r["adequacy"]
        lines.append(f"  roots catch {a['kill_rate']} of {a['viable']} mutants ({a['oracle_kill_rate']} by oracles alone)")
    lines += ["", "| measure | original | tree |", "|---|---:|---:|"] + [f"| {k} | {o[k]} | {n[k]} |" for k in sorted(o)]
    return _out(args, r, "\n".join(lines), 0 if r["result"] == "pass" else 20)


def _commit(run, args, msg):
    if not getattr(args, "commit", False):
        return
    import subprocess
    subprocess.run(["git", "-C", run.dir, "add", "-A", "."], check=True)
    subprocess.run(["git", "-C", run.dir, "commit", "-q", "-m", msg], check=False)


def cmd_demo(args):
    """The worked example end to end, in a scratch copy, with the scripted creative steps
    standing in for the driving agent; the roots are approved automatically."""
    d = args.dir or tempfile.mkdtemp(prefix="architect-demo-")
    target = os.path.join(d, "commons-lang3-replace" + ("-climb" if args.climb else ""))
    if os.path.exists(target):
        shutil.rmtree(target)
    shutil.copytree(EXAMPLE, target, ignore=shutil.ignore_patterns(".cache", "scripted"))
    scripted = os.path.join(EXAMPLE, "scripted")
    os.environ.setdefault("ARCHITECT_CACHE", os.path.join(EXAMPLE, ".cache"))
    run = Run(target)
    say = (lambda *a: None) if args.json else print
    transcript = []

    def do(label, fn):
        r = fn()
        transcript.append({"step": label, "result": r})
        say(f"\n$ {label}\n  " + _short({k: v for k, v in r.items() if k not in ("contract", "lessons", "interface")}, 700))
        return r

    def work(node, name, ids=None, edit=None):
        """Put a scripted step in a node's work directory; ids renames its children, edit
        changes one file (for the variants of the climb demo)."""
        w = run.p("nodes", node, "work")
        shutil.rmtree(w, ignore_errors=True)
        shutil.copytree(os.path.join(scripted, name), w)
        if ids:
            pj = os.path.join(w, "proposal.json")
            p = canon.load(pj)
            p["children"] = {ids.get(k, k): v for k, v in p["children"].items()}
            canon.dump(pj, p)
        if edit:
            f, old, new = edit
            with open(os.path.join(w, f), encoding="utf-8") as fh:
                text = fh.read()
            with open(os.path.join(w, f), "w", encoding="utf-8") as fh:
                fh.write(text.replace(old, new))

    do("architect run   (harvest R1-R6, decide them on the original, approve them automatically)",
       lambda: machine.run_loop(run)[0][-1])
    do("architect next", lambda: machine.decide(run))
    if not args.climb:
        work("N0", "N0-propose-closed-world")
        do("architect submit N0 propose   (closed-world N3 adapter)", lambda: machine.submit(run, "N0", "propose", "scripted"))
        work("N0", "N0-propose")
        do("architect submit N0 propose   (direct witness for N3)", lambda: machine.submit(run, "N0", "propose", "scripted"))
        do("architect next", lambda: machine.decide(run))
        work("N1", "N1-implement")
        do("architect submit N1 implement", lambda: machine.submit(run, "N1", "implement", "scripted"))
        work("N2", "N2-implement")
        do("architect submit N2 implement", lambda: machine.submit(run, "N2", "implement", "scripted"))
        do("architect next", lambda: machine.decide(run))
        do("architect submit N1 prove", lambda: machine.submit(run, "N1", "prove"))
    else:
        # DESIGN.md §14: a contract that was too weak, found at the bottom, fixed by a climb
        work("N0", "N0-propose-weak-ci")
        do("architect submit N0 propose   (N2 only promises *some* match; nothing can check composition here)",
           lambda: machine.submit(run, "N0", "propose", "scripted"))
        work("N1", "N1-implement")
        do("architect submit N1 implement", lambda: machine.submit(run, "N1", "implement", "scripted"))
        work("N2", "N2-implement-last-match")
        do("architect submit N2 implement   (returns the last match: meets N2's contract, breaks R3/R4)",
           lambda: machine.submit(run, "N2", "implement", "scripted"))
        # the failing call goes N0's glue -> N3's Replacer -> N2's find; N3 breaks its contract
        # while every find call meets N2's: N3 relied on more than N2's contract promises
        ex = do("architect explain N2   (trace the failing root calls; check each call at a node against its contract)",
                lambda: {k: v for k, v in explain.explain(run, "N2").items() if k != "traced"})
        do("architect climb N2 --explanation auto --lesson '{\"kind\": \"ban-contract\", \"nodes\": [\"N2\"], ...}'",
           lambda: machine.climb(run, "N2", ex["climb"]["explanation"], {"kind": "ban-contract", "nodes": ["N2"],
                                                           "why": "Matcher.find must return the first match: "
                                                                  "N3's replace loop skips what lies before it"}))
        do("architect next   (N0 is open again, with the lesson and the withdrawn split as a nogood)", lambda: machine.decide(run))
        new_ids = {"N1": "N4", "N2": "N5", "N3": "N6"}
        work("N0", "N0-propose-weak-ci", ids=new_ids)
        do("architect submit N0 propose   (the withdrawn split again, under new ids: a nogood)",
           lambda: machine.submit(run, "N0", "propose", "scripted"))
        work("N0", "N0-propose-weak-ci", ids=new_ids,
             edit=("contracts/ChildOracle.java", "Untrusted;", "Untrusted (second try);"))
        do("architect submit N0 propose   (the same split, one comment changed: the banned contract)",
           lambda: machine.submit(run, "N0", "propose", "scripted"))
        work("N0", "N0-repropose")
        do("architect submit N0 propose   (first-match contracts, new child ids N4-N6; N4 and N6 reuse N1's and "
           "N3's contracts verbatim, so they keep N1's leaf and N3's code, §14.4)",
           lambda: machine.submit(run, "N0", "propose", "scripted"))
        do("architect next   (only N5 is open: the work under the unchanged contracts survived)", lambda: machine.decide(run))
        work("N5", "N2-implement")
        do("architect submit N5 implement", lambda: machine.submit(run, "N5", "implement", "scripted"))
        do("architect next", lambda: machine.decide(run))
    do("architect status --check --full", lambda: verify.verify(run, full=True))
    final = {"dir": target, "grades": {k: o["grade"] for k, o in sorted(run.grades()["obligations"].items())},
             "tree": {n: v["status"] for n, v in sorted(run.tree()["nodes"].items())}}
    say(f"\nfinal state in {target}\n  grades: {final['grades']}\n  nodes: {final['tree']}")
    if args.json:
        print(canon.json.dumps({"transcript": transcript, "final": final}, ensure_ascii=False, sort_keys=True))
    return 0 if machine.decide(run)["action"] == "done" else 1


def cmd_gradual(args):
    """§18.15: gradual improvement of a plain source tree, one step at a time."""
    from architect import gradual
    try:
        if args.action == "init":
            if not args.src or not args.tests:
                raise gradual.Refused("init needs --src and --tests")
            r = gradual.init(args.dir, args.src, args.tests, args.lib, args.test_lib)
            return _out(args, r, f"started in {args.dir}: {r['files']} source file(s), {r['passing']} of {r['tests']} test(s) pass on the original, "
                        f"the analyzers find {r['findings']} (the owner's goal: at most {r['allowed']} of them left)", 0)
        g = gradual.Gradual(args.dir)
        if args.action == "status":
            r = gradual.status(g)
            f, a = r["findings"], r["anchor"]
            over = ", ".join(f"{k} +{n}" for k, n in f["over"].items())
            return _out(args, r, ("the original is in the author's hand: every tree is compared with that\n" if r["same_hand"] else
                                  "the original is as people wrote it: run `hand` first, or an anchor proves nothing\n")
                        + f"{r['accepted']} of {r['steps']} step(s) accepted ({r['by_verdict']} by the judge's verdict, {r['by_findings']} by fewer findings)\n"
                        f"analyzers: {f['now']} finding(s), {f['original']} in the original; {f['left']} of the original's left, {f['allowed']} allowed"
                        + (f"; due, over the original: {over}" if over else "") + f" -> goal {'met' if r['analyzers_goal_met'] else 'not met'}\n"
                        f"decisions in the worst method: {r['worst_method']['now'] or 'under the analyzer\'s limit'} (original {r['worst_method']['original'] or 'under the limit'})\n"
                        + ("no anchor yet" if not a else f"last anchor: {a['verdict'] or 'no verdict'} against the original"
                           + ("" if a["valid"] else " (does not count: a control came out wrong)") + ("" if r["anchor_is_current"] else "; the tree has moved since")), 0)
        if args.action == "weak":
            r = gradual.weak(g)
            return _out(args, r, "\n".join([f"rule  {x['rule']}: {x['now']} (original {x['original']})" for x in r["rules"]]
                                            + [f"method {x['class']}#{x['method']}: {x['decisions']} decisions" for x in r["methods"]]
                                            + [f"class {x['class']}: {x['findings']} finding(s)" for x in r["classes"]]
                                            + [f"copy  {x['where']}: {x['message']}" for x in r["repeated"]]
                                            + [f"refused lately: {x['what']}\n   " + "\n   ".join(_short(w, 500) for w in x["why"]) for x in r["refused_lately"]]), 0)
        if args.action == "try":
            if not args.src or not args.what:
                raise gradual.Refused("try needs the candidate's sources (--src) and what the step does (--what)")
            r = gradual.attempt(g, args.src, args.what, args.model or gradual.MODEL)
            if r["accepted"]:
                return _out(args, dict(r, result="accepted"), f"step {r['n']} ACCEPTED: {r['why']}. Findings {r['findings']['before']} -> {r['findings']['after']}", 0)
            why = "; ".join(r["problems"]) if r.get("problems") else r["why"] + ". The judge said: " + " | ".join(_short(a["why"], 700) for a in r["answers"])
            return _out(args, dict(r, result="refused"), f"step {r['n']} REFUSED (the tree stays as it was): {why}", 20)
        if args.action == "anchor":
            r = gradual.anchor(g, args.model or gradual.MODEL)
            c = r["controls"]
            ctl = "; ".join(f"{k}: {'missing' if not v else 'as it should be' if v['ok'] else 'WRONG (' + str(v['verdict']) + ')'}" for k, v in c.items())
            head = f"anchor: the tree against the original: {r['verdict'] or 'no verdict'}" + ("" if r["as_tested"] else " (larger than what the judge was tested on)")
            if not r["valid"]:
                return _out(args, dict(r, result="void"), f"{head}. It does not count, controls: {ctl}", 1)
            if r.get("back_to"):
                return _out(args, dict(r, result="back"), f"{head}. Controls: {ctl}. The tree went back to {r['back_to']}", 20)
            return _out(args, dict(r, result="held"), f"{head}. Controls: {ctl}", 0)
        if args.action == "hand":
            r = gradual.hand(g, args.author_model or gradual.MODEL, say=(lambda *a: None) if args.json else (lambda *a: print(*a, flush=True)))
            return _out(args, dict(r, result="rewritten"), f"the original is now in the author's hand: {r['files']} file(s) in {r['parts']} part(s), "
                        f"{round(100 * r['moved'])}% of the lines changed, no declaration changed, the tests pass. Every later tree is compared with this one", 0)
        if args.action == "run":
            r = gradual.run(g, args.steps, args.author_model or gradual.MODEL, args.model or gradual.MODEL, say=(lambda *a: None) if args.json else (lambda *a: print(*a, flush=True)),
                            bold=2 if args.bold else 0)
            s = r["status"]
            return _out(args, r, f"{s['accepted']} of {s['steps']} step(s) accepted so far; findings {s['findings']['original']} -> {s['findings']['now']}; "
                        + ("no anchor" if not s["anchor"] else f"anchor: {s['anchor']['verdict'] or 'no verdict'}" + ("" if s["anchor"]["valid"] else " (does not count)")), 0)
        if args.action == "check":
            problems = gradual.check(g)
            return _out(args, {"result": "ok" if not problems else "broken", "problems": problems}, "\n".join(problems) or "the record holds", 1 if problems else 0)
    except gradual.Refused as e:
        return _out(args, {"result": "error", "error": str(e)}, f"error: {e}", 1)


def peel_verdict(v):
    """The final comparison of a peel in words, with everything that keeps it from counting."""
    if not v:
        return "not asked"
    but = [t for ok, t in ((v["valid"], "a control came out wrong or was missing, so it does not count"), (v["same_hand"], "the two sides were not written by one hand"),
                           (v["as_tested"], "larger than what was tested")) if not ok]
    return (v["verdict"] or "no verdict") + f" (model as reported: {v['model'] or 'not reported'}" + "".join("; " + x for x in but) + ")"


def cmd_peel(args):
    """§18.17: peel a source tree layer by layer; the flow is decided here, the driver only spawns the agents each step names."""
    from architect import gradual, peel
    try:
        if args.action == "init":
            if not args.src or not args.tests:
                raise peel.Refused("init needs --src and --tests")
            r = peel.init(args.dir, args.src, args.tests, args.lib, args.test_lib, args.depth, not args.no_hand, not args.no_probe)
            return _out(args, r, f"started in {args.dir}: {r['files']} source file(s) in {len(r['layers'])} layer(s) from the top down {r['layers']}, "
                        f"{r['passing']} of {r['tests']} test(s) pass on the original; {r['depth']} layer(s) will be opened", 0)
        p = peel.Peel(args.dir)
        if args.action == "status":
            r = peel.status(p)
            return _out(args, r, f"{r['stage']} at layer {r['layer']} of {r['depth']} (round {r['round']}); understood {r['understood']}; left as they are {r['frozen']}; "
                        f"{r['withdrawn']} design(s) withdrawn; {r['changed']} file(s) differ from the starting tree{' (the original in the agents\' hand)' if r['same_hand'] else ''}; behaviour held by the tests{' and a probe' if r['probe'] else ' ALONE'}; verdict {peel_verdict(r['verdict'])}; findings {r['original']} -> {r['findings']} "
                        f"(the owner's goal: {r['allowed']}); the tree: {r['tree']}" + (f"; STOPPED: {r['stopped']}" if r["stopped"] else ""), 0)
        if args.action == "next":
            r = peel.next_step(p)
            if r["step"] == "done":
                return _out(args, r, f"done: every opened layer was designed or left as it is. Verdict against the starting tree: {peel_verdict(r['verdict'])}. "
                            f"The tree: {r['tree']} (`architect peel {args.dir} out NEW-DIRECTORY` writes it out)", 0)
            if r["step"] == "stopped":
                return _out(args, r, f"stopped: {r['why']}", 12)
            return _out(args, r, f"{r['step']} at layer {r['layer']} of {r['of']}: spawn {len(r['spawn'])} fresh agent(s), each with exactly its line, then `architect peel {args.dir} submit`:\n"
                        + "\n".join(f"  [{x['role']}] {x['say']}" for x in r["spawn"]), 10)
        if args.action == "out":
            if not args.target:
                raise peel.Refused("out needs a directory: architect peel DIR out NEW-DIRECTORY")
            r = peel.out(p, args.target)
            return _out(args, r, f"{r['files']} file(s) written to {r['out']} ({len(r['added'])} new, {len(r['removed'])} gone)"
                        + ("" if r["finished"] else "; the run is NOT finished: this is the last accepted state"), 0)
        r = peel.submit(p, args.model)
        text = {"probe": lambda: f"the probe holds: {r['lines']} cases; of {r['strength']['faults']} seeded faults the suite sees {r['strength']['suite sees']}, the probe {r['strength']['probe sees']}, "
                                 f"neither {r['strength']['neither sees']}" if r["accepted"] else "the probe was sent back: " + "; ".join(r["problems"]),
                "hand": lambda: f"{r['rewritten']} of {r['parts']} part(s) rewritten" + ("; every later tree is compared with this one" if r["same_hand"] else
                                  "; sent back: " + "; ".join(f"part {int(i) + 1}: {w}" for i, w in r["sent_back"].items()) + "; ".join(r.get("problems", []))),
                "verdict": lambda: "the tree against the one it started from: " + peel_verdict(r),
                "understand": lambda: ("no exam: this layer has no token to seed a fault in, so only the statement was asked: " if not r["faults"] else f"the reader's mark is {r['mark']} on {r['faults']} fault(s) (naming nothing would score {r['naming nothing']}): ")
                                      + ("understood" if r["passed"] else "not understood" + (", and the layer is left as it is" if r.get("frozen") else "")),
                "design": lambda: "the design goes to review" if not r["problems"] else "the design was refused before any review:\n" + "\n".join(r["problems"])
                                  + ("\nthe layer is left as it was" if r.get("gave_up") else ""),
                "review": lambda: f"{r['accepts']} of 3 accept, {r['restructure']} of 3 would restructure: {r['decision']}"
                                  + (f" (back to layer {r['back to']})" if "back to" in r else "") + ("; the layer is left as it was" if r.get("gave_up") else "")}[r["kind"]]()
        return _out(args, r, text, 0)
    except (peel.Refused, gradual.Refused) as e:
        return _out(args, {"result": "refused", "why": str(e)}, f"refused: {e}", 20 if args.action == "submit" else 1)


def cmd_service(args):
    """§18.16: the validation service, and the designer's side of it."""
    from architect import gradual, service
    say = (lambda *a: None) if args.json else (lambda *a: print(*a, flush=True))
    try:
        if args.cmd == "service":
            if args.action == "register":
                if not (args.name and args.src and args.tests):
                    raise service.Refused("register needs a name, --src and --tests")
                r = service.register(args.home, args.name, args.src, args.tests, args.lib, args.test_lib, not args.no_hand, say=say)
                return _out(args, r, f"{args.name} is registered: {r['files']} source file(s), {r['passing']} of {r['tests']} test(s) pass, the seven analyzers find "
                            f"{r['findings']} (at most {r['allowed']} may be left)" + ("; the kit holds it in the author's hand" if "hand" in r else "; the kit holds it as people wrote it"), 0)
            if args.action == "attempts":
                a = service.attempts(service.system(args.home, args.name or ""))
                return _out(args, {"attempts": a}, "\n".join(f"{x['n']}: {'ACCEPTED' if x['accepted'] else 'undecided' if x.get('undecided') else 'rejected: ' + str(x['failed'])}"
                                                            + (f" | analyzers {x['analyzers']['left']} left of {x['analyzers']['original']}, {x['analyzers']['allowed']} allowed, over {x['analyzers']['over']}" if "analyzers" in x else "")
                                                            + (f" | judge {x['judge']['verdict']}, controls {'right' if x['judge']['valid'] else 'WRONG'}" if "judge" in x else "")
                                                            + (f" | panel {'accepts' if x['panel']['verdict']['accepted'] else 'rejects'}" if "panel" in x else "")
                                                            + (" | " + "; ".join(x["constraints"])[:300] if x.get("constraints") else "") for x in a) or "no attempt yet", 0)
            s = service.server(args.home, args.port, args.feedback)
            say(f"serving {', '.join(service.systems(args.home)) or 'no system yet'} at http://127.0.0.1:{s.server_address[1]} (feedback: {args.feedback}); stop with Ctrl-C")
            try:
                s.serve_forever()
            except KeyboardInterrupt:
                pass
            return 0
        if args.cmd == "kit":
            service.fetch_kit(args.url, args.name, args.path)
            return _out(args, {"result": "fetched", "dir": args.path}, f"the kit is in {args.path}: read README.md there", 0)
        if args.cmd == "validate":
            a = service.submit(args.url, args.name, args.path)
        else:
            r = service.design(args.url, args.name, args.path, args.attempts, args.author_model or gradual.MODEL, say)
            a = r["attempts"][-1]["answer"] if r["attempts"] else {"accepted": False, "failed": None}
        text = "ACCEPTED" if a["accepted"] else a.get("undecided") or a.get("error") or f"REJECTED ({a['failed']})" + (
            ": " + "; ".join(a["constraints"]) if a.get("constraints") else ": " + a["too_large"] if a.get("too_large") else ". Back to the drawing board")
        return _out(args, a, text + (f" [attempt {a['attempt']}, {a['attempts_left']} left]" if "attempt" in a else ""), 0 if a["accepted"] else 20)
    except (service.Refused, gradual.Refused) as e:
        return _out(args, {"result": "error", "error": str(e)}, f"error: {e}", 1)


def main(argv=None):
    ap = argparse.ArgumentParser(prog="architect", description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--run", default=os.environ.get("ARCHITECT_RUN", "."), help="the run directory (default: .)")
    ap.add_argument("--json", action="store_true", help="print one JSON object")
    ap.add_argument("--commit", action="store_true", help="commit the run directory after a step that changed state")
    sub = ap.add_subparsers(dest="cmd", required=True)
    sub.add_parser("next", help="the one legal next action")
    s = sub.add_parser("status", help="nodes, grades, next action; --check verifies the state (CI gate)")
    s.add_argument("--check", action="store_true")
    s.add_argument("--full", action="store_true", help="with --check: re-run the end-to-end check on HotSpot")
    s.add_argument("--base", help="with --check: git revision to compare with: no grade dropped, no frozen root changed")
    sub.add_parser("harvest", help="§5.1: gate the harvest inputs, decide R* on the original, write roots.lock")
    s = sub.add_parser("approve", help="approve roots.lock: automatic runs approve themselves (`architect run` "
                                       "does it); the opt-in human policies record a person's approval to commit")
    s.add_argument("what", choices=["roots"])
    s.add_argument("--by", help="the person who approves (opt-in policies); automatic runs are approved by architect")
    s.add_argument("--gate", choices=list(machine.GATE_POLICIES),
                   help="opt into a person's sign-off: set run.json's human_gate (a person's signed commit of both files makes the switch)")
    s = sub.add_parser("check", help="dry-run every gate on a node's work directory (changes nothing)")
    s.add_argument("node")
    s.add_argument("--dir", help="check this directory instead of nodes/<node>/work")
    s = sub.add_parser("submit", help="the submit gate of a creative step; on success the state advances")
    s.add_argument("node")
    s.add_argument("step", choices=["propose", "implement", "prove", "formalise"])
    s.add_argument("--author", help="who wrote the work (recorded; e.g. the model id)")
    s.add_argument("--from", dest="from_", help="take the node's work from this worktree (see `assign`) first")
    s = sub.add_parser("revisit", help="§14.5: withdraw a frozen split for cost; it becomes a nogood (revisit budget)")
    s.add_argument("node")
    s.add_argument("--why", required=True)
    s.add_argument("--goal", help="§17.3: a round of improvement toward this unmet goal of the target (target's rounds)")
    s = sub.add_parser("target", help="§17.1: adopt a target design (modules, budgets, exceptions); only ever stricter")
    s.add_argument("file")
    s = sub.add_parser("plans", help="§18.14: before the first target: without files, put the likely later changes on file; with "
                                     "3 to 5 plan files, let three fresh judges choose one (needs `claude` or $ARCHITECT_REVIEWER)")
    s.add_argument("files", nargs="*", metavar="PLAN.json")
    s.add_argument("--model", help="the model the judges use (default: the reviewer's own)")
    s = sub.add_parser("review", help="§18.2: hold the design panel on the finished tree: three fresh reviewers score it, "
                                      "three more vote on blocking findings and exceptions (needs `claude` or $ARCHITECT_REVIEWER)")
    s.add_argument("--exceptions", metavar="FILE", help="JSON: every analyzer finding left -> why it cannot be fixed")
    s.add_argument("--list", metavar="FILE", help="only write that file's keys, to fill in")
    s.add_argument("--model", help="the model the reviewers use (default: the reviewer's own)")
    s = sub.add_parser("reopen", help="§17.3: reopen a leaf for a round of improvement toward an unmet goal, or "
                                      "(--veto) because a design review rejected its code (§17.13)")
    s.add_argument("node")
    s.add_argument("--goal")
    s.add_argument("--veto", metavar="WHY", help="a design review rejected this leaf although its numbers passed: "
                                                 "its code may not come back, the next step is held to the round start")
    s = sub.add_parser("candidates", help="§17.4: candidate splits of a node from the code: kernel, entry clusters, "
                                          "shared state, clones (advice for propose)")
    s.add_argument("node")
    s.add_argument("--threshold", type=float, default=0.3, help="similarity at which entry groups merge (default 0.3)")
    s = sub.add_parser("assemble", help="§17.8: write the finished run as a clean standalone source tree (dead "
                                        "code pruned, reproducible); --check compares an existing tree with it")
    s.add_argument("out")
    s.add_argument("--check", action="store_true")
    s = sub.add_parser("check-tree", help="§17.8: compile a standalone tree alone and hold it to the run's roots, the "
                                          "original's API and hooks, and no dead code")
    s.add_argument("dir")
    s.add_argument("--target", help="hold the tree to this target file (no looser than the adopted one)")
    s = sub.add_parser("report", help="§17.11: write check-tree's result into a tree as REPORT.md and report.json; "
                                      "--check fails if they are not current")
    s.add_argument("dir")
    s.add_argument("--target", help="hold the tree to this target file (no looser than the adopted one)")
    s.add_argument("--check", action="store_true")
    s = sub.add_parser("tests", help="§17.16: write the run's root and leaf-contract cases into a tree as plain "
                                     "JUnit tests (src/test-contracts); --check fails if they are not current")
    s.add_argument("dir")
    s.add_argument("--check", action="store_true")
    s.add_argument("--target", help="take test_libs (JUnit 4, to run the JUnit class) from this target file")
    s = sub.add_parser("scaffold", help="§17.10: write the mechanical part of a wave (entries, types, exceptions, "
                                        "Javadoc evidence, root skeletons, hints) for some classes of the original")
    s.add_argument("out")
    s.add_argument("--classes", help="comma-separated binary class names")
    s.add_argument("--recorded", action="store_true", help="§17.17: a whole wave: the classes' new entries the original's "
                                                          "tests call, with those calls as its root's cases")
    s.add_argument("--target", help="with --recorded: take test_libs from this target file")
    s.add_argument("--name", required=True, help="wave name, e.g. W3")
    s.add_argument("--root", type=int, help="number of the first new root (default: after the run's highest)")
    s.add_argument("--evidence", type=int, help="number of the first new evidence id (default: after the run's highest)")
    s.add_argument("--force", action="store_true", help="overwrite an existing wave.json")
    s = sub.add_parser("adequacy", help="§17.9: how much the roots pin down: seeded source mutants of the original, "
                                        "killed by the root oracles or the comparison (read-only)")
    s.add_argument("--limit", type=int, default=150, help="mutants to sample (default 150)")
    s.add_argument("--probe", type=int, default=0, help="seeds of perturbed cases to run on each survivor (default 0)")
    s.add_argument("--out", help="write the full report as JSON to this file")
    s = sub.add_parser("children", help="§17.15: record the calls a split's glue makes at its children while the root "
                                        "cases run, and check each against the child's contract (read-only)")
    s.add_argument("node")
    s = sub.add_parser("audit", help="§17: every goal of the target design on the current hybrid (read-only)")
    s.add_argument("--markdown", help="append the report as Markdown to this file (e.g. $GITHUB_STEP_SUMMARY)")
    s.add_argument("--out", help="write the full audit as JSON to this file")
    s.add_argument("--title")
    s = sub.add_parser("grow", help="§16.5: bring a wave (a directory with wave.json) into the run: new entries "
                                    "and root statements, decided on the original and the current hybrid")
    s.add_argument("wave")
    s = sub.add_parser("scan", help="§14.6: the concern scan of the old code under a node")
    s.add_argument("node")
    s = sub.add_parser("assign", help="§16.8: a git worktree for one open node, for a subagent")
    s.add_argument("node")
    s.add_argument("--worktree", required=True)
    s = sub.add_parser("explain", help="§14.2: trace the root calls the node's work gets wrong; which contract is at fault")
    s.add_argument("node")
    s.add_argument("--dir", help="explain this directory's work instead of nodes/<node>/work")
    s = sub.add_parser("climb", help="§14.3: withdraw the split an explanation points at and record a lesson")
    s.add_argument("node")
    s.add_argument("--explanation", default="", help="comma-separated nodes whose contracts the failure depends on, "
                                                     "or `auto` to take them from `architect explain`")
    s.add_argument("--lesson", required=True, help='JSON, e.g. {"kind": "same-child", "members": ["X.cache"]}')
    s = sub.add_parser("run", help="do every step the orchestrator can do alone (harvest, replay), until one needs someone")
    s.add_argument("--max-steps", type=int, default=100)
    sub.add_parser("capabilities", help="what the pinned jvm2lean can do here, and which gates are unverified")
    s = sub.add_parser("metrics", help="§16.10: architecture rules and CK metrics of the current hybrid against the original")
    s.add_argument("--markdown", help="append the report as Markdown to this file (e.g. $GITHUB_STEP_SUMMARY)")
    s.add_argument("--out", help="write the full report (every entry and class) as JSON to this file")
    s.add_argument("--title")
    s = sub.add_parser("evidence", help="enable jvm2lean's wired gates (the model gate) for this run and gather their "
                                        "evidence for the current state; grades only rise (`architect run` does it)")
    s.add_argument("--gates", help="comma-separated gates to enable (default: every wired gate this machine runs)")
    s.add_argument("--model-slice", type=int, default=machine.DEFAULT_MODEL_SLICE,
                   help="admitted cases of each entry the model runs (default %(default)s; 0: every case); "
                        "a later evidence may raise it, never lower it")
    s = sub.add_parser("gradual", help="§18.15: improve a plain source tree step by step; each step is held to the original's tests, "
                       "its published API and the judge's strict verdict")
    s.add_argument("dir")
    s.add_argument("action", choices=["init", "hand", "status", "weak", "try", "anchor", "run", "check"])
    s.add_argument("--src", help="init: the original's sources; try: the candidate's sources")
    s.add_argument("--tests", help="init: the original's test sources (JUnit 3 or 4)")
    s.add_argument("--lib", action="append", default=[], help="init: a jar the sources need (repeatable)")
    s.add_argument("--test-lib", action="append", default=[], help="init: a jar the tests need, JUnit among them (repeatable)")
    s.add_argument("--what", help="try: what the step does, in a sentence (for the record; the judge never sees it)")
    s.add_argument("--model", help="try, anchor, run: the judge's model (default: the one that was tested)")
    s.add_argument("--steps", type=int, default=10, help="run: how many steps at most (default 10)")
    s.add_argument("--bold", action="store_true", help="run: the first design move is a whole re-design within the size that can be judged (tried twice at most); small steps follow")
    s.add_argument("--author-model", help="hand, run: the model of the author (default: the one that was tested)")
    s = sub.add_parser("peel", help="§18.17: peel a source tree layer by layer (understand, design, review); the flow is decided here and "
                       "the driving agent spawns the agents each step names: no model is started by architect")
    s.add_argument("dir")
    s.add_argument("action", choices=["init", "next", "submit", "status", "out"])
    s.add_argument("target", nargs="?", help="out: the new directory the sources are written to")
    s.add_argument("--model", help="submit: the model the spawned agents ran on, as you know it (for the record; architect cannot check it)")
    s.add_argument("--no-probe", action="store_true", help="init: no behaviour probe (only the original's tests then hold the behaviour)")
    s.add_argument("--no-hand", action="store_true", help="init: do not rewrite the original in the agents' hand first (the final verdict then does not count)")
    s.add_argument("--src", help="init: the original's sources")
    s.add_argument("--tests", help="init: the original's test sources (JUnit 3 or 4)")
    s.add_argument("--lib", action="append", default=[], help="init: a jar the sources need (repeatable)")
    s.add_argument("--test-lib", action="append", default=[], help="init: a jar the tests need, JUnit among them (repeatable)")
    s.add_argument("--depth", type=int, help="init: how many layers to open from the top (default: all)")
    s = sub.add_parser("service", help="§18.16: the validation service (the operator's side): register a system, serve it, read its attempts")
    s.add_argument("home", help="the service's own directory; the designer never reads it")
    s.add_argument("action", choices=["register", "serve", "attempts"])
    s.add_argument("name", nargs="?", help="register, attempts: the system's name")
    s.add_argument("--src", help="register: the original's sources")
    s.add_argument("--tests", help="register: the original's test sources (JUnit 3 or 4)")
    s.add_argument("--lib", action="append", default=[], help="register: a jar the sources need (repeatable)")
    s.add_argument("--test-lib", action="append", default=[], help="register: a jar the tests need, JUnit among them (repeatable)")
    s.add_argument("--no-hand", action="store_true", help="register: leave the original as people wrote it (then an answer is no evidence of a better design)")
    s.add_argument("--port", type=int, default=8765)
    s.add_argument("--feedback", choices=["verdict", "counts", "full"], default="verdict", help="serve: how much a designer is told (default: the verdict only)")
    for name, what in (("kit", "fetch what to start from into PATH"), ("validate", "send the sources under PATH; exit 0 accepted, 20 rejected"),
                       ("design", "fresh authors design in PATH and send their work, until one is accepted or the attempts are used up")):
        s = sub.add_parser(name, help=f"§18.16: the designer's side of the validation service: {what}")
        s.add_argument("url")
        s.add_argument("name")
        s.add_argument("path")
        if name == "design":
            s.add_argument("--attempts", type=int, default=5)
            s.add_argument("--author-model")
    s = sub.add_parser("demo", help="the commons-lang3 example end to end, in a scratch directory")
    s.add_argument("--climb", action="store_true", help="the variant where a too-weak contract is found at a leaf and climbed")
    s.add_argument("--dir")
    argv = list(sys.argv[1:] if argv is None else argv)
    flags = [f for f in ("--json", "--commit") if f in argv]     # accepted anywhere on the line
    argv = flags + [a for a in argv if a not in flags]
    args = ap.parse_args(argv)
    try:
        if args.cmd == "demo":
            return cmd_demo(args)
        if args.cmd == "gradual":
            return cmd_gradual(args)
        if args.cmd == "peel":
            return cmd_peel(args)
        if args.cmd in ("service", "kit", "validate", "design"):
            return cmd_service(args)
        run = Run(args.run) if args.cmd != "capabilities" or os.path.exists(os.path.join(args.run, "run.json")) else None
        if run is not None and not (args.cmd == "status" and args.check):      # the check reports it instead
            undone = run.journal.recover()
            if undone:
                print(f"architect: the last step ({undone}) did not finish; the state is as it was before it",
                      file=sys.stderr)
        return {"next": cmd_next, "status": cmd_status, "harvest": cmd_harvest, "approve": cmd_approve,
                "check": cmd_check, "submit": cmd_submit, "explain": cmd_explain, "climb": cmd_climb, "run": cmd_run,
                "revisit": cmd_revisit, "grow": cmd_grow, "scan": cmd_scan, "assign": cmd_assign,
                "capabilities": cmd_capabilities, "metrics": cmd_metrics, "evidence": cmd_evidence,
                "target": cmd_target, "plans": cmd_plans, "reopen": cmd_reopen, "review": cmd_review, "audit": cmd_audit,
                "candidates": cmd_candidates, "assemble": cmd_assemble, "check-tree": cmd_check_tree, "adequacy": cmd_adequacy, "children": cmd_children, "scaffold": cmd_scaffold, "report": cmd_report, "tests": cmd_tests}[args.cmd](run, args)
    except machine.Rejected as e:
        return _out(args, {"result": "rejected", "gate": e.gate, "explanation": e.detail}, f"REJECTED by {e.gate}: {_short(e.detail, 3000)}", 20)
    except SystemExit:
        raise
    except Exception as e:      # an error, not a verdict
        return _out(args, {"result": "error", "error": f"{type(e).__name__}: {e}"}, f"error: {type(e).__name__}: {e}", 1)


if __name__ == "__main__":
    sys.exit(main())
