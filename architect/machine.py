"""The orchestrator's state machine (DESIGN.md §5, §14, §16.2).

`decide(run)` is a pure function of the files in the run directory: it says what the next
step is. The commands (`harvest`, `check`, `freeze`, `leaf`, `climb`) each do one step,
write the new state and log it. `run_loop` repeats decide/step until a step needs someone:
a proposal (the creative steps, done by the driving coding agent or a person), a human
decision (a signed commit), or the budget is spent.
"""
import functools
import os
import re
import shutil
import subprocess
import tempfile

from architect import architecture, canon, concerns, gates, grades, hotspot, journal, jvm2lean, model, review, target
from architect.state import ROOT_NODE, Run

EXIT = {"ok": 0, "done": 0, "await-proposal": 10, "improve": 10, "review": 10, "await-human": 11, "budget": 12, "plateau": 12,
        "rejected": 20, "error": 1}


class Rejected(Exception):
    def __init__(self, gate, detail):
        super().__init__(f"{gate}: {detail}")
        self.gate, self.detail = gate, detail


# ================================================================ steps (journal.py)

def _exclusive(fn):
    """One process at a time (journal.py): what `fn` reads is still so when it writes."""
    @functools.wraps(fn)
    def one(run, *a, **k):
        try:
            with run.locked():
                return fn(run, *a, **k)
        except journal.Busy as e:
            raise Rejected("state", str(e))
    return one


def _step(fn=None, *, inputs=False):
    """A step of the run: exclusive, and all of its writes or none (also when it is rejected
    halfway, or its process dies). `inputs`: it writes the harvest's inputs too."""
    if fn is None:
        return functools.partial(_step, inputs=inputs)

    @functools.wraps(fn)
    def whole(run, *a, **k):
        with run.transaction(fn.__name__, inputs):
            return fn(run, *a, **k)
    return _exclusive(whole)


# ================================================================ inputs

def inputs(run):
    cfg = run.config["inputs"]
    base = hotspot.fetch(run.cache, cfg["jar"])
    srcs = hotspot.unpack(run.cache, hotspot.fetch(run.cache, cfg["sources"]))
    tests = hotspot.unpack(run.cache, hotspot.fetch(run.cache, cfg["test_sources"])) if "test_sources" in cfg else None
    classes = hotspot.unpack(run.cache, base)
    return {"jar": base, "sources": srcs, "tests": tests, "classes": classes}


def _source_roots(run, ins):
    jdk_pin = run.config.get("jdk_version")

    def roots_for(source):
        if source == "main":
            return ins["sources"]
        if source == "test":
            return ins["tests"]
        if source == "jdk":
            # JDK quotes are checked only against the JDK the model is of (§13: one JDK).
            have = (hotspot.java_version() or "").replace("javac ", "")
            if jdk_pin and have == jdk_pin:
                home = os.path.dirname(os.path.dirname(os.path.realpath(shutil.which("javac"))))
                z = os.path.join(home, "lib", "src.zip")
                return z if os.path.exists(z) else None
            return None
        return None
    return roots_for


# ================================================================ hybrids

def _plan(run, tree):
    """Sources and method rewrites of the hybrid a tree describes. Paths are relative to the
    run directory (frozen files under nodes/, or a proposal's files while it is checked)."""
    sources, rewrites = [], {}
    for nid, n in sorted(tree["nodes"].items()):
        if n["status"] == "withdrawn":
            continue
        if n["status"] == "frozen":
            for s in n["glue"]["sources"]:
                sources.append(run.p(s))
            for cls, methods in n["glue"].get("rewrites", {}).items():
                rewrites.setdefault(cls, {}).update(methods)
        elif n["impl"]["kind"] != "old":
            sources += [run.p(s) for s in n["impl"]["sources"]]
    return {"sources": sorted(sources), "rewrites": rewrites}


def build(run, ins, tree):
    plan = _plan(run, tree)
    classes, hashes = hotspot.compile_hybrid(run.cache, ins["jar"], ins["sources"], plan)
    return classes, hashes


def observers(run):
    """The boundary's observer methods (boundary.json): how a returned object of a boundary
    type is seen, by its observations and never by its fields (§5.6, §9.4)."""
    return run.boundary().get("observers", [])


DEFAULT_CASES = "harvest/cases.json"
GROUP_STRIDE = 1000000      # case ids of group g start at c<g * stride>: ids of earlier groups never move


def stmt_cases(st):
    """The case spec a root statement is checked on: harvest/cases.json, or its group's."""
    return st.get("cases", DEFAULT_CASES)


def case_groups(roots):
    """The root case groups, in the order they were added: (ordinal, cases, oracle class).
    The first is harvest/cases.json with roots.lock's oracle_class; `extend` appends one per
    wave (roots.lock `case_groups`), so the ids of an earlier group never change."""
    used = {stmt_cases(st) for st in roots["statements"].values()}
    out = [(0, DEFAULT_CASES, roots["oracle_class"])] if DEFAULT_CASES in used else []
    for i, g in enumerate(roots.get("case_groups", []), start=1):
        if g["cases"] in used:
            out.append((i, g["cases"], g["oracle_class"]))
    return out


def _root_cases(run):
    """All root cases, group by group: [(oracle class, cases, generator name)]."""
    out = []
    for i, path, ocls in case_groups(run.roots()):
        spec = canon.load(run.p(path))
        cases = hotspot.generate(spec, run.config["seed"])
        if len(cases) >= GROUP_STRIDE:
            raise Rejected("syntax", f"{path}: {len(cases)} cases; a group has fewer than {GROUP_STRIDE}")
        cases = [[f"c{i * GROUP_STRIDE + int(c[0][1:])}"] + c[1:] for c in cases]
        out.append((ocls, cases, f"{path}@" + canon.digest_obj(spec)[:12]))
    return out


def oracle_dir(run, ins, srcs, classes, compile_cp):
    """Compile oracle sources, and reject an oracle class that would shadow a class of the
    program it checks (the original's or the hybrid's): oracles go first on the classpath."""
    odir = hotspot.compile_oracles(run.cache, srcs, compile_cp)
    clash = hotspot.shadowing(odir, [ins["classes"], classes])
    if clash:
        raise Rejected("oracle", [f"oracle class {c} has the name of a class of the program it checks" for c in clash[:5]])
    return odir


def _root_oracle(run, ins, classes=None):
    roots = run.roots()
    srcs = sorted({run.p(f) for s in roots["statements"].values() for f in s["oracle_sources"]})
    return oracle_dir(run, ins, srcs, classes, [ins["jar"]])


def end_to_end(run, ins, tree, classes):
    """§5.6 on one hybrid: the root oracles on HotSpot, the comparison with the original
    through boundary observers, and the jvm2lean gates (model, end-to-end proof)."""
    odir = _root_oracle(run, ins, classes)
    roots = run.roots()
    groups = _root_cases(run)
    gen = {}
    cases, now, q0 = [], {}, {}
    for ocls, cs, name in groups:
        cases += cs
        now.update(hotspot.run_cases(run.cache, [odir, classes, ins["jar"]], cs, ocls, "roots", observers(run)))
        q0.update(hotspot.run_cases(run.cache, [odir, ins["jar"]], cs, ocls, "roots", observers(run)))
        gen[ocls, name.split("@")[0]] = (cs, name)
    per_root = {}
    for rid, st in sorted(roots["statements"].items()):
        cs, name = gen[st.get("oracle_class", roots["oracle_class"]), stmt_cases(st)]
        mine = [c for c in cs if c[1] in st["entries"]]
        ids = {c[0] for c in mine}
        per_root[rid] = hotspot.summarize(mine, {k: v for k, v in now.items() if k in ids}, run.config["seed"], name)
    return {
        "roots_on_hotspot": per_root,
        "compare_with_original": hotspot.compare(cases, q0, now),
        "model_differential": _model_roots(run, ins, roots, gen, odir, classes),
        "end_to_end_proof": gates.lean_gate("end_to_end_proof"),
    }


# ================================================================ jvm2lean's model (G2)

def enabled(run):
    """The jvm2lean gates this run uses (grades.lock `evidence_gates`, set by `evidence`). A
    gate the run has not enabled is reported unavailable, the same on every machine."""
    forced = getattr(run, "forced_gates", None)      # while `evidence` gathers them
    return list(forced if forced is not None else run.grades().get("evidence_gates", []))


DEFAULT_MODEL_SLICE = 10      # admitted cases per entry that `evidence` runs in the model by default


def model_slice(run):
    """How many admitted cases of each entry the model runs (grades.lock `model_slice`, set by
    `evidence`; it only ever grows). None: every case."""
    forced = getattr(run, "forced_slice", None)
    if forced is not None:
        return forced or None
    return run.grades().get("model_slice")


def _model(run, ins, classes, groups, tag):
    """groups: [(key, oracle dir, oracle class, cases)] -> {key: model.run result}."""
    try:
        return model.run_many(run.cache, ins["jar"], classes, groups, observers(run), tag, model_slice(run))
    except model.Unavailable as e:
        # not a verdict on the work: an error (exit 1), as for any missing tool
        raise model.Unavailable(f"this run uses jvm2lean's model (architect evidence enabled it), and {e}") from e


def _model_roots(run, ins, roots, gen, odir, classes):
    """The root cases in jvm2lean's model and on HotSpot, root by root (§5.6, §8.1 G2)."""
    if "model_differential" not in enabled(run):
        return gates.lean_gate("model_differential")
    per = {}
    keys = sorted(gen)
    ran = _model(run, ins, classes, [(f"r{i}", odir, ocls, gen[ocls, name][0]) for i, (ocls, name) in enumerate(keys)], "roots")
    for i, (ocls, name) in enumerate(keys):
        cs = gen[ocls, name][0]
        for rid, st in sorted(roots["statements"].items()):
            if (st.get("oracle_class", roots["oracle_class"]), stmt_cases(st)) == (ocls, name):
                ids = [c[0] for c in cs if c[1] in st["entries"]]
                per[rid] = model.summarize(ran[f"r{i}"], ids)
    return {"status": "per-root", "per_root": per}


def _root_basis(e2e, rid, g):
    return grades.basis_of(g, {"hotspot": e2e["roots_on_hotspot"][rid]}) if g == "G2" else {}


def _model_of_root(e2e, rid):
    m = e2e["model_differential"]
    return m["per_root"][rid] if m.get("status") == "per-root" else m


def _model_node(run, ins, tree, nid, classes):
    """A node's contract cases in jvm2lean's model and on HotSpot, inside the hybrid."""
    return _model_nodes(run, ins, tree, [nid], classes)[nid]


def _model_nodes(run, ins, tree, nids, classes):
    """_model_node for several nodes of one hybrid at once (one conversion of the hybrid)."""
    if "model_differential" not in enabled(run):
        return {nid: gates.lean_gate("model_differential") for nid in nids}
    groups = []
    for nid in nids:
        c = tree["nodes"][nid]["contract"]
        cases = hotspot.generate(canon.load(run.p(c["cases"])), run.config["seed"])
        odir = oracle_dir(run, ins, [run.p(s) for s in c["oracle_sources"]], classes, [classes, ins["jar"]])
        groups.append((nid, odir, c["oracle_class"], cases))
    ran = _model(run, ins, classes, groups, "nodes")
    return {nid: model.summarize(ran[nid], [x[0] for x in cases]) for nid, _, _, cases in groups}


def _sample(r):
    """The sample a node's contract was checked on (G2's basis): one generator, seed and size."""
    if "sample" in r:
        return r
    per = list(r.get("per_entry", {}).values())
    if not per:
        return {}
    gen = sorted({s["sample"]["generator"] for s in per})
    return {"sample": {"generator": gen[0] if len(gen) == 1 else gen, "seed": per[0]["sample"]["seed"],
                       "cases": sum(s["sample"]["cases"] for s in per)}}


def _e2e_rejects(e2e):
    bad = [f"{r}: {s['failures']} counterexample(s), e.g. {s['counterexamples'][:1]}"
           for r, s in e2e["roots_on_hotspot"].items() if s["status"] != "pass"]
    if e2e["compare_with_original"].get("unencodable"):
        bad.append(f"values of a type the harness cannot observe: {e2e['compare_with_original']['unencodable'][:3]}")
    if e2e["compare_with_original"]["status"] != "same":
        c = e2e["compare_with_original"]
        bad.append(f"differs from the original on {c['differences']} case(s), e.g. {c['examples'][:1]}")
    return bad


def _root_grades(run, e2e, compositional):
    """Effective grade of each root: the better of its end-to-end and compositional grade."""
    out = {}
    for rid, s in e2e["roots_on_hotspot"].items():
        g = grades.grade_of({"hotspot": s, "model": _model_of_root(e2e, rid),
                             "lean_universal": {"status": "proved"} if e2e["end_to_end_proof"].get("status") == "proved" else {}})
        out[rid] = grades.max_grade([g, compositional])
    return out


def write_hybrid(run, k, hashes, e2e, why):
    rec = {
        "k": k,
        "why": why,
        "base_jar": run.config["inputs"]["jar"]["sha256"],
        "javac": hotspot.java_version(),
        "jvm2lean": jvm2lean.pin()["commit"],
        "capabilities": jvm2lean.baseline_capabilities(enabled(run)),
        "classes": hashes,
        "gates": e2e,
    }
    run.write(f"hybrids/{k}.json", rec)


# ================================================================ decide

def depth(tree, nid):
    d = 0
    while tree["nodes"][nid]["parent"]:
        nid, d = tree["nodes"][nid]["parent"], d + 1
    return d


STATE_FORMAT = 2     # 2: lessons, nogoods and budgets keyed by contract content (§14.5)


def check_format(tree):
    if tree is not None and tree.get("format", 1) != STATE_FORMAT:
        raise SystemExit(f"this run's state has format {tree.get('format', 1)}; this architect reads format "
                         f"{STATE_FORMAT} (lessons and budgets moved from node ids to contract digests). "
                         f"Re-run it from `architect harvest` with its records, or use an older architect.")


PROTOCOL = "architect-steps-0.1"   # bump when a step's protocol (AGENTS.md / skills) changes


def dir_digest(d):
    files = sorted(os.path.relpath(os.path.join(dp, f), d) for dp, _, fs in os.walk(d) for f in fs
                   if f not in ("check.json", "meta.json", TAKEN))
    return canon.digest_obj({f: canon.sha256_text(canon.normalized_text(os.path.join(d, f))) for f in files})


def contract_key(run, tree, nid):
    """What lessons, nogoods and budgets are keyed by (§14.5): a digest of the contract's
    content (not its paths or node id), so they survive a withdrawal and follow the contract
    to whichever node carries it next."""
    n = tree["nodes"][nid]
    c = n["contract"]
    if c.get("kind") == "child":
        full = gates.content_digest(run.dir, c["lean"], c.get("depends", []), jvm2lean.pin(), ids=_ids(tree, nid))
    else:
        # the harvest's roots only: a wave adds roots to the root contract (extend), and the
        # root keeps its budget, lessons and nogoods across that (a nogood with fewer
        # obligations stays one with more)
        sts = run.roots()["statements"]
        full = canon.digest_obj({r: sts[r]["digest"] for r in c.get("statements", []) if "cases" not in sts[r]})
    return full[:16]


def lessons_of(run, tree, nid):
    return run.lessons(contract_key(run, tree, nid))


def nogoods(run, node, tree=None):
    """Digests of splits withdrawn at this contract (§14.5): never accepted again. A climb
    leaves one (with a lesson), a revisit for cost leaves one (without)."""
    les = lessons_of(run, tree or run.tree(), node)
    return {g["digest"] for g in les["nogoods"]}


def _ids(tree, nid):
    """The node ids a contract at nid may name and that are fixed once it exists: its own,
    its ancestors' and its siblings'. They are blanked in content digests."""
    par = tree["nodes"][nid]["parent"]
    sib = [c for c, v in tree["nodes"].items() if par and v["parent"] == par and v["status"] != "withdrawn"]
    return sorted(set(_ancestors(tree, nid)) | set(sib))


def split_digest(run, tree, node):
    """What a nogood names (§14.5): a split by its content, not by its child ids or file
    names, so the same split proposed again under new ids is still the same split. Node ids
    in the text (a namespace, a comment) are blanked first."""
    n = tree["nodes"][node]
    ids = sorted(set(_ancestors(tree, node)) | set(n["split"]["children"]))

    def content(paths):
        return sorted(canon.sha256_text(gates.id_free(canon.normalized_text(run.p(x)), ids)) for x in paths)
    n = tree["nodes"][node]
    kids = []
    for cid in n["split"]["children"]:
        ch = tree["nodes"][cid]
        k = ch["contract"]
        kids.append([gates.content_digest(run.dir, k["lean"], k.get("depends", []), jvm2lean.pin(), ids=_ids(tree, cid)),
                     sorted(ch["interface"]),
                     ch["impl"]["kind"], content(ch["impl"]["sources"]), content([k["cases"]]),
                     content(k["oracle_sources"])])
    return canon.digest_obj({"glue": content(n["glue"]["sources"]), "rewrites": n["glue"].get("rewrites", {}),
                             "children": sorted(kids)})


def node_scan(run, ins, tree, nid, classes=None):
    """The concern scan of the code under a node (§14.6). A node with new code (an adapter, a
    direct witness, a leaf) is scanned from every method of its classes and their nested
    classes, which are also live (instantiated); the old code they call is reached from
    there. A node still implemented by the old code is scanned from its interface."""
    n = tree["nodes"][nid]
    ix = dict(concerns.index(run.cache, ins["classes"]))
    if n["status"] == "frozen":          # a split (a revived one too): its glue and everything below
        own, rewritten = list(n["glue"]["classes"]), set()
        for d in subtree(tree, nid):
            v = tree["nodes"][d]
            if v["status"] == "frozen":       # glue classes, and the old methods its rewrites replace
                own += v["glue"]["classes"] if d != nid else []
                if v["glue"].get("rewrites"):
                    rewritten |= set(v["interface"])
            elif v["impl"]["kind"] != "old":
                own += v["impl"].get("classes", [])
        if classes is None:
            classes, _ = build(run, ins, tree)
        ix.update(concerns.index(run.cache, classes))
        live = concerns.with_nested(ix, own)
        starts = concerns.starts_of(ix, own) | rewritten
        inside = set(subtree(tree, nid))
        stop = {e for d in inside for e, m in _uses_of(tree, d).items() if m not in inside}
    elif n["impl"]["kind"] != "old" and n["impl"].get("classes"):
        if classes is None:
            classes, _ = build(run, ins, tree)
        ix.update(concerns.index(run.cache, classes))
        live = concerns.with_nested(ix, n["impl"]["classes"])
        starts = concerns.starts_of(ix, n["impl"]["classes"])
        stop = set(n["impl"].get("uses", {}))
    else:
        if classes is not None or tree["hybrid"]:
            classes = classes or build(run, ins, tree)[0]
            ix.update(concerns.index(run.cache, classes))
        live, starts, stop = [], set(n["interface"]), set()
    try:
        return concerns.scan(ix, starts, live, outside=run.boundary().get("types", []), stop=stop)
    except concerns.ScanError as e:
        raise Rejected("concerns", str(e))


def record_key(run, node, step, ins=None):
    """The key of a creative step (§16.4): a hash of every input its author is given: the
    protocol, the node's contract and interface, the lessons and nogoods of the node and of
    every ancestor, the concern scan, the withdrawn work it could keep, the settled entries it
    may call, and the jvm2lean pin."""
    tree = run.tree()
    n = tree["nodes"][node]
    path = [contract_key(run, tree, a) for a in _ancestors(tree, node)]
    book = {k: run.lessons(k) for k in path}
    scan = node_scan(run, ins or inputs(run), tree, node)
    callable_ = {e: c["node"] for e, c in settled_candidates(run, tree, node).items()}
    return canon.digest_obj({"protocol": PROTOCOL, "node": node, "step": step, "contract": path[0],
                             "interface": n["interface"], "impl": n["impl"],
                             "lessons": [[k, book[k]["lessons"], book[k]["nogoods"]] for k in path],
                             "concerns": scan, "reusable": reusable(tree, node) if step == "propose" else [],
                             "jvm2lean": jvm2lean.pin()["commit"],
                             # the settled entries it may call (§5.2a); absent when there are none,
                             # so keys stay as they were in a run where nothing is settled yet
                             **({"callable": callable_} if callable_ else {})})[:16]


STEPS = {"propose": "split", "implement": "leaf"}


def approved_digest(run, roots):
    """What an approval of roots.lock covers: the statements and their checks, the boundary,
    and the run's configuration (pinned inputs, seed, budget), all but the approval itself."""
    # the gate policy is covered too (so switching it needs a new approval); an absent policy
    # is the default, automatic
    cfg = dict(run.config, human_gate=gate_policy(run))
    return canon.digest_obj({"statements": roots["statements"], "oracle_class": roots["oracle_class"],
                             "observation_completeness": roots.get("observation_completeness"),
                             "boundary": run.boundary(), "run": cfg})


GATE_POLICIES = ("automatic", "signed-commit", "github-merge")
AUTOMATIC_BY = "architect"


def gate_policy(run):
    """Who approves a freeze (DESIGN.md §16.5). "automatic" (the default): architect itself,
    once every deterministic gate passed, recorded in roots.lock and the run log. The opt-in
    "signed-commit" and "github-merge" put a person's sign-off in front of the roots too."""
    return run.config.get("human_gate", "automatic")


def automatic(run):
    return gate_policy(run) == "automatic"


def decided_digest(run, roots):
    """What the harvest decided the roots on: the statements and their checks, the harvest's
    own input files (statements.json, evidence.json, observations.json), the boundary, the
    run's configuration (pinned inputs, seed, budget) and the jvm2lean pin, but not who
    approves."""
    return canon.digest_obj({"statements": {r: {k: v for k, v in st.items() if k != "tier"}
                                            for r, st in roots["statements"].items()},
                             "oracle_class": roots["oracle_class"], "jvm2lean": roots.get("jvm2lean"),
                             "observation_completeness": roots.get("observation_completeness"),
                             "boundary": run.boundary(),
                             "harvest": {f: canon.sha256_text(canon.normalized_text(run.p("harvest", f)))
                                         for f in ("statements.json", "evidence.json", "observations.json")
                                         if os.path.exists(run.p("harvest", f))},
                             "run": {k: v for k, v in run.config.items() if k != "human_gate"}})


def _inputs_now(run):
    """The inputs a harvest or an extension decided the roots on, kept in roots.lock so a
    later extension can tell an addition from a change: the boundary, run.json (but who
    approves), and each evidence entry by digest."""
    ev = canon.load(run.p("harvest", "evidence.json"), {"evidence": []})
    return {"boundary": {k: v for k, v in run.boundary().items() if k != "_doc"},
            "run": {k: v for k, v in run.config.items() if k != "human_gate"},
            "evidence": {e["id"]: canon.digest_obj(e) for e in ev["evidence"]}}


def boundary_changes(old, new):
    """How boundary.json `new` is more than `old` with additions: entries, types, exceptions
    and observers (of added types) may be added, nothing may be removed or changed."""
    probs = []
    for k in sorted((set(old) | set(new)) - {"_doc"}):
        if k in ("entries", "types", "exceptions", "observers"):
            gone = set(old.get(k, [])) - set(new.get(k, []))
            if gone:
                probs.append(f"boundary.json {k}: {sorted(gone)[:3]} removed")
        elif old.get(k) != new.get(k):
            probs.append(f"boundary.json {k} changed")
    new_types = set(new.get("types", [])) - set(old.get("types", []))
    for o in sorted(set(new.get("observers", [])) - set(old.get("observers", []))):
        if gates.method_key(o)[0] not in new_types:
            probs.append(f"observer {o}: an added observer must observe an added type (old values stay observed as before)")
    return probs


