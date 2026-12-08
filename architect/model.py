"""The model gate: architect's own cases run in jvm2lean's model of the JVM and on HotSpot.

G2 (DESIGN.md §8.1) is "the model and HotSpot agree, and the statement holds, on a sample of
generated inputs". This module runs exactly the sample architect checks a statement on (the
cases its case spec generates, with the run's seed) through jvm2lean:

  1. the program: the original's classes, with the hybrid's new and rewritten classes over
     them, the oracle classes, architect's harness classes and an object maker (one directory,
     so the model and HotSpot load the same class files);
  2. jvm2lean converts it (`Main.analyse`, its own converter, at the pinned commit) and runs
     each case on HotSpot the way its harness does, rendering the outcome the way its harness
     does (harness/jvm2lean/jvm2lean/ArchitectCases.java, compiled against the checkout);
  3. jvm2lean's interpreter of the model (`jvmrun`, through the checkout's
     scripts/runcases.py) runs the same cases;
  4. outcomes are compared with the checkout's own rule (scripts/compare.py `agree`):
     returned values, thrown exceptions, the arguments' contents after the call and what was
     written to the standard streams, field by field;
  5. the contract's oracle judges each case on the same JVM and program, the way architect's
     harness does (a fresh class loader: make the arguments, admits, the call, check), so "the
     statement holds" is checked on the same JVM and class files the model agreed with.

The result's status is "agree" only when every case the contract admits was run on both
machines and agreed: a case jvm2lean reports unsupported, environment-dependent or out of fuel,
or that HotSpot could not run the harness's way, leaves it "partial" (no G2; nothing is
approximated). A disagreement is "differ". Results are cached by everything that went in.
"""
import importlib.util
import os
import platform
import re
import shutil
import subprocess
import tempfile
import zipfile

from architect import canon, hotspot, jvm2lean

HERE = os.path.dirname(os.path.abspath(__file__))
DRIVER_SRC = os.path.join(os.path.dirname(HERE), "harness", "jvm2lean", "jvm2lean", "ArchitectCases.java")
VERSION = "model-v1"

# the flags of jvm2lean's scripts/othersubject.sh for the JVM that runs its harness
JAVA_FLAGS = ["--enable-native-access=ALL-UNNAMED", "-Xmx6g", "-XX:-OmitStackTraceInFastThrow",
              "-XX:-ShowCodeDetailsInExceptionMessages", "-XX:+UnlockExperimentalVMOptions", "-XX:-VMContinuations",
              "--sun-misc-unsafe-memory-access=allow", "-Djdk.reflect.useNativeAccessorOnly=true",
              "--add-exports", "java.base/jdk.internal.classfile.components=ALL-UNNAMED",
              "--add-opens", "java.base/java.lang=ALL-UNNAMED", "--add-opens", "java.base/java.lang.reflect=ALL-UNNAMED",
              "--add-opens", "java.base/java.lang.invoke=ALL-UNNAMED", "--add-opens", "java.base/java.util=ALL-UNNAMED",
              "--add-opens", "java.base/java.math=ALL-UNNAMED", "--add-opens", "java.base/java.util.concurrent.atomic=ALL-UNNAMED",
              "--add-opens", "java.base/jdk.internal.util=ALL-UNNAMED"]


class InfraError(Exception):
    """jvm2lean's tools failed (not a verdict on the work): an error, never a rejection."""


class Unavailable(InfraError):
    """The model gate cannot run on this machine (a tool or the checkout is missing)."""


def _env():
    """The environment for the JDK the model is of: no options of the session's own JVM."""
    env = {k: v for k, v in os.environ.items() if k not in ("_JAVA_OPTIONS", "JDK_JAVA_OPTIONS")}
    return env


def jdk_bin(tool):
    home = os.environ.get("ARCHITECT_JVM2LEAN_JDK")
    if home:
        return os.path.join(home, "bin", tool)
    return shutil.which(tool) or tool


def where():
    """The machine the model is compared on: the JDK's version and the system."""
    have, _ = jvm2lean.model_java_version()
    return {"jdk": have, "system": f"{platform.system()} {platform.machine()}"}


