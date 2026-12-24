"""Evidence grades and the ratchet (DESIGN.md §8).

    G4  universal proof          kernel-checked, all inputs, all environments
    G3  bounded exhaustive       kernel-checked, every input of a stated finite domain
    G2  sampled differential     the jvm2lean model and HotSpot agree, and the statement holds,
                                 on a recorded sample
    G1  unverified               anything less, including "HotSpot alone agrees"

A grade is computed by `grade_of` from gate results, never written by hand. The ratchet
(`ratchet`) compares two versions of grades.lock and lists every silent drop.
"""
ORDER = {"G1": 1, "G2": 2, "G3": 3, "G4": 4}


def ge(a, b):
    return ORDER[a] >= ORDER[b]


def min_grade(grades):
    grades = list(grades)
    return min(grades, key=ORDER.__getitem__) if grades else "G1"


def max_grade(grades):
    grades = list(grades)
    return max(grades, key=ORDER.__getitem__) if grades else "G1"


def compositional(grades):
    """A root's compositional grade (DESIGN.md §8.2): defined only when every obligation of the
    tree is G4, and then it is G4. Below G4 a child's grade is about its own domain or sample,
    which says nothing about the inputs its parent sends it, so G1 (no compositional evidence)."""
    grades = list(grades)
    return "G4" if grades and all(g == "G4" for g in grades) else "G1"


def grade_of(results):
    """The grade an obligation reaches from its gate results.

    `results` maps a gate name to a dict with at least {"status": ...}:
      lean_universal: {"status": "proved"}                    -> G4
      lean_bounded:   {"status": "proved", "domain": {...}}   -> G3
      model:          {"status": "agree", "sample": {...}}    \\ both  -> G2
      hotspot:        {"status": "pass",  "sample": {...}}    /
    Anything "unavailable", "unverified" or missing contributes nothing. A refutation is not
    a grade: callers must reject the obligation before asking for its grade.
    """
    def st(name):
        return (results.get(name) or {}).get("status")
    if st("lean_universal") == "proved":
        return "G4"
    if st("lean_bounded") == "proved":
        return "G3"
    if st("model") == "agree" and st("hotspot") == "pass":
        return "G2"
    return "G1"


def basis_of(grade, results):
    """What a grade rests on, so that 'the same grade on a smaller domain' is visible."""
    if grade == "G3":
        return {"domain": results["lean_bounded"].get("domain", {})}
    if grade == "G2":
        return {"sample": results["hotspot"].get("sample", {})}
    return {}


def _smaller(old, new):
    """True if `new`'s basis is weaker than `old`'s at the same grade."""
    if "sample" in old:
        o, n = old["sample"], new.get("sample", {})
        return n.get("generator") != o.get("generator") or n.get("cases", 0) < o.get("cases", 0)
    if "domain" in old:
        o, n = old["domain"], new.get("domain", {})
        for k, vals in o.items():
            if not set(map(str, vals)) <= set(map(str, n.get(k, []))):
                return True
    return False


def _downgraded(downgrades, key, old_grade, new_grade):
    return any(d.get("obligation") == key and d.get("from") == old_grade and d.get("to") == new_grade
               for d in downgrades)


def node_grades(lock):
    per = {}
    for ob in lock.get("obligations", {}).values():
        per.setdefault(ob["node"], []).append(ob["grade"])
    return {n: min_grade(gs) for n, gs in per.items()}


# The families of obligations a node's grade is compared within (rule 3 of `ratchet`): an
# implementation is an adapter's realizability or a leaf's contract, so a leaf that replaces
# an adapter is compared with it.
FAMILY = {"realizability": "impl", "contract": "impl"}


def _family_grades(lock, skip=()):
    per = {}
    for key, ob in lock.get("obligations", {}).items():
        if key in skip:
            continue
        per.setdefault((ob["node"], FAMILY.get(ob.get("kind"), ob.get("kind"))), []).append(ob["grade"])
    return {k: min_grade(gs) for k, gs in per.items()}


def ratchet(old_lock, new_lock, downgrades=()):
    """Violations of 'a grade never drops silently'. Empty list = the ratchet passes.

    `downgrades` are the entries of downgrades.json, a human file: CI accepts a change to it
    only in a signed commit that touches nothing else (verify.py). Nothing the orchestrator
    or an agent writes into grades.lock can excuse a drop.

    1. An obligation present in both may not drop in grade, nor keep its grade on a weaker
       basis, unless a downgrade entry matches.
    2. An obligation may not disappear: it must be listed under `retired`.
    3. A node's grade may not drop, unless a downgrade entry names `node:<id>`: within each
       family of its obligations (its roots, its composition, its implementation: an adapter's
       realizability or a leaf's contract) that it had before and still has, the minimum may not
       drop. A family the node did not have yet (the composition obligation of its first split)
       is not a drop: it is a new claim with its own grade, guarded by rule 1 from then on
       (DESIGN.md §17.18; before, a run had to split its root before enabling the model gate).
       Likewise a root obligation a wave adds (`grow`) does not lower its node: it is new.
       A node whose obligations are all retired has been withdrawn (a climb); what it supported
       is still guarded by rule 1 on the root obligations.
    4. A retired obligation stays retired, with the grade it had.
    """
    bad = []
    old_ob, new_ob = old_lock.get("obligations", {}), new_lock.get("obligations", {})
    retired = new_lock.get("retired", {})
    for key, o in sorted(old_ob.items()):
        n = new_ob.get(key)
        if n is None:
            if key not in retired:
                bad.append(f"{key}: obligation disappeared without being retired")
            elif retired[key].get("grade") != o["grade"]:
                bad.append(f"{key}: retired with another grade than it had")
            continue
        if not ge(n["grade"], o["grade"]):
            if not _downgraded(downgrades, key, o["grade"], n["grade"]):
                bad.append(f"{key}: grade dropped {o['grade']} -> {n['grade']} without a signed downgrade")
        elif n["grade"] == o["grade"] and _smaller(o.get("basis", {}), n.get("basis", {})):
            if not _downgraded(downgrades, key, o["grade"], n["grade"]):
                bad.append(f"{key}: same grade {o['grade']} on a weaker basis without a signed downgrade")
    for key, o in sorted(old_lock.get("retired", {}).items()):
        if retired.get(key) != o:
            bad.append(f"{key}: a retired obligation was removed or changed")
    # a root obligation that is new (a wave's root, added by `grow`) is new work, not a drop
    fresh_roots = {k for k, o in new_ob.items() if k not in old_ob and o.get("kind") == "root"}
    old_f, new_f = _family_grades(old_lock), _family_grades(new_lock, fresh_roots)
    for (node, fam), g in sorted(old_f.items()):
        if (node, fam) in new_f and not ge(new_f[(node, fam)], g):
            if not _downgraded(downgrades, f"node:{node}", g, new_f[(node, fam)]):
                bad.append(f"node {node}: grade dropped {g} -> {new_f[(node, fam)]} ({fam}) without a signed downgrade")
    return bad
