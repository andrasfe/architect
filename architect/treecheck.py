"""More checks of a finished tree against the original (DESIGN.md §17.11), used by check-tree.

  * suite: the original's own test suite, compiled against the tree alone and against the
    original jar, run with the framework jars the target pins (`test_libs`). Every test that
    passes on the original must pass on the tree, unless the target's `tests` names it with a
    reason. A test file that no longer compiles against the tree counts as failing.
  * differential: the root cases, perturbed (strings swapped for other strings the cases and
    the original's constants use, or cut, extended, prefixed with "-"; integers moved by one,
    to 0 or -1; booleans flipped; string array elements the same way), `differential_seeds`
    rounds with seeds from the run's. Each variant runs on the original and on the tree with
    the root oracles. A variant whose outcome the roots leave open (free) or that is outside
    their domain on the original (pre) is reported but does not fail; any other difference
    does. Only cases on entries that can reach code the tree changed are perturbed.

Both are deterministic: the same run, tree and target give the same variants and verdicts.
"""
import os
import random
import re
import shutil
import subprocess

from architect import architecture, canon, concerns, hotspot

VERSION = "treecheck-1"   # also seeds the perturbations: changing it redraws every variant
RUNNER = os.path.join(os.path.dirname(os.path.abspath(__file__)), "suite", "SuiteRunner.java")


# ---------------------------------------------------------------- the original's suite

def _javac(cp, out, srcs):
    os.makedirs(out, exist_ok=True)
    return subprocess.run(["javac", "-J-Duser.language=en", "-Xmaxerrs", "1000000", "-nowarn", "-g", "-encoding", "UTF-8",
                           "--release", "8", "-Xlint:-options",
                           "-cp", os.pathsep.join(cp), "-d", out] + srcs, capture_output=True, text=True)


def _compile_tests(tests_dir, cp, out):
    """Compile every test source; files javac rejects are left out and named. Returns
    (classes dir, [files that do not compile])."""
    srcs = sorted(os.path.join(dp, f) for dp, _, fs in os.walk(tests_dir) for f in fs if f.endswith(".java"))
    bad = set()
    for _ in range(20):
        shutil.rmtree(out, ignore_errors=True)
        r = _javac(cp, out, [s for s in srcs if s not in bad])
        if r.returncode == 0:
            return out, sorted(os.path.relpath(b, tests_dir).replace(os.sep, "/") for b in bad)
        hit = {m for m in re.findall(r"^(/[^:\n]+\.java):\d+: error", r.stdout + r.stderr, re.M) if m in srcs}
        if not hit - bad:
            raise hotspot.GateError("the original's tests do not compile:\n" + (r.stdout + r.stderr)[-3000:])
        bad |= hit
    raise hotspot.GateError("the original's tests do not compile after leaving out 20 rounds of files")


def _runner(cache, libs):
    key = canon.digest_obj([VERSION, canon.sha256_file(RUNNER), [canon.sha256_file(x) for x in libs],
                            hotspot.java_version()])[:16]
    d = os.path.join(cache, "suite-runner", key)
    if not os.path.exists(os.path.join(d, "SuiteRunner.class")):
        r = _javac(libs, d, [RUNNER])
        if r.returncode:
            raise hotspot.GateError("the suite runner does not compile against test_libs (JUnit 4 is needed):\n"
                                    + (r.stdout + r.stderr)[-2000:])
    return d


def _test_classes(classes_dir, tests_dir):
    acc = _access(classes_dir)
    out = []
    for c, fl in sorted(acc.items()):
        if "$" in c or not fl & 0x0001 or fl & 0x0600:      # public, not abstract or an interface
            continue
        if re.search(r"(Test|Tests|TestCase)$", c.rsplit(".", 1)[-1]):
            out.append(c)
    return out


