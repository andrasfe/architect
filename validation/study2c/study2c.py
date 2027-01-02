"""Study 2c: do three measures of the analyzers agree with maintainers, on libraries they were never run on? No AI anywhere. See PROTOCOL.md.

  study2c.py cases WORK             freeze the cases from WORK/pool.json (study 2b's pool): cases.json
  study2c.py measure WORK PART      measure both sides of every case of PART (explore or confirm): measures.jsonl (needs ARCHITECT_CACHE)
  study2c.py analyse PART           results-PART.json
"""
import collections, concurrent.futures as cf, hashlib, json, os, random, re, subprocess, sys, tempfile
import xml.etree.ElementTree as ET
HERE = os.path.dirname(os.path.realpath(__file__)); sys.path.insert(0, os.path.join(os.path.dirname(HERE), "study2"))
import study2  # noqa: E402
from study2 import dump, load, mean  # noqa: E402
MEASURES = ("repeated", "decisions_worst", "cognitive_worst")      # the three that are tested; everything else is reported and proves nothing
OTHERS = ("decisions", "findings", "pmd", "lines", "ncss_worst", "heavy_share")
BARS = {"balanced": 0.60, "stratum": 0.55, "differ": 20}; TAIL = 0.025 / len(MEASURES); HEAVY = 10; BATCH = 80
SELECTS = re.compile(r"\b(simplif\w*|consolidat\w*|combin\w*|merg(?:e|ed|ing))\b", re.I)     # subjects that name what a measure counts
RULES = """<?xml version="1.0"?><ruleset name="raw" xmlns="http://pmd.sourceforge.net/ruleset/2.0.0"><description>raw values</description>
<rule ref="category/java/design.xml/CyclomaticComplexity"><properties><property name="methodReportLevel" value="1"/><property name="classReportLevel" value="1000000"/></properties></rule>
<rule ref="category/java/design.xml/CognitiveComplexity"><properties><property name="reportLevel" value="1"/></properties></rule>
<rule ref="category/java/design.xml/NcssCount"><properties><property name="methodReportLevel" value="1"/><property name="classReportLevel" value="1000000"/></properties></rule></ruleset>"""


def p(name): return os.path.join(HERE, name)
def lines(name): return [json.loads(x) for x in open(p(name), encoding="utf-8")] if os.path.exists(p(name)) else []
def part(library): return "explore" if int(hashlib.sha256(library.encode()).hexdigest(), 16) % 3 == 0 else "confirm"
def tag(e): return e.tag.rsplit("}", 1)[-1]


def cases(work):
    if os.path.exists(p("cases.json")): raise SystemExit("the cases are frozen")
    W = load(os.path.join(work, "pool.json")); pool = sorted(W["pool"], key=lambda c: (c["library"], c["stratum"]))
    out = [dict({k: v for k, v in c.items() if k != "names"}, id=f"{c['stratum'][0].upper()}{i + 1:04d}", part=part(c["library"]), group=c["library"]) for i, c in enumerate(pool)]
    dump(p("cases.json"), {"libraries": W["libraries"], "left_out": W["left_out"], "cases": out}); print(collections.Counter((c["part"], c["stratum"]) for c in out))


