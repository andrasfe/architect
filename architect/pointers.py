"""Design pointers: places in a source tree where a reviewer is likely to ask a question (DESIGN.md §18.10).

  LostImmutability  a class whose instance fields were all final in the original, and are not any more
  UnusedMember      a field or method that no user of the library can name and that neither the code nor
                    the original's tests use; javac copies constants into their users, so only the
                    sources show that a constant is unused
  RepeatedText      the same string literal, with a letter in it, in two or more top-level classes
  Forwarder         a method no user can name whose whole body passes its call on (quality.forwarder)

A pointer has the form of an analyzer's finding (analyzers.py) and is not one: it is a question, no
goal counts it, and no gate or panel sees it. What each rule has shown so far is measured by
validation/validate.py and on record in validation/results.json. `status` is
  shown     printed by `check`, `submit` and `audit`
  off       reported nowhere; `find(..., every=True)` still gives it, for measurements
"""
import os
import re
import subprocess

from architect import analyzers, architecture, canon, concerns, hotspot, quality, structure

VERSION = "pointers-1"
TOOL = os.path.join(os.path.dirname(os.path.abspath(__file__)), "suite", "Facts.java")
STATUS = {"LostImmutability": "shown", "UnusedMember": "off", "RepeatedText": "off", "Forwarder": "off"}
_ESC = {"\\\\": "\\", "\\t": "\t", "\\n": "\n", "\\r": "\r"}


def facts(cache, files, classpath="", partial=False):
    """{"members": [...], "uses": [[from, to]], "texts": [[class, text, line]], "unread": [file]} of the Java
    `files`, attributed against `classpath`. Code that does not resolve is an error, since its uses are not
    seen; with `partial` the files with such code are named in "unread". Cached by the files' content."""
    files = sorted(files)
    key = canon.digest_obj([VERSION, canon.sha256_file(TOOL), hotspot.java_version(), [canon.sha256_file(f) for f in files],
                            canon.sha256_file(classpath) if classpath and os.path.isfile(classpath) else classpath]
                           + (["partial", files] if partial else []))[:24]
    p = os.path.join(cache, "facts", key + ".json")
    if os.path.exists(p):
        return canon.load(p)
    r = subprocess.run(["java", "-cp", structure.tool(cache, TOOL), "Facts", classpath] + (["partial"] if partial else []), input="\n".join(files) + "\n",
                       capture_output=True, text=True, encoding="utf-8")
    if r.returncode:
        raise hotspot.GateError("the facts of the sources could not be read:\n" + hotspot._quiet(r.stderr)[-2000:])
    out = {"members": [], "uses": [], "texts": [], "unread": []}
    for line in r.stdout.split("\n"):
        f = [re.sub(r"\\[\\tnr]", lambda m: _ESC[m.group()], x) for x in line.split("\t")]
        if f[0] == "M":
            out["members"].append({"owner": f[1], "name": f[2], "kind": f[3], "access": f[4], "exported": f[5] == "true",
                                   "static": f[6] == "true", "final": f[7] == "true", "overrides": f[8] == "true", "line": int(f[9]), "deprecated": f[10] == "true"})
        elif f[0] == "R":
            out["uses"].append([f[1], f[2]])
        elif f[0] == "T":
            out["texts"].append([f[1], f[2], int(f[3])])
        elif f[0] == "E":
            out["unread"].append(f[1])
    canon.dump(p, out)
    return out


def _simple(name):
    return name.split("(")[0].rsplit("#", 1)[-1].rsplit(".", 1)[-1]


def _at(rule, cls, member, line, message):
    top, _, inner = cls.partition("$")
    return analyzers.finding("pointer", rule, top, ".".join(x for x in (inner, member) if x), line, message)


def _instance_fields(fs):
    out = {}
    for m in fs["members"]:
        if m["kind"] == "FIELD" and not m["static"]:
            out.setdefault(m["owner"], {})[_simple(m["name"])] = m
    return out


def lost_immutability(now, original):
    was, res = _instance_fields(original), []
    for cls, fields in _instance_fields(now).items():
        loose = sorted(n for n, m in fields.items() if not m["final"])
        if loose and was.get(cls) and all(m["final"] for m in was[cls].values()):
            res.append(_at("LostImmutability", cls, "", min(fields[n]["line"] for n in loose),
                           "every instance field was final in the original; no longer final: " + ", ".join(loose)))
    return res


def unused_members(now, test_words=frozenset()):
    """`test_words`: the identifiers in the original's tests, which may use what no user can name."""
    used = {b for a, b in now["uses"] if a != b}
    return [_at("UnusedMember", m["owner"], _simple(m["name"]), m["line"],
                f"neither the code nor the tests use this {m['kind'].lower()}, and no user of the library can name it")
            for m in now["members"]
            if m["kind"] in ("FIELD", "METHOD") and m["access"] != "private" and not m["exported"] and not m["overrides"]
            and m["name"] not in used and _simple(m["name"]) not in test_words and _simple(m["name"]) != "serialVersionUID"]


def repeated_texts(now):
    at = {}
    for cls, text, line in now["texts"]:
        if any(ch.isalpha() for ch in text):
            at.setdefault(text, {}).setdefault(cls.split("$")[0], line)
    res = []
    for text, where in at.items():
        if len(where) > 1:
            first, *rest = sorted(where)
            x = _at("RepeatedText", first, "", where[first], f"{canon.json.dumps(text)} is written in " + ", ".join(c.rsplit(".", 1)[-1] for c in [first] + rest))
            x["also"] = [[c, where[c]] for c in rest]
            res.append(x)
    return res


def forwarders(cache, now, classes):
    """The live forwarders of the compiled tree, at the line their source declares them. One that overrides a
    method, or that a subclass overrides, is left out: there the passing on is one of several ways to act."""
    found = quality.measure(concerns.index(cache, classes), architecture.cc_index(cache, classes),
                            lambda c: architecture._code(cache, classes, c), quality.class_access(cache, classes))["forwarders"]
    varied = {m["name"].split("#")[-1] for m in now["members"] if m["overrides"]}
    at = {}
    for m in now["members"]:
        if m["name"].split("#")[-1] in varied:
            at[m["owner"], _simple(m["name"])] = None
        at.setdefault((m["owner"], _simple(m["name"])), m["line"])
    res = []
    for mid in found:
        cls, sig = concerns.split_mid(mid)
        name = sig.split("(")[0]
        if at.get((cls, name)):
            res.append(_at("Forwarder", cls, name, at[cls, name], "its whole body passes the call on to one other method"))
    return res


def java_files(root):
    return sorted(structure.overlay(root).values()) if root else []


def words(root):
    """Every identifier in the Java files under `root`."""
    return frozenset(w for f in java_files(root) for w in re.findall(r"[A-Za-z_$][\w$]*", canon.read_text(f)))


def find(cache, src, classes=None, original=None, tests=None, classpath="", original_classpath="", every=False):
    """The pointers on the sources under `src`, compiled in `classes`, sorted as findings are. Without
    `classes` no forwarder is looked for, and without `original` nothing is compared with it."""
    now = facts(cache, java_files(src), classpath)
    res = unused_members(now, words(tests)) + repeated_texts(now)
    if classes:
        res += forwarders(cache, now, classes)
    if original:
        res += lost_immutability(now, facts(cache, java_files(original), original_classpath))
    res = [x for x in res if every or STATUS[x["rule"]] != "off"]
    return sorted(res, key=lambda x: (x["class"], x["line"], x["key"], x["message"]))
