"""Gradual improvement of a design: one small step at a time, each held to the same gates (DESIGN.md §18.15).

A directory of its own holds the original (its sources, its tests, the jars both need), the tree accepted so
far and the record of every step that was tried. The driving agent makes a step as files: a copy of the
current sources with ONE design move in it. The command line accepts or refuses it and keeps the record.

    python3 -m architect gradual DIR init --src SRC --tests TESTS [--lib JAR]... --test-lib JAR...
    python3 -m architect gradual DIR hand          first: the original rewritten in the author's hand, no declaration changed
    python3 -m architect gradual DIR status        where the tree stands against the owner's goal
    python3 -m architect gradual DIR weak          what the analyzers and the judge's last answers point at
    python3 -m architect gradual DIR try SRC --what TEXT
    python3 -m architect gradual DIR anchor        the tree accepted so far against the original, with two controls
    python3 -m architect gradual DIR run --steps N the loop without a driver: a fresh author makes each step, in DIR/work
    python3 -m architect gradual DIR check         the record follows from itself (CI)

A step is accepted when all of this holds (`try`), the cheap things first:
  1. new       no tree accepted before has the same sources (so the steps cannot go in a circle);
  2. compiles  alone, for Java 8, against the jars of `init`;
  3. api       every published member of the original is still published, and the original's own code still
               calls every overridable hook it called;
  4. tests     every test of the original's suite that passes on the original passes;
  5. small     at most FILES files differ from the tree before it, with at most LINES lines on a side: what the
               judge was tested on (validation/study2d). A larger step is refused: make it in parts;
  6. better    the judge's strict verdict names it; or the analyzers find less than in the tree before it and the
               strict verdict does not name the tree before it.
No count of the analyzers refuses a step (§18.11). A rule that finds more than in the original is due, as everywhere
in architect (§18.12): `status` shows it, and the owner's goal is not met while it stands.

The strict verdict. Two fresh sessions of one model see the files that differ, as `one/` and `two/`, with the sides
swapped, and answer suite/judge.md. A version is named only when both sessions name it and both call the margin
clear or large. Anything else is no verdict. The judge never sees a count, a finding or what the step was for.

`anchor` asks the same of the tree accepted so far against the original, and of two controls in the same batch: the
original against itself after an edit of its layout that a program proves to be neutral (no verdict is the right
answer) and the current tree against itself with a defect planted (a verdict against the defect is). The anchor
counts only when both controls come out right. When it names the original, the tree goes back to the last anchor
that did not.

The judge is swayed towards code in Claude's own hand (validation/study2e) and agrees with maintainers when Claude wrote
both sides (validation/study2f). So `hand` comes first: fresh authors rewrite the original in their own hand, no
declaration changed, and every later tree is compared with that. Only then is a valid anchor evidence that the structure
got better (DESIGN.md §18.15). Nothing here makes a tree `done`: the owner's goal
(no rule over the original, at most a share of its findings left, and the panel of three) is shown by `status`.
"""
import collections
import concurrent.futures
import difflib
import hashlib
import json
import os
import re
import shutil
import subprocess
import tempfile

from architect import analyzers, baseline, canon, concerns, extra, hotspot, quality, review, structure, treecheck

VERSION = "gradual-1"
HERE = os.path.dirname(os.path.abspath(__file__))
QUESTION = os.path.join(HERE, "suite", "judge.md")
PLANT = os.path.join(os.path.dirname(HERE), "validation", "Plant.java")
MODEL = "claude-opus-5-6"       # the judge, and the author, that were tested; another model is another instrument
SURE = ("clear", "large")
FILES, LINES = 25, 5000         # the largest pair the judge was tested on
NEUTRAL = ("tabs", "blank", "imports")
CHANGED = 10                    # lines a neutral edit must change to be a control
PLANT_TRIES = 8
# the planted defects the strict verdict saw every time it was asked (30 of 30 in validation/study2 and study2d); it mostly gives
# no verdict on a constant replaced by its number or a member made more visible, so those are no control
PLANT_KINDS = ("D_duplicate", "D_inlined", "D_middleman", "D_misplaced", "D_nested")
SCHEMA = review._obj({"better": {"type": "string", "enum": ["one", "two"]},
                      "margin": {"type": "string", "enum": ["slight", "clear", "large"]},
                      "knows_later": {"type": "boolean"}, "why": {"type": "string"}})
CUE = re.compile(r"^.*(\$(Id|Revision|Date|Author|Header|LastChanged\w*|Rev)\b|@version|@since|@author|Copyright|\(c\)\s*\d{4}).*$", re.I)
IMPORT = re.compile(r"\s*import\s+[\w.*\s]+;\s*$")


class Refused(Exception):
    """A command that cannot be carried out as asked (not a step that was refused: that is a result)."""


# ---------------------------------------------------------------- trees

def tree(d):
    """{path below d: text} of the Java sources under d."""
    out = {}
    for dp, _, fs in os.walk(d):
        for f in fs:
            if f.endswith(".java"):
                p = os.path.join(dp, f)
                with open(p, encoding="utf-8", errors="replace", newline="") as h:
                    out[os.path.relpath(p, d).replace(os.sep, "/")] = h.read()
    return out


def digest(files):
    return canon.digest_obj(sorted([p, canon.sha256_text(t)] for p, t in files.items()))[:32]


def write_tree(files, d):
    shutil.rmtree(d, ignore_errors=True)
    os.makedirs(d)
    for p, t in files.items():
        q = os.path.join(d, p)
        os.makedirs(os.path.dirname(q), exist_ok=True)
        with open(q, "w", encoding="utf-8", newline="") as h:
            h.write(t)


def plain(text):
    """The source as the judge sees it: without the licence on top and without lines that carry a version, a
    date or an author. The same as in the studies the judge was tested in (validation/study2/study2.py)."""
    if re.match(r"\s*/\*(?:(?!\*/).)*(licen[sc]e|copyright)", text, re.I | re.S):
        text = re.sub(r"\A\s*/\*.*?\*/", "", text.replace("\r\n", "\n"), count=1, flags=re.S)
    return "\n".join("" if CUE.match(x) else x for x in text.split("\n")).lstrip("\n")


def shown(files):
    """`plain` until it changes nothing more."""
    for _ in range(5):
        files, before = {p: plain(t) for p, t in files.items()}, files
        if files == before:
            break
    return files


