"""Locating the contract a failure points to (DESIGN.md §14.2, §16.9 "Locating the contract").

When the work at a node fails the end-to-end check, `explain` takes the failing root calls,
runs each one again under a tracer that records every call it makes at a node (Trace.java),
and checks each recorded call against the contract of the node it was made at, by running
that node's contract oracle on the same call. Then, for each call that broke its own
contract, deepest first:

* if nothing below it ran at another node, the code at that node is wrong
  ("implementation"): fix it there, no climb;
* if calls below it ran at other nodes and all of those met their own contracts, the node
  relied on more than those contracts promise ("contract"): the explanation of §14.2 is that
  node and those nodes, and the climb target is their lowest common decomposed ancestor
  (§14.3 step 1).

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
    cases, _ = machine._root_cases(run)
    odir, ocls = machine._root_oracle(run, ins)
    now = hotspot.run_cases(run.cache, [odir, classes, ins["jar"]], cases, ocls, "roots")
    q0 = hotspot.run_cases(run.cache, [odir, ins["jar"]], cases, ocls, "roots")
    bad = []
    for c in cases:
        a, b = now[c[0]], q0.get(c[0])
        if a[3].startswith("FAIL"):
            bad.append((c, a[3][5:]))
        elif b and a[:3] != b[:3]:
            bad.append((c, f"differs from the original: {hotspot.dec_value(b[1])!r} before, {hotspot.dec_value(a[1])!r} now"))
    return bad, odir, ocls


def _verdicts(run, ins, tree, classes, calls):
    """Each recorded call at a node with a child contract, run again with that node's oracle.
    Returns {(index, node): "ok" | "pre" | "FAIL:<why>" | "unknown:<why>" | "root"}."""
    out, by_node = {}, {}
    for c in calls:
        k = (c["index"], c["node"])
        n = tree["nodes"][c["node"]]
        if n["contract"].get("kind") != "child":
            out[k] = "root"
        elif any(a.startswith("?") for a in c["args"]):
            out[k] = "unknown:an argument the harness cannot rebuild (" + \
                     ", ".join(a[1:] for a in c["args"] if a.startswith("?")) + ")"
        else:
            by_node.setdefault(c["node"], []).append(c)
    for nid, cs in sorted(by_node.items()):
        k = tree["nodes"][nid]["contract"]
        odir = hotspot.compile_oracles(run.cache, [run.p(s) for s in k["oracle_sources"]], [classes, ins["jar"]])
        rows = [[f"c{c['index']}", c["entry"]] + c["args"] for c in cs]
        res = hotspot.run_cases(run.cache, [odir, classes, ins["jar"]], rows, k["oracle_class"], f"explain-{nid}")
        for c in cs:
            v = res[f"c{c['index']}"][3]
            out[(c["index"], nid)] = "unknown:no verdict" if v == "-" else v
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


def findings(tree, calls, verdicts):
    """The events one failing root call shows (see the module text). Pure."""
    def bad(c):
        return verdicts[(c["index"], c["node"])].startswith("FAIL")
    out = []
    failing = [c for c in calls if bad(c)]
    for c in failing:
        below = _below(calls, c["index"])
        if any(bad(x) for x in below):
            continue                    # a deeper call broke its contract: that one is the event
        others = sorted({x["node"] for x in below} - {c["node"]}, key=machine._idkey)
        f = {"call": {"node": c["node"], "entry": c["entry"], "args": _show(c["args"]),
                      "why": verdicts[(c["index"], c["node"])][5:]}}
        if not others:
            out.append(dict(f, kind="implementation", nodes=[c["node"]]))
        else:
            unk = sorted({x["node"] for x in below if verdicts[(x["index"], x["node"])].startswith("unknown")},
                         key=machine._idkey)
            out.append(dict(f, kind="contract", nodes=sorted({c["node"], *others}, key=machine._idkey),
                            relied_on=others, **({"unchecked": unk} if unk else {})))
    by_index = {c["index"]: c for c in calls}
    for c in calls:
        if verdicts[(c["index"], c["node"])] == "pre" and c["parent"] in by_index:
            caller = by_index[c["parent"]]["node"]
            out.append({"kind": "contract", "nodes": sorted({caller, c["node"]}, key=machine._idkey),
                        "call": {"node": c["node"], "entry": c["entry"], "args": _show(c["args"]),
                                 "why": f"called by {caller} outside {c['node']}'s precondition"}})
    if not out:
        path = sorted({c["node"] for c in calls if verdicts[(c["index"], c["node"])] != "root"}, key=machine._idkey)
        unk = sorted({c["node"] for c in calls if verdicts[(c["index"], c["node"])].startswith("unknown")},
                     key=machine._idkey)
        out.append({"kind": "contract" if not unk else "unknown", "nodes": path,
                    "why": "every call at a node met its contract, so the composition above them is what broke"
                    if not unk else "some calls could not be checked against their contracts",
                    **({"unchecked": unk} if unk else {})})
    return out


def _show(args):
    return [str(hotspot.dec_value(a)) if a[:1] in ("S", "N", "I") else a for a in args]


def explain(run, node, d=None, limit=LIMIT):
    """Trace the root calls that the work at `node` (in `d`, default its work directory)
    gets wrong, and say which contract the failure points to. Returns a dict."""
    ins = machine.inputs(run)
    d = d or run.p("nodes", node, "work")
    p, d, rel = machine._load_proposal(run, d)
    tree = machine._leaf_tree(run, node, p, rel) if p["kind"] == "leaf" else machine._candidate_tree(run, node, p, rel)
    classes, _ = machine.build(run, ins, tree)
    bad, odir, ocls = _failing(run, ins, classes)
    res = {"node": node, "failing_calls": len(bad), "traced": []}
    if not bad:
        res["verdict"] = "none"
        res["advice"] = "the root calls all pass on this hybrid: nothing to explain"
        return res
    tg = targets(tree)
    for case, why in bad[:limit]:
        calls = hotspot.trace(run.cache, [odir, classes, ins["jar"]], case, tg, ocls)
        v = _verdicts(run, ins, tree, classes, calls)
        res["traced"].append({"root_call": {"entry": case[1], "args": _show(case[2:]), "why": why},
                              "path": [{"node": c["node"], "role": c["role"], "entry": c["entry"], "args": _show(c["args"]),
                                        "parent": c["parent"], "index": c["index"],
                                        "verdict": v[(c["index"], c["node"])]} for c in calls],
                              "findings": findings(tree, calls, v)})
    every = [f for t in res["traced"] for f in t["findings"]]
    impl = [f for f in every if f["kind"] == "implementation"]
    live = run.tree()
    if impl:
        res["verdict"] = "implementation"
        res["nodes"] = sorted({f["nodes"][0] for f in impl}, key=machine._idkey)
        res["advice"] = (f"the code at {', '.join(res['nodes'])} breaks its own contract on a call the root makes: "
                         "fix it there (no climb)")
        return res
    contract = [f for f in every if f["kind"] == "contract"]
    if not contract:
        res["verdict"] = "unknown"
        res["advice"] = "the calls on the failing path could not all be checked: locate the contract by hand (CLAUDE.md)"
        return res
    first = contract[0]
    res["verdict"] = "contract"
    res["explanation"] = first["nodes"]
    new = [x for x in first["nodes"] if x not in live["nodes"] or live["nodes"][x]["status"] == "withdrawn"]
    if new:
        res["advice"] = (f"the proposal's own contracts ({', '.join(new)}) are too weak for what the code relies on: "
                         "revise the proposal (nothing frozen to climb)")
        return res
    target = machine.climb_target(live, node, first["nodes"])
    res["climb"] = {"target": target, "explanation": first["nodes"],
                    "command": f"architect climb {node} --explanation {','.join(first['nodes'])} --lesson '...'"}
    res["advice"] = (f"{first['nodes'][0] if len(first['nodes']) == 1 else ', '.join(first['nodes'])}: the contracts "
                     f"on the failing path are too weak or wrong; climb to {target}")
    return res
