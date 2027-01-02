"""Study 2: does one Claude judge agree with what people decided about Java designs? See PROTOCOL.md.

  study2.py cases WORK      freeze the cases: cases.json (needs WORK/repos, WORK/schnapp; run once, before any judgment)
  study2.py check WORK      build every case's two sides and look at them mechanically; asks nobody
  study2.py judge WORK      ask the judge, twice per case, the sides swapped; judgments.jsonl
  study2.py analyse         results.json from judgments.jsonl
"""
import collections, concurrent.futures as cf, hashlib, itertools, json, os, random, re, shutil, subprocess, sys, tempfile, threading
HERE = os.path.dirname(os.path.realpath(__file__)); REPO = os.path.dirname(os.path.dirname(HERE))
sys.path[:0] = [REPO, os.path.join(REPO, "measurements", "change-cost"), os.path.dirname(HERE), HERE]
MODEL, AT_ONCE, TRIES = "claude-opus-5-6", 6, 3
TOLERANCE, GAP = 0.2, 0.75              # classes of a pair: length within 20%, ratings at least 0.75 of a step apart (scale 0 to 3)
BARS = {"experts": 0.70, "maintainers": 0.70, "stratum": 0.60, "planted": 0.80, "neutral": (0.25, 0.75), "undecided": 0.25, "measure": 0.60}
CUE = re.compile(r"^.*(\$(Id|Revision|Date|Author|Header|LastChanged\w*|Rev)\b|@version|@since|@author|Copyright|\(c\)\s*\d{4}).*$", re.I)


def load(p):
    with open(p, encoding="utf-8") as f: return json.load(f)


def dump(p, x):
    with open(p, "w", encoding="utf-8") as f: f.write(json.dumps(x, indent=1, sort_keys=True) + "\n")


def plain(text):
    """The source without what dates it: the licence on top, and lines with a version, a date or an author."""
    text = re.sub(r"\A\s*/\*.*?\*/", "", text.replace("\r\n", "\n"), count=1, flags=re.S) if re.match(r"\s*/\*(?:(?!\*/).)*(licen[sc]e|copyright)", text, re.I | re.S) else text
    return "\n".join("" if CUE.match(l) else l for l in text.split("\n")).lstrip("\n")


def put(d, files):
    for p, t in files.items():
        q = os.path.join(d, p); os.makedirs(os.path.dirname(q), exist_ok=True)
        with open(q, "w", encoding="utf-8") as f: f.write(plain(t))


# ------------------------------------------------ the cases

def value(s):
    v = [float(x) for x in s.strip("{}").split(",")]; return sum(i * x for i, x in enumerate(v)) / sum(v)


def expert_source(work, row):
    """The file of a rated class: the one whose path ends most like the one in the record."""
    want = row["path"].replace("\\", "/").lower().split("/")[::-1]; best = (0, None)
    for p in INDEX(work).get(want[0], []):
        n = sum(1 for _ in itertools.takewhile(lambda ab: ab[0] == ab[1], zip(p.lower().split("/")[::-1], want)))
        best = max(best, (n, p), key=lambda x: x[0])
    return best[1]


_index = {}
def INDEX(work):
    if not _index:
        for dp, _, fs in os.walk(os.path.join(work, "schnapp", "x")):
            for f in sorted(fs):
                if f.endswith(".java") and "__MACOSX" not in dp: _index.setdefault(f.lower(), []).append(os.path.join(dp, f))
    return _index


def read(p): return open(p, encoding="utf-8", errors="replace").read()


