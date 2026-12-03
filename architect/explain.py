"""Locating the contract a failure points to (DESIGN.md §14.2, §16.9 "Locating the contract").

When the work at a node fails the end-to-end check, `explain` takes the failing root calls,
runs each one again under a tracer that records every call it makes at a node (Trace.java),
and checks each recorded call against the contract of the node it was made at, by running
that node's contract oracle on the same call. Then, for each call that broke its own
contract, deepest first:

* if it is the work being explained, or nothing below it ran at another node, the code at
  that node is wrong ("implementation"): the work must meet its contract using only what
  the contracts below it promise, so fix it there, no climb;
* if it is accepted code, calls below it ran at other nodes, and all of those met their own
  contracts, the node relied on more than those contracts promise ("contract"): the
  explanation of §14.2 is that node and those nodes, and the climb target is their lowest
  common decomposed ancestor (§14.3 step 1);
* if a call below it could not be checked (or cannot be attributed to one node), the
  finding is "unknown", and nothing is climbed on it.

A call made outside its callee's precondition is the caller's fault in the same way: the
explanation is the callee and the node that called it. If no call at any node failed, the
composition (a split's glue) is what broke, and the explanation is every node on the path.

Pure with respect to the state: nothing is written but caches.
"""

from architect import canon, hotspot, machine

LIMIT = 3       # failing root calls traced


def _split_entry(e):
    paren = e.index("(")
    dot = e.rindex(".", 0, paren)
    return e[:dot], e[dot + 1:]


def targets(tree):
    """What the tracer records: for each live node, entering one of its interface methods in
    the code that implements it there. A frozen node's code is its glue and its rewritten
    methods; an old node's is the old method; a leaf's or witness's is its classes. Classes
    whose static fields may hold an argument (Matcher.CASE_SENSITIVE) are listed as owners."""
    out, owners = set(), set()
    for nid, n in sorted(tree["nodes"].items()):
        if n["status"] == "withdrawn":
            continue
        for e in n["interface"]:
            owner, key = _split_entry(e)
            owners.add(owner)
            if n["status"] == "frozen":
                for c in [owner] + n["glue"]["classes"]:
                    out.add((nid, "split", c, key, e))
            elif n["impl"]["kind"] == "old":
                out.add((nid, "old", owner, key, e))
            else:
                for c in n["impl"]["classes"]:
                    out.add((nid, n["impl"]["kind"], c, key, e))
        owners |= set(n.get("glue", {}).get("classes", []))
        if n["impl"]["kind"] != "old":
            owners |= set(n["impl"].get("classes", []))
    return sorted(out) + [("-", "owner", c, "-", "-") for c in sorted(owners)]


def _failing(run, ins, classes):
    """The root calls the hybrid gets wrong: refuted by a root oracle, or observably different
    from the original. Lowest case ids first."""
    odir = machine._root_oracle(run, ins, classes)
    cases, now, q0, ocls = [], {}, {}, {}
    for oc, cs, _ in machine._root_cases(run):
        cases += cs
        now.update(hotspot.run_cases(run.cache, [odir, classes, ins["jar"]], cs, oc, "roots", machine.observers(run)))
        q0.update(hotspot.run_cases(run.cache, [odir, ins["jar"]], cs, oc, "roots", machine.observers(run)))
        ocls.update({c[0]: oc for c in cs})
    bad = []
    for c in cases:
        a, b = now[c[0]], q0.get(c[0])
        if a[1] == "D":
            bad.append((c, "did not terminate", True))
        elif a[3].startswith("FAIL"):
            bad.append((c, a[3][5:], False))
        elif b and a[:3] != b[:3] and not hotspot.free(b, a):
            bad.append((c, f"differs from the original: {hotspot.dec_value(b[1])!r} before, {hotspot.dec_value(a[1])!r} now", False))
    return bad, odir, ocls


def _merge(calls):
    """One record per call: a call that the targets map to several nodes (two old nodes with
    the same interface method) keeps all of them, and is not attributed to either."""
    out = {}
    for c in calls:
        r = out.setdefault(c["index"], dict(c, nodes=[]))
        r["nodes"].append(c["node"])
    for r in out.values():
        r["nodes"] = sorted(set(r["nodes"]), key=machine._idkey)
        r["node"] = r["nodes"][0] if len(r["nodes"]) == 1 else "|".join(r["nodes"])
    return [out[i] for i in sorted(out)]


