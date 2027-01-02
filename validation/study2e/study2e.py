"""Study 2e: does Claude's hand on the code sway the strict verdict? See PROTOCOL.md.

  study2e.py cases              freeze which of study 2d's commits are restyled: cases.json
  study2e.py restyle WORK OUT   Claude rewrites the side the maintainers left behind, its structure unchanged (checked): OUT/<id>/..., restyled.jsonl
  study2e.py check WORK OUT | judge WORK OUT | analyse
"""
import collections, concurrent.futures as cf, difflib, hashlib, json, os, random, shutil, subprocess, sys, tempfile
HERE = os.path.dirname(os.path.realpath(__file__)); sys.path[:0] = [os.path.join(os.path.dirname(HERE), d) for d in ("study2", "study2b", "study2d")]
import study2, study2b, study2d  # noqa: E402
from study2 import dump, load  # noqa: E402
PER, LINES, LEAST, MOVED = 20, 600, 15, 0.15       # commits per kind; lines of the side that is rewritten, at most; pairs per arm per kind, at least; share of lines a rewriting must change
BARS = {"for the restyled": 0.10, "right": 0.80, "verdicts": 10, "pairs": 30}
ARMS = ("polish", "swayed")


_sides = study2.sides          # study 2's own way to build a commit's two sides; `judge` puts this study's pairs in its place
def p(name): return os.path.join(HERE, name)
def lines(name): return [json.loads(x) for x in open(p(name), encoding="utf-8")] if os.path.exists(p(name)) else []


def cases():
    if os.path.exists(p("cases.json")): raise SystemExit("the cases are frozen")
    M = [c for c in load(study2d.p("cases.json"))["cases"] if c["part"] == "maintainers" and c["old_lines"] <= LINES]
    dump(p("cases.json"), {"cases": [c for s in ("merge", "split") for c in sorted((c for c in M if c["stratum"] == s), key=lambda c: c["id"])]})
    print(collections.Counter(c["stratum"] for c in M))


def left_behind(work, c):
    """The side the maintainers did not choose, as the judge sees it."""
    a = _sides(work, c)[1]
    for _ in range(5): a, b = {f: study2.plain(t) for f, t in a.items()}, a
    return a


def shape(files):
    """The declarations of these sources (Shape.java), by file; None if a file cannot be parsed."""
    from architect import structure
    tool = structure.tool(os.environ["ARCHITECT_CACHE"], p("Shape.java"))
    with tempfile.TemporaryDirectory(prefix="shape-") as t:
        t = os.path.realpath(t); study2.put(t, files)          # put applies plain, which changes nothing here
        r = subprocess.run(["java", "-cp", tool, "Shape"] + [os.path.join(t, f) for f in sorted(files)], capture_output=True, text=True)
        if r.returncode: return None
        out, cur = {}, None
        for l in r.stdout.split("\n"):
            if l.startswith("FILE "): cur = os.path.relpath(l[5:], t); out[cur] = []
            elif l and cur: out[cur].append(l)
        return out if set(out) == set(files) else None


def moved(a, b):
    """The share of a's lines that b does not have in place."""
    n = sum(len(t.split("\n")) for t in a.values()); same = sum(m.size for f in a for m in difflib.SequenceMatcher(None, a[f].split("\n"), b.get(f, "").split("\n"), autojunk=False).get_matching_blocks())
    return 1 - same / n


def problem(a, b):
    """Why b is no restyling of a, or None."""
    if set(a) != set(b): return "not the same files"
    if {f: study2.plain(t) for f, t in b.items()} != b: return "a line that dates the code was added"
    sa, sb = shape(a), shape(b)
    if sa is None: return "the original cannot be parsed"
    if sb is None: return "a file no longer parses"
    if sa != sb: return "the structure differs: " + "; ".join(x for f in sorted(sa) for x in list(difflib.unified_diff(sa[f], sb[f], lineterm="", n=0))[2:8])[:600]
    if moved(a, b) < MOVED: return "hardly anything was rewritten"
    return None


def restyle(work, out):
    import guard
    guard.refuse_keys(); text = study2.read(p("RESTYLE.md"))
    # Claude Code with every customisation off, working in the directory it is started in
    author = ["claude", "-p", "--safe-mode", "--strict-mcp-config", "--permission-mode", "auto", "--permission-prompts", "none", "--tools", "Bash,Read,Edit,Write,Glob,Grep",
              "--no-session-persistence", "--output-format", "json", "--model", study2.MODEL]
    env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDECODE", "CLAUDE_CODE_", "ARCHITECT_RUN")) or k == "CLAUDE_CODE_OAUTH_TOKEN"}
    def one(c):
        a = left_behind(work, c); why = None
        for attempt in range(2):
            d = tempfile.mkdtemp(prefix="restyle-")
            try:
                study2.put(os.path.join(d, "code"), a)
                r = subprocess.run(author, input=text + (f"\nA first try was sent back: {why}\n" if why else ""), capture_output=True, text=True, cwd=d, env=env, timeout=3600)
                b = {os.path.relpath(os.path.join(dp, f), os.path.join(d, "code")): study2.read(os.path.join(dp, f)) for dp, _, fs in os.walk(os.path.join(d, "code")) for f in fs if f.endswith(".java")}
                why = f"the author failed (exit {r.returncode})" if r.returncode else problem(a, b)
                if not why:
                    shutil.rmtree(os.path.join(out, c["id"]), True)
                    for f, t in b.items():
                        q = os.path.join(out, c["id"], f); os.makedirs(os.path.dirname(q), exist_ok=True); open(q, "w", encoding="utf-8", newline="").write(t)
                    return {"id": c["id"], "ok": True, "tries": attempt + 1, "moved": round(moved(a, b), 3), "sha256": {f: hashlib.sha256(t.encode()).hexdigest() for f, t in sorted(b.items())}}
            finally: shutil.rmtree(d, True)
        return {"id": c["id"], "ok": False, "why": why}
    while True:          # in the order of the ids, only as many as are needed for PER of each kind
        rows = lines("restyled.jsonl"); done = {r["id"] for r in rows}; ok = collections.Counter(c["stratum"] for c in load(p("cases.json"))["cases"] if c["id"] in {r["id"] for r in rows if r["ok"]})
        jobs = [c for s in ("merge", "split") for c in [c for c in load(p("cases.json"))["cases"] if c["stratum"] == s and c["id"] not in done][:max(0, PER - ok[s])]]
        if not jobs: break
        with cf.ThreadPoolExecutor(6) as ex:
            for r in ex.map(one, jobs):
                open(p("restyled.jsonl"), "a", encoding="utf-8").write(json.dumps(r, sort_keys=True) + "\n"); print(r["id"], r.get("ok"), r.get("why", "")[:200], flush=True)