def _driver(cache, root):
    """ArchitectCases.java compiled against the checkout's converter (out/tools)."""
    tools = os.path.join(root, "out", "tools")
    key = canon.digest_obj([canon.sha256_file(DRIVER_SRC), jvm2lean.pin()["commit"], where()["jdk"]])[:20]
    out = os.path.join(cache, "model", "driver", key)
    if not os.path.isdir(out):
        work = out + ".part"
        shutil.rmtree(work, ignore_errors=True)
        os.makedirs(work)
        r = subprocess.run([jdk_bin("javac"), "-nowarn", "-proc:none", "-cp", tools, "-d", work, DRIVER_SRC],
                           capture_output=True, text=True, env=_env())
        if r.returncode:
            shutil.rmtree(work, ignore_errors=True)
            raise InfraError("the model runner does not compile against the pinned jvm2lean:\n" + (r.stdout + r.stderr)[-3000:])
        os.replace(work, out)
    return out


def _maker(cache, oracle_dir, oracle_class):
    """A class holding one instance of the oracle per class loader, as architect's harness holds
    one per run: its static object(String) makes an object the oracle provides (X<name>), in the
    model and on HotSpot alike, and oracle() is the same instance, which judges the case."""
    name = "Make_" + canon.digest_obj([oracle_class])[:12]
    src = ("package architect.model;\n"
           f"public final class {name} {{\n"
           f"    private static final architect.harness.Oracle O = new {oracle_class}();\n"
           "    public static Object object(String n) { return O.object(n); }\n"
           "    public static Object oracle() { return O; }\n"
           "}\n")
    harness = hotspot.compile_harness(cache)
    key = canon.digest_obj([src, oracle_dir, harness])[:20]
    out = os.path.join(cache, "model", "maker", key)
    if not os.path.isdir(out):
        work = out + ".part"
        shutil.rmtree(work, ignore_errors=True)
        os.makedirs(os.path.join(work, "src", "architect", "model"))
        f = os.path.join(work, "src", "architect", "model", name + ".java")
        with open(f, "w", encoding="utf-8") as fh:
            fh.write(src)
        os.makedirs(os.path.join(work, "classes"))
        r = subprocess.run([jdk_bin("javac"), "-nowarn", "--release", "8", "-Xlint:-options", "-cp",
                            os.pathsep.join([oracle_dir, harness]), "-d", os.path.join(work, "classes"), f],
                           capture_output=True, text=True, env=_env())
        if r.returncode:
            shutil.rmtree(work, ignore_errors=True)
            raise hotspot.GateError("object maker does not compile:\n" + (r.stdout + r.stderr)[-3000:])
        os.replace(work, out)
    return os.path.join(out, "classes"), "architect.model." + name


def _tree_digest(d):
    h = []
    for dp, dns, fs in os.walk(d):
        dns.sort()
        for f in sorted(fs):
            if f.endswith(".class"):
                p = os.path.join(dp, f)
                h.append([os.path.relpath(p, d), canon.sha256_file(p)])
    return sorted(h)


def _program_key(jar, overlays):
    return canon.digest_obj([canon.sha256_file(jar)] + [_tree_digest(o) for o in overlays if o])[:20]


def _program(work, jar, overlays):
    """One directory (`work`, made here): the jar's classes, then each overlay's class files
    over them."""
    os.makedirs(work)
    with zipfile.ZipFile(jar) as z:
        for n in z.namelist():
            if n.endswith(".class") and not n.startswith("META-INF/") and n != "module-info.class":
                z.extract(n, work)
    for o in overlays:
        if not o:
            continue
        # a class the overlay compiles anew brings its own nested classes: the original's
        # (Outer$1 of code a rewrite removed) are not part of the hybrid
        tops = {os.path.relpath(os.path.join(dp, f), o)[:-6] for dp, _, fs in os.walk(o) for f in fs
                if f.endswith(".class") and "$" not in f}
        for t in tops:
            d0, base = os.path.split(os.path.join(work, t))
            if os.path.isdir(d0):
                for f in os.listdir(d0):
                    if f.startswith(base + "$") and f.endswith(".class"):
                        os.remove(os.path.join(d0, f))
        for dp, _, fs in os.walk(o):
            for f in fs:
                if f.endswith(".class"):
                    dst = os.path.join(work, os.path.relpath(os.path.join(dp, f), o))
                    os.makedirs(os.path.dirname(dst), exist_ok=True)
                    shutil.copyfile(os.path.join(dp, f), dst)
    return work


