"""Candidate splits of a node, computed from the code (DESIGN.md §17.4).

Choosing a split is the step where judgment is unavoidable: which concepts the code should
have. What it can be computed from is not judgment: which entries run the same code, which
code every entry runs, which entries share mutable state, and where the code repeats
itself. `architect candidates <node>` gives the driving agent that analysis, so it chooses
among measured options and names them, instead of reading the old code to find them:

  kernel     methods most of the node's entries run (more than half): code a split either
             keeps in the parent's glue or gives one child that the others use
  clusters   groups of entries that run the same code once the kernel is set aside:
             average-link agglomerative clustering on the Jaccard similarity of the
             methods each entry runs, merged while the similarity is at least `threshold`,
             ties broken by name, so the same code always gives the same clusters
  state      per cluster, the static fields its code writes (shared mutable state a split
             has to give one owner) and the ones it shares with other clusters
  clones     groups of methods under the node with the same or nearly the same bytecode
             (quality.clones): code the split should give one home

Everything is a pure function of the class files; nothing here is a gate.
"""
from architect import architecture, concerns, quality

THRESHOLD = 0.3
KERNEL_SHARE = 0.5


def _jaccard(a, b):
    return len(a & b) / len(a | b) if a or b else 1.0


def clusters(cores, threshold=THRESHOLD):
    """Average-link agglomerative clustering of {entry: set of methods}; deterministic."""
    groups = [[e] for e in sorted(cores)]
    sim = {}

    def s(i, j):
        a, b = tuple(groups[i]), tuple(groups[j])
        k = (a, b)
        if k not in sim:
            tot = sum(_jaccard(cores[x], cores[y]) for x in a for y in b)
            sim[k] = tot / (len(a) * len(b))
        return sim[k]
    while len(groups) > 1:
        best = None
        for i in range(len(groups)):
            for j in range(i + 1, len(groups)):
                v = s(i, j)
                if best is None or v > best[0] + 1e-12:
                    best = (v, i, j)
        if best[0] < threshold:
            break
        _, i, j = best
        groups[i] = sorted(groups[i] + groups[j])
        del groups[j]
        groups.sort()
    return groups


def analyse(cache, orig_dir, hybrid_dir, tree, nid, recompile=None, threshold=THRESHOLD):
    m = architecture.Model(cache, orig_dir, hybrid_dir, tree, recompile)
    entries = sorted(e for e in tree["nodes"][nid]["interface"] if concerns.split_mid(e)[0] in m.ix)
    subs, memo = architecture._subtypes(m.ix), {}
    reach = {e: architecture.closure(m.ix, subs, [e], memo) for e in entries}
    df = {}
    for e, ms in reach.items():
        for x in ms:
            df[x] = df.get(x, 0) + 1
    n = max(len(entries), 1)
    kernel = sorted(x for x, k in df.items() if k / n > KERNEL_SHARE and len(entries) > 2)
    ks = set(kernel)
    cores = {e: reach[e] - ks for e in entries}

    def cc(ms):
        return sum(m.cc.get(concerns.split_mid(x)[0], {}).get(concerns.split_mid(x)[1], [1, 0])[0] for x in ms)

    def statics(ms, op):
        out = set()
        for x in ms:
            c, sig = concerns.split_mid(x)
            for o, owner, name, _ in m.ix[c]["methods"][sig]["insns"]:
                if o == op and owner in m.ix:
                    fl = m.ix[owner]["fields"].get(name, [[], ""])[0]
                    if "final" not in fl:
                        out.add(f"{owner}.{name}")
        return out
    groups = clusters(cores, threshold)
    out = []
    writes = {}
    for i, g in enumerate(groups, start=1):
        ms = set().union(*(cores[e] for e in g))
        w = statics(ms, "putstatic")
        writes[i] = w
        out.append({"id": f"C{i}", "entries": g, "methods": len(ms), "cc": cc(ms),
                    "classes": sorted({architecture.top(concerns.split_mid(x)[0]) for x in ms}),
                    "writes_static": sorted(w), "reads_static": sorted(statics(ms, "getstatic")),
                    "trivial": cc(ms) <= 2})
    for c in out:
        i = int(c["id"][1:])
        c["shares_state_with"] = sorted(f"C{j}" for j, w in writes.items() if j != i and
                                        (w & set(c["reads_static"]) or writes[i] & set(out[j - 1]["reads_static"])))
    allm = set().union(*reach.values()) if reach else set()
    cl = quality.clones(m.code, allm)
    return {"node": nid, "entries": len(entries), "threshold": threshold,
            "kernel": {"methods": len(kernel), "cc": cc(kernel),
                       "classes": sorted({architecture.top(concerns.split_mid(x)[0]) for x in kernel}),
                       "examples": kernel[:15]},
            "clusters": out, "clones": cl,
            "how": "each cluster is a candidate child (or a group of them); the kernel is code most entries run, a "
                   "candidate for the parent's glue or a child the others use; clusters that share state need one "
                   "owner of it (a child, or the glue); give each clone group one home"}
