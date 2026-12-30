"""The target design of a run and the goals it sets (DESIGN.md §17).

A run without a target stops when no node is open. That is "done" in the sense of covered,
not of good: the Commons CLI run ended with total complexity up 8% and a third of its live
code still the original's. A target makes "good" measurable. It is a JSON file the driving
agent writes once (`architect target FILE`); architect checks it, fills in defaults, and
keeps every adopted version under targets/ (state, logged, replayed). After that:

  * every split and leaf passes gate **target**: no goal may move further past its budget,
    and no goal that is met may stop being met (a ratchet on the whole design, not only on
    entries whose new code is replaced);
  * `decide` says "done" only when every goal is met. While some are not, it says
    "improve" (exit 10): reopen a leaf (`architect reopen`) or revisit a split with
    `--goal`, then propose again. Each such round is charged to the target's `rounds`;
    two rounds in a row that do not reduce the total gap, or no rounds left, stop the run
    with "plateau" (exit 12) and the remaining gaps;
  * a later target may only be stricter (budgets lower, fewer exceptions).

Goals (all computed by quality.py and architecture.py from class files, nothing judged):

  live_cc          complexity of the code the published API can run       <= original
  max_cc           complexity of the most complex live method              <= original
  classes          top-level classes with live code                         <= budget if set
  forwarders       live non-API methods that only pass a call on            <= 0
  clone_groups     groups of live methods with (nearly) the same bytecode   <= 0
  lcom4_over_1     live classes whose methods fall into unrelated groups    <= original
  old_live_cc      live complexity still in the original's code             <= 0 (keep_old aside)
  entries_costlier boundary entries costlier than the original by more than
                   `entry_growth` (default 10%)                             <= 0
  api_removed      published members of the original no longer published    <= 0 (drop_api aside)
  api_unbound      published members that are neither a boundary entry nor
                   an observer and have no stated reason (unbound)          <= 0
  modules          dependencies between the target's modules that its
                   `may_use` does not allow, and live classes in no module  <= 0
  npath_max        the worst live method's NPath (structure.py, source)  <= original
  cognitive_max    the worst live method's cognitive complexity            <= original
  cognitive        total cognitive complexity of live methods              <= original
  longest_method   the most statements in one live method                  <= original
  class_deps       dependencies between live top-level classes             <= original
  propagation_cost share of class pairs a change can propagate between     <= original
  wmc_max, rfc_max the worst live class's WMC and RFC (CK, bytecode)       <= original
  thin_entries     entries of roots added since the target with fewer than
                   `min_nonfree` admitted cases whose outcome is pinned      <= 0
  free_heavy       such entries where more than `max_free_share` of the
                   admitted cases are left open (free)                       <= 0

The finished tree (assemble.check_tree, DESIGN.md §17.11) is held to more of the target:
`min_kill` / `min_oracle_kill` (shares of seeded mutants of the original the roots must catch,
adequacy.py, on `adequacy_sample` mutants), `differential_seeds` rounds of perturbed root cases
compared with the original, and the original's own test suite (its framework jars pinned in
`test_libs`; `tests` excludes named tests, class or Class#method patterns -> reason). `unsupported` states, up front, usage the tree promises nothing about (usage ->
reason); a later target may not add to it.

The improvement loop (DESIGN.md §17.13): past its budget, max_cc's distance is the summed excess
of every live method over it; `round_margin` ({goal: share}) caps how far a goal may rise above its
value at the start of an improvement round; `exempt` (method -> reason, exact names) leaves a
method out of max_cc, forwarders and clone groups; a constant-only static initialiser costs
nothing in entry costs; `negative_control` bugs are planted in the finished tree's changed code
and at least one must be caught.

Real use and the tree's own tests (DESIGN.md §17.15): check-tree replays the calls the original's
tests make at the boundary (and each again on the same objects) and measures which lines and
branch outcomes of the tree its checks run; `min_line_coverage` / `min_branch_coverage` are
shares of the tree's new or changed code they must reach. `tree_mutants` mutants of that code
are tried against every check, and `min_tree_kill` is the share that must be caught.
`child_cases` (true) makes every split and leaf check the calls the glue really makes at its
children against the children's contracts (gate child-cases).

Good design (DESIGN.md §18): with `design_check`, on in every newly adopted target,
  analyzer_findings  findings of the outside analyzers (analyzers.py) on the clean tree <= 0
  design_panel       problems left open by the panel of three reviewers (review.py)     <= 0
and no step may add a finding of any rule. There an "original" budget of class_deps also allows the
dependencies of classes split off (`split_deps`): the panel, not a count, judges whether a split pays.

`rules` is which edition of the rules a target is held to (DESIGN.md §18.7). A new target with
design_check gets the newest (RULES), a run keeps the edition of its first target, and a target that states none has 1.
Under 2:
  live_cc and the cost of an entry count decisions (cyclomatic complexity minus 1 per method), so
  code split into small methods without a decision is not "more complex"; an entry may cost
  `entry_growth` more than in the original, rounded up to a whole decision;
  lcom4_over_1, class_deps, propagation_cost, wmc_max and rfc_max have no budget unless the target
  sets one: they are shown, and the panel judges cohesion and coupling;
  an in-place leaf may change classes nobody outside it can see (machine.py, `_internal`).
Under 3 (DESIGN.md §18.9) the outside analyzers and the panel alone decide what good design is:
  architect's own counts (COUNTS) are shown and have no budget unless the target sets one;
  the entry cost and footprint ratchet of gate architecture is off unless the target budgets
  entries_costlier; a step may add an analyzer finding, `done` still allows none that is not excepted;
  a constructor needs no reason under `unbound`; toString, hashCode and equals are no hooks.

Under 4 (DESIGN.md §18.12) the original is the measure of the analyzers: analyzer_findings counts, per rule, how
  many more findings the clean tree has than the original; only those are fixed or excepted.
Under 5 (DESIGN.md §18.13) the re-design has to be much better than the original as well:
  analyzer_share     the original's analyzer findings that are left on the clean tree <= `analyzer_share` of them
  `analyzer_share` is 0.25 unless the run's run.json states another; a target may only state a smaller one. Left is,
  per rule, what it finds now up to what it finds in the original, excepted or not; no single step is held to it,
  `done` is.
Under 6 (DESIGN.md §18.14) the design is chosen before it is built: a first target states the `modules` and `keep_old`
  of the plan that three judges preferred among several (plans.py).

What the driving agent decides is the design: the modules, which classes stay old on
purpose, what may be dropped from the API, and budgets stricter than the defaults. Those
are judgment; everything they are checked against is code.
"""
import fnmatch
import math
import os

