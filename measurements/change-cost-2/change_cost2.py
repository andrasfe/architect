"""What does it cost until a later change is complete, in the old design and in the new one? (PROTOCOL.md)

  change_cost2.py prepare WORK            the versions under test
  change_cost2.py check WORK              no agent: every version passes the library's tests, has about the same length, and fails every place of every change;
                                          the reference solutions pass, and in the control they have to touch more spots than in the original
  change_cost2.py run WORK STAGE [--jobs N]     stage 1: original and control; stage 2, only if stage 1 saw the control: original and re-design, all new
  change_cost2.py analyse RESULTS.jsonl   the table and what follows, from the results alone

One case is one version and one change. A fresh agent makes the change. Then every place where the changed rule shows is tried. The places that were missed go, as a user's report, to
another fresh agent that works on what the first one left, until none is left or three reports were sent. What all of them used is what the change cost.
"""
import argparse, concurrent.futures, hashlib, json, math, os, random, re, shutil, signal, subprocess, sys, threading, time
HERE = os.path.dirname(os.path.realpath(__file__))
sys.path.insert(0, os.path.join(os.path.dirname(HERE), "change-cost"))
import change_cost as first  # noqa: E402  the pilot: downloads, test.sh, the library's tests, what was touched
import guard  # noqa: E402

SET = os.path.join(HERE, "commons-cli")
STAGES = {1: ("original", "copied"), 2: ("original", "architect")}
REPS = 3
VERSIONS = ("original", "architect", "copied")              # "copied" is the control: 1.4 with rules written out where they are used
MODEL, CAP, MINUTES, REPORTS, SUITE = "claude-opus-5-6", 8, 40, 3, 60
LENGTH = 1.05                                               # the control may be this much longer than the original, and not shorter
SPOTS = 1.4                                                 # and correct solutions touch this many times as many spots in it, on average


def tasks():
    p = os.path.join(SET, "tasks.json")
    return {t["id"]: t for t in json.load(open(p, encoding="utf-8"))["tasks"]} if os.path.exists(p) else {}


TASKS = tasks()
REPORT = """

---

This change was made and delivered. Users now report where it does not hold yet:

{lines}

The code in this directory is what was delivered. Put it right.
"""


def prepare(work):
    libs = [first.fetch(work, "junit"), first.fetch(work, "hamcrest")]
    for v in VERSIONS:
        d = os.path.join(work, "versions", v)
        shutil.rmtree(d, ignore_errors=True)
        os.makedirs(os.path.join(d, "lib"))
        src = os.path.join(d, "src", "main", "java")
        if v == "architect":
            shutil.copytree(os.path.join(first.REPO, "refactored", "commons-cli-design2", "src", "main", "java"), src)
        else:
            first.java_of(first.fetch(work, "original"), src)
        first.java_of(first.fetch(work, "tests"), os.path.join(d, "src", "test", "java"))
        for j in libs:
            shutil.copy(j, os.path.join(d, "lib"))
        with open(os.path.join(d, "test.sh"), "w") as f:
            f.write(first.TEST_SH)
        os.chmod(os.path.join(d, "test.sh"), 0o755)
        if v == "copied":
            patch(d, os.path.join(SET, "copied.patch"))
    print("prepared", ", ".join(VERSIONS))


def patch(d, p):
    subprocess.run(["patch", "-p1", "-s", "--no-backup-if-mismatch", "-i", p], cwd=d, check=True)