def _access(classes_dir):
    import struct
    res = {}
    for dp, _, fs in os.walk(classes_dir):
        for f in fs:
            if not f.endswith(".class"):
                continue
            p = os.path.join(dp, f)
            with open(p, "rb") as h:
                b = h.read()
            # walk the constant pool to the access flags
            i, n = 10, struct.unpack(">H", b[8:10])[0]
            k = 1
            while k < n:
                tag = b[i]
                if tag == 1:
                    i += 3 + struct.unpack(">H", b[i + 1:i + 3])[0]
                elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
                    i += 5
                elif tag in (5, 6):
                    i += 9
                    k += 1
                elif tag in (7, 8, 16, 19, 20):
                    i += 3
                elif tag == 15:
                    i += 4
                else:
                    raise hotspot.GateError(f"{p}: unknown constant pool tag {tag}")
                k += 1
            res[os.path.relpath(p, classes_dir)[:-6].replace(os.sep, ".")] = struct.unpack(">H", b[i:i + 2])[0]
    return res


def _run_suite(cache, cp, classes, work):
    lst = os.path.join(work, "classes.txt")
    with open(lst, "w") as f:
        f.write("\n".join(classes) + "\n")
    out = os.path.join(work, "results.tsv")
    try:
        r = subprocess.run(["java", "-cp", os.pathsep.join(cp), "SuiteRunner", lst, out], capture_output=True, text=True,
                           timeout=3600)
        rc, log = r.returncode, (r.stdout + r.stderr)[-2000:]
    except subprocess.TimeoutExpired:
        rc, log = "timeout", "the suite did not finish within an hour"
    res = {}
    if os.path.exists(out):
        for line in canon.read_text(out).splitlines():
            v, c, m, x = (line.split("\t") + ["-"] * 4)[:4]
            res[f"{c}#{m}"] = v if v != "FAIL" else f"FAIL:{x}"
    seen = {k.split("#")[0] for k in res}
    return res, rc, log, sorted(set(classes) - seen)


def suite(run, ins, tree_classes, t, work):
    """The original's suite on the original and on the tree (module doc)."""
    import fnmatch
    if not ins.get("tests"):
        return {"status": "none", "why": "the run has no test_sources input"}
    if not t.get("test_libs"):
        return {"status": "not-run", "why": "the target names no test_libs (the original's test framework jars)"}
    libs = [hotspot.fetch(run.cache, x) for x in t["test_libs"]]
    runner = _runner(run.cache, libs)
    o_cls, o_uncompiled = _compile_tests(ins["tests"], [ins["jar"]] + libs, os.path.join(work, "tests-orig"))
    n_cls, uncompiled = _compile_tests(ins["tests"], [tree_classes] + libs, os.path.join(work, "tests-tree"))
    names = _test_classes(o_cls, ins["tests"])
    orig, o_rc, o_log, o_silent = _run_suite(run.cache, [runner, o_cls, ins["tests"], ins["jar"]] + libs, names, os.path.join(work, "tests-orig"))
    now, n_rc, n_log, _ = _run_suite(run.cache, [runner, n_cls, ins["tests"], tree_classes] + libs,
                     [c for c in names if os.path.exists(os.path.join(n_cls, c.replace(".", os.sep) + ".class"))],
                     os.path.join(work, "tests-tree"))
    excused = t.get("tests", {})

    def ok_excused(test):
        return any(fnmatch.fnmatchcase(test, p) or fnmatch.fnmatchcase(test.split("#")[0], p) for p in excused)
    passing = sorted(k for k, v in orig.items() if v == "PASS")
    broken = sorted(k for k in passing if now.get(k) != "PASS" and not ok_excused(k))
    excused_hits = sorted(k for k in passing if now.get(k) != "PASS" and ok_excused(k))
    problems = []
    if o_rc != 0 or not orig and names:
        problems.append(f"the suite did not run through on the original (exit {o_rc}): {o_log[-500:]}")
    if n_rc != 0:
        problems.append(f"the suite did not run through on the tree (exit {n_rc}): {n_log[-500:]}")
    if o_silent:
        problems.append(f"test classes with no result on the original: {o_silent[:5]}")
    return {"status": "fail" if broken or problems else "pass", "problems": problems, "classes": len(names),
            "uncompiled_on_original": o_uncompiled, "tests": len(orig), "passing_on_original": len(passing),
            "failing_on_original": sorted(k for k, v in orig.items() if v.startswith("FAIL")),
            "broken": [{"test": k, "now": now.get(k, "not run")} for k in broken],
            "excused": excused_hits, "uncompiled": uncompiled,
            "passing_on_tree": sum(1 for k in passing if now.get(k) == "PASS")}


