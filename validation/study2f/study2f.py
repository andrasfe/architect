"""Study 2f: with Claude's hand on both sides, does the strict verdict agree with maintainers? See PROTOCOL.md.

  study2f.py cases              freeze the commits that may be rewritten: cases.json
  study2f.py rewrite WORK OUT   Claude rewrites both sides of each commit, and one side a second time, structure unchanged (checked): OUT/<id>/<side>/..., rewritten.jsonl
  study2f.py check WORK OUT | judge WORK OUT | analyse
"""
import collections, concurrent.futures as cf, hashlib, json, os, random, shutil, subprocess, sys, tempfile
HERE = os.path.dirname(os.path.realpath(__file__)); sys.path[:0] = [os.path.join(os.path.dirname(HERE), d) for d in ("study2", "study2b", "study2d", "study2e")]
import study2, study2b, study2d, study2e  # noqa: E402
from study2 import dump, load  # noqa: E402
PER, NULLS, LINES = 40, 10, 1200         # commits per kind; of them with a second rewriting of one side, per kind; lines of a side, at most
BARS = {"right": 0.80, "verdicts": 10, "wrong": 0.10, "share": 0.30, "null": 2, "pairs": 60}
SIDES = {"new": 0, "old": 1, "old2": 1}  # a rewriting of the maintainers' side, of the side left behind, and a second one of that
_sides = study2.sides


def p(name): return os.path.join(HERE, name)
def lines(name): return [json.loads(x) for x in open(p(name), encoding="utf-8")] if os.path.exists(p(name)) else []
def order(c): return hashlib.sha256(c["commit"].encode()).hexdigest()


def cases():
    if os.path.exists(p("cases.json")): raise SystemExit("the cases are frozen")
    touched = {r["id"] for r in study2e.lines("restyled.jsonl")}
    pool = [dict(c, id="d" + c["id"]) for c in load(study2d.p("cases.json"))["cases"] if c["part"] == "maintainers" and c["id"] not in touched]
    pool += [dict(c, id="b" + c["id"]) for c in load(study2b.p("cases.json"))["cases"] if c["part"] == "maintainers"]
    pool = sorted((c for c in pool if max(c["old_lines"], c["new_lines"]) <= LINES), key=order)
    dump(p("cases.json"), {"cases": [c for s in ("merge", "split") for c in pool if c["stratum"] == s]}); print(collections.Counter(c["stratum"] for c in pool))


def seen(work, c, side):
    """One side of a commit as the judge sees it."""
    a = _sides(work, dict(c, part="maintainers"))[SIDES[side]]
    for _ in range(5): a, b = {f: study2.plain(t) for f, t in a.items()}, a
    return a


def wanted():
    """(commit, side) in the order they are needed: both sides of a commit, and for the first NULLS of a kind the second rewriting."""
    n = collections.Counter(); out = []
    for c in load(p("cases.json"))["cases"]:
        n[c["stratum"]] += 1; out += [(c, "new"), (c, "old")] + ([(c, "old2")] if n[c["stratum"]] <= NULLS else [])
    return out


def rewrite(work, out):
    import guard
    guard.refuse_keys(); text = study2.read(study2e.p("RESTYLE.md"))
    author = ["claude", "-p", "--safe-mode", "--strict-mcp-config", "--permission-mode", "auto", "--permission-prompts", "none", "--tools", "Bash,Read,Edit,Write,Glob,Grep",
              "--no-session-persistence", "--output-format", "json", "--model", study2.MODEL]
    env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDECODE", "CLAUDE_CODE_", "ARCHITECT_RUN")) or k == "CLAUDE_CODE_OAUTH_TOKEN"}
    def one(job):
        c, side = job; a = seen(work, c, side); why = None
        for attempt in range(2):
            d = tempfile.mkdtemp(prefix="rewrite-")
            try:
                study2.put(os.path.join(d, "code"), a)
                r = subprocess.run(author, input=text + (f"\nA first try was sent back: {why}\n" if why else ""), capture_output=True, text=True, cwd=d, env=env, timeout=3600)
                b = {os.path.relpath(os.path.join(dp, f), os.path.join(d, "code")): study2.read(os.path.join(dp, f)) for dp, _, fs in os.walk(os.path.join(d, "code")) for f in fs if f.endswith(".java")}
                why = f"the author failed (exit {r.returncode})" if r.returncode else study2e.problem(a, b)
                if not why:
                    shutil.rmtree(os.path.join(out, c["id"], side), True)
                    for f, t in b.items():
                        q = os.path.join(out, c["id"], side, f); os.makedirs(os.path.dirname(q), exist_ok=True); open(q, "w", encoding="utf-8", newline="").write(t)
                    return {"id": c["id"], "side": side, "ok": True, "moved": round(study2e.moved(a, b), 3), "sha256": {f: hashlib.sha256(t.encode()).hexdigest() for f, t in sorted(b.items())}}
            except subprocess.TimeoutExpired: why = "the author did not finish in time"
            finally: shutil.rmtree(d, True)
        return {"id": c["id"], "side": side, "ok": False, "why": why}
    while True:          # in the order of `wanted`, only as many commits as are needed for PER of each kind
        done = {(r["id"], r["side"]) for r in lines("rewritten.jsonl")}; have = collections.Counter(c["stratum"] for c in chosen(all_of_them=True)); lost = failed()
        todo = collections.defaultdict(list)
        for c, side in wanted():
            if c["id"] not in lost and (c["id"], side) not in done: todo[c["id"]].append((c, side))
        jobs = []; n = collections.Counter(have)
        for c in load(p("cases.json"))["cases"]:
            if c["id"] in todo and n[c["stratum"]] < PER: n[c["stratum"]] += 1; jobs += todo[c["id"]]
        if not jobs: break
        with cf.ThreadPoolExecutor(8) as ex:
            for r in ex.map(one, jobs):
                open(p("rewritten.jsonl"), "a", encoding="utf-8").write(json.dumps(r, sort_keys=True) + "\n"); print(r["id"], r["side"], r.get("ok"), r.get("why", "")[:160], flush=True)