from architect import architecture, canon, concerns, quality

VERSION = "target-3"
CODE = __import__("hashlib").sha256(open(__file__, "rb").read()).hexdigest()[:12] + quality.CODE   # caches follow the code
DESIGN_GOALS = ("live_cc", "max_cc", "classes", "forwarders", "clone_groups", "lcom4_over_1", "old_live_cc",
                "entries_costlier", "api_removed", "hooks_bypassed", "modules",
                # §17.14: source measures of methods and the class graph
                "npath_max", "cognitive_max", "cognitive", "longest_method", "class_deps", "propagation_cost",
                "wmc_max", "rfc_max",
                "analyzer_findings")          # §18: only in a target with design_check
STRUCTURE_GOALS = ("npath_max", "cognitive_max", "cognitive", "longest_method")
GRAPH_GOALS = ("class_deps", "propagation_cost", "wmc_max", "rfc_max")
# goals a split moves through on its way: it adds glue and child classes while the old code it
# routes through is still live, so dependencies, totals and response sets rise before the
# leaves bring them down. Gate target holds them at the end of an improvement round (against
# its start) and `done` holds them to their budgets; single steps are not held to them.
ROUND_GOALS = ("cognitive", "class_deps", "propagation_cost", "rfc_max")
GOALS = DESIGN_GOALS + ("api_unbound", "thin_entries", "free_heavy", "design_panel")
DEFAULTS = {"live_cc": "original", "max_cc": "original", "classes": None, "forwarders": 0, "clone_groups": 0,
            "lcom4_over_1": "original", "old_live_cc": 0, "entries_costlier": 0, "api_removed": 0, "hooks_bypassed": 0,
            "api_unbound": 0, "modules": 0, "thin_entries": 0, "free_heavy": 0, "analyzer_findings": 0, "design_panel": 0,
            **{k: "original" for k in STRUCTURE_GOALS + GRAPH_GOALS}}
RULES = 6                      # the edition a new target with design_check is held to (§18.7, §18.9, §18.12 to §18.14)
JUDGED = ("lcom4_over_1",) + GRAPH_GOALS          # from edition 2 on the panel judges these: no budget by default
# from edition 3 on no count of architect's own stands for good design: the analyzers and the panel decide
COUNTS = JUDGED + ("live_cc", "max_cc", "forwarders", "clone_groups", "entries_costlier") + STRUCTURE_GOALS
# java.lang.Object's overridable methods: the JDK calls them too (string concatenation, collections)
OBJECT_METHODS = ("toString()Ljava/lang/String;", "hashCode()I", "equals(Ljava/lang/Object;)Z")
# goals whose budget may be "original": those the original program has a value for
ORIGINAL_OK = ("live_cc", "max_cc", "classes", "forwarders", "clone_groups", "lcom4_over_1") + STRUCTURE_GOALS + GRAPH_GOALS
KEYS = {"version", "_doc", "budgets", "entry_growth", "keep_old", "drop_api", "unbound", "modules",
        "min_nonfree", "max_free_share", "free_ok", "rounds", "tests", "unsupported", "min_kill", "min_oracle_kill",
        "adequacy_sample", "differential_seeds", "test_libs", "exempt", "round_margin", "negative_control",
        "tree_mutants", "min_tree_kill", "min_line_coverage", "min_branch_coverage", "child_cases",
        "design_check", "rules", "analyzer_share"}


def _num(x):
    return isinstance(x, (int, float)) and not isinstance(x, bool) and x >= 0