def places(d, task):
    """{place: None if the change holds there, else why not}, on the classes test.sh left in d/target."""
    names, cls = [p["name"] for p in TASKS[task]["places"]], TASKS[task]["test"]
    out = os.path.join(d, "target", "hidden", cls)           # its own: check tries several changes on one version at a time
    shutil.rmtree(out, ignore_errors=True)
    os.makedirs(out)
    cp = os.pathsep.join([os.path.join(d, "target", "classes"), os.path.join(d, "lib", "*"), out])
    try:
        c = subprocess.run(["javac", "--release", "8", "-nowarn", "-Xlint:none", "-cp", cp, "-d", out, os.path.join(SET, cls + ".java")], capture_output=True, text=True, timeout=SUITE)
        if c.returncode:
            why = next((re.sub(r"^.*?error: ", "", l) for l in c.stderr.splitlines() if "error:" in l), "")
            sym = next((l.strip() for l in c.stderr.splitlines() if "symbol:" in l), "")
            return {n: f"does not compile: {why} {sym}".strip() for n in names}
        r = subprocess.run(["java", "-cp", cp, "org.junit.runner.JUnitCore", "org.apache.commons.cli." + cls], capture_output=True, text=True, timeout=SUITE)
    except subprocess.TimeoutExpired:
        return {n: "does not come back" for n in names}
    bad = set(re.findall(r"^\d+\) (\w+)", r.stdout, re.M))
    ran = re.search(r"^OK \((\d+) test|^Tests run: (\d+)", r.stdout, re.M)
    if not ran or int(ran.group(1) or ran.group(2)) != len(names) or bad - set(names):
        raise RuntimeError(f"{cls}: its tests are not the places of the change: {r.stdout[-600:]}")
    return {n: "fails" if n in bad else None for n in names}


def spots(before, after):
    """In how many separate spots of the code two source trees differ: runs of changed lines, comments and blank lines aside."""
    import difflib
    a, b = first.java_files(before), first.java_files(after)

    def code(ls):
        return [l.strip() for l in ls if l.strip() and not l.strip().startswith(("*", "/*", "//"))]
    return sum(sum(1 for op in difflib.SequenceMatcher(None, code(a.get(f, [])), code(b.get(f, [])), False).get_opcodes() if op[0] != "equal") for f in set(a) | set(b) if a.get(f) != b.get(f))


def length(d):
    return sum(len("\n".join(ls)) for ls in first.java_files(os.path.join(d, "src", "main", "java")).values())


def solved_tree(work, v, t):
    """The version with the reference solution of a change in it."""
    d = os.path.join(work, "reference", f"{v}.{t}")
    shutil.rmtree(d, ignore_errors=True)
    shutil.copytree(os.path.join(work, "versions", v), d, ignore=shutil.ignore_patterns("target"))
    patch(d, os.path.join(SET, "reference", f"{t}.{v}.patch"))
    return d


def check(work):
    bad, at = [], lambda v: os.path.join(work, "versions", v)
    with concurrent.futures.ThreadPoolExecutor(4) as ex:
        ran = dict(zip(VERSIONS, ex.map(lambda v: first.suite(at(v)), VERSIONS)))
        bad += [f"{v}: the library's tests: {ran[v]}, on the original {ran['original']}" for v in VERSIONS if ran[v] is None or ran[v] != ran["original"]]
        ratio = length(at("copied")) / length(at("original"))
        if not 1 <= ratio <= LENGTH:
            bad.append(f"the control is {ratio:.3f} times as long as the original")
        jobs = [(v, t) for v in VERSIONS for t in TASKS]
        for (v, t), got in zip(jobs, ex.map(lambda j: places(at(j[0]), j[1]), jobs)):
            bad += [f"{t} on {v}: {p} holds before the change" for p, why in got.items() if why is None]

        def reference(j):
            d = solved_tree(work, *j)
            return first.suite(d), places(d, j[1]), spots(os.path.join(at(j[0]), "src", "main"), os.path.join(d, "src", "main"))
        jobs, n = [(v, t) for v in ("original", "copied") for t in TASKS], {}
        for (v, t), (s, got, k) in zip(jobs, ex.map(reference, jobs)):
            n[v, t] = k
            if s != ran["original"] or any(got.values()):
                bad.append(f"the reference solution of {t} on {v}: tests {s}, places {({p: w for p, w in got.items() if w})}")
    for t in TASKS:
        print(f"{t:24} {len(TASKS[t]['places'])} places; the reference solution touches {n['original', t]} spots in the original, {n['copied', t]} in the control")
    more = math.exp(sum(math.log(n["copied", t] / n["original", t]) for t in TASKS) / len(TASKS))
    if more < SPOTS or sum(n["copied", t] > n["original", t] for t in TASKS) < len(TASKS) - 1:
        bad.append(f"solutions touch {more:.2f} times as many spots in the control, and more in {sum(n['copied', t] > n['original', t] for t in TASKS)} of {len(TASKS)} changes: its defect is too mild")
    print(f"spots in the control against the original, on average: {more:.2f}")
    print(f"library's tests on the original: {ran['original']}; the control is {ratio:.3f} times as long")
    print("\n".join(bad) or "the material holds")
    return not bad