def differing(a, b):
    """The two sides of a pair as the judge gets them: every file that differs, and only those."""
    return ({p: t for p, t in a.items() if b.get(p) != t}, {p: t for p, t in b.items() if a.get(p) != t})


def size(side):
    return sum(t.count("\n") + 1 for t in side.values())


# ---------------------------------------------------------------- neutral edits, each proved from the two texts

def _lead(x):
    return x[:len(x) - len(x.lstrip(" \t"))]


def _tabs(t):
    ls = t.split("\n")
    to_spaces = sum(_lead(x).startswith("\t") for x in ls) > sum(_lead(x).startswith("    ") for x in ls)
    return "\n".join((_lead(x).replace("\t", "    ") if to_spaces else _lead(x).replace("    ", "\t")) + x[len(_lead(x)):] for x in ls)


def _blank(t):
    out = []
    for x in (y.rstrip(" \t") for y in t.split("\n")):
        if x or not out or out[-1]:
            out.append(x)
    return "\n".join(out)


def _block(ls):
    at = [i for i, x in enumerate(ls) if IMPORT.match(x)]
    if len(at) < 2 or any(ls[i].strip() and not IMPORT.match(ls[i]) for i in range(at[0], at[-1] + 1)):
        return None
    return at[0], at[-1] + 1


def _imports(t):
    ls = t.split("\n")
    b = _block(ls)
    if not b:
        return t
    return "\n".join(ls[:b[0]] + sorted((x.strip() for x in ls[b[0]:b[1]] if x.strip()),
                                        key=lambda x: (x.startswith("import static"), x)) + ls[b[1]:])


def neutral_edit(kind, files):
    """The files after an edit of the layout only, or None when a file has a text block (whose spaces count)."""
    if any('"""' in t for t in files.values()):
        return None
    f = {"tabs": _tabs, "blank": _blank, "imports": _imports}[kind]
    return {p: f(t) for p, t in files.items()}


def changed(a, b):
    n = 0
    for p in a:
        x, y = a[p].split("\n"), b[p].split("\n")
        n += sum(max(i2 - i1, j2 - j1) for op, i1, i2, j1, j2
                 in difflib.SequenceMatcher(None, x, y, autojunk=False).get_opcodes() if op != "equal")
    return n


def neutral_proof(kind, a, b):
    """None when b is a with nothing but the layout named by `kind` changed; else what is wrong. It reads the two
    texts and trusts no edit (the studies' neutral controls were wrong twice when an edit was trusted)."""
    if set(a) != set(b):
        return "other files"
    for p in a:
        x, y = a[p].split("\n"), b[p].split("\n")
        if '"""' in a[p]:
            return p + ": a text block"
        if kind == "tabs":
            if len(x) != len(y) or any(u[len(_lead(u)):] != v[len(_lead(v)):] for u, v in zip(x, y)):
                return p + ": more than leading whitespace differs"
            if any(_lead(u).replace("\t", "    ") != _lead(v).replace("\t", "    ") for u, v in zip(x, y)):
                return p + ": the depth of a line differs"
        elif kind == "blank":
            if [u.rstrip(" \t") for u in x if u.strip()] != [v for v in y if v.strip()]:
                return p + ": more than empty lines and trailing spaces differs"
        elif kind == "imports":
            i, j = _block(x), _block(y)
            if x == y:
                continue
            if not i or not j or x[:i[0]] != y[:j[0]] or x[i[1]:] != y[j[1]:]:
                return p + ": something outside the imports differs"
            if sorted(u.strip() for u in x[i[0]:i[1]] if u.strip()) != sorted(v.strip() for v in y[j[0]:j[1]] if v.strip()):
                return p + ": the imports are not the same"
        else:
            return "no such edit"
    return None


def neutral_control(files):
    """(kind, edited files) of the first neutral edit that changes enough of `files` and is proved, or None."""
    for kind in NEUTRAL:
        b = neutral_edit(kind, files)
        if b and changed(files, b) >= CHANGED and shown(b) == b and neutral_proof(kind, files, b) is None:
            return kind, b
    return None


# ---------------------------------------------------------------- the state

class Gradual:
    def __init__(self, d):
        self.dir = os.path.realpath(d)
        self.cache = os.environ.get("ARCHITECT_CACHE") or os.path.join(self.dir, ".cache")
        if not os.path.exists(self.p("gradual.json")):
            raise Refused(f"{d} holds no gradual improvement: `architect gradual {d} init` starts one")
        self.config = canon.load(self.p("gradual.json"))
        self.libs = [self.p("libs", x["name"]) for x in self.config["libs"]]
        self.test_libs = [self.p("libs", x["name"]) for x in self.config["test_libs"]]

    def p(self, *a):
        return os.path.join(self.dir, *a)

    def steps(self):
        if not os.path.exists(self.p("steps.jsonl")):
            return []
        with open(self.p("steps.jsonl"), encoding="utf-8") as f:
            return [json.loads(x) for x in f if x.strip()]

    def add(self, rec):
        prev = self.steps()
        rec = dict(rec, n=len(prev) + 1, prev=canon.digest_obj(prev[-1])[:16] if prev else "")
        with open(self.p("steps.jsonl"), "a", encoding="utf-8") as f:
            f.write(json.dumps(rec, sort_keys=True, ensure_ascii=False) + "\n")
        return rec

    def original(self):
        return tree(self.p("original", "src"))

    def current(self):
        return tree(self.p("current"))

    def accept(self, files):
        write_tree(files, self.p("trees", digest(files)))
        write_tree(files, self.p("current"))


def _jars(d, paths):
    """Copy the jars into d; [{name, sha256}]."""
    out = []
    os.makedirs(d, exist_ok=True)
    for p in paths:
        if not os.path.isfile(p):
            raise Refused(f"no such jar: {p}")
        shutil.copyfile(p, os.path.join(d, os.path.basename(p)))
        out.append({"name": os.path.basename(p), "sha256": canon.sha256_file(p)})
    return out