def _compare_module(root):
    spec = importlib.util.spec_from_file_location("jvm2lean_compare", os.path.join(root, "scripts", "compare.py"))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


def run(cache, jar, classes, oracle_dir, oracle_class, cases, observers=(), tag="model", slice_=None):
    """Run `cases` (architect's, all of one oracle class) in jvm2lean's model and on HotSpot.
    `classes` is the hybrid's compiled classes (new and rewritten), `oracle_dir` the compiled
    oracles. Returns {"verdicts": {case id: verdict}, and the machine it ran on}, a verdict being
      "agree", "pre" (the contract does not admit the case), "fail:<oracle's reason>",
      "differ:<hotspot> | <model>", "unsupported:<why>", "envdep", "inconclusive", "skipped:<why>"."""
    return run_many(cache, jar, classes, [("g", oracle_dir, oracle_class, cases)], observers, tag, slice_)["g"]


def _conflicts(dirs):
    """Whether two of these directories hold the same class file with other contents."""
    seen = {}
    for d in dirs:
        for rel, h in _tree_digest(d):
            if seen.setdefault(rel, h) != h:
                return True
    return False


def _batches(groups):
    """Groups whose oracle directories can share one program (no class of two oracles with
    the same name and other code), greedily, in order."""
    out = []
    for g in groups:
        for b in out:
            if not _conflicts([x[1] for x in b] + [g[1]]):
                b.append(g)
                break
        else:
            out.append([g])
    return out


def run_many(cache, jar, classes, groups, observers=(), tag="model", slice_=None):
    """`run` for several groups of cases on one hybrid at once: groups = [(key, oracle_dir,
    oracle_class, cases)]. Groups whose oracles fit in one program share it, so jvm2lean
    converts the hybrid once and the model starts once per process, not once per group.
    `slice_`: run at most that many admitted cases of each entry of a group in the model (a
    fixed slice, chosen by the digest of the case id, so it does not depend on any outcome); the
    others are "unsampled". None: every admitted case.
    Returns {key: run result}."""
    root = jvm2lean.checkout_dir()
    ok, missing = jvm2lean.wired_status("model_differential")
    if not ok:
        raise Unavailable("jvm2lean's model is not available here: missing " + ", ".join(missing) +
                          " (scripts/setup-jvm2lean.sh sets it up)")
    out = {}
    for batch in _batches(groups):
        res = _run_batch(cache, root, jar, classes, batch, observers, tag, slice_)
        for (key, _, _, cases) in batch:
            pre = f"{key}-"
            out[key] = dict(res, verdicts={c[0]: res["verdicts"][pre + c[0]] for c in cases})
    return out


def _with_maker(a, maker):
    """An argument with each oracle object (X<name>, also as an array element) named with the
    maker that makes it: X<maker>#<name>."""
    if not maker:
        return a
    if a.startswith("X"):
        return f"X{maker}#{a[1:]}"
    if a.startswith("V"):
        return re.sub(r"(?<=[{,])X", f"X{maker}#", a)
    return a


_TOOLS = {}


def _tools_key(root):
    """What a verdict depends on besides the case and the program: this module, the driver,
    the machine, and jvm2lean's checkout as built (its commit, any local change, the converter's
    class files and the interpreter's binary)."""
    if root not in _TOOLS:
        tools = os.path.join(root, "out", "tools")
        tree = []
        for dp, dns, fs in os.walk(tools):
            dns.sort()
            for f in sorted(fs):
                q = os.path.join(dp, f)
                tree.append([os.path.relpath(q, tools), canon.sha256_file(q)])
        r = subprocess.run(["git", "-C", root, "status", "--porcelain", "--untracked-files=no"],
                           capture_output=True, text=True)
        _TOOLS[root] = canon.digest_obj([
            VERSION, jvm2lean.pin()["commit"], where(), canon.sha256_file(DRIVER_SRC), canon.sha256_file(__file__),
            canon.sha256_file(os.path.join(root, ".lake", "build", "bin", "jvmrun")), tree,
            r.stdout if r.returncode == 0 else "no-git"])
    return _TOOLS[root]