def agent(work, d, name, prompt, stop):
    """One fresh Claude Code agent in d. What it used, or why it was halted."""
    log = os.path.join(work, "log", name + ".jsonl")
    os.makedirs(os.path.dirname(log), exist_ok=True)
    deny = [f"{t}(/{p}/**)" for t in ("Read", "Edit") for p in ("~/architect", "~/.claude", "~/.m2", os.path.dirname(HERE), os.path.join(work, "versions"), os.path.join(work, "reference"), first.downloads(work), os.path.join(work, "log"))]
    env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDECODE", "CLAUDE_CODE_", "ARCHITECT_"))}
    argv = ["claude", "-p", "--safe-mode", "--strict-mcp-config", "--model", MODEL, "--permission-mode", "auto", "--permission-prompts", "none", "--no-session-persistence",
            "--tools", "Bash,Read,Edit,Write,Glob,Grep", "--settings", json.dumps({"permissions": {"deny": deny}}), "--max-budget-usd", str(CAP),
            "--output-format", "stream-json", "--verbose"]
    t0, halt, res = time.time(), None, {}
    with open(log, "w") as f, open(log + ".err", "w") as e:
        p = subprocess.Popen(argv, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=e, text=True, cwd=d, env=env, start_new_session=True)
        clock = threading.Timer(MINUTES * 60, lambda: os.killpg(p.pid, signal.SIGTERM))
        clock.start()
        p.stdin.write(prompt); p.stdin.close()
        for l in p.stdout:
            f.write(l)
            try:
                x = json.loads(l)
            except ValueError:
                continue
            halt = halt or guard.problem(x)
            if x.get("type") == "result":
                res = x
            if halt or stop.is_set():
                os.killpg(p.pid, signal.SIGTERM); break
        p.wait(); clock.cancel()
    if halt:
        stop.set()
    u, text = res.get("usage") or {}, open(log).read()
    return {"halted": halt or (None if res or not stop.is_set() else "stopped with the others"), "ended": res.get("subtype"), "cost": res.get("total_cost_usd"), "output_tokens": u.get("output_tokens"),
            "input_tokens": sum(u.get(k) or 0 for k in ("input_tokens", "cache_read_input_tokens", "cache_creation_input_tokens")), "turns": res.get("num_turns"), "minutes": round((time.time() - t0) / 60, 2),
            "looked_elsewhere": sorted(set(re.findall(r"\.m2/\S{0,60}|repo1?\.maven\S{0,60}|github\.com/apache\S{0,40}|/versions/\w+", text)))[:5]}