def init(d, src, tests, libs=(), test_libs=(), share=baseline.SHARE, tools="four"):
    """Start: copy the original, and see that it stands (it compiles, its suite runs, the analyzers read it).
    tools: "four" (the analyzers of architect's runs) or "seven" (extra.py: three more)."""
    d = os.path.realpath(d)
    if os.path.exists(os.path.join(d, "gradual.json")):
        raise Refused(f"{d} already holds a gradual improvement")
    files = tree(src)
    if not files:
        raise Refused(f"no Java sources under {src}")
    os.makedirs(d, exist_ok=True)
    write_tree(files, os.path.join(d, "original", "src"))
    shutil.rmtree(os.path.join(d, "original", "tests"), ignore_errors=True)
    shutil.copytree(tests, os.path.join(d, "original", "tests"))
    if tools not in ("four", "seven"):
        raise Refused("tools is four or seven")
    config = {"version": VERSION, "model": MODEL, "share": share, "original": digest(files), "tools": tools,
              "libs": _jars(os.path.join(d, "libs"), libs), "test_libs": _jars(os.path.join(d, "libs"), test_libs)}
    canon.dump(os.path.join(d, "gradual.json"), config)
    g = Gradual(d)
    try:
        o = look(g, files)
        if not o["compiles"]:
            raise Refused("the original does not compile alone:\n" + o["log"])
        passing = [k for k, v in o["tests"].items() if v == "PASS"]
        if not passing:
            raise Refused(f"no test of the original's suite passes on the original (exit {o['suite_exit']}): nothing would hold a step to its behaviour")
    except BaseException:
        os.remove(os.path.join(d, "gradual.json"))
        raise
    g.accept(files)
    return {"result": "started", "files": len(files), "tests": len(o["tests"]), "passing": len(passing),
            "findings": len(o["findings"]), "allowed": baseline.allowed(o["findings"], share)}


# ---------------------------------------------------------------- what the gates need to know about a tree

def look(g, files):
    """Whether the tree compiles, its published API, the overridable hooks its own code calls, what the original's
    tests say of it and what the analyzers find. Cached by the tree's content: a tree is looked at once."""
    seven = g.config.get("tools") == "seven"
    p = os.path.join(g.cache, "gradual", VERSION + ("-seven" if seven else ""), digest(files) + ".json")
    if os.path.exists(p):
        return canon.load(p)
    work = tempfile.mkdtemp(prefix="architect-gradual-")
    try:
        src, classes = os.path.join(work, "src"), os.path.join(work, "classes")
        write_tree(files, src)
        r = treecheck._javac(g.libs, classes, sorted(os.path.join(src, f) for f in files))
        if r.returncode:
            out = {"compiles": False, "log": (r.stdout + r.stderr)[-3000:]}
        else:
            ix, acc = concerns.index(g.cache, classes), quality.class_access(g.cache, classes)
            api = quality.api(ix, acc)
            tests, libs = g.p("original", "tests"), g.libs + g.test_libs
            t_cls, uncompiled = treecheck._compile_tests(tests, [classes] + libs, os.path.join(work, "tests"))
            res, rc, _, _ = treecheck._run_suite(g.cache, [treecheck._runner(g.cache, g.test_libs), t_cls, tests, classes] + libs,
                                                 treecheck._test_classes(t_cls, tests), os.path.join(work, "tests"))
            out = {"compiles": True, "api": {k: sorted(v) for k, v in api.items()},
                   "hooks": sorted(quality.bypassed_hooks(ix, {}, api["methods"], acc)),     # with nothing to compare: all it calls
                   "tests": res, "uncompiled_tests": uncompiled, "suite_exit": rc,
                   "findings": extra.of(g.cache, src, classes, g.libs) if seven else baseline.of(g.cache, src, classes)}
    finally:
        shutil.rmtree(work, ignore_errors=True)
    canon.dump(p, out)
    return out


def gates(g, files, orig):
    """The problems that refuse a candidate before anyone judges it (2 to 4 of the module doc)."""
    c = look(g, files)
    if not c["compiles"]:
        return c, ["it does not compile alone:\n" + c["log"][-1500:]]
    problems = []
    gone = sorted(set(orig["api"]["methods"]) - set(c["api"]["methods"])) + sorted(set(orig["api"]["fields"]) - set(c["api"]["fields"]))
    if gone:
        problems.append(f"{len(gone)} published member(s) of the original are gone: {gone[:5]}")
    bypassed = sorted(set(orig["hooks"]) - set(c["hooks"]) - set(gone))
    if bypassed:
        problems.append(f"{len(bypassed)} overridable hook(s) the original calls are no longer called: {bypassed[:5]}")
    broken = sorted(k for k, v in orig["tests"].items() if v == "PASS" and c["tests"].get(k) != "PASS")
    if broken:
        problems.append(f"{len(broken)} test(s) that pass on the original do not pass: "
                        + ", ".join(f"{k} ({c['tests'].get(k, 'not run')})" for k in broken[:5]))
    return c, problems


# ---------------------------------------------------------------- the judge

def _put(d, side):
    for p, t in side.items():
        q = os.path.join(d, p)
        os.makedirs(os.path.dirname(q), exist_ok=True)
        with open(q, "w", encoding="utf-8", newline="") as h:
            h.write(t)


def ask(good, bad, good_first, model=MODEL):
    """One fresh session's answer to one pair. `good` is the side whose naming counts as right."""
    prompt, why = canon.read_text(QUESTION), None
    for _ in range(3):
        d = tempfile.mkdtemp(prefix="architect-judge-")
        try:
            _put(os.path.join(d, "one"), good if good_first else bad)
            _put(os.path.join(d, "two"), bad if good_first else good)
            a, who = review._ask(d, prompt, SCHEMA, model)
            if isinstance(a, dict) and a.get("better") in ("one", "two") and a.get("margin") in ("slight", "clear", "large"):
                return {"good_first": good_first, "right": (a["better"] == "one") == good_first, "margin": a["margin"],
                        "why": str(a.get("why", ""))[:3000], "model": who}
            why = "the answer names no side"
        except review.ReviewError as e:
            why = str(e)[-300:]
        finally:
            shutil.rmtree(d, ignore_errors=True)
    raise Refused(f"the judge did not answer: {why}")


def verdict(a, b):
    """The strict verdict of two answers to one pair, the sides swapped: 'right' or 'wrong' when both name the same
    side and both are sure, else None (validation/study2d)."""
    if a["right"] != b["right"] or a["margin"] not in SURE or b["margin"] not in SURE:
        return None
    return "right" if a["right"] else "wrong"