def _case_keys(prog, out, cases_tsv, expected):
    """{case id: key} for the cases HotSpot ran: what the model's verdict on the case depends
    on (the case, HotSpot's outcome, and the class files of the program it loaded)."""
    rows = {}
    for line in canon.read_text(cases_tsv).splitlines():
        f = line.split("\t")
        rows[f[0]] = f[1:]
    sha = {}
    keys = {}
    base = _tools_key(jvm2lean.checkout_dir())
    for line in canon.read_text(os.path.join(out, "loaded.tsv")).splitlines():
        f = line.split("\t")
        cid, names = f[0], f[1:]
        if cid not in expected or cid not in rows:
            continue
        for n in names:
            if n not in sha:
                sha[n] = canon.sha256_file(os.path.join(prog, n.replace(".", os.sep) + ".class"))
        keys[cid] = canon.digest_obj([base, rows[cid], expected[cid], [[n, sha[n]] for n in sorted(names)]])
    return keys


def _db(cache):
    import sqlite3
    os.makedirs(os.path.join(cache, "model"), exist_ok=True)
    db = sqlite3.connect(os.path.join(cache, "model", "verdicts.sqlite"), timeout=600)
    db.execute("CREATE TABLE IF NOT EXISTS v (k TEXT PRIMARY KEY, verdict TEXT NOT NULL)")
    return db


def _known(cache, keys):
    db = _db(cache)
    try:
        out = {}
        items = list(keys.items())
        for i in range(0, len(items), 500):
            chunk = dict(items[i:i + 500])
            inv = {}
            for cid, k in chunk.items():
                inv.setdefault(k, []).append(cid)
            q = "SELECT k, verdict FROM v WHERE k IN (%s)" % ",".join("?" * len(inv))
            for k, v in db.execute(q, list(inv)):
                for cid in inv[k]:
                    out[cid] = v
        return out
    finally:
        db.close()


def _remember(cache, fresh):
    if not fresh:
        return
    db = _db(cache)
    try:
        with db:
            db.executemany("INSERT OR REPLACE INTO v (k, verdict) VALUES (?, ?)", sorted(fresh.items()))
    finally:
        db.close()


def _select_cases(src, dst, ids):
    """Copy the cases (jvm2lean's format: a `case <id> ...` line and its argument lines) whose
    id is in `ids`; returns how many."""
    n, keep = 0, False
    with open(src, encoding="utf-8") as f, open(dst, "w", encoding="utf-8") as g:
        for line in f:
            if line.startswith("case "):
                keep = line.split(" ", 2)[1] in ids
                n += keep
            if keep:
                g.write(line)
    return n


def _run_batch(cache, root, jar, classes, batch, observers, tag, slice_=None):
    driver = _driver(cache, root)
    harness = hotspot.compile_harness(cache)
    makers = {}
    overlays = [classes]
    for key, odir, ocls, _ in batch:
        overlays.append(odir)
        if ocls:
            mdir, mcls = _maker(cache, odir, ocls)
            makers[key] = mcls
            overlays.append(mdir)
    overlays.append(harness)
    pkey = _program_key(jar, overlays)
    bkey = canon.digest_obj([_tools_key(root), pkey, sorted(observers), slice_,
                             [[k, ocls, cases] for k, _, ocls, cases in batch]])[:20]
    final = os.path.join(cache, "model", "runs", f"{tag}-{bkey}")
    done = os.path.join(final, "verdicts.json")
    if os.path.exists(done):
        return canon.load(done)
    # a directory of this process's own (another process may run the same batch): the program,
    # the cases and jvm2lean's files; only verdicts.json is kept, moved into place at the end
    os.makedirs(os.path.dirname(final), exist_ok=True)
    d = tempfile.mkdtemp(prefix=f"{tag}-{bkey}.", dir=os.path.dirname(final))
    try:
        return _run_in(cache, root, jar, driver, overlays, batch, makers, observers, d, final, slice_)
    finally:
        shutil.rmtree(d, ignore_errors=True)