# ---------------------------------------------------------------- differential

def _split_top(s):
    out, depth, cur = [], 0, ""
    for ch in s:
        if ch == "," and depth == 0:
            out.append(cur)
            cur = ""
            continue
        depth += ch == "{"
        depth -= ch == "}"
        cur += ch
    if cur:
        out.append(cur)
    return out


def _perturb(v, pool, rnd):
    """One argument changed, or None when it is of a kind not perturbed (objects, doubles)."""
    if v.startswith("S") or v == "N":
        s = hotspot.dec_value(v) if v != "N" else None
        choice = rnd.randrange(6)
        if choice == 0 or s is None:
            return rnd.choice(pool) if pool else hotspot.enc_str("")
        if choice == 1:
            return hotspot.enc_str(s[1:])
        if choice == 2:
            return hotspot.enc_str(s + (rnd.choice(s) if s else "a"))
        if choice == 3:
            return hotspot.enc_str("-" + s)
        if choice == 4:
            return hotspot.enc_str("")
        return "N"
    if v[:1] in "IJ" and re.fullmatch(r"[IJ]-?\d+", v):
        x = int(v[1:])
        return v[0] + str(rnd.choice([x + 1, x - 1, 0, -1]))
    if re.fullmatch(r"Z[01]", v):
        return "Z" + ("0" if v == "Z1" else "1")
    m = re.fullmatch(r"V(\[*Ljava/lang/String;)\{(.*)\}", v)
    if m:
        items = _split_top(m.group(2)) if m.group(2) else []
        k = rnd.randrange(3)
        if k == 0 and items:
            i = rnd.randrange(len(items))
            items[i] = _perturb(items[i], pool, rnd) or items[i]
        elif k == 1 and items:
            del items[rnd.randrange(len(items))]
        else:
            items.insert(rnd.randrange(len(items) + 1), rnd.choice(pool) if pool else hotspot.enc_str("-"))
        return "V" + m.group(1) + "{" + ",".join(items) + "}"
    return None


def show(v):
    """An encoded argument as a person reads it: strings quoted, string arrays as lists."""
    m = re.fullmatch(r"V\[*Ljava/lang/String;\{(.*)\}", v)
    if m:
        return "[" + ", ".join(show(x) for x in (_split_top(m.group(1)) if m.group(1) else [])) + "]"
    if v == "N":
        return "null"
    if re.fullmatch(r"S(?:[0-9a-f]{4})*", v):
        return '"' + hotspot.dec_value(v) + '"'
    if re.fullmatch(r"[IJ]-?\d+", v):
        return v[1:]
    return v


def _string_pool(cases, sources):
    """Strings the root cases pass, and the string literals of the original's sources."""
    from architect import assemble
    pool = set()
    for c in cases:
        for v in c[2:]:
            if re.fullmatch(r"S(?:[0-9a-f]{4})*", v):
                pool.add(v)
            for inner in re.findall(r"(?<![0-9a-fA-Z])S(?:[0-9a-f]{4})+", v):
                pool.add(inner)
    for dp, _, fs in os.walk(sources):
        for f in sorted(fs):
            if f.endswith(".java"):
                text = canon.read_text(os.path.join(dp, f))
                for m in re.finditer(r'"((?:[^"\\\n]|\\.)*)"', text):
                    lit = m.group(1)
                    if len(lit) <= 40 and "\\" not in lit:
                        pool.add(hotspot.enc_str(lit))
    return sorted(pool)