def judge(pairs, model=MODEL):
    """{name: (answers, verdict)} for {name: (good, bad)}: every pair in both orders, all at once."""
    jobs = [(k, o) for k in pairs for o in (True, False)]
    with concurrent.futures.ThreadPoolExecutor(max(1, min(8, len(jobs)))) as ex:
        got = list(ex.map(lambda j: ask(shown(pairs[j[0]][0]), shown(pairs[j[0]][1]), j[1], model), jobs))
    out = {}
    for (k, _), a in zip(jobs, got):
        out.setdefault(k, []).append(a)
    return {k: (v, verdict(*v)) for k, v in out.items()}


# ---------------------------------------------------------------- one step

def attempt(g, src, what, model=MODEL):
    """Hold the sources under `src` to the gates as the next step. Returns the record; the tree moves only if it says accepted."""
    cand, cur, first = tree(src), g.current(), g.original()
    if not cand:
        raise Refused(f"no Java sources under {src}")
    orig, before = look(g, first), look(g, cur)
    rec = {"kind": "step", "what": " ".join(what.split())[:500], "before": digest(cur), "after": digest(cand), "accepted": False}
    seen = {digest(first)} | {s["after"] for s in g.steps() if s.get("accepted") and s["kind"] in ("step", "hand")}
    if rec["after"] == rec["before"]:
        raise Refused("the candidate is the current tree: nothing to try")
    if rec["after"] in seen:
        return g.add(dict(rec, problems=["this tree was accepted before: the steps would go in a circle"]))
    c, problems = gates(g, cand, orig)
    a, b = differing(cur, cand)
    rec["changed"] = {"files": len(set(a) | set(b)), "lines": [size(a), size(b)]}
    if not problems and (len(set(a) | set(b)) > FILES or max(size(a), size(b)) > LINES):
        problems.append(f"too large a step to judge ({rec['changed']['files']} files, {max(rec['changed']['lines'])} lines on a side; "
                        f"the judge was tested on {FILES} and {LINES}): make it in parts")
    if not problems and not all(any(x.strip() for x in shown(s).values()) for s in (a, b)):
        problems.append("a side of the step is empty as the judge would see it: a step changes code that is there")
    if problems:
        return g.add(dict(rec, problems=problems))
    rec["findings"] = {"before": len(before["findings"]), "after": len(c["findings"]), "original": len(orig["findings"]),
                       "over": baseline.over(c["findings"], orig["findings"])[0]}
    answers, v = judge({"step": (b, a)}, model)["step"]
    better = {"right": "better", "wrong": "worse", None: None}[v]
    fewer = rec["findings"]["after"] < rec["findings"]["before"]
    rec.update(answers=answers, verdict=better, accepted=better == "better" or (fewer and better != "worse"))
    rec["why"] = ("the judge names it, in both orders and sure both times" if better == "better" else
                  "the analyzers find less and the judge does not name the tree before it" if rec["accepted"] else
                  "the judge names the tree before it, in both orders and sure both times" if better == "worse" else
                  "the judge gives no verdict and the analyzers do not find less")
    rec = g.add(rec)
    if rec["accepted"]:
        g.accept(cand)
    return rec


# ---------------------------------------------------------------- the anchor

def _apply(cand, src, files):
    """`files` after one of Plant.java's edits (as validation/validate.py applies it)."""
    rel = lambda f: os.path.relpath(os.path.realpath(f), src).replace(os.sep, "/")
    out, per = dict(files), {}
    for f, start, end, text in cand["edits"]:
        per.setdefault(rel(f), set()).add((start, end, text))
    for f, es in per.items():
        t = out[f]
        for start, end, text in sorted(es, reverse=True):
            t = t[:start] + text + t[end:]
        out[f] = t
    for f in cand["del"]:
        out.pop(rel(f), None)
    for f, text in cand["new"].items():
        if text.startswith("RENAME:"):
            out[os.path.join(os.path.dirname(rel(f)), os.path.basename(text)).replace(os.sep, "/")] = out.pop(rel(f))
        else:
            out[rel(f)] = text
    return out


def planted_control(g, files, orig):
    """(kind and site, the tree with one known defect planted that still compiles and passes the tests), or None."""
    if not os.path.exists(PLANT):
        return None
    work = tempfile.mkdtemp(prefix="architect-plant-")
    try:
        src = os.path.realpath(os.path.join(work, "src"))
        write_tree(files, src)
        r = subprocess.run(["java", "-cp", structure.tool(g.cache, PLANT), "Plant", src], capture_output=True, text=True, encoding="utf-8")
        if r.returncode:
            return None
        cands = [c for c in (json.loads(x) for x in r.stdout.split("\n") if x) if c["op"] in PLANT_KINDS]
        cands.sort(key=lambda c: hashlib.sha256((digest(files) + c["op"] + c["site"]).encode()).hexdigest())
        for c in cands[:PLANT_TRIES]:
            try:
                bad = _apply(c, src, files)
            except (KeyError, IndexError):
                continue
            if bad != files and _stands(g, bad, orig):
                return f"{c['op']} at {c['site']}", bad
    finally:
        shutil.rmtree(work, ignore_errors=True)
    return None


def _stands(g, files, orig):
    c = look(g, files)
    return c["compiles"] and all(c["tests"].get(k) == "PASS" for k, v in orig["tests"].items() if v == "PASS")


def compare(g, first, cur, model=MODEL):
    """The strict verdict on `cur` against `first`, with a neutral and a planted control in the same batch. Changes nothing."""
    orig = look(g, g.original())
    o, c = differing(first, cur)
    rec = {"changed": {"files": len(set(o) | set(c)), "lines": [size(o), size(c)]}}
    rec["as_tested"] = len(set(o) | set(c)) <= FILES and max(size(o), size(c)) <= LINES
    pairs = {"design": (c, o)}
    so = shown(o)
    n = neutral_control(so)
    if n:
        pairs["neutral"] = (so, n[1])
    p = planted_control(g, cur, orig)
    if p:
        pairs["planted"] = differing(cur, p[1])
    got = judge(pairs, model)
    rec["controls"] = {"neutral": {"edit": n[0], "verdict": got["neutral"][1], "ok": got["neutral"][1] is None} if n else None,
                       "planted": {"defect": p[0], "verdict": got["planted"][1], "ok": got["planted"][1] == "right"} if p else None}
    rec["answers"] = {k: v[0] for k, v in got.items()}
    rec["valid"] = all(x and x["ok"] for x in rec["controls"].values())
    rec["verdict"] = {"right": "better", "wrong": "worse", None: None}[got["design"][1]]
    return rec


