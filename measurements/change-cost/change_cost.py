"""What does a later change cost in the old design and in the new one? (PROTOCOL.md)

  change_cost.py prepare WORK            the versions under test, each a directory with sources, the library's tests and test.sh
  change_cost.py check WORK              no agent: every version passes the library's tests, every hidden test fails on it, and passes on the
                                         later release in which the library's own maintainers had made the change
  change_cost.py run WORK [--reps N] [--jobs N] [--tasks a,b] [--versions a,b] [--model M]
  change_cost.py analyse RESULTS.jsonl   the table, from the results alone

A session is one fresh Claude Code agent that gets one version and one change, and works until it stops by itself. It runs on the subscription only
(guard.py). What it did is measured afterwards: do the library's tests and the hidden test pass, what did it use, what did it touch.
"""
import argparse, concurrent.futures, difflib, hashlib, json, math, os, random, re, shutil, signal, subprocess, sys, time, urllib.request, zipfile
HERE = os.path.dirname(os.path.realpath(__file__))
sys.path.insert(0, HERE)
import guard
REPO = os.path.dirname(os.path.dirname(HERE))
SET = os.path.join(HERE, "commons-cli")
SPEC = json.load(open(os.path.join(SET, "tasks.json")))
TASKS = {t["id"]: t for t in SPEC["tasks"]}
M = "https://repo1.maven.org/maven2/"
JARS = {"original": ("commons-cli/commons-cli/1.4/commons-cli-1.4-sources.jar", "59fd9d6ca09ade4f27bddd274fb842ea48fd92118a755d0a64cf60413cd1c3fc"),
        "tests": ("commons-cli/commons-cli/1.4/commons-cli-1.4-test-sources.jar", "1c136be509d76b843a81d0bf38edc76f04e6ff3ffbf3872c9602e1e873255efa"),
        "later": ("commons-cli/commons-cli/1.9.0/commons-cli-1.9.0-sources.jar", None),
        "junit": ("junit/junit/4.12/junit-4.12.jar", "59721f0805e223d84b90677887d9ff567dc534d7c502ca903c0c2b17f05c116a"),
        "hamcrest": ("org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar", "66fdef91e9739348df7a096aa384a5685f4e875584cce89386a7a47251c4d8e9")}
JARS["later"] = (JARS["later"][0], SPEC["later_sha256"])
VERSIONS = ("original", "architect", "scrambled")          # "architect" is refactored/commons-cli-design2
MODEL, CAP, MINUTES = "claude-opus-5-6", 5, 30              # one session: US dollars at list prices, and wall clock
SUITE = 60                                                  # seconds for one run of the tests

TEST_SH = """#!/bin/sh
# Compile src/main/java for Java 8 and run the library's tests on it.
cd "$(dirname "$0")" || exit 1
rm -rf target; mkdir -p target/classes target/test-classes
javac --release 8 -nowarn -Xlint:none -encoding UTF-8 -d target/classes $(find src/main/java -name '*.java') || exit 1
javac --release 8 -nowarn -Xlint:none -encoding UTF-8 -cp "target/classes:lib/*" -d target/test-classes $(find src/test/java -name '*.java') || exit 1
java -cp "target/classes:target/test-classes:lib/*" org.junit.runner.JUnitCore \\
  $(cd target/test-classes && find . -name '*Test.class' | sort | sed 's|^\\./||; s|/|.|g; s|\\.class$||') > target/tests.log 2>&1
r=$?
grep -E '^OK|^Tests run|^[0-9]+\\) ' target/tests.log
exit $r
"""
GOAL = """# A change to a Java library

`src/main/java` holds a command line parsing library, `src/test/java` its tests; `./test.sh` compiles for Java 8 and runs them.

Make this change:

{task}

* What users can do today keeps working, and the tests that are there pass unchanged. You may add tests.
* Write it as you would hand it in for review: in the places where it belongs, no more than the change needs, with Javadoc for what is public.
* Work from what is in this directory. Do not look for other versions of the library, on this machine or on the network.

You are done when the change works. Nobody answers questions.
"""


def fetch(work, name):
    path, sha = JARS[name]
    p = os.path.join(work, "dl", os.path.basename(path))
    if not os.path.exists(p):
        os.makedirs(os.path.dirname(p), exist_ok=True)
        q = urllib.request.Request(M + path, headers={"User-Agent": "architect-study"})
        with urllib.request.urlopen(q, timeout=60) as r, open(p + ".part", "wb") as f:
            shutil.copyfileobj(r, f)
        os.replace(p + ".part", p)
    got = hashlib.sha256(open(p, "rb").read()).hexdigest()
    if got != sha:
        sys.exit(f"{name}: sha256 {got}, expected {sha}")
    return p