def validate(t):
    """Problems with a target file (a list; empty when it is well formed)."""
    p = []
    if not isinstance(t, dict):
        return ["the target is not a JSON object"]
    p += [f"unknown key {k}" for k in sorted(set(t) - KEYS)]
    b = t.get("budgets", {})
    if not isinstance(b, dict):
        p.append("budgets: not an object")
        b = {}
    for k, v in sorted(b.items()):
        if k not in GOALS:
            p.append(f"budgets: unknown goal {k} (one of {', '.join(GOALS)})")
        elif not (v is None or (v == "original" and k in ORIGINAL_OK) or _num(v)):
            p.append(f"budgets.{k}: a number >= 0" + (", \"original\"" if k in ORIGINAL_OK else "") + " or null")
    for k in ("keep_old",):
        if not isinstance(t.get(k, []), list) or not all(isinstance(x, str) for x in t.get(k, [])):
            p.append(f"{k}: a list of class name patterns")
    for k in ("drop_api", "unbound", "free_ok", "unsupported", "tests", "exempt"):
        v = t.get(k, {})
        if not isinstance(v, dict) or not all(isinstance(a, str) and isinstance(r, str) and r.strip() for a, r in v.items()):
            p.append(f"{k}: an object of member pattern -> reason (a reason may not be empty)")
    for name in sorted(t.get("exempt", {}) if isinstance(t.get("exempt", {}), dict) else ()):
        head = name.split("(", 1)[0]
        if "." not in head or "(" not in name or any(ch in name for ch in "*?"):
            p.append(f"exempt: {name}: name one method exactly, with its descriptor (pkg.Class.m(I)V); no patterns")
    rm = t.get("round_margin", {})
    if not isinstance(rm, dict):
        p.append("round_margin: an object of goal -> share")
        rm = {}
    for k, v in sorted(rm.items()):
        if k not in DESIGN_GOALS:
            p.append(f"round_margin: unknown design goal {k} (one of {', '.join(DESIGN_GOALS)})")
        elif not (_num(v) and v <= 10):
            p.append(f"round_margin.{k}: a share from 0 to 10")
    mods = t.get("modules", {})
    if not isinstance(mods, dict):
        p.append("modules: an object of name -> {classes, may_use}")
        mods = {}
    for name, m in sorted(mods.items()):
        if not isinstance(m, dict) or not isinstance(m.get("classes"), list) or not m["classes"]:
            p.append(f"modules.{name}: needs a non-empty list of class name patterns under classes")
            continue
        if not isinstance(m.get("may_use", []), list):
            p.append(f"modules.{name}: may_use is a list of module names")
            continue
        for u in m.get("may_use", []):
            if u not in mods:
                p.append(f"modules.{name}: may_use names unknown module {u}")
    if mods and _cyclic({n: m.get("may_use", []) for n, m in mods.items() if isinstance(m, dict)}):
        p.append("modules: may_use has a cycle; a target design layers its modules")
    for k, lo, hi in (("entry_growth", 0, 10), ("max_free_share", 0, 1)):
        if k in t and not (_num(t[k]) and lo <= t[k] <= hi):
            p.append(f"{k}: a number from {lo} to {hi}")
    for k in ("min_kill", "min_oracle_kill", "min_tree_kill", "min_line_coverage", "min_branch_coverage"):
        if t.get(k) is not None and not (_num(t[k]) and 0 <= t[k] <= 1):
            p.append(f"{k}: a share from 0 to 1, or null")
    libs = t.get("test_libs", [])
    if not isinstance(libs, list) or not all(isinstance(x, dict) and isinstance(x.get("url"), str) and
                                             isinstance(x.get("sha256"), str) and len(x["sha256"]) == 64 for x in libs):
        p.append("test_libs: a list of {url, sha256} (the original's test framework jars)")
    for k in ("child_cases", "design_check"):
        if k in t and not isinstance(t[k], bool):
            p.append(f"{k}: true or false")
    if t.get("rules", 1) not in range(1, RULES + 1) or isinstance(t.get("rules"), bool):
        p.append(f"rules: an edition from 1 to {RULES}")
    p += share_problems(t.get("analyzer_share"))
    for k in ("min_nonfree", "rounds", "adequacy_sample", "differential_seeds", "negative_control", "tree_mutants"):
        if k in t and not (isinstance(t[k], int) and not isinstance(t[k], bool) and t[k] >= 0):
            p.append(f"{k}: a whole number >= 0")
    return p


def share_problems(v):
    """Problems with a value of `analyzer_share` (a list; empty when it is one, or None)."""
    return [] if v is None or (_num(v) and 0 < v <= 1) else ["analyzer_share: a share above 0 and up to 1, or null"]


def _cyclic(g):
    seen, stack = set(), set()

    def visit(n):
        if n in stack:
            return True
        if n in seen:
            return False
        seen.add(n)
        stack.add(n)
        r = any(visit(m) for m in g.get(n, []))
        stack.discard(n)
        return r
    return any(visit(n) for n in sorted(g))