def extension_plan(run):
    """Whether the inputs changed since the roots were decided only by additions (DESIGN.md
    §16.5): new boundary entries, types, exceptions and observers (of new types), new
    evidence, new observations, and new root statements in new case groups that constrain
    only the new entries. Then the run may grow (`extend`); anything else is a change, which
    after split work stops the run. Returns (plan or None, problems)."""
    roots, probs = run.roots(), []
    if not roots or roots.get("status") != "approved" or "decided_inputs" not in roots:
        return None, ["roots.lock is not an approved harvest with its recorded inputs"]
    old = roots["decided_inputs"]
    if roots.get("jvm2lean") != jvm2lean.pin()["commit"]:
        probs.append("the jvm2lean pin moved")
    if {k: v for k, v in run.config.items() if k != "human_gate"} != old["run"]:
        probs.append("run.json changed")
    b_old, b_new = old["boundary"], {k: v for k, v in run.boundary().items() if k != "_doc"}
    probs += boundary_changes(b_old, b_new)
    ev = canon.load(run.p("harvest", "evidence.json"), {"evidence": []})
    now_ev = {e["id"]: canon.digest_obj(e) for e in ev["evidence"]}
    probs += [f"evidence {i} changed or was removed" for i, d in sorted(old["evidence"].items()) if now_ev.get(i) != d]
    obs = canon.load(run.p("harvest", "observations.json"), {})
    probs += [f"observations.json {k} changed or was removed" for k, v in sorted((roots.get("observation_completeness") or {}).items())
              if obs.get(k) != v]
    h = canon.load(run.p("harvest", "statements.json"))
    if h.get("oracle_class") != roots["oracle_class"]:
        probs.append("statements.json oracle_class changed")
    pin = jvm2lean.pin()
    old_cases = {stmt_cases(st) for st in roots["statements"].values()}
    for rid, st in sorted(roots["statements"].items()):
        now = h["roots"].get(rid)
        if now is None:
            probs.append(f"{rid}: removed from statements.json")
            continue
        g = h.get("groups", {}).get(now.get("group")) if now.get("group") else None
        same = ({k: now.get(k, [] if k == "depends" else None) for k in ("lean", "depends", "entries", "evidence", "oracle_sources")}
                == {k: st.get(k) for k in ("lean", "depends", "entries", "evidence", "oracle_sources")}
                and (g["cases"] if g else DEFAULT_CASES) == stmt_cases(st)
                and (g["oracle_class"] if g else roots["oracle_class"]) == st.get("oracle_class", roots["oracle_class"]))
        if not same:
            probs.append(f"{rid}: its entry in statements.json changed")
        if gates.statement_digest(run.dir, [st["lean"]] + st.get("depends", []), pin) != st["digest"]:
            probs.append(f"{rid}: its statement changed")
        if gates.check_digest(run.dir, st["oracle_sources"] + [stmt_cases(st)]) != st["check_digest"]:
            probs.append(f"{rid}: its executable check changed")
    new = sorted(r for r in h["roots"] if r not in roots["statements"] and r not in run.hidden_roots)
    new_entries = sorted(set(b_new["entries"]) - set(b_old["entries"]))
    if not new:
        probs.append("no new root statement: nothing to extend")
    groups = set()
    for rid in new:
        st = h["roots"][rid]
        g = h.get("groups", {}).get(st.get("group")) if st.get("group") else None
        if g is None:
            probs.append(f"{rid}: a root added by an extension belongs to a new group (statements.json groups)")
        elif g["cases"] in old_cases:
            probs.append(f"{rid}: its group's cases ({g['cases']}) already check older roots")
        else:
            groups.add(st["group"])
        outside = [e for e in st["entries"] if e not in new_entries]
        if outside:
            probs.append(f"{rid}: constrains entries the run already had ({outside[:2]}); an extension constrains only new ones")
    if len(groups) > 1:
        probs.append(f"one extension adds one group; these roots use {sorted(groups)}")
    covered = {e for r in new for e in h["roots"][r]["entries"]}
    if set(new_entries) - covered:
        probs.append(f"new entries without a root statement: {sorted(set(new_entries) - covered)[:3]}")
    added = {k: sorted(set(b_new.get(k, [])) - set(b_old.get(k, []))) for k in ("types", "exceptions", "observers")}
    return {"roots": new, "entries": new_entries, "boundary": {k: v for k, v in added.items() if v}}, probs


def roots_drift(run, roots):
    """How the roots' inputs differ from what the harvest decided them on: a statement file,
    its check, the boundary, run.json or the jvm2lean pin. Empty when nothing drifted."""
    out, pin = [], jvm2lean.pin()
    if roots.get("status") not in ("unapproved", "approved"):
        out.append("the harvest did not finish deciding the roots on the original")
    if roots.get("jvm2lean") != pin["commit"]:
        out.append(f"the jvm2lean pin moved ({str(roots.get('jvm2lean'))[:12]} to {pin['commit'][:12]})")
    for rid, st in sorted(roots["statements"].items()):
        if gates.statement_digest(run.dir, [st["lean"]] + st.get("depends", []), pin) != st["digest"]:
            out.append(f"{rid}: its statement changed")
        if gates.check_digest(run.dir, st["oracle_sources"] + [stmt_cases(st)]) != st["check_digest"]:
            out.append(f"{rid}: its executable check changed")
    if roots.get("decided_on") != decided_digest(run, roots):
        out.append("the roots were not decided on the current boundary.json and run.json")
    return out


def progressed(tree):
    """Has split or leaf work begun? From then on the roots may not change (§6.3)."""
    return bool(tree) and (len(tree["nodes"]) > 1 or any(n["status"] != "open" for n in tree["nodes"].values()))


def approve_how(run):
    if run.config.get("human_gate") == "github-merge":
        return ("review roots.lock; the agent prepares the approval (`architect approve roots --by NAME`) in a pull "
                "request touching only roots.lock, and the person signs off by squash-merging it on GitHub "
                "(the agent never merges it)")
    return "review roots.lock, then `architect approve roots --by NAME` and commit only roots.lock with `git commit -S`"


def human_gate(run, path, kind="roots"):
    """The run's human gate on one file, for the opt-in policies: a signed commit, or the
    merge of a pull request on GitHub (`human_gate: github-merge`, weaker: DESIGN.md §16.5)."""
    if gate_policy(run) == "github-merge":
        return gates.github_merge_gate(run.dir, path, kind)
    return gates.git_human_gate(run.dir, path, kind)


def roots_approved(run):
    roots = run.roots()
    a = roots.get("approval")
    if getattr(run, "replaying", False) and a:
        # a replay re-derives every step from the inputs and compares the end state; on the
        # way, an approval was made on inputs that have grown since, so it is not compared
        return True, "approved (replay of an approved run)"
    if not a or a.get("digest") != approved_digest(run, roots):
        return False, "roots.lock is not approved (or the statements, boundary or run.json changed after approval)"
    if automatic(run):
        if a.get("by") != AUTOMATIC_BY or a.get("policy") != "automatic":
            return False, "roots.lock: the approval on file was not made by architect's automatic policy"
        drift = roots_drift(run, roots)
        if drift:
            return False, "roots.lock: " + "; ".join(drift)
        log = run.log_entries()
        last_h = max((e["step"] for e in log if e.get("cmd") == "harvest"), default=None)
        logged = [e for e in log if e.get("cmd") == "approve" and e.get("digest") == a["digest"]
                  and last_h is not None and e["step"] > last_h]
        if not logged:
            return False, "roots.lock: the automatic approval is not in the run log after the last harvest"
        return True, f"approved automatically by architect (run log step {logged[-1]['step']}: every root holds on the original)"
    return human_gate(run, run.p("roots.lock"))


def legal(run, node):
    """Work may be checked or submitted only at an open node, once the roots are approved,
    and while the node has budget (DESIGN.md §16.8 layer 2)."""
    if not os.path.exists(run.p("roots.lock")):
        return "no roots.lock yet: run `architect harvest` first"
    ok, why = roots_approved(run)
    if not ok:
        return why
    check_format(run.tree())
    n = run.tree()["nodes"].get(node)
    if n is None or n["status"] != "open":
        return f"{node} is not an open node"
    mine = assigned(run)
    if mine and mine != node:
        return f"this worktree is assigned to {mine}, not {node}"
    b = run.budget()
    if b["used"].get(contract_key(run, run.tree(), node), 0) >= b["limit"]:
        return f"the budget of {node}'s contract is spent: the run stops there"
    return None


def decide(run):
    """The next step, as a pure function of the run directory. Returns a dict with
    "action" in: harvest, approve (automatic), extend (automatic), await-human (opt-in
    policies), replay, work, budget, done, error."""
    if not os.path.exists(run.p("roots.lock")):
        return {"action": "harvest", "why": "no roots.lock yet"}
    ok, why = roots_approved(run)
    if not ok:
        if not automatic(run):
            return {"action": "await-human", "file": "roots.lock", "why": why, "how": approve_how(run)}
        if progressed(run.tree()):
            r = run.roots()
            if r.get("status") == "unapproved" and r.get("decided_on") == decided_digest(run, r) \
                    and (run.log_entries() or [{}])[-1].get("cmd") == "extend":
                return {"action": "approve", "why": "the roots grown by the last extension are decided, not yet approved"}
            plan, probs = extension_plan(run)
            if plan and not probs:
                return {"action": "extend", "roots": plan["roots"], "entries": plan["entries"],
                        "why": f"{len(plan['roots'])} new root statement(s) over {len(plan['entries'])} new entries"}
            return {"action": "error", "why": f"{why}; the roots, boundary or run.json changed after split work began, "
                                              "and not only by additions (" + "; ".join(probs[:5]) + "), which nothing "
                                              "may do (§6.3): restore them from git, or start a new run"}
        if roots_drift(run, run.roots()):
            return {"action": "harvest", "why": f"{why}: decide the roots again on the current inputs"}
        return {"action": "approve", "why": why}
    tree, budget = run.tree(), run.budget()
    check_format(tree)
    new, lacking = evidence_offer(run)
    if lacking:
        return {"action": "error", "why": "this run uses jvm2lean gates that this machine lacks: " +
                "; ".join(f"{g} (missing {', '.join(m)})" for g, m in sorted(lacking.items())) +
                ". Run scripts/setup-jvm2lean.sh and set the variables it prints"}
    if new and not assigned(run):
        return {"action": "evidence", "gates": new,
                "why": f"jvm2lean's {', '.join(new)} can run here and this run does not use it yet: "
                       "gather its evidence for the current state (grades only rise)"}
    mine = assigned(run)
    open_nodes = sorted((n for n, v in tree["nodes"].items() if v["status"] == "open" and (not mine or n == mine)),
                        key=lambda n: (depth(tree, n), n))
    if not open_nodes:
        if target.adopted(run)[0] is not None and not mine:
            return _target_decision(run)
        return {"action": "done", "why": "every node is a leaf or decomposed: no old code is left behind the boundary slice"}
    waiting, spent = [], []
    ins = inputs(run)
    for nid in open_nodes:
        if budget["used"].get(contract_key(run, tree, nid), 0) >= budget["limit"]:
            spent.append(nid)
            continue
        for st in ("propose", "implement"):
            k = record_key(run, nid, st, ins)
            if os.path.isdir(run.p("nodes", nid, "records", k)):
                return {"action": "replay", "node": nid, "step": st, "record": f"nodes/{nid}/records/{k}"}
        waiting.append(nid)
    if waiting:
        # open nodes are independent (§15.2): every one is a legal action, and a coding agent
        # may hand each to a subagent in its own worktree (§16.8). The first is the default.
        actions = []
        for n in waiting:
            les = lessons_of(run, tree, n)
            actions.append({"node": n, "steps": ["propose", "implement"],
                            "contract": tree["nodes"][n]["contract"], "interface": tree["nodes"][n]["interface"],
                            "impl": tree["nodes"][n]["impl"], "lessons": les["lessons"],
                            "nogoods": [g["digest"] for g in les["nogoods"]],
                            "concerns": node_scan(run, ins, tree, n)["concerns"],
                            "reusable": reusable(tree, n),
                            "callable": {e: c["node"] for e, c in settled_candidates(run, tree, n).items()},
                            "workdir": f"nodes/{n}/work/",
                            "how": f"write nodes/{n}/work/proposal.json (kind split = propose, leaf = implement; "
                                   f"see AGENTS.md), then `architect submit {n} propose|implement`"})
        return dict(actions[0], action="work", open=waiting, actions=actions)
    return {"action": "budget", "nodes": spent, "why": "re-decomposition budget spent: the run stops here (DESIGN.md §14.5)"}


# ================================================================ worktrees for siblings (§16.8)

ASSIGNMENT = ".architect-assigned.json"     # in a worktree's run directory; never committed
TAKEN = ".taken-from.json"                  # in a work directory filled by `submit --from`


def assigned(run):
    a = canon.load(run.p(ASSIGNMENT))
    return a["node"] if a else None


def _git(cwd, *a):
    import subprocess
    r = subprocess.run(["git", "-C", cwd, *a], capture_output=True, text=True)
    if r.returncode:
        raise Rejected("state", f"git {' '.join(a)}: {r.stderr.strip()}")
    return r.stdout.strip()


def assign(run, node, worktree):
    """A git worktree at the run's committed state, for one open node. The hook and `legal`
    there allow work on that node only. Its result comes back with `submit --from`, so the
    commits that change state stay serial, in this checkout."""
    _not_in_worktree(run)
    why = legal(run, node)
    if why:
        raise Rejected("state", why)
    top = os.path.realpath(_git(run.dir, "rev-parse", "--show-toplevel"))
    if _git(run.dir, "status", "--porcelain", "--", ".", ":!nodes/*/work"):
        raise Rejected("state", "the run directory has uncommitted changes: commit the state before assigning work")
    wt = os.path.abspath(worktree)
    _git(run.dir, "worktree", "add", "--detach", wt, "HEAD")
    rd = os.path.join(wt, os.path.relpath(run.dir, top))
    canon.dump(os.path.join(rd, ASSIGNMENT), {"node": node, "contract": contract_key(run, run.tree(), node),
                                              "from": _git(run.dir, "rev-parse", "HEAD")})
    return {"result": "assigned", "node": node, "worktree": wt, "run": rd}


def take_work(run, node, src):
    """Copy a node's work from a worktree (its root, its run directory, or the work directory
    itself) into this run's nodes/<node>/work/, ready for `submit`."""
    src = os.path.abspath(src)
    cands = [src, os.path.join(src, "nodes", node, "work")]
    try:
        top = os.path.realpath(_git(run.dir, "rev-parse", "--show-toplevel"))
        cands.append(os.path.join(src, os.path.relpath(run.dir, top), "nodes", node, "work"))
    except Rejected:
        pass
    w = next((c for c in cands if os.path.exists(os.path.join(c, "proposal.json"))), None)
    if w is None:
        raise Rejected("syntax", f"no proposal.json for {node} under {src}")
    a = canon.load(os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(w))), ASSIGNMENT))
    if a and a["node"] != node:
        raise Rejected("state", f"that worktree is assigned to {a['node']}, not {node}")
    dst = run.p("nodes", node, "work")
    if os.path.realpath(w) != os.path.realpath(dst):
        if os.path.isdir(dst) and os.listdir(dst) and dir_digest(dst) != dir_digest(w):
            taken = canon.load(os.path.join(dst, TAKEN))
            if not (taken and taken["from"] == os.path.realpath(w) and taken["digest"] == dir_digest(dst)):
                raise Rejected("state", f"nodes/{node}/work/ here holds work that did not come from {w}; "
                                        f"move it away first (it is not overwritten)")
        shutil.rmtree(dst, ignore_errors=True)
        shutil.copytree(w, dst, ignore=shutil.ignore_patterns("check.json", TAKEN))
        canon.dump(os.path.join(dst, TAKEN), {"from": os.path.realpath(w), "digest": dir_digest(dst)})
    return dst


# ================================================================ harvest (§5.1)

@_step
def harvest(run):
    ins = inputs(run)
    h = canon.load(run.p("harvest", "statements.json"))
    ev = canon.load(run.p("harvest", "evidence.json"))
    boundary = run.boundary()
    results = {"evidence": gates.evidence(ev["evidence"], _source_roots(run, ins))}
    pin = jvm2lean.pin()
    ev_ids = {e["id"] for e in ev["evidence"]}
    subject = gates.subject_class_names(ins["classes"])
    allowed = {t.split(".")[-1] for t in boundary["types"]}
    statements, problems = {}, list(results["evidence"]["violations"])
    problems += [f"boundary.json: exception type {e} is not one of its types" for e in boundary.get("exceptions", [])
                 if e not in boundary["types"]]
    problems += [f"boundary.json: exception type {e} is not a Throwable" for e in boundary.get("exceptions", [])
                 if not hotspot.is_throwable(ins["classes"], e)]
    rids = sorted(r for r in h["roots"] if r not in run.hidden_roots)
    # what no root names, no gate looks at: any later code could change it unseen
    bare = sorted(set(boundary["entries"]) - {e for r in rids for e in h["roots"][r]["entries"]})
    problems += [f"boundary.json: entry {e} has no root statement" for e in bare]
    statements, more, lean_files = _statements(run, h, rids, boundary, ev_ids, allowed, subject, pin)
    problems += more
    results["forbid"] = gates.forbid(sorted(set(lean_files)), run.dir)
    problems += results["forbid"]["violations"]
    if problems:
        raise Rejected("harvest", problems)
    if os.path.isdir(run.p("hybrids")):
        # a harvest starts the run over at hybrid 0: hybrids of an earlier extension go
        for f in os.listdir(run.p("hybrids")):
            os.remove(run.p("hybrids", f))
    roots = {"status": "deciding", "digest_kind": "source-closure-v1", "jvm2lean": pin["commit"],
             "oracle_class": h["oracle_class"], "statements": statements,
             **_groups_of(h, statements),
             "observation_completeness": canon.load(run.p("harvest", "observations.json"), {}),
             "channels": boundary.get("channels", {}),
             "harvest_gates": {"evidence": results["evidence"]["entries"], "forbid": results["forbid"]["status"],
                               "elaborate_statement": gates.lean_gate("elaborate_statement")}}
    run.write("roots.lock", roots)
    # decide each statement against the original program Q0 (§5.1 step 3)
    tree = {"format": STATE_FORMAT, "seed": run.config["seed"], "hybrid": 0, "nodes": {ROOT_NODE: {
        "parent": None, "interface": boundary["entries"], "status": "open",
        "contract": {"kind": "root", "statements": sorted(statements)},
        "impl": {"kind": "old", "sources": [], "classes": []}}}}
    classes, hashes = build(run, ins, tree)
    e2e = end_to_end(run, ins, tree, classes)
    refuted = {r: s["counterexamples"] for r, s in e2e["roots_on_hotspot"].items() if s["status"] != "pass"}
    vacuous = [r for r, s in e2e["roots_on_hotspot"].items() if hotspot.pinned(s) == 0] + \
        _unchecked(run, ins, boundary["entries"])
    e2e["prove_on_original"] = gates.lean_gate("prove_on_original")
    if refuted or vacuous:
        os.remove(run.p("roots.lock"))
        raise Rejected("decide-on-original", {"refuted on HotSpot (a wrong statement, or a bug in the original: correct the statement, or state the bug as the original behaves, §9.1)": refuted,
                                              "vacuous (no sampled case meets the hypotheses, §7.2)": vacuous})
    rg = _root_grades(run, e2e, "G1")
    for rid in statements:
        statements[rid]["tier"] = "theorem" if rg[rid] == "G4" else "check"
    run.write("tree.lock", tree)
    write_hybrid(run, 0, hashes, e2e, "the original program")
    gl = {"obligations": {f"root:{r}": {"node": ROOT_NODE, "kind": "root", "grade": g,
                                         "basis": _root_basis(e2e, r, g), "gates": _gate_states(e2e, r)} for r, g in rg.items()},
          "retired": {}}
    if enabled(run):
        gl["evidence_gates"] = enabled(run)      # a harvest again keeps the gates the run uses
        if model_slice(run):
            gl["model_slice"] = model_slice(run)
    run.write("grades.lock", gl)
    run.write("budget.json", {"limit": run.config.get("budget_per_node", 3), "used": {}})   # nothing used before split work
    step = run.log({"cmd": "harvest", "roots": sorted(statements), "grades": rg, "hybrid": 0})
    # decided only once the harvest is in the log: a crash before this leaves "deciding"
    roots["status"] = "unapproved"
    roots["decided_on"] = decided_digest(run, roots)
    roots["decided_inputs"] = _inputs_now(run)
    run.write("roots.lock", roots)
    if automatic(run) and not getattr(run, "replaying", False):
        approve_roots(run, AUTOMATIC_BY)      # a replay approves where the log says it did
    return step


def _unchecked(run, ins, entries):
    """The entries no root case exercises within the hypotheses: a root may name an entry that
    its case spec never calls. (An entry whose every admitted case is left open, such as a
    hashCode, is a choice its oracle states; `min_nonfree` of a target design reports it.)"""
    counts = entry_counts(run, ins)
    return [f"{e}: no root case of this entry meets the hypotheses" for e in sorted(entries)
            if not any(counts.get(e, {}).get(k) for k in ("ok", "fail", "free"))]


def _statements(run, h, rids, boundary, ev_ids, allowed, subject, pin):
    """roots.lock entries for the root statements `rids` of harvest/statements.json, with the
    harvest's gates on each (files, entries, evidence ids, mentions). A root of a group
    (statements.json `groups`) is checked on that group's cases with its oracle class."""
    statements, problems, lean_files = {}, [], []
    groups = h.get("groups", {})
    for rid in rids:
        st = h["roots"][rid]
        files, imp = gates.statement_files(run.dir, st)
        problems += imp
        lean_files += [run.p(f) for f in files]
        for e in st["entries"]:
            if e not in boundary["entries"]:
                problems.append(f"{rid}: entry {e} is not in boundary.json")
        for e in st["evidence"]:
            if e not in ev_ids:
                problems.append(f"{rid}: cites unknown evidence {e}")
        m = gates.mentions(run.dir, files, allowed, subject)
        problems += m["violations"]
        g = groups.get(st["group"]) if st.get("group") else None
        if st.get("group") and g is None:
            problems.append(f"{rid}: unknown group {st['group']}")
        cases = g["cases"] if g else DEFAULT_CASES
        statements[rid] = {
            "lean": st["lean"], "depends": st.get("depends", []), "entries": st["entries"],
            "evidence": st["evidence"], "oracle_sources": st["oracle_sources"],
            **({"cases": g["cases"], "oracle_class": g["oracle_class"]} if g else {}),
            "digest": gates.statement_digest(run.dir, files, pin),
            "check_digest": gates.check_digest(run.dir, st["oracle_sources"] + [cases]),
        }
    return statements, problems, lean_files


def _groups_of(h, statements, before=()):
    """roots.lock `case_groups`: the groups `before`, then those these statements use that
    are new, by name (statements.json `groups`)."""
    out = list(before)
    have = {g["cases"] for g in out}
    for name in sorted(h.get("groups", {})):
        g = h["groups"][name]
        if g["cases"] not in have and any(st.get("cases") == g["cases"] for st in statements.values()):
            out.append({"cases": g["cases"], "oracle_class": g["oracle_class"]})
            have.add(g["cases"])
    return {"case_groups": out} if out else {}