def java_of(jar, dst):
    with zipfile.ZipFile(jar) as z:
        for n in z.namelist():
            if n.endswith(".java") and ".." not in n and not n.startswith("/"):
                p = os.path.join(dst, n)
                os.makedirs(os.path.dirname(p), exist_ok=True)
                open(p, "wb").write(z.read(n))


def prepare(work):
    libs = [fetch(work, "junit"), fetch(work, "hamcrest")]
    for v in VERSIONS + ("later",):
        d = os.path.join(work, "versions", v)
        shutil.rmtree(d, ignore_errors=True)
        os.makedirs(os.path.join(d, "lib"))
        src = os.path.join(d, "src", "main", "java")
        if v == "architect":
            shutil.copytree(os.path.join(REPO, "refactored", "commons-cli-design2", "src", "main", "java"), src)
        else:
            java_of(fetch(work, "later" if v == "later" else "original"), src)
        java_of(fetch(work, "tests"), os.path.join(d, "src", "test", "java"))
        for j in libs:
            shutil.copy(j, os.path.join(d, "lib"))
        p = os.path.join(d, "test.sh")
        open(p, "w").write(TEST_SH)
        os.chmod(p, 0o755)
        if v == "scrambled":
            subprocess.run(["java", os.path.join(HERE, "Scramble.java"), src], check=True)
    print("prepared", ", ".join(VERSIONS))


def suite(d):
    """The library's own tests on d, always as they were given: (how many ran, which fail), or None when it does not compile."""
    try:
        subprocess.run(["./test.sh"], cwd=d, capture_output=True, timeout=SUITE)
    except subprocess.TimeoutExpired:
        return None
    log = os.path.join(d, "target", "tests.log")
    if not os.path.exists(log):
        return None
    t = open(log, errors="replace").read()
    m = re.search(r"^OK \((\d+) test|^Tests run: (\d+)", t, re.M)
    return (int(m.group(1) or m.group(2)), sorted(set(re.findall(r"^\d+\) (\S+)", t, re.M)))) if m else None


def hidden(d, task):
    """Whether the task's hidden test passes on the classes test.sh left in d/target."""
    out = os.path.join(d, "target", "hidden")
    os.makedirs(out, exist_ok=True)
    cls = TASKS[task]["test"]
    cp = os.pathsep.join([os.path.join(d, "target", "classes"), os.path.join(d, "lib", "*"), out])
    try:
        c = subprocess.run(["javac", "--release", "8", "-nowarn", "-Xlint:none", "-cp", cp, "-d", out, os.path.join(SET, cls + ".java")], capture_output=True, text=True, timeout=SUITE)
        if c.returncode:
            return False, "does not compile"
        r = subprocess.run(["java", "-cp", cp, "org.junit.runner.JUnitCore", "org.apache.commons.cli." + cls], capture_output=True, text=True, timeout=SUITE)
    except subprocess.TimeoutExpired:
        return False, "too slow"
    return r.returncode == 0, " ".join(re.findall(r"^\d+\) (\w+)", r.stdout, re.M))


def compile_only(d):
    out = os.path.join(d, "target", "classes")
    os.makedirs(out, exist_ok=True)
    fs = [os.path.join(p, f) for p, _, x in os.walk(os.path.join(d, "src", "main", "java")) for f in x if f.endswith(".java")]
    subprocess.run(["javac", "--release", "8", "-nowarn", "-Xlint:none", "-encoding", "UTF-8", "-d", out] + fs, check=True, capture_output=True)


def check(work):
    bad = []
    with concurrent.futures.ThreadPoolExecutor(4) as ex:
        ran = dict(zip(VERSIONS, ex.map(lambda v: suite(os.path.join(work, "versions", v)), VERSIONS)))
        compile_only(os.path.join(work, "versions", "later"))
        bad += [f"{v}: the library's tests: {ran[v]}, on the original {ran['original']}" for v in VERSIONS if ran[v] is None or ran[v] != ran["original"]]
        jobs = [(v, t) for v in VERSIONS + ("later",) for t in TASKS]
        for (v, t), (ok, why) in zip(jobs, ex.map(lambda j: hidden(os.path.join(work, "versions", j[0]), j[1]), jobs)):
            if ok != (v == "later"):
                bad.append(f"{t} on {v}: {'passes before the change' if ok else 'fails: ' + why}")
    print(f"library's tests on the original: {ran['original']}")
    print("\n".join(bad) or f"{len(TASKS)} hidden tests fail on {', '.join(VERSIONS)} and pass on {SPEC['later']}")
    return not bad


def java_files(d):
    return {os.path.relpath(os.path.join(p, f), d): open(os.path.join(p, f), encoding="utf-8").read().splitlines()
            for p, _, fs in os.walk(d) for f in fs if f.endswith(".java")}