def normalized(t):
    """The target with every default filled in: what architect checks against."""
    out = {"version": VERSION, "budgets": dict(DEFAULTS), "entry_growth": 0.10, "keep_old": [], "drop_api": {},
           "unbound": {}, "modules": {}, "min_nonfree": 5, "max_free_share": 0.5, "free_ok": {}, "rounds": 6,
           "tests": {}, "unsupported": {}, "min_kill": None, "min_oracle_kill": None, "adequacy_sample": 150,
           "differential_seeds": 3, "test_libs": [], "exempt": {}, "round_margin": {}, "negative_control": 3,
           "tree_mutants": 0, "min_tree_kill": None, "min_line_coverage": None, "min_branch_coverage": None,
           "child_cases": False,
           # off here only because targets adopted before §18 do not state it: adopting one states it
           "design_check": False, "rules": 1,
           # the share of the original's analyzer findings that may be left (§18.13): stated by a target of edition 5
           "analyzer_share": None}
    if t.get("rules", 1) >= 2:
        out["budgets"].update({k: None for k in (COUNTS if t["rules"] >= 3 else JUDGED)})
    for k, v in t.items():
        if k == "budgets":
            out["budgets"].update(v)
        elif k != "_doc":
            out[k] = v
    return out


def resolve(budget, k, original):
    """A budget as a number ("original" is the original's value), or None."""
    return original.get(k) if budget == "original" else budget


def looser(old, new, original, goals=GOALS, first=False):
    """Ways a new target is less strict than an earlier one (a target may only tighten).
    `original`: the original's values (quality.summary) that "original" budgets stand for.
    The first target is compared with the defaults on the design goals: it may set stricter
    budgets and state design decisions, never relax a goal."""
    out = []
    for k in goals:
        a = resolve(old["budgets"].get(k), k, original)
        b = resolve(new["budgets"].get(k), k, original)
        if a is None:
            continue
        if b is None:
            out.append(f"budgets.{k}: dropped (was {a})")
        elif b > a:
            out.append(f"budgets.{k}: {b} is looser than {a}")
    if first:
        # the first target states the design decisions (exceptions, modules, rounds); against
        # the defaults it is held only to budgets and the thresholds of the spec goals
        for k, worse in (("entry_growth", lambda a, b: b > a), ("max_free_share", lambda a, b: b > a),
                         ("min_nonfree", lambda a, b: b < a), ("adequacy_sample", lambda a, b: b < a),
                         ("differential_seeds", lambda a, b: b < a), ("negative_control", lambda a, b: b < a)):
            if worse(old[k], new[k]):
                out.append(f"{k}: {new[k]} is looser than the default {old[k]}")
        return out
    for k in ("drop_api", "unbound", "free_ok", "unsupported", "tests", "exempt"):
        more = sorted(set(new.get(k, {})) - set(old.get(k, {})))
        if more:
            out.append(f"{k}: new exceptions {more[:5]}")
    for k, a in sorted(old.get("round_margin", {}).items()):
        b = new.get("round_margin", {}).get(k)
        if b is None or b > a:
            out.append(f"round_margin.{k}: {b} is looser than {a}")
    if old.get("test_libs") and new.get("test_libs") != old.get("test_libs"):
        out.append("test_libs: the original's suite is required with the pinned jars; they may not be removed or changed")
    more = sorted(set(new.get("keep_old", [])) - set(old.get("keep_old", [])))
    if more:
        out.append(f"keep_old: new classes kept old {more[:5]}")
    for k, worse in (("entry_growth", lambda a, b: b > a), ("max_free_share", lambda a, b: b > a),
                     ("min_nonfree", lambda a, b: b < a), ("rounds", lambda a, b: b > a),
                     ("adequacy_sample", lambda a, b: b < a), ("differential_seeds", lambda a, b: b < a),
                     ("negative_control", lambda a, b: (a or 0) > (b or 0)),
                     ("min_kill", lambda a, b: a is not None and (b is None or b < a)),
                     ("min_oracle_kill", lambda a, b: a is not None and (b is None or b < a)),
                     ("tree_mutants", lambda a, b: (a or 0) > (b or 0)),
                     ("min_tree_kill", lambda a, b: a is not None and (b is None or b < a)),
                     ("min_line_coverage", lambda a, b: a is not None and (b is None or b < a)),
                     ("min_branch_coverage", lambda a, b: a is not None and (b is None or b < a)),
                     ("child_cases", lambda a, b: bool(a) and not b),
                     ("design_check", lambda a, b: bool(a) and not b),
                     ("analyzer_share", lambda a, b: a is not None and (b is None or b > a)),
                     ("rules", lambda a, b: a != b)):
        if worse(old.get(k), new.get(k)):
            out.append(f"{k}: {new[k]} is looser than {old[k]}")
    if old.get("modules") and new.get("modules") != old.get("modules"):
        for name, m in old["modules"].items():
            n = new.get("modules", {}).get(name)
            if n is None or set(n.get("may_use", [])) - set(m.get("may_use", [])) or \
                    set(n["classes"]) - set(m["classes"]):
                out.append(f"modules.{name}: removed, allowed to use more, or given more classes")
        for name in sorted(set(new.get("modules", {})) - set(old["modules"])):
            out.append(f"modules.{name}: a new module (it could take classes from the others' rules)")
    return out


