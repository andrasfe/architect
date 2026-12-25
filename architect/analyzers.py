"""Outside code quality analyzers on a source tree (DESIGN.md §18.1).

architect's own measures (quality.py, structure.py) say what we thought of measuring. These are
the tools the rest of the world uses, at pinned versions, with their published rules:

  pmd         every rule of PMD's Design, Best Practices, Error Prone, Multithreading and
              Performance categories
  cpd         PMD's copy-paste detector: 50 repeated tokens
  spotbugs    every detector, highest effort, lowest threshold
  checkstyle  the Sun rules but those about layout (suite/checkstyle.xml): a formatter's job

A finding is {tool, rule, class, member, line, message, key}. The key names it without its line
and with numbers masked, so it survives code moving above it; several findings may share one.
Nothing here judges a finding: machine.py turns the list into a goal, and review.py lets a panel
except one that cannot be fixed.
"""
import concurrent.futures
import os
import re
import shutil
import subprocess
import tempfile
import xml.etree.ElementTree as ET
import zipfile

from architect import canon, hotspot

HERE = os.path.dirname(os.path.abspath(__file__))
CONFIG = os.path.join(HERE, "suite", "checkstyle.xml")
CPD_TOKENS = 50
PMD_RULES = ",".join(f"category/java/{c}.xml" for c in
                     ("design", "bestpractices", "errorprone", "multithreading", "performance"))
TOOLS = {
    "pmd": {"url": "https://github.com/pmd/pmd/releases/download/pmd_releases/7.30.0/pmd-dist-7.30.0-bin.zip",
            "sha256": "14fbf34dbcb51e895e27c33898cd6d7e9d028b1cc22ae23a5e8b100f7538446e"},
    "spotbugs": {"url": "https://github.com/spotbugs/spotbugs/releases/download/4.10.5/spotbugs-4.10.5.zip",
                 "sha256": "f8eb9cf4ac8e1b29b3e29567541eef3f30b3bf49ff3880670a7963092cd8a859"},
    "checkstyle": {"url": "https://github.com/checkstyle/checkstyle/releases/download/checkstyle-14.5.0/"
                          "checkstyle-14.5.0-all.jar",
                   "sha256": "7c0244e749b5265b0ee0c5af17b9eedfe89cb67224b7b25403953d0fa98f2b01"},
}
CODE = canon.sha256_text("".join(canon.read_text(p) for p in (os.path.abspath(__file__), CONFIG)))[:12]
JAVA = ["java", "-Xmx2g", "-Duser.language=en", "-Duser.country=US", "-Dfile.encoding=UTF-8"]


def _unzipped(cache, item):
    d = os.path.join(cache, "analyzers", item["sha256"][:16])
    if not os.path.isdir(d):
        z = hotspot.fetch(cache, item)
        os.makedirs(os.path.dirname(d), exist_ok=True)
        tmp = tempfile.mkdtemp(dir=os.path.dirname(d))
        with zipfile.ZipFile(z) as f:
            f.extractall(tmp)
        try:
            os.rename(tmp, d)
        except OSError:                 # another process unpacked it first
            shutil.rmtree(tmp, ignore_errors=True)
    return os.path.join(d, os.listdir(d)[0])


def _run(name, cmd, ok=(0,)):
    r = subprocess.run(cmd, capture_output=True, text=True)
    if r.returncode not in ok:
        raise hotspot.GateError(f"{name} failed (exit {r.returncode}): {(r.stderr or r.stdout)[-1500:]}")
    return r.stdout


def _xml(name, path_or_text):
    try:
        return ET.fromstring(path_or_text) if path_or_text.lstrip().startswith("<") else ET.parse(path_or_text).getroot()
    except (ET.ParseError, OSError) as e:
        raise hotspot.GateError(f"{name} wrote no readable report: {e}")


def _tag(e):
    return e.tag.rsplit("}", 1)[-1]


def finding(tool, rule, cls, member, line, message):
    message = " ".join(message.split())
    where = cls + (f"#{member}" if member else "")
    return {"tool": tool, "rule": rule, "class": cls, "member": member, "line": line, "message": message,
            "key": f"{tool}:{rule} {where}: {re.sub(r'[0-9]+(?:[.][0-9]+)?', '#', message)}"}


def _class_of(path, src):
    return os.path.relpath(os.path.realpath(path), src)[:-5].replace(os.sep, ".")