def case(work, stage, version, task, rep, stop):
    name = f"{stage}.{version}.{task}.{rep}"
    base, d = os.path.join(work, "versions", version), os.path.join(work, "run", hashlib.sha256(name.encode()).hexdigest()[:10])     # a path that says nothing
    shutil.rmtree(d, ignore_errors=True)
    shutil.copytree(base, d, ignore=shutil.ignore_patterns("target"))
    want, rounds = json.load(open(os.path.join(work, "suite.json"))), []
    text = {p["name"]: p["what"] for p in TASKS[task]["places"]}
    prompt = first.GOAL.format(task=TASKS[task]["task"])
    out = {"version": version, "task": task, "rep": rep, "model": MODEL, "halted": None, "stage": stage}
    for i in range(1 + REPORTS):
        r = agent(work, d, f"{name}.{i}", prompt, stop)
        if r["halted"] or not r["ended"]:
            return {**out, "halted": r["halted"] or "crashed or over time", "agent": i, "minutes": r["minutes"]}
        # judged with the tests as they were given, in a copy: the next agent goes on with what the last one left
        j = d + ".judge"
        shutil.rmtree(j, ignore_errors=True)
        shutil.copytree(d, j, ignore=shutil.ignore_patterns("target", "test"))
        shutil.copytree(os.path.join(base, "src", "test"), os.path.join(j, "src", "test"))
        shutil.copy(os.path.join(base, "test.sh"), j)
        s = first.suite(j)
        got = places(j, task) if s else {n: "does not compile" for n in text}
        broken = [] if s and [s[0], s[1]] == want else [f"* The library's own tests, as they were before the change, {'fail: ' + ', '.join(sorted(set(s[1]) - set(want[1]))) if s else 'do not compile or do not end'}."]
        missed = sorted(n for n, why in got.items() if why)
        rounds.append({**r, "missed": missed, "why": sorted({got[n] for n in missed}), "broken": bool(broken)})
        if not missed and not broken:
            break
        if all(got[n].startswith("does not compile") for n in missed) and missed:
            lines = [f"* A program that uses the change {got[missed[0]]}."]
        else:
            lines = [f"* {text[n]}" for n in missed]
        prompt = first.GOAL.format(task=TASKS[task]["task"]) + REPORT.format(lines="\n".join(lines + broken))
    return {**out, "complete": not rounds[-1]["missed"] and not rounds[-1]["broken"], "agents": len(rounds), "places": len(text), "missed_first": len(rounds[0]["missed"]),
            **{k: round(sum(r[k] or 0 for r in rounds), 5) for k in ("cost", "output_tokens", "input_tokens", "turns", "minutes")}, "first_cost": rounds[0]["cost"],
            **{"main_" + k: v for k, v in first.touched(os.path.join(base, "src", "main"), os.path.join(d, "src", "main")).items()}, "rounds": rounds}


def run(work, a):
    guard.refuse_keys()
    if not check(work):
        sys.exit("the material does not hold: no session was started")
    out = os.path.join(work, "results.jsonl")
    if a.stage == 2 and not (os.path.exists(out) and analyse(out)["control_seen"]):
        sys.exit("stage 1 did not see the control, or is not complete: the re-design is not measured")
    s = first.suite(os.path.join(work, "versions", "original"))
    json.dump([s[0], s[1]], open(os.path.join(work, "suite.json"), "w"))
    stop, lock = threading.Event(), threading.Lock()
    have = {(r["stage"], r["version"], r["task"], r["rep"]) for r in map(json.loads, open(out))} if os.path.exists(out) else set()
    jobs = [(a.stage, v, t, r) for r in range(REPS) for t in TASKS for v in STAGES[a.stage] if (a.stage, v, t, r) not in have]
    random.Random(20261230 + a.stage).shuffle(jobs)                       # no version runs at a better hour than another

    def one(j):
        if stop.is_set():
            return
        r = case(work, *j, stop)
        if r["halted"]:
            with lock, open(os.path.join(work, "stopped.jsonl"), "a") as f:
                f.write(json.dumps(r) + "\n")
            print("not counted, runs again:", j, r["halted"], flush=True)
            return
        with lock, open(out, "a") as f:
            f.write(json.dumps(r) + "\n")
        print(f"{j[1]:10} {j[2]:24} {j[3]} complete={r['complete']} missed {r['missed_first']}/{r['places']} agents {r['agents']} ${r['cost']:.2f} {r['minutes']} min, {r['main_files']} files", flush=True)
    with concurrent.futures.ThreadPoolExecutor(a.jobs) as ex:
        list(ex.map(one, jobs))