@_step
def extend(run):
    """Grow the run (DESIGN.md §16.5): the root statements a new wave adds, over new boundary
    entries, are gated like a harvest's, decided on the original program and on the current
    hybrid, and become a new open child of N0 (or join N0's own contract while N0 is still
    open). Earlier roots, contracts and code are untouched. Then architect approves the grown
    roots. Rejected and unchanged if any new root fails on either program."""
    plan, probs = extension_plan(run)
    if probs or not plan:
        raise Rejected("extend", probs or ["nothing to extend"])
    ins = inputs(run)
    pin = jvm2lean.pin()
    h = canon.load(run.p("harvest", "statements.json"))
    ev = canon.load(run.p("harvest", "evidence.json"))
    boundary = run.boundary()
    evid = gates.evidence(ev["evidence"], _source_roots(run, ins))
    problems = list(evid["violations"])
    problems += [f"boundary.json: exception type {e} is not one of its types" for e in boundary.get("exceptions", [])
                 if e not in boundary["types"]]
    problems += [f"boundary.json: exception type {e} is not a Throwable" for e in boundary.get("exceptions", [])
                 if not hotspot.is_throwable(ins["classes"], e)]
    allowed = {t.split(".")[-1] for t in boundary["types"]}
    new_st, more, lean_files = _statements(run, h, plan["roots"], boundary, {e["id"] for e in ev["evidence"]},
                                           allowed, gates.subject_class_names(ins["classes"]), pin)
    problems += more
    problems += gates.forbid(sorted(set(lean_files)), run.dir)["violations"]
    if problems:
        raise Rejected("extend", problems)
    old_roots, tree = run.roots(), run.tree()
    n0 = tree["nodes"][ROOT_NODE]
    if n0["status"] not in ("open", "frozen"):
        raise Rejected("extend", f"{ROOT_NODE} is {n0['status']}: new entries need an open root or a split one")
    roots = canon.json.loads(canon.json.dumps(old_roots))
    roots.pop("approval", None)
    roots["statements"].update(new_st)
    roots.update(_groups_of(h, new_st, old_roots.get("case_groups", [])))
    roots["observation_completeness"] = canon.load(run.p("harvest", "observations.json"), {})
    roots["harvest_gates"] = dict(roots.get("harvest_gates", {}), evidence=evid["entries"])
    roots["status"] = "deciding"
    run.write("roots.lock", roots)
    try:
        # decide the new roots on the original program (§5.1 step 3) ...
        t0 = {"format": STATE_FORMAT, "seed": run.config["seed"], "hybrid": 0, "nodes": {ROOT_NODE: dict(
            n0, status="open", impl={"kind": "old", "sources": [], "classes": []})}}
        t0["nodes"][ROOT_NODE].pop("split", None)
        t0["nodes"][ROOT_NODE].pop("glue", None)
        c0, _ = build(run, ins, t0)
        e0 = end_to_end(run, ins, t0, c0)
        refuted = {r: e0["roots_on_hotspot"][r]["counterexamples"] for r in plan["roots"]
                   if e0["roots_on_hotspot"][r]["status"] != "pass"}
        vacuous = [r for r in plan["roots"] if hotspot.pinned(e0["roots_on_hotspot"][r]) == 0] + \
            _unchecked(run, ins, plan["entries"])
        if refuted or vacuous:
            raise Rejected("decide-on-original", {"refuted on HotSpot (§9.1)": refuted, "vacuous (§7.2)": vacuous})
        t, _ = target.adopted(run)
        if t is not None:
            # the spec goals of the target (§17.2): each new entry pinned on enough cases
            spec, _ = spec_goals(run, ins, t, plan["entries"])
            bad = [g for g in spec if not g["met"]]
            if bad:
                raise Rejected("target", [f"{g['goal']}: " + "; ".join(g["detail"][:5]) for g in bad])
        # ... and on the current hybrid, where every root must still hold and nothing differ
        classes, hashes = build(run, ins, tree)
        e2e = end_to_end(run, ins, tree, classes)
        bad = _e2e_rejects(e2e)
        if bad:
            raise Rejected("end-to-end", bad)
    except BaseException:
        run.write("roots.lock", old_roots)
        raise
    tree = canon.json.loads(canon.json.dumps(tree))
    n0 = tree["nodes"][ROOT_NODE]
    n0["interface"] = sorted(set(n0["interface"]) | set(plan["entries"]))
    gl = canon.json.loads(canon.json.dumps(run.grades()))
    cid = None
    # the root's contract is every root, whatever N0's state: if N0's split is withdrawn later,
    # it reopens with the grown roots (its key, and so its budget and lessons, stay the same)
    n0["contract"]["statements"] = sorted(set(n0["contract"]["statements"]) | set(plan["roots"]))
    if n0["status"] == "frozen":
        # a new subsystem of the split root, carrying the new roots as its contract
        cid = f"N{max(int(k[1:]) for k in tree['nodes']) + 1}"
        sts = [new_st[r] for r in plan["roots"]]
        lean = sts[0]["lean"]
        k = {"kind": "child", "lean": lean,
             "depends": sorted({f for st in sts for f in [st["lean"]] + st["depends"]} - {lean}),
             "cases": sts[0]["cases"], "oracle_sources": sorted({f for st in sts for f in st["oracle_sources"]}),
             "oracle_class": sts[0]["oracle_class"], "statements": list(plan["roots"])}
        # the contract is every statement listed (lean is the first, the rest are among its
        # depends): a proof of it proves each of them
        k["digest"] = gates.statement_digest(run.dir, _contract_files(k), pin)
        k["check_digest"] = gates.check_digest(run.dir, k["oracle_sources"] + [k["cases"]])
        tree["nodes"][cid] = {"parent": ROOT_NODE, "interface": list(plan["entries"]), "status": "open",
                              "contract": k, "impl": {"kind": "old", "sources": [], "classes": []},
                              "extension": list(plan["roots"])}
        n0["split"]["children"] = n0["split"]["children"] + [cid]
        r = _check_contract_on_hotspot(run, ins, tree, cid, classes)
        if r["status"] != "pass":
            run.write("roots.lock", old_roots)
            raise Rejected("realizability", {cid: r["vacuous"] or {e: x["counterexamples"] for e, x in r["per_entry"].items()
                                                                     if x["status"] != "pass"}})
        sc = node_scan(run, ins, tree, cid, classes)
        net = concerns.network(sc["concerns"])
        tree["nodes"][cid]["extension_scan"] = {"version": concerns.VERSION, "concerns": sorted(sc["concerns"]), "network": net}
        m = _model_node(run, ins, tree, cid, classes)
        g = grades.grade_of({"hotspot": r, "model": m, "lean_universal": gates.lean_gate("prove_contract")})
        if net:
            g = "G1"        # jvm2lean's proof machine cannot run socket I/O (gap G-9): unverified
        gl["obligations"][f"realizability:{cid}:{canon.digest_obj(tree['nodes'][cid]['impl'])[:12]}"] = {
            "node": cid, "kind": "realizability", "grade": g, "basis": grades.basis_of(g, {"hotspot": _sample(r)}),
            **({"unverified": {"network": net, "gap": concerns.NETWORK_GAP, "issues": jvm2lean.issue_links([concerns.NETWORK_ISSUE])}} if net else {}),
            "gates": {"hotspot": r["status"], "model": m["status"],
                      "lean": gates.lean_gate("prove_contract")["status"]}}
    k_new = tree["hybrid"] + 1
    tree["hybrid"] = k_new
    _update_roots(run, gl, e2e, tree)
    for rid in plan["roots"]:
        roots["statements"][rid]["tier"] = "theorem" if gl["obligations"][f"root:{rid}"]["grade"] == "G4" else "check"
    try:
        _ratchet_or_reject(run, gl)
    except Rejected:
        run.write("roots.lock", old_roots)
        raise
    run.write("tree.lock", tree)
    run.write("grades.lock", gl)
    write_hybrid(run, k_new, hashes, e2e, f"extension by {', '.join(plan['roots'])}")
    step = run.log({"cmd": "extend", "roots": list(plan["roots"]), "entries": list(plan["entries"]),
                    "boundary": plan["boundary"], "node": cid, "hybrid": k_new})
    roots["status"] = "unapproved"
    roots["decided_on"] = decided_digest(run, roots)
    roots["decided_inputs"] = _inputs_now(run)
    run.write("roots.lock", roots)
    out = {"roots": list(plan["roots"]), "entries": len(plan["entries"]), "node": cid, "hybrid": k_new, "step": step}
    if automatic(run) and not getattr(run, "replaying", False):
        out["approval"] = approve_roots(run, AUTOMATIC_BY)
    return out


@_step(inputs=True)
def grow(run, src):
    """Bring a wave (a directory with wave.json, written by the driving agent) into the run:
    its files are copied to harvest/waves/<name>/, and boundary.json and harvest/'s
    statements, evidence and observations gain its additions, by this code only, never by
    hand. Then `extend` decides and approves the grown roots. If the extension is rejected,
    every file is put back as it was. See AGENTS.md for wave.json."""
    _not_in_worktree(run)
    w = canon.load(os.path.join(src, "wave.json"))
    if w is None:
        raise Rejected("syntax", f"no wave.json in {src}")
    name = w.get("name", "")
    if not re.fullmatch(r"W[0-9]+[a-z]?", name):
        raise Rejected("syntax", f"wave name {name!r}: W<number>")
    ok, why = roots_approved(run)
    if not ok:
        raise Rejected("state", f"a wave grows an approved run ({why})")
    d = decide(run)
    if d["action"] in ("budget", "error"):
        raise Rejected("state", f"a run that stopped ({d['action']}: {d.get('why', '')}) does not grow")
    dest_rel = f"harvest/waves/{name}"
    if os.path.exists(run.p(dest_rel)):
        raise Rejected("syntax", f"{dest_rel} exists: a wave is added once")
    pre = lambda x: f"{dest_rel}/{_inside(x)}"
    shutil.copytree(src, run.p(dest_rel), ignore=shutil.ignore_patterns("wave.json", "check.json"))
    b = canon.load(run.p("boundary.json"))
    for k in ("entries", "types", "observers", "exceptions"):
        add = [x for x in w.get("boundary", {}).get(k, []) if x not in b.get(k, [])]
        if add:
            b[k] = list(b.get(k, [])) + sorted(set(add))
    canon.dump(run.p("boundary.json"), b)
    h = canon.load(run.p("harvest", "statements.json"))
    g = w["group"]
    h.setdefault("groups", {})[name] = {"oracle_class": g["oracle_class"], "cases": pre(g["cases"])}
    for rid, st in sorted(w["roots"].items()):
        if rid in h["roots"]:
            raise Rejected("syntax", f"{rid} exists already")
        h["roots"][rid] = {"lean": pre(st["lean"]), "depends": [x if x.startswith("harvest/") else pre(x) for x in st.get("depends", [])],
                           "entries": st["entries"], "evidence": st["evidence"],
                           "oracle_sources": [pre(x) for x in st["oracle_sources"]], "group": name}
    canon.dump(run.p("harvest", "statements.json"), h)
    ev = canon.load(run.p("harvest", "evidence.json"))
    have = {e["id"] for e in ev["evidence"]}
    for e in w.get("evidence", []):
        if e["id"] in have:
            raise Rejected("syntax", f"evidence {e['id']} exists already")
    ev["evidence"] = ev["evidence"] + w.get("evidence", [])
    canon.dump(run.p("harvest", "evidence.json"), ev)
    obs = canon.load(run.p("harvest", "observations.json"), {})
    for k, v in w.get("observations", {}).items():
        if k in obs:
            raise Rejected("syntax", f"observations.json already has {k!r}")
        obs[k] = v
    canon.dump(run.p("harvest", "observations.json"), obs)
    run.config = canon.load(run.p("run.json"))
    return extend(run)


def _gate_states(e2e, rid):
    return {"hotspot": e2e["roots_on_hotspot"][rid]["status"],
            "model": _model_of_root(e2e, rid)["status"],
            "lean": e2e["end_to_end_proof"]["status"]}


def _own_grade(o):
    """An obligation's grade from its own recorded gate results."""
    st = o.get("gates", {})
    if o.get("unverified"):
        return "G1"         # e.g. network I/O, which jvm2lean cannot prove today (§16.9)
    return grades.grade_of({"hotspot": {"status": st.get("hotspot")}, "model": {"status": st.get("model")},
                            "lean_universal": {"status": st.get("lean")}})


def _capped(gl, own):
    """Grades with the cap of §8.2a: an obligation whose code calls settled entries is graded
    no higher than each entry's own evidence, which is the better of (a) the minimum grade of
    the obligations of the entry's subtree and (b) the end-to-end grade of each root statement
    that pins it. Missing evidence counts as G1. Callers form no cycle (§5.2a)."""
    obs, memo = gl["obligations"], {}

    def cap(k):
        if k in memo:
            return memo[k]
        memo[k] = own[k]
        g = own[k]
        for u in obs[k].get("uses", {}).values():
            sub = grades.min_grade(cap(x) if x in obs else "G1" for x in u["relies_on"] if not x.startswith("root:"))
            rs = [own[x] if x in obs else "G1" for x in u["relies_on"] if x.startswith("root:")]
            callee = grades.min_grade(grades.max_grade([r, sub]) for r in rs) if rs else sub
            g = grades.min_grade([g, callee])
        memo[k] = g
        return g
    return {k: cap(k) for k in obs}


def regrade(gl):
    """Every grade recomputed from the gate results recorded with it (what CI checks): a
    grade is a function of evidence, never a number someone wrote. An obligation that calls
    settled entries is capped by their grades (§8.2a). Root grades are the better of their
    end-to-end grade and the minimum of the tree's other live obligations."""
    own = {k: _own_grade(o) for k, o in gl["obligations"].items()}
    capped = _capped(gl, own)
    live = [capped[k] for k, o in gl["obligations"].items() if o["kind"] != "root"]
    compositional = grades.compositional(live)
    return {k: (grades.max_grade([own[k], compositional]) if o["kind"] == "root" else capped[k])
            for k, o in gl["obligations"].items()}


@_step
def approve_roots(run, by):
    """Record the approval of roots.lock: who approved, under which policy, and what (the
    digest of the statements, their checks, the boundary and run.json). Under the automatic
    policy architect approves only an unprogressed run whose roots all hold on the original
    (the harvest rejects any other), and logs the approval, so it cannot be hand-written."""
    roots = run.roots()
    policy = gate_policy(run)
    if policy == "automatic":
        if by != AUTOMATIC_BY:
            raise Rejected("state", f"this run approves automatically (human_gate automatic): the approver is {AUTOMATIC_BY}")
        if roots is None or run.tree() is None:
            raise Rejected("state", "no harvest to approve: run `architect run`")
        log = run.log_entries()
        if progressed(run.tree()) and not (log and log[-1].get("cmd") == "extend"):
            raise Rejected("state", "split work has begun: the roots can no longer be re-approved (§6.3), "
                                    "except right after an extension")
        drift = roots_drift(run, roots)
        if drift:
            raise Rejected("state", "the roots must be decided again before approval: " + "; ".join(drift))
        if not any(e.get("cmd") == "harvest" for e in log):
            raise Rejected("state", "the run log has no harvest")
    a = {"by": by, "policy": policy, "digest": approved_digest(run, roots),
         "statements": {r: s["digest"] for r, s in sorted(roots["statements"].items())}}
    roots["approval"] = a
    roots["status"] = "approved"
    run.write("roots.lock", roots)
    if policy == "automatic":
        a = dict(a, step=run.log({"cmd": "approve", "what": "roots", **a}))
    return a


# ================================================================ check (§5.2–5.4, §14.6)

def _load_proposal(run, d):
    p = canon.load(os.path.join(d, "proposal.json"))
    if p is None:
        raise Rejected("syntax", f"no proposal.json in {run.rel(d)}")
    return p, d, run.rel(d)


def _inside(x):
    if not isinstance(x, str) or ".." in x.split("/") or x.startswith("/") or not x:
        raise Rejected("syntax", f"path {x!r} leaves the proposal")
    return x


def _candidate_tree(run, node, p, rel, reuse_ok=False, survive=True):
    """The tree as it would be after freezing this split, with paths into the proposal."""
    for x in p["glue"]["sources"] + p["oracle"]["sources"]:
        _inside(x)
    for c in p["children"].values():
        for x in [c["contract"]["lean"], c["contract"]["cases"]] + c["witness"]["sources"]:
            _inside(x)
    tree = canon.json.loads(canon.json.dumps(run.tree()))
    n = tree["nodes"][node]
    n["status"] = "frozen"
    n.pop("vetoed", None)
    n["glue"] = {"sources": [f"{rel}/{s}" for s in p["glue"]["sources"]], "classes": p["glue"]["classes"],
                 "rewrites": p["glue"].get("rewrites", {})}
    n["split"] = {"children": sorted(p["children"])}
    for cid, c in sorted(p["children"].items()):
        if cid in tree["nodes"] and not reuse_ok:
            raise Rejected("syntax", f"child id {cid} is already used")
        tree["nodes"][cid] = {
            "parent": node, "interface": c["interface"], "status": "open",
            "contract": {"kind": "child", "lean": f"{rel}/{c['contract']['lean']}",
                         "depends": [_runrel(rel, x) for x in c["contract"].get("depends", [])],
                         "cases": f"{rel}/{c['contract']['cases']}",
                         "oracle_sources": [f"{rel}/{x}" for x in p["oracle"]["sources"]],
                         "oracle_class": p["oracle"]["class"]},
            "impl": {"kind": c["witness"]["kind"], "sources": [f"{rel}/{s}" for s in c["witness"]["sources"]],
                     "classes": c["witness"]["classes"]}}
    if survive:
        _survive(run, tree, node, p)
    return tree


def _idkey(nid):
    """Node ids in numeric order (N2 before N10)."""
    m = re.fullmatch(r"(\D*)(\d+)", nid)
    return (m.group(1), int(m.group(2))) if m else (nid, -1)


def _under(tree, nid):
    """The nodes whose parent chain (as it stands, withdrawn ones included) passes nid."""
    under = set()
    for w, v in tree["nodes"].items():
        x = v["parent"]
        while x and x != nid:
            x = tree["nodes"][x]["parent"]
        if x == nid:
            under.add(w)
    return under


def _revivable(tree, under):
    return [w for w in sorted(under, key=_idkey)
            if tree["nodes"][w]["status"] == "withdrawn" and tree["nodes"][w].get("withdrawn_from") in ("leaf", "frozen")
            and not tree["nodes"][w].get("revived_as") and tree["nodes"][w]["contract"].get("kind") == "child"]


def reusable(tree, nid):
    """Finished work below nid that a split of nid can keep (§14.4): withdrawn leaves and
    splits, with the contract files a child must reuse verbatim to inherit them."""
    return [{"node": w, "was": v["withdrawn_from"], "interface": v["interface"],
             "contract": [v["contract"]["lean"]] + v["contract"].get("depends", [])}
            for w in _revivable(tree, _under(tree, nid)) for v in [tree["nodes"][w]]]


def survivor(run, tree, node, cid, taken=()):
    """The withdrawn node below `node` whose work a new child `cid` inherits (§14.4): one with
    the same contract (by content, ids blanked) and the same interface, that was a leaf or a
    frozen split when it was withdrawn, and whose split is not a nogood at that contract. The
    lowest id (numerically) wins; none if the child asks to start fresh."""
    c = tree["nodes"][cid]
    if c.get("fresh"):
        return None
    try:
        key = contract_key(run, tree, cid)
    except OSError:
        return None
    bad = {g["digest"] for g in run.lessons(key)["nogoods"]}
    for w in _revivable(tree, _under(tree, node)):
        v = tree["nodes"][w]
        if w == cid or sorted(v["interface"]) != sorted(c["interface"]) \
                or set(subtree_withdrawn(tree, w)) & set(taken):
            continue        # each piece of work comes back once: not inside, nor around, one already taken
        if v["withdrawn_from"] == "frozen" and v.get("split", {}).get("digest") in bad:
            continue
        if contract_key(run, tree, w) == key:
            return w
    return None


def _survive(run, tree, node, p):
    """Give each new child the work of a withdrawn node with the same contract: its leaf, or
    its whole frozen subtree, which is revived under the new child (§14.4). The gates of the
    split then run on the hybrid with that work in it, as on any other, and every revived
    split is checked against the nogoods and lessons again (`_revived_lessons`)."""
    taken = set()
    for cid in sorted(p["children"], key=_idkey):
        if p["children"][cid].get("fresh"):
            tree["nodes"][cid]["fresh"] = True
            continue
        w = survivor(run, tree, node, cid, taken)
        if w is None:
            continue
        taken |= set(subtree_withdrawn(tree, w))
        old, c = tree["nodes"][w], tree["nodes"][cid]
        old["revived_as"] = cid
        c["survived_from"] = w
        c["impl"] = canon.json.loads(canon.json.dumps(old["impl"]))
        if old["withdrawn_from"] == "leaf":
            c["status"] = "leaf"
            continue
        c["status"] = "frozen"
        c["glue"] = canon.json.loads(canon.json.dumps(old["glue"]))
        c["split"] = canon.json.loads(canon.json.dumps(old["split"]))
        for d in subtree_withdrawn(tree, w)[1:]:
            v = tree["nodes"][d]
            v["status"] = v.pop("withdrawn_from")
            v["revived"] = True
            if v["parent"] == w:
                v["parent"] = cid


def _revived(before, after):
    """What a candidate tree revives relative to the tree it was built from: {new child:
    withdrawn node it inherits} and the withdrawn nodes that come back below them."""
    inherited = {c: v["survived_from"] for c, v in after["nodes"].items()
                 if v.get("survived_from") and before["nodes"].get(c, {}).get("survived_from") != v["survived_from"]}
    back = {d for d, v in after["nodes"].items() if d in before["nodes"]
            and before["nodes"][d]["status"] == "withdrawn" and v["status"] != "withdrawn"}
    return inherited, back


def _revive_grades(before, after, gl):
    """§14.4: the obligations a withdrawal retired from the nodes this freeze revives come
    back with the grades they had (they stay listed as retired too, which the ratchet
    requires). Only those: each withdrawn node lists what its withdrawal retired, so an
    obligation retired earlier (a witness a leaf replaced, the composition of an older split)
    stays retired. The split of a withdrawn node that a new child inherits is now that
    child's: its composition obligation moves over."""
    inherited, back = _revived(before, after)
    for cid, w in sorted(inherited.items()):
        if after["nodes"][cid]["status"] != "frozen":
            continue
        for k in before["nodes"][w].get("retired_obligations", []):
            o = gl["retired"].get(k)
            if o and o["kind"] == "composition" and o["node"] == w:
                gl["obligations"][f"composition:{cid}:{k.rsplit(':', 1)[1]}"] = dict(o, node=cid, survived_from=k)
    for d in sorted(back):
        for k in before["nodes"][d].get("retired_obligations", []):
            if k in gl["retired"] and k not in gl["obligations"]:
                gl["obligations"][k] = dict(gl["retired"][k])


def subtree_withdrawn(tree, nid):
    """nid and the nodes of the split it had when it was withdrawn, recursively (not older
    splits of it that were withdrawn before)."""
    out = [nid]
    n = tree["nodes"][nid]
    if n.get("withdrawn_from", n["status"]) == "frozen":
        for c in n.get("split", {}).get("children", []):
            out += subtree_withdrawn(tree, c)
    return out


_FROZEN = re.compile(r"^(harvest/|nodes/[^/]+/contract/)")


def _runrel(rel, x):
    """A path in a proposal: relative to the proposal, unless it names an already frozen file
    of the run (harvest/... or nodes/<id>/contract/...). Nothing may climb out with '..'."""
    if ".." in x.split("/") or x.startswith("/"):
        raise Rejected("syntax", f"path {x} leaves the proposal")
    return x if _FROZEN.match(x) else f"{rel}/{x}"