def unmatched(t, api_members, boundary_entries):
    """Exception patterns that match nothing: every keep_old pattern must name a class of the
    original, every drop_api and unbound pattern a published member, every free_ok pattern an
    entry. A pattern that names nothing is a mistake, and a catch-all hides decisions."""
    out = []
    for k, universe in (("drop_api", api_members), ("unbound", api_members), ("free_ok", boundary_entries)):
        for pat in sorted(t.get(k, {})):
            hits = [x for x in universe if fnmatch.fnmatchcase(x, pat)]
            if not hits:
                out.append(f"{k}: {pat} matches nothing")
            elif universe and len(hits) > max(10, len(universe) // 4):
                out.append(f"{k}: {pat} matches {len(hits)} of {len(universe)}: name the members, not most of the API")
    return out


# ---------------------------------------------------------------- state

def adopted(run):
    """The current target of a run (normalized) and its file, or (None, None)."""
    d = run.p("targets")
    if not os.path.isdir(d):
        return None, None
    names = sorted((f for f in os.listdir(d) if f.startswith("T") and f.endswith(".json")), key=lambda f: int(f[1:-5]))
    if not names:
        return None, None
    hidden = getattr(run, "hidden_targets", None)
    if hidden:
        names = [n for n in names if f"targets/{n}" not in hidden]
        if not names:
            return None, None
    rel = f"targets/{names[-1]}"
    return normalized(canon.load(run.p(rel))), rel


def _match(name, patterns):
    return any(fnmatch.fnmatchcase(name, p) for p in patterns)


# ---------------------------------------------------------------- goals

def measures(cache, orig_dir, hybrid_dir, tree, entries, recompile, t, sources=None):
    """Everything the design goals read, for one hybrid. `sources`: (the original's source
    files, the hybrid's, the jar to attribute them against) for the source measures; without
    them those goals are left out."""
    excluded = sorted(t.get("drop_api", {}))
    o, n, m = quality.of_hybrid(cache, orig_dir, hybrid_dir, tree, recompile, excluded)
    st = None
    if sources is not None:
        from architect import structure
        of, nf, jar = sources
        ex = set(t.get("exempt", {}))
        orows = structure.methods(structure.match(structure.measure(cache, of, jar), set(o["live"])), set(o["live"]))
        nrows = structure.methods(structure.match(structure.measure(cache, nf, jar), set(n["live"])), set(n["live"]))
        st = {"orig": structure.summary(orows), "now": structure.summary(nrows, ex),
              "rows": [r for r in nrows if r[3] not in ex]}
    per = _entry_costs(m, entries, t.get("rules", 1) >= 2)
    keep = t.get("keep_old", [])
    alive = set(quality.live(m.ix, sorted(set(n["api_methods"]) - set(_expand(excluded, n["api_methods"])))))
    old_live = []
    for mid in sorted(alive):
        c, sig = concerns.split_mid(mid)
        if c in m.new or sig in m.changed.get(c, ()):
            continue
        if _match(architecture.top(c), keep) or c in m.ix and _throwable(m.ix, c):
            continue           # exceptions are data carriers; the API keeps their classes as they are
        old_live.append(mid)
    oc = sum(m.cc.get(concerns.split_mid(x)[0], {}).get(concerns.split_mid(x)[1], [1, 0])[0] for x in old_live)
    return {"orig": o, "now": n, "entries": per, "old_live": old_live, "old_live_cc": oc, "structure": st,
            "modules": _modules(m, alive, t.get("modules", {}))}


def free_clinit(ix, cc, c):
    """A static initialiser that only sets up constants: straight-line code (no branch, no
    handler) that calls nothing but the JDK. It runs once per class, whatever entry runs
    first, so the target's entry costs leave it out: a private static constant table must not
    make every getter of its class look costlier (the Commons CLI rounds, §17.13)."""
    for sig, meth in ix.get(c, {}).get("methods", {}).items():
        if sig.startswith("<clinit>"):
            return cc.get(c, {}).get(sig, [1, 0])[0] == 1 and all(_constant_insn(c, i) for i in meth["insns"])
    return False


# JDK code that can call back into the program or load code: never part of a "constant"
_CALLBACKS = ("java.lang.Class", "java.lang.ClassLoader", "java.util.ServiceLoader", "java.lang.reflect.",
              "java.lang.invoke.", "java.lang.Thread", "java.lang.System", "java.lang.Runtime")


def _constant_insn(c, insn):
    op, owner, name, _ = insn
    if op in ("indy", "monitorenter"):
        return False
    own = owner == c or owner.startswith(c + "$")
    if op.startswith("invoke"):
        return (own and name == "<init>") or (owner.startswith(("java.lang.", "java.util.")) and
                                              not owner.startswith(_CALLBACKS) and name != "sort")
    if op.startswith("ldc"):
        return True                       # a class literal loads no code and runs no initialiser
    if owner:                             # fields, new, arrays, casts: the class's own or the JDK's
        return own or owner.startswith(("java.lang.", "java.util.", "[")) and not owner.startswith(_CALLBACKS)
    return True


def _entry_costs(m, entries, decisions=False):
    """architecture.measure_entries with constant-only static initialisers costing nothing,
    on both sides (the architecture gate's own ratchet still counts them). `decisions`: as
    architecture.entry_costs counts them, where such an initialiser costs nothing anyway."""
    if decisions:
        before = architecture.entry_costs(m.orig, m.cc_orig, entries, True)
        after = architecture.entry_costs(m.ix, m.cc, entries, True)
        return {e: {"original": {k: before[e][k] for k in ("cost", "footprint", "methods")},
                    "now": {k: after[e][k] for k in ("cost", "footprint", "methods")}} for e in sorted(entries)}

    def free(ix, cc):
        out = dict(cc)
        for c in ix:
            sig = next((s for s in cc.get(c, {}) if s.startswith("<clinit>")), None)
            if sig and free_clinit(ix, cc, c):
                out[c] = dict(cc[c], **{sig: [0, cc[c][sig][1]]})
        return out
    before = architecture.entry_costs(m.orig, free(m.orig, m.cc_orig), entries)
    after = architecture.entry_costs(m.ix, free(m.ix, m.cc), entries)
    return {e: {"original": {k: before[e][k] for k in ("cost", "footprint", "methods")},
                "now": {k: after[e][k] for k in ("cost", "footprint", "methods")}} for e in sorted(entries)}


_JDK_THROWABLES = ("java.lang.Throwable", "java.lang.Exception", "java.lang.Error", "java.lang.RuntimeException")


def _throwable(ix, c):
    """An exception class: what it carries is fixed by the API, so it stays as it is."""
    return any(s in _JDK_THROWABLES or (s.startswith("java.") and s.endswith(("Exception", "Error")))
               for s in [c] + concerns._supers(ix, c))


def _expand(patterns, members):
    return [x for x in members if _match(x, patterns)]


def live_cc(x, s, t):
    """The live_cc of a measure `x` (its summary `s`) as target `t` counts it: edition 2 leaves out the 1
    every method counts."""
    return s["live_cc"] - (x["live_methods"] if t.get("rules", 1) >= 2 else 0)


def cost_limit(cost, growth):
    """What an entry may cost under edition 2: `growth` more than in the original, rounded up to a
    whole decision (10% of three decisions is none at all). An entry without a decision gets none."""
    return math.ceil(round(cost * (1 + growth), 6))


def _modules(m, alive, mods):
    if not mods:
        return []
    def mod(c):
        for name, v in sorted(mods.items()):
            if _match(architecture.top(c), v["classes"]):
                return name
        return None
    live_classes = sorted({architecture.top(concerns.split_mid(x)[0]) for x in alive})
    out = [f"class {c} is live but in no module of the target" for c in live_classes if mod(c) is None]
    for c in live_classes:
        a = mod(c)
        if a is None:
            continue
        for sig, used in sorted(architecture.class_refs(m.ix, c).items()):
            for u in sorted(used):
                b = mod(u)
                if b and b != a and b not in mods[a].get("may_use", []):
                    out.append(f"{a} -> {b}: {c} uses {u}, but {a} may not use {b}")
    return sorted(set(out))


def design_values(t, ms, boundary):
    """{goal: (value, budget, detail)} for the design goals (those a step can change)."""
    o, n = ms["orig"], ms["now"]
    so, sn = quality.summary(o), quality.summary(n)
    b = t["budgets"]

    def budget(k, orig_value):
        v = b.get(k)
        return orig_value if v == "original" else v
    growth = t["entry_growth"]
    decisions = t.get("rules", 1) >= 2
    costlier = sorted(e for e, v in ms["entries"].items()
                      if v["now"]["cost"] > (cost_limit(v["original"]["cost"], growth) if decisions else
                                             v["original"]["cost"] * (1 + growth)))
    removed = [x for x in quality.compare_api(o, n) if not _match(x, t.get("drop_api", {}))]
    ex = t.get("exempt", {})
    # exempt methods (a stated reason each, §17.13) are left out of the method-level goals of
    # the hybrid; the original's values, which "original" budgets stand for, keep them
    ccs = [x for x in n.get("cc_live", []) if x[1] not in ex]
    top = ccs[0] if ccs else ([1, None] if n["live_methods"] else [0, None])
    max_budget = budget("max_cc", so["max_cc"])
    fwd = [x for x in n["forwarders"] if x not in ex]
    groups = [g for g in ([x for x in g if x not in ex] for g in n["clones"]) if len(g) > 1]
    out = {
        "live_cc": (live_cc(n, sn, t), budget("live_cc", live_cc(o, so, t)), []),
        # past its budget, max_cc's distance counts every method over it (summed excess), so
        # bringing down the second-worst method shows as progress (§17.13)
        "max_cc": (top[0], max_budget, [f"{m} ({c})" for c, m in ccs[:20]] if top[1] else [],
                   [c for c, _ in ccs]),
        "classes": (sn["classes"], budget("classes", so["classes"]), []),
        "forwarders": (len(fwd), budget("forwarders", so["forwarders"]), fwd),
        "clone_groups": (len(groups), budget("clone_groups", so["clone_groups"]), [" = ".join(g) for g in groups]),
        "lcom4_over_1": (sn["lcom4_over_1"], budget("lcom4_over_1", so["lcom4_over_1"]), n["lcom4"]["over_1"]),
        "old_live_cc": (ms["old_live_cc"], budget("old_live_cc", None), ms["old_live"]),
        "entries_costlier": (len(costlier), budget("entries_costlier", None), costlier),
        "api_removed": (len(removed), budget("api_removed", None), removed),
        "hooks_bypassed": (len(n.get("bypassed_hooks", [])), budget("hooks_bypassed", None), n.get("bypassed_hooks", [])),
        "modules": (len(ms["modules"]), budget("modules", None), ms["modules"]),
    }
    if t.get("rules", 1) >= 3:
        # a call the JDK makes leaves no trace in the bytecode, so its absence says nothing (§18.9)
        hooks = [x for x in n.get("bypassed_hooks", []) if concerns.split_mid(x)[1] not in OBJECT_METHODS]
        out["hooks_bypassed"] = (len(hooks), budget("hooks_bypassed", None), hooks)
    st = ms.get("structure")
    if st is not None:
        rows = st["rows"]
        for k, col in (("npath_max", 0), ("cognitive_max", 1), ("longest_method", 2)):
            worst = sorted(rows, key=lambda r: (-r[col], r[3]))[:20]
            out[k] = (st["now"][k], budget(k, st["orig"][k]), [f"{r[3]} ({r[col]})" for r in worst if r[col]][:20])
        out["cognitive"] = (st["now"]["cognitive"], budget("cognitive", st["orig"]["cognitive"]), [])
    if "graph" in n and "graph" in o:
        g, go = n["graph"], o["graph"]
        bud, det = budget("class_deps", go["class_deps"]), []
        extra = split_deps(t, o, n) if b.get("class_deps") == "original" and not costlier else 0
        if extra:
            det = [f"{bud} as in the original, and {extra} to or from classes it did not have"]
        out["class_deps"] = (g["class_deps"], bud + extra if extra else bud, det)
        out["propagation_cost"] = (g["propagation_cost"], budget("propagation_cost", go["propagation_cost"]), [])
        out["wmc_max"] = (n["wmc_max"][0], budget("wmc_max", o["wmc_max"][0]), [n["wmc_max"][1]] if n["wmc_max"][1] else [])
        out["rfc_max"] = (n["rfc_max"][0], budget("rfc_max", o["rfc_max"][0]), [n["rfc_max"][1]] if n["rfc_max"][1] else [])
    bound = set(boundary.get("entries", [])) | set(boundary.get("observers", []))
    unbound = sorted(x for x in o["api_methods"] + o["api_fields"] if x not in bound
                     and not _match(x, t.get("unbound", {})) and not _match(x, t.get("drop_api", {}))
                     # the harness calls methods only: no entry can bind a constructor (§18.9)
                     and not (t.get("rules", 1) >= 3 and ".<init>(" in x))
    out["api_unbound"] = (len(unbound), budget("api_unbound", None), unbound)
    return out


def split_deps(t, o, n):
    """The dependencies that a design may have over the original's number because it split classes up
    (DESIGN.md §18.5): those to or from a class the original did not have. Only with design_check,
    where a panel judges what the split is good for, and only while a change spreads no further than
    in the original (propagation_cost); the caller checks that no entry is costlier. The classes the
    original had may still not depend on each other more than they did there."""
    if not t.get("design_check") or n["graph"]["propagation_cost"] > o["graph"]["propagation_cost"]:
        return 0
    had = {architecture.top(concerns.split_mid(x)[0]) for x in o["live"]} | set(o["dead_classes"])
    return sum(1 for a, b in n["graph"]["edges"] if a not in had or b not in had)


def goals(values):
    """[{goal, value, budget, met, over, detail}] in GOALS order; a goal without budget is met."""
    out = []
    for k in GOALS:
        if k not in values:
            continue
        v, bud, det = values[k][:3]
        met = bud is None or v <= bud
        parts = values[k][3] if len(values[k]) > 3 else None
        over = 0 if met else (sum(max(x - bud, 0) for x in parts) if parts else v - bud)
        out.append({"goal": k, "value": v, "budget": bud, "met": met,
                    "over": over, "detail": det[:20], "more": max(len(det) - 20, 0)})
    return out


def analyzer_goal(findings, excepted, budget, original=None):
    """Goal analyzer_findings (§18.1). `value` counts every finding, so that steps compare like
    with like; those the panel excepted on this very tree (`excepted`: their keys) do not
    count against the budget. `rules` is what `ratchet` holds a step to.

    `original`: the findings on the original, from the fourth edition on (§18.12). Then what counts against the
    budget is how many more findings each rule has than in the original, and `detail` names the ones that may be new."""
    from architect import analyzers, baseline
    left = [x for x in findings if x["key"] not in excepted]
    b = budget or 0
    more, due = ({}, left) if original is None else baseline.over(left, original)
    n = len(left) if original is None else sum(more.values())
    det = [f"{x['key']} (line {x['line']})" for x in due]
    out = {"goal": "analyzer_findings", "value": len(findings), "budget": budget, "met": n <= b,
           "over": max(n - b, 0), "detail": det[:20], "more": max(len(det) - 20, 0),
           "excepted": len(findings) - len(left), "rules": analyzers.rules(findings)}
    if original is not None:
        was = analyzers.rules(original)
        out.update(as_in_original=len(left) - n, over_rules={r: [k + was.get(r, 0), was.get(r, 0)] for r, k in sorted(more.items())})
    return out


def share_goal(findings, original, share):
    """Goal analyzer_share (§18.13): of the findings the original has, at most `share` may be left on the clean
    tree. Per rule, what is left is what it finds now, up to what it finds in the original (what it finds beyond that
    is goal analyzer_findings). Excepted or not, a finding counts, so no vote lowers this. `detail` names the rules
    with the most left."""
    from architect import analyzers, baseline
    kept, was, cap = baseline.left(findings, original), analyzers.rules(original), baseline.allowed(original, share)
    det = [f"{r}: {k} of the original's {was[r]}" for r, k in sorted(kept.items(), key=lambda kv: (-kv[1], kv[0])) if k]
    n = sum(kept.values())
    return {"goal": "analyzer_share", "value": n, "budget": cap, "met": n <= cap, "over": max(n - cap, 0),
            "detail": det[:20], "more": max(len(det) - 20, 0), "original": len(original), "share": share}


def gap(gs):
    """One number for how far a state is from its target: the sum over unmet goals of how far
    each is over its budget, relative to the budget (an absolute count when the budget is 0).
    For max_cc "how far" is the summed excess of every method over the budget."""
    return round(sum(g["over"] / max(g["budget"] or 0, 1) for g in gs if not g["met"]), 6)


def unheld(t):
    """Goals no single step is held to under target `t`, beside ROUND_GOALS. From edition 3 on a step may
    trade one analyzer finding for a better design; the run is done only when none is left (from edition 4 on: when
    no rule finds more than in the original, §18.12)."""
    return ("analyzer_findings",) if t.get("rules", 1) >= 3 else ()


def ratchet(before, after, margin=None, start=None, skip=()):
    """Goals a step makes worse: a met goal that is no longer met, or an unmet goal that
    moves further from its budget (its value rises, or stays and its summed excess rises).
    `margin` ({goal: share}, the target's round_margin) with `start` ({goal: value} when the
    improvement round began): within a round a goal may not rise more than that share above
    where the round started, budget or not (§17.13)."""
    out = []
    for k, share in sorted((margin or {}).items()):
        g = next((x for x in after if x["goal"] == k), None)
        if g is None or start is None or start.get(k) is None:
            continue
        cap = start[k] * (1 + share)
        if g["value"] > cap:
            out.append(f"target: {k} rose from {start[k]} at the start of the improvement round to {g['value']}, "
                       f"past the round margin {share:g} (at most {cap:g}); a trade-off this large needs a new target")
    b = {g["goal"]: g for g in before}
    for g in after:
        x = b.get(g["goal"])
        if x is None or g["goal"] not in DESIGN_GOALS or g["goal"] in skip:
            continue
        if "rules" in g and "rules" in x:
            # no step adds a finding of any rule, however many of another it removes (§18.1)
            up = {r: (x["rules"].get(r, 0), n) for r, n in g["rules"].items() if n > x["rules"].get(r, 0)}
            for r, (was, n) in sorted(up.items()):
                names = [d for d in g.get("found", {}).get(r, []) if d not in x.get("found", {}).get(r, [])]
                out.append(f"target: {g['goal']}: {r} rose from {was} to {n}" + (f": {'; '.join(names[:5])}" if names else ""))
            continue
        if x["met"] and not g["met"]:
            out.append(f"target: {g['goal']} was within its budget ({x['value']} <= {g['budget']}), now {g['value']}"
                       + (f": {', '.join(map(str, g['detail'][:3]))}" if g["detail"] else ""))
        elif not x["met"] and g["value"] > x["value"]:
            out.append(f"target: {g['goal']} is over its budget {g['budget']} and rose from {x['value']} to {g['value']}"
                       + (f": {', '.join(map(str, g['detail'][:3]))}" if g["detail"] else ""))
        elif not x["met"] and not g["met"] and g["over"] > x["over"] and g["goal"] == "max_cc":
            out.append(f"target: {g['goal']} is over its budget {g['budget']} and its summed excess rose from "
                       f"{x['over']} to {g['over']}" + (f": {', '.join(map(str, g['detail'][:3]))}" if g["detail"] else ""))
    return out


def spec_values(t, per_entry, new_entries):
    """The specification goals, over the entries of roots added since the target was adopted
    (earlier roots are frozen: their weaknesses are reported by `audit`, not enforced).
    per_entry: {entry: {"ok", "free", "pre", "fail"}} on the original."""
    thin, heavy = [], []
    for e in sorted(new_entries):
        if _match(e, t.get("free_ok", {})):
            continue
        c = per_entry.get(e, {"ok": 0, "free": 0, "fail": 0})
        pinned = c["ok"] + c.get("fail", 0)
        if pinned < t["min_nonfree"]:
            thin.append(f"{e}: {pinned} pinned case(s), {c['free']} free")
        adm = pinned + c["free"]
        if adm and c["free"] / adm > t["max_free_share"]:
            heavy.append(f"{e}: {c['free']} of {adm} admitted cases free")
    b = t["budgets"]
    return {"thin_entries": (len(thin), b.get("thin_entries"), thin),
            "free_heavy": (len(heavy), b.get("free_heavy"), heavy)}