def batch(work, cs, cache):
    """What the analyzers say of both sides of these cases, as study 2 measured it (../study2/measures.py), and three values more."""
    from architect import analyzers, hotspot
    lib = os.path.join(analyzers._unzipped(cache, analyzers.TOOLS["pmd"]), "lib", "*"); jar = hotspot.fetch(cache, analyzers.TOOLS["checkstyle"])
    got = collections.defaultdict(lambda: dict.fromkeys(MEASURES + OTHERS, 0)); unread = set(); methods = collections.defaultdict(dict)
    with tempfile.TemporaryDirectory(prefix="measures-") as t:
        t = os.path.realpath(t); src = t + "/src"; open(t + "/raw.xml", "w").write(RULES)
        for c in cs:
            for side, files in zip(("better", "worse"), study2.sides(work, dict(c, part="maintainers"))):
                study2.put(f"{src}/{c['id']}/{side}", files); got[c["id"], side]["lines"] = sum(1 for x in files.values() for l in study2.plain(x).split("\n") if l.strip())
        key = lambda f: tuple(os.path.relpath(os.path.realpath(f), src).split(os.sep)[:2])
        pmd = analyzers.JAVA + ["-cp", lib, "net.sourceforge.pmd.cli.PmdCli"]
        def check(rules, out): analyzers._run("pmd", pmd + ["check", "-d", src, "-R", rules, "--use-version", "java-1.8", "-f", "xml", "-r", out, "--no-cache", "--no-progress", "-t", "3"], (0, 4, 5)); return ET.parse(out).getroot()
        # Checkstyle stops at the first file it cannot read unless told otherwise (that is how study 2 lost most of its findings): go on, and leave such a case out
        open(t + "/cs-rules.xml", "w").write(study2.read(analyzers.CONFIG).replace('<module name="Checker">', '<module name="Checker">\n  <property name="haltOnException" value="false"/>', 1))
        def style(): subprocess.run(analyzers.JAVA + ["-jar", jar, "-c", t + "/cs-rules.xml", "-f", "xml", "-o", t + "/cs.xml", src], capture_output=True); return ET.parse(t + "/cs.xml").getroot()
        def cpd(k):
            r = subprocess.run(pmd + ["cpd", "-d", f"{src}/{k[0]}/{k[1]}", "--language", "java", "--minimum-tokens", str(analyzers.CPD_TOKENS), "-f", "xml", "--skip-lexical-errors"], capture_output=True, text=True)
            if r.returncode not in (0, 4, 5): raise SystemExit(f"cpd {k}: {r.stderr[-500:]}")
            d = [int(e.get("tokens")) * (sum(tag(f) == "file" for f in e) - 1) for e in ET.fromstring(r.stdout) if tag(e) == "duplication"]; return k, len(d), sum(d)
        with cf.ThreadPoolExecutor(6) as ex:
            a, b, s, copies = ex.submit(check, analyzers.PMD_RULES, t + "/pmd.xml"), ex.submit(check, t + "/raw.xml", t + "/raw-out.xml"), ex.submit(style), list(ex.map(cpd, list(got)))
            a, b, s = a.result(), b.result(), s.result()
        for r in (a, b):
            for f in r:
                if tag(f) == "error" and f.get("filename"): unread.add(key(f.get("filename"))[0])
        for f in a:
            if tag(f) == "file": got[key(f.get("name"))]["findings"] += len(f); got[key(f.get("name"))]["pmd"] += len(f)
        for f in s:
            if tag(f) != "file": continue
            if any(tag(e) == "exception" for e in f): unread.add(key(f.get("name"))[0])
            got[key(f.get("name"))]["findings"] += len(f)
        for k, n, tokens in copies: got[k]["findings"] += n; got[k]["repeated"] = tokens
        for f in b:
            if tag(f) != "file": continue
            for v in f:
                m = re.search(r"(?:complexity|count) of (\d+)", v.text); g = got[key(f.get("name"))]; n = int(m.group(1)); rule = v.get("rule")
                methods[key(f.get("name"))].setdefault((f.get("name"), v.get("beginline")), {})[rule] = n
                if rule == "CyclomaticComplexity": g["decisions"] += n; g["decisions_worst"] = max(g["decisions_worst"], n)
                elif rule == "CognitiveComplexity": g["cognitive_worst"] = max(g["cognitive_worst"], n)
                else: g["ncss_worst"] = max(g["ncss_worst"], n)
        for k, ms in methods.items():      # the share of the statements that stand in methods with more than HEAVY decisions
            total = sum(m.get("NcssCount", 0) for m in ms.values())
            got[k]["heavy_share"] = round(sum(m.get("NcssCount", 0) for m in ms.values() if m.get("CyclomaticComplexity", 0) > HEAVY) / total, 4) if total else 0
    return [{"id": c["id"], "unread": True} if c["id"] in unread else {"id": c["id"], "better": got[c["id"], "better"], "worse": got[c["id"], "worse"]} for c in cs]