def touched(before, after):
    a, b = java_files(before), java_files(after)
    files = {f: sum(1 for l in difflib.unified_diff(a.get(f, []), b.get(f, []), lineterm="", n=0) if l[:1] in "+-" and l[:3] not in ("+++", "---"))
             for f in sorted(set(a) | set(b)) if a.get(f) != b.get(f)}
    return {"files": len(files), "new_files": len(set(b) - set(a)), "lines": sum(files.values()), "which": files}


def session(work, version, task, rep, model, stop):
    name = f"{version}.{task}.{rep}"
    log = os.path.join(work, "log", name + ".jsonl")
    base, d = os.path.join(work, "versions", version), os.path.join(work, "run", hashlib.sha256(name.encode()).hexdigest()[:10])     # a path that says nothing
    shutil.rmtree(d, ignore_errors=True)
    shutil.copytree(base, d, ignore=shutil.ignore_patterns("target"))
    os.makedirs(os.path.dirname(log), exist_ok=True)
    deny = [f"{t}(/{p}/**)" for t in ("Read", "Edit") for p in ("~/architect", "~/.claude", "~/.m2", HERE, os.path.join(work, "versions"), os.path.join(work, "dl"), os.path.join(work, "log"))]
    env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDECODE", "CLAUDE_CODE_", "ARCHITECT_"))}
    argv = ["claude", "-p", "--safe-mode", "--strict-mcp-config", "--model", model, "--permission-mode", "auto", "--permission-prompts", "none", "--no-session-persistence",
            "--tools", "Bash,Read,Edit,Write,Glob,Grep", "--settings", json.dumps({"permissions": {"deny": deny}}), "--max-budget-usd", str(CAP),
            "--output-format", "stream-json", "--verbose"]
    t0, halt, res, windows, usage = time.time(), None, {}, {}, {}
    with open(log, "w") as f, open(log + ".err", "w") as e:
        p = subprocess.Popen(argv, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=e, text=True, cwd=d, env=env, start_new_session=True)
        import threading
        clock = threading.Timer(MINUTES * 60, lambda: os.killpg(p.pid, signal.SIGTERM))
        clock.start()
        p.stdin.write(GOAL.format(task=TASKS[task]["task"])); p.stdin.close()
        for l in p.stdout:
            f.write(l)
            try:
                x = json.loads(l)
            except ValueError:
                continue
            halt = halt or guard.problem(x)
            if x.get("type") == "rate_limit_event":
                windows.update({k: u.get("utilization") for k, u in ((x.get("rate_limit_info") or {}).get("unifiedWindows") or {}).items()})
            if x.get("type") == "result":
                res = x
            if halt or stop.is_set():
                os.killpg(p.pid, signal.SIGTERM); break
        p.wait(); clock.cancel()
    if halt:
        stop.set()
    u = res.get("usage") or {}
    # judged with the tests as they were given, not as the agent left them
    shutil.rmtree(os.path.join(d, "src", "test"), ignore_errors=True)
    shutil.copytree(os.path.join(base, "src", "test"), os.path.join(d, "src", "test"))
    shutil.copy(os.path.join(base, "test.sh"), d)
    s, want = suite(d), json.load(open(os.path.join(work, "suite.json")))
    ok, why = hidden(d, task) if s else (False, "does not compile")
    text = open(log).read()
    return {"version": version, "task": task, "rep": rep, "model": model, "halted": halt, "ended": res.get("subtype"), "tests": s is not None and [s[0], s[1]] == want,
            "hidden": ok, "hidden_fails": why, "solved": bool(res) and ok and s is not None and [s[0], s[1]] == want,
            "cost": res.get("total_cost_usd"), "output_tokens": u.get("output_tokens"), "input_tokens": sum(u.get(k) or 0 for k in ("input_tokens", "cache_read_input_tokens", "cache_creation_input_tokens")),
            "turns": res.get("num_turns"), "minutes": round((time.time() - t0) / 60, 2), **{"main_" + k: v for k, v in touched(os.path.join(base, "src", "main"), os.path.join(d, "src", "main")).items()},
            "looked_elsewhere": sorted(set(re.findall(r"\.m2/\S{0,60}|repo1?\.maven\S{0,60}|github\.com/apache\S{0,40}|/versions/\w+", text)))[:5], "windows": windows}


