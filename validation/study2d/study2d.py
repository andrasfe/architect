"""Study 2d: is the judge right when it is sure? The strict verdict, on libraries it has not seen. See PROTOCOL.md.

  study2d.py cases WORK     freeze the cases from WORK/pool.json (study 2b's pool, without the libraries study 2b used or the model remembers): cases.json
  study2d.py check WORK | judge WORK | analyse
"""
import collections, json, os, random, sys
HERE = os.path.dirname(os.path.realpath(__file__)); sys.path[:0] = [os.path.join(os.path.dirname(HERE), d) for d in ("study2", "study2b")] + [HERE]
import neutral, study2, study2b  # noqa: E402
from study2 import dump, load, mean  # noqa: E402
SPLITS, PER_KIND, PLANTS, CHANGED = 100, 10, 3, 10       # splits asked (every merge is); neutral pairs per kind; planted defects per kind; lines a neutral edit must change
SURE = ("clear", "large")
BARS = {"right": 0.85, "interval": 0.75, "stratum": 0.80, "decided": 15, "share": 0.35, "neutral": 2, "planted wrong": 0, "planted right": 0.5}


def p(name): return os.path.join(HERE, name)
def lines(name): return [json.loads(x) for x in open(p(name), encoding="utf-8")] if os.path.exists(p(name)) else []


def seen(work, c):
    """The side the maintainers chose, as the judge sees it: study2.plain until it changes nothing more."""
    a = study2.sides(work, dict(c, part="maintainers"))[0]
    for _ in range(5): a, b = {f: study2.plain(t) for f, t in a.items()}, a
    return a if a == b else None


def neutral_pair(work, c):
    a = seen(work, c); b = neutral.edit(c["kind"], a) if a else None
    if not b or {f: study2.plain(t) for f, t in b.items()} != b: return None
    return a, b


def cases(work):
    if os.path.exists(p("cases.json")): raise SystemExit("the cases are frozen")
    B = load(study2b.p("cases.json")); out_of = set(B["known"]) | {c["group"] for c in B["cases"] if c["part"] == "maintainers"}
    free = sorted((c for c in load(os.path.join(work, "pool.json"))["pool"] if c["library"] not in out_of), key=lambda c: study2b.order(c["commit"]))
    by = {s: [c for c in free if c["stratum"] == s] for s in ("merge", "split")}; take = {"merge": by["merge"], "split": by["split"][:SPLITS]}
    out = [dict({k: v for k, v in c.items() if k != "names"}, id=f"{s[0].upper()}{i + 1:03d}", part="maintainers", group=c["library"]) for s in take for i, c in enumerate(take[s])]
    asked = {c["library"] for c in out}; n = collections.Counter(); N = []
    for c in by["split"][SPLITS:]:                       # neutral pairs: the maintainers' side of further splits, of libraries that are not asked about
        if c["library"] in asked or len(N) == PER_KIND * len(neutral.KINDS): continue
        for kind in sorted(neutral.KINDS, key=lambda k: (n[k], neutral.KINDS.index(k))):
            if n[kind] == PER_KIND: continue
            c2 = {"part": "neutral", "kind": kind, "group": c["library"], "library": c["library"], "commit": c["commit"], "parent": c["parent"], "new": c["new"], "old": c["old"]}; ab = neutral_pair(work, c2)
            if ab and not neutral.proof(kind, *ab) and (kind == "identical" or neutral.changed(*ab) >= CHANGED): n[kind] += 1; asked.add(c["library"]); N.append(c2); break
    for i, c in enumerate(N): c["id"] = f"N{i + 1:02d}"
    plants = load(os.path.join(os.path.dirname(HERE), "plants.json")); rnd = random.Random("study2d"); D = []
    used = {(c["group"], c["kind"], c["site"]) for c in load(study2.os.path.join(study2.HERE, "cases.json"))["cases"] if c["part"] == "planted"}
    for kind in sorted({k for v in plants.values() for k in v if k[0] == "D"}):
        sites = [(g, s) for g in sorted(plants) for s in plants[g].get(kind, []) if (g, kind, s) not in used]; rnd.shuffle(sites)
        D += [{"part": "planted", "group": g, "kind": kind, "site": s} for g, s in sites[:PLANTS]]
    for i, c in enumerate(D): c["id"] = f"D{i + 1:02d}"
    dump(p("cases.json"), {"cases": out + N + D}); print(collections.Counter((c["part"], c.get("stratum") or c.get("kind")[:9]) for c in out + N + D))


_sides = study2.sides
def sides(work, c): return neutral_pair(work, c) if c["part"] == "neutral" else _sides(work, c)