def _slice(batch, verdict, slice_):
    """{case id: "unsampled"} for the admitted cases outside the slice: at most `slice_` admitted
    cases of each entry of each group (so every obligation, which covers whole entries, gets
    the slice of each of its entries)."""
    out = {}
    if slice_ is None:
        return out
    for key, _, _, cases in batch:
        per = {}
        for c in cases:
            cid = f"{key}-{c[0]}"
            if cid not in verdict or verdict[cid].startswith("skipped:"):
                per.setdefault(c[1], []).append(cid)
        for admitted in per.values():
            admitted.sort(key=lambda cid: canon.digest_obj(["model-slice", cid]))
            for cid in admitted[slice_:]:
                out[cid] = "unsampled"
    return out


def _run_in(cache, root, jar, driver, overlays, batch, makers, observers, d, final, slice_=None):
    prog = _program(os.path.join(d, "program"), jar, overlays)
    verdict = {}
    cf = os.path.join(d, "cases.tsv")
    with open(cf, "w", encoding="utf-8") as f:
        for key, _, ocls, cases in batch:
            for c in cases:
                # an object an oracle provides is made by that oracle's own maker, which also
                # judges the case against the contract
                args = [_with_maker(a, makers.get(key)) for a in c[2:]]
                f.write("\t".join([f"{key}-{c[0]}", makers.get(key, "-"), c[1]] + args) + "\n")
    obs = []
    observers = [o for o in observers if "()" in o]
    if observers:
        obf = os.path.join(d, "observers.txt")
        with open(obf, "w", encoding="utf-8") as fh:
            fh.write("\n".join(observers) + "\n")
        obs = [f"-Darchitect.observers={obf}"]
    out = os.path.join(d, "out")
    sandbox = os.path.join(d, "cwd")
    os.makedirs(sandbox)
    cp = os.pathsep.join([os.path.join(root, "out", "tools"), driver])
    r = subprocess.run(["nice", "-n", "10", jdk_bin("java")] + JAVA_FLAGS + obs +
                       [f"-Djvm2lean.sandbox={os.path.realpath(sandbox)}", f"-Djava.io.tmpdir={os.path.realpath(sandbox)}",
                        "-cp", cp, "jvm2lean.ArchitectCases", prog, out, cf],
                       cwd=sandbox, capture_output=True, text=True, env=_env(), timeout=6 * 3600)
    if r.returncode:
        raise InfraError("jvm2lean's harness failed on architect's cases:\n" + (r.stdout + r.stderr)[-3000:])
    for line in canon.read_text(os.path.join(out, "contract.tsv")).splitlines():
        cid, _, v = line.partition("\t")
        verdict[cid] = v
    for line in canon.read_text(os.path.join(out, "skipped.tsv")).splitlines():
        cid, _, why = line.partition("\t")
        verdict[cid] = "skipped:" + why
    cmp = _compare_module(root)
    exp = cmp.load(os.path.join(out, "expected.txt"))
    for cid, v in _slice(batch, verdict, slice_).items():
        verdict[cid] = v
        exp.pop(cid, None)
    # a case whose outcome on HotSpot, and every class of the program it loaded, are those of a
    # case the model already judged has that verdict: the model runs the same bytecode
    keys = _case_keys(prog, out, cf, exp)
    known = _known(cache, keys)
    for cid, v in known.items():
        verdict[cid] = v
    todo = os.path.join(out, "todo.txt")
    n_todo = _select_cases(os.path.join(out, "cases.txt"), todo, set(exp) - set(known))
    env = _env()
    env.setdefault("JVM2LEAN_THREADS", str(max(1, (os.cpu_count() or 2))))
    actual = os.path.join(out, "actual.txt")
    if n_todo:
        r = subprocess.run(["python3", "-I", os.path.join(root, "scripts", "runcases.py"),
                            os.path.join(root, ".lake", "build", "bin", "jvmrun"), os.path.join(out, "program.ir"),
                            todo, os.path.join(out, "program.env"), actual,
                            "--expected", os.path.join(out, "expected.txt")],
                           capture_output=True, text=True, env=env, timeout=12 * 3600)
        if r.returncode or not os.path.exists(actual):
            raise InfraError("jvm2lean's model interpreter failed:\n" + (r.stdout + r.stderr)[-3000:])
    else:
        open(actual, "w").close()
    act = cmp.load(actual)
    resource = "unsupported " + "resource limit of the test interpreter".encode().hex()
    fresh = {}
    for cid, e in exp.items():
        if cid in known:
            continue
        a = act.get(cid)
        if a is None or a == "outoffuel" or a == resource:
            verdict[cid] = "inconclusive"
        elif a.startswith("envdep "):
            verdict[cid] = "envdep"
        elif a.startswith("unsupported ") or a.startswith("ret opaque"):
            try:
                why = bytes.fromhex(a.split(" ", 1)[1]).decode("utf-8") if a.startswith("unsupported ") else a
            except ValueError:
                why = a
            verdict[cid] = "unsupported:" + why[:200]
        elif cmp.agree(e, a):
            verdict[cid] = "agree"
        else:
            verdict[cid] = f"differ:{e[:300]} | {a[:300]}"
        if verdict[cid] != "inconclusive" and cid in keys:
            fresh[keys[cid]] = verdict[cid]
    _remember(cache, fresh)
    for key, _, _, cases in batch:
        for c in cases:
            verdict.setdefault(f"{key}-{c[0]}", "inconclusive")
    res = {"version": VERSION, "jvm2lean": jvm2lean.pin()["commit"], **where(), "slice": slice_, "verdicts": verdict}
    # the verdicts are what is kept (the rest is tens or hundreds of MB, and reproducible)
    keep = os.path.join(d, "keep")
    os.makedirs(keep)
    canon.dump(os.path.join(keep, "verdicts.json"), res)
    try:
        os.replace(keep, final)
    except OSError:
        pass                                    # another process finished the same batch first
    return res