def flip(ds):
    """Two-sided p of the mean of ds under all ways to flip their signs."""
    return sum(abs(sum(d if m >> i & 1 else -d for i, d in enumerate(ds))) >= abs(sum(ds)) - 1e-12 for m in range(2 ** len(ds))) / 2 ** len(ds)


def analyse(path):
    with open(path, encoding="utf-8") as f:
        rows, cells = [json.loads(l) for l in f], {}
    for r in rows:
        cells.setdefault((r["stage"], r["version"], r["task"]), []).append(r)
    out = {"cases": len(rows), "stages": {}}

    def mean(k, f):
        return sum(f(r) for r in cells[k]) / len(cells[k])
    for stage, vs in STAGES.items():
        rs = [r for r in rows if r["stage"] == stage]
        if not rs:
            continue
        o = out["stages"][str(stage)] = {"complete": all(len(cells.get((stage, v, t), [])) == REPS for v in vs for t in TASKS)}
        for v in vs:
            x = [r for r in rs if r["version"] == v]
            o[v] = {"cases": len(x), "complete": sum(r["complete"] for r in x), "complete_at_once": sum(r["complete"] and r["agents"] == 1 for r in x),
                    "places": sum(r["places"] for r in x), "missed_first": sum(r["missed_first"] for r in x),
                    **{k: round(sum(r[k] or 0 for r in x) / max(len(x), 1), 2) for k in ("cost", "first_cost", "turns", "minutes", "main_files", "main_lines")}}
        ts, (base, v) = [t for t in TASKS if all((stage, v, t) in cells for v in vs)], vs
        for k, f in (("cost", lambda r: math.log(r["cost"])), ("first_cost", lambda r: math.log(r["first_cost"])), ("missed", lambda r: r["missed_first"] / r["places"])):
            ds = [mean((stage, v, t), f) - mean((stage, base, t), f) for t in ts]
            if ds:
                m = sum(ds) / len(ds)
                o[k] = {"tasks": len(ds), "p": round(flip(ds), 4), **({"difference": round(m, 3), "per_task": {t: round(d, 2) for t, d in zip(ts, ds)}} if k == "missed" else
                                                                     {"ratio": round(math.exp(m), 3), "per_task": {t: round(math.exp(d), 2) for t, d in zip(ts, ds)}})}
    pairs = sorted(abs(math.log(a["cost"] / b["cost"])) for rs in cells.values() for i, a in enumerate(rs) for b in rs[i + 1:])
    out["same_again"] = {"pairs": len(pairs), "typical_ratio": round(math.exp(pairs[len(pairs) // 2]), 3)} if pairs else None
    one = out["stages"].get("1", {})
    out["control_seen"] = bool(one.get("complete")) and one["cost"]["ratio"] > LENGTH and one["cost"]["p"] <= 0.05
    out["decision"] = decide(out)
    return out


def decide(out):
    """What PROTOCOL.md says follows, from the cost until complete alone."""
    one, two = out["stages"].get("1", {}), out["stages"].get("2", {})
    if not one.get("complete"):
        return "incomplete"
    if not out["control_seen"]:
        return "the measure did not see the control: nothing follows about the re-design, and the measure is dropped"
    if not two.get("complete"):
        return "the measure sees the control; the re-design is not measured yet"
    if two["cost"]["p"] > 0.05:
        return "no difference shown between the re-design and the original"
    return "a later change costs " + ("less" if two["cost"]["ratio"] < 1 else "more") + " in the re-design, on this library"


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("what", choices=["prepare", "check", "run", "analyse"]); p.add_argument("path")
    p.add_argument("stage", nargs="?", type=int, choices=list(STAGES), default=1); p.add_argument("--jobs", type=int, default=4)
    a = p.parse_args()
    path = os.path.realpath(a.path)
    if a.what == "prepare": prepare(path)
    elif a.what == "check": sys.exit(0 if check(path) else 1)
    elif a.what == "run": run(path, a)
    else: print(json.dumps(analyse(path), indent=1))