def check(work):
    bad, n, longest = [], 0, 0
    for c in load(p("cases.json"))["cases"]:
        try: a, b = ({f: study2.plain(t) for f, t in x.items()} for x in sides(work, c)); n += 1
        except Exception as e: bad.append((c["id"], repr(e)[:200])); continue
        longest = max(longest, sum(t.count("\n") for x in (a, b) for t in x.values()))
        if c["part"] == "neutral":
            why = neutral.proof(c["kind"], a, b)
            if why or (c["kind"] != "identical" and neutral.changed(a, b) < CHANGED): bad.append((c["id"], why or "changes too little"))
        elif not a or not b or a == b: bad.append((c["id"], "a side is empty or both are the same"))
    print(n, "cases, the longest", longest, "lines | bad:", bad); return 1 if bad else 0


def judge(work):
    import guard
    guard.refuse_keys(); study2.sides = sides; done = {(j["id"], j["good_first"]) for j in lines("judgments.jsonl")}
    jobs = [(c, o) for c in load(p("cases.json"))["cases"] for o in (True, False) if (c["id"], o) not in done]; random.Random(4).shuffle(jobs)
    study2b.p = p; study2b.run(jobs, lambda j: study2.ask(work, *j), "judgments.jsonl")


def verdict(a, b):
    """The strict verdict of two answers to one pair, the sides swapped: 'right' or 'wrong' when both name the same side and both are sure, else None."""
    if a["right"] != b["right"] or a["margin"] not in SURE or b["margin"] not in SURE: return None
    return "right" if a["right"] else "wrong"


def headline(rows):
    """rows: (library, stratum, verdict). Of the decided pairs, the share that is right: the mean of `split` and `merge`."""
    s = {k: [v == "right" for _, st, v in rows if st == k and v] for k in ("split", "merge")}
    return mean([mean(v) for v in s.values()]) if all(s.values()) else None


def interval(rows, draws=10000, seed=1):
    by = collections.defaultdict(list)
    for r in rows: by[r[0]].append(r)
    libs = sorted(by); r = random.Random(seed); m = sorted(x for x in (headline([y for l in r.choices(libs, k=len(libs)) for y in by[l]]) for _ in range(draws)) if x is not None)
    return [round(m[int(len(m) * .025)], 3), round(m[int(len(m) * .975) - 1], 3)]


def analyse(all_cases, judgments):
    two = collections.defaultdict(dict)
    for j in judgments: two[j["id"]].setdefault(j["good_first"], j)
    v = {i: verdict(x[True], x[False]) for i, x in two.items() if len(x) == 2}; missing = [c["id"] for c in all_cases if c["id"] not in v]
    part = lambda q: [c for c in all_cases if c["part"] == q and c["id"] in v]; M = part("maintainers"); rows = [(c["group"], c["stratum"], v[c["id"]]) for c in M]
    def of(cs): n = collections.Counter(v[c["id"]] for c in cs); d = n["right"] + n["wrong"]; return {"cases": len(cs), "decided": d, "right": n["right"], "wrong": n["wrong"], "right of decided": round(n["right"] / d, 3) if d else None}
    S = {s: of([c for c in M if c["stratum"] == s]) for s in ("split", "merge")}; h = headline(rows); N, D = of(part("neutral")), of(part("planted"))
    out = {"missing": missing, "maintainers": dict(of(M), headline=round(h, 3) if h is not None else None, interval=interval(rows) if h is not None else None, **S), "neutral": N, "planted": D,
           "neutral by kind": {k: of([c for c in part("neutral") if c["kind"] == k]) for k in neutral.KINDS},
           "every answer": {"asked": len(judgments), "right": round(mean([float(j["right"]) for j in judgments if j["id"] in {c["id"] for c in M}] or [0]), 3)}}
    b = {"right when sure": h is not None and h >= BARS["right"] and out["maintainers"]["interval"][0] > BARS["interval"],
         **{s: S[s]["decided"] >= BARS["decided"] and S[s]["right of decided"] >= BARS["stratum"] for s in S},
         "sure often enough": bool(M) and out["maintainers"]["decided"] / len(M) >= BARS["share"],
         "not sure of a neutral pair": bool(N["cases"]) and N["decided"] <= BARS["neutral"],
         "planted defects": bool(D["cases"]) and D["wrong"] <= BARS["planted wrong"] and D["right"] / D["cases"] >= BARS["planted right"], "complete": not missing}
    return dict(out, bars=b, calibrated=all(b.values()))


if __name__ == "__main__":
    what = sys.argv[1]
    if what == "analyse": r = analyse(load(p("cases.json"))["cases"], lines("judgments.jsonl")); dump(p("results.json"), r); print(json.dumps(r, indent=1))
    else: sys.exit({"cases": cases, "check": check, "judge": judge}[what](os.path.realpath(sys.argv[2])))