def changed_entries(run, ins, tree_classes, entries):
    """Entries whose closure on the original runs a method that the tree changed or removed:
    its bytecode listing (constants, slots and owners included) compared with the original
    recompiled by this javac."""
    from architect import machine
    o = concerns.index(run.cache, ins["classes"])
    base = machine.recompiled(run, ins)(sorted({architecture.top(c) for c in o}))
    n = concerns.index(run.cache, tree_classes)
    changed = set()
    for c, v in o.items():
        if not os.path.exists(os.path.join(base, c.replace(".", os.sep) + ".class")):
            changed |= {f"{c}.{sig}" for sig in v["methods"]}
            continue
        bc = architecture._code(run.cache, base, c)
        nc = architecture._code(run.cache, tree_classes, c) if c in n else {}
        for sig in v["methods"]:
            if sig not in nc or bc.get(sig) != nc[sig]:
                changed.add(f"{c}.{sig}")
    subs, memo = architecture._subtypes(o), {}
    return {e for e in entries if concerns.split_mid(e)[0] in o and
            architecture.closure(o, subs, [e], memo) & changed}


NOT_RUN = "FAIL:not run (an earlier case did not terminate)"
HANG = "FAIL:did not terminate"


def _run_all(cache, cp, cases, ocls, tag, obs, restarts=50):
    """run_cases, run again from the case after one that did not terminate (the harness stops
    there), up to `restarts` times; what is still not run keeps its "not run" verdict."""
    res = dict(hotspot.run_cases(cache, cp, cases, ocls, tag, obs))
    for _ in range(restarts):
        rest = [c for c in cases if res[c[0]][3:4] == (NOT_RUN,)]
        if not rest:
            break
        res.update(hotspot.run_cases(cache, cp, rest, ocls, tag, obs))
    return res


def differential(run, ins, odir, tree_classes, groups, seeds, obs, reach=None, tree_cp=None, tag="diff"):
    """Perturbed root cases on the original and the tree (module doc). `reach`: the entries to
    perturb (default: those reaching code the tree changed); `tree_cp`: the classpath of the
    version compared (default: the tree's classes alone)."""
    if not seeds:
        return {"status": "skipped", "variants": 0}
    allc = [c for _, cs, _ in groups for c in cs]
    if reach is None:
        reach = changed_entries(run, ins, tree_classes, sorted({c[1] for c in allc}))
    pool = _string_pool(allc, ins["sources"])
    totals = {"variants": 0, "free": 0, "outside": 0, "differences": 0, "hangs": 0, "not_run": 0}
    examples, outside = [], []
    for k in range(1, seeds + 1):
        for gi, (ocls, cs, name) in enumerate(groups):
            rnd = random.Random(f"{run.config['seed']}:{VERSION}:{k}:{name}")
            seen, var = set(), []
            for c in cs:
                if c[1] not in reach:
                    continue
                args = list(c[2:])
                idx = [i for i, v in enumerate(args) if _perturb(v, pool, random.Random(0)) is not None]
                if not idx:
                    continue
                i = rnd.choice(idx)
                args[i] = _perturb(args[i], pool, rnd)
                key = (c[1], tuple(args))
                if key in seen:
                    continue
                seen.add(key)
                var.append([f"c{len(var)}", c[1]] + args)
            if not var:
                continue
            a = _run_all(run.cache, [odir, ins["jar"]], var, ocls, "diff", obs)
            b = _run_all(run.cache, [odir] + (tree_cp or [tree_classes]), var, ocls, tag, obs)
            totals["variants"] += len(var)
            for c in var:
                x, y = a.get(c[0]), b.get(c[0])
                vx, vy = (x[3] if len(x) > 3 else ""), (y[3] if len(y) > 3 else "")
                if NOT_RUN in (vx, vy):
                    totals["not_run"] += 1
                    continue
                if vx.startswith(HANG) and vy.startswith(HANG):
                    totals["hangs"] += 1          # both versions loop: the same behaviour
                    continue
                if hotspot.free(x, y):
                    totals["free"] += 1
                    continue
                if x[:3] == y[:3]:
                    continue
                d = {"entry": c[1], "args": [show(v) for v in c[2:]],
                     "original": [str(hotspot.dec_value(x[1])), x[0], x[2]], "tree": [str(hotspot.dec_value(y[1])), y[0], y[2]]}
                if vx == "pre":
                    totals["outside"] += 1
                    if len(outside) < 5:
                        outside.append(d)
                else:
                    totals["differences"] += 1
                    if len(examples) < 10:
                        examples.append(d)
    return dict(totals, status="fail" if totals["differences"] or totals["not_run"] else "pass", seeds=seeds,
                entries_reaching_changes=len(reach), examples=examples, outside_examples=outside)


