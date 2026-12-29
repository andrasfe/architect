#!/usr/bin/env python3
"""Study 1 (PROTOCOL.md): what later became of the code the design pointers point at.

    python3 validation/study1/study.py collect [--jobs N] [--only GROUP:ARTIFACT ...]   downloads, writes items/<library>.json
    python3 validation/study1/study.py analyse                                          writes results.json, prints the tables

Library code is compiled for its facts and read as bytecode; none of it is run."""
import argparse
import concurrent.futures
import json
import os
import random
import re
import subprocess
import sys
import tempfile
import time
import urllib.error
import urllib.request
import xml.etree.ElementTree as ET
from math import sqrt

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(os.path.dirname(HERE)))
from architect import architecture, canon, concerns, hotspot, pointers, quality  # noqa: E402

CENTRAL = "https://repo1.maven.org/maven2/"
HYPOTHESES = {"UnusedMember": "H1", "RepeatedText": "H2", "Forwarder": "H3"}
POSITIVE = "Deprecated"
EXPLORATORY = "PrivateUnused"
SERIAL = {"serialVersionUID", "serialPersistentFields", "readObject", "writeObject", "readResolve", "writeReplace", "readObjectNoData"}
SEED, DRAWS, DRAW_FLIPS, FLIPS, BOOTS, CAP, ENOUGH = 20261229, 1000, 499, 10000, 10000, 20, 20
MAX_FILES, MAX_SECONDS, UNREAD = 1500, 600, 0.1


class LeftOut(Exception):
    pass


def get(url, path=None):
    """The bytes at `url`, or None when there is nothing; kept at `path`."""
    if path and os.path.exists(path):
        with open(path, "rb") as f:
            return f.read()
    for attempt in range(5):
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "architect-study"}), timeout=120) as r:
                b = r.read()
            break
        except urllib.error.HTTPError as e:
            if e.code == 404:
                return None
            if attempt == 4:
                raise
        except OSError:
            if attempt == 4:
                raise
        time.sleep(2 ** attempt)
    if path:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as f:
            f.write(b)
    return b


def ordered(versions):
    plain = [v for v in versions if re.fullmatch(r"\d+(\.\d+)*", v) and int(v.split(".")[0]) < 1000]
    return sorted(set(plain), key=lambda v: [int(x) for x in v.split(".")])