def _contract_files(c):
    return [c["lean"]] + c.get("depends", [])


def _check_contract_on_hotspot(run, ins, tree, nid, classes):
    """The node's contract oracle on HotSpot, on cases its contract's case spec generates,
    against the node's current implementation inside the hybrid. Includes the vacuity check:
    every method of the node's interface needs a case whose outcome the contract decides."""
    c = tree["nodes"][nid]["contract"]
    spec = canon.load(run.p(c["cases"]))
    cases = hotspot.generate(spec, run.config["seed"])
    odir = oracle_dir(run, ins, [run.p(s) for s in c["oracle_sources"]], classes, [classes, ins["jar"]])
    res = hotspot.run_cases(run.cache, [odir, classes, ins["jar"]], cases, c["oracle_class"], f"node-{nid}", observers(run))
    out = {}
    for e in sorted({x[1] for x in cases}):
        mine = [x for x in cases if x[1] == e]
        ids = {x[0] for x in mine}
        out[e] = hotspot.summarize(mine, {k: v for k, v in res.items() if k in ids}, run.config["seed"],
                                   c["cases"] + "@" + canon.digest_obj(spec)[:12])
    status = "refuted" if any(s["status"] == "refuted" for s in out.values()) else "pass"
    vac = [e for e, s in out.items() if hotspot.pinned(s) == 0] + sorted(set(tree["nodes"][nid]["interface"]) - set(out))
    return {"status": "fail" if vac and status == "pass" else status, "per_entry": out, "vacuous": vac}


def _thrown(run, ins):
    """The boundary's exception types (`boundary.json` `exceptions`): part of what a client
    observes, so any node may construct and throw them (DESIGN.md §5.2), and so may name the
    types their public constructors take (an exception's message is unobservable; a node
    supplies its own message pattern)."""
    ex = set(run.boundary().get("exceptions", []))
    return ex | {t for e in sorted(ex) for t in hotspot.constructor_types(ins["classes"], e)}


def _base_plan(run, tree, nid, cls, own):
    """What `cls` is before node `nid`'s glue: the original class, with the rewrites of `cls`
    that other frozen nodes' glue already made (each checked at its own node). A class whose
    methods several nodes rewrite (ArithmeticUtils: its checked arithmetic in one wave, its
    powers in another) is then charged to each node only for the methods that node changed.
    Those earlier rewrites may call their nodes' children, so the hybrid's other sources are
    compiled with it (without `nid`'s own glue sources)."""
    others = {}
    for oid, o in sorted(tree["nodes"].items()):
        if oid != nid and o["status"] == "frozen":
            others.update(o["glue"].get("rewrites", {}).get(cls, {}))
    if not others:
        return {"sources": [], "rewrites": {cls: {}}}
    sources = [s for s in _plan(run, tree)["sources"] if s not in own]
    return {"sources": sources, "rewrites": {cls: others}}


def _glue_gate(run, ins, tree, nid, classes):
    """Glue calls nothing but its children (their interfaces, and their classes to instantiate
    them), settled entries elsewhere in the tree (§5.2a) and the JDK. Checked on every class its sources produce, and on every method of a
    rewritten class whose bytecode changed; a changed method must be an entry of the node's
    interface (DESIGN.md §5.2)."""
    n = tree["nodes"][nid]
    v = []
    produced = hotspot.compile_alone(run.cache, ins["jar"], [classes], [run.p(x) for x in n["glue"]["sources"]]) \
        if n["glue"]["sources"] else []
    v += gates.classes_match(produced, n["glue"]["classes"])["violations"]
    allowed = set(produced) | set(n["glue"]["classes"]) | set(n["glue"].get("rewrites", {})) | _thrown(run, ins)
    for cid in n["split"]["children"]:
        allowed |= set(tree["nodes"][cid]["impl"]["classes"])
        for sig in tree["nodes"][cid]["interface"]:
            allowed |= gates.types_in(sig)
    cand = settled_candidates(run, run.tree(), nid)
    entry = _entry_check(run, ins, run.tree(), classes, cand)
    r = gates.references_only(run.cache, classes, produced, allowed, what="glue", entry=entry)
    v += r["violations"]
    uses = set(r["uses"])
    entries = {}
    for sig in n["interface"]:
        owner, m = gates.method_key(sig)
        entries.setdefault(owner, set()).add(m)
    own = {run.p(x) for x in n["glue"]["sources"]}
    for oid, on in sorted(tree["nodes"].items()):
        if oid != nid and on["status"] == "leaf":
            for cls in set(n["glue"].get("rewrites", {})) & set(on["impl"].get("classes", [])):
                v.append(f"{cls}: owned by {oid}'s in-place leaf; {nid}'s glue may not rewrite it")
    for cls in sorted(n["glue"].get("rewrites", {})):
        plan = _base_plan(run, tree, nid, cls, own)
        base, _ = hotspot.compile_hybrid(run.cache, ins["jar"], ins["sources"], plan)
        before, after = hotspot.methods_code(base, cls), hotspot.methods_code(classes, cls)
        changed = sorted(m for m in set(before) | set(after) if before.get(m) != after.get(m))
        if plan["rewrites"][cls]:
            # a method another node's glue rewrote already is not this node's to rewrite again:
            # the hybrid merges rewrites in node order, so one of the two would silently lose
            orig, _ = hotspot.compile_hybrid(run.cache, ins["jar"], ins["sources"],
                                             {"sources": [], "rewrites": {cls: {}}})
            mine, _ = hotspot.compile_hybrid(run.cache, ins["jar"], ins["sources"],
                                             {"sources": sorted(set(plan["sources"]) | own),
                                              "rewrites": {cls: n["glue"]["rewrites"][cls]}})
            o, b, m = hotspot.methods_code(orig, cls), before, hotspot.methods_code(mine, cls)
            theirs = {k for k in set(o) | set(b) if o.get(k) != b.get(k)}
            ours = {k for k in set(o) | set(m) if o.get(k) != m.get(k)}
            v += [f"{cls}.{k}: rewritten by another node's glue already" for k in sorted(theirs & ours)]
        outside = [m for m in changed if m not in entries.get(cls, set())]
        v += [f"{cls}.{m}: rewritten, but not an entry of {nid}'s interface" for m in outside]
        if changed:
            r = gates.references_only(run.cache, classes, [cls], allowed, methods={cls: set(changed)}, what="glue",
                                      entry=entry)
            v += r["violations"]
            uses |= set(r["uses"])
    return {"status": "fail" if v else "pass", "violations": v, "uses": {e: cand[e]["node"] for e in sorted(uses)}}


def _leaf_gate(run, ins, tree, nid, classes):
    """A leaf may use the JDK, its own classes (nested ones included) and the types in its
    interface. Anything else would be old code, which makes it an adapter, not a leaf. It may
    also call settled boundary entries (§5.2a): static entries the roots pin whose code is all
    new and frozen, such as FastMath.exp once FastMath's split is done."""
    n = tree["nodes"][nid]
    produced = hotspot.compile_alone(run.cache, ins["jar"], [classes], [run.p(x) for x in n["impl"]["sources"]])
    v = gates.classes_match(produced, n["impl"]["classes"])["violations"]
    allowed = set(produced) | _thrown(run, ins)
    for sig in n["interface"]:
        allowed |= gates.types_in(sig)
    cand = settled_candidates(run, run.tree(), nid)
    r = gates.references_only(run.cache, classes, produced, allowed, what="a leaf",
                              entry=_entry_check(run, ins, run.tree(), classes, cand))
    v += r["violations"]
    owned = sorted(c for c in produced if os.path.exists(os.path.join(ins["classes"], c.replace(".", os.sep) + ".class")))
    if owned:
        v += _in_place(run, ins, tree, nid, classes, owned, produced)
    return {"status": "fail" if v else "pass", "violations": v, "uses": {e: cand[e]["node"] for e in r["uses"]},
            **({"owns": owned} if owned else {})}


_VIS = {"public": 3, "protected": 2, "private": 0}


def _vis(flags):
    return next((_VIS[f] for f in flags if f in _VIS), 1)


def _constants(classes_dir, cls):
    """{field: value} of the static final constants of a class (javap -constants)."""
    path = os.path.join(classes_dir, cls.replace(".", os.sep) + ".class")
    r = subprocess.run(["javap", "-constants", "-p", path], capture_output=True, text=True)
    out = {}
    for line in r.stdout.splitlines():
        m = re.match(r"\s+.*\bstatic final\b.*?(\w+) = (.*);$", line)
        if m:
            out[m.group(1)] = m.group(2)
    return out


def _resolve(ix, owner, name, desc, field):
    """The (class, flags) declaring a member as the JVM resolves it from owner, or None."""
    for x in [owner] + concerns._supers(ix, owner):
        c = ix.get(x)
        if c is None:
            continue
        if field:
            f = c["fields"].get(name)
            if f is not None and f[1] == desc:
                return x, f[0]
        else:
            m = c["methods"].get(name + desc)
            if m is not None:
                return x, m["flags"]
    return None


def holds_nothing(ix, access, c):
    """A class javac made up (synthetic) with no field and no method, such as the Outer$1 that
    marks a private constructor for a nested class before Java 11. It has no behaviour that
    could stay behind."""
    return bool(access.get(c, 0) & 0x1000) and not ix[c]["fields"] and not ix[c]["methods"]


def _internal(run, ins, o_ix, o_acc, p_ix, tops):
    """The original classes under the owned files that nobody outside those files can see, so an
    in-place leaf may change or drop them (§18.7, for a target of the second edition):
      * users of the library cannot name them, no class users can name inherits from them, and the
        boundary does not mention them;
      * no class outside the owned files names them, neither in its bytecode nor in the original's
        sources (a constant that was inlined leaves no trace in bytecode).
    What the library's own tests need of them is checked where the tests run (check-tree)."""
    cand = {c for c in o_ix if architecture.top(c) in tops and not target.quality.exported(c, o_acc)}
    for c in o_ix:
        if target.quality.exported(c, o_acc):
            cand -= set(concerns._supers(o_ix, c))
    b = run.boundary()
    named = " ".join(x for k in ("entries", "observers", "types", "exceptions") for x in b.get(k, []))
    cand = {c for c in cand if not re.search(r"(?<![\w$.])" + re.escape(c) + r"(?![\w$])", named.replace("/", "."))
            and not re.search(r"L" + re.escape(c) + r";", named.replace("/", "."))}
    for c in p_ix:
        if architecture.top(c) not in tops:
            for used in architecture.class_refs(p_ix, c).values():
                cand -= used
    text = []
    for dp, _, fs in os.walk(ins["sources"]):
        for f in sorted(fs):
            rel = os.path.relpath(os.path.join(dp, f), ins["sources"])
            if f.endswith(".java") and rel[:-5].replace(os.sep, ".") not in tops:
                text.append(canon.read_text(os.path.join(dp, f)))
    words = set(re.findall(r"\w+", "\n".join(text)))
    # an anonymous class has no name to use; the others go by their last name
    return {c for c in cand if re.split(r"[.$]", c)[-1].isdigit() or re.split(r"[.$]", c)[-1] not in words}


def _serial_id(path, c):
    """The serialVersionUID the JVM gives class c on this class path, declared or computed; None if
    the class does not load."""
    r = subprocess.run(["serialver", "-classpath", os.pathsep.join(path), c], capture_output=True, text=True)
    m = re.search(r"serialVersionUID = (-?\d+)L;", r.stdout)
    return m and m.group(1)


def _saved_form(ins, classes, o_ix, c, a, b):
    """A Serializable class keeps its serialized form: objects saved before must still load. A class
    may start to declare its serialVersionUID if the id stays what it was; one that declares none
    must not have its computed id drift, which a new member or another compiler can cause."""
    if "java.io.Serializable" not in concerns._supers(o_ix, c) + a["interfaces"]:
        return []

    def form(k):
        return sorted((n, f[1]) for n, f in k["fields"].items() if "static" not in f[0] and "transient" not in f[0])
    if form(a) != form(b):
        return [f"{c}: Serializable, and its serialized form changed (non-transient fields)"]
    ids = [_constants(d, c).get("serialVersionUID") for d in (ins["classes"], classes)]
    if a["kind"] != "interface" and (None in ids or ids[0] != ids[1]):      # undeclared: computed from the class's members
        was, now = _serial_id([ins["jar"]], c), _serial_id([classes, ins["jar"]], c)
        if was is None or was != now:
            return [f"{c}: Serializable, and its serialized form changed (serialVersionUID {now}, was {was})"]
    return []


def _in_place(run, ins, tree, nid, classes, owned, produced=()):
    """An in-place leaf (DESIGN.md §17.12): its sources replace whole classes of the original,
    which it may edit freely inside. What anything outside can see or rely on stays (each rule
    is listed in §17.12)."""
    v = []
    o_ix = concerns.index(run.cache, ins["classes"])
    h_ix = concerns.index(run.cache, classes)
    p_ix = dict(o_ix)
    p_ix.update(h_ix)                          # the hybrid program: changed classes over the jar
    own = set(owned)
    tops = {architecture.top(c) for c in owned}
    # 1. every original class of an owned file is replaced, so no stale nested class loads
    o_acc, n_acc = target.quality.class_access(run.cache, ins["classes"]), target.quality.class_access(run.cache, classes)
    t, _ = target.adopted(run)
    internal = _internal(run, ins, o_ix, o_acc, p_ix, tops) if t and t.get("rules", 1) >= 2 else set()
    stale = sorted(c for c in o_ix if architecture.top(c) in tops and c not in set(produced) | own | internal
                   and not holds_nothing(o_ix, o_acc, c))
    v += [f"{c}: a class of the original under an owned class, not produced by the leaf (the jar's copy would "
          "still load)" for c in stale]
    for c in owned:
        a, b = o_ix[c], h_ix.get(c)
        if b is None:
            v.append(f"{c}: owned but not produced")
            continue
        if c in internal:
            v += _saved_form(ins, classes, o_ix, c, a, b)
            continue
        if a["super"] != b["super"] or set(a["interfaces"]) - set(b["interfaces"]) or a["kind"] != b["kind"]:
            v.append(f"{c}: its supertypes or kind changed (an in-place leaf keeps the class's place in the type hierarchy)")
        fa, fb = o_acc.get(c, 0), n_acc.get(c, 0)
        if (fa ^ fb) & 0x0001 or (fb & ~fa) & (0x0010 | 0x0400):
            v.append(f"{c}: its class modifiers changed (public, final or abstract)")
        for sig, m in a["methods"].items():
            if _vis(m["flags"]) < 2 or sig.startswith("<clinit>"):
                continue
            nm = b["methods"].get(sig)
            if nm is None or _vis(nm["flags"]) < _vis(m["flags"]) or ("static" in m["flags"]) != ("static" in nm["flags"]) \
                    or ("final" in nm["flags"] and "final" not in m["flags"]) \
                    or ("abstract" in nm["flags"] and "abstract" not in m["flags"]):
                v.append(f"{c}.{sig}: a {['', '', 'protected', 'public'][_vis(m['flags'])]} member of the original, "
                         "removed or changed in what callers and subclasses see")
        for sig, m in b["methods"].items():
            if "abstract" in m["flags"] and ("abstract" not in a["methods"].get(sig, {}).get("flags", ["abstract"])
                                             or sig not in a["methods"]):
                v.append(f"{c}.{sig}: a new abstract method (subclasses outside the leaf would not implement it)")
        for name, (fl, desc) in a["fields"].items():
            nf = b["fields"].get(name)
            if _vis(fl) >= 2 and (nf is None or nf[1] != desc or _vis(nf[0]) < _vis(fl) or
                                  ("static" in fl) != ("static" in nf[0]) or ("final" in nf[0] and "final" not in fl)):
                v.append(f"{c}.{name}: a published field of the original, removed or changed")
        oc, nc = _constants(ins["classes"], c), _constants(classes, c)
        for name, val in sorted(oc.items()):
            if _vis(a["fields"].get(name, [[], ""])[0]) >= 1 and nc.get(name) != val:
                v.append(f"{c}.{name}: a constant other classes may have inlined, now {nc.get(name)} (was {val})")
        v += _saved_form(ins, classes, o_ix, c, a, b)
    # 2. what code outside the owned classes uses still resolves, the same way
    for c, cv in sorted(p_ix.items()):
        if architecture.top(c) in tops:
            continue
        for sig, m in cv["methods"].items():
            for op, owner, name, desc in m["insns"]:
                if owner not in own:
                    continue
                field = op in ("getfield", "putfield", "getstatic", "putstatic")
                if not field and op not in ("invokevirtual", "invokespecial", "invokestatic", "invokeinterface"):
                    continue
                before, after = _resolve(o_ix, owner, name, desc, field), _resolve(p_ix, owner, name, desc, field)
                if before is None:
                    continue
                if after is None or ("static" in before[1]) != ("static" in after[1]) or _vis(after[1]) < _vis(before[1]) \
                        and (_vis(after[1]) == 0 or architecture.package(c) != architecture.package(owner)):
                    v.append(f"{c}.{sig} uses {owner}.{name}{desc}, which the in-place leaf removed or changed")
    # 3. subclasses outside the leaf override the same methods as before
    for c, cv in sorted(p_ix.items()):
        if architecture.top(c) in tops:
            continue
        sup = [x for x in concerns._supers(p_ix, c) if x in own]
        if not sup:
            continue
        for sig, m in cv["methods"].items():
            if sig.startswith("<") or "static" in m["flags"] or "private" in m["flags"]:
                continue
            def overrides(ix):
                return any(sig in ix.get(x, {}).get("methods", {}) and "private" not in ix[x]["methods"][sig]["flags"]
                           and (_vis(ix[x]["methods"][sig]["flags"]) >= 2 or
                                architecture.package(x) == architecture.package(c)) for x in sup)
            if overrides(o_ix) != overrides(p_ix):
                v.append(f"{c}.{sig}: overrode a method of an owned class before and not now, or the other way round")
    # 4. code of other nodes' boundary entries on owned classes keeps its bytecode, all the way
    #    through the owned classes it reaches
    anc, desc_ = set(_ancestors(tree, nid)), set(subtree(tree, nid))
    mine = set(tree["nodes"][nid]["interface"])
    others = [e for e in run.boundary()["entries"] if gates.method_key(e)[0] in own and e not in mine]
    if others:
        base = recompiled(run, ins)(sorted(tops))
        subs, memo = architecture._subtypes(p_ix), {}
        reach = set()
        for e in others:
            reach |= {x for x in architecture.closure(p_ix, subs, [e], memo) if concerns.split_mid(x)[0] in own}
        for x in sorted(reach):
            cls, m = concerns.split_mid(x)
            if hotspot.methods_code(base, cls).get(m) != hotspot.methods_code(classes, cls).get(m):
                v.append(f"{x}: run by a boundary entry outside {nid}'s interface, changed by its in-place leaf")
    # 5. nobody else depends on an owned class's behaviour by contract: it is not a type of
    #    another node's interface (apart from this node's ancestors and descendants), not
    #    rewritten or produced by another node, and not reached by a settled entry another
    #    node calls
    for oid, on in sorted(tree["nodes"].items()):
        if oid == nid or on["status"] == "withdrawn":
            continue
        if oid not in anc and oid not in desc_:
            named = set().union(*(gates.types_in(sig) for sig in on["interface"])) if on["interface"] else set()
            for c in sorted(own & named):
                v.append(f"{c}: a type of {oid}'s interface; {oid}'s contract relies on its behaviour, so it cannot be "
                         "owned by an in-place leaf elsewhere")
        for cls in (on.get("glue") or {}).get("rewrites", {}) or {}:
            if cls in own:
                v.append(f"{cls}: owned by {nid}'s in-place leaf, but {oid}'s glue rewrites it")
        for cls in (on.get("impl") or {}).get("classes", []) or []:
            if cls in own:
                v.append(f"{cls}: owned by {nid}'s in-place leaf and produced by {oid} too")
    used = sorted({e for x, on in tree["nodes"].items() if on["status"] != "withdrawn" and x not in desc_
                   for e in _uses_of(tree, x)})
    if used:
        subs, memo = architecture._subtypes(p_ix), {}
        for e in used:
            if concerns.split_mid(e)[0] not in p_ix:
                continue
            hit = sorted({concerns.split_mid(x)[0] for x in architecture.closure(p_ix, subs, [e], memo)} & own)
            if hit:
                v.append(f"{e}: a settled entry other code calls, and it runs {hit[0]}, which the leaf owns")
    return v


# ================================================================ settled entries (§5.2a)

def _children(tree):
    kids = {}
    for c, v in tree["nodes"].items():
        if v["status"] != "withdrawn" and v["parent"]:
            kids.setdefault(v["parent"], []).append(c)
    return kids


def _closed_all(tree):
    """{node: closed?} for every node, in one pass over the tree."""
    kids, memo = _children(tree), {}

    def done(nid):          # nid and everything below it is a split or a leaf
        if nid not in memo:
            memo[nid] = tree["nodes"][nid]["status"] in ("frozen", "leaf") and all(done(c) for c in kids.get(nid, []))
        return memo[nid]
    return {nid: v["status"] == "frozen" and done(nid) for nid, v in tree["nodes"].items()}


def closed(tree, nid):
    """A frozen split with nothing open below it: every node of its subtree is a split or a
    leaf, so the code behind its interface is all new and all frozen."""
    return nid in (tree or {}).get("nodes", {}) and _closed_all(tree)[nid]


def _pinned(run):
    """{boundary entry: [root statements that name it]}."""
    out = {}
    for rid, st in sorted((run.roots() or {}).get("statements", {}).items()):
        if rid not in run.hidden_roots:
            for e in st.get("entries", []):
                out.setdefault(e, []).append(rid)
    return out


def settled_candidates(run, tree, caller=None):
    """The boundary entries new code at `caller` may call, by the tree alone (§5.2a): an
    entry of the boundary that a root statement names, in the interface of a closed node,
    mapped to the deepest such node and its roots. Never an entry of one of the caller's
    ancestors or descendants (that would be a cycle: the entry would run the caller). The
    gate then checks the entry's code in the hybrid (`_entry_check`)."""
    if not tree or not tree.get("nodes"):
        return {}
    entries, pinned = set((run.boundary() or {}).get("entries", [])), _pinned(run)
    excl = set(_ancestors(tree, caller)) | set(subtree(tree, caller)) if caller in tree["nodes"] else set()
    shut = _closed_all(tree)
    out = {}
    for nid in sorted(tree["nodes"], key=lambda x: (-depth(tree, x), _idkey(x))):
        if nid in excl or not shut[nid]:
            continue
        for e in sorted(tree["nodes"][nid]["interface"]):
            if e in entries and e in pinned and e not in out:
                out[e] = {"node": nid, "roots": pinned[e]}
    return out


def _new_classes(tree, m, classes):
    """The classes of the new code under node m (glue and leaves, nested classes included)."""
    own = set()
    for d in subtree(tree, m):
        v = tree["nodes"][d]
        if v["status"] == "frozen":
            own |= set(v["glue"]["classes"])
        elif v["impl"]["kind"] != "old":
            own |= set(v["impl"].get("classes", []))
    out = set(own)
    for c in own:
        d = os.path.join(classes, *c.split(".")[:-1])
        base = c.split(".")[-1] + "$"
        if os.path.isdir(d):
            out |= {f"{c}${f[len(base):-6]}" for f in os.listdir(d) if f.startswith(base) and f.endswith(".class")}
    return out


def _header_name(header):
    """'public static double exp(double x)' -> 'exp'."""
    return header.split("(")[0].split()[-1]


