"""Child cases from the calls the glue makes (DESIGN.md §17.15).

A split's children are checked on cases their contracts' specs generate. The glue, though,
calls them with whatever the root cases lead it to: inputs nobody wrote down. While the root
cases run on a hybrid, Record.java records every call the node's glue makes at a child's
interface, with where the objects it passes came from (the root case's own X objects, which
become K<oracle>#<name>; objects earlier child calls returned; objects the glue built through
a child's or the boundary's constructors). recorder.cases turns them into cases, and each
child's contract oracle runs on them inside the same hybrid:

* `pre`: the glue called the child outside its contract's precondition (a fault of the
  glue, or a contract too narrow for how it is used);
* a judged failure: the child's code breaks its contract on a call it really gets;
* `unjudged`: the oracle could not judge the call (it throws on objects it did not build);
  counted, not held against anyone.

A script rebuilds objects from the recorded calls only: a change made some other way (a field
written directly, a JDK call) is not replayed. Where the recorded call returned a value, the
replay must return the same one, or the case is counted `unfaithful` and not judged.

`check` is read-only (`architect children NODE`). A run whose target sets `child_cases`
makes it a gate: at a split, no recorded call may be outside a child's contract or refute
its witness; at a leaf, none of its parent's glue calls may refute it (calls outside its
contract are listed there, not rejected: the leaf cannot change them; a climb can).
"""
import collections
import os

from architect import canon, concerns, explain, hotspot, recorder

VERSION = "children-1"


def _unjudged(v):
    return v.startswith("FAIL:oracle threw") or v.startswith("FAIL:oracle admits threw") \
        or v.startswith("FAIL:building the arguments threw") or v.startswith("FAIL:the arguments do not fit")


def record(run, ins, tree, node, classes, only=None):
    """{child: (rows, dropped)} of the calls node's glue makes at its children (or the children
    in `only`) while every root case runs on the hybrid `classes`; and the scripts."""
    from architect import machine
    n = tree["nodes"][node]
    kids = [c for c in n["split"]["children"] if only is None or c in only]
    entries, spec = {}, []
    for nid, role, cls, key, entry in explain.targets(tree):
        if nid in kids and role != "owner":
            spec.append(["call", cls, key, entry])
            entries[entry] = nid
    if not spec:
        return {}, {}
    owners = sorted({c for nid, role, c, _, _ in explain.targets(tree) if role == "owner"})
    froms = sorted(set(n["glue"].get("classes", [])) | {concerns.split_mid(e)[0] for e in n["interface"]})
    ix = concerns.index(run.cache, classes)
    # every call the glue makes into the program is recorded, so the objects it builds and
    # changes (constructors, setters) are rebuilt; cases are made at the children only
    spec += [["call", c, "*"] for c in sorted(ix)]
    spec += [["from", c.split("$")[0]] for c in froms] + [["owner", c] for c in owners]
    roots = run.roots()
    ocl = sorted({s.get("oracle_class", roots["oracle_class"]) for s in roots["statements"].values()})
    spec += [["oracle", c] for c in ocl]
    odir = machine._root_oracle(run, ins, classes)
    lines = []
    for i, (ocls, cs, _) in enumerate(machine._root_cases(run)):
        d = os.path.join(run.cache, "children-input", canon.digest_obj([VERSION, cs])[:20])
        os.makedirs(d, exist_ok=True)
        cf = os.path.join(d, "cases.tsv")
        with canon.building(run.cache, cf):
            if not os.path.exists(cf):
                with open(cf + ".part", "w", encoding="utf-8", newline="\n") as f:
                    f.write("".join("\t".join(c) + "\n" for c in cs))
                os.replace(cf + ".part", cf)
        lines += ["M"] + recorder.record(run.cache, spec, [odir, classes, ins["jar"]], "architect.harness.Main",
                                         [cf, recorder.OUT, ocls])
    statics = {f"{c}.{m}" for c, v in ix.items() for m, x in v["methods"].items() if "static" in x["flags"]}
    out, scripts = {}, {}
    for kid in kids:
        mine = {e for e, k in entries.items() if k == kid}
        expect = {}
        rows, sc, dropped = recorder.cases(lines, mine, statics, expect=expect)
        scripts.update(sc)
        out[kid] = (rows, dropped, expect)
    return out, scripts


def check(run, ins, tree, node, classes, only=None, refuted_only=False):
    """Each child's contract oracle on the calls node's glue makes at it (module doc). A
    replayed call whose recorded result was a value and which now returns another one was not
    rebuilt faithfully (state changed outside recorded calls): it is counted `unfaithful` and
    not judged. `refuted_only`: only a refutation fails (at a leaf, which cannot change the
    glue's calls; calls outside the contract are still listed)."""
    from architect import machine, treecheck
    calls, scripts = record(run, ins, tree, node, classes, only)
    sf = None
    if scripts:
        d = os.path.join(run.cache, "children-scripts")
        os.makedirs(d, exist_ok=True)
        sf = recorder.write_scripts(os.path.join(d, canon.digest_obj(scripts)[:20] + ".tsv"), scripts)
    out = {}
    for kid, (rows, dropped, expect) in sorted(calls.items(), key=lambda kv: machine._idkey(kv[0])):
        k = tree["nodes"][kid]["contract"]
        r = {"cases": len(rows), "dropped": dropped, "ok": 0, "free": 0, "pre": [], "refuted": [], "unjudged": 0,
             "unfaithful": 0}
        if rows:
            odir = machine.oracle_dir(run, ins, [run.p(s) for s in k["oracle_sources"]], classes, [classes, ins["jar"]])
            cs = [[f"c{i}"] + row for i, row in enumerate(rows)]
            res = treecheck._run_all(run.cache, [odir, classes, ins["jar"]], cs, k["oracle_class"], f"children-{kid}",
                                     machine.observers(run), scripts=sf)
            for c in cs:
                o = res[c[0]]
                v = o[3]
                ex = {"entry": c[1], "args": [treecheck.show(a) for a in c[2:]], "verdict": v}
                want = expect.get(tuple(c[1:]))
                if want is not None and (o[0] == "T" or o[0] == "R" and o[1] != want):
                    r["unfaithful"] += 1
                    continue
                if v == "ok":
                    r["ok"] += 1
                elif v == "free":
                    r["free"] += 1
                elif v == "pre":
                    r["pre"].append(ex)
                elif _unjudged(v) or v == "-":
                    r["unjudged"] += 1
                else:
                    r["refuted"].append(ex)
        r["status"] = "fail" if r["refuted"] or r["pre"] and not refuted_only else "pass"
        r["pre_count"], r["refuted_count"] = len(r["pre"]), len(r["refuted"])
        r["pre"], r["refuted"] = r["pre"][:5], r["refuted"][:5]
        out[kid] = r
    return {"version": VERSION, "status": "fail" if any(v["status"] == "fail" for v in out.values()) else "pass",
            "children": out}