# ---------------------------------------------------------------- negative control

def changed_methods(run, ins, tree_classes):
    """Methods of the tree that are new or whose bytecode differs from the original
    recompiled by this javac (the code the tree's checks have to vouch for)."""
    from architect import machine
    n = concerns.index(run.cache, tree_classes)
    o = concerns.index(run.cache, ins["classes"])
    base = machine.recompiled(run, ins)(sorted({architecture.top(c) for c in o}))
    out = set()
    for c, v in n.items():
        if c not in o or not os.path.exists(os.path.join(base, c.replace(".", os.sep) + ".class")):
            out |= {f"{c}.{sig}" for sig in v["methods"]}
            continue
        bc = architecture._code(run.cache, base, c)
        nc = architecture._code(run.cache, tree_classes, c)
        out |= {f"{c}.{sig}" for sig in v["methods"] if bc.get(sig) != nc.get(sig)}
    return out


def _tree_digest(d):
    return canon.digest_obj(sorted([os.path.relpath(os.path.join(dp, f), d), canon.sha256_file(os.path.join(dp, f))]
                                   for dp, _, fs in os.walk(d) for f in fs))


def negative_control(run, ins, odir, tree_dir, tree_classes, groups, tree_now, tree_failing, seeds, obs, n=3):
    """Plant bugs in the tree's own new or changed code and check that the tree's checks catch
    them (§17.13): a self-test of check-tree, since a check that cannot fail proves nothing.
    Sites are operators on source lines of the changed or new methods that root entries reach
    (adequacy.sites), drawn with the run's seed; changed methods no root reaches cannot be
    vouched for by these checks and are counted (`unreached`) instead; each mutant is the tree
    with that one token swapped. It is caught when a root fails that passes on the tree
    (`tree_failing` aside), or a root case's outcome differs from the tree's own (`tree_now`),
    or else when a perturbed case (`seeds` rounds) differs from the original. Outcomes outside
    the roots' domain never count. Fails when no viable mutant is caught, or none of the
    sites compiles, or the tree changed code and no root reaches any of it; the uncaught ones
    are listed (an equivalent mutant can survive, so one survivor alone is not a failure).
    Skipped only when the tree changed no method."""
    from architect import adequacy, assemble, machine
    if n <= 0:
        return {"status": "skipped", "planted": 0}
    src = os.path.join(tree_dir, assemble.SRC)
    ix = concerns.index(run.cache, tree_classes)
    subs, memo = architecture._subtypes(ix), {}
    changed = changed_methods(run, ins, tree_classes)
    entries = sorted({c[1] for _, cs, _ in groups for c in cs})
    by_method = {}
    for e in entries:
        if concerns.split_mid(e)[0] in ix:
            for x in architecture.closure(ix, subs, [e], memo) & changed:
                by_method.setdefault(x, set()).add(e)
    lines, ranges = {}, {}
    for mid in sorted(by_method):
        c, sig = concerns.split_mid(mid)
        if c not in ranges:
            ranges[c] = assemble.line_ranges(tree_classes, c)
        if sig in ranges[c]:
            rel = architecture.top(c).replace(".", "/") + ".java"
            lo, hi = ranges[c][sig]
            for ln in range(lo, hi + 1):
                lines.setdefault(rel, {}).setdefault(ln, set()).add(mid)
    sites, texts = [], {}
    for rel in sorted(lines):
        p = os.path.join(src, rel)
        if os.path.exists(p):
            texts[rel] = canon.read_text(p)
            sites += [(rel, off, a, b) for off, a, b in adequacy.sites(texts[rel], lines[rel])]
    rnd = random.Random(f"{run.config['seed']}:{VERSION}:negative-control")
    rnd.shuffle(sites)
    roots = run.roots()
    tdig = _tree_digest(tree_classes)
    out, tried = [], 0
    for rel, off, a, b in sites:
        if len(out) >= n or tried >= 10 * n:
            break
        tried += 1
        text = texts[rel]
        mtext = text[:off] + b + text[off + len(a):]
        key = canon.digest_obj([VERSION, "neg", rel, mtext, hotspot.java_version(),
                                tdig])[:20]
        mdir = os.path.join(run.cache, "negative-control", key)
        if not os.path.isdir(mdir):
            tmp = f"{mdir}.part{os.getpid()}"
            shutil.rmtree(tmp, ignore_errors=True)
            s = os.path.join(tmp, "src", rel)
            os.makedirs(os.path.dirname(s))
            with open(s, "w", encoding="utf-8", newline="\n") as f:
                f.write(mtext)
            r = _javac([tree_classes], os.path.join(tmp, "classes"), [s])
            if r.returncode:
                os.makedirs(os.path.join(tmp, "stillborn"))
            try:
                os.replace(tmp, mdir)
            except OSError:
                shutil.rmtree(tmp, ignore_errors=True)
        if os.path.isdir(os.path.join(mdir, "stillborn")):
            continue
        mcls = os.path.join(mdir, "classes")
        ln = text.count("\n", 0, off) + 1
        reach = set().union(*(by_method[m] for m in lines[rel][ln]))
        rec = {"file": rel, "line": ln, "from": a, "to": b, "code": text.splitlines()[ln - 1].strip()[:160]}
        now, cases, gen = {}, [], {}
        for ocls, cs, name in groups:
            mine = cs if any(c[1] in reach for c in cs) else []
            gen[ocls, name.split("@")[0]] = mine
            if mine:
                cases += mine
                now.update(hotspot.run_cases(run.cache, [odir, mcls, tree_classes], mine, ocls, "neg", obs))
        failing = []
        for rid, st in sorted(roots["statements"].items(), key=lambda kv: (len(kv[0]), kv[0])):
            cs = [c for c in gen.get((st.get("oracle_class", roots["oracle_class"]), machine.stmt_cases(st)), [])
                  if c[1] in st["entries"]]
            if rid not in tree_failing and cs and \
                    hotspot.summarize(cs, {c[0]: now[c[0]] for c in cs}, run.config["seed"], rid)["status"] != "pass":
                failing.append(rid)
        cmp = hotspot.compare(cases, {c[0]: tree_now[c[0]] for c in cases}, now)
        if failing:
            rec["caught_by"], rec["roots"] = "roots", failing
        elif cmp["status"] != "same":
            rec["caught_by"] = "comparison"
        else:
            d = differential(run, ins, odir, mcls, groups, seeds, obs, reach=reach, tree_cp=[mcls, tree_classes],
                             tag="neg-diff") if seeds and reach else {"differences": 0}
            rec["caught_by"] = "differential" if d["differences"] else None
        out.append(rec)
    caught = [r for r in out if r["caught_by"]]
    # skipped: nothing changed, or the reached changed code has no operator to swap
    status = "skipped" if not changed or (by_method and not sites) else ("pass" if caught else "fail")
    return {"status": status, "planted": len(out), "caught": len(caught), "sites": len(sites),
            "changed": len(changed), "unreached": len(changed) - len(by_method),
            "uncaught": [r for r in out if not r["caught_by"]], "mutants": out}