def _rewriters(tree, owner, name):
    """Live frozen nodes whose glue rewrites a method of `owner` named `name`."""
    return {nid for nid, v in tree["nodes"].items() if v["status"] == "frozen"
            and any(_header_name(h) == name for h in v["glue"].get("rewrites", {}).get(owner, {}))}


def _supers(dirs, cls):
    """The superclass chain of `cls` within the program (hybrid, then original classes)."""
    out = []
    while True:
        cls = hotspot.superclass(dirs, cls)
        if cls is None or cls in out or not any(
                os.path.exists(os.path.join(d, cls.replace(".", os.sep) + ".class")) for d in dirs):
            return out          # a JDK class: its initialiser is not the program's old code
        out.append(cls)


def _entry_check(run, ins, tree, classes, cand):
    """A function (owner, member) -> None if `owner.member` is a settled entry new code may
    call, else the reason it is not (§5.2a). Settled: a candidate (`settled_candidates`),
    static and declared in its own class, rewritten by glue of its node's subtree and by no
    other node (its bytecode differs from the original's), whose code in the hybrid calls
    nothing but the new code of that subtree, the types of their interfaces (not their
    owners), the boundary's exceptions, the JDK and other settled entries; and whose class's
    static initialiser (and its superclasses') does the same, apart from setting its own
    fields. So calling it runs no old code. Entries that call each other in a cycle are not
    admitted (a direct self-call is)."""
    memo, busy, thrown, orig = {}, [], None, {}

    def original(owner):
        if owner not in orig:
            d, _ = hotspot.compile_hybrid(run.cache, ins["jar"], ins["sources"], {"sources": [], "rewrites": {owner: {}}})
            orig[owner] = hotspot.methods_code(d, owner)
        return orig[owner]

    def code_ok(m, owner, refs, what):
        allowed = set(thrown) | _new_classes(tree, m, classes)
        for d in subtree(tree, m):
            for sig in tree["nodes"][d]["interface"]:
                allowed |= gates.types_in(sig) - {gates.method_key(sig)[0]}
        r = gates.judge(run.cache, refs, allowed, what=what, entry=check)
        return None if r["status"] == "pass" else "; ".join(r["violations"][:2])

    def check(owner, member):
        nonlocal thrown
        e = f"{owner}.{member}"
        if busy and e == busy[-1]:
            return None             # a direct self-call adds no code
        if e in busy:
            return "it calls itself back through other entries; a cycle of entries is not admitted"
        if e not in cand:
            return ("not a settled boundary entry: one the roots name, in the interface of a frozen split with "
                    "nothing open below it, which is not an ancestor or descendant of this node")
        if e in memo:
            return memo[e]
        busy.append(e)
        try:
            memo[e] = _check(owner, member, e)
        finally:
            busy.pop()
        return memo[e]

    def _check(owner, member, e):
        nonlocal thrown
        m = cand[e]["node"]
        f = os.path.join(classes, owner.replace(".", os.sep) + ".class")
        mine = hotspot.methods_code(classes, owner) if os.path.exists(f) else {}
        if member not in mine:
            return "its class is not rewritten in the hybrid: the entry still runs the old code"
        if mine[member] == original(owner).get(member):
            return "its code is the original's: no glue rewrote it"
        name = member.split("(")[0]
        who = _rewriters(tree, owner, name)
        sub = set(subtree(tree, m))
        if not who & sub or who - sub:
            return f"it is not rewritten by the glue of {m}'s subtree alone (rewritten by {sorted(who) or 'none'})"
        if thrown is None:
            thrown = _thrown(run, ins)
        refs = [(owner,) + r for r in sorted(hotspot.references(classes, owner, {member}, typed=True))]
        why = code_ok(m, owner, refs, f"settled entry {e}")
        if why:
            return f"its code in the hybrid is not all new: {why}"
        for c in [owner] + _supers([classes, ins["classes"]], owner):
            src = classes if os.path.exists(os.path.join(classes, c.replace(".", os.sep) + ".class")) else ins["classes"]
            # setting or reading its own static fields is the initialiser's job; anything else counts
            refs = [(c,) + r for r in sorted(hotspot.references(src, c, {"<clinit>()V"}, typed=True))
                    if not (r[1] == c and r[3] in ("putstatic", "getstatic"))]
            why = code_ok(m, owner, refs, f"the static initialiser of {c}")
            if why:
                return f"loading its class runs old code: {why}"
        return None
    return check


def _uses_of(tree, nid):
    """The settled entries node nid's glue and implementation call, {entry: node}."""
    n = tree["nodes"][nid]
    out = dict(n["impl"].get("uses", {}))
    if n["status"] == "frozen":
        out.update(n["glue"].get("uses", {}))
    return out


def _set_uses(tree, node, uses):
    """Record what a split's glue and its new children call (from the gates' `uses`)."""
    if uses.get("glue"):
        tree["nodes"][node]["glue"]["uses"] = dict(uses["glue"])
    for cid, u in sorted(uses.get("children", {}).items()):
        if u:
            tree["nodes"][cid]["impl"]["uses"] = dict(u)
        else:
            tree["nodes"][cid]["impl"].pop("uses", None)


def _recheck_revived(run, ins, tree, classes, nodes):
    """A split or leaf brought back by §14.4 keeps what it calls only if each entry is still
    settled for it now, checked on this hybrid; its uses then name the entries' current nodes.
    Returns the problems."""
    bad = []
    for nid in sorted(nodes, key=_idkey):
        uses = _uses_of(tree, nid)
        if not uses:
            continue
        cand = settled_candidates(run, run.tree(), nid)
        check = _entry_check(run, ins, run.tree(), classes, cand)
        new = {}
        for e in sorted(uses):
            owner, member = gates.method_key(e)
            why = check(owner, member)
            if why is None:
                new[e] = cand[e]["node"]
            else:
                bad.append(f"{nid} would come back calling {e}, which is no longer settled for it ({why})")
        n = tree["nodes"][nid]
        for part in ([n["glue"]] if n["status"] == "frozen" else []) + [n["impl"]]:
            if part.get("uses"):
                part["uses"] = {e: new.get(e, m) for e, m in part["uses"].items()}
    return bad


def _reliance(run, tree, gl, uses):
    """What an obligation that calls settled entries relies on (§8.2a): for each entry, the
    live obligations of its node's subtree and the root statements that pin it. Its grade is
    capped by theirs (`_capped`)."""
    pinned, out = _pinned(run), {}
    for e, m in sorted(uses.items()):
        sub = set(subtree(tree, m))
        keys = sorted(k for k, o in gl["obligations"].items() if o["kind"] != "root" and o["node"] in sub)
        keys += sorted(f"root:{r}" for r in pinned.get(e, []) if f"root:{r}" in gl["obligations"])
        out[e] = {"node": m, "relies_on": keys}
    return out


def _contract_mentions(run, ins, tree, nid):
    c = tree["nodes"][nid]["contract"]
    allowed = {t.split(".")[-1] for t in run.boundary()["types"]}
    for sig in tree["nodes"][nid]["interface"]:
        allowed |= {t.split(".")[-1] for t in gates.types_in(sig)}
    return gates.mentions(run.dir, _contract_files(c), allowed, gates.subject_class_names(ins["classes"]))


def check(run, node, d, step=None, advise=False):
    """The gates for the work in directory `d` at `node` (§5.2–5.4, §5.6, §5.7, §14.6). Pure
    with respect to the state: it changes no state file. Returns a result dict. With `advise`
    it also says, beside the gates, what the draft changes for the analyzers (§18.10)."""
    ins = inputs(run)
    draft = {}
    res = {"node": node, "digest": dir_digest(d), "gates": {}}
    try:
        p, d, rel = _load_proposal(run, d)
        res["kind"] = p["kind"]
        why = legal(run, node)
        if why:
            nxt = decide(run)
            raise Rejected("state", f"{why}; the legal next action is {nxt.get('action')} {nxt.get('node', '')}".rstrip())
        if step and STEPS.get(step) != p["kind"]:
            raise Rejected("syntax", f"step {step} needs a proposal of kind {STEPS.get(step)}, this one is {p['kind']}")
        if p["kind"] == "split":
            try:
                res["split_digest"] = split_digest(run, _candidate_tree(run, node, p, rel, reuse_ok=True, survive=False), node)
            except (OSError, KeyError, TypeError) as e:
                raise Rejected("syntax", f"the proposal names a file or field that is not there: {e}")
            if res["split_digest"] in nogoods(run, node):
                raise Rejected("lessons", "this split (by content, whatever its child ids) was withdrawn at this "
                                          "contract before: it is a nogood (§14.5)")
            _check_split(run, ins, node, p, rel, res, draft)
        elif p["kind"] == "leaf":
            _check_leaf(run, ins, node, p, rel, res, draft)
        else:
            raise Rejected("syntax", f"unknown proposal kind {p['kind']}")
        res["passed"] = True
    except Rejected as e:
        res["passed"] = False
        res["rejected_by"] = e.gate
        res["explanation"] = e.detail
    except hotspot.GateError as e:
        res["passed"] = False
        res["rejected_by"] = "build"
        res["explanation"] = str(e)
    if advise and "tree" in draft:
        fb = design_feedback(run, ins, draft["tree"])
        if fb:
            res["feedback"] = fb
    return res


def design_feedback(run, ins, tree):
    """What the draft `tree` changes for the analyzers and the design pointers, against the step before
    (feedback.py, §18.10), or None without `design_check`. It never rejects: what cannot be measured is said."""
    from architect import analyzers, assemble, feedback, pointers
    t, _ = target.adopted(run)
    if t is None or not t.get("design_check"):
        return None

    def look(of):
        src = os.path.join(clean_tree(run, ins, of, t)[0], assemble.SRC)
        return _findings(run, ins, of, t)[1], _pointers(run, ins, of, t), feedback.sources(src)
    try:
        found, points, src = look(tree)
        was, was_points, was_src = look(run.tree())
        orig = analyzers.analyze(run.cache, ins["sources"], ins["classes"])
        orig_points = pointers.find(run.cache, ins["sources"], ins["classes"], None, ins["tests"], ins["jar"])
    except (hotspot.GateError, concerns.ScanError) as e:
        return {"version": feedback.VERSION, "unavailable": str(e)[-1500:]}
    return {"version": feedback.VERSION, "analyzers": feedback.compare(was, found, was_src, src, orig),
            "pointers": feedback.compare(was_points, points, was_src, src, orig_points),
            "suppressions": feedback.suppressions(was_src, src)}


def _split_lessons(run, tree, node, owns):
    """The structured lessons at node and its ancestors against a split of node whose
    children (ids in `owns`) own the given concerns (§14.5)."""
    for anc in _ancestors(tree, node):
        for l in lessons_of(run, tree, anc)["lessons"]:
            if l.get("kind") == "ban-contract":
                for cid in sorted(owns, key=_idkey):
                    if contract_key(run, tree, cid) in l.get("contracts", []):
                        raise Rejected("lessons", f"lesson at {anc}: {cid}'s contract was banned by a climb "
                                                  f"({l.get('why', 'too weak for its parent')})")
            if l.get("kind") == "same-child":
                owners = [cid for cid, o in owns.items() if set(l["members"]) & set(o)]
                if len(set(owners)) > 1:
                    raise Rejected("lessons", f"lesson at {anc}: {l['members']} must be in one child, the split puts them in {owners}")


def _check_split(run, ins, node, p, rel, res, draft):
    g = res["gates"]
    tree = _candidate_tree(run, node, p, rel)
    # lessons: structured constraints recorded at this node or an ancestor (§14.5)
    _split_lessons(run, tree, node, {cid: c.get("owns", []) for cid, c in p["children"].items()})
    # a revived split is held to the same nogoods and lessons as a new one, at its new place
    _, back = _revived(run.tree(), tree)
    for d in sorted([c for c in p["children"] if tree["nodes"][c].get("survived_from")] + sorted(back), key=_idkey):
        v = tree["nodes"][d]
        if v["status"] != "frozen":
            continue
        why = f"{d} would inherit {v['survived_from']}'s split; mark it \"fresh\": true to start over" \
            if v.get("survived_from") else f"{d} would come back with its split"
        if v["split"].get("digest") in nogoods(run, d, tree):
            raise Rejected("lessons", f"{why}, but that split is a nogood at {d}'s contract (§14.5)")
        rec = canon.load(run.p(v["split"]["proposal"], "proposal.json"), {}) if v["split"].get("proposal") else {}
        owns = {cid: (rec.get("children", {}).get(cid) or {}).get("owns", []) for cid in v["split"]["children"]}
        try:
            _split_lessons(run, tree, d, owns)
        except Rejected as e:
            raise Rejected("lessons", f"{why}, but: {e.detail}")
    # Lean shape of the child contracts: forbidden constructs, allowed mentions
    lean = []
    for cid in p["children"]:
        k = tree["nodes"][cid]["contract"]
        _, imp = gates.statement_files(run.dir, {"lean": k["lean"], "depends": k["depends"]})
        if imp:
            raise Rejected("syntax", imp)
        lean += [run.p(f) for f in _contract_files(k)]
        m = _contract_mentions(run, ins, tree, cid)
        if m["status"] != "pass":
            raise Rejected("syntax", m["violations"])
    g["forbid"] = gates.forbid(lean, run.dir)
    if g["forbid"]["status"] != "pass":
        raise Rejected("forbid", g["forbid"]["violations"])
    # build the hybrid this split would produce (glue + witnesses), §14.6 "run the next hybrid before freezing"
    try:
        classes, hashes = build(run, ins, tree)
    except hotspot.GateError as e:
        raise Rejected("build", str(e))
    draft["tree"] = tree
    g["glue"] = _glue_gate(run, ins, tree, node, classes)
    if g["glue"]["status"] != "pass":
        raise Rejected("glue", g["glue"]["violations"])
    # new code in the witnesses: no old code, only settled entries (§5.2a)
    uses = {"glue": g["glue"]["uses"], "children": {}}
    for cid in sorted(p["children"]):
        if tree["nodes"][cid]["impl"]["kind"] in ("direct", "leaf"):
            lg = _leaf_gate(run, ins, tree, cid, classes)
            if lg["status"] != "pass":
                raise Rejected("leaf-shape", {cid: lg["violations"]})
            uses["children"][cid] = lg["uses"]
    _set_uses(tree, node, uses)
    inherited, back = _revived(run.tree(), tree)
    again = set(back) | {d for c in inherited if tree["nodes"][c]["status"] == "frozen" for d in subtree(tree, c)}
    stale = _recheck_revived(run, ins, tree, classes, again - set(uses["children"]))
    if stale:
        raise Rejected("uses", stale)
    if any(_uses_of(tree, d) for d in again):
        res["revived_uses"] = {d: _uses_of(tree, d) for d in sorted(again, key=_idkey) if _uses_of(tree, d)}
    if uses["glue"] or any(uses["children"].values()):
        res["uses"] = uses
    _architecture(run, ins, tree, classes, g, split=node, node=node)
    # the concern scan (§14.6): a concern two children reach must be stated in both contracts
    g["concerns"] = _concern_gate(run, ins, tree, p, classes)
    if g["concerns"]["status"] != "pass":
        raise Rejected("concerns", g["concerns"]["violations"])
    # composition with children abstract (§5.3): a Lean proof, when jvm2lean can check one
    g["composition"] = gates.lean_gate("composition")
    # realizability (§5.4): each witness against its contract, on HotSpot; Lean when available
    g["realizability"] = {}
    for cid in sorted(p["children"]):
        r = _check_contract_on_hotspot(run, ins, tree, cid, classes)
        g["realizability"][cid] = {"hotspot": r, "lean": gates.lean_gate("prove_contract")}
        if r["status"] == "pass":
            g["realizability"][cid]["model"] = _model_node(run, ins, tree, cid, classes)
        if r["status"] != "pass":
            raise Rejected("realizability", {cid: r["vacuous"] if r["status"] == "fail" else
                                             {e: s["counterexamples"] for e, s in r["per_entry"].items() if s["status"] != "pass"}})
    # the end-to-end re-check on the candidate hybrid (§5.6)
    e2e = end_to_end(run, ins, tree, classes)
    g["end_to_end"] = e2e
    bad = _e2e_rejects(e2e)
    if bad:
        raise Rejected("end-to-end", bad)
    _child_cases(run, ins, tree, node, classes, g, sorted(p["children"], key=_idkey))
    res["hybrid_classes"] = hashes


def _child_cases(run, ins, tree, split, classes, g, kids, leaf=False):
    """Gate child-cases (§17.15), in a run whose target sets `child_cases`: the calls split's
    glue makes at `kids` while the root cases run on the candidate hybrid, each checked by the
    child's contract oracle. A call its code fails is rejected; so is a call outside a child's
    precondition at a split (at a leaf, which cannot change the glue, it is listed); calls the
    oracle cannot judge are counted."""
    from architect import children
    t, _ = target.adopted(run)
    if not t or not t.get("child_cases"):
        return
    try:
        r = children.check(run, ins, tree, split, classes, only=kids, refuted_only=leaf)
    except hotspot.GateError as e:
        raise Rejected("child-cases", str(e))
    g["child_cases"] = r
    if r["status"] != "pass":
        raise Rejected("child-cases", {k: {"outside the contract": v["pre"], "refuted": v["refuted"]}
                                       for k, v in r["children"].items() if v["status"] != "pass"})


def _cost_limit(t):
    """What the architecture gate lets an entry cost under a target of the second edition (§18.7), or None."""
    if not t or t.get("rules", 1) < 2:
        return None
    if t["rules"] >= 3 and t["budgets"].get("entries_costlier") is None:
        return "panel", None               # no ratchet: the panel judges what an entry costs (§18.9)
    return f"decisions+{t['entry_growth']}", lambda cost: target.cost_limit(cost, t["entry_growth"])


def _architecture(run, ins, tree, classes, g, split=None, node=None):
    """The architecture rules on the candidate hybrid, and the ratchet from the hybrid before
    this step to it (architecture.py, DESIGN.md §16.10). Re-run on every record by replay.
    A split replaces the witness of the node it splits: that is decomposition, a first
    refactoring of that level, not new structure getting worse, so its classes are exempt."""
    before = run.tree()
    exempt = set()
    if split and before and split in before["nodes"] and before["nodes"][split]["impl"]["kind"] != "old":
        exempt = set(before["nodes"][split]["impl"].get("classes", []))
    t, _ = target.adopted(run)
    try:
        before_classes = build(run, ins, before)[0] if before and before["nodes"] else None
        g["architecture"] = architecture.gate(run.cache, ins["classes"], before_classes, before or {"nodes": {}},
                                              classes, tree, run.boundary()["entries"], exempt, recompiled(run, ins),
                                              splitting=bool(t and t.get("design_check")), limit=_cost_limit(t))
    except (hotspot.GateError, concerns.ScanError) as e:
        raise Rejected("architecture", str(e))
    if g["architecture"]["status"] != "pass":
        raise Rejected("architecture", g["architecture"]["violations"])
    if t is not None and before_classes is not None:
        # gate target (§17): no goal of the run's target design may get worse with this step
        try:
            gb = _goals(run, ins, before, before_classes, t)
            ga = _goals(run, ins, tree, classes, t)
        except (hotspot.GateError, concerns.ScanError) as e:
            raise Rejected("target", str(e))
        start = round_start(run)
        if node is not None and vetoed(run, node) and start is not None:
            # the step that replaces vetoed code is measured against the start of the round, not
            # against the vetoed code whose numbers the review rejected (§17.13)
            began = _began(ga, start)
            bad = target.ratchet(began, ga, t.get("round_margin"), start, skip=target.ROUND_GOALS + target.unheld(t))
        else:
            bad = target.ratchet(gb, ga, t.get("round_margin"), start, skip=target.ROUND_GOALS + target.unheld(t))
        if start is not None and not any(v["status"] == "open" for v in tree["nodes"].values()):
            # this step closes an improvement round: no goal may end worse than it began
            began = _began(ga, start)
            bad += [f"{v} (against the start of the improvement round)" for v in target.ratchet(began, ga, skip=target.unheld(t))
                    if v not in bad]
        was = {x["goal"]: x["value"] for x in gb}
        g["target"] = {"status": "fail" if bad else "pass", "version": target.VERSION, "violations": bad,
                       "gap": [target.gap(gb), target.gap(ga)],
                       "goals": {x["goal"]: [was.get(x["goal"]), x["value"], x["budget"]] for x in ga}}
        if bad:
            raise Rejected("target", bad)


def _began(now, start):
    """The goals as they were when the improvement round began, from their logged values (the
    log has totals only, so analyzer findings are compared as one total, not per rule)."""
    return [dict({k: v for k, v in x.items() if k not in ("rules", "found")}, value=start[x["goal"]],
                 met=x["budget"] is None or start[x["goal"]] <= x["budget"]) for x in now if x["goal"] in start]


def recompiled(run, ins):
    """Original classes compiled from their own sources by this javac: the baseline that tells
    which methods glue really changed (architecture.py, as _glue_gate's _base_plan does)."""
    return lambda classes: hotspot.compile_hybrid(run.cache, ins["jar"], ins["sources"],
                                                  {"sources": [], "rewrites": {c: {} for c in classes}})[0]


def _concern_gate(run, ins, tree, p, classes):
    """Scan the old code each child's witness reaches. A concern reachable from two or more
    children couples them, so each of them must state it (list it under "concerns" in the
    proposal, and say it in its contract); otherwise the split is rejected before it is
    frozen. Network concerns are reported separately: they cap the child at G1."""
    per, v = {}, []
    for cid in sorted(p["children"]):
        per[cid] = node_scan(run, ins, tree, cid, classes)
    reached = {}
    for cid, sc in per.items():
        for c in sc["concerns"]:
            reached.setdefault(c, []).append(cid)
    for c, cids in sorted(reached.items()):
        if len(cids) < 2 or not c.startswith(concerns.SHARED):
            continue
        silent = [cid for cid in cids if c not in p["children"][cid].get("concerns", [])]
        if silent:
            v.append(f"{c} is reachable from {cids} (e.g. {per[cids[0]]['concerns'][c][0]}); "
                     f"{silent} do not state it: state it in every child that reaches it, or split differently")
    return {"status": "fail" if v else "pass", "violations": v, "version": concerns.VERSION,
            "children": {cid: {"methods": sc["methods"], "concerns": sorted(sc["concerns"]),
                               "network": concerns.network(sc["concerns"])} for cid, sc in per.items()}}


def _leaf_tree(run, node, p, rel):
    """The tree as it would be after accepting this leaf, with paths into the proposal."""
    tree = canon.json.loads(canon.json.dumps(run.tree()))
    n = tree["nodes"][node]
    n["impl"] = {"kind": "leaf", "sources": [f"{rel}/{_inside(s)}" for s in p["sources"]], "classes": p["classes"]}
    n["status"] = "leaf"
    return tree


