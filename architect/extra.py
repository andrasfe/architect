"""More outside analyzers, for the validation service and `architect gradual` (DESIGN.md §18.16).

The owner's definition of a good design names "all code quality analyzers". architect's runs use four (analyzers.py: PMD, its
copy-paste detector, SpotBugs, Checkstyle); this adds what is freely available, open source and runs on sources and class files
without a build:

  SpotBugs with two plug-ins   fb-contrib (LGPL-2.1) and Find Security Bugs (LGPL-3.0); it replaces the plain SpotBugs run
  Error Prone                  Google's checks in the compiler (Apache-2.0), with its default set of bug patterns
  javac -Xlint:all             the JDK's own warnings

Everything is pinned by hash, like the four. Runs of the node machinery keep the four: a recorded run must not change because a
tool was added (skills/architect-method/SKILL.md, ground rule 5). Seven tools find more than four, in the original too; the rule
stays the same arithmetic (baseline.py): no rule finds more than in the original, and at most the owner's share of its findings is left.
"""
import concurrent.futures
import os
import re
import shutil
import subprocess
import tempfile
import xml.etree.ElementTree as ET

from architect import analyzers, canon, feedback, hotspot

M2 = "https://repo1.maven.org/maven2/"
TOOLS = {
    "fb-contrib": {"url": M2 + "com/mebigfatguy/sb-contrib/sb-contrib/7.7.4/sb-contrib-7.7.4.jar",
                   "sha256": "78c7106ec5f7a4fda676d39a3dc1ec38c6b542addfc8f5f871bdfdf0cdad43ee"},
    "find-sec-bugs": {"url": M2 + "com/h3xstream/findsecbugs/findsecbugs-plugin/1.14.0/findsecbugs-plugin-1.14.0.jar",
                      "sha256": "6fa340344fa433ff46c2985dab1010e8bc739f9395c983594a5240095e92abc8"},
    "errorprone": {"url": M2 + "com/google/errorprone/error_prone_core/2.54.0/error_prone_core-2.54.0-with-dependencies.jar",
                   "sha256": "e0d348616bc1634db1e885406c749462e5dbae3dd88cb9020dad1cb89d0af35d"},
    "errorprone-dataflow": {"url": M2 + "io/github/eisop/dataflow-errorprone/3.41.0-eisop1/dataflow-errorprone-3.41.0-eisop1.jar",
                            "sha256": "10434fba4e53f55fa9c76904cde414b918932548c9dfc4e2d634ac05ff7a7d10"},
}
CODE = canon.sha256_file(os.path.abspath(__file__))[:12]
NAMES = ("pmd", "cpd", "checkstyle", "spotbugs", "errorprone", "javac")
# the compiler's internals that Error Prone reads (its installation notes, for JDK 16 and later)
OPEN = [f"-J--add-exports=jdk.compiler/com.sun.tools.javac.{p}=ALL-UNNAMED" for p in
        ("api", "file", "main", "model", "parser", "processing", "tree", "util")] + \
       [f"-J--add-opens=jdk.compiler/com.sun.tools.javac.{p}=ALL-UNNAMED" for p in ("code", "comp")]
WARNING = re.compile(r"^(/[^:\n]+\.java):(\d+): warning: \[([\w-]+)\] (.*)$", re.M)
# whatever tells an analyzer to be silent: counted as a finding, in the original too, so that hiding a finding never helps
MARKS = re.compile(r"@(?:java\.lang\.)?SuppressWarnings\b|@(?:[\w.]+\.)?SuppressFBWarnings\b|\bNOPMD\b|\bCPD-OFF\b|\bCHECKSTYLE[:.]\s*OFF\b")


def _spotbugs(cache, src, classes, work, libs):
    home = analyzers._unzipped(cache, analyzers.TOOLS["spotbugs"])
    plugins = os.pathsep.join(hotspot.fetch(cache, TOOLS[k]) for k in ("fb-contrib", "find-sec-bugs"))
    out = os.path.join(work, "spotbugs.xml")
    analyzers._run("spotbugs", analyzers.JAVA + ["-cp", os.path.join(home, "lib", "*"), f"-Dspotbugs.home={home}",
                                                 "edu.umd.cs.findbugs.FindBugs2", "-pluginList", plugins, "-effort:max", "-low",
                                                 "-xml:withMessages"] + (["-auxclasspath", os.pathsep.join(libs)] if libs else [])
                   + ["-output", out, classes])
    root = ET.parse(out).getroot()
    for e in root.iter("Errors"):
        if int(e.get("errors") or 0):
            raise hotspot.GateError("spotbugs could not analyze everything: " + ET.tostring(e, "unicode")[:800])
    res = []
    for b in root.iter("BugInstance"):
        full = next(c.get("classname") for c in b if c.tag == "Class")
        top = full.split("$", 1)[0]
        m = next((c.get("name") for c in b if c.tag == "Method"), "")
        line = next((int(s.get("start")) for s in b if s.tag == "SourceLine" and s.get("start")), 0) or \
            next((int(s.get("start")) for s in b.iter("SourceLine") if s.get("start")), 0)
        member = (full[len(top) + 1:] + ("." if m else "") if full != top else "") + m
        res.append(analyzers.finding("spotbugs", b.get("type"), top, member, line, b.findtext("LongMessage") or b.get("type")))
    return res


