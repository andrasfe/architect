"""How much of the original's behaviour the roots pin down: seeded source mutants (DESIGN.md §17.9).

A root statement is only as good as the cases and oracles behind it. Mutation testing measures
that, without any judgment: change the original in one small place, run the root cases, and see
whether anything notices. `architect adequacy` does this deterministically:

  1. Sites. Every operator in the source lines of methods some root entry can run (class
     hierarchy closure from the boundary entries, as gate architecture computes it):
     relational boundaries (< <=, > >=), negated equality (== !=), && ||, arithmetic
     (+ -, * /, %), ++ --, and true false. Only code characters count (code_mask): nothing in
     strings or comments.
  2. Sample. The sites are sorted and a fixed number are drawn with the run's seed.
  3. Mutants. Each is the original file with that one token replaced, compiled alone against
     the original jar (javac --release 8). One that does not compile is stillborn and not
     counted. Each file is also recompiled unchanged first (the control): if the control
     itself changes any outcome, that file's mutants are not counted.
  4. Kill. The mutant's class files go in front of the original jar, and the root cases whose
     entries can reach the mutated method run with the root oracles. A mutant is killed by
     the oracles when some root statement fails, killed by the comparison when only the
     comparison with the original (§5.6) sees a difference, and survives otherwise.

With `probe` seeds, each survivor is then run against perturbed root cases on the entries that
reach the mutated method (treecheck.differential). One that a perturbed case tells apart is
"killed-by-probe": the roots miss it, but it is not equivalent, and the example says which
input to add. It does not count toward the kill rate, which measures the roots.

A survivor is a prompt to add a case or tighten an oracle, never evidence that the code is
redundant (§17.7): it can also be an equivalent mutant, which no tool can decide in general.
Mutant class files are cached by content, so a second run only runs what changed.
"""
import os
import random
import re
import subprocess

from architect import architecture, assemble, canon, concerns, hotspot

VERSION = "adequacy-1"
LIMIT = 150

SWAP = {"==": "!=", "!=": "==", "<": "<=", "<=": "<", ">": ">=", ">=": ">",
        "&&": "||", "||": "&&", "+": "-", "-": "+", "*": "/", "/": "*", "%": "*",
        "++": "--", "--": "++", "true": "false", "false": "true"}
TOKEN = re.compile(r">>>=|>>=|<<=|>>>|>>|<<|->|\+\+|--|&&|\|\||==|!=|<=|>=|\+=|-=|\*=|/=|%=|&=|\|=|\^="
                   r"|[<>+\-*/%]|\btrue\b|\bfalse\b")


line_ranges = assemble.line_ranges


def sites(text, lines):
    """[(offset, old, new)] of mutable tokens in code on the given 1-based lines."""
    mask = assemble.code_mask(text)
    starts = assemble._line_starts(text)
    code = "".join(c if m else " " for c, m in zip(text, mask))
    out = []
    for ln in sorted(lines):
        if ln - 1 >= len(starts):
            continue
        a = starts[ln - 1]
        b = starts[ln] if ln < len(starts) else len(text)
        line = code[a:b]
        if re.search(r"\bstatic\s+final\b[^;(]*=", line):
            continue          # a constant's initializer: javac inlines it into other classes
        generic = 0
        for m in TOKEN.finditer(code, a, b):
            t, i, j = m.group(0), m.start(), m.end()
            before = code[a:i].rstrip()[-1:]
            after = code[j:b].lstrip()[:1]
            if t == "<" and (before.isalnum() or before == "_") and code[j:j + 1] and \
                    (code[j:j + 1].isupper() or code[j:j + 1] in "?>"):
                generic += 1          # a type argument list, not a comparison
                continue
            if t in (">", ">>", ">>>") and generic:
                generic = max(0, generic - len(t))
                continue
            if t == "+" and (text[a:i].rstrip()[-1:] == '"' or text[j:b].lstrip()[:1] == '"'):
                continue              # string concatenation
            if t in SWAP:
                out.append((i, t, SWAP[t]))
    return out