def _check_leaf(run, ins, node, p, rel, res, draft):
    g = res["gates"]
    tree = _leaf_tree(run, node, p, rel)
    try:
        classes, hashes = build(run, ins, tree)
    except hotspot.GateError as e:
        raise Rejected("build", str(e))
    draft["tree"] = tree
    g["leaf_shape"] = _leaf_gate(run, ins, tree, node, classes)
    if g["leaf_shape"]["status"] != "pass":
        raise Rejected("leaf-shape", g["leaf_shape"]["violations"])
    if g["leaf_shape"]["uses"]:
        tree["nodes"][node]["impl"]["uses"] = g["leaf_shape"]["uses"]
        res["uses"] = {"glue": {}, "children": {node: g["leaf_shape"]["uses"]}}
    if veto_digest(run, classes, tree["nodes"][node]["impl"]["classes"]) in vetoes(run, node):
        raise Rejected("lessons", "this leaf's code was vetoed by a design review at this contract "
                                  "(`reopen --veto`); write a different implementation (§17.13)")
    _architecture(run, ins, tree, classes, g, node=node)
    sc = node_scan(run, ins, tree, node, classes)
    g["concerns"] = {"version": concerns.VERSION, "concerns": sorted(sc["concerns"]),
                     "network": concerns.network(sc["concerns"])}
    if tree["nodes"][node]["contract"].get("kind") == "root":
        # a leaf at the root (§17.12: one in-place leaf for the whole system): its contract is
        # the roots themselves, which the end-to-end gate below runs on every root case
        r = {"status": "pass", "per_entry": {}, "vacuous": [], "root": True}
        g["contract"] = {"hotspot": r, "lean": gates.lean_gate("prove_contract")}
    else:
        r = _check_contract_on_hotspot(run, ins, tree, node, classes)
        g["contract"] = {"hotspot": r, "lean": gates.lean_gate("prove_contract")}
    if r["status"] == "pass" and not r.get("root"):
        g["contract"]["model"] = _model_node(run, ins, tree, node, classes)
    if r["status"] != "pass":
        raise Rejected("contract", {e: s["counterexamples"] for e, s in r["per_entry"].items() if s["status"] != "pass"} or r["vacuous"])
    e2e = end_to_end(run, ins, tree, classes)
    g["end_to_end"] = e2e
    bad = _e2e_rejects(e2e)
    if bad:
        raise Rejected("end-to-end", bad)
    par = tree["nodes"][node]["parent"]
    if par and tree["nodes"][par]["status"] == "frozen":
        # the calls the parent's glue really makes at this leaf, on this leaf (§17.15)
        _child_cases(run, ins, tree, par, classes, g, [node], leaf=True)
    res["hybrid_classes"] = hashes


def _ancestors(tree, nid):
    out = []
    while nid:
        out.append(nid)
        nid = tree["nodes"][nid]["parent"]
    return out


# ================================================================ freeze / leaf (§5.5, §5.7)

def _copy(run, rel_paths, dest, src_root, fresh=None):
    """Copy files of a record into a node's frozen directory, keeping their paths relative to
    the record; return the new run-relative paths. A destination is never written twice."""
    out = []
    if fresh is not None and dest not in fresh:
        shutil.rmtree(run.p(dest), ignore_errors=True)
        fresh.add(dest)
    for s in rel_paths:
        if _FROZEN.match(s) and "/records/" not in s:
            out.append(s)                  # already frozen elsewhere: refer to it
            continue
        dst = f"{dest}/{os.path.relpath(s, src_root)}"
        if os.path.exists(run.p(dst)):
            raise Rejected("syntax", f"two files would be frozen at {dst}")
        os.makedirs(os.path.dirname(run.p(dst)), exist_ok=True)
        shutil.copyfile(run.p(s), run.p(dst))
        out.append(dst)
    return out


def _digests(run, paths):
    return {x: canon.sha256_text(canon.normalized_text(run.p(x))) for x in sorted(paths)}


def downgrades(run):
    """Signed downgrade entries: a human file (DESIGN.md §8.3, §16.5), checked by CI. An
    automatic run has none: a grade never drops, and a step that would lower one is rejected."""
    if automatic(run):
        return []
    return canon.load(run.p("downgrades.json"), {"downgrades": []})["downgrades"]


def _ratchet_or_reject(run, new_grades):
    bad = grades.ratchet(run.grades(), new_grades, downgrades(run))
    if bad:
        raise Rejected("ratchet", bad)


def freeze(run, node, d, c):
    """Apply an accepted split (from its record directory `d`): §5.5."""
    p, d, rel = _load_proposal(run, d)
    name = run.rel(d)
    tree = run.tree()
    cand = _candidate_tree(run, node, p, rel)
    pin = jvm2lean.pin()
    # move the accepted files under nodes/ and pin the child contracts' digests
    n = cand["nodes"][node]
    fresh = set()
    n["glue"]["sources"] = _copy(run, n["glue"]["sources"], f"nodes/{node}/glue", rel, fresh)
    n["glue"]["source_digests"] = _digests(run, n["glue"]["sources"])
    n["split"]["proposal"] = name
    n["split"]["digest"] = c["split_digest"]
    for cid in n["split"]["children"]:
        ch = cand["nodes"][cid]
        k = ch["contract"]
        k["lean"] = _copy(run, [k["lean"]], f"nodes/{cid}/contract", rel, fresh)[0]
        k["depends"] = _copy(run, k["depends"], f"nodes/{cid}/contract", rel, fresh)
        k["cases"] = _copy(run, [k["cases"]], f"nodes/{cid}/contract", rel, fresh)[0]
        k["oracle_sources"] = _copy(run, k["oracle_sources"], f"nodes/{cid}/contract", rel, fresh)
        k["digest"] = gates.statement_digest(run.dir, _contract_files(k), pin)
        k["check_digest"] = gates.check_digest(run.dir, k["oracle_sources"] + [k["cases"]])
        if ch.get("survived_from"):
            continue            # its code is the withdrawn node's, already frozen and pinned (§14.4)
        ch["impl"]["sources"] = _copy(run, ch["impl"]["sources"], f"nodes/{cid}/impl", rel, fresh)
        ch["impl"]["source_digests"] = _digests(run, ch["impl"]["sources"])
        if ch["impl"]["kind"] == "direct":
            ch["status"] = "leaf"       # new code that passed the leaf shape check: nothing old below it
    _set_uses(cand, node, c.get("uses", {}))
    for d, u in sorted(c.get("revived_uses", {}).items()):      # what revived work calls, re-checked (§5.2a)
        v = cand["nodes"][d]
        for part in ([v["glue"]] if v["status"] == "frozen" else []) + [v["impl"]]:
            if part.get("uses"):
                part["uses"] = {e: u.get(e, m) for e, m in part["uses"].items()}
    k_new = tree["hybrid"] + 1
    cand["hybrid"] = k_new
    ins = inputs(run)
    classes, hashes = build(run, ins, cand)
    e2e = end_to_end(run, ins, cand, classes)
    if _e2e_rejects(e2e):
        raise Rejected("end-to-end", _e2e_rejects(e2e))
    # grades
    gl = canon.json.loads(canon.json.dumps(run.grades()))
    _revive_grades(tree, cand, gl)
    for k, o in sorted(gl["obligations"].items()):
        if o.get("uses") and o["node"] in c.get("revived_uses", {}):
            v = cand["nodes"][o["node"]]
            part = v["glue"] if o["kind"] == "composition" else v["impl"]
            o["uses"] = _reliance(run, cand, gl, part.get("uses", {}))
    comp = grades.grade_of({"lean_universal": c["gates"]["composition"]})
    glue_uses = _reliance(run, cand, gl, n["glue"].get("uses", {}))
    gl["obligations"][f"composition:{node}:{c['digest'][:12]}"] = {
        "node": node, "kind": "composition", "grade": comp, "basis": {},
        **({"uses": glue_uses} if glue_uses else {}),
        "gates": {"lean": c["gates"]["composition"]["status"]}}
    for cid in n["split"]["children"]:
        ch = cand["nodes"][cid]
        hs = c["gates"]["realizability"][cid]["hotspot"]
        m = c["gates"]["realizability"][cid].get("model") or gates.lean_gate("model_differential")
        g = grades.grade_of({"hotspot": hs, "model": m,
                             "lean_universal": c["gates"]["realizability"][cid]["lean"]})
        net = c["gates"]["concerns"]["children"][cid]["network"]
        if net:
            g = "G1"        # jvm2lean's proof machine cannot run socket I/O (gap G-9): unverified
        kind = "contract" if ch["status"] == "leaf" else "realizability"
        cu = _reliance(run, cand, gl, ch["impl"].get("uses", {}))
        gl["obligations"][f"{kind}:{cid}:{canon.digest_obj(ch['impl'])[:12]}"] = {
            "node": cid, "kind": kind, "grade": g, "basis": grades.basis_of(g, {"hotspot": _sample(hs)}),
            **({"uses": cu} if cu else {}),
            **({"survived_from": ch["survived_from"]} if ch.get("survived_from") else {}),
            **({"unverified": {"network": net, "gap": concerns.NETWORK_GAP, "issues": jvm2lean.issue_links([concerns.NETWORK_ISSUE])}} if net else {}),
            "gates": {"hotspot": hs["status"], "model": m["status"],
                      "lean": c["gates"]["realizability"][cid]["lean"]["status"]}}
    _update_roots(run, gl, e2e, cand)
    _ratchet_or_reject(run, gl)
    run.write("tree.lock", cand)
    run.write("grades.lock", gl)
    write_hybrid(run, k_new, hashes, e2e, f"split of {node} ({name})")
    step = run.log({"cmd": "freeze", "node": node, "proposal": name, "record": name, "children": n["split"]["children"],
                    "approved": _approved(run, c), "hybrid": k_new, "grades": {k: v["grade"] for k, v in sorted(gl["obligations"].items())}})
    return {"result": "frozen", "node": node, "proposal": name, "children": n["split"]["children"], "hybrid": k_new, "step": step}


def _approved(run, c):
    """Who froze a step, and on what: architect, once these gates passed (no person signs a
    freeze under any policy; the roots' policy is recorded alongside)."""
    # the architecture gate (§16.10) came after runs were logged; its result stays in the
    # record's check.json, so the run log replays byte for byte
    return {"by": AUTOMATIC_BY, "policy": gate_policy(run), "gates": sorted(g for g in c.get("gates", {}) if g != "architecture"),
            "digest": c.get("split_digest") or c.get("digest")}


def _update_roots(run, gl, e2e, tree):
    # the roots' gates first: the cap below reads the end-to-end grade of the roots that pin
    # a settled entry, and CI (`regrade`) reads it from the gates finally written
    for rid in e2e["roots_on_hotspot"]:
        o = gl["obligations"].setdefault(f"root:{rid}", {"node": ROOT_NODE, "kind": "root", "grade": "G1", "basis": {}})
        o["gates"] = _gate_states(e2e, rid)
    # an obligation that calls settled entries is graded no higher than they are (§8.2a)
    capped = _capped(gl, {k: _own_grade(o) for k, o in gl["obligations"].items()})
    for k, o in gl["obligations"].items():
        if o.get("uses"):
            if o["grade"] != capped[k] and capped[k] == "G1":
                o["basis"] = {}         # a G1 rests on no sample or domain
            o["grade"] = capped[k]
    live = [o for o in gl["obligations"].values() if o["kind"] != "root"]
    compositional = grades.compositional(o["grade"] for o in live)
    for rid, g in _root_grades(run, e2e, compositional).items():
        gl["obligations"][f"root:{rid}"] = {"node": ROOT_NODE, "kind": "root", "grade": g, "basis": _root_basis(e2e, rid, g),
                                            "gates": _gate_states(e2e, rid)}


def leaf(run, node, d, c):
    """Apply an accepted leaf (from its record directory `d`): §5.7."""
    p, d, rel = _load_proposal(run, d)
    name = run.rel(d)
    tree = run.tree()
    n = tree["nodes"][node]
    old_key = next((k for k, o in run.grades()["obligations"].items() if o["node"] == node and o["kind"] in ("realizability", "contract")), None)
    n.pop("vetoed", None)
    n["impl"] = {"kind": "leaf", "sources": [f"{rel}/{s}" for s in p["sources"]], "classes": p["classes"]}
    n["impl"]["sources"] = _copy(run, n["impl"]["sources"], f"nodes/{node}/leaf", rel, set())
    n["impl"]["source_digests"] = _digests(run, n["impl"]["sources"])
    n["impl"]["proposal"] = name
    if c["gates"]["leaf_shape"].get("uses"):
        n["impl"]["uses"] = c["gates"]["leaf_shape"]["uses"]
    n["status"] = "leaf"
    tree["hybrid"] += 1
    ins = inputs(run)
    classes, hashes = build(run, ins, tree)
    e2e = end_to_end(run, ins, tree, classes)
    if _e2e_rejects(e2e):
        raise Rejected("end-to-end", _e2e_rejects(e2e))
    gl = canon.json.loads(canon.json.dumps(run.grades()))
    if old_key:
        gl["retired"][old_key] = gl["obligations"].pop(old_key)
    hs = c["gates"]["contract"]["hotspot"]
    m = c["gates"]["contract"].get("model") or gates.lean_gate("model_differential")
    g = grades.grade_of({"hotspot": hs, "model": m, "lean_universal": c["gates"]["contract"]["lean"]})
    net = c["gates"]["concerns"]["network"]
    if net:
        g = "G1"            # socket I/O does not run on jvm2lean's proof machine (gap G-9)
    lu = _reliance(run, tree, gl, n["impl"].get("uses", {}))
    gl["obligations"][f"contract:{node}:{canon.digest_obj(n['impl'])[:12]}"] = {
        "node": node, "kind": "contract", "grade": g, "basis": grades.basis_of(g, {"hotspot": _sample(hs)}),
        **({"uses": lu} if lu else {}),
        **({"unverified": {"network": net, "gap": concerns.NETWORK_GAP, "issues": jvm2lean.issue_links([concerns.NETWORK_ISSUE])}} if net else {}),
        "gates": {"hotspot": hs["status"], "model": m["status"],
                  "lean": c["gates"]["contract"]["lean"]["status"]}}
    _update_roots(run, gl, e2e, tree)
    g = gl["obligations"][f"contract:{node}:{canon.digest_obj(n['impl'])[:12]}"]["grade"]     # capped (§8.2a)
    _ratchet_or_reject(run, gl)
    run.write("tree.lock", tree)
    run.write("grades.lock", gl)
    write_hybrid(run, tree["hybrid"], hashes, e2e, f"leaf for {node} ({name})")
    step = run.log({"cmd": "leaf", "node": node, "proposal": name, "record": name, "hybrid": tree["hybrid"], "grade": g,
                    "approved": _approved(run, c)})
    return {"result": "leaf", "node": node, "proposal": name, "hybrid": tree["hybrid"], "step": step}


@_exclusive
def submit(run, node, step, author=None):
    """The submit gate of a creative step (§16.3). Runs every gate on nodes/<node>/work/. On
    failure nothing in the state changes and the reasons are returned (and left in
    work/check.json). On success the work becomes a record (§16.4) and is applied."""
    if step not in STEPS:
        if step in ("prove", "formalise"):
            gate = "prove_contract" if step == "prove" else "elaborate_statement"
            g = jvm2lean.unavailable(gate)
            ok, _ = jvm2lean.gate_status(gate)
            return {"result": "unavailable", "step": step, "gate": g,
                    "why": "needs jvm2lean capabilities that are missing here: " + ", ".join(g["missing"]) if not ok
                           else "this machine has what the gate needs, but architect does not run Lean proofs yet",
                    "issues": jvm2lean.issue_links(g["issues"])}
        raise SystemExit(f"unknown step {step}")
    try:
        _not_in_worktree(run)
    except Rejected as e:
        return {"result": "rejected", "gate": e.gate, "explanation": e.detail}
    work = run.p("nodes", node, "work")
    if not os.path.isdir(work):
        return {"result": "rejected", "gate": "syntax", "explanation": f"no work directory nodes/{node}/work/"}
    for f in os.listdir(work):          # a submit killed while it wrote check.json leaves this; it is not work
        if f.startswith(".check.json.") and f.endswith(".tmp"):
            os.remove(os.path.join(work, f))
    c = check(run, node, work, step, advise=True)
    canon.dump(os.path.join(work, "check.json"), c)
    if not c["passed"]:
        return {"result": "rejected", "node": node, "step": step, "gate": c["rejected_by"], "explanation": c["explanation"],
                **({"feedback": c["feedback"]} if "feedback" in c else {})}
    key = record_key(run, node, step)
    rec = run.p("nodes", node, "records", key)
    try:
        with run.transaction(f"{step} {node}"):
            if os.path.exists(rec):
                shutil.rmtree(rec)
            shutil.copytree(work, rec, ignore=shutil.ignore_patterns(TAKEN))
            canon.dump(os.path.join(rec, "meta.json"), {"key": key, "step": step, "node": node, "protocol": PROTOCOL,
                                                        "author": author or os.environ.get("ARCHITECT_AUTHOR", "unknown")})
            r = apply(run, node, rec, c)
    except Rejected as e:
        return {"result": "rejected", "node": node, "step": step, "gate": e.gate, "explanation": e.detail}
    shutil.rmtree(work)
    return dict(r, feedback=c["feedback"]) if "feedback" in c else r


def apply(run, node, rec, c):
    return freeze(run, node, rec, c) if c["kind"] == "split" else leaf(run, node, rec, c)


@_step
def replay(run, node, rec_rel):
    """Use a record: the gates are re-run on it every time (a record is data, not trust)."""
    rec = run.p(rec_rel)
    c = check(run, node, rec)
    if not c["passed"]:
        return {"result": "rejected", "node": node, "record": rec_rel, "gate": c["rejected_by"],
                "explanation": c["explanation"], "why": "the record no longer passes its gates"}
    r = apply(run, node, rec, c)
    r["replayed"] = rec_rel
    return r


# ================================================================ evidence (jvm2lean's gates)

def evidence_offer(run):
    """(gates the run should enable now, gates it uses that this machine lacks)."""
    en = enabled(run)
    lacking = {g: jvm2lean.wired_status(g)[1] for g in en if not jvm2lean.wired_status(g)[0]}
    new = [g for g in jvm2lean.wired_gates() if g not in en and jvm2lean.wired_status(g)[0]]
    return new, lacking


@_step
def evidence(run, gates_=None, slice_=DEFAULT_MODEL_SLICE):
    """Enable jvm2lean's wired gates for this run and gather their evidence for the current
    state: every live contract and realizability obligation is checked again on its own sample,
    now also in jvm2lean's model, and every root on the current hybrid. A grade only rises
    (the ratchet still applies); nothing else changes. From this step on, every step of the run
    runs these gates, and a machine without them cannot continue the run. The step is logged,
    and a replay repeats it with the gates it names (`gates_`).
    `slice_` (0: every case) is how many admitted cases of each entry the model runs; it can
    grow by a later `evidence`, never shrink."""
    want = sorted(set(enabled(run)) | set(gates_ if gates_ is not None else evidence_offer(run)[0]))
    cur = model_slice(run) if enabled(run) else None
    grows = bool(enabled(run)) and cur is not None and (not slice_ or slice_ > cur)
    if enabled(run) and slice_ and (cur is None or slice_ < cur):
        raise Rejected("state", f"the model runs {'every case' if cur is None else f'{cur} cases per entry'} "
                                f"already: the slice only grows")
    if want == enabled(run) and not grows:
        raise Rejected("state", "no jvm2lean gate to enable: " + (f"the run already uses {want}" if want else
                                "none is available on this machine (architect capabilities)"))
    for g in want:
        ok, missing = jvm2lean.wired_status(g)
        if not ok:
            raise Rejected("jvm2lean", f"gate {g} needs {', '.join(missing)}, which this machine lacks "
                                       "(scripts/setup-jvm2lean.sh sets it up)")
    if assigned(run):
        raise Rejected("state", f"this is a worktree assigned to {assigned(run)}: enable gates in the main checkout")
    if run.roots().get("status") != "approved":
        raise Rejected("state", "the roots are not approved yet: enable gates once they are")
    tree = canon.json.loads(canon.json.dumps(run.tree()))
    old = run.grades()
    gl = canon.json.loads(canon.json.dumps(old))
    gl["evidence_gates"] = want
    if slice_:
        gl["model_slice"] = slice_
    else:
        gl.pop("model_slice", None)
    run.forced_gates = want              # the gates below run as enabled; nothing is written until all pass
    run.forced_slice = slice_ or 0
    try:
        ins = inputs(run)
        classes, hashes = build(run, ins, tree)
        raised = {}
        todo = []
        for key, o in sorted(gl["obligations"].items()):
            if o["kind"] not in ("contract", "realizability") or o.get("unverified"):
                continue
            n = tree["nodes"].get(o["node"])
            if n is None or n["status"] == "withdrawn" or n["contract"].get("kind") != "child":
                continue
            todo.append((key, o))
        hs_of = {}
        for _, o in todo:
            if o["node"] not in hs_of:
                hs_of[o["node"]] = _check_contract_on_hotspot(run, ins, tree, o["node"], classes)
                if hs_of[o["node"]]["status"] != "pass":
                    raise Rejected("contract", {o["node"]: "its contract no longer holds on HotSpot in the current hybrid"})
        m_of = _model_nodes(run, ins, tree, sorted(hs_of, key=_idkey), classes)
        for key, o in todo:
            o["gates"]["model"] = m_of[o["node"]]["status"]
        # each grade as regrade computes it: from the recorded gates, capped by settled entries it uses
        capped = _capped(gl, {k: _own_grade(o) for k, o in gl["obligations"].items()})
        for key, o in todo:
            hs, g = hs_of[o["node"]], capped[key]
            if grades.ge(o["grade"], g):
                continue
            raised[key] = [o["grade"], g]
            o["grade"] = g
            o["basis"] = grades.basis_of(g, {"hotspot": _sample(hs)})
        e2e = end_to_end(run, ins, tree, classes)
        if _e2e_rejects(e2e):
            raise Rejected("end-to-end", _e2e_rejects(e2e))
        before = {k: o["grade"] for k, o in gl["obligations"].items() if o["kind"] == "root"}
        _update_roots(run, gl, e2e, tree)
        for k, g in before.items():
            if gl["obligations"][k]["grade"] != g:
                raised[k] = [g, gl["obligations"][k]["grade"]]
        gl["evidence_gates"] = want
        if slice_:
            gl["model_slice"] = slice_
        bad = grades.ratchet(old, gl, downgrades(run))
        if bad:
            raise Rejected("ratchet", bad)
    finally:
        run.forced_gates = None
        run.forced_slice = None
    tree["hybrid"] += 1
    run.write("tree.lock", tree)
    run.write("grades.lock", gl)
    write_hybrid(run, tree["hybrid"], hashes, e2e, f"evidence from jvm2lean ({', '.join(want)}) on hybrid {tree['hybrid'] - 1}")
    step = run.log({"cmd": "evidence", "gates": want, "model_slice": slice_ or None, "jvm2lean": jvm2lean.pin()["commit"],
                    "hybrid": tree["hybrid"], "raised": raised})
    return {"result": "evidence", "gates": want, "model_slice": slice_ or None, "hybrid": tree["hybrid"],
            "raised": raised, "step": step}


# ================================================================ climb (§14.3)

def lowest_common_ancestor(tree, nodes):
    paths = [list(reversed(_ancestors(tree, n))) for n in nodes]
    lca = None
    for level in zip(*paths):
        if all(x == level[0] for x in level):
            lca = level[0]
        else:
            break
    return lca


def climb_target(tree, node, explanation):
    """The node whose split is withdrawn: the lowest common ancestor of the node where the
    event happened and every node whose contract the failure depends on, moved up to the
    nearest node that has a split (a node with no split has nothing to withdraw). Pure."""
    a = lowest_common_ancestor(tree, [node] + sorted(explanation))
    while a and tree["nodes"][a]["status"] != "frozen":
        a = tree["nodes"][a]["parent"]
    return a


def subtree(tree, nid):
    out = [nid]
    for c, n in sorted(tree["nodes"].items()):
        if n["parent"] == nid and n["status"] != "withdrawn":
            out += subtree(tree, c)
    return out