def run(work, a):
    guard.refuse_keys()
    if not check(work):
        sys.exit("the material does not hold: no session was started")
    s = suite(os.path.join(work, "versions", "original"))
    json.dump([s[0], s[1]], open(os.path.join(work, "suite.json"), "w"))
    import threading
    stop, out = threading.Event(), os.path.join(work, "results.jsonl")
    have = {(r["version"], r["task"], r["rep"]) for r in map(json.loads, open(out))} if os.path.exists(out) else set()
    jobs = [(v, t, r) for r in range(a.reps) for t in a.tasks for v in a.versions if (v, t, r) not in have]
    random.Random(20261229).shuffle(jobs)                       # no version runs at a better hour than another

    def one(j):
        if stop.is_set():
            return None
        r = session(work, *j, a.model, stop)
        if r["halted"] or not r["ended"] and stop.is_set():
            return r                                            # not a result: it runs again later
        with open(out, "a") as f:
            f.write(json.dumps(r) + "\n")
        print(f"{j[0]:10} {j[1]:20} {j[2]} solved={r['solved']} ${r['cost']} {r['turns']} turns {r['minutes']} min, {r['main_files']} files, {r['main_lines']} lines {r['windows']}", flush=True)
        return r
    with concurrent.futures.ThreadPoolExecutor(a.jobs) as ex:
        done = [r for r in ex.map(one, jobs) if r]
    for r in done:
        if r["halted"]:
            print("HALTED:", r["halted"]); break


def analyse(path):
    """Per task the mean over repetitions of log cost; versions are compared task by task. A sign-flip test over tasks, all assignments."""
    rows = [json.loads(l) for l in open(path)]
    out = {"sessions": len(rows), "versions": {}, "compared": {}}
    cells = {}
    for r in rows:
        cells.setdefault((r["version"], r["task"]), []).append(r)
    for v in VERSIONS:
        rs = [r for r in rows if r["version"] == v]
        if rs:
            out["versions"][v] = {"sessions": len(rs), "solved": sum(r["solved"] for r in rs), **{k: round(sum(r[k] or 0 for r in rs) / len(rs), 2) for k in ("cost", "output_tokens", "turns", "minutes", "main_files", "main_lines")}}

    def level(v, t, k):
        return sum(math.log(max(r[k] or 0, 1e-9)) for r in cells[v, t]) / len(cells[v, t])
    for v in VERSIONS[1:]:
        ts = [t for t in TASKS if (v, t) in cells and ("original", t) in cells]
        if not ts:
            continue
        for k in ("cost", "output_tokens", "main_lines", "main_files"):
            ds = [level(v, t, k) - level("original", t, k) for t in ts]
            mean, n = sum(ds) / len(ds), 0
            for m in range(2 ** len(ds)):
                n += abs(sum(d if m >> i & 1 else -d for i, d in enumerate(ds))) >= abs(sum(ds)) - 1e-12
            out["compared"].setdefault(f"{v} / original", {})[k] = {"tasks": len(ds), "ratio": round(math.exp(mean), 3), "p": round(n / 2 ** len(ds), 4),
                                                                   "per_task": {t: round(math.exp(d), 2) for t, d in zip(ts, ds)}}
    # the noise: the same version and task, one session against another
    pairs = [abs(math.log(a["cost"] / b["cost"])) for rs in cells.values() for i, a in enumerate(rs) for b in rs[i + 1:] if a["cost"] and b["cost"]]
    out["decision"] = decide(out)
    out["same_again"] = {"pairs": len(pairs), "typical_ratio": round(math.exp(sorted(pairs)[len(pairs) // 2]), 3)} if pairs else None
    return out


def decide(out):
    """What PROTOCOL.md says follows, from the cost ratios alone."""
    c = {k.split(" ")[0]: v["cost"] for k, v in out["compared"].items()}
    if set(c) != set(VERSIONS[1:]) or any(v["tasks"] < len(TASKS) for v in c.values()):
        return "incomplete"
    if not (c["scrambled"]["ratio"] > 1 and c["scrambled"]["p"] <= 0.05):
        return "the measure did not see the control: nothing follows about the re-design"
    if c["architect"]["p"] > 0.05:
        return "no difference shown between the re-design and the original"
    return "a later change costs " + ("less" if c["architect"]["ratio"] < 1 else "more") + " in the re-design, on this library"


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("what", choices=["prepare", "check", "run", "analyse"]); p.add_argument("path")
    p.add_argument("--reps", type=int, default=1); p.add_argument("--jobs", type=int, default=4); p.add_argument("--model", default=MODEL)
    p.add_argument("--tasks", type=lambda s: s.split(","), default=list(TASKS)); p.add_argument("--versions", type=lambda s: s.split(","), default=list(VERSIONS))
    a = p.parse_args()
    path = os.path.realpath(a.path)
    if a.what == "prepare": prepare(path)
    elif a.what == "check": sys.exit(0 if check(path) else 1)
    elif a.what == "run": run(path, a)
    else: print(json.dumps(analyse(path), indent=1))