def measure(work, which):
    cache = os.environ["ARCHITECT_CACHE"]; done = {r["id"] for r in lines("measures.jsonl")}
    cs = [c for c in load(p("cases.json"))["cases"] if c["part"] == which and c["id"] not in done]
    from architect import hotspot
    def safely(part):
        """PMD gives up on a whole run for some files (exit 1): halve until the commit with such a file stands alone, and leave that one out."""
        try: return batch(work, part, cache)
        except (hotspot.GateError, ET.ParseError) as e:
            if len(part) == 1: print("left out:", part[0]["id"], str(e)[-200:].replace("\n", " "), flush=True); return [{"id": part[0]["id"], "unread": True}]
            return safely(part[:len(part) // 2]) + safely(part[len(part) // 2:])
    for i in range(0, len(cs), BATCH):
        rows = safely(cs[i:i + BATCH])
        with open(p("measures.jsonl"), "a", encoding="utf-8") as f: f.writelines(json.dumps(r, sort_keys=True) + "\n" for r in rows)
        print(i + len(rows), "of", len(cs), flush=True)


def balanced(rows):
    """rows: (library, stratum, score). The mean of the share in `split` and the share in `merge`, so that a measure that only follows the number of files gets a half."""
    s = {k: [x for _, st, x in rows if st == k] for k in ("split", "merge")}
    return mean([mean(v) for v in s.values()]) if all(s.values()) else None


def interval(rows, tail, draws=10000, seed=1):
    by = collections.defaultdict(list)
    for r in rows: by[r[0]].append(r)
    libs = sorted(by); r = random.Random(seed); m = sorted(x for x in (balanced([y for l in r.choices(libs, k=len(libs)) for y in by[l]]) for _ in range(draws)) if x is not None)
    return [round(m[int(len(m) * tail)], 3), round(m[int(len(m) * (1 - tail)) - 1], 3)]


def agree(cs, values, m, tail):
    def score(c): a, b = (values[c["id"]][s][m] for s in ("better", "worse")); return None if a == b else float(a < b)
    have = [c for c in cs if c["id"] in values]; rows = [(c["group"], c["stratum"], s) for c, s in ((c, score(c)) for c in have) if s is not None]
    o = {"cases": len(have), "differ": len(rows), **{k: {"differ": sum(st == k for _, st, _ in rows), "lower": round(mean([x for _, st, x in rows if st == k] or [0]), 3)} for k in ("split", "merge")}}
    b = balanced(rows)
    if b is not None: o.update(balanced=round(b, 3), interval=interval(rows, tail))
    o["agrees with maintainers"] = b is not None and b >= BARS["balanced"] and o["interval"][0] > .5 and all(o[k]["lower"] >= BARS["stratum"] and o[k]["differ"] >= BARS["differ"] for k in ("split", "merge"))
    return o


def analyse(cs, rows, tested=MEASURES, others=OTHERS):
    ids = {c["id"] for c in cs}; values = {r["id"]: r for r in rows if "better" in r and r["id"] in ids}; unread = sorted(r["id"] for r in rows if r.get("unread") and r["id"] in ids); plainly = [c for c in cs if not SELECTS.search(c.get("subject", ""))]
    return {"cases": len(cs), "measured": len(values), "unread": len(unread), "missing": sorted(c["id"] for c in cs if c["id"] not in values and c["id"] not in unread),
            "tested": {m: agree(cs, values, m, TAIL) for m in tested}, "without subjects that name the measure": {m: agree(plainly, values, m, TAIL) for m in tested},
            "reported only": {m: agree(cs, values, m, .025) for m in others}}


if __name__ == "__main__":
    what = sys.argv[1]
    if what == "analyse":
        r = analyse([c for c in load(p("cases.json"))["cases"] if c["part"] == sys.argv[2]], lines("measures.jsonl")); dump(p(f"results-{sys.argv[2]}.json"), r); print(json.dumps(r, indent=1))
    elif what == "cases": cases(os.path.realpath(sys.argv[2]))
    else: measure(os.path.realpath(sys.argv[2]), sys.argv[3])