def _still_settled(run, tree, below, unsettled):
    """Entries settled by an ancestor of the withdrawn subtree whose code cannot reach it:
    their closure in the current hybrid touches no class of the subtree's new code and no
    class its interface names. Withdrawing below changes nothing they run, so they stay
    settled (an ancestor's own glue entry, for example, that calls only other children)."""
    cand = {e: c["node"] for e, c in settled_candidates(run, tree).items() if c["node"] in unsettled - below}
    if not cand or "inputs" not in run.config:
        return set()                  # nothing to read the code from: keep the strict rule
    ins = inputs(run)
    classes, _ = build(run, ins, tree)
    near = set()
    for b in below:
        near |= {architecture.top(gates.method_key(sig)[0]) for sig in tree["nodes"][b]["interface"]}
        near |= {architecture.top(c) for c in _new_classes({"nodes": {b: dict(tree["nodes"][b], parent=None)}}, b, classes)}
    ix = dict(concerns.index(run.cache, ins["classes"]))
    ix.update(concerns.index(run.cache, classes))
    subs, memo = architecture._subtypes(ix), {}
    keep = set()
    for e in sorted(cand):
        if concerns.split_mid(e)[0] not in ix:
            continue
        reach = architecture.closure(ix, subs, [e], memo)
        # a near class named anywhere in the closure (a call, a field, a type in a descriptor)
        # could reach the subtree, through a JDK callback too (toString, compare): not kept
        named = set()
        for x in reach:
            c, sig = concerns.split_mid(x)
            named.add(c)
            named |= {t.replace("/", ".") for t in re.findall(r"L([^;]+);", sig)}
            for _, owner, _, d in ix[c]["methods"][sig]["insns"]:
                named.add(owner)
                named |= {t.replace("/", ".") for t in re.findall(r"L([^;]+);", d or "")}
        if not any(architecture.top(n) in near for n in named):
            keep.add(e)
    return keep


def _code_users(run, tree, below, unsettled, keep=()):
    """New code outside `below` (glue, the rewritten entries of a split, leaves) that calls a
    settled entry of a node in `unsettled`, read from the class files of the current hybrid.
    This also finds calls that older rules admit without recording them (a method of a class
    the glue rewrites, or of an interface type), so no withdrawal puts old code under them."""
    ents = {e: c["node"] for e, c in settled_candidates(run, tree).items() if c["node"] in unsettled and e not in keep}
    if not ents:
        return []
    ins = inputs(run)
    classes, _ = build(run, ins, tree)
    out = []
    for x, v in sorted(tree["nodes"].items(), key=lambda kv: _idkey(kv[0])):
        if v["status"] == "withdrawn" or x in below:
            continue
        look = {}
        if v["status"] == "frozen":
            for c in _new_classes({"nodes": {x: dict(v, parent=None)}}, x, classes):
                look[c] = None
            for cls in v["glue"].get("rewrites", {}):
                look[cls] = {gates.method_key(sig)[1] for sig in v["interface"] if gates.method_key(sig)[0] == cls}
        elif v["impl"]["kind"] != "old":
            for c in _new_classes({"nodes": {x: dict(v, parent=None)}}, x, classes):
                look[c] = None
        for cls, ms in sorted(look.items()):
            if not os.path.exists(os.path.join(classes, cls.replace(".", os.sep) + ".class")):
                continue
            for m, o, mem, op in sorted(hotspot.references(classes, cls, ms, typed=True)):
                if op == "invokestatic" and f"{o}.{mem}" in ents:
                    out.append(f"{x} calls {o}.{mem} (settled by {ents[o + '.' + mem]}) in {cls}.{m}")
    return sorted(set(out))


def _withdraw(run, target, why):
    """Withdraw target's split: its subtree is withdrawn, the obligations there retired, the
    node goes back to the frontier with its old implementation, the roots are re-checked on
    the resulting hybrid, and the lessons recorded under it are carried up to it (§14.4,
    §14.5). Returns (tree, grades, hashes, e2e, withdrawn, split digest); writes nothing."""
    tree = run.tree()
    gone = subtree(tree, target)[1:]
    # a settled entry that new code elsewhere calls stays settled (§5.2a): withdrawing below
    # it would put old code back under that caller, whose checks relied on the entry's roots
    below = set(subtree(tree, target))
    unsettled = below | set(_ancestors(tree, target))
    keep = _still_settled(run, tree, below, unsettled)
    users = [f"{x} calls {e} (settled by {m})" for x, v in sorted(tree["nodes"].items())
             if v["status"] != "withdrawn" and x not in below
             for e, m in sorted(_uses_of(tree, x).items()) if m in unsettled and e not in keep]
    if not users:
        users = _code_users(run, tree, below, unsettled, keep)
    if users:
        raise Rejected("uses", f"withdrawing {target}'s split would unsettle entries that new code outside it "
                               f"calls: {'; '.join(users[:5])}. Climb to a node that contains those callers too "
                               "(name them in the explanation)")
    gl = canon.json.loads(canon.json.dumps(run.grades()))
    retired = {}
    for k in sorted(gl["obligations"]):
        o = gl["obligations"][k]
        if o["node"] in gone or (o["node"] == target and o["kind"] == "composition"):
            gl["retired"][k] = gl["obligations"].pop(k)
            retired.setdefault(o["node"], []).append(k)
    carried = []
    for g in gone:
        les = lessons_of(run, tree, g)
        carried += [dict(l, carried_from=les["contract"]) for l in les["lessons"] if "carried_from" not in l]
        carried += [dict(l) for l in les["lessons"] if "carried_from" in l]
    for g in gone:
        tree["nodes"][g]["withdrawn_from"] = tree["nodes"][g]["status"]     # what §14.4 may revive
        tree["nodes"][g]["status"] = "withdrawn"
        tree["nodes"][g]["retired_obligations"] = retired.get(g, [])     # and what comes back with it
        tree["nodes"][g].pop("revived", None)
    t = tree["nodes"][target]
    digest = t.get("split", {}).get("digest")
    t["status"] = "open"
    t.pop("glue", None)
    t.pop("split", None)
    tree["hybrid"] += 1
    ins = inputs(run)
    classes, hashes = build(run, ins, tree)
    e2e = end_to_end(run, ins, tree, classes)
    _update_roots(run, gl, e2e, tree)
    _ratchet_or_reject(run, gl)
    return tree, gl, hashes, e2e, gone, digest, carried


def _add_lessons(les, new):
    for l in new:
        if l not in les["lessons"]:
            les["lessons"].append(l)


def _not_in_worktree(run):
    check_format(run.tree())
    mine = assigned(run)
    if mine:
        raise Rejected("state", f"this is a worktree assigned to {mine}: only `check` here; submit from the main "
                                f"checkout with `architect submit {mine} <step> --from <this worktree>`")


@_step
def climb(run, node, explanation, lesson):
    """Withdraw the split the explanation points at (§14.3, §14.4) and record a lesson there.
    The lesson and the withdrawn split's digest (a nogood) are kept under the target's
    contract digest; one use of that contract's re-decomposition budget is charged."""
    _not_in_worktree(run)
    ok, w = roots_approved(run)
    if not ok:
        raise Rejected("state", w)
    tree = run.tree()
    for x in [node] + list(explanation):
        if x not in tree["nodes"] or tree["nodes"][x]["status"] == "withdrawn":
            raise Rejected("climb", f"{x} is not a live node of the tree")
    target = climb_target(tree, node, explanation)
    if target is None:
        raise Rejected("climb", "no decomposed ancestor to withdraw")
    lesson = dict(lesson)
    if lesson.get("kind") == "ban-contract":
        # a contract shown too weak (or wrong) for its parent: banned by content (§14.5), so
        # no later split of the target may give any child that contract again, under any id
        nodes = lesson.get("nodes") or []
        for x in nodes:
            if x not in tree["nodes"] or tree["nodes"][x]["contract"].get("kind") != "child":
                raise Rejected("climb", f"ban-contract: {x} is not a child node with a contract")
        lesson["contracts"] = sorted(contract_key(run, tree, x) for x in nodes)
    les = lessons_of(run, tree, target)

    def same(l):
        if l.get("kind") != lesson.get("kind"):
            return False
        if lesson.get("kind") == "ban-contract":
            return set(lesson["contracts"]) <= set(l.get("contracts", []))
        return l.get("members") == lesson.get("members")
    if any(same(l) for l in les["lessons"] if "carried_from" not in l):
        if automatic(run):
            raise Rejected("climb", f"the same lesson is already recorded at {target}: a repeated climb is refused "
                                    "(§14.5); find a different split or a different lesson")
        return {"result": "await-human", "why": f"lesson already recorded at {target}: a repeated climb (§14.5)"}
    key = contract_key(run, tree, target)
    tree, gl, hashes, e2e, gone, digest, carried = _withdraw(run, target, "climb")
    _add_lessons(les, carried)
    les["lessons"].append(dict(lesson, explanation=sorted(explanation), event_at=node))
    if digest:
        les["nogoods"].append({"digest": digest, "kind": "discovery", "node": target})
    run.write(f"lessons/{key}.json", les)
    b = run.budget()
    b["used"][key] = b["used"].get(key, 0) + 1
    run.write("budget.json", b)
    run.write("tree.lock", tree)
    run.write("grades.lock", gl)
    write_hybrid(run, tree["hybrid"], hashes, e2e, f"climb to {target} from {node}")
    step = run.log({"cmd": "climb", "event_at": node, "target": target, "withdrawn": gone, "hybrid": tree["hybrid"],
                    "explanation": sorted(explanation), "lesson": lesson})
    return {"result": "climbed", "target": target, "withdrawn": gone, "hybrid": tree["hybrid"], "step": step}


@_step
def revisit(run, node, why, goal=None):
    """Withdraw a frozen split because another alternative looks cheaper (§14.5, §15.3). No
    lesson is recorded, but the split becomes a nogood at its contract, so it is not proposed
    again, and the withdrawal is charged to the contract's small revisit budget, not to the
    budget meant for discoveries. With `goal` (a run with a target, when `decide` says
    improve): a round of improvement toward that unmet goal, charged to the target's rounds
    instead (§17.3)."""
    _not_in_worktree(run)
    tree = run.tree()
    n = tree["nodes"].get(node)
    if n is None or n["status"] != "frozen":
        raise Rejected("state", f"{node} is not a frozen node: only a split can be revisited")
    ok, w = roots_approved(run)
    if not ok:
        raise Rejected("state", w)
    key = contract_key(run, tree, node)
    b = run.budget()
    limit = run.config.get("revisit_budget", 1)
    gap_now, values = _improvement_round(run, goal) if goal is not None else (None, None)
    if goal is None and b.setdefault("revisits", {}).get(key, 0) >= limit:
        raise Rejected("budget", f"the revisit budget of {node}'s contract ({limit}) is spent; a human decides")
    les = lessons_of(run, tree, node)
    tree, gl, hashes, e2e, gone, digest, carried = _withdraw(run, node, "revisit")
    _add_lessons(les, carried)
    les["nogoods"].append({"digest": digest, "kind": "cost", "node": node, "why": why})
    run.write(f"lessons/{key}.json", les)
    if goal is not None:
        b["improvements"] = b.get("improvements", 0) + 1
    else:
        b["revisits"][key] = b["revisits"].get(key, 0) + 1
    run.write("budget.json", b)
    run.write("tree.lock", tree)
    run.write("grades.lock", gl)
    write_hybrid(run, tree["hybrid"], hashes, e2e, f"revisit of {node} for cost")
    step = run.log({"cmd": "revisit", "node": node, "withdrawn": gone, "hybrid": tree["hybrid"], "why": why,
                    **({"goal": goal, "gap": gap_now, "goals": values} if goal is not None else {})})
    return {"result": "revisited", "node": node, "withdrawn": gone, "hybrid": tree["hybrid"], "step": step}


# ================================================================ the target design (§17)

def _goals(run, ins, tree, classes, t):
    """The design goals of the run's target on one hybrid (target.py); with `design_check`, what
    the outside analyzers find on its clean tree is one of them (§18.1)."""
    out = _measured_goals(run, ins, tree, classes, t)
    if not t.get("design_check"):
        return out
    found = _findings(run, ins, tree, t)[1]
    g = target.analyzer_goal(found, (), t["budgets"]["analyzer_findings"], _original(run, ins, t))
    g["found"] = {}
    for x in found:
        g["found"].setdefault(f"{x['tool']}:{x['rule']}", []).append(x["key"])
    if t.get("analyzer_share") is None:
        return out + [g]
    # much better than the original (§18.13): of its findings a share at most is left, excepted or not
    return out + [g, target.share_goal(found, _original(run, ins, t), t["analyzer_share"])]


def clean_tree(run, ins, tree, t):
    """The clean standalone tree (assemble.py) of the hybrid `tree` describes: its directory in
    the cache, with src/main/java and classes, and the digest of its sources. While nodes are
    open it holds their adapters too."""
    from architect import assemble
    excluded = sorted((t or {}).get("drop_api", {}))
    base = os.path.join(run.cache, "trees")
    os.makedirs(base, exist_ok=True)
    tmp = tempfile.mkdtemp(dir=base)
    try:
        assemble.export(run, tree, _plan(run, tree), ins["sources"], tmp)
        key = canon.digest_obj({"code": assemble.CODE, "java": hotspot.java_version(), "excluded": excluded,
                                "files": assemble.tree_files(tmp)})[:24]
        d = os.path.join(base, key)
        if not os.path.isdir(d):
            assemble.prune(run.cache, tmp, excluded)
            assemble.compile_tree(tmp, os.path.join(tmp, "classes"))
            try:
                os.rename(tmp, d)
            except OSError:             # another process made it first
                pass
    finally:
        shutil.rmtree(tmp, ignore_errors=True)
    return d, canon.digest_obj(assemble.tree_files(os.path.join(d, assemble.SRC)))


def _findings(run, ins, tree, t):
    """(digest of the clean tree, the analyzers' findings on it). The adapters of open nodes are
    scaffolding the next step replaces, and the target's keep_old classes stay as they are on
    purpose: what is found in either does not count."""
    from architect import analyzers, assemble, baseline, feedback
    d, digest = clean_tree(run, ins, tree, t)
    found = analyzers.analyze(run.cache, os.path.join(d, assemble.SRC), os.path.join(d, "classes"))
    if t.get("rules", 1) >= baseline.EDITION:           # a mark that silences an analyzer counts as a finding (§18.12)
        found = found + baseline.marks(feedback.sources(os.path.join(d, assemble.SRC)))
    return digest, analyzers.without(found, _not_judged(tree, d, t))


def _original(run, ins, t):
    """What counts on the original, which from the fourth edition on is the measure of the re-design (§18.12);
    None under an older edition, where every finding counts."""
    from architect import baseline
    if t.get("rules", 1) < baseline.EDITION:
        return None
    return baseline.of(run.cache, ins["sources"], ins["classes"], t.get("keep_old", []))


def _not_judged(tree, d, t):
    """The classes of the clean tree in `d` whose findings do not count: see _findings."""
    from architect import assemble
    open_ = {architecture.top(c) for n in tree["nodes"].values() if n["status"] == "open" and n["impl"]["kind"] not in ("old", "leaf")
             for c in n["impl"].get("classes", [])}
    return open_ | assemble.kept(d, t)


def _design_goals(run, ins, tree, t, gs):
    """The goals `gs` as the panel's record on this very tree leaves them (§18.3): excepted
    findings do not count, and goal design_panel holds what the panel left open. Returns
    (goals, record or None)."""
    if not t.get("design_check"):
        return gs, None
    digest, found = _findings(run, ins, tree, t)
    rec = review.current(run, digest)
    out = [g if g["goal"] != "analyzer_findings" else
           target.analyzer_goal(found, set(rec["verdict"]["granted"]) if rec else (), g["budget"], _original(run, ins, t)) for g in gs]
    if rec:
        p = rec["verdict"]["problems"]
        out += target.goals({"design_panel": (len(p), t["budgets"]["design_panel"], p)})
    return out, rec


REVIEWABLE = ("analyzer_findings", "design_panel")


def hold_review(run, exceptions=None, model_name=None):
    """`architect review` (§18.2): once every other goal is met, hold the panel on the clean
    tree. `exceptions`: {finding key: why it cannot be fixed}, for every finding left."""
    _not_in_worktree(run)
    t, tree, ins, digest, found = _reviewable(run)
    exceptions = exceptions or {}
    if not isinstance(exceptions, dict) or not all(isinstance(v, str) and v.strip() for v in exceptions.values()):
        raise Rejected("review", "exceptions: an object of finding key -> why it cannot be fixed under the fixed API, "
                                 "behaviour and test suite (a reason may not be empty)")
    keys = {x["key"] for x in found}
    bad = [f"no such finding: {k}" for k in sorted(set(exceptions) - keys)]
    original = _original(run, ins, t)
    if original is None:
        bad += [f"not fixed, and no exception asked for: {k}" for k in sorted(keys - set(exceptions))]
    else:
        # only what a rule finds beyond the original is due (§18.12): nothing else needs, or gets, an exception
        from architect import baseline
        due = {x["key"] for x in baseline.over(found, original)[1]}
        bad += [f"needs no exception, its rule finds no more than in the original: {k}" for k in sorted(set(exceptions) & keys - due)]
        left = baseline.over([x for x in found if x["key"] not in exceptions], original)[0]
        bad += [f"not fixed, and no exception asked for: {r} finds {n} more than in the original" for r, n in sorted(left.items())]
    if bad:
        raise Rejected("review", bad)
    if len(exceptions) > review.MAX_EXCEPTIONS:
        raise Rejected("review", f"{len(exceptions)} exceptions are more than a panel can check one by one (at most "
                                 f"{review.MAX_EXCEPTIONS}): fix what can be fixed first")
    from architect import assemble
    d, _ = clean_tree(run, ins, tree, t)
    try:
        rec = review.hold(os.path.join(d, assemble.SRC), ins["sources"], found, exceptions, model_name, assemble.kept(d, t),
                          tests=ins["tests"] if t.get("test_libs") else None, excused=t.get("tests", {}))
    except review.ReviewError as e:
        raise Rejected("review", str(e))
    return record_review(run, dict(rec, tree=digest))


def _reviewable(run):
    t, _ = target.adopted(run)
    if t is None or not t.get("design_check"):
        raise Rejected("state", "a design review is part of a target with design_check: adopt one first (`architect target`)")
    tree = run.tree()
    open_ = sorted(n for n, v in tree["nodes"].items() if v["status"] == "open")
    if open_:
        raise Rejected("state", f"nodes {', '.join(open_)} are open: a panel judges a finished design")
    ins = inputs(run)
    gs = _goals(run, ins, tree, build(run, ins, tree)[0], t) + spec_goals(run, ins, t)[0]
    unmet = [g["goal"] for g in gs if not g["met"] and g["goal"] not in REVIEWABLE]
    if unmet:
        raise Rejected("state", f"goals {', '.join(unmet)} are not met: a panel judges a design that meets every other goal")
    digest, found = _findings(run, ins, tree, t)
    if review.current(run, digest):
        raise Rejected("review", "a panel has judged this code already: only new code gets a new panel")
    return t, tree, ins, digest, found


def review_list(run):
    """The findings `architect review --list` writes for the author to fix or to argue: every one left, or from the
    fourth edition on those of the rules that find more than in the original (§18.12), with how many are due."""
    t, _, ins, _, found = _reviewable(run)
    original = _original(run, ins, t)
    if original is None:
        return found, len(found), None
    from architect import baseline
    more, added = baseline.over(found, original)
    return added, sum(more.values()), {"as_in_original": len(found) - sum(more.values()), "over_rules": more}


@_step
def record_review(run, rec):
    """Put a panel's record on file. Its tree must still be the run's, and its verdict must
    follow from its answers."""
    _, _, _, digest, _ = _reviewable(run)
    if rec["tree"] != digest:
        raise Rejected("review", "the code changed while the panel sat: its verdict is about another tree")
    probs = review.problems_of(rec, "the record")
    if probs:
        raise Rejected("review", probs)
    k = 1 + len(review.logged(run))
    rel = f"reviews/V{k}.json"
    _put_record(run, rel, rec, "review")
    v = rec["verdict"]
    step = run.log({"cmd": "review", "file": rel, "digest": canon.digest_obj(rec)[:16], "tree": digest,
                    "accepted": v["accepted"]})
    return {"result": "reviewed", "file": rel, "step": step, "accepted": v["accepted"], "accepts": v["accepts"],
            "problems": v["problems"], "granted": v["granted"], "refused": v["refused"]}


def _measured_goals(run, ins, tree, classes, t):
    """The goals computed from the hybrid's own code, cached by the hybrid's
    content (its class directory is named by what was compiled into it), the tree's shape and
    the target."""
    where = os.path.relpath(classes, run.cache) if classes.startswith(run.cache + os.sep) else \
        canon.digest_obj(sorted([os.path.relpath(os.path.join(dp, f), classes), canon.sha256_file(os.path.join(dp, f))]
                                for dp, _, fs in os.walk(classes) for f in fs))
    key = canon.digest_obj({"v": target.VERSION, "code": [target.CODE, target.quality.CODE], "t": t, "classes": where, "tree": architecture._shape(tree),
                            "boundary": run.boundary()})[:24]
    p = os.path.join(run.cache, "target", key + ".json")
    if os.path.exists(p):
        return canon.load(p)
    ms = target.measures(run.cache, ins["classes"], classes, tree, run.boundary()["entries"], recompiled(run, ins), t,
                         sources_of(run, ins, tree, classes))
    out = target.goals(target.design_values(t, ms, run.boundary()))
    canon.dump(p, out)
    return out


def sources_of(run, ins, tree, classes):
    """(the original's source files, the hybrid's, the original jar) for the source measures
    (structure.py, §17.14): the hybrid's sources are the original's, with the classes its glue
    rewrote (as compiled, next to the hybrid's classes) and the new sources of its nodes laid
    over them."""
    from architect import structure
    orig = structure.overlay(ins["sources"])
    rewritten = os.path.join(os.path.dirname(classes), "src")
    now = structure.overlay(ins["sources"], rewritten if os.path.isdir(rewritten) else None,
                            _plan(run, tree)["sources"])
    return sorted(orig.values()), sorted(now.values()), ins["jar"]


def original_summary(run, ins, t=None):
    """The original's values that "original" budgets stand for: quality's and the source
    measures' (§17.14), as the target `t` counts them (§18.7)."""
    from architect import structure
    o, _, _ = target.quality.of_hybrid(run.cache, ins["classes"], None, {"nodes": {}}, recompiled(run, ins))
    of = sorted(structure.overlay(ins["sources"]).values())
    rows = structure.methods(structure.match(structure.measure(run.cache, of, ins["jar"]), set(o["live"])), set(o["live"]))
    s = target.quality.summary(o)
    return o, {**s, **structure.summary(rows), "live_cc": target.live_cc(o, s, t or {})}


def entry_counts(run, ins):
    """Per boundary entry, how its root cases fare on the original: {entry: {ok, free, pre,
    fail}} (ok and fail are pinned: the oracle decides them; free is admitted but left open)."""
    odir = _root_oracle(run, ins)
    out = {}
    for ocls, cs, name in _root_cases(run):
        q0 = hotspot.run_cases(run.cache, [odir, ins["jar"]], cs, ocls, "roots", observers(run))
        for c in cs:
            v = q0[c[0]][3]
            k = v if v in ("ok", "free", "pre") else "fail"
            out.setdefault(c[1], {"ok": 0, "free": 0, "pre": 0, "fail": 0})[k] += 1
    return out


def _inherited_roots(run):
    first = next((e for e in run.log_entries() if e["cmd"] == "target"), None)
    return set(first.get("inherited_roots", [])) if first else set()


def _target_entries(run):
    """The entries whose roots the spec goals cover: every root when the first target was
    adopted before split work began, else the roots of the waves grown since."""
    inherited = _inherited_roots(run)
    sts = run.roots()["statements"]
    return sorted({en for rid, st in sts.items() if rid not in inherited for en in st["entries"]})