def anchor(g, model=MODEL):
    """The tree accepted so far against the base (the original, in the author's hand if `hand` was done), with a
    neutral and a planted control in the same batch."""
    first, cur = base(g), g.current()
    if digest(first) == digest(cur):
        raise Refused("no step has been accepted: nothing to anchor")
    rec = dict(compare(g, first, cur, model), kind="anchor", tree=digest(cur), same_hand=any(s["kind"] == "hand" for s in g.steps()))
    if rec["valid"] and rec["verdict"] == "worse":
        good = [s for s in g.steps() if s["kind"] == "anchor" and s.get("valid") and s.get("verdict") != "worse"]
        back = good[-1]["tree"] if good else digest(first)
        rec["back_to"] = back
        rec = g.add(rec)
        g.accept(first if back == digest(first) else tree(g.p("trees", back)))
        return rec
    return g.add(rec)


# ---------------------------------------------------------------- reading the record

def heavy(findings):
    """The methods PMD calls complex, the worst first: [(decisions, class, method)]. The complexity of the worst method
    is the one measure of the analyzers that moves the way maintainers restructure (validation/study2c: 62% of the
    commits where it differs), so it is shown and points at what to work on. It accepts nothing."""
    out = []
    for x in findings:
        m = re.search(r"cyclomatic complexity of (\d+)", x["message"]) if x["tool"] == "pmd" and x["rule"] == "CyclomaticComplexity" and x["member"] else None
        if m:
            out.append((int(m.group(1)), x["class"], x["member"]))
    return sorted(out, reverse=True)


def status(g):
    first, cur = g.original(), g.current()
    orig, now = look(g, first), look(g, cur)
    steps = g.steps()
    tried = [s for s in steps if s["kind"] == "step"]
    anchors = [s for s in steps if s["kind"] == "anchor"]
    over, _ = baseline.over(now["findings"], orig["findings"])
    left, allowed = sum(baseline.left(now["findings"], orig["findings"]).values()), baseline.allowed(orig["findings"], g.config["share"])
    last = anchors[-1] if anchors else None
    return {"steps": len(tried), "accepted": sum(s["accepted"] for s in tried),
            "by_verdict": sum(s["accepted"] and s.get("verdict") == "better" for s in tried),
            "by_findings": sum(s["accepted"] and s.get("verdict") != "better" for s in tried),
            "findings": {"original": len(orig["findings"]), "now": len(now["findings"]), "left": left, "allowed": allowed, "over": over},
            "analyzers_goal_met": not over and left <= allowed,
            "worst_method": {"original": (heavy(orig["findings"]) or [[None]])[0][0], "now": (heavy(now["findings"]) or [[None]])[0][0]},
            "anchor": {k: last.get(k) for k in ("tree", "verdict", "valid", "as_tested", "same_hand")} if last else None,
            "anchor_is_current": bool(last) and last["tree"] == digest(cur),
            "same_hand": any(s["kind"] == "hand" for s in steps),
            "differs_from_original": digest(base(g)) != digest(cur)}


def weak(g, most=8):
    """What to work on next: where the analyzers find most of what is still to go, the repeated code, and what the
    judge said of the last steps it did not accept. Pointers, not goals: a step is judged by the gates alone."""
    orig, now = look(g, g.original()), look(g, g.current())
    was = analyzers.rules(orig["findings"])
    by_rule = collections.Counter(f"{x['tool']}:{x['rule']}" for x in now["findings"])
    by_class = collections.Counter(x["class"] for x in now["findings"])
    copies = [x for x in now["findings"] if x["tool"] == "cpd"]
    said = [{"what": s["what"], "why": [a["why"] for a in s.get("answers", [])]} for s in g.steps()
            if s["kind"] == "step" and not s["accepted"] and s.get("answers")][-3:]
    return {"rules": [{"rule": r, "now": n, "original": was.get(r, 0)} for r, n in by_rule.most_common(most)],
            "classes": [{"class": c, "findings": n} for c, n in by_class.most_common(most)],
            "methods": [{"decisions": n, "class": c, "method": m} for n, c, m in heavy(now["findings"])[:most]],
            "repeated": [{"where": x["class"], "also": x.get("also", []), "message": x["message"][:200]} for x in copies[:most]],
            "refused_lately": said}


def check(g):
    """Problems with the record: a broken chain, a step that does not start where the one before it ended, or a
    current tree that is not the one the record ends at."""
    problems, at, prev = [], g.config["original"], None
    if digest(g.original()) != g.config["original"]:
        problems.append("original/src is not the original this was started with")
    for s in g.steps():
        if s["prev"] != (canon.digest_obj(prev)[:16] if prev else ""):
            problems.append(f"line {s['n']}: the record before it was changed")
        if s["kind"] == "hand":
            if s["before"] != at or at != g.config["original"]:
                problems.append(f"line {s['n']}: the hand was changed after another step")
            at = s["after"]
        elif s["kind"] == "step":
            if s["before"] != at:
                problems.append(f"step {s['n']} does not start at the tree accepted before it")
            if s["accepted"]:
                if s.get("verdict") == "worse" or (s.get("verdict") != "better" and not s["findings"]["after"] < s["findings"]["before"]):
                    problems.append(f"step {s['n']} is marked accepted against the rule")
                if verdict(*s["answers"]) != {"better": "right", "worse": "wrong", None: None}[s.get("verdict")]:
                    problems.append(f"step {s['n']}: the verdict does not follow from the answers")
                at = s["after"]
        elif s.get("back_to"):
            at = s["back_to"]
        prev = s
    if digest(g.current()) != at:
        problems.append("current/ is not the tree the record ends at")
    return problems


# ---------------------------------------------------------------- the loop without a driver: an author per step

