"""Study 2b: the same judge and the same question as in study 2, on libraries it does not remember. See PROTOCOL.md.

  study2b.py pool WORK      every eligible commit of the libraries in WORK/repos, one per library and stratum: WORK/pool.json
  study2b.py recall WORK    ask, without any code, which classes of each of these libraries the model remembers: recall.jsonl
  study2b.py cases WORK     freeze the cases: cases.json
  study2b.py check WORK | judge WORK | analyse
"""
import collections, concurrent.futures as cf, hashlib, json, os, random, shutil, sys, tempfile, threading
HERE = os.path.dirname(os.path.realpath(__file__)); sys.path.insert(0, os.path.join(os.path.dirname(HERE), "study2"))
import mine, study2  # noqa: E402
from study2 import by_group, dump, interval, load, mean  # noqa: E402
MOST, KNOWN, LEAST = 60, 2, 30           # cases per stratum at most; remembered classes that make a library known; libraries per stratum at least
BARS = {"all": 0.70, "stratum": 0.60, "neutral": (0.25, 0.75), "undecided": 0.25}
PACKAGES = (("org.apache.commons.", "org.tabular.commons."), ("com.eclipsesource.", "com.northfield."))


def p(name): return os.path.join(HERE, name)
def lines(name): return [json.loads(x) for x in open(p(name), encoding="utf-8")] if os.path.exists(p(name)) else []
def order(x): return hashlib.sha256(x.encode()).hexdigest()


def pool(work):
    def one(r):
        try: return mine.cases(os.path.join(work, "repos", r))
        except Exception as e: return r[:-4], [], {"cannot be read": repr(e)[:150]}
    with cf.ThreadPoolExecutor(8) as ex: res = list(ex.map(one, sorted(x for x in os.listdir(os.path.join(work, "repos")) if x.endswith(".git"))))
    out = []
    for lib, k, _ in res:
        for s in ("split", "merge"): out += [dict(c, names=sorted(x[:-5] for x in mine.names(os.path.join(work, "repos", lib + ".git"), "HEAD") | {os.path.basename(f) for f in c["old"] + c["new"]})) for c in k if c["stratum"] == s][:1]
    total = collections.Counter()
    for *_, w in res: total.update({k: v for k, v in w.items() if isinstance(v, int)})
    dump(os.path.join(work, "pool.json"), {"libraries": len(res), "left_out": total, "pool": out}); print(len(res), "libraries,", collections.Counter(c["stratum"] for c in out), dict(total))


def run(jobs, fn, out, at_once=8):
    lock, failed = threading.Lock(), []
    def one(j):
        if len(failed) >= 5: return
        r = fn(j)
        with lock:
            if "error" in r: failed.append(r); print("no answer", r, flush=True)
            else: open(p(out), "a", encoding="utf-8").write(json.dumps(r, sort_keys=True) + "\n")
    with cf.ThreadPoolExecutor(at_once) as ex: list(ex.map(one, jobs))
    print(len(jobs), "asked,", len(failed), "without an answer")


def recall(work):
    import guard
    from architect import review
    guard.refuse_keys(); have = {r["library"] for r in lines("recall.jsonl")}; schema = review._obj({"classes": {"type": "array", "items": {"type": "string"}}}); text = study2.read(p("RECALL.md"))
    def ask(lib):
        why = None
        for _ in range(study2.TRIES):
            d = tempfile.mkdtemp(prefix="recall-")
            try: a, who = review._ask(d, text.replace("{name}", lib.replace("~", "/")), schema, study2.MODEL); return {"library": lib, "classes": a["classes"][:10], "model": who}
            except (review.ReviewError, KeyError) as e: why = str(e)[-300:]
            finally: shutil.rmtree(d, True)
        return {"library": lib, "error": why}
    run(sorted({c["library"] for c in load(os.path.join(work, "pool.json"))["pool"]} - have), ask, "recall.jsonl")


def remembered(c, said): return sorted({x.split(".")[-1].split("$")[0] for x in said} & set(c["names"]))