def spec_goals(run, ins, t, entries=None):
    counts = entry_counts(run, ins)
    return target.goals(target.spec_values(t, counts, _target_entries(run) if entries is None else entries)), counts


def _may_plan(run):
    """Plans are compared between the approval of the roots and the first target (§18.14)."""
    _not_in_worktree(run)
    ok, w = roots_approved(run)
    if not ok:
        raise Rejected("state", w)
    if run.config.get("design_check") is False:
        raise Rejected("state", "this run is not about good design (run.json: design_check): it needs no plans")
    if any(e["cmd"] == "target" for e in run.log_entries()):
        raise Rejected("state", "a target is adopted: the design was chosen before it")


def ask_changes(run, model_name=None):
    """`architect plans` without files (§18.14): put the likely later changes on file, once, before any plan is compared."""
    from architect import plans
    _may_plan(run)
    if plans.changes_of(run):
        raise Rejected("plans", f"{plans.FILE} is on file: the changes are fixed before the plans")
    try:
        return record_changes(run, plans.ask_changes(inputs(run)["sources"], run.config.get("changes"), model_name))
    except review.ReviewError as e:
        raise Rejected("plans", str(e))


@_step
def record_changes(run, rec):
    from architect import plans
    _may_plan(run)
    if plans.changes_of(run):
        raise Rejected("plans", f"{plans.FILE} is on file: the changes are fixed before the plans")
    _put_record(run, plans.FILE, rec, "plans")
    step = run.log({"cmd": "changes", "file": plans.FILE, "digest": canon.digest_obj(rec)[:16]})
    return {"result": "changes", "file": plans.FILE, "step": step, "changes": rec["changes"]}


def compare_plans(run, paths, model_name=None):
    """`architect plans FILE...` (§18.14): three fresh judges put the plans in order; one is chosen."""
    from architect import plans
    _may_plan(run)
    changes = plans.changes_of(run)
    if changes is None:
        raise Rejected("plans", "put the likely changes on file first: `architect plans` without files")
    try:
        ps = plans.load(paths)
        _new_choice(run, ps)
        ins = inputs(run)
        rec = plans.compare(ins["sources"], changes, ps, ins["tests"], model_name)
    except review.ReviewError as e:
        raise Rejected("plans", str(e))
    return record_plans(run, rec)


def _new_choice(run, ps):
    """A comparison may be repeated only with every plan of the one before and at least one more: the same
    plans are not judged again until the answer pleases, and none that was compared drops out."""
    from architect import plans
    probs = plans.problems_of_set(ps)
    if probs:
        raise Rejected("plans", probs)
    before = plans.logged(run)
    if before:
        old = {canon.digest_obj(p) for p in canon.load(run.p(before[-1]["file"]))["plans"].values()}
        new = {canon.digest_obj(p) for p in ps.values()}
        if not old < new:
            raise Rejected("plans", f"{before[-1]['file']} chose among other plans: compare again only with all of them, "
                                    "unchanged, and at least one new one")


@_step
def record_plans(run, rec):
    """Put a comparison on file. Its choice must follow from its judges' orders."""
    from architect import plans
    _may_plan(run)
    probs = plans.problems_of(rec, plans.changes_of(run), "the record")
    if probs:
        raise Rejected("plans", probs)
    _new_choice(run, rec["plans"])
    rel = f"plans/C{1 + len(plans.logged(run))}.json"
    _put_record(run, rel, rec, "plans")
    step = run.log({"cmd": "plans", "file": rel, "digest": canon.digest_obj(rec)[:16], "chosen": rec["choice"]["chosen"]})
    return {"result": "compared", "file": rel, "step": step, **rec["choice"],
            "judges": [{"order": j["order"], "why": j["why"]} for j in rec["judges"]],
            "weakest": [j["plans"][rec["choice"]["chosen"]]["weakest"] for j in rec["judges"]]}


def _put_record(run, rel, rec, gate):
    """Write a record that later steps rest on; in a replay it is there already and must be the same."""
    if getattr(run, "replaying", False):
        if canon.digest_obj(canon.load(run.p(rel))) != canon.digest_obj(rec):
            raise Rejected(gate, f"{rel} is not the record that was logged")
    else:
        os.makedirs(os.path.dirname(run.p(rel)), exist_ok=True)
        canon.dump(run.p(rel), rec)


def _planned(run, t_raw):
    """From the sixth edition on (§18.14) a run's first target is that of the plan that was chosen: its modules and the
    classes it leaves alone. What the target does not state is filled in."""
    from architect import plans
    if t_raw.get("rules", 1) < plans.EDITION or any(e["cmd"] == "target" for e in run.log_entries()):
        return
    got = plans.chosen(run)
    if got is None:
        raise Rejected("target", f"no design is chosen yet: write {plans.MIN} to {plans.MAX} plans that differ and compare them with "
                                 "`architect plans` before the first target (AGENTS.md, \"plans\")")
    name, plan, rel = got
    for k, none in (("modules", {}), ("keep_old", [])):
        want = plan.get(k, none)
        if t_raw.setdefault(k, want) != want:
            raise Rejected("target", f"{k}: not those of plan {name}, which {rel} chose. A plan is built whole and never merged with "
                                     "another; if it cannot be built, add a plan and compare again")


@_step
def adopt_target(run, path):
    """`architect target FILE` (§17.1): check a target design, fill in its defaults, and adopt
    it as targets/T<k>.json. A target adopted before split work begins covers every root, and
    its spec goals must hold on them (harvest again if not); one adopted later covers the roots
    of later waves. A later target may only be stricter."""
    _not_in_worktree(run)
    ok, w = roots_approved(run)
    if not ok:
        raise Rejected("state", w)
    t_raw = canon.load(path) if isinstance(path, str) else path
    probs = target.validate(t_raw)
    if probs:
        raise Rejected("target", probs)
    if not getattr(run, "replaying", False):
        # good design is part of every new target (§18); only the run's own setup turns it off
        off = run.config.get("design_check") is False
        if t_raw.get("design_check") is False and not off:
            raise Rejected("target", "design_check may not be turned off in a target; a run that is not about good "
                                     "design says so in run.json before its harvest (\"design_check\": false)")
        t_raw = dict(t_raw, design_check=not off)
        # the edition of the rules (§18.7): the newest for a run's first target, then the run keeps it
        t_raw.pop("rules", None)
        first = next((e for e in run.log_entries() if e["cmd"] == "target"), None)
        rules = canon.load(run.p(first["file"])).get("rules", 1) if first else target.RULES if not off else 1
        if rules > 1:
            t_raw["rules"] = rules
        # how much better than the original the re-design must be (§18.13) is the owner's number: run.json's, or the
        # default. A target may ask for more, never for less
        from architect import baseline
        if rules >= baseline.SHARE_EDITION:
            share = run.config.get("analyzer_share", baseline.SHARE)
            if share is None or target.share_problems(share):
                raise Rejected("target", "run.json: analyzer_share: a share above 0 and up to 1")
            own = t_raw.get("analyzer_share")
            if own is not None and own > share:
                raise Rejected("target", f"analyzer_share: {own} is looser than the run's {share}: how much of the original's "
                                         "findings may be left is the owner's decision. A run whose system cannot reach it "
                                         "says so in run.json before its harvest (\"analyzer_share\")")
            last = [e for e in run.log_entries() if e["cmd"] == "target"]
            before = canon.load(run.p(last[-1]["file"])).get("analyzer_share") if last else None
            t_raw["analyzer_share"] = own if own is not None else share if before is None else min(share, before)
        elif t_raw.get("analyzer_share") is not None and rules < baseline.EDITION:
            raise Rejected("target", "analyzer_share: a share of the original's findings needs the original as the measure, "
                                     f"which the fourth edition of the rules brought; this run is held to edition {rules}")
    _planned(run, t_raw)
    t = target.normalized(t_raw)
    # the target adopted before this one, from the log (in a replay the file this step adopts
    # is already in the directory)
    prev = [e for e in run.log_entries() if e["cmd"] == "target"]
    old = target.normalized(canon.load(run.p(prev[-1]["file"]))) if prev else None
    ins = inputs(run)
    orig, o_sum = original_summary(run, ins, t)
    if old is not None:
        loose = target.looser(old, t, o_sum)
        inherited = sorted(_inherited_roots(run))
    else:
        loose = target.looser(target.normalized({"rules": t["rules"]}), t, o_sum, first=True)
        inherited = sorted(run.roots()["statements"]) if progressed(run.tree()) else []
    if loose:
        raise Rejected("target", ["a target may only be stricter than the one before it, and the first one than "
                                  "the defaults (§17.1): " + x for x in loose])
    miss = target.unmatched(t, orig["api_methods"] + orig["api_fields"], run.boundary()["entries"])
    if miss:
        raise Rejected("target", miss)
    covered = sorted({en for rid, st in run.roots()["statements"].items() if rid not in set(inherited)
                      for en in st["entries"]})
    spec, _ = spec_goals(run, ins, t, covered)
    bad = [g for g in spec if not g["met"]]
    if bad:
        raise Rejected("target", [f"{g['goal']}: {g['value']} > {g['budget']}: " + "; ".join(g["detail"][:5]) for g in bad])
    k = 1 + sum(1 for e in run.log_entries() if e["cmd"] == "target")
    rel = f"targets/T{k}.json"
    if getattr(run, "replaying", False):
        if canon.digest_obj(canon.load(run.p(rel))) != canon.digest_obj(t_raw):
            raise Rejected("target", f"{rel} is not the target that was adopted")
    else:
        os.makedirs(run.p("targets"), exist_ok=True)
        canon.dump(run.p(rel), t_raw)
    step = run.log({"cmd": "target", "file": rel, "digest": canon.digest_obj(t_raw)[:16], "inherited_roots": inherited})
    return {"result": "target", "file": rel, "step": step, "inherited_roots": len(inherited)}


def _rounds(run):
    """Improvement rounds since the latest target was adopted: [(log step, goal, gap when the
    round began)]. Gaps under different targets are not compared."""
    out = []
    for e in run.log_entries():
        if e["cmd"] == "target":
            out = []
        elif e["cmd"] in ("reopen", "revisit") and "goal" in e:
            out.append((e["step"], e["goal"], e["gap"]))
    return out


def round_start(run):
    """The goal values an improvement round in progress started from, or None: the latest
    reopen or revisit with a goal, when no target or wave came after it. Gate target holds the
    step that closes the round (leaves no node open) to them, so a round never ends with a
    design worse than it began with, whatever a withdrawal did in between (§17.3)."""
    e = _round_start_entry(run)
    return e.get("goals") if e else None


def _round_start_entry(run):
    for e in reversed(run.log_entries()):
        if e["cmd"] in ("target", "extend"):
            return None
        if e["cmd"] in ("reopen", "revisit") and "goal" in e:
            return e
    return None


def _target_decision(run):
    """`decide` once no node is open, in a run with a target: done when every goal is met;
    otherwise improve, until the rounds run out or two rounds in a row gain nothing
    (plateau). A pure function of the state."""
    t, rel = target.adopted(run)
    ins = inputs(run)
    tree = run.tree()
    classes = build(run, ins, tree)[0]
    gs, rec = _design_goals(run, ins, tree, t, _goals(run, ins, tree, classes, t) + spec_goals(run, ins, t)[0])
    unmet = [g for g in gs if not g["met"]]
    gp = target.gap(gs)
    summary = {g["goal"]: [g["value"], g["budget"]] for g in gs}
    if not unmet and t.get("design_check") and rec is None:
        return {"action": "review", "why": f"every goal of {rel} that code can check is met; a panel of three reviewers "
                                           "decides whether the design is good (§18.2)", "goals": summary,
                "how": "`architect review` holds the panel: it starts the reviewers itself. Do not review your own code"}
    if not unmet:
        return {"action": "done", "why": f"every goal of the target design ({rel}) is met", "goals": summary}
    rounds = _rounds(run)
    ends = [r[2] for r in rounds[1:]] + [gp]
    nogain = [end >= r[2] for r, end in zip(rounds, ends)]
    used = run.budget().get("improvements", 0)
    if len(nogain) >= 2 and nogain[-1] and nogain[-2]:
        why = "the last two improvement rounds did not reduce the gap to the target"
    elif used >= t["rounds"]:
        why = f"the target's {t['rounds']} improvement rounds are used"
    else:
        why = None
    report = [{k: g[k] for k in ("goal", "value", "budget", "detail", "more", "over_rules", "as_in_original", "original", "share") if k in g} for g in unmet]
    askable = t.get("design_check") and rec is None and [g["goal"] for g in unmet] == ["analyzer_findings"]
    ask = "`architect review --exceptions FILE` asks the panel to except findings that cannot be fixed without changing " \
          "the API, the behaviour or the original's tests (`architect review --list FILE` writes the list to fill in); fix all others first"
    if why and askable:
        # out of rounds, but what is left may be excepted: the panel has not been asked yet
        return {"action": "review", "why": f"{why}; only analyzer findings are left ({unmet[0]['over']})", "unmet": report,
                "goals": summary, "gap": gp, "how": ask}
    if why:
        return {"action": "plateau", "why": f"{why}; {len(unmet)} goal(s) unmet (gap {gp})", "unmet": report,
                "goals": summary, "gap": gp}
    leaves = sorted(n for n, v in tree["nodes"].items() if v["status"] == "leaf")
    frozen = sorted(n for n, v in tree["nodes"].items() if v["status"] == "frozen")
    return {"action": "improve", "why": f"{len(unmet)} goal(s) of {rel} unmet (gap {gp})", "unmet": report,
            "goals": summary, "gap": gp, "rounds_left": t["rounds"] - used, "leaves": leaves, "frozen": frozen,
            "how": "reopen a leaf (`architect reopen <node> --goal G`) to implement or split it again, or withdraw a "
                   "split (`architect revisit <node> --goal G --why TEXT`) to propose a better one; the step after it "
                   "is held to gate target. A goal about the API or the specification needs a wave (`architect grow`)"
                   + (". " + ask[0].upper() + ask[1:] if askable else "")
                   + (f". The panel's findings, line by line: {next(e['file'] for e in reversed(review.logged(run)) if e['tree'] == rec['tree'])}" if rec else "")}


def _improvement_round(run, goal):
    """Check that a round toward `goal` may start now; returns (gap, goal values) it starts
    from. In a replay the round is checked against the target alone: whether the replaying
    machine has jvm2lean's gates does not change it."""
    a = _target_decision(run) if getattr(run, "replaying", False) and target.adopted(run)[0] is not None \
        and not any(v["status"] == "open" for v in run.tree()["nodes"].values()) else decide(run)
    if a["action"] != "improve":
        raise Rejected("state", f"an improvement round starts only when `next` says improve (it says {a['action']})")
    if goal not in [g["goal"] for g in a["unmet"]]:
        raise Rejected("target", f"{goal} is not an unmet goal (unmet: {', '.join(g['goal'] for g in a['unmet'])})")
    return a["gap"], {k: v[0] for k, v in a["goals"].items()}


@_step
def reopen(run, node, goal=None, veto=None):
    """Reopen a leaf for a round of improvement (§17.3): it becomes open again with its code
    as its implementation, so it can be implemented again or split. Its code stays in the
    hybrid until a step replaces it, and every grade stays (the ratchet still holds).

    With `veto` (a reason): an independent design review rejected the leaf although its
    numbers passed (metric gaming, §17.13). Allowed while an improvement round's start is on
    record, whatever `next` says; the leaf's code, by content, may not be submitted at this
    contract again, and the step that replaces it is held to the start of the round instead
    of to the vetoed code. Charged to the target's rounds like any round."""
    _not_in_worktree(run)
    tree = run.tree()
    n = tree["nodes"].get(node)
    if n is None or n["status"] != "leaf":
        raise Rejected("state", f"{node} is not a leaf: only a leaf is reopened (a split is revisited)")
    if veto is not None:
        if not veto.strip():
            raise Rejected("syntax", "a veto states its reason")
        if goal is not None:
            raise Rejected("syntax", "a veto reopens for the review's reason, not toward a goal: give one of them")
        began = _round_start_entry(run)
        if began is None:
            raise Rejected("state", "a veto is for code accepted in an improvement round: no round is on record "
                                    "since the last target or wave")
        last = next((e for e in reversed(run.log_entries()) if e["cmd"] == "leaf" and e["node"] == node), None)
        if last is None or last["step"] <= began["step"] or not n["impl"].get("classes"):
            raise Rejected("state", f"a veto is for a leaf accepted in the current improvement round; {node}'s "
                                    "code was not")
        t, _ = target.adopted(run)
        if run.budget().get("improvements", 0) >= t["rounds"]:
            raise Rejected("budget", f"the target's {t['rounds']} improvement rounds are used")
        digest = veto_digest(run, build(run, inputs(run), tree)[0], n["impl"]["classes"])
        key = contract_key(run, tree, node)
        les = run.lessons(key)
        les["nogoods"].append({"digest": digest, "kind": "veto", "node": node, "why": veto})
        run.write(f"lessons/{key}.json", les)
        entry = {"cmd": "reopen", "node": node, "veto": veto, "digest": digest}
        n["vetoed"] = True
    else:
        if goal is None:
            raise Rejected("syntax", "reopen names the unmet goal of the round (--goal) or a review's veto (--veto)")
        gap_now, values = _improvement_round(run, goal)
        entry = {"cmd": "reopen", "node": node, "goal": goal, "gap": gap_now, "goals": values}
        n.pop("vetoed", None)
    n["status"] = "open"
    b = run.budget()
    b["improvements"] = b.get("improvements", 0) + 1
    run.write("budget.json", b)
    run.write("tree.lock", tree)
    step = run.log(entry)
    return {"result": "reopened", "node": node, **({"goal": goal} if goal else {"veto": veto}), "step": step}


def veto_digest(run, classes_dir, classes):
    """What a veto names: a leaf's code by its bytecode (architecture._code: no constant-pool
    indices, line numbers or local names), so a changed comment or a renamed local does not
    bring vetoed code back."""
    return canon.digest_obj({c: architecture._code(run.cache, classes_dir, c) for c in sorted(classes)})


def vetoes(run, node, tree=None):
    les = lessons_of(run, tree or run.tree(), node)
    return {g["digest"] for g in les["nogoods"] if g.get("kind") == "veto"}


def vetoed(run, node):
    """Whether `node` is open because a review vetoed its code (set by `reopen --veto` on the
    node in tree.lock; a leaf or split at the node, or another reopen, clears it)."""
    n = run.tree()["nodes"].get(node)
    return bool(n and n.get("vetoed") and n["status"] == "open")


def audit(run):
    """Every goal of the target design (the default target when none is adopted) on the
    current hybrid, how each entry's root cases fare on the original, and the measures of the
    original and the hybrid. Read-only."""
    t, rel = target.adopted(run)
    t = t or target.normalized({})
    ins = inputs(run)
    tree = run.tree()
    classes = build(run, ins, tree)[0] if tree and tree["nodes"] else None
    design = _goals(run, ins, tree, classes, t) if classes else []
    covered = _target_entries(run) if rel else run.boundary()["entries"]
    spec, counts = spec_goals(run, ins, t, covered)
    ms = target.measures(run.cache, ins["classes"], classes, tree, run.boundary()["entries"], recompiled(run, ins), t,
                         sources_of(run, ins, tree, classes)) if classes else None
    gs = design + spec
    if design:
        gs, _ = _design_goals(run, ins, tree, t, gs)
    # the trade-offs of the improvement rounds: every goal that moved since the first round
    # under this target began (a goal can pay for another inside its budget; this shows it)
    first = None
    for e in run.log_entries():
        if e["cmd"] in ("target", "extend"):
            first = None
        elif first is None and e["cmd"] in ("reopen", "revisit") and "goals" in e:
            first = e
    moved = {g["goal"]: [first["goals"][g["goal"]], g["value"]] for g in gs
             if first and g["goal"] in first["goals"] and first["goals"][g["goal"]] != g["value"]}
    return {"target": rel or "default (none adopted)", "goals": gs, "gap": target.gap(gs),
            "rounds": [{"step": s_, "goal": g_, "gap": p_} for s_, g_, p_ in _rounds(run)],
            "since_first_round": moved,
            "unmet": [g["goal"] for g in gs if not g["met"]], "entries": counts,
            "spec_covers": len(covered), "boundary_entries": len(run.boundary()["entries"]),
            "measures": {"original": {**target.quality.summary(ms["orig"]), **(ms["structure"] or {}).get("orig", {})},
                         "now": {**target.quality.summary(ms["now"]), **(ms["structure"] or {}).get("now", {})}}
            if ms else None,
            "plan": _plan_kept(run, ins, tree, t) if classes else None,
            "pointers": _pointers(run, ins, tree, t) if classes and t.get("design_check") else []}


def _plan_kept(run, ins, tree, t):
    """Which classes of the chosen plan the code has (§18.14): shown, held to nothing."""
    from architect import assemble, plans
    got = plans.chosen(run)
    if got is None or not t.get("design_check"):
        return None
    src = os.path.join(clean_tree(run, ins, tree, t)[0], assemble.SRC)
    have = {os.path.relpath(os.path.join(d, f), src)[:-5].replace(os.sep, ".") for d, _, fs in os.walk(src) for f in fs if f.endswith(".java")}
    names = sorted(got[1]["classes"])
    return {"plan": got[0], "file": got[2], "classes": len(names), "missing": [n for n in names if n not in have]}


def _pointers(run, ins, tree, t):
    """The design pointers (pointers.py) on the clean tree of `tree`."""
    from architect import analyzers, assemble, pointers
    d = clean_tree(run, ins, tree, t)[0]
    return analyzers.without(pointers.find(run.cache, os.path.join(d, assemble.SRC), os.path.join(d, "classes"), ins["sources"], ins["tests"],
                                           original_classpath=ins["jar"]), _not_judged(tree, d, t))


# ================================================================ run

@_exclusive
def step(run):
    """Do the one step `decide` names, if the orchestrator can do it alone. Returns
    (result dict, exit key)."""
    a = decide(run)
    act = a["action"]
    if act == "harvest":
        try:
            return {"result": "harvested", "step": harvest(run)}, "ok"
        except Rejected as e:
            return {"result": "rejected", "gate": e.gate, "explanation": e.detail}, "rejected"
    if act == "extend":
        try:
            return {"result": "extended", **extend(run)}, "ok"
        except Rejected as e:
            return {"result": "rejected", "gate": e.gate, "explanation": e.detail}, "rejected"
    if act == "approve":
        try:
            return {"result": "approved", "approval": approve_roots(run, AUTOMATIC_BY)}, "ok"
        except Rejected as e:
            return {"result": "rejected", "gate": e.gate, "explanation": e.detail}, "rejected"
    if act == "evidence":
        try:
            return evidence(run), "ok"
        except Rejected as e:
            return {"result": "rejected", "gate": e.gate, "explanation": e.detail}, "rejected"
    if act == "replay":
        try:
            r = replay(run, a["node"], a["record"])
        except Rejected as e:
            r = {"result": "rejected", "gate": e.gate, "explanation": e.detail}
        return r, "ok" if r["result"] != "rejected" else "rejected"
    return a, {"work": "await-proposal", "await-human": "await-human"}.get(act, act)


def run_loop(run, max_steps=100, on_step=None):
    """Repeat the steps the orchestrator can do alone (harvest, replay of records) until one
    needs the coding agent, a human, or the budget, or a step is rejected."""
    results = []
    for _ in range(max_steps):
        r, key = step(run)
        results.append(r)
        if on_step:
            on_step(r)
        if key == "ok" and r.get("result") in ("harvested", "approved", "extended", "frozen", "leaf", "evidence"):
            continue
        return results, key
    return results, "ok"