def _stable(why):
    """A reason as state keeps it: without identity hash codes (Object.toString's @1b6d3586),
    which differ from run to run."""
    return re.sub(r"@[0-9a-f]{5,8}\b", "@", why)


def summarize(ran, ids):
    """The model gate's result for the cases `ids` of a run (one obligation's sample).
    "agree": every case the contract admits (in the slice, if there is one) ran on both machines
    and agreed, the contract
    held on the model's JDK; "differ": some case disagreed; "partial": anything else (some case
    the model does not support, depends on the environment, ran out of fuel, or could not be
    run the harness's way). Only "agree" counts toward G2."""
    vs = {i: ran["verdicts"].get(i, "inconclusive") for i in ids}
    kinds = {}
    examples = {}
    for i, v in sorted(vs.items(), key=lambda kv: int(re.sub(r"\D", "", kv[0]) or 0)):
        k = v.split(":", 1)[0]
        kinds[k] = kinds.get(k, 0) + 1
        if k not in ("agree", "pre", "unsampled") and len(examples.setdefault(k, [])) < 3:
            examples[k].append({"case": i, "why": _stable(v.split(":", 1)[1] if ":" in v else v)[:300]})
    admitted = sum(n for k, n in kinds.items() if k not in ("pre", "unsampled"))
    if kinds.get("differ"):
        status = "differ"
    elif admitted and kinds.get("agree", 0) == admitted:
        status = "agree"
    else:
        status = "partial"
    return {"status": status, "version": ran["version"], "jvm2lean": ran["jvm2lean"], "jdk": ran["jdk"],
            "system": ran["system"], "cases": len(ids), "slice": ran.get("slice"), "admitted": admitted,
            "counts": dict(sorted(kinds.items())),
            "examples": examples}