def expert_cases(work):
    import csv
    rows = []
    for r in csv.DictReader(open(os.path.join(work, "schnapp", "labels.csv"))):
        p = expert_source(work, r)
        if p: rows.append((r["projectname"], r["packageandclass"], sum(1 for l in read(p).split("\n") if l.strip()), value(r["overall"])))
    c = sorted((-abs(a[3] - b[3]), abs(a[2] - b[2]), a[1], b[1], a, b) for a, b in itertools.combinations(rows, 2)
               if a[0] == b[0] and max(a[2], b[2]) <= (1 + TOLERANCE) * min(a[2], b[2]) and abs(a[3] - b[3]) >= GAP)
    used, out = set(), []
    for *_, a, b in c:
        if a[1] in used or b[1] in used: continue
        used |= {a[1], b[1]}; good, bad = (a, b) if a[3] < b[3] else (b, a)
        out.append({"id": f"E{len(out) + 1:02d}", "part": "experts", "group": a[0], "better": good[1], "worse": bad[1], "lines": [good[2], bad[2]]})
    return out


def cases(work):
    import mine
    if os.path.exists(os.path.join(HERE, "cases.json")): raise SystemExit("the cases are frozen")
    repos = sorted(x[:-4] for x in os.listdir(os.path.join(work, "repos")) if x.endswith(".git"))
    with cf.ThreadPoolExecutor(6) as ex: res = list(ex.map(lambda r: mine.cases(os.path.join(work, "repos", r + ".git")), repos))
    m = [dict(c, id=f"M{i + 1:02d}", part="maintainers", group=c["library"]) for i, c in enumerate(c for _, k, _ in res for c in k)]
    plants, d, n = load(os.path.join(os.path.dirname(HERE), "plants.json")), [], []
    rnd = random.Random("study2")
    for kind in sorted({k for v in plants.values() for k in v}):
        sites = [(name, s) for name in sorted(plants) for s in plants[name].get(kind, [])]; rnd.shuffle(sites)
        for name, s in sites[:3 if kind[0] == "D" else 5]: (d if kind[0] == "D" else n).append({"part": "planted" if kind[0] == "D" else "neutral", "group": name, "kind": kind, "site": s})
    for k, l in (("D", d), ("N", n)):
        for i, c in enumerate(l): c["id"] = f"{k}{i + 1:02d}"
    lab = hashlib.sha256(open(os.path.join(work, "schnapp", "labels.csv"), "rb").read()).hexdigest()
    dump(os.path.join(HERE, "cases.json"), {"labels_sha256": lab, "left_out": {l: w for l, _, w in res}, "cases": expert_cases(work) + m + d + n})
    print(collections.Counter((c["part"], c.get("stratum")) for c in load(os.path.join(HERE, "cases.json"))["cases"]))


# ------------------------------------------------ the two sides of a case: (what people or the plant say is better, the other)

_plants, _lock = {}, threading.Lock()
def sides(work, c):
    if c["part"] == "experts":
        import csv
        rows = {r["packageandclass"]: r for r in csv.DictReader(open(os.path.join(work, "schnapp", "labels.csv")))}
        return tuple({os.path.basename(p): read(p)} for p in (expert_source(work, rows[c["better"]]), expert_source(work, rows[c["worse"]])))
    if c["part"] == "maintainers":
        import mine
        repo = os.path.join(work, "repos", c["library"] + ".git")
        return tuple({p: mine.git(repo, "show", f"{rev}:{p}") for p in paths} for rev, paths in ((c["commit"], c["new"]), (c["parent"], c["old"])))
    import validate
    src = os.path.realpath(os.path.join(REPO, validate.DESIGNS[c["group"]]))
    with _lock:
        if c["group"] not in _plants:
            _plants[c["group"]] = validate.plants(os.environ.get("ARCHITECT_CACHE") or os.path.join(REPO, ".cache-architect"), src, c["group"], load(os.path.join(os.path.dirname(HERE), "plants.json"))[c["group"]])
    cand = next(x for x in _plants[c["group"]][c["kind"]] if x["site"] == c["site"])
    with tempfile.TemporaryDirectory(prefix="study2-") as t:
        validate.edit(cand, src, t + "/x")
        def tree(d): return {os.path.relpath(os.path.join(dp, f), d): read(os.path.join(dp, f)) for dp, _, fs in os.walk(d) for f in fs if f.endswith(".java")}
        a, b = tree(src), tree(t + "/x")
    return {p: x for p, x in a.items() if b.get(p) != x}, {p: x for p, x in b.items() if a.get(p) != x}