def _verdicts(run, ins, tree, classes, calls):
    """Each recorded call at a node with a child contract, run again with that node's oracle.
    Returns {index: "ok" | "pre" | "FAIL:<why>" | "unknown:<why>" | "root"}."""
    out, by_node = {}, {}
    for c in calls:
        if len(c["nodes"]) > 1:
            out[c["index"]] = f"unknown:the call is at one of {', '.join(c['nodes'])}"
        elif tree["nodes"][c["node"]]["contract"].get("kind") != "child":
            out[c["index"]] = "root"
        elif any(a.startswith("?") for a in c["args"]):
            out[c["index"]] = "unknown:an argument the harness cannot rebuild (" + \
                ", ".join(a[1:] for a in c["args"] if a.startswith("?")) + ")"
        else:
            by_node.setdefault(c["node"], []).append(c)
    for nid, cs in sorted(by_node.items()):
        k = tree["nodes"][nid]["contract"]
        odir = machine.oracle_dir(run, ins, [run.p(s) for s in k["oracle_sources"]], classes, [classes, ins["jar"]])
        rows = [[f"c{c['index']}", c["entry"]] + c["args"] for c in cs]
        res = hotspot.run_cases(run.cache, [odir, classes, ins["jar"]], rows, k["oracle_class"], f"explain-{nid}",
                                   machine.observers(run))
        for c in cs:
            v = res[f"c{c['index']}"][3]
            out[c["index"]] = "unknown:no verdict" if v == "-" else v
    return out


def _below(calls, i):
    kids = {}
    for c in calls:
        kids.setdefault(c["parent"], []).append(c)
    out, todo = [], list(kids.get(i, []))
    while todo:
        c = todo.pop()
        out.append(c)
        todo += kids.get(c["index"], [])
    return out


def findings(tree, calls, verdicts, work=()):
    """The events one failing root call shows (see the module text). `calls` are merged
    records (one per index, with `nodes`), `verdicts` is keyed by index, and `work` names the
    nodes whose code is the work being explained. Pure."""
    def v(c):
        return verdicts[c["index"]]

    def call(c, why):
        return {"node": c["node"], "role": c["role"], "entry": c["entry"], "args": _show(c["args"]), "why": why}

    def ids(xs):
        return sorted(set(xs), key=machine._idkey)
    out = []
    for c in calls:
        if not v(c).startswith("FAIL"):
            continue
        below = _below(calls, c["index"])
        if any(v(x).startswith("FAIL") for x in below):
            continue                    # a deeper call broke its contract: that one is the event
        others = ids(n for x in below for n in x["nodes"] if n != c["node"])
        unk = ids(n for x in below if v(x).startswith("unknown") for n in x["nodes"])
        f = {"call": call(c, v(c)[5:])}
        if unk:
            out.append(dict(f, kind="unknown", nodes=ids([c["node"], *others]), unchecked=unk))
        elif c["node"] in work or not others:
            # the work must meet its contract using only what the contracts below it promise;
            # accepted code that breaks its contract with nothing below it is wrong by itself
            out.append(dict(f, kind="implementation", nodes=[c["node"]]))
        else:
            out.append(dict(f, kind="contract", nodes=ids([c["node"], *others]), relied_on=others))
    by_index = {c["index"]: c for c in calls}
    for c in calls:
        if v(c) == "pre" and c["parent"] in by_index:
            caller = by_index[c["parent"]]
            f = {"call": call(c, f"called by {caller['node']} outside {c['node']}'s precondition")}
            if len(caller["nodes"]) > 1:
                out.append(dict(f, kind="unknown", nodes=ids([*caller["nodes"], c["node"]]), unchecked=caller["nodes"]))
            elif caller["node"] in work:
                out.append(dict(f, kind="implementation", nodes=[caller["node"]]))
            else:
                out.append(dict(f, kind="contract", nodes=ids([caller["node"], c["node"]])))
    if not out:
        path = ids(n for c in calls if v(c) != "root" for n in c["nodes"])
        unk = ids(n for c in calls if v(c).startswith("unknown") for n in c["nodes"])
        if not path or unk:
            out.append({"kind": "unknown", "nodes": path, "unchecked": unk,
                        "why": "no call at a node was recorded" if not path
                        else "some calls could not be checked against their contracts"})
        else:
            out.append({"kind": "contract", "nodes": path,
                        "why": "every call at a node met its contract, so the composition above them is what broke"})
    return out


def _show(args):
    return [str(hotspot.dec_value(a)) if a[:1] in ("S", "N", "I") else a for a in args]


