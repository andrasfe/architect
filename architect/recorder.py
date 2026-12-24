"""Recorded cases (DESIGN.md §17.15): calls a program really makes at given methods, turned into
cases the harness can run again on any version.

Record.java runs a program under the debugger and writes every recorded call with where each
object passed came from. `cases` slices that log: for each recorded call at an entry, the
earlier calls that built or changed the objects it uses (and earlier static calls on the same
classes, whose static state it may read) form a script (Scripts.java), and the case passes
Y<script>.<step> in place of each object. A case whose objects came from somewhere the log
does not show (the caller's own subclass, a JDK object, an array of objects) is dropped and
counted by reason. Pure functions of the log; the log is cached by its inputs.

Uses: the calls the original's own tests make at the boundary (`from_suite`, run by
check-tree), and reuse variants: the same call made twice on the same objects (`reuse`).
"""
import collections
import os
import shutil
import subprocess

from architect import canon, hotspot

VERSION = "recorder-2"   # (the recording; cases() is recomputed from it)
MAX_STEPS = 300           # a longer script is dropped ("long")
MAX_CASES = 20000
JDK = ("java.", "javax.", "jdk.", "sun.", "com.sun.")
# JDK objects a test may build and pass (their calls from the test are recorded too)
JDK_CALLS = (("java.util.Properties", "<init>*"),
             ("java.util.Properties", "setProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Object;"),
             ("java.util.Properties", "put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),
             ("java.io.ByteArrayInputStream", "<init>*"), ("java.io.ByteArrayOutputStream", "<init>*"))


def _dir_digest(d):
    if os.path.isfile(d):
        return canon.sha256_file(d)
    return canon.digest_obj(sorted([os.path.relpath(os.path.join(dp, f), d), canon.sha256_file(os.path.join(dp, f))]
                                   for dp, _, fs in os.walk(d) for f in fs))


OUT = "{out}"     # an argument naming a file the program writes: a fresh path, not part of the key


def arg_key(args):
    """The cache key of a program's arguments: input files by content, OUT placeholders as such."""
    return [x if x == OUT else _dir_digest(x) if os.path.exists(x) else x for x in args]


def record(cache, spec, classpath, main, args, timeout=int(os.environ.get("ARCHITECT_RECORD_TIMEOUT", 3600))):
    """Run `main args` on `classpath` under Record.java with `spec` (lines of tab-separated
    directives); returns the log lines. An argument OUT is a file the program writes (given a
    fresh path in the cache entry). Cached by the harness, spec, classpath contents and the
    other arguments (files by content)."""
    harness = hotspot.compile_harness(cache)
    stamp = canon.load(os.path.join(harness, ".stamp.json"))["digest"]
    key = canon.digest_obj([VERSION, stamp, spec, [_dir_digest(c) for c in classpath], main,
                            arg_key(args), hotspot.java_version()])[:20]
    d = os.path.join(cache, "recorded", key)
    args = [os.path.join(d, "program-out") if x == OUT else x for x in args]
    out = os.path.join(d, "calls.tsv")
    if not os.path.exists(out):
        os.makedirs(d, exist_ok=True)
        sf = os.path.join(d, "spec.tsv")
        with open(sf, "w", encoding="utf-8", newline="\n") as f:
            f.write("\n".join("\t".join(x) for x in spec) + "\n")
        try:
            r = subprocess.run(["java", "-cp", harness, "architect.harness.Record", sf, out + ".part",
                                os.pathsep.join([harness] + list(classpath)), main] + list(args),
                               capture_output=True, text=True, timeout=timeout)
        except subprocess.TimeoutExpired:
            raise hotspot.GateError(f"recording did not finish within {timeout} s")
        if r.returncode == 3:
            raise hotspot.GateError("recording stopped: a recorded case did not terminate")
        if r.returncode:
            raise hotspot.GateError("recorder failed:\n" + hotspot._quiet(r.stdout + r.stderr)[-3000:])
        os.replace(out + ".part", out)
    return canon.read_text(out).splitlines()


def _elems(tok):
    from architect import treecheck
    body = tok[tok.index("{") + 1:-1]
    return treecheck._split_top(body) if body else []


def _objs(toks):
    """Objects (by identity) among tokens; an object array's elements count."""
    out = set()
    for t in toks:
        if t.startswith("@"):
            out.add(t)
        elif t.startswith("L"):
            out |= {x for x in _elems(t) if x.startswith("@")}
    return out


def _owner(entry):
    return entry[:entry.rindex(".", 0, entry.index("("))]


def _cls(tok):
    return tok.split(":", 1)[1]


def cases(lines, entries, statics=None, max_steps=MAX_STEPS, steps=None, expect=None):
    """(rows, scripts, dropped): rows [entry, arg...] with Y references, scripts {sid: [steps]},
    dropped {reason: count}. `entries`: the methods a case may call; `statics`: the methods that
    are static (where the call or a step is static, the static calls on its class since the
    mark before that call, i.e. within one test, up to the recorded call, are steps too).
    `steps`: the methods a script step may call (None: any). `expect`, a dict, gets each row's
    recorded result where it is a value (not an object), so a replay can be checked against it.
    Objects keep their identity across marks: a test class's fields may be built before its
    test starts. An object an oracle provided (a K line) becomes a step "=" of its K name."""
    log, seg, cut = [], 0, 0
    for line in lines:
        f = line.split("\t")
        if f[0] == "T":
            cut += 1
        elif f[0] == "M":
            seg += 1
        elif f[0] == "K":
            log.append({"n": -1, "entry": "=", "toks": [f[2]], "result": f[1], "seg": seg})
        elif f[0] == "C":
            log.append({"n": int(f[1]), "entry": f[2], "toks": f[3:], "result": None, "seg": seg})
        elif f[0] == "R":
            for s in reversed(log):
                if s["n"] == int(f[1]):
                    s["result"] = f[2] if len(f) > 2 else None
                    break
    statics = set(statics or ())
    by_obj, by_owner = collections.defaultdict(list), collections.defaultdict(list)
    for i, s in enumerate(log):
        for x in _touches(s):
            by_obj[x].append(i)
        if s["entry"] in statics:
            by_owner[s["seg"], _owner(s["entry"])].append(i)
    rows, scripts, dropped, seen = [], {}, collections.Counter(), set()
    if cut:
        dropped["tests cut off after their first calls (Record.java max_calls)"] = cut
    for ti, t in enumerate(log):
        if t["entry"] not in entries or "<init>" in t["entry"]:
            continue
        if len(rows) >= MAX_CASES:
            dropped["beyond the first %d cases" % MAX_CASES] += 1
            continue
        long_before = dropped["long"]
        row = _case(log, ti, statics, by_obj, by_owner, max_steps, scripts, dropped, steps)
        if row is None and dropped["long"] > long_before and t["entry"] in statics:
            # too long only through the class's earlier static calls: the call alone, on the
            # objects it uses. Still a sound case (its outcome is the original's on the same
            # script); it only no longer replays the test's static history
            alone = _case(log, ti, (), by_obj, {}, max_steps, scripts, dropped, steps)
            if alone is not None:
                dropped["long"] -= 1
                dropped["static history left out (long)"] += 1
                row = alone
        if row and tuple(row) not in seen:
            seen.add(tuple(row))
            rows.append(row)
            r = t["result"]
            if expect is not None and r and r != "-" and r[0] not in "@L?":
                expect[tuple(row)] = r
    return rows, scripts, dict(sorted(dropped.items()))


def _touches(s):
    return _objs(s["toks"] + ([s["result"]] if s["result"] else []))


def _case(log, ti, statics, by_obj, by_owner, max_steps, scripts, dropped, allowed=None):
    t = log[ti]
    if any(x.startswith("?") or x.startswith("L") for x in t["toks"]):
        dropped["unencodable argument"] += 1
        return None
    take, done_o, done_w = set(), set(), set()
    todo_o = list(_objs(t["toks"]))
    todo_w = [(t["seg"], _owner(t["entry"]))] if t["entry"] in statics else []
    while todo_o or todo_w:
        new = []
        while todo_o:
            x = todo_o.pop()
            if x not in done_o:
                done_o.add(x)
                new += [i for i in by_obj.get(x, ()) if i < ti]
        while todo_w:
            w = todo_w.pop()
            if w not in done_w:
                done_w.add(w)
                new += [i for i in by_owner.get(w, ()) if i < ti]
        for i in new:
            if i not in take:
                take.add(i)
                if len(take) > max_steps:
                    dropped["long"] += 1
                    return None
                s = log[i]
                todo_o += [x for x in _touches(s) if x not in done_o]
                if s["entry"] in statics:
                    todo_w.append((s["seg"], _owner(s["entry"])))
    steps = [log[i] for i in sorted(take)]
    origin, out = {}, []
    for j, s in enumerate(steps):
        if any(x.startswith("?") or x.startswith("L") for x in s["toks"]):
            dropped["unencodable argument"] += 1
            return None
        if allowed is not None and s["entry"] != "=" and s["entry"] not in allowed \
                and s["entry"].split("(")[0] not in allowed:
            dropped["a step outside the published API"] += 1
            return None
        ctor = "<init>" in s["entry"]
        args = s["toks"][1:] if ctor else s["toks"]
        for x in _objs(args):
            if x not in origin:
                dropped["object of unknown origin: " + _cls(x)] += 1
                return None
        made = s["toks"][0] if ctor else s["result"]
        if ctor and _cls(made) != _owner(s["entry"]):
            # the caller's own subclass: constructed here as its superclass, so not rebuilt
            pass
        elif made and made.startswith("@") and made not in origin:
            origin[made] = str(j)
        elif made and made.startswith("L"):
            for k, x in enumerate(_elems(made)):
                if x.startswith("@") and x not in origin:
                    origin[x] = f"{j}[{k}]"
        out.append([s["entry"]] + [f"R{origin[x]}" if x.startswith("@") else x for x in args])
    for x in _objs(t["toks"]):
        if x not in origin:
            dropped["object of unknown origin: " + _cls(x)] += 1
            return None
    if not out:
        return [t["entry"]] + t["toks"]
    sid = canon.digest_obj(out)[:16]
    scripts[sid] = out
    return [t["entry"]] + [f"Y{sid}.{origin[x]}" if x.startswith("@") else x for x in t["toks"]]


def reuse(rows, scripts):
    """The same call made twice on the same objects: for each case with a Y argument, a script
    that runs the case's call once more as its last step, and the case again on it."""
    out = []
    for row in rows:
        refs = [a for a in row[1:] if a.startswith("Y")]
        if not refs:
            continue
        sid = refs[0][1:].split(".", 1)[0]
        if any(a[1:].split(".", 1)[0] != sid for a in refs):
            continue
        steps = scripts[sid] + [[row[0]] + [f"R{a.split('.', 1)[1]}" if a.startswith("Y") else a for a in row[1:]]]
        nsid = canon.digest_obj(steps)[:16]
        scripts[nsid] = steps
        out.append([row[0]] + [f"Y{nsid}.{a.split('.', 1)[1]}" if a.startswith("Y") else a for a in row[1:]])
    return out


def reuse_x(rows, scripts):
    """Reuse for cases built from an oracle's X objects: the X arguments become steps "=" of a
    script, the call runs once there, and the case makes it again on the same objects."""
    out = []
    for row in rows:
        xs = [i for i, a in enumerate(row[1:]) if a.startswith("X")]
        if not xs:
            continue
        steps, ref = [], {}
        for i in xs:
            ref[i] = len(steps)
            steps.append(["=", row[1 + i]])
        steps.append([row[0]] + [f"R{ref[i]}" if i in ref else a for i, a in enumerate(row[1:])])
        sid = canon.digest_obj(steps)[:16]
        scripts[sid] = steps
        out.append([row[0]] + [f"Y{sid}.{ref[i]}" if i in ref else a for i, a in enumerate(row[1:])])
    return out


def write_scripts(path, scripts):
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        for sid in sorted(scripts):
            for j, s in enumerate(scripts[sid]):
                f.write("\t".join([sid, str(j)] + s) + "\n")
    return path


def from_suite(run, ins, t, work, entries=None, calls=None):
    """The calls the original's own tests make at the boundary (or at `entries`), as cases
    (module doc). None when the run has no tests or the target names no test_libs. With
    `calls` (a directory of JUnit test sources written for the wave, DESIGN.md §17.21), those
    tests are run on the original instead of the original's own."""
    from architect import concerns, treecheck
    src = calls or ins.get("tests")
    if not src or not t.get("test_libs"):
        return None
    libs = [hotspot.fetch(run.cache, x) for x in t["test_libs"]]
    runner = treecheck._runner(run.cache, libs)
    tdir, _ = treecheck._compile_tests(src, [ins["jar"]] + libs, os.path.join(work, "rec-tests"))
    names = treecheck._test_classes(tdir, src)
    if calls and not names:
        raise hotspot.GateError(f"{calls}: no JUnit test class compiled (each must compile against the original)")
    lst = os.path.join(work, "rec-classes.txt")
    with open(lst, "w") as f:
        f.write("\n".join(names) + "\n")
    entries = list(run.boundary()["entries"] if entries is None else entries)
    ix = concerns.index(run.cache, ins["classes"])
    # every method of the original's classes a test calls is recorded (a script step may be
    # any of them, e.g. OptionBuilder.withLongOpt); cases are made for boundary entries only
    spec = [["call", c, "*"] for c in sorted(ix)]
    spec += [["call", c, m] for c, m in JDK_CALLS]
    spec += [["lib", c] for c in sorted({c.split("$")[0] for c in ix})] + [["lib", p] for p in JDK]
    # every class's static fields may hold an object passed: the same spec, and so one recording,
    # serves every wave of a run
    spec += [["owner", c] for c in sorted(c for c in ix if "$" not in c)]
    spec += [["mark", "SuiteRunner", "started"]]
    lines = record(run.cache, spec, [runner, tdir, src, ins["jar"]] + libs, "SuiteRunner", [lst, OUT])
    statics = {f"{c}.{m}" for c, v in ix.items() for m, x in v["methods"].items() if "static" in x["flags"]}
    # a step may call what the tree keeps: the original's public and protected members (gate
    # api), not a dropped entry; a case calls a kept boundary entry
    dropped_api = set(t.get("drop_api", {}))
    published = {f"{c}.{m}" for c, v in ix.items() for m, x in v["methods"].items()
                 if {"public", "protected"} & set(x["flags"])} - dropped_api
    published |= {f"{c}.{m}" for c, m in JDK_CALLS if m != "<init>*"}
    published |= {f"{c}.<init>" for c, m in JDK_CALLS if m == "<init>*"}      # any constructor of these
    rows, scripts, dropped = cases(lines, set(entries) - dropped_api, statics, steps=published)
    return {"rows": rows, "scripts": scripts, "dropped": dropped, "calls": sum(1 for x in lines if x.startswith("C\t"))}