def _compiler(tool, flags, src, work, libs):
    """The warnings of a compile of the sources under src: [finding]."""
    srcs = sorted(os.path.join(dp, f) for dp, _, fs in os.walk(src) for f in fs if f.endswith(".java"))
    out = os.path.join(work, tool)
    os.makedirs(out)
    r = subprocess.run(["javac", "-J-Duser.language=en", "--release", "8", "-encoding", "UTF-8", "-Xmaxwarns", "1000000", "-cp", os.pathsep.join(libs),
                        "-d", out] + flags + srcs, capture_output=True, text=True)
    if r.returncode:
        raise hotspot.GateError(f"{tool} could not analyze the sources:\n" + (r.stdout + r.stderr)[-2000:])
    return [analyzers.finding(tool, m.group(3), analyzers._class_of(m.group(1), src), "", int(m.group(2)), m.group(4))
            for m in WARNING.finditer(r.stdout + r.stderr) if m.group(3) != "options"]


def _javac(cache, src, classes, work, libs):
    return _compiler("javac", ["-Xlint:all"], src, work, libs)


def _errorprone(cache, src, classes, work, libs):
    path = os.pathsep.join(hotspot.fetch(cache, TOOLS[k]) for k in ("errorprone", "errorprone-dataflow"))
    found = _compiler("errorprone", OPEN + ["-XDcompilePolicy=simple", "-XDaddTypeAnnotationsToSymbol=true", "--should-stop=ifError=FLOW", "-processorpath", path,
                                            "-Xplugin:ErrorProne"], src, work, libs)
    return [x for x in found if x["rule"][:1].isupper()]       # its bug patterns; the compiler's own warnings are javac's


def analyze(cache, src, classes, libs=()):
    """Every finding of the seven tools on the sources under `src`, compiled in `classes`, sorted. Cached by content."""
    src = os.path.realpath(src)
    files = sorted(os.path.join(dp, f) for d in (src, classes) for dp, _, fs in os.walk(d) for f in fs)
    key = canon.digest_obj({"code": [CODE, analyzers.CODE], "tools": [TOOLS, analyzers.TOOLS], "java": hotspot.java_version(),
                            "libs": sorted(canon.sha256_file(x) for x in libs),
                            "files": sorted([os.path.basename(f), canon.sha256_file(f)] for f in files)})[:24]
    p = os.path.join(cache, "analysis-extra", key + ".json")
    if os.path.exists(p):
        return canon.load(p)
    work = tempfile.mkdtemp(prefix="architect-extra-")
    try:
        analyzers._unzipped(cache, analyzers.TOOLS["pmd"])
        four = [lambda: analyzers._pmd(cache, src, classes, work), lambda: analyzers._cpd(cache, src, classes, work),
                lambda: analyzers._checkstyle(cache, src, classes, work)]
        more = [lambda f=f: f(cache, src, classes, work, list(libs)) for f in (_spotbugs, _errorprone, _javac)]
        with concurrent.futures.ThreadPoolExecutor(3) as ex:
            res = [x for r in ex.map(lambda f: f(), four + more) for x in r]
    finally:
        shutil.rmtree(work, ignore_errors=True)
    res.sort(key=lambda x: (x["class"], x["line"], x["key"], x["message"]))
    canon.dump(p, res)
    return res


def of(cache, src, classes, libs=()):
    """What counts on a tree: the seven tools' findings, and one finding for every mark that silences an analyzer."""
    marks = [analyzers.finding("architect", "Suppression", cls, "", text.count("\n", 0, m.start()) + 1,
                               "a mark that silences an analyzer: it hides findings and fixes none")
             for cls, text in sorted(feedback.sources(src).items()) for m in MARKS.finditer(text)]
    return analyze(cache, src, classes, libs) + marks