def explain(run, node, d=None, limit=LIMIT):
    """Trace the root calls that the work at `node` (in `d`, default its work directory)
    gets wrong, and say which contract the failure points to. Returns a dict."""
    ins = machine.inputs(run)
    d = d or run.p("nodes", node, "work")
    p, d, rel = machine._load_proposal(run, d)
    if p["kind"] == "leaf":
        tree, work = machine._leaf_tree(run, node, p, rel), {node}
    else:
        tree, work = machine._candidate_tree(run, node, p, rel), {node, *p["children"]}
    classes, _ = machine.build(run, ins, tree)
    bad, odir, ocls = _failing(run, ins, classes)
    res = {"node": node, "failing_calls": len(bad), "traced": []}
    if not bad:
        res["verdict"] = "none"
        res["advice"] = "the root calls all pass on this hybrid: nothing to explain"
        return res
    tg = targets(tree)
    for case, why, diverged in bad[:limit]:
        root = {"entry": case[1], "args": _show(case[2:]), "why": why}
        if diverged:        # under the debugger it would run interpreted for the whole time limit
            res["traced"].append({"root_call": root, "path": [], "findings": [
                {"kind": "unknown", "nodes": [], "why": "the root call does not terminate: not traced"}]})
            continue
        try:
            calls = _merge(hotspot.trace(run.cache, [odir, classes, ins["jar"]], case, tg, ocls[case[0]]))
        except hotspot.GateError as e:
            res["traced"].append({"root_call": root, "path": [], "findings": [
                {"kind": "unknown", "nodes": [], "why": f"could not be traced: {str(e)[:300]}"}]})
            continue
        v = _verdicts(run, ins, tree, classes, calls)
        res["traced"].append({"root_call": root,
                              "path": [{"node": c["node"], "role": c["role"], "entry": c["entry"], "args": _show(c["args"]),
                                        "parent": c["parent"], "index": c["index"], "verdict": v[c["index"]]}
                                       for c in calls],
                              "findings": findings(tree, calls, v, work)})
    every = [f for t in res["traced"] for f in t["findings"]]
    mine = [f for f in every if f["kind"] == "implementation" and f["nodes"][0] in work]
    theirs = [f for f in every if f["kind"] == "implementation" and f["nodes"][0] not in work]
    if mine:
        res["verdict"] = "implementation"
        res["nodes"] = sorted({f["nodes"][0] for f in mine}, key=machine._idkey)
        res["advice"] = (f"the work at {', '.join(res['nodes'])} breaks its own contract on a call the root makes, "
                         "although every contract below it held: fix it there (no climb)" if p["kind"] == "leaf" else
                         f"in this proposal, {', '.join(res['nodes'])} breaks its own contract on a call the root "
                         "makes: revise the proposal (its contract or its witness)")
        return res
    if theirs:
        res["verdict"] = "implementation"
        res["nodes"] = sorted({f["nodes"][0] for f in theirs}, key=machine._idkey)
        old_code = sorted({f["nodes"][0] for f in theirs if f["call"].get("role") == "old"}, key=machine._idkey)
        res["advice"] = (f"code already in place at {', '.join(res['nodes'])} breaks its own contract on a call the "
                         "root makes, with nothing below it to blame: " +
                         (f"the old code at {', '.join(old_code)} does not meet the contract it was given, so that "
                          "contract is wrong for it; " if old_code else "") +
                         "this is not the work's fault, and nothing can be climbed on it: a human decides")
        return res
    contract = [f for f in every if f["kind"] == "contract"]
    if not contract:
        res["verdict"] = "unknown"
        res["advice"] = "the calls on the failing path could not all be checked: locate the contract by hand (CLAUDE.md)"
        return res
    first = contract[0]
    res["verdict"] = "contract"
    res["explanation"] = first["nodes"]
    live = run.tree()
    new = [x for x in first["nodes"] if x in work - {node} or x not in live["nodes"]
           or live["nodes"][x]["status"] == "withdrawn"]
    if new:
        res["advice"] = (f"the proposal's own contracts ({', '.join(new)}) are too weak for what the code relies on: "
                         "revise the proposal (nothing frozen to climb)")
        return res
    origin = node if node in first["nodes"] else first["nodes"][0]
    target = machine.climb_target(live, origin, first["nodes"])
    res["climb"] = {"from": origin, "target": target, "explanation": first["nodes"],
                    "command": f"architect climb {origin} --explanation {','.join(first['nodes'])} --lesson '...'"}
    res["advice"] = f"{', '.join(first['nodes'])}: the contracts on the failing path are too weak or wrong; climb to {target}"
    return res