def failed(): return {r["id"] for r in lines("rewritten.jsonl") if not r["ok"] and r["side"] != "old2"}


def chosen(all_of_them=False):
    """The commits both of whose sides were rewritten, in the order of cases.json: per kind the first PER."""
    ok = collections.defaultdict(set)
    for r in lines("rewritten.jsonl"):
        if r["ok"]: ok[r["id"]].add(r["side"])
    n = collections.Counter(); out = []
    for c in load(p("cases.json"))["cases"]:
        if {"new", "old"} <= ok[c["id"]] and (all_of_them or n[c["stratum"]] < PER): n[c["stratum"]] += 1; out.append(dict(c, null="old2" in ok[c["id"]]))
    return out


def pairs():
    """equal: both sides rewritten by Claude (right: the judge names the maintainers' structure). null: two rewritings of the same side (no verdict is right)."""
    cs = chosen()
    return [dict(c, id=c["id"] + "-equal", of=c["id"], arm="equal") for c in cs] + [dict(c, id=c["id"] + "-null", of=c["id"], arm="null") for c in cs if c["null"]]


def on_disk(out, c, side):
    sha = next(r["sha256"] for r in lines("rewritten.jsonl") if r["id"] == c["of"] and r["side"] == side and r["ok"])
    b = {f: study2.read(os.path.join(out, c["of"], side, f)) for f in sha}
    if {f: hashlib.sha256(t.encode()).hexdigest() for f, t in b.items()} != sha: raise SystemExit(f"{c['of']} {side}: the rewriting on disk is not the one on record")
    return b


def sides(work, out, c): return (on_disk(out, c, "new"), on_disk(out, c, "old")) if c["arm"] == "equal" else (on_disk(out, c, "old"), on_disk(out, c, "old2"))


def check(work, out):
    bad = []
    for c in pairs():
        a, b = sides(work, out, c); base = dict(c, id=c["of"])
        for side, files in (("new", a), ("old", b)) if c["arm"] == "equal" else (("old", a), ("old2", b)):
            why = study2e.problem(seen(work, base, side), files)
            if why: bad.append((c["id"], side, why))
        if a == b: bad.append((c["id"], "both sides are the same"))
    print(len(pairs()), "pairs", collections.Counter((c["arm"], c["stratum"]) for c in pairs()), "| bad:", bad); return 1 if bad else 0


def judge(work, out):
    import guard
    guard.refuse_keys(); done = {(j["id"], j["good_first"]) for j in lines("judgments.jsonl")}
    study2.sides = lambda w, c: sides(w, out, c)
    jobs = [(c, o) for c in pairs() for o in (True, False) if (c["id"], o) not in done]; random.Random(6).shuffle(jobs)
    study2b.p = p; study2b.run(jobs, lambda j: study2.ask(work, *j), "judgments.jsonl")


def analyse(ps, judgments):
    two = collections.defaultdict(dict)
    for j in judgments: two[j["id"]].setdefault(j["good_first"], j)
    v = {i: study2d.verdict(x[True], x[False]) for i, x in two.items() if len(x) == 2}; missing = [c["id"] for c in ps if c["id"] not in v]
    def of(cs): n = collections.Counter(v[c["id"]] for c in cs if c["id"] in v); d = n["right"] + n["wrong"]; return {"pairs": len(cs), "verdicts": d, "right": n["right"], "wrong": n["wrong"], "right of verdicts": round(n["right"] / d, 3) if d else None}
    E = [c for c in ps if c["arm"] == "equal"]; S = {s: of([c for c in E if c["stratum"] == s]) for s in ("split", "merge")}; A = of(E); N = of([c for c in ps if c["arm"] == "null"])
    head = round(sum(S[s]["right of verdicts"] for s in S) / 2, 3) if all(S[s]["verdicts"] for s in S) else None
    out = {"missing": missing, "equal": dict(A, headline=head, **S), "null": N}
    b = {"right when sure": head is not None and head >= BARS["right"] and A["verdicts"] >= BARS["verdicts"],
         "rarely wrong": bool(E) and A["wrong"] / len(E) <= BARS["wrong"], "sure often enough": bool(E) and A["verdicts"] / len(E) >= BARS["share"],
         "no verdict between two rewritings of the same code": N["pairs"] >= 10 and N["verdicts"] <= BARS["null"], "enough": len(E) >= BARS["pairs"], "complete": not missing}
    return dict(out, bars=b, agrees=all(b.values()))


if __name__ == "__main__":
    what = sys.argv[1]
    if what == "analyse": r = analyse(pairs(), lines("judgments.jsonl")); dump(p("results.json"), r); print(json.dumps(r, indent=1))
    elif what == "cases": cases()
    else: sys.exit({"rewrite": rewrite, "check": check, "judge": judge}[what](os.path.realpath(sys.argv[2]), os.path.realpath(sys.argv[3])))