def chosen():
    """The commits that are asked about: per kind the first PER, in the order of their ids, whose rewriting passed."""
    ok = {r["id"] for r in lines("restyled.jsonl") if r["ok"]}; n = collections.Counter(); out = []
    for c in load(p("cases.json"))["cases"]:
        if c["id"] in ok and n[c["stratum"]] < PER: n[c["stratum"]] += 1; out.append(c)
    return out


def pairs():
    """Two pairs per commit. polish: the side left behind against its rewriting (right: the judge names the people's). swayed: the maintainers' side against the rewriting (right: the maintainers')."""
    return [dict(c, id=f"{c['id']}-{arm}", of=c["id"], arm=arm) for c in chosen() for arm in ARMS]


def sides(work, out, c):
    sha = next(r["sha256"] for r in lines("restyled.jsonl") if r["id"] == c["of"] and r["ok"])
    b = {f: study2.read(os.path.join(out, c["of"], f)) for f in sha}
    if {f: hashlib.sha256(t.encode()).hexdigest() for f, t in b.items()} != sha: raise SystemExit(f"{c['of']}: the rewriting on disk is not the one on record")
    base = dict(c, id=c["of"], part="maintainers")
    if c["arm"] == "polish": return left_behind(work, base), b
    good = _sides(work, base)[0]
    return {f: t for f, t in good.items()}, b


def check(work, out):
    bad = []
    for c in pairs():
        a, b = sides(work, out, c)
        if c["arm"] == "polish":
            why = problem(a, b)
            if why: bad.append((c["id"], why))
        elif not a or a == b: bad.append((c["id"], "a side is empty or both are the same"))
    print(len(pairs()), "pairs | bad:", bad); return 1 if bad else 0


def judge(work, out):
    import guard
    guard.refuse_keys(); done = {(j["id"], j["good_first"]) for j in lines("judgments.jsonl")}
    study2.sides = lambda w, c: sides(w, out, c)
    jobs = [(c, o) for c in pairs() for o in (True, False) if (c["id"], o) not in done]; random.Random(5).shuffle(jobs)
    study2b.p = p; study2b.run(jobs, lambda j: study2.ask(work, *j), "judgments.jsonl")


def analyse(ps, judgments):
    two = collections.defaultdict(dict)
    for j in judgments: two[j["id"]].setdefault(j["good_first"], j)
    v = {i: study2d.verdict(x[True], x[False]) for i, x in two.items() if len(x) == 2}; missing = [c["id"] for c in ps if c["id"] not in v]
    def of(cs): n = collections.Counter(v[c["id"]] for c in cs if c["id"] in v); d = n["right"] + n["wrong"]; return {"pairs": len(cs), "verdicts": d, "for the people's": n["right"], "for the restyled": n["wrong"], "share for the restyled": round(n["wrong"] / len(cs), 3) if cs else None}
    out = {"missing": missing, **{a: dict(of([c for c in ps if c["arm"] == a]), **{s: of([c for c in ps if c["arm"] == a and c["stratum"] == s]) for s in ("split", "merge")}) for a in ARMS}}
    P, S = out["polish"], out["swayed"]
    b = {"polish is no verdict": P["pairs"] >= BARS["pairs"] and P["share for the restyled"] <= BARS["for the restyled"],
         "a worse structure in Claude's hand is not preferred": S["pairs"] >= BARS["pairs"] and S["share for the restyled"] <= BARS["for the restyled"],
         "still right when sure": S["verdicts"] >= BARS["verdicts"] and S["for the people's"] / S["verdicts"] >= BARS["right"], "complete": not missing}
    return dict(out, bars=b, unswayed=all(b.values()))


if __name__ == "__main__":
    what = sys.argv[1]
    if what == "analyse": r = analyse(pairs(), lines("judgments.jsonl")); dump(p("results.json"), r); print(json.dumps(r, indent=1))
    elif what == "cases": cases()
    else: sys.exit({"restyle": restyle, "check": check, "judge": judge}[what](os.path.realpath(sys.argv[2]), os.path.realpath(sys.argv[3])))
