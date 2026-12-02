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


def _downgraded(new_lock, key, old_grade, new_grade):
    for d in new_lock.get("downgrades", []):
        if d.get("obligation") == key and d.get("from") == old_grade and d.get("to") == new_grade:
            return True
    return False


def node_grades(lock):
    per = {}
    for ob in lock.get("obligations", {}).values():
        per.setdefault(ob["node"], []).append(ob["grade"])
    return {n: min_grade(gs) for n, gs in per.items()}


def ratchet(old_lock, new_lock):
    """Violations of 'a grade never drops silently'. Empty list = the ratchet passes.

    1. An obligation present in both may not drop in grade, nor keep its grade on a weaker
       basis, unless new_lock.downgrades has a matching entry (a human-signed record).
    2. An obligation may not disappear: it must be listed under `retired`.
    3. A node's grade (minimum of its live obligations) may not drop, unless a downgrade
       entry names `node:<id>`.
    4. Downgrade entries may only be added, never removed.
    """
    bad = []
    old_ob, new_ob = old_lock.get("obligations", {}), new_lock.get("obligations", {})
    retired = new_lock.get("retired", {})
    for key, o in sorted(old_ob.items()):
        n = new_ob.get(key)
        if n is None:
            if key not in retired:
                bad.append(f"{key}: obligation disappeared without being retired")
            continue
        if not ge(n["grade"], o["grade"]):
            if not _downgraded(new_lock, key, o["grade"], n["grade"]):
                bad.append(f"{key}: grade dropped {o['grade']} -> {n['grade']} without a signed downgrade")
        elif n["grade"] == o["grade"] and _smaller(o.get("basis", {}), n.get("basis", {})):
            if not _downgraded(new_lock, key, o["grade"], n["grade"]):
                bad.append(f"{key}: same grade {o['grade']} on a weaker basis without a signed downgrade")
    for key in sorted(old_lock.get("retired", {})):
        if key not in retired:
            bad.append(f"{key}: a retired obligation was removed from the record")
    old_nodes, new_nodes = node_grades(old_lock), node_grades(new_lock)
    for node, g in sorted(old_nodes.items()):
        if node in new_nodes and not ge(new_nodes[node], g):
            if not _downgraded(new_lock, f"node:{node}", g, new_nodes[node]):
                bad.append(f"node {node}: grade dropped {g} -> {new_nodes[node]} without a signed downgrade")
    old_d = [repr(sorted(d.items())) for d in old_lock.get("downgrades", [])]
    new_d = [repr(sorted(d.items())) for d in new_lock.get("downgrades", [])]
    for d in old_d:
        if d not in new_d:
            bad.append(f"a downgrade entry was removed: {d}")
    return bad