def _compile(cache, jar, rel, text):
    """Compile one source file alone against the original jar; cached by content. Returns the
    class directory, or None when it does not compile."""
    key = canon.digest_obj([VERSION, canon.sha256_file(jar), rel, text, hotspot.java_version()])[:20]
    d = os.path.join(cache, "adequacy", key)
    done = os.path.join(d, ".result")
    with canon.building(cache, d):          # two runs that share a cache: the second waits and reads the first one's result
        if not os.path.exists(done):
            src = os.path.join(d, "src", rel)
            os.makedirs(os.path.dirname(src), exist_ok=True)
            with open(src, "w", encoding="utf-8", newline="\n") as f:
                f.write(text)
            r = subprocess.run(["javac", "-nowarn", "-g", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options",
                                "-cp", jar, "-d", os.path.join(d, "classes"), src], capture_output=True, text=True)
            with open(done, "w") as f:
                f.write("ok" if r.returncode == 0 else "stillborn")
        return os.path.join(d, "classes") if canon.read_text(done) == "ok" else None


def run(run_, limit=LIMIT, probe=0):
    """`architect adequacy` (module doc). Read-only: nothing is logged."""
    from architect import machine
    ins = machine.inputs(run_)
    roots = run_.roots()
    ix = concerns.index(run_.cache, ins["classes"])
    subs, memo = architecture._subtypes(ix), {}
    entries = sorted({e for s in roots["statements"].values() for e in s["entries"]})
    reach = {e: architecture.closure(ix, subs, [e], memo) for e in entries if concerns.split_mid(e)[0] in ix}
    by_method = {}
    for e, ms in reach.items():
        for x in ms:
            by_method.setdefault(x, set()).add(e)
    # source lines of every reachable method, per top-level source file
    ranges, files = {}, {}
    for mid in sorted(by_method):
        c, sig = concerns.split_mid(mid)
        if c not in ranges:
            ranges[c] = line_ranges(ins["classes"], c)
        if sig in ranges[c]:
            rel = architecture.top(c).replace(".", "/") + ".java"
            lo, hi = ranges[c][sig]
            for ln in range(lo, hi + 1):
                files.setdefault(rel, {}).setdefault(ln, set()).add(mid)
    all_sites = []
    texts = {}
    for rel in sorted(files):
        p = os.path.join(ins["sources"], rel)
        if not os.path.exists(p):
            continue
        texts[rel] = canon.read_text(p)
        for off, old, new in sites(texts[rel], files[rel]):
            ln = texts[rel].count("\n", 0, off) + 1
            all_sites.append((rel, off, old, new, ln))
    rnd = random.Random(f"{run_.config['seed']}:{VERSION}")
    chosen = sorted(rnd.sample(all_sites, min(limit, len(all_sites))))

    odir = machine._root_oracle(run_, ins)
    obs = machine.observers(run_)
    groups = machine._root_cases(run_)
    orig = {}
    for ocls, cs, _ in groups:
        orig.update(hotspot.run_cases(run_.cache, [odir, ins["jar"]], cs, ocls, "roots", obs))

    def outcome(classes, reach_entries):
        """(failing roots, comparison) of every case group that has a case on an entry in
        reach_entries. Whole groups, exactly as the baseline ran them: cases share static
        state in one JVM, and code reached through JDK callbacks or observers is invisible to
        the static closure."""
        now, cases, gen = {}, [], {}
        for ocls, cs, name in groups:
            mine = cs if any(c[1] in reach_entries for c in cs) else []
            gen[ocls, name.split("@")[0]] = mine
            if mine:
                cases += mine
                now.update(hotspot.run_mutant(run_.cache, [odir, classes, ins["jar"]], mine, ocls, "mutant", obs))
        failing = []
        for rid, st in sorted(roots["statements"].items(), key=lambda kv: (len(kv[0]), kv[0])):
            cs = [c for c in gen.get((st.get("oracle_class", roots["oracle_class"]), machine.stmt_cases(st)), [])
                  if c[1] in st["entries"]]
            if not cs:
                continue
            s = hotspot.summarize(cs, {c[0]: now[c[0]] for c in cs}, run_.config["seed"], rid)
            if s["status"] != "pass":
                failing.append(rid)
        cmp = hotspot.compare(cases, {c[0]: orig[c[0]] for c in cases}, now)
        return failing, cmp, len(cases)

    controls, results = {}, []
    for rel, off, old, new, ln in chosen:
        text = texts[rel]
        mids = files[rel][ln]
        reach_entries = set().union(*(by_method[m] for m in mids))
        if rel not in controls:
            cdir = _compile(run_.cache, ins["jar"], rel, text)
            if cdir is None:
                controls[rel] = "does not compile alone"
            else:
                allr = set().union(*(by_method[m] for lns in files[rel].values() for m in lns))
                f, cmp, _ = outcome(cdir, allr)
                controls[rel] = "ok" if not f and cmp["status"] == "same" else "recompiled original differs"
        rec = {"file": rel, "line": ln, "column": off - text.rfind("\n", 0, off), "from": old, "to": new,
               "methods": sorted(mids), "code": text.splitlines()[ln - 1].strip()[:160]}
        if controls[rel] != "ok":
            rec["status"] = "excluded"
            rec["why"] = controls[rel]
        else:
            mdir = _compile(run_.cache, ins["jar"], rel, text[:off] + new + text[off + len(old):])
            if mdir is None:
                rec["status"] = "stillborn"
            else:
                failing, cmp, n = outcome(mdir, reach_entries)
                rec["cases"] = n
                if failing:
                    rec["status"], rec["roots"] = "killed-by-oracle", failing
                elif cmp["status"] != "same":
                    rec["status"], rec["example"] = "killed-by-comparison", cmp["examples"][:1]
                elif probe:
                    # perturbed root cases on the entries that reach the mutated method: a
                    # survivor is not called equivalent while a nearby input tells it apart
                    from architect import treecheck
                    d = treecheck.differential(run_, ins, odir, mdir, groups, probe, obs, reach=reach_entries,
                                               tree_cp=[mdir, ins["jar"]], tag="probe")
                    if d["differences"] or d["outside"]:
                        rec["status"] = "killed-by-probe"
                        rec["example"] = (d["examples"] or d["outside_examples"])[:1]
                    else:
                        rec["status"] = "survived"
                        rec["probed"] = d["variants"]
                else:
                    rec["status"] = "survived"
        results.append(rec)
    count = {k: sum(1 for r in results if r["status"] == k)
             for k in ("killed-by-oracle", "killed-by-comparison", "killed-by-probe", "survived", "stillborn", "excluded")}
    viable = count["killed-by-oracle"] + count["killed-by-comparison"] + count["killed-by-probe"] + count["survived"]
    per_root = {}
    for r in results:
        for rid in r.get("roots", ()):
            per_root[rid] = per_root.get(rid, 0) + 1
    return {"version": VERSION, "sites": len(all_sites), "sampled": len(chosen), "limit": limit, "probe": probe,
            "counts": count,
            "viable": viable,
            "kill_rate": round((count["killed-by-oracle"] + count["killed-by-comparison"]) / viable, 4) if viable else None,
            "oracle_kill_rate": round(count["killed-by-oracle"] / viable, 4) if viable else None,
            "kills_per_root": dict(sorted(per_root.items(), key=lambda kv: (len(kv[0]), kv[0]))),
            "controls": dict(sorted(controls.items())),
            "survivors": [r for r in results if r["status"] == "survived"],
            "probe_killed": [r for r in results if r["status"] == "killed-by-probe"],
            "mutants": results}