def _pmd(cache, src, classes, work):
    lib = os.path.join(_unzipped(cache, TOOLS["pmd"]), "lib", "*")
    out = os.path.join(work, "pmd.xml")
    _run("pmd", JAVA + ["-cp", lib, "net.sourceforge.pmd.cli.PmdCli", "check", "-d", src, "-R", PMD_RULES,
                        "--use-version", "java-1.8", "--aux-classpath", classes, "-f", "xml", "-r", out,
                        "--no-cache", "--no-progress"], (0, 4))
    res = []
    for f in _xml("pmd", out):
        if _tag(f) != "file":
            if _tag(f) in ("error", "configerror") and "LoosePackageCoupling" not in f.get("rule", ""):
                raise hotspot.GateError(f"pmd could not analyze everything: {f.get('msg') or f.attrib}")
            continue
        cls = _class_of(f.get("name"), src)
        for v in f:
            inner = v.get("class") or ""
            member = v.get("method") or ""
            if inner and inner != cls.rsplit(".", 1)[-1]:
                member = inner + ("." + member if member else "")
            res.append(finding("pmd", v.get("rule"), cls, member, int(v.get("beginline")), v.text or ""))
    return res


def _cpd(cache, src, classes, work):
    lib = os.path.join(_unzipped(cache, TOOLS["pmd"]), "lib", "*")
    text = _run("cpd", JAVA + ["-cp", lib, "net.sourceforge.pmd.cli.PmdCli", "cpd", "-d", src, "--language", "java",
                               "--minimum-tokens", str(CPD_TOKENS), "-f", "xml"], (0, 4))
    res = []
    for d in _xml("cpd", text):
        if _tag(d) != "duplication":
            continue
        at = sorted((_class_of(f.get("path"), src), int(f.get("line"))) for f in d if _tag(f) == "file")
        x = finding("cpd", "DuplicatedCode", at[0][0], "", at[0][1],
                    f"{d.get('tokens')} tokens repeated in " + ", ".join(sorted({c for c, _ in at})))
        x["also"] = [list(a) for a in at[1:]]
        res.append(x)
    return res


def _spotbugs(cache, src, classes, work):
    home = _unzipped(cache, TOOLS["spotbugs"])
    out = os.path.join(work, "spotbugs.xml")
    _run("spotbugs", JAVA + ["-cp", os.path.join(home, "lib", "*"), f"-Dspotbugs.home={home}",
                             "edu.umd.cs.findbugs.FindBugs2", "-effort:max", "-low", "-xml:withMessages",
                             "-output", out, classes])
    root = _xml("spotbugs", out)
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
        res.append(finding("spotbugs", b.get("type"), top, member, line, b.findtext("LongMessage") or b.get("type")))
    return res


def _checkstyle(cache, src, classes, work):
    jar = hotspot.fetch(cache, TOOLS["checkstyle"])
    out = os.path.join(work, "checkstyle.xml")
    # its exit code is the number of findings: only the report tells
    subprocess.run(JAVA + ["-jar", jar, "-c", CONFIG, "-f", "xml", "-o", out, src], capture_output=True, text=True)
    res = []
    for f in _xml("checkstyle", out):
        for e in f:
            rule = e.get("source", "").rsplit(".", 1)[-1]
            if _tag(e) != "error" or rule in ("", "Checker", "TreeWalker"):
                raise hotspot.GateError(f"checkstyle could not analyze {f.get('name')}: {(e.text or '')[:500]}")
            res.append(finding("checkstyle", re.sub(r"Check$", "", rule), _class_of(f.get("name"), src), "",
                               int(e.get("line")), e.get("message")))
    return res


def analyze(cache, src, classes):
    """Every finding of every tool on the sources under `src`, compiled in `classes`, sorted.
    Cached by the content of both."""
    src = os.path.realpath(src)
    files = sorted(os.path.join(dp, f) for d in (src, classes) for dp, _, fs in os.walk(d) for f in fs)
    key = canon.digest_obj({"code": CODE, "tools": TOOLS, "java": hotspot.java_version(),
                            "files": sorted([os.path.basename(f), canon.sha256_file(f)] for f in files)})[:24]
    p = os.path.join(cache, "analysis", key + ".json")
    if os.path.exists(p):
        return canon.load(p)
    work = tempfile.mkdtemp(prefix="architect-analyzers-")
    try:
        _unzipped(cache, TOOLS["pmd"])          # once, before two tools want it
        with concurrent.futures.ThreadPoolExecutor(2) as ex:
            res = [x for r in ex.map(lambda f: f(cache, src, classes, work), (_pmd, _spotbugs, _cpd, _checkstyle))
                   for x in r]
    finally:
        shutil.rmtree(work, ignore_errors=True)
    res.sort(key=lambda x: (x["class"], x["line"], x["key"], x["message"]))
    canon.dump(p, res)
    return res


def without(findings, classes):
    """The findings that do not concern `classes` (top-level names)."""
    return [x for x in findings if x["class"] not in classes and not any(c in classes for c, _ in x.get("also", []))]


def rules(findings):
    """{tool:rule: how many findings}"""
    out = {}
    for x in findings:
        k = f"{x['tool']}:{x['rule']}"
        out[k] = out.get(k, 0) + 1
    return dict(sorted(out.items()))