def pair(versions, has_sources):
    """(earlier, later) by the protocol's rule."""
    vs = ordered(versions)
    later = next((v for v in reversed(vs) if has_sources(v)), None)
    earlier = next((v for v in vs[len(vs) // 3:] if has_sources(v)), None) if later else None
    if later is None or earlier is None or vs.index(earlier) >= vs.index(later):
        raise LeftOut("no two releases with source jars")
    return earlier, later


def classpath(work, group, artifact, version, jar):
    """The library's jar and its published dependencies. Maven reads a project file of ours, never the library's build."""
    d = os.path.join(work, "pom", f"{artifact}-{version}")
    os.makedirs(d, exist_ok=True)
    out = os.path.join(d, "cp.txt")
    if not os.path.exists(out):
        with open(os.path.join(d, "pom.xml"), "w", encoding="utf-8") as f:
            f.write(f"<project><modelVersion>4.0.0</modelVersion><groupId>study</groupId><artifactId>study</artifactId><version>1</version><dependencies>"
                    f"<dependency><groupId>{group}</groupId><artifactId>{artifact}</artifactId><version>{version}</version></dependency></dependencies></project>")
        r = subprocess.run(["mvn", "-q", "-B", "dependency:build-classpath", f"-Dmdep.outputFile={out}"], cwd=d, capture_output=True,
                           text=True, timeout=MAX_SECONDS)
        if r.returncode:
            raise LeftOut("its dependencies do not resolve")
    return os.pathsep.join([jar] + canon.read_text(out).strip().split(os.pathsep))


def version_of(work, cache, lib, version):
    group, artifact = lib.split(":")
    base = f"{CENTRAL}{group.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}"
    files = {}
    for kind in ("", "-sources", "-test-sources"):
        p = os.path.join(work, "jars", f"{artifact}-{version}{kind}.jar")
        if get(base + kind + ".jar", p) is not None:
            files[kind] = p
    if "" not in files:
        raise LeftOut(f"no jar of {version}")
    src = hotspot.unpack(cache, files["-sources"])
    java = pointers.java_files(src)
    if not java or len(java) > MAX_FILES:
        raise LeftOut(f"{len(java)} source files in {version}")
    facts = pointers.facts(cache, java, classpath(work, group, artifact, version, files[""]), partial=True)
    unread = set(facts["unread"])
    if len(unread) > UNREAD * len(java):
        raise LeftOut(f"{len(unread)} of {len(java)} source files of {version} do not resolve against its published dependencies")
    lost = {os.path.relpath(p, src)[:-5].replace(os.sep, ".") for p in unread}      # top-level classes nothing is said of
    facts["members"] = [m for m in facts["members"] if m["owner"].split("$")[0] not in lost]
    facts["texts"] = [t for t in facts["texts"] if t[0].split("$")[0] not in lost]
    mentioned = {w for p in unread for w in re.findall(r"[A-Za-z_$][\w$]*", canon.read_text(p))}
    return {"facts": facts, "unread": len(unread), "classes": hotspot.unpack(cache, files[""]),
            "words": (pointers.words(hotspot.unpack(cache, files["-test-sources"])) if "-test-sources" in files else frozenset()) | mentioned}


def member(m):
    return m["owner"], pointers._simple(m["name"])


def _outcome(items, names, owners):
    """[[hit, stratum, removed]] of members whose class still exists."""
    return [[hit, s, (o, n) not in names] for (o, n), hit, s in items if o in owners]


def items(cache, old, new):
    """{hypothesis: [[hit, stratum, outcome]]} of one pair of versions."""
    f = old["facts"]
    later = {member(m) for m in new["facts"]["members"]}
    owners = {m["owner"] for m in new["facts"]["members"]}
    used = {b for a, b in f["uses"] if a != b}
    overridden = {m["name"].split("#")[-1] for m in f["members"] if m["overrides"]}
    out = {}
    hits = {(x["class"] + ("$" + x["member"].rpartition(".")[0] if "." in x["member"] else ""), x["member"].rpartition(".")[2])
            for x in pointers.unused_members(f, old["words"])}
    kinds = [m for m in f["members"] if m["kind"] in ("FIELD", "METHOD") and pointers._simple(m["name"]) not in SERIAL]
    hidden = {member(m): m for m in kinds if not m["exported"] and m["access"] != "private" and not m["overrides"]}
    out["UnusedMember"] = _outcome([(k, k in hits, f"{m['kind']} {m['static']}") for k, m in sorted(hidden.items())], later, owners)
    private, private_used = {}, set()
    for m in kinds:
        if m["access"] == "private":
            private[member(m)] = m
            if m["name"] in used:
                private_used.add(member(m))
    out[EXPLORATORY] = _outcome([(k, k not in private_used, f"{m['kind']} {m['static']}") for k, m in sorted(private.items())], later, owners)
    known = {member(m): m for m in kinds if m["access"] != "private" and not m["overrides"]}
    out[POSITIVE] = _outcome([(k, m["deprecated"], f"{m['kind']} {m['static']} {m['exported']}") for k, m in sorted(known.items())], later, owners)
    # texts: {text: [top-level classes, times written]}
    def texts(facts):
        t = {}
        for cls, text, _ in facts["texts"]:
            if any(ch.isalpha() for ch in text):
                t.setdefault(text, [set(), 0])
                t[text][0].add(cls.split("$")[0])
                t[text][1] += 1
        return t
    was, now, tops = texts(f), texts(new["facts"]), {o.split("$")[0] for o in owners}
    out["RepeatedText"] = [[len(c) > 1, str(min(n, 4)), now.get(t, [0, 0])[1] < n] for t, (c, n) in sorted(was.items()) if n > 1 and c <= tops]
    # forwarders among live methods that are as short: one call and no branch
    ix, cc = concerns.index(cache, old["classes"]), architecture.cc_index(cache, old["classes"])
    live = set(quality.measure(ix, cc, lambda c: architecture._code(cache, old["classes"], c), quality.class_access(cache, old["classes"]))["live"])
    fwd = {(x["class"] + ("$" + x["member"].rpartition(".")[0] if "." in x["member"] else ""), x["member"].rpartition(".")[2])
           for x in pointers.forwarders(cache, f, old["classes"])}
    small = {}
    for mid in live:
        cls, sig = concerns.split_mid(mid)
        ops, _ = quality._ops(architecture._code(cache, old["classes"], cls).get(sig, ""))
        if len(ops) <= 12 and sum(o.startswith("invoke") for o in ops) == 1 and not any(o.startswith(("if", "goto")) or o.endswith("switch") for o in ops):
            small[cls, sig.split("(")[0]] = True
    pool = {member(m): m for m in f["members"] if m["kind"] == "METHOD" and not m["exported"] and not m["overrides"]
            and m["name"].split("#")[-1] not in overridden and pointers._simple(m["name"]) not in SERIAL
            and (member(m) in small or member(m) in fwd)}
    out["Forwarder"] = _outcome([(k, k in fwd, f"{m['access'] == 'private'} {m['static']}") for k, m in sorted(pool.items())], later, owners)
    return out


def collect(work, cache, lib):
    path = os.path.join(HERE, "items", lib.replace(":", "_") + ".json")
    if os.path.exists(path):
        return canon.load(path)
    group, artifact = lib.split(":")
    base = f"{CENTRAL}{group.replace('.', '/')}/{artifact}/"
    res, began = {"library": lib}, time.time()
    try:
        meta = get(base + "maven-metadata.xml")
        if meta is None:
            raise LeftOut("not at Maven Central")
        versions = [v.text for v in ET.fromstring(meta).iter("version")]

        def has(v):
            return get(f"{base}{v}/{artifact}-{v}-sources.jar", os.path.join(work, "jars", f"{artifact}-{v}-sources.jar")) is not None
        a, b = pair(versions, has)
        res["versions"] = [a, b]
        res["items"] = items(cache, version_of(work, cache, lib, a), version_of(work, cache, lib, b))
        if time.time() - began > 3 * MAX_SECONDS:
            raise LeftOut("took too long")
    except LeftOut as e:
        res.pop("items", None)
        res["left_out"] = str(e)
    except (hotspot.GateError, concerns.ScanError, subprocess.TimeoutExpired, OSError, ET.ParseError, ValueError) as e:
        res.pop("items", None)
        res["left_out"] = f"a tool failed: {type(e).__name__}: {' '.join(str(e).split())[:200]}"
    canon.dump(path, res)
    return res


# ---------------------------------------------------------------- analysis

def difference(rows):
    """(share of hits with the outcome, share expected from the controls, hits) over the strata that have both, or None."""
    strata = {}
    for hit, s, y in rows:
        strata.setdefault(s, {True: [], False: []})[bool(hit)].append(bool(y))
    both = [v for v in strata.values() if v[True] and v[False]]
    n = sum(len(v[True]) for v in both)
    if not n:
        return None
    seen = sum(sum(v[True]) for v in both)
    expected = sum(len(v[True]) * sum(v[False]) / len(v[False]) for v in both)
    return seen / n, expected / n, n


def score(d):
    """What one library adds: its difference, weighted by its hits, of which at most CAP count."""
    return (d[0] - d[1]) * min(d[2], CAP)


def cluster_test(scores, rnd, flips=None):
    """One-sided p: how often the sum over libraries, each with a random sign, reaches the one seen. The library is
    the unit, so items that are removed together count once."""
    s = [x for x in scores if abs(x) > 1e-12]
    norm = sqrt(sum(x * x for x in s))
    if not s:
        return 1.0
    seen, n = sum(s) / norm, flips or FLIPS
    if len(s) <= 13:            # all sign patterns
        sums = [0.0]
        for x in s:
            sums = [y + z for y in sums for z in (x, -x)]
        return sum(y / norm >= seen - 1e-9 for y in sums) / len(sums)
    return (1 + sum(sum(x if rnd.random() < 0.5 else -x for x in s) / norm >= seen - 1e-9 for _ in range(n))) / (n + 1)


def pooled(ds):
    """The difference in percentage points over all libraries, weighted as in the test."""
    n = sum(min(x[2], CAP) for x in ds)
    return 100 * sum(score(x) for x in ds) / n if n else 0.0


def analyse_one(libs, rnd):
    per = {k: d for k, rows in libs.items() for d in [difference(rows)] if d}
    ds = [per[k] for k in sorted(per)]
    p = cluster_test([score(d) for d in ds], rnd)
    up, down = sum(score(d) > 1e-12 for d in ds), sum(score(d) < -1e-12 for d in ds)
    boots = sorted(pooled([rnd.choice(ds) for _ in ds]) for _ in range(BOOTS)) if ds else [0.0]
    n = sum(x[2] for x in ds)
    return {"libraries": len(ds), "in_favour": up, "against": down, "tied": len(ds) - up - down, "hits": n, "p": p,
            "outcome_of_hits": round(100 * sum(x[0] * x[2] for x in ds) / n, 1) if n else None,
            "expected_from_controls": round(100 * sum(x[1] * x[2] for x in ds) / n, 1) if n else None,
            "difference": round(pooled(ds), 1), "interval": [round(boots[int(q * (len(boots) - 1))], 1) for q in (0.025, 0.975)],
            "per_library": {k: [round(v[0], 3), round(v[1], 3), v[2]] for k, v in sorted(per.items())}}


def shuffled(rows, rnd):
    """The rows with the hits of each stratum drawn at random."""
    out, by = [], {}
    for r in rows:
        by.setdefault(r[1], []).append(r)
    for _, rs in sorted(by.items()):
        flags = [r[0] for r in rs]
        rnd.shuffle(flags)
        out += [[f, r[1], r[2]] for f, r in zip(flags, rs)]
    return out


def analyse(records):
    data = {r["library"]: r["items"] for r in records if "items" in r}
    res = {"sample": len(records), "measured": len(data), "left_out": {r["library"]: r["left_out"] for r in records if "left_out" in r},
           "versions": {r["library"]: r["versions"] for r in records if "items" in r}, "tests": {}}
    for h in list(HYPOTHESES) + [POSITIVE, EXPLORATORY]:
        res["tests"][h] = analyse_one({k: v[h] for k, v in data.items()}, random.Random(f"{SEED}/{h}"))
    rnd, rejected = random.Random(f"{SEED}/negative"), {}
    for h in HYPOTHESES:
        k = 0
        for _ in range(DRAWS):
            ds = [d for v in data.values() for d in [difference(shuffled(v[h], rnd))] if d]
            k += cluster_test([score(d) for d in ds], rnd, DRAW_FLIPS) < 0.05
        rejected[h] = k / DRAWS
    res["negative_control"] = rejected
    holm, worst = {}, 0.0
    for i, h in enumerate(sorted(HYPOTHESES, key=lambda h: res["tests"][h]["p"])):
        worst = max(worst, min(1.0, res["tests"][h]["p"] * (len(HYPOTHESES) - i)))
        holm[h] = worst
    sensitive = res["tests"][POSITIVE]["p"] < 0.05
    res["controls"] = {"positive": sensitive, "negative": all(v <= 0.075 for v in rejected.values())}
    res["decision"] = {}
    for h in HYPOTHESES:
        res["tests"][h]["p_holm"] = holm[h]
        ok = all(res["controls"].values())
        res["decision"][h] = "supported" if ok and holm[h] < 0.05 else \
            "not supported" if ok and res["tests"][h]["libraries"] >= ENOUGH else "undecided"
    return res


def table(res):
    lines = [f"{res['sample']} libraries, {res['measured']} measured, {len(res['left_out'])} left out", "",
             "| | libraries | for / against / tied | hits | later removed | expected | difference (95%) | p | Holm | decision |", "|---|---:|---:|---:|---:|---:|---:|---:|---:|---|"]
    for h, t in res["tests"].items():
        lines.append(f"| {HYPOTHESES.get(h, 'positive control' if h == POSITIVE else 'exploratory')} {h} | {t['libraries']} | {t['in_favour']} / {t['against']} / {t['tied']} | {t['hits']} | {t['outcome_of_hits']}% | "
                     f"{t['expected_from_controls']}% | {t['difference']:+} ({t['interval'][0]:+} to {t['interval'][1]:+}) | {t['p']:.2g} | "
                     f"{format(t['p_holm'], '.2g') if 'p_holm' in t else ''} | {res['decision'].get(h, ('holds' if res['controls']['positive'] else 'FAILS') if h == POSITIVE else '')} |")
    return "\n".join(lines + ["", "negative control, share of random draws rejected at 0.05: " + ", ".join(f"{h} {100 * v:.1f}%" for h, v in res["negative_control"].items())
                              + f" ({'holds' if res['controls']['negative'] else 'FAILS'})"])


def main():
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("what", choices=("collect", "analyse"))
    ap.add_argument("--jobs", type=int, default=4)
    ap.add_argument("--only", nargs="*", help="these libraries instead of the sample (to try the program; analyse never reads them)")
    a = ap.parse_args()
    sample = canon.load(os.path.join(HERE, "libraries.json"))
    if a.what == "collect":
        cache = os.environ.get("ARCHITECT_CACHE") or os.path.join(tempfile.gettempdir(), "architect-study-cache")
        work = os.path.join(cache, "study1")
        with concurrent.futures.ThreadPoolExecutor(a.jobs) as ex:
            for r in ex.map(lambda lib: collect(work, cache, lib), a.only or sample):
                print(r["library"], r.get("versions", ""), r.get("left_out") or {h: [sum(bool(x[0]) for x in v), len(v)] for h, v in r["items"].items()}, flush=True)
        return 0
    records = [canon.load(os.path.join(HERE, "items", lib.replace(":", "_") + ".json")) for lib in sample]
    if not all(records):
        raise SystemExit("not every library of the sample is collected")
    res = analyse(records)
    canon.dump(os.path.join(HERE, "results.json"), res)
    print(table(res))
    return 0


if __name__ == "__main__":
    sys.exit(main())
