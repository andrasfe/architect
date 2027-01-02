"""measures.py WORK: what the analyzers say of the same pairs, without any AI. Writes measures.json.

For both sides of every maintainers' and planted case, on the sources alone (SpotBugs needs compiled code, which half a commit does not give):
  findings         all findings of PMD, its copy-paste detector and Checkstyle, at the rules architect uses
  pmd              PMD's findings alone
  decisions_worst  cyclomatic complexity of the worst method     decisions  the sum over all methods
  cognitive_worst  cognitive complexity of the worst method
  repeated         tokens in code the copy-paste detector finds repeated (50 tokens or more)
Both sides are measured as the judge sees them (study2.plain)."""
import collections, concurrent.futures as cf, json, os, re, subprocess, sys, tempfile
import xml.etree.ElementTree as ET
import study2
from architect import analyzers, hotspot
RULES = """<?xml version="1.0"?><ruleset name="raw" xmlns="http://pmd.sourceforge.net/ruleset/2.0.0"><description>raw values</description>
<rule ref="category/java/design.xml/CyclomaticComplexity"><properties><property name="methodReportLevel" value="1"/><property name="classReportLevel" value="1000000"/></properties></rule>
<rule ref="category/java/design.xml/CognitiveComplexity"><properties><property name="reportLevel" value="1"/></properties></rule></ruleset>"""
NAMES = ("findings", "pmd", "decisions_worst", "decisions", "cognitive_worst", "repeated")


def tag(e): return e.tag.rsplit("}", 1)[-1]


def run(work):
    cache = os.environ["ARCHITECT_CACHE"]; cs = [c for c in study2.load(os.path.join(study2.HERE, "cases.json"))["cases"] if c["part"] in ("maintainers", "planted")]
    lib = os.path.join(analyzers._unzipped(cache, analyzers.TOOLS["pmd"]), "lib", "*"); jar = hotspot.fetch(cache, analyzers.TOOLS["checkstyle"])
    got = collections.defaultdict(lambda: dict.fromkeys(NAMES, 0)); unread = set()
    with tempfile.TemporaryDirectory(prefix="measures-") as t:
        t = os.path.realpath(t); src = t + "/src"; open(t + "/raw.xml", "w").write(RULES)
        for c in cs:
            for side, files in zip(("better", "worse"), study2.sides(work, c)): study2.put(f"{src}/{c['id']}/{side}", files); got[c["id"], side]
        key = lambda p: tuple(os.path.relpath(os.path.realpath(p), src).split(os.sep)[:2])
        pmd = analyzers.JAVA + ["-cp", lib, "net.sourceforge.pmd.cli.PmdCli"]
        def check(rules, out): analyzers._run("pmd", pmd + ["check", "-d", src, "-R", rules, "--use-version", "java-1.8", "-f", "xml", "-r", out, "--no-cache", "--no-progress", "-t", "3"], (0, 4, 5)); return ET.parse(out).getroot()
        def style(): subprocess.run(analyzers.JAVA + ["-jar", jar, "-c", analyzers.CONFIG, "-f", "xml", "-o", t + "/cs.xml", src], capture_output=True); return ET.parse(t + "/cs.xml").getroot()
        def cpd(k):
            r = subprocess.run(pmd + ["cpd", "-d", f"{src}/{k[0]}/{k[1]}", "--language", "java", "--minimum-tokens", str(analyzers.CPD_TOKENS), "-f", "xml", "--skip-lexical-errors"], capture_output=True, text=True)
            if r.returncode not in (0, 4, 5): raise SystemExit(f"cpd {k}: {r.stderr[-500:]}")
            d = [int(e.get("tokens")) * (sum(tag(f) == "file" for f in e) - 1) for e in ET.fromstring(r.stdout) if tag(e) == "duplication"]; return k, len(d), sum(d)
        with cf.ThreadPoolExecutor(6) as ex:
            a, b, s, copies = ex.submit(check, analyzers.PMD_RULES, t + "/pmd.xml"), ex.submit(check, t + "/raw.xml", t + "/raw-out.xml"), ex.submit(style), list(ex.map(cpd, list(got)))
            a, b, s = a.result(), b.result(), s.result()
        for f in a:
            if tag(f) == "error" and f.get("filename"): unread.add(key(f.get("filename"))[0])
            if tag(f) == "file": got[key(f.get("name"))]["findings"] += len(f); got[key(f.get("name"))]["pmd"] += len(f)
        for f in s: got[key(f.get("name"))]["findings"] += len(f)
        for k, n, tokens in copies: got[k]["findings"] += n; got[k]["repeated"] = tokens
        for f in b:
            if tag(f) != "file": continue
            for v in f:
                m = re.search(r"complexity of (\d+)", v.text); g = got[key(f.get("name"))]; n = int(m.group(1))
                if v.get("rule") == "CyclomaticComplexity": g["decisions"] += n; g["decisions_worst"] = max(g["decisions_worst"], n)
                else: g["cognitive_worst"] = max(g["cognitive_worst"], n)
    out = {c["id"]: {s: got[c["id"], s] for s in ("better", "worse")} for c in cs if c["id"] not in unread}
    study2.dump(os.path.join(study2.HERE, "measures.json"), {"values": out, "unread": sorted(unread)}); print(len(out), "cases measured; a file that PMD cannot read in", sorted(unread))


if __name__ == "__main__": run(os.path.realpath(sys.argv[1]))