def cases(work):
    if os.path.exists(p("cases.json")): raise SystemExit("the cases are frozen")
    said = {r["library"]: r["classes"] for r in lines("recall.jsonl")}; pool = load(os.path.join(work, "pool.json"))["pool"]
    # known: the model names KNOWN or more classes, or one that the commit adds or deletes
    def known(c):
        r = remembered(c, said[c["library"]]); moved = {os.path.basename(f)[:-5] for f in set(c["old"]) ^ set(c["new"])}; return len(r) >= KNOWN or bool(moved & set(r))
    knows = {c["library"] for c in pool if known(c)}; free = sorted((c for c in pool if c["library"] not in knows), key=lambda c: order(c["commit"]))
    by = {s: [c for c in free if c["stratum"] == s] for s in ("merge", "split")}; n = min(MOST, *(len(v) for v in by.values()))
    out = [dict({k: v for k, v in c.items() if k != "names"}, id=f"{s[0].upper()}{i + 1:02d}", part="maintainers", group=c["library"]) for s in by for i, c in enumerate(by[s][:n])]
    import validate
    out += [{"id": f"N{i + 1:02d}", "part": "neutral", "group": g, "kind": k} for i, (g, k) in enumerate((g, k) for g in sorted(validate.DESIGNS) for k in ("indent", "package"))]
    W = load(os.path.join(work, "pool.json")); dump(p("cases.json"), {"known": sorted(knows), "libraries": W["libraries"], "left_out": W["left_out"], "cases": out}); print(collections.Counter((c["part"], c.get("stratum")) for c in out), "| known and left out:", len(knows), "of", len(said))


def neutral(c):
    """A finished design, and the same with two spaces of indent for four, or under another package name."""
    import validate
    src = os.path.join(study2.REPO, validate.DESIGNS[c["group"]]); a = {os.path.relpath(os.path.join(d, f), src): study2.read(os.path.join(d, f)) for d, _, fs in os.walk(src) for f in fs if f.endswith(".java")}
    if c["kind"] == "indent":
        def half(l): k = len(l) - len(l.lstrip(" ")); return " " * (k // 2 if k % 4 == 0 else k // 4 * 2 + k % 4) + l[k:]
        return a, {f: "\n".join(map(half, t.split("\n"))) for f, t in a.items()}
    def other(t, sep="."):
        for x, y in PACKAGES: t = t.replace(x.replace(".", sep), y.replace(".", sep))
        return t
    return a, {other(f, "/"): other(t) for f, t in a.items()}


_sides = study2.sides
def sides(work, c): return neutral(c) if c["part"] == "neutral" else _sides(work, c)


def check(work):
    bad, n = [], 0
    for c in load(p("cases.json"))["cases"]:
        try: a, b = ({f: study2.plain(t) for f, t in x.items()} for x in sides(work, c)); n += 1
        except Exception as e: bad.append((c["id"], repr(e)[:200])); continue
        if not a or not b or a == b: bad.append((c["id"], "a side is empty or both are the same"))
    print(n, "cases | bad:", bad); return 1 if bad else 0


def judge(work):
    import guard
    guard.refuse_keys(); study2.sides = sides; done = {(j["id"], j["good_first"]) for j in lines("judgments.jsonl")}
    jobs = [(c, o) for c in load(p("cases.json"))["cases"] for o in (True, False) if (c["id"], o) not in done]; random.Random(3).shuffle(jobs)
    run(jobs, lambda j: study2.ask(work, *j), "judgments.jsonl")


def analyse(all_cases, judgments):
    two = collections.defaultdict(dict)
    for j in judgments: two[j["id"]].setdefault(j["good_first"], j)
    score = {i: mean([float(v[o]["right"]) for o in (True, False)]) for i, v in two.items() if len(v) == 2}; missing = [c["id"] for c in all_cases if c["id"] not in score]
    def of(cs): g = by_group([(c["group"], score[c["id"]]) for c in cs]); return {"cases": len(cs), "libraries": len(g), "right_by_library": round(mean(g), 3), "interval": interval(g), "undecided": sum(score[c["id"]] == .5 for c in cs)}
    M = [c for c in all_cases if c["part"] == "maintainers" and c["id"] in score]; S = {s: of([c for c in M if c["stratum"] == s]) for s in ("split", "merge")}; N = [score[c["id"]] for c in all_cases if c["part"] == "neutral" and c["id"] in score]; lo, hi = BARS["neutral"]
    out = {"missing": missing, "all": of(M), **S, "neutral": {"cases": len(N), "original preferred": round(mean(N), 3)}, "undecided": round(mean([float(score[c["id"]] == .5) for c in M]), 3)}
    b = {"maintainers": out["all"]["right_by_library"] >= BARS["all"] and out["all"]["interval"][0] > .5, **{s: S[s]["right_by_library"] >= BARS["stratum"] and S[s]["interval"][0] > .5 for s in S},
         "neutral edits": lo <= out["neutral"]["original preferred"] <= hi, "order": out["undecided"] <= BARS["undecided"], "complete": not missing, "enough libraries": min(S[s]["libraries"] for s in S) >= LEAST}
    return dict(out, bars=b, calibrated=all(b.values()))


if __name__ == "__main__":
    what = sys.argv[1]
    if what == "analyse": r = analyse(load(p("cases.json"))["cases"], lines("judgments.jsonl")); dump(p("results.json"), r); print(json.dumps(r, indent=1))
    else: sys.exit({"pool": pool, "recall": recall, "cases": cases, "check": check, "judge": judge}[what](os.path.realpath(sys.argv[2])))