def check(work):
    bad, lines = [], []
    for c in load(os.path.join(HERE, "cases.json"))["cases"]:
        try: a, b = sides(work, c)
        except Exception as e: bad.append((c["id"], repr(e)[:200])); continue
        a, b = ({p: plain(t) for p, t in x.items()} for x in (a, b))
        if not a or not b or a == b: bad.append((c["id"], "a side is empty or both are the same"))
        lines.append(sum(t.count("\n") for x in (a, b) for t in x.values()))
    print(len(lines), "cases,", sum(lines), "lines to read, the longest", max(lines), "| bad:", bad); return bad


# ------------------------------------------------ the judge

def ask(work, c, good_first):
    from architect import review
    good, bad = sides(work, c); schema = review._obj({"better": {"type": "string", "enum": ["one", "two"]}, "margin": {"type": "string", "enum": ["slight", "clear", "large"]}, "knows_later": {"type": "boolean"}, "why": {"type": "string"}})
    prompt = read(os.path.join(HERE, "JUDGE_CLASS.md" if c["part"] == "experts" else "JUDGE.md")); why = None
    for _ in range(TRIES):
        d = tempfile.mkdtemp(prefix="judge-")
        try:
            put(d + "/one", good if good_first else bad); put(d + "/two", bad if good_first else good)
            a, who = review._ask(d, prompt, schema, MODEL)
            if a.get("better") in ("one", "two"): return {"id": c["id"], "good_first": good_first, "right": (a["better"] == "one") == good_first, "model": who, **{k: a[k] for k in ("margin", "knows_later", "why")}}
        except review.ReviewError as e: why = str(e)[-300:]
        finally: shutil.rmtree(d, True)
    return {"id": c["id"], "good_first": good_first, "error": why}


def judge(work):
    import guard
    guard.refuse_keys(); out = os.path.join(HERE, "judgments.jsonl"); done = set()
    if os.path.exists(out): done = {(j["id"], j["good_first"]) for j in map(json.loads, open(out)) if "right" in j}
    jobs = [(c, o) for c in load(os.path.join(HERE, "cases.json"))["cases"] for o in (True, False) if (c["id"], o) not in done]; random.Random(2).shuffle(jobs); lock, failed = threading.Lock(), []
    def one(j):
        if len(failed) >= 5: return
        r = ask(work, *j)
        with lock:
            if "error" in r: failed.append(r); print("no answer", r, flush=True)
            else: open(out, "a", encoding="utf-8").write(json.dumps(r, sort_keys=True) + "\n")
    with cf.ThreadPoolExecutor(AT_ONCE) as ex: list(ex.map(one, jobs))
    print(len(jobs), "asked,", len(failed), "without an answer")


# ------------------------------------------------ the analysis

def mean(v): return sum(v) / len(v)


def by_group(rows):
    """Each group (library, project) counts once: the mean of its cases' scores."""
    g = collections.defaultdict(list)
    for group, s in rows: g[group].append(s)
    return [mean(v) for _, v in sorted(g.items())]


def interval(v, draws=10000, seed=1, tail=.025):
    r = random.Random(seed); m = sorted(mean(r.choices(v, k=len(v))) for _ in range(draws)); return [round(m[int(draws * tail)], 3), round(m[int(draws * (1 - tail)) - 1], 3)]