AUTHOR_TIMEOUT = 3600
STEP = """# One step

`src/` holds a Java library that works. Improve its **design** by exactly one step, and stop.

1. Read the code. Decide which single weakness of its design costs whoever owns it most: a class with two reasons to change, a rule
   that lives in several places, state or helpers that are more visible than they need be, a class that only passes calls on,
   a method that does too much for anyone to change it safely, a dependency that points the wrong way.
2. Make **one** coherent move that removes it: move a responsibility to where it belongs, split or merge classes, give a repeated
   rule one home, hide what is exposed, break a long method along its steps. Do not polish anything else on the way.
3. Keep it small: at most {files} files change, and a few hundred lines. A larger move is refused unread; make the first part of it.

What must stay as it is:
* every public and protected class and member, with its signature (other people's code calls them);
* what the code does, for every input and not only for the tested ones;
* the tests in `tests/` (do not edit them): `sh check.sh` compiles `src/` alone for Java 8 and runs them. It must end with `ALL PASS`;
* no comment or annotation that silences an analyzer.

`WEAK.md` lists where the analyzers find most and what was said about steps that were refused before. These are pointers, not goals:
the step is judged by senior developers who see only the code before and after, never a count, and who are unmoved by layout, naming
style or comments. A step that only tidies is refused. Do not repeat a refused step.

When you are done, write one sentence that says what the move is to `STEP.txt`. If nothing in this code is worth such a step, change
nothing and write the single word NOTHING to `STEP.txt`. Work only inside this directory. Nobody answers questions: decide and carry on.
"""
BOLD = """# The first move: re-design it

`src/` holds a Java library that works. Re-design it so that its design is as good as you can make it in one sitting: each class with
one clear reason to change, few and sensible dependencies, each rule in one place, helpers and state hidden where they belong, small clear
methods without needless indirection, likely changes local. Where a class does several jobs, split it along **all** of them, not one.
Later steps will refine what you leave; this is the move that sets the structure.

It has to stay within what can be judged: at most {files} files change or are added, and at most {lines} lines in them. If the library is
larger than that, re-design the part that needs it most.

What must stay as it is:
* every public and protected class and member, with its signature (other people's code calls them), and every call the code makes to a
  public or protected method that a subclass could override: subclasses rely on being asked;
* what the code does, for every input and not only for the tested ones;
* the tests in `tests/` (do not edit them): `sh check.sh` compiles `src/` alone for Java 8 and runs them. It must end with `ALL PASS`;
* no comment or annotation that silences an analyzer.

`WEAK.md` lists where the analyzers find most and what was said about steps that were refused before. These are pointers, not goals:
the result is judged by senior developers who see only the code before and after, never a count, and who are unmoved by layout, naming
style or comments.

When you are done, write one sentence that says what you changed to `STEP.txt`. Work only inside this directory. Nobody answers
questions: decide and carry on.
"""
CLEAN = """# One step: less for the analyzers to find

`src/` holds a Java library that works. `DUE.md` lists what the outside analyzers (PMD, its copy-paste detector, SpotBugs, Checkstyle)
find in it{which}. Remove as many of these findings as you can do **properly** in one sitting, and stop.

* Fix the cause: write the missing comment so that it says something, give the number a name, make the parameter final, remove the
  repetition. Never silence a finding with a comment or an annotation, and never make the code worse to please a rule: such a step is refused.
* Change nothing else. This is not the step to move responsibilities around.
* At most {files} files change. If the list is longer than that, take the classes on top.

What must stay as it is:
* every public and protected class and member, with its signature (other people's code calls them);
* what the code does, for every input and not only for the tested ones;
* the tests in `tests/` (do not edit them): `sh check.sh` compiles `src/` alone for Java 8 and runs them. It must end with `ALL PASS`.

When you are done, write one sentence that says what you fixed to `STEP.txt`. If nothing on the list can be fixed properly, change nothing
and write the single word NOTHING to `STEP.txt`. Work only inside this directory. Nobody answers questions: decide and carry on.
"""
CHECK = """#!/bin/sh
# compiles src/ alone for Java 8 and runs the tests that pass on the original
cd "$(dirname "$0")" && rm -rf .out && mkdir -p .out/classes .out/tests
javac --release 8 -nowarn -Xlint:-options -encoding UTF-8 -cp "lib/*" -d .out/classes $(find src -name '*.java') || { echo "src/ DOES NOT COMPILE"; exit 1; }
javac --release 8 -nowarn -Xlint:-options -encoding UTF-8 -cp ".out/classes:lib/*" -d .out/tests $(cat .tests-sources) || { echo "THE TESTS DO NOT COMPILE AGAINST src/ (a published member is gone?)"; exit 1; }
java -cp ".out/classes:.out/tests:tests:lib/*" org.junit.runner.JUnitCore $(cat .tests-classes) > .out/log 2>&1
python3 - <<'PY'
import re
log = open(".out/log", encoding="utf-8", errors="replace").read(); known = set(open(".tests-known").read().split())
failed = {m.group(2) + "#" + m.group(1) for m in re.finditer(r"^\\d+\\) (\\S+?)\\((\\S+?)\\)$", log, re.M)}
new = sorted(failed - known)
print("ALL PASS" if not new and re.search(r"^(OK|Tests run)", log, re.M) else "FAILING:\\n" + "\\n".join(new or [log[-1500:]]))
PY
"""


def author_command(model=MODEL):
    """argv of a process that makes one step in its working directory. $ARCHITECT_AUTHOR names any program that
    reads the task on stdin; the default is Claude Code with every customisation off, working in that directory."""
    import shlex
    own = os.environ.get("ARCHITECT_AUTHOR")
    if own:
        return shlex.split(own)
    if not shutil.which("claude"):
        raise Refused("no author to run: install Claude Code (`claude`), or set ARCHITECT_AUTHOR to a program that reads the task on stdin")
    return ["claude", "-p", "--safe-mode", "--strict-mcp-config", "--permission-mode", "auto", "--permission-prompts", "none",
            "--tools", "Bash,Read,Edit,Write,Glob,Grep", "--no-session-persistence", "--output-format", "json"] + (["--model", model] if model else [])


def due_text(found, original, only_over):
    """The findings an author is asked to remove, by class: those a rule has beyond the original, or all of them."""
    over, added = baseline.over(found, original)
    rows = added if only_over else found
    by = collections.defaultdict(list)
    for x in rows:
        by[x["class"]].append(f"  * line {x['line']}, {x['tool']}:{x['rule']}: {x['message'][:220]}")
    out = ["# What the analyzers find" + (" beyond the original" if only_over else ""), ""]
    for c, ls in sorted(by.items(), key=lambda kv: -len(kv[1])):
        out += [f"## {c} ({len(ls)})"] + ls + [""]
    return "\n".join(out)


def workspace(g, d, mode="design"):
    """A directory for the author of one step: the current sources, the tests, the jars, a check, and either the
    pointers for a design step or the list of findings for a step that removes findings (`due`: those beyond the
    original; `findings`: any)."""
    orig = look(g, g.original())
    shutil.rmtree(d, ignore_errors=True)
    write_tree(g.current(), os.path.join(d, "src"))
    shutil.copytree(g.p("original", "tests"), os.path.join(d, "tests"))
    os.makedirs(os.path.join(d, "lib"))
    for j in g.libs + g.test_libs:
        shutil.copyfile(j, os.path.join(d, "lib", os.path.basename(j)))
    passing = sorted({k.split("#")[0] for k, v in orig["tests"].items() if v == "PASS"})
    skip = set(orig["uncompiled_tests"])
    srcs = sorted(os.path.relpath(os.path.join(dp, f), d) for dp, _, fs in os.walk(os.path.join(d, "tests")) for f in fs
                  if f.endswith(".java") and os.path.relpath(os.path.join(dp, f), os.path.join(d, "tests")).replace(os.sep, "/") not in skip)
    for name, text in ((".tests-sources", "\n".join(srcs)), (".tests-classes", "\n".join(passing)),
                       (".tests-known", "\n".join(k for k, v in orig["tests"].items() if v != "PASS")),
                       ("check.sh", CHECK), ("STEP.md", STEP.format(files=FILES) if mode == "design" else BOLD.format(files=FILES, lines=LINES) if mode == "bold" else CLEAN.format(
                           files=FILES, which=" that it does not find in the original: new code brought them" if mode == "due" else ""))):
        with open(os.path.join(d, name), "w", encoding="utf-8") as f:
            f.write(text + "\n")
    if mode not in ("design", "bold"):
        with open(os.path.join(d, "DUE.md"), "w", encoding="utf-8") as f:
            f.write(due_text(look(g, g.current())["findings"], orig["findings"], mode == "due"))
        return d
    w = weak(g)
    lines = ["# Pointers (not goals)", "", "The methods with most decisions (the one count that tends to fall when maintainers restructure):"] \
        + [f"* {x['class']}#{x['method']}: {x['decisions']}" for x in w["methods"]] \
        + ["", "Where the analyzers find most:"] + [f"* {x['class']}: {x['findings']}" for x in w["classes"]] \
        + ["", "Repeated code:"] + [f"* {x['where']}: {x['message']}" for x in w["repeated"]] + ["", "Refused before:"]
    for s in [s for s in g.steps() if s["kind"] == "step" and not s["accepted"]][-6:]:
        lines.append(f"* {s['what']}: " + ("; ".join(s["problems"])[:600] if s.get("problems") else s["why"] + ". "
                                            + " | ".join(a["why"][:700] for a in s.get("answers", []))))
    with open(os.path.join(d, "WEAK.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    return d


def next_mode(g, dry, patience, stuck=None, bold=0):
    """What the next step is for. `due`: a rule finds more than in the original, so that comes first, unless an author
    was asked about exactly this (`stuck`) and could not remove it: some of it only a design move removes. `design`:
    a design move. `findings`: design moves have dried up and the owner's share of findings is not reached. None:
    nothing is left to try. dry: {mode: steps of that kind in a row that were refused or not made}. `bold`: how many
    tries are left for a first bold re-design (validation/study3 found one go preferred to small steps); it comes first."""
    s = status(g)
    if bold and not s["by_verdict"]:
        return "bold"             # the move that sets the structure comes before anything else, and is tried `bold` times at most
    if s["findings"]["over"] and s["findings"]["over"] != stuck:
        return "due"
    if dry["design"] < patience:
        return "design"
    if not s["analyzers_goal_met"] and dry["findings"] < patience:
        return "findings"
    return None


def run(g, steps, author_model=MODEL, judge_model=MODEL, every=5, patience=3, say=lambda *a: None, bold=0):
    """Up to `steps` steps, each by a fresh author, in the order `next_mode` gives; an anchor after every `every`
    accepted steps and at the end. With `bold`, the first design move is a whole re-design within the size that can be
    judged, tried up to that many times, and small steps follow. Returns what happened."""
    out, dry, since, stuck = [], {"design": 0, "findings": 0}, 0, None

    def hold():
        a = anchor(g, judge_model)
        out.append({"anchor": a["verdict"], "valid": a["valid"], "back_to": a.get("back_to")})
        say(f"anchor: {a['verdict'] or 'no verdict'} against the original" + ("" if a["valid"] else " (does not count)") + (", the tree went back" if a.get("back_to") else ""))
    for _ in range(steps):
        mode = next_mode(g, dry, patience, stuck, bold)
        bold -= mode == "bold"
        if mode is None:
            break
        over = status(g)["findings"]["over"]
        d = workspace(g, os.path.join(g.dir, "work"), mode)
        env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDECODE", "CLAUDE_CODE_", "ARCHITECT_RUN"))
               or k in ("CLAUDE_CODE_OAUTH_TOKEN", "CLAUDE_CODE_USE_BEDROCK", "CLAUDE_CODE_USE_VERTEX")}
        try:
            r = subprocess.run(author_command(author_model), input=canon.read_text(os.path.join(d, "STEP.md")), capture_output=True,
                               text=True, cwd=d, env=env, timeout=AUTHOR_TIMEOUT)
            failed = f"exit {r.returncode}: {(r.stderr or r.stdout)[-300:]}" if r.returncode else None
        except subprocess.TimeoutExpired:
            failed = "the author did not finish in time"
        p = os.path.join(d, "STEP.txt")
        what = canon.read_text(p).strip() if os.path.exists(p) else ""
        if failed or not what or what.upper().startswith("NOTHING") or digest(tree(os.path.join(d, "src"))) == digest(g.current()):
            if mode == "due":
                stuck = over
            elif mode != "bold":
                dry[mode] += 1
            out.append({"made": False, "mode": mode, "why": failed or ("the author found nothing worth a step" if what else "the author wrote no STEP.txt")})
            say(f"no {mode} step: {out[-1]['why']}")
            continue
        rec = attempt(g, os.path.join(d, "src"), f"[{mode}] {what}", judge_model)
        out.append({"made": True, "mode": mode, "n": rec["n"], "accepted": rec["accepted"], "what": rec["what"]})
        say(f"step {rec['n']} {'ACCEPTED' if rec['accepted'] else 'refused'}: {rec['what'][:160]}")
        if mode == "due":
            stuck = None if rec["accepted"] else over
        elif mode != "bold":
            dry[mode] = 0 if rec["accepted"] else dry[mode] + 1
        if rec["accepted"] and mode in ("design", "bold"):
            dry["findings"] = 0                       # new code: there may be something to remove again
        since += rec["accepted"]
        if since >= every:
            since = 0
            hold()
    s = status(g)
    if s["differs_from_original"] and not s["anchor_is_current"]:
        hold()
    shutil.rmtree(os.path.join(g.dir, "work"), ignore_errors=True)
    return {"events": out, "status": status(g)}


# ---------------------------------------------------------------- the same hand on both sides

HAND = os.path.join(HERE, "suite", "hand.md")
SHAPE = os.path.join(HERE, "suite", "Shape.java")
CHUNK, MOVED = 800, 0.15        # lines one author rewrites; the share of them that has to change


def shape(g, files):
    """{file: its declarations, sorted} (suite/Shape.java, which only parses), or None if a file does not parse."""
    work = tempfile.mkdtemp(prefix="architect-shape-")
    try:
        t = os.path.realpath(work)
        write_tree(files, t)
        r = subprocess.run(["java", "-cp", structure.tool(g.cache, SHAPE), "Shape"] + [os.path.join(t, f) for f in sorted(files)],
                           capture_output=True, text=True)
        if r.returncode:
            return None
        out, cur = {}, None
        for x in r.stdout.split("\n"):
            if x.startswith("FILE "):
                cur = os.path.relpath(x[5:], t).replace(os.sep, "/")
                out[cur] = []
            elif x and cur:
                out[cur].append(x)
        return out if set(out) == set(files) else None
    finally:
        shutil.rmtree(work, ignore_errors=True)


def moved(a, b):
    """The share of a's lines that b does not have in place."""
    n = sum(len(t.split("\n")) for t in a.values())
    same = sum(m.size for f in a for m in difflib.SequenceMatcher(None, a[f].split("\n"), b.get(f, "").split("\n"), autojunk=False).get_matching_blocks())
    return 1 - same / n if n else 0.0


def base(g):
    """The tree every later tree is compared with: the original in the author's hand if that step was made, else the original."""
    done = [s for s in g.steps() if s["kind"] == "hand"]
    return tree(g.p("trees", done[-1]["after"])) if done else g.original()


def parts(files):
    """The files in parts of at most CHUNK lines, one author each (a longer file is a part of its own)."""
    groups, cur, n = [], [], 0
    for f in sorted(files):
        k = files[f].count("\n") + 1
        if cur and n + k > CHUNK:
            groups.append(cur)
            cur, n = [], 0
        cur.append(f)
        n += k
    return groups + [cur]


def hand_problem(g, first, was, orig, new):
    """Why the rewriting `new` of some files of `first` is sent back to its author, or None. `was`: the structure of `first`."""
    now = shape(g, new)
    if now is None:
        return "a listed file is gone or no longer parses"
    if any(now[f] != was[f] for f in new):
        return "the structure differs in " + ", ".join(f for f in sorted(new) if now[f] != was[f])[:300]
    if moved({f: first[f] for f in new}, new) < MOVED:
        return "hardly anything was rewritten"
    return "; ".join(gates(g, dict(first, **new), orig)[1])[:1500] or None


def hand(g, author_model=MODEL, say=lambda *a: None):
    """The step before all others: fresh authors rewrite the original in their own hand, a part of the files each, and a
    program proves that no declaration changed. The judge is swayed by the hand that wrote a side (validation/study2e);
    after this step both sides of every comparison are in the same hand. Nobody judges this step: it is held to the
    structure, the API, the tests, and to having rewritten enough."""
    first = g.original()
    if digest(g.current()) != digest(first) or any(s["kind"] == "hand" for s in g.steps()):
        raise Refused("the hand is changed before any other step, and once")
    orig, was = look(g, first), shape(g, first)
    if was is None:
        raise Refused("the original does not parse with this Java: its structure cannot be compared")
    groups = parts(first)
    env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDECODE", "CLAUDE_CODE_", "ARCHITECT_RUN"))
           or k in ("CLAUDE_CODE_OAUTH_TOKEN", "CLAUDE_CODE_USE_BEDROCK", "CLAUDE_CODE_USE_VERTEX")}

    def one(i):
        files, why = groups[i], None
        for _ in range(2):
            d = workspace(g, os.path.join(g.dir, "work", f"hand{i}"))
            task = canon.read_text(HAND) + "".join(f"* `src/{f}`\n" for f in files) + (f"\nA first try was sent back: {why}\n" if why else "")
            try:
                r = subprocess.run(author_command(author_model), input=task, capture_output=True, text=True, cwd=d, env=env, timeout=AUTHOR_TIMEOUT)
                why = f"the author failed (exit {r.returncode})" if r.returncode else None
            except subprocess.TimeoutExpired:
                why = "the author did not finish in time"
            got = tree(os.path.join(d, "src"))
            new = {f: got.get(f, "") for f in files}
            if not why:            # held like any step, so that what is wrong is sent back to the author who did it
                why = hand_problem(g, first, was, orig, new)
            if not why:
                return new
            say(f"part {i + 1} of {len(groups)} sent back: {why}")
        raise Refused(f"part {i + 1} of {len(groups)} could not be rewritten: {why}")
    with concurrent.futures.ThreadPoolExecutor(min(6, len(groups))) as ex:
        done = list(ex.map(one, range(len(groups))))
    shutil.rmtree(os.path.join(g.dir, "work"), ignore_errors=True)
    new = dict(first)
    for part in done:
        new.update(part)
    c, problems = gates(g, new, orig)
    if shape(g, new) != was:
        problems.append("the structure differs from the original's")
    if problems:
        raise Refused("the parts do not stand together: " + "; ".join(problems))
    rec = g.add({"kind": "hand", "before": digest(first), "after": digest(new), "accepted": True, "files": len(new), "parts": len(groups),
                 "moved": round(moved(first, new), 3), "findings": {"before": len(orig["findings"]), "after": len(c["findings"])}})
    g.accept(new)
    return rec