def analyse(all_cases, judgments):
    two = collections.defaultdict(dict)
    for j in judgments: two[j["id"]].setdefault(j["good_first"], j)
    score = {c["id"]: mean([float(two[c["id"]][o]["right"]) for o in (True, False)]) for c in all_cases if len(two.get(c["id"], {})) == 2}
    missing = [c["id"] for c in all_cases if c["id"] not in score]; part = lambda p: [c for c in all_cases if c["part"] == p and c["id"] in score]
    def of(cs): return {"cases": len(cs), "right": round(mean([score[c["id"]] for c in cs]), 3), "undecided": sum(score[c["id"]] == .5 for c in cs)} if cs else {"cases": 0}
    out = {"missing": missing, **{p: of(part(p)) for p in ("experts", "maintainers", "planted", "neutral")}}
    M = part("maintainers"); g = by_group([(c["group"], score[c["id"]]) for c in M]); E = [score[c["id"]] for c in part("experts")]
    out["maintainers"].update(libraries=len(g), right_by_library=round(mean(g), 3), interval=interval(g)); out["experts"]["interval"] = interval(E)
    out["experts"]["by_project"] = {k: of([c for c in part("experts") if c["group"] == k]) for k in sorted({c["group"] for c in part("experts")})}
    for s in ("split", "merge"): out["maintainers"][s] = of([c for c in M if c["stratum"] == s])
    unknown = [c for c in M if not any(two[c["id"]][o]["knows_later"] for o in (True, False))]; out["maintainers"]["not_recognised"] = of(unknown)
    out["planted"]["by_kind"] = {k: of([c for c in part("planted") if c["kind"] == k]) for k in sorted({c["kind"] for c in part("planted")})}
    out["first_named"] = round(mean([float(two[i][o]["right"] == o) for i in score for o in (True, False)]), 3)
    out["undecided"] = round(mean([float(s == .5) for s in score.values()]), 3); lo, hi = BARS["neutral"]
    b = {"experts": out["experts"]["right"] >= BARS["experts"] and out["experts"]["interval"][0] > .5,
         "maintainers": out["maintainers"]["right_by_library"] >= BARS["maintainers"] and out["maintainers"]["interval"][0] > .5,
         "no taste for more or fewer files": all(out["maintainers"][s].get("right", 0) >= BARS["stratum"] for s in ("split", "merge")),
         "not from memory": len(unknown) >= 20 and out["maintainers"]["not_recognised"]["right"] >= BARS["stratum"],
         "planted defects": out["planted"]["right"] >= BARS["planted"], "neutral edits": lo <= out["neutral"]["right"] <= hi,
         "order": out["undecided"] <= BARS["undecided"], "complete": not missing}
    out.update(bars=b, calibrated=all(b.values())); return out


def analyzers_agree(all_cases, values):
    """Per measure: how often it is lower on the side the maintainers chose, among the cases where the sides differ."""
    names = sorted(next(iter(values.values()))["better"]); out = {}
    for m in names:
        def score(c): a, b = (values[c["id"]][s][m] for s in ("better", "worse")); return None if a == b else float(a < b)
        part = lambda p: [(c, score(c)) for c in all_cases if c["part"] == p and c["id"] in values]
        rows = [(c, s) for c, s in part("maintainers") if s is not None]; g = by_group([(c["group"], s) for c, s in rows]); P = part("planted")
        o = {"cases": len(rows), "same on both sides": len(part("maintainers")) - len(rows), "libraries": len(g)}
        if g: o.update(right_by_library=round(mean(g), 3), interval=interval(g, tail=.025 / len(names)), **{k: round(mean([s for c, s in rows if c["stratum"] == k] or [0]), 3) for k in ("split", "merge")})
        o["planted"] = {"worse": sum(s == 1 for _, s in P), "better": sum(s == 0 for _, s in P), "same": sum(s is None for _, s in P)}
        o["agrees with people"] = len(g) >= 20 and o["right_by_library"] >= BARS["measure"] and o["interval"][0] > .5; out[m] = o
    return out


if __name__ == "__main__":
    what = sys.argv[1]
    if what == "analyse":
        r = analyse(load(os.path.join(HERE, "cases.json"))["cases"], [json.loads(l) for l in open(os.path.join(HERE, "judgments.jsonl"))]); r["analyzers"] = analyzers_agree(load(os.path.join(HERE, "cases.json"))["cases"], load(os.path.join(HERE, "measures.json"))["values"]); dump(os.path.join(HERE, "results.json"), r); print(json.dumps(r, indent=1))
    else: sys.exit({"cases": cases, "check": lambda w: 1 if check(w) else 0, "judge": judge}[what](os.path.realpath(sys.argv[2])))
