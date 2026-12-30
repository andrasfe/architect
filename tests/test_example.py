"""The worked example end to end (DESIGN.md §10), on HotSpot. Needs java/javac/javap and
either network access to Maven Central or a warm cache (ARCHITECT_CACHE)."""
import contextlib
import io
import json
import os
import shutil
import subprocess
import sys
import tempfile
import unittest

from architect import canon, cli, explain, hotspot, machine, plans, verify
from architect.state import Run

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
_J2L = {}


def setUpModule():
    # these are runs without jvm2lean's gates (a machine where they run would add the evidence
    # step to every run); tests/test_model.py has the runs that use them
    for k in ("ARCHITECT_JVM2LEAN",):
        if k in os.environ:
            _J2L[k] = os.environ.pop(k)
    _clear_capabilities()


def _clear_capabilities():
    from architect import jvm2lean
    for f in ("capabilities", "checkout_dir"):
        fn = getattr(jvm2lean, f, None)
        if hasattr(fn, "cache_clear"):
            fn.cache_clear()


def tearDownModule():
    os.environ.update(_J2L)
    _clear_capabilities()


SCRIPTED = os.path.join(HERE, "examples", "commons-lang3-replace", "scripted")


def read(p):
    with open(p, encoding="utf-8") as f:
        return f.read()


def write(p, text):
    with open(p, "w", encoding="utf-8") as f:
        f.write(text)


def demo(d, *extra):
    buf = io.StringIO()
    with contextlib.redirect_stdout(buf):
        code = cli.main(["demo", "--dir", d, "--json", *extra])
    return code, json.loads(buf.getvalue().strip().splitlines()[-1])


def put_work(run, node, files):
    w = run.p("nodes", node, "work")
    shutil.rmtree(w, ignore_errors=True)
    shutil.copytree(files, w)
    return w


def state_files(d):
    out = {}
    for dp, dns, fs in os.walk(d):
        dns[:] = [x for x in dns if x not in (".cache",)]
        for f in fs:
            p = os.path.join(dp, f)
            with open(p, "rb") as fh:
                out[os.path.relpath(p, d)] = fh.read()
    return out


def without_cases(path, sig):
    """Take an entry's cases out of a case spec."""
    c = json.loads(read(path))
    for k in ("entries", "literal"):
        if k in c:
            c[k] = [e for e in c[k] if e["sig"] != sig]
    write(path, json.dumps(c))


def git(d, *a):
    return subprocess.run(["git", "-C", d, "-c", "user.name=t", "-c", "user.email=t@example.invalid",
                           "-c", "commit.gpgsign=false", *a], check=True, capture_output=True, text=True).stdout


def some_plans(**chosen):
    """Three plans; the scripted judge of test_design puts `big`, which gets `chosen` too, first."""
    idea = "The original keeps the rule in two places and mixes reading with writing, so " + "each change touches both " * 4
    return {n: dict({"idea": idea, "classes": {f"p.{n}{i}": "does one thing" for i in range(k)}}, **(chosen if n == "big" else {}))
            for n, k in (("small", 1), ("mid", 2), ("big", 3))}


def compared(ps, orders):
    """A record of a comparison with these orders."""
    changes = {"changes": [{"id": "X1", "change": "c", "why": "w"}]}
    judges = [{"letters": plans.letters(ps, i), "order": o, "why": "w", "plans": {n: {"strongest": "s", "weakest": "w", "touches": {"X1": []}} for n in ps}}
              for i, o in enumerate(orders)]
    return {"version": plans.VERSION, "changes": machine.canon.digest_obj(changes)[:16], "plans": ps, "judges": judges, "models": ["m"] * 3,
            "choice": plans.choose(sorted(ps), orders)}, changes


class Example(unittest.TestCase):
    def after_split(self, name):
        """A copy of the demo's run, replayed up to the frozen split of N0 (N1, N2 open)."""
        d = os.path.join(self.tmp, name)
        shutil.copytree(self.dir, d)
        run = Run(d)
        for n in ("N1", "N2"):
            shutil.rmtree(run.p("nodes", n))
        for f in ("tree.lock", "grades.lock", "budget.json", "runlog.jsonl", "roots.lock"):
            os.remove(run.p(f))
        shutil.rmtree(run.p("hybrids"))
        shutil.rmtree(run.p("lessons"), ignore_errors=True)
        _, key = machine.run_loop(run)                 # harvest, approved automatically
        self.assertEqual(key, "await-proposal")
        return run

    @classmethod
    def setUpClass(cls):
        cls.tmp = tempfile.mkdtemp(prefix="architect-test-")
        cls.code, cls.out = demo(cls.tmp)
        cls.dir = cls.out["final"]["dir"]

    @classmethod
    def tearDownClass(cls):
        shutil.rmtree(cls.tmp, ignore_errors=True)

    def test_1_demo_reaches_done(self):
        self.assertEqual(self.code, 0)
        self.assertEqual(self.out["final"]["tree"], {"N0": "frozen", "N1": "leaf", "N2": "leaf", "N3": "leaf"})
        steps = {s["step"]: s["result"] for s in self.out["transcript"]}
        closed = [s for s in self.out["transcript"] if "closed-world" in s["step"]][0]["result"]
        self.assertEqual(closed["result"], "rejected")
        self.assertEqual(closed["gate"], "realizability")          # §10.5: caught before freezing
        self.assertEqual(steps["architect submit N1 prove"]["result"], "unavailable")
        # nothing is graded above what was shown: no Lean, no model here -> G1 everywhere
        self.assertEqual(set(self.out["final"]["grades"].values()), {"G1"})

    def test_2_state_check_passes_and_catches_edits(self):
        run = Run(self.dir)
        self.assertTrue(verify.verify(run)["ok"])
        r1 = run.p("harvest", "statements", "R1.lean")
        orig = read(r1)
        try:
            write(r1, orig.replace("ReplaceRoot", "ReplaceRoot  -- weaker?\n "))
            v = verify.verify(run)
            self.assertFalse(v["ok"])
            self.assertTrue(any(p.startswith("R1: statement changed") for p in v["problems"]))
        finally:
            write(r1, orig)
        c = run.p("nodes", "N3", "contract", "contracts", "ReplaceSpec.lean")
        orig = read(c)
        try:
            write(c, orig + "-- edited\n")
            self.assertTrue(any(p.startswith("N3: frozen contract changed") for p in verify.verify(run)["problems"]))
        finally:
            write(c, orig)

    def test_2b_hand_edits_to_state_are_caught(self):
        run = Run(self.dir)
        v = verify.verify(run, full=True)            # replay from log + records, byte for byte
        self.assertTrue(v["ok"], v["problems"])
        g = run.p("grades.lock")
        orig = read(g)
        try:                                         # an unverified mark must match the record's scan
            gl = json.loads(orig)
            k = next(k for k, o in gl["obligations"].items() if o["kind"] == "contract")
            gl["obligations"][k]["unverified"] = {"network": ["x"]}
            write(g, json.dumps(gl, indent=2, sort_keys=True) + "\n")
            self.assertTrue(any("marks it unverified" in p for p in verify.verify(run)["problems"]))
        finally:
            write(g, orig)
        t = run.p("tree.lock")
        orig_t = read(t)
        try:                                         # an older state format is refused, not misread
            write(t, orig_t.replace('"format": 2,', '"format": 1,'))
            self.assertTrue(any("state format" in p for p in verify.verify(run)["problems"]))
        finally:
            write(t, orig_t)
        try:
            gl = json.loads(orig)
            for o in gl["obligations"].values():
                o["grade"] = "G4"
            write(g, json.dumps(gl, indent=2, sort_keys=True) + "\n")
            self.assertTrue(any("does not follow from its recorded gates" in p for p in verify.verify(run)["problems"]))
        finally:
            write(g, orig)
        leaf = run.p("nodes", "N1", "leaf", "CsMatcher.java")
        orig = read(leaf)
        try:
            write(leaf, orig.replace("text.indexOf(pattern, from)", "text.indexOf(pattern, from) + 0"))
            self.assertTrue(any("frozen source" in p for p in verify.verify(run)["problems"]))
        finally:
            write(leaf, orig)
        cfg = run.p("run.json")
        orig = read(cfg)
        try:
            write(cfg, orig.replace('"seed": 20261202', '"seed": 1'))
            self.assertTrue(any("approval" in p for p in verify.verify(Run(self.dir))["problems"]))
        finally:
            write(cfg, orig)

    def test_3_replay_reproduces_the_run(self):
        """Keep only the inputs and the records of accepted work; the orchestrator alone must
        reproduce every state file byte for byte (§16.4)."""
        d = os.path.join(self.tmp, "replay")
        shutil.copytree(self.dir, d)
        for f in ("roots.lock", "tree.lock", "grades.lock", "budget.json", "runlog.jsonl"):
            os.remove(os.path.join(d, f))
        shutil.rmtree(os.path.join(d, "hybrids"))
        for n in os.listdir(os.path.join(d, "nodes")):
            for sub in os.listdir(os.path.join(d, "nodes", n)):
                if sub != "records":
                    shutil.rmtree(os.path.join(d, "nodes", n, sub))
        run = Run(d)
        _, key = machine.run_loop(run)
        self.assertEqual(key, "done")
        a, b = state_files(self.dir), state_files(d)
        self.assertEqual(sorted(a), sorted(b))
        for f in a:
            self.assertEqual(a[f], b[f], f)

    def test_4_bad_leaf_is_rejected(self):
        d = os.path.join(self.tmp, "badleaf")
        shutil.copytree(self.dir, d)
        run = Run(d)
        # go back to the state after the split: drop the two leaves by replaying only N0
        for n in ("N1", "N2"):
            shutil.rmtree(run.p("nodes", n, "records"))
        for f in ("tree.lock", "grades.lock", "budget.json", "runlog.jsonl"):
            os.remove(run.p(f))
        shutil.rmtree(run.p("hybrids"))
        os.remove(run.p("roots.lock"))
        _, key = machine.run_loop(run)                 # harvest, approved automatically
        self.assertEqual(key, "await-proposal")
        bad = os.path.join(self.tmp, "bad-ci")
        shutil.copytree(os.path.join(SCRIPTED, "N2-implement"), bad)
        write(os.path.join(bad, "CiMatcher.java"), '''package org.apache.commons.lang3;
final class CiMatcher implements Matcher {
    public int find(String text, String pattern, int from) {
        // lower-cases both sides: not the JDK's case-insensitive match (E8)
        return text.toLowerCase(java.util.Locale.ROOT).indexOf(pattern.toLowerCase(java.util.Locale.ROOT), from);
    }
}
''')
        before = state_files(d)
        put_work(run, "N2", bad)
        r = machine.submit(run, "N2", "implement")
        self.assertEqual(r["result"], "rejected")
        self.assertIn(r["gate"], ("contract", "end-to-end"))
        after = {k: v for k, v in state_files(d).items() if "/work/" not in k}
        self.assertEqual(before, after)                     # state unchanged on a rejection
        # a leaf that calls old code is an adapter, not a leaf
        old = os.path.join(self.tmp, "old-ci")
        shutil.copytree(os.path.join(SCRIPTED, "N2-implement"), old)
        write(os.path.join(old, "CiMatcher.java"), '''package org.apache.commons.lang3;
final class CiMatcher implements Matcher {
    public int find(String text, String pattern, int from) {
        return Strings.CI.indexOf(text, pattern, from);
    }
}
''')
        put_work(run, "N2", old)
        r = machine.submit(run, "N2", "implement")
        self.assertEqual((r["result"], r["gate"]), ("rejected", "leaf-shape"))
        # ... also when the old code is called from a nested class, a class outside the
        # declared ones, or through reflection
        sneaky = {
            "nested": """package org.apache.commons.lang3;
final class CiMatcher implements Matcher {
    public int find(final String text, final String pattern, final int from) {
        return new Object() { int go() { return StringUtils.indexOfIgnoreCase(text, pattern, from); } }.go();
    }
}
""",
            "undeclared": """package org.apache.commons.lang3;
final class CiMatcher implements Matcher {
    public int find(String text, String pattern, int from) { return Helper.go(text, pattern, from); }
}
final class Helper {
    static int go(String t, String p, int f) { return StringUtils.indexOfIgnoreCase(t, p, f); }
}
""",
            "reflection": """package org.apache.commons.lang3;
final class CiMatcher implements Matcher {
    public int find(String text, String pattern, int from) {
        try {
            return (Integer) Class.forName("org.apache.commons.lang3.StringUtils")
                .getMethod("indexOfIgnoreCase", CharSequence.class, CharSequence.class, int.class).invoke(null, text, pattern, from);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
}
"""}
        for label, src in sneaky.items():
            w = os.path.join(self.tmp, "sneaky-" + label)
            shutil.copytree(os.path.join(SCRIPTED, "N2-implement"), w)
            write(os.path.join(w, "CiMatcher.java"), src)
            put_work(run, "N2", w)
            r = machine.submit(run, "N2", "implement")
            self.assertEqual((r["result"], r["gate"]), ("rejected", "leaf-shape"), label)

    def test_5_illegal_moves(self):
        d = os.path.join(self.tmp, "illegal")
        shutil.copytree(self.dir, d)
        run = Run(d)
        for f in ("roots.lock", "tree.lock", "grades.lock", "budget.json", "runlog.jsonl"):
            os.remove(run.p(f))
        for n in os.listdir(run.p("nodes")):
            shutil.rmtree(run.p("nodes", n))
        shutil.rmtree(run.p("hybrids"))
        machine.run_loop(run)                          # harvest, approved automatically
        roots = run.roots()
        approval = roots.pop("approval")
        run.write("roots.lock", roots)
        put_work(run, "N0", os.path.join(SCRIPTED, "N0-propose"))
        r = machine.submit(run, "N0", "propose")       # before roots.lock is approved
        self.assertEqual((r["result"], r["gate"]), ("rejected", "state"))
        roots["approval"] = dict(approval, by="someone")   # a hand-written approval is not architect's
        run.write("roots.lock", roots)
        self.assertFalse(machine.roots_approved(run)[0])
        roots["approval"] = approval
        run.write("roots.lock", roots)
        self.assertTrue(machine.roots_approved(run)[0])
        # glue that rewrites a method outside its interface
        w = os.path.join(self.tmp, "glue-outside")
        shutil.copytree(os.path.join(SCRIPTED, "N0-propose"), w)
        p = json.loads(read(os.path.join(w, "proposal.json")))
        p["glue"]["rewrites"]["org.apache.commons.lang3.StringUtils"][
            "public static boolean isEmpty(final CharSequence cs)"] = "return cs == null;"
        write(os.path.join(w, "proposal.json"), json.dumps(p))
        put_work(run, "N0", w)
        r = machine.submit(run, "N0", "propose")
        self.assertEqual((r["result"], r["gate"]), ("rejected", "glue"))
        # a child contract that imports a module it does not list
        w = os.path.join(self.tmp, "bad-import")
        shutil.copytree(os.path.join(SCRIPTED, "N0-propose"), w)
        f = os.path.join(w, "contracts", "FindCS.lean")
        write(f, read(f).replace("import Architect.Find", "import Architect.Find\nimport Architect.Evil.Find"))
        put_work(run, "N0", w)
        r = machine.submit(run, "N0", "propose")
        self.assertEqual((r["result"], r["gate"]), ("rejected", "syntax"))
        # budget spent: no more submissions at that node
        b = run.budget()
        b["used"][machine.contract_key(run, run.tree(), "N0")] = b["limit"]
        run.write("budget.json", b)
        put_work(run, "N0", os.path.join(SCRIPTED, "N0-propose"))
        r = machine.submit(run, "N0", "propose")
        self.assertEqual((r["result"], r["gate"]), ("rejected", "state"))


    def test_6_next_lists_every_independent_node(self):
        run = self.after_split("parallel")
        a = machine.decide(run)
        self.assertEqual(a["action"], "work")
        self.assertEqual([x["node"] for x in a["actions"]], ["N1", "N2"])
        self.assertTrue(all("concerns" in x and "nogoods" in x for x in a["actions"]))
        # the old code under each adapter was scanned; this path of commons-lang3 has no concerns
        self.assertEqual({x["node"]: x["concerns"] for x in a["actions"]}, {"N1": {}, "N2": {}})

    def test_7_revisit_leaves_a_nogood(self):
        run = self.after_split("revisit")
        key = machine.contract_key(run, run.tree(), "N0")
        rec_before = machine.record_key(run, "N0", "propose")
        r = machine.revisit(run, "N0", "a cheaper split looks possible")
        self.assertEqual((r["result"], sorted(r["withdrawn"])), ("revisited", ["N1", "N2", "N3"]))
        les = run.lessons(key)
        self.assertEqual([g["kind"] for g in les["nogoods"]], ["cost"])
        self.assertEqual(run.budget()["revisits"], {key: 1})
        self.assertEqual(run.budget()["used"], {})               # not charged to the discovery budget
        # the record of the withdrawn split is not replayed: its key changed with the nogood
        self.assertNotEqual(machine.record_key(run, "N0", "propose"), rec_before)
        self.assertEqual(machine.decide(run)["action"], "work")
        # and the same split is refused, also under new child ids
        w = os.path.join(self.tmp, "renamed")
        shutil.copytree(os.path.join(SCRIPTED, "N0-propose"), w)
        pj = os.path.join(w, "proposal.json")
        write(pj, read(pj).replace('"N1"', '"N4"').replace('"N2"', '"N5"').replace('"N3"', '"N6"'))
        put_work(run, "N0", w)
        r = machine.submit(run, "N0", "propose")
        self.assertEqual((r["result"], r["gate"]), ("rejected", "lessons"), r)
        with self.assertRaises(machine.Rejected):
            machine.revisit(run, "N0", "again")                  # N0 is open now: nothing to withdraw
        shutil.rmtree(run.p("nodes", "N0", "work"))
        v = verify.verify(run, full=True)                       # the revisit replays from the log
        self.assertTrue(v["ok"], v["problems"])

    def test_8_worktree_per_node(self):
        run = self.after_split("worktrees")
        repo = run.dir
        git(repo, "init", "-q")
        git(repo, "add", "-A")
        git(repo, "commit", "-q", "-m", "state after the split")
        wt = os.path.join(self.tmp, "wt-N1")
        a = machine.assign(run, "N1", wt)
        sub = Run(a["run"])
        self.assertIn("assigned to N1", machine.legal(sub, "N2"))
        self.assertIsNone(machine.legal(sub, "N1"))

        def hook(path):
            ev = json.dumps({"tool_input": {"file_path": path}})
            return subprocess.run([sys.executable, "-m", "architect.hooks", "pre-tool-use"], input=ev, text=True,
                                  capture_output=True, cwd=HERE).returncode
        self.assertEqual(hook(sub.p("nodes", "N1", "work", "proposal.json")), 0)
        self.assertEqual(hook(sub.p("nodes", "N2", "work", "proposal.json")), 2)
        self.assertEqual(hook(run.p("nodes", "N2", "work", "proposal.json")), 0)   # the main checkout is not scoped
        put_work(sub, "N1", os.path.join(SCRIPTED, "N1-implement"))
        self.assertTrue(machine.check(sub, "N1", sub.p("nodes", "N1", "work"))["passed"])
        # state changes are refused inside the worktree, and next there names only its node
        self.assertEqual(machine.submit(sub, "N1", "implement")["gate"], "state")
        self.assertEqual([x["node"] for x in machine.decide(sub)["actions"]], ["N1"])
        # other work already in the main checkout is not overwritten
        put_work(run, "N1", os.path.join(SCRIPTED, "N2-implement"))
        with self.assertRaises(machine.Rejected):
            machine.take_work(run, "N1", wt)
        shutil.rmtree(run.p("nodes", "N1", "work"))
        # a retry after fixing the work in the worktree replaces what was taken from it before
        machine.take_work(run, "N1", wt)
        f = sub.p("nodes", "N1", "work", "proposal.json")
        write(f, read(f).replace('"rationale": "', '"rationale": "retry: '))
        machine.take_work(run, "N1", wt)
        self.assertIn("retry: ", read(run.p("nodes", "N1", "work", "proposal.json")))
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            code = cli.main(["--run", run.dir, "--json", "submit", "N1", "implement", "--from", wt])
        self.assertEqual(code, 0, buf.getvalue())
        self.assertEqual(run.tree()["nodes"]["N1"]["status"], "leaf")


    def test_10_explain_blames_a_wrong_leaf_not_a_contract(self):
        """§14.2: a leaf that breaks its own contract on a call the root makes is reported as
        the leaf's fault, so no climb is suggested."""
        run = self.after_split("explain-leaf")
        self.assertEqual(run.tree()["nodes"]["N0"]["status"], "frozen")
        w = put_work(run, "N1", os.path.join(SCRIPTED, "N1-implement"))
        src = os.path.join(w, "CsMatcher.java")
        write(src, read(src).replace("text.indexOf(pattern, from)", "text.indexOf(pattern, from + 1)"))
        r = explain.explain(run, "N1")
        self.assertEqual((r["verdict"], r["nodes"]), ("implementation", ["N1"]), r["advice"])
        self.assertNotIn("climb", r)

    def test_9_climb_after_a_too_weak_contract(self):
        """DESIGN.md §14: a leaf that meets a too-weak contract fails the end-to-end check; the
        climb withdraws the split, the same split is then a nogood, and a stronger one under
        new ids reaches done. Replay reproduces it all byte for byte."""
        code, out = demo(os.path.join(self.tmp, "climb"), "--climb")
        self.assertEqual(code, 0)
        steps = [s["result"] for s in out["transcript"]]
        last = next(r for s, r in zip(out["transcript"], steps) if "last match" in s["step"])
        self.assertEqual((last["result"], last["gate"]), ("rejected", "end-to-end"))
        # §14.2: the explanation is found by tracing the failing root calls, not by hand
        ex = next(r for s, r in zip(out["transcript"], steps) if s["step"].startswith("architect explain N2"))
        self.assertEqual((ex["verdict"], ex["explanation"], ex["climb"]["target"]), ("contract", ["N2", "N3"], "N0"))
        climbed = next(r for r in steps if r.get("result") == "climbed")
        self.assertEqual((climbed["target"], climbed["withdrawn"]), ("N0", ["N1", "N2", "N3"]))
        again = next(r for s, r in zip(out["transcript"], steps) if "the withdrawn split again" in s["step"])
        self.assertEqual((again["result"], again["gate"]), ("rejected", "lessons"))
        self.assertIn("nogood", again["explanation"])
        banned = next(r for s, r in zip(out["transcript"], steps) if "the banned contract" in s["step"])
        self.assertEqual((banned["result"], banned["gate"]), ("rejected", "lessons"))
        self.assertIn("N5's contract was banned", banned["explanation"])
        self.assertEqual(out["final"]["tree"], {"N0": "frozen", "N1": "withdrawn", "N2": "withdrawn", "N3": "withdrawn",
                                                "N4": "leaf", "N5": "leaf", "N6": "leaf"})
        run = Run(out["final"]["dir"])
        # §14.4: the children whose contracts did not change kept their work
        t = run.tree()["nodes"]
        self.assertEqual((t["N4"].get("survived_from"), t["N6"].get("survived_from"), t["N5"].get("survived_from")),
                         ("N1", "N3", None))
        self.assertEqual(t["N4"]["impl"]["sources"], ["nodes/N1/leaf/CsMatcher.java"])
        nxt = next(r for s, r in zip(out["transcript"], steps) if "only N5 is open" in s["step"])
        self.assertEqual(nxt["open"], ["N5"])
        self.assertEqual(list(run.budget()["used"].values()), [1])
        les = run.lessons(machine.contract_key(run, run.tree(), "N0"))
        self.assertEqual([l["kind"] for l in les["lessons"]], ["ban-contract"])
        self.assertEqual(len(les["lessons"][0]["contracts"]), 1)
        self.assertEqual([g["kind"] for g in les["nogoods"]], ["discovery"])
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], v["problems"])


MATH3 = os.path.join(HERE, "examples", "commons-math3")


class TargetDesign(unittest.TestCase):
    """§17: a target design on the finished demo run. Done waits for its goals; a round of
    improvement that gains nothing counts, and two in a row stop the run at a plateau; the
    rounds replay, and the target files cannot be edited or loosened."""

    @classmethod
    def setUpClass(cls):
        cls.tmp = tempfile.mkdtemp(prefix="architect-target-")
        cls.code, cls.out = demo(cls.tmp)
        cls.dir = cls.out["final"]["dir"]

    @classmethod
    def tearDownClass(cls):
        shutil.rmtree(cls.tmp, ignore_errors=True)

    def test_rounds_until_plateau(self):
        run = Run(self.dir)
        self.assertEqual(machine.decide(run)["action"], "done")
        a = machine.audit(run)
        self.assertEqual(a["target"], "default (none adopted)")
        self.assertIn("live_cc", [g["goal"] for g in a["goals"]])
        bad = os.path.join(self.tmp, "bad.json")
        write(bad, json.dumps({"budgets": {"live_cc": -1, "nosuch": 1}}))
        with self.assertRaises(machine.Rejected):
            machine.adopt_target(run, bad)
        t1 = os.path.join(self.tmp, "t1.json")
        write(t1, json.dumps({"_doc": "a budget no design can meet", "budgets": {"live_cc": 0}, "rounds": 4}))
        with self.assertRaises(machine.Rejected) as x:     # a design is chosen among several first (§18.14)
            machine.adopt_target(run, t1)
        self.assertIn("no design is chosen yet", str(x.exception))
        rec, changes = compared(some_plans(), [["big", "mid", "small"]] * 3)
        machine.record_changes(run, changes)
        machine.record_plans(run, rec)
        r = machine.adopt_target(run, t1)
        self.assertEqual(r["file"], "targets/T1.json")
        a = machine.decide(run)
        self.assertEqual(a["action"], "improve")
        self.assertIn("live_cc", [g["goal"] for g in a["unmet"]])
        with self.assertRaises(machine.Rejected):         # only a leaf is reopened, toward an unmet goal
            machine.reopen(run, "N0", "live_cc")
        with self.assertRaises(machine.Rejected):
            machine.reopen(run, "N1", "api_removed")
        # a looser target is refused
        t2 = os.path.join(self.tmp, "t2.json")
        write(t2, json.dumps({"budgets": {"live_cc": 5}, "rounds": 4}))
        with self.assertRaises(machine.Rejected):
            machine.adopt_target(run, t2)
        leaf_dir = os.path.join(SCRIPTED, "N1-implement")
        for _ in range(2):                                 # two rounds that change nothing
            machine.reopen(run, "N1", "live_cc")
            self.assertEqual(machine.decide(run)["action"], "work")
            put_work(run, "N1", leaf_dir)
            r = machine.submit(run, "N1", "implement")
            self.assertEqual(r["result"], "leaf", r)
            self.assertEqual(run.log_entries()[-1]["cmd"], "leaf")
        a = machine.decide(run)
        self.assertEqual(a["action"], "plateau", a)
        self.assertEqual(machine.EXIT["plateau"], 12)
        # §17.13: a design review vetoes the leaf. Its code may not come back at this contract;
        # a different implementation closes the round (held to the round's start)
        with self.assertRaises(machine.Rejected):
            machine.reopen(run, "N1", veto=" ")
        with self.assertRaises(machine.Rejected):
            machine.reopen(run, "N1", "live_cc", veto="both")
        r = machine.reopen(run, "N1", veto="the loop only moves complexity into a new array")
        self.assertEqual(r["veto"], "the loop only moves complexity into a new array")
        self.assertTrue(machine.vetoed(run, "N1"))
        put_work(run, "N1", leaf_dir)
        r = machine.submit(run, "N1", "implement")
        self.assertEqual((r["result"], r["gate"]), ("rejected", "lessons"), r)
        other = os.path.join(self.tmp, "N1-other")
        shutil.copytree(leaf_dir, other)
        java = os.path.join(other, "CsMatcher.java")
        text = read(java).rstrip()
        write(java, text[:-1] + "    private static int unusedHelper() { return 0; }\n}\n")
        put_work(run, "N1", other)
        r = machine.submit(run, "N1", "implement")
        self.assertEqual(r["result"], "leaf", r)
        self.assertFalse(machine.vetoed(run, "N1"))
        for other in sorted(k for k, v in run.tree()["nodes"].items() if v["status"] == "leaf" and k != "N1"):
            with self.assertRaises(machine.Rejected):     # not accepted in this round
                machine.reopen(run, other, veto="not this round's code")
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], (v["problems"], v["notes"]))
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], (v["problems"], v["notes"], read(run.p("runlog.jsonl"))[-3000:]))
        # a target file is never edited by hand
        write(run.p("targets", "T1.json"), json.dumps({"budgets": {"live_cc": 9}}))
        self.assertTrue(any("targets/T1.json" in p for p in verify.verify(run)["problems"]))


class Assemble(unittest.TestCase):
    """§17.8: the finished demo run as a clean standalone tree: dead code pruned, the tree
    checked alone against the roots and the original, and rebuilt byte for byte."""

    def test_assemble_and_check(self):
        from architect import assemble
        tmp = tempfile.mkdtemp(prefix="architect-assemble-")
        self.addCleanup(shutil.rmtree, tmp, True)
        code, out = demo(tmp)
        run = Run(out["final"]["dir"])
        tree = os.path.join(tmp, "tree")
        r = assemble.assemble(run, tree)
        self.assertEqual(r["result"], "assembled")
        self.assertGreater(r["files"]["new"], 0)
        c = assemble.check_tree(run, tree)
        self.assertEqual(c["compare_with_original"]["status"], "same", c["problems"])
        self.assertFalse(c["failing"])
        self.assertEqual(c["dead"], [])
        self.assertEqual(assemble.assemble(run, tree, check=True)["result"], "same")
        # a hand edit is caught
        java = sorted(os.path.join(dp, f) for dp, _, fs in os.walk(os.path.join(tree, "src")) for f in fs)[0]
        write(java, read(java) + "\n// edited\n")
        self.assertEqual(assemble.assemble(run, tree, check=True)["result"], "differs")
        # §17.9: mutants of the original against the roots; deterministic, cached
        from architect import adequacy
        q = adequacy.run(run, 12)
        self.assertEqual(sum(q["counts"].values()), q["sampled"])
        self.assertGreater(q["viable"], 0)
        self.assertGreater(q["counts"]["killed-by-oracle"], 0)
        self.assertEqual(adequacy.run(run, 12), q)
        p = adequacy.run(run, 12, probe=1)                  # survivors probed with perturbed cases
        self.assertEqual(p["viable"], q["viable"])
        self.assertLessEqual(p["counts"]["survived"], q["counts"]["survived"])
        # §17.11: check-tree also runs perturbed cases on entries reaching changed code, and a
        # generated report that --check keeps current
        rp = assemble.report(run, tree)
        self.assertIn(rp["check"], ("pass", "fail"))
        c = json.loads(read(os.path.join(tree, "report.json")))
        self.assertGreater(c["differential"]["variants"], 0)
        self.assertEqual(c["differential"]["differences"], 0)
        nc = c["negative_control"]                            # §17.13: planted bugs are caught
        self.assertGreater(nc["planted"], 0, nc)
        self.assertEqual(nc["status"], "pass", nc)
        self.assertEqual(c["suite"]["status"], "not-run")         # no test_libs in the demo's target
        # §17.15: no tests to record and no oracle-built objects to reuse here; the checks'
        # coverage of the tree
        self.assertEqual(c["recorded"]["recorded"]["status"], "skipped")
        self.assertEqual(c["recorded"]["status"], "pass")
        cv = c["coverage"]["changed"]
        self.assertGreater(cv["lines"][0], 0, cv)
        self.assertLessEqual(cv["lines"][0], cv["lines"][1])
        self.assertLessEqual(cv["lines"][1], c["coverage"]["all"]["lines"][1])
        self.assertEqual(c["tree_mutation"]["status"], "skipped")   # tree_mutants defaults to 0
        tf = os.path.join(tmp, "stricter.json")
        write(tf, json.dumps({"tree_mutants": 4, "min_tree_kill": 0.5, "min_line_coverage": 0.5}))
        m = assemble.check_tree(run, tree, tf)
        tm = m["tree_mutation"]
        self.assertEqual(tm["mutants"], 4, tm)
        self.assertEqual(tm["killed"] + len(tm["survivors"]), 4)
        self.assertEqual(assemble.check_tree(run, tree, tf)["tree_mutation"], tm)          # deterministic
        self.assertEqual(assemble.report(run, tree, check=True)["result"], "same")
        # §17.10: a wave scaffold whose evidence the gate accepts as written
        from architect import scaffold
        sc = os.path.join(tmp, "W9")
        r = scaffold.scaffold(run, ["org.apache.commons.lang3.CharUtils"], sc, "W9", 90, 900)
        self.assertEqual(r["evidence_check"], "pass", r["violations"])
        self.assertGreater(r["entries"], 5)
        w = read(os.path.join(sc, "wave.json"))
        with self.assertRaises(machine.Rejected):          # never overwrites a wave silently
            scaffold.scaffold(run, ["org.apache.commons.lang3.CharUtils"], sc, "W9", 90, 900)
        self.assertEqual(scaffold.scaffold(run, ["org.apache.commons.lang3.CharUtils"], sc, "W9", 90, 900, force=True), r)
        self.assertEqual(read(os.path.join(sc, "wave.json")), w)


class ChildCases(unittest.TestCase):
    """§17.15: the calls the glue really makes at its children, checked by their contracts."""

    def test_children(self):
        from architect import children, hotspot as hs
        tmp = tempfile.mkdtemp(prefix="architect-children-")
        self.addCleanup(shutil.rmtree, tmp, True)
        code, out = demo(tmp)
        run = Run(out["final"]["dir"])
        ins = machine.inputs(run)
        tree = run.tree()
        classes, _ = machine.build(run, ins, tree)
        r = children.check(run, ins, tree, "N0", classes)
        self.assertEqual(r["status"], "pass", r)
        self.assertGreater(r["children"]["N2"]["ok"], 100)
        self.assertEqual(children.check(run, ins, tree, "N0", classes), r)          # deterministic, cached
        # a leaf that breaks its contract on calls the glue makes is caught on them
        bad = os.path.join(tmp, "bad")
        shutil.copytree(classes, bad)
        src = read(run.p("nodes/N2/leaf/CiMatcher.java")).replace("i <= last", "i < last")
        os.makedirs(os.path.join(tmp, "src"))
        write(os.path.join(tmp, "src", "CiMatcher.java"), src)
        rc = subprocess.run(["javac", "-g", "-cp", classes, "-d", bad, os.path.join(tmp, "src", "CiMatcher.java")],
                            capture_output=True, text=True)
        self.assertEqual(rc.returncode, 0, rc.stderr)
        b = children.check(run, ins, tree, "N0", bad, only=["N2"])
        self.assertEqual(b["status"], "fail")
        self.assertGreater(b["children"]["N2"]["refuted_count"], 0)
        # the CLI reports it
        self.assertEqual(cli.main(["--run", run.dir, "--json", "children", "N0"]), 0)


class ContractTests(unittest.TestCase):
    """§17.16: the run's root and leaf-contract cases written into the tree as its own tests."""

    def test_tests(self):
        from architect import assemble, contracttests
        tmp = tempfile.mkdtemp(prefix="architect-tests-")
        self.addCleanup(shutil.rmtree, tmp, True)
        code, out = demo(tmp)
        run = Run(out["final"]["dir"])
        tree = os.path.join(tmp, "tree")
        assemble.assemble(run, tree)
        tf = os.path.join(tmp, "junit.json")              # the demo's target names no JUnit: lend it one
        cli_target = json.loads(read(os.path.join(HERE, "refactored", "commons-cli", "architect-target.json")))
        write(tf, json.dumps({"test_libs": cli_target["test_libs"]}))
        r = contracttests.tests(run, tree, target_file=tf)
        self.assertEqual(r["junit"], f"{len(r['groups'])} tests pass")
        names = [g["name"] for g in r["groups"]]
        self.assertEqual(names[:6], ["R1", "R2", "R3", "R4", "R5", "R6"])
        self.assertIn("N2", names)                           # a leaf below the root, by its contract
        self.assertEqual({g["mode"] for g in r["groups"] if g["name"].startswith("N")}, {"contract"})
        self.assertEqual(r["left_out"], 0)
        self.assertGreater(r["cases"], 1000)
        self.assertEqual(r["runner"], "agrees with the harness on every case")
        gen = os.path.join(tree, contracttests.DIR)
        self.assertTrue(os.path.exists(os.path.join(gen, "java", "architect", "contracts", "ContractTest.java")))
        self.assertEqual(contracttests.tests(run, tree, check=True, target_file=tf)["check"], "same")
        self.assertEqual(cli.main(["--run", run.dir, "--json", "tests", tree, "--check", "--target", tf]), 0)
        # a hand edit is caught
        f = os.path.join(gen, "resources", "architect", "contracts", "index.tsv")
        write(f, read(f).replace("\tcompare", "\tcontract", 1))
        with self.assertRaises(machine.Rejected):
            contracttests.tests(run, tree, check=True, target_file=tf)
        before = read(f)
        # a tree that breaks a leaf's contract gets no tests, and the old ones stay
        src = os.path.join(tree, assemble.SRC, "org", "apache", "commons", "lang3", "CiMatcher.java")
        good = read(src)
        write(src, good.replace("i <= last", "i < last"))
        with self.assertRaises(machine.Rejected) as e:
            contracttests.tests(run, tree)
        self.assertIn("fail on the tree", str(e.exception))
        self.assertEqual(read(f), before)
        write(src, good)
        # a tree without a published root entry is rejected, not given fewer cases
        su = os.path.join(tree, assemble.SRC, "org", "apache", "commons", "lang3", "StringUtils.java")
        write(su, read(su).replace("public static String replaceOnceIgnoreCase(", "public static String replaceOnceIgnoringCase(", 1))
        with self.assertRaises(machine.Rejected) as e:
            contracttests.tests(run, tree)
        self.assertIn("lacks root entries", str(e.exception))
        # §17.17: a recorded wave needs the original's tests, which the demo does not have
        from architect import scaffold
        with self.assertRaises(machine.Rejected) as e:
            scaffold.recorded(run, ["org.apache.commons.lang3.CharUtils"], os.path.join(tmp, "W9"), "W9")
        self.assertIn("original's tests", str(e.exception))


class EveryEntryIsPinned(unittest.TestCase):
    """What no root names, or no case calls, no gate looks at: later code could change it unseen."""

    ONCE = "org.apache.commons.lang3.StringUtils.replaceOnceIgnoreCase(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"

    def setUp(self):
        tmp = tempfile.mkdtemp(prefix="architect-entries-")
        self.addCleanup(shutil.rmtree, tmp, True)
        self.d = os.path.join(tmp, "run")
        ex = os.path.join(HERE, "examples", "commons-lang3-replace")
        shutil.copytree(ex, self.d, ignore=shutil.ignore_patterns(".cache", "scripted"))
        os.environ.setdefault("ARCHITECT_CACHE", os.path.join(ex, ".cache"))
        self.statements = os.path.join(self.d, "harvest", "statements.json")

    def rejected(self, gate):
        run = Run(self.d)
        with self.assertRaises(machine.Rejected) as x:
            machine.harvest(run)
        self.assertEqual(x.exception.gate, gate)
        self.assertIn(self.ONCE, str(x.exception.detail))
        self.assertFalse(os.path.exists(run.p("roots.lock")))

    def test_an_entry_without_a_root(self):
        h = json.loads(read(self.statements))
        self.assertEqual(h["roots"].pop("R6")["entries"], [self.ONCE])
        write(self.statements, json.dumps(h))
        self.rejected("harvest")

    def test_an_entry_a_root_names_but_no_case_calls(self):
        h = json.loads(read(self.statements))           # R5 has cases of its own, so R5 is not vacuous
        h["roots"].pop("R6")
        h["roots"]["R5"]["entries"].append(self.ONCE)
        write(self.statements, json.dumps(h))
        without_cases(os.path.join(self.d, "harvest", "cases.json"), self.ONCE)
        self.rejected("decide-on-original")

    def test_a_child_method_without_a_case(self):
        run = Run(self.d)
        machine.run_loop(run)
        w = put_work(run, "N0", os.path.join(SCRIPTED, "N0-propose"))
        p = json.loads(read(os.path.join(w, "proposal.json")))
        more = "org.apache.commons.lang3.Matcher.toString()Ljava/lang/String;"
        p["children"]["N1"]["interface"].append(more)
        write(os.path.join(w, "proposal.json"), json.dumps(p))
        r = machine.submit(run, "N0", "propose")
        self.assertEqual((r["result"], r["gate"], r["explanation"]), ("rejected", "realizability", {"N1": [more]}))


class AutomaticApproval(unittest.TestCase):
    """The automatic policy re-decides drifted roots before split work, and only then."""

    def test_drift_before_work_is_decided_again(self):
        tmp = tempfile.mkdtemp(prefix="architect-auto-")
        self.addCleanup(shutil.rmtree, tmp, True)
        d = os.path.join(tmp, "run")
        shutil.copytree(os.path.join(HERE, "examples", "commons-lang3-replace"), d,
                        ignore=shutil.ignore_patterns(".cache", "scripted"))
        os.environ.setdefault("ARCHITECT_CACHE", os.path.join(HERE, "examples", "commons-lang3-replace", ".cache"))
        run = Run(d)
        _, key = machine.run_loop(run)
        self.assertEqual(key, "await-proposal")
        # a harvest that did not finish is never approved: it is decided again
        roots = run.roots()
        write(run.p("roots.lock.bak"), json.dumps(roots))
        run.write("roots.lock", dict(roots, status="deciding", approval=None))
        self.assertEqual(machine.decide(run)["action"], "harvest")
        with self.assertRaises(machine.Rejected):
            machine.approve_roots(run, "architect")
        run.write("roots.lock", roots)
        os.remove(run.p("roots.lock.bak"))
        self.assertTrue(machine.roots_approved(run)[0])
        # a harvest input file counts as drift too
        obs = run.p("harvest", "observations.json")
        was = read(obs)
        write(obs, json.dumps(dict(json.loads(was), _drift=1)))
        self.assertEqual(machine.decide(run)["action"], "harvest")
        write(obs, was)
        self.assertTrue(machine.roots_approved(run)[0])
        # run.json changes before any split: harvest again on it, then approve the new result,
        # with the new budget
        cfg = json.loads(read(run.p("run.json")))
        write(run.p("run.json"), json.dumps(dict(cfg, seed=cfg["seed"] + 1, budget_per_node=7), indent=2) + "\n")
        run = Run(d)
        self.assertEqual(machine.decide(run)["action"], "harvest")
        _, key = machine.run_loop(run)
        self.assertEqual(key, "await-proposal")
        self.assertEqual([e["cmd"] for e in run.log_entries()], ["harvest", "approve", "harvest", "approve"])
        self.assertEqual(run.roots()["decided_on"], machine.decided_digest(run, run.roots()))
        self.assertEqual(run.budget()["limit"], 7)
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], v["problems"])
        # opting into a person's gate afterwards still replays (only the signature is missing)
        o = os.path.join(tmp, "optin")
        shutil.copytree(d, o)
        with contextlib.redirect_stdout(io.StringIO()):
            self.assertEqual(cli.main(["--run", o, "approve", "roots", "--by", "alice", "--gate", "signed-commit"]), 0)
        v = verify.verify(Run(o), full=True)
        self.assertFalse([p for p in v["problems"] if p.startswith("replay")], v["problems"])
        self.assertEqual(Run(o).roots()["approval"]["by"], "alice")
        # someone other than architect cannot approve an automatic run
        with contextlib.redirect_stdout(io.StringIO()):
            code = cli.main(["--run", d, "approve", "roots", "--by", "alice"])
        self.assertEqual(code, 20)


class FrozenAgainstBase(unittest.TestCase):
    """`status --check --base`: a branch whose files all agree with each other, and replay,
    still may not have other roots than its base."""

    @classmethod
    def setUpClass(cls):
        cls.tmp = os.path.realpath(tempfile.mkdtemp(prefix="architect-base-"))
        os.environ.setdefault("ARCHITECT_CACHE", os.path.join(HERE, "examples", "commons-lang3-replace", ".cache"))
        cls.d = os.path.join(cls.tmp, "run")
        shutil.copytree(os.path.join(HERE, "examples", "commons-lang3-replace"), cls.d,
                        ignore=shutil.ignore_patterns(".cache", "scripted"))
        git(cls.tmp, "init", "-q", "-b", "main")
        cls.commit("inputs")
        git(cls.tmp, "tag", "inputs")
        cls.split()
        cls.commit("split")

    @classmethod
    def tearDownClass(cls):
        shutil.rmtree(cls.tmp, ignore_errors=True)

    @classmethod
    def split(cls):
        run = Run(cls.d)
        machine.run_loop(run)
        put_work(run, "N0", os.path.join(SCRIPTED, "N0-propose"))
        r = machine.submit(run, "N0", "propose")
        assert r["result"] == "frozen", r

    @classmethod
    def commit(cls, msg):
        git(cls.tmp, "add", "-A", "-f", ".")
        git(cls.tmp, "commit", "-q", "-m", msg)

    def setUp(self):
        git(self.tmp, "checkout", "-q", "-f", "-B", "branch", "main")
        git(self.tmp, "clean", "-q", "-f", "-d", "-x")

    def base(self, base="main"):
        return verify.against_base(Run(self.d), base)[0]

    def test_a_replaced_root_is_caught_although_the_branch_replays(self):
        for f in ("roots.lock", "tree.lock", "grades.lock", "budget.json", "runlog.jsonl"):
            os.remove(os.path.join(self.d, f))
        for x in ("hybrids", "nodes"):
            shutil.rmtree(os.path.join(self.d, x))
        p = os.path.join(self.d, "harvest", "oracle", "examples", "lang3", "RootOracle.java")
        old = "        if (t == null) return"
        self.assertEqual(read(p).count(old), 1)
        write(p, read(p).replace(old, "        if (ci && t != null && t.length() == 3) return FREE;\n" + old))
        self.split()
        self.commit("weaker roots, everything derived again")
        self.assertTrue(verify.verify(Run(self.d), full=True)["ok"])
        v = verify.verify(Run(self.d), base="main", full=True)
        self.assertFalse(v["ok"])
        for r in ("R1", "R5"):
            self.assertTrue(any(f"base: {r}: not the root frozen on main (check_digest changed)" in x for x in v["problems"]),
                            v["problems"])
        with contextlib.redirect_stdout(io.StringIO()):
            self.assertEqual(cli.main(["--run", self.d, "status", "--check", "--base", "main"]), 20)

    def test_work_on_top_of_the_base_passes(self):
        run = Run(self.d)
        put_work(run, "N1", os.path.join(SCRIPTED, "N1-implement"))
        self.assertEqual(machine.submit(run, "N1", "implement")["result"], "leaf")
        self.commit("a leaf")
        v = verify.verify(Run(self.d), base="main")
        self.assertTrue(v["ok"], v["problems"])
        # and the roots may still change while no split work has begun on the base
        self.assertEqual(verify.against_base(Run(self.d), "inputs")[0], [])

    def test_growth_passes_and_loss_does_not(self):
        run = Run(self.d)
        roots, b = run.roots(), canon.load(run.p("boundary.json"))
        new = dict(roots["statements"]["R1"], entries=["p.New.f(I)I"])
        b["entries"].append("p.New.f(I)I")
        b["types"].append("p.New")
        run.write("boundary.json", b)
        run.write("roots.lock", dict(roots, statements=dict(roots["statements"], R9=new)))
        run.log({"cmd": "extend", "roots": ["R9"]})
        self.assertEqual(self.base(), [])
        grown = {k: v for k, v in roots["statements"].items() if k != "R6"}
        run.write("roots.lock", dict(roots, statements=grown))
        self.assertTrue(any("R6: a root on main, dropped here" in x for x in self.base()))
        run.write("roots.lock", roots)
        run.write("boundary.json", dict(b, entries=b["entries"][1:]))
        self.assertTrue(any("boundary.json entries" in x and "removed" in x for x in self.base()))
        run.write("boundary.json", dict(b, channels={}))
        self.assertTrue(any("boundary.json channels changed" in x for x in self.base()))
        run.write("boundary.json", b)
        cfg = canon.load(run.p("run.json"))
        run.write("run.json", dict(cfg, seed=1))
        self.assertTrue(any("run.json: seed changed" in x for x in self.base()))
        run.write("run.json", dict(cfg, human_gate="signed-commit"))      # who approves is another rule's business
        self.assertEqual(self.base(), [])
        run.write("run.json", cfg)
        log = read(run.p("runlog.jsonl")).splitlines(True)
        write(run.p("runlog.jsonl"), "".join(log[:1] + log[2:]))
        self.assertTrue(any("runlog.jsonl: step 2 is not the one on main" in x for x in self.base()))

    def test_nothing_to_compare_with_is_not_a_pass(self):
        self.assertTrue(any("no such revision" in x for x in verify.verify(Run(self.d), base="origin/gone")["problems"]))
        os.remove(os.path.join(self.d, "roots.lock"))
        v = verify.verify(Run(self.d), base="main")
        self.assertFalse(v["ok"])
        self.assertIn("roots.lock: gone", v["problems"][0])


class CommonsMathHarvest(unittest.TestCase):
    """The first slice of the real refactoring: Fraction of Commons Math 3.6.1. Every root
    statement holds on the original program, none is vacuous, and the run waits for the
    split of N0. The roots are approved automatically. Then N0's split, wave W1 (a rejected
    and an accepted grow) and N2's split; the rest of the run is replayed by the state check."""

    def test_roots_hold_on_the_original(self):
        tmp = tempfile.mkdtemp(prefix="architect-math3-")
        self.addCleanup(shutil.rmtree, tmp, True)
        d = os.path.join(tmp, "run")
        shutil.copytree(MATH3, d, ignore=shutil.ignore_patterns(".cache", "scripted", "waves", "README.md"))
        old = os.environ.get("ARCHITECT_CACHE")
        os.environ["ARCHITECT_CACHE"] = old or os.path.join(MATH3, ".cache")
        self.addCleanup(lambda: os.environ.pop("ARCHITECT_CACHE", None) if old is None else None)
        run = Run(d)
        _, key = machine.run_loop(run)
        self.assertEqual(key, "await-proposal")
        a = run.roots()["approval"]
        self.assertEqual((a["by"], a["policy"]), ("architect", "automatic"))
        self.assertEqual(sorted(a["statements"]), sorted(f"R{i}" for i in range(1, 11)))
        self.assertEqual([e["cmd"] for e in run.log_entries()], ["harvest", "approve"])
        e2e = json.loads(read(run.p("hybrids", "0.json")))["gates"]
        on = e2e["roots_on_hotspot"]
        self.assertEqual(sorted(on), sorted(f"R{i}" for i in range(1, 11)))
        for rid, s in on.items():
            self.assertEqual((rid, s["status"], s["vacuous"]), (rid, "pass", 0))
        self.assertEqual(sum(s["sample"]["cases"] for s in on.values()), 927)
        # the wraparound of add(int) / subtract(int), and the original's spurious overflow
        # throws, are left open: those cases are "free", and not compared with the original
        self.assertGreater(on["R6"]["free"] + on["R7"]["free"], 0)
        for rid in ("R1", "R2", "R5", "R8"):
            self.assertGreater(on[rid]["free"], 0, rid)
        self.assertEqual(on["R4"]["free"], 0)
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        self.assertEqual(e2e["compare_with_original"]["free"], sum(s["free"] for s in on.values()))
        self.assertEqual(sorted(run.roots()["harvest_gates"]["evidence"].values()), ["ok"] * 21)
        # the first split: exact long arithmetic in the glue, the overflow policy in N1
        put_work(run, "N0", os.path.join(MATH3, "scripted", "N0-propose"))
        r = machine.submit(run, "N0", "propose")
        self.assertEqual(r["result"], "frozen", r)
        _, key = machine.run_loop(run)
        self.assertEqual(key, "done")
        self.assertEqual({k: v["status"] for k, v in run.tree()["nodes"].items()}, {"N0": "frozen", "N1": "leaf"})
        e2e = json.loads(read(run.p("hybrids", "1.json")))["gates"]
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        # same as the original wherever the roots pin the outcome; the wraparound and the
        # spurious overflow throws are free, and the split changes them
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], v["problems"])
        ins = machine.inputs(run)
        self.assertTrue(hotspot.is_throwable(ins["classes"], "org.apache.commons.math3.exception.MathArithmeticException"))
        self.assertFalse(hotspot.is_throwable(ins["classes"], "org.apache.commons.math3.fraction.Fraction"))
        # the system grows: wave W1 (ArithmeticUtils' checked arithmetic) adds entries and
        # roots, decided on the original and on the current hybrid, as a new open node N2
        w1 = os.path.join(MATH3, "waves", "W1")
        bad = os.path.join(tempfile.mkdtemp(prefix="architect-wave-"), "W1")
        self.addCleanup(shutil.rmtree, os.path.dirname(bad), True)
        shutil.copytree(w1, bad)
        wj = json.loads(read(os.path.join(bad, "wave.json")))
        wj["roots"]["R11"]["entries"].append(
            "org.apache.commons.math3.fraction.Fraction.abs()Lorg/apache/commons/math3/fraction/Fraction;")
        write(os.path.join(bad, "wave.json"), json.dumps(wj))
        before = state_files(d)
        with self.assertRaises(machine.Rejected):       # a new root may not constrain old entries
            machine.grow(run, bad)
        self.assertEqual(state_files(d), before)
        self.assertFalse(os.path.exists(run.p("harvest", "waves")))
        shutil.rmtree(bad)                              # nor add an entry its cases never call
        shutil.copytree(w1, bad)
        gone = json.loads(read(os.path.join(bad, "wave.json")))["roots"]["R11"]["entries"][0]
        cases = os.path.join(bad, json.loads(read(os.path.join(bad, "wave.json")))["group"]["cases"])
        without_cases(cases, gone)
        with self.assertRaises(machine.Rejected) as x:
            machine.grow(run, bad)
        self.assertIn(gone, str(x.exception.detail))
        self.assertEqual(state_files(d), before)
        key = machine.contract_key(run, run.tree(), "N0")
        r = machine.grow(run, w1)
        self.assertEqual((r["node"], r["entries"]), ("N2", 10))
        # N0's contract now holds every root, under the same key (its budget and lessons stay)
        self.assertEqual(machine.contract_key(run, run.tree(), "N0"), key)
        self.assertEqual(len(run.tree()["nodes"]["N0"]["contract"]["statements"]), 15)
        self.assertTrue(machine.roots_approved(run)[0])
        self.assertEqual(machine.decide(run)["open"], ["N2"])
        put_work(run, "N2", os.path.join(MATH3, "scripted", "N2-propose"))
        r = machine.submit(run, "N2", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "3.json")))["gates"]
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 16)))
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], v["problems"])
        # waves W2 onwards are not repeated here: CI's state check replays all of
        # runs/commons-math3 from its log on HotSpot (status --check --full), which re-runs
        # every grow and split this test used to run a second time (about 45-78 minutes)
        # every freeze records who approved it and on which gates
        fr = [e for e in run.log_entries() if e["cmd"] in ("freeze", "leaf")]
        self.assertTrue(fr and all(e["approved"]["by"] == "architect" and e["approved"]["gates"] for e in fr), fr)
        # no person signs anything, and nothing drifts silently: once split work began, a
        # change to the roots' inputs stops the run instead of being re-approved
        write(run.p("downgrades.json"), json.dumps({"downgrades": []}))
        self.assertTrue(any("downgrades.json" in p for p in verify.verify(run)["problems"]))
        os.remove(run.p("downgrades.json"))
        cfg = json.loads(read(run.p("run.json")))
        write(run.p("run.json"), json.dumps(dict(cfg, seed=cfg["seed"] + 1), indent=2) + "\n")
        run = Run(d)
        self.assertEqual(machine.decide(run)["action"], "error")
        with self.assertRaises(machine.Rejected):
            machine.approve_roots(run, "architect")


if __name__ == "__main__":
    unittest.main()


class InPlaceLeaf(unittest.TestCase):
    """§17.12: an in-place leaf may change a class of the original inside, never what callers,
    subclasses and other nodes see."""

    def test_only_an_empty_generated_class_may_stay_behind(self):
        from architect import concerns, quality
        d = tempfile.mkdtemp(prefix="architect-synthetic-")
        self.addCleanup(shutil.rmtree, d, True)
        # A$1 marks a private constructor; B$1 is a switch's table; C$1 is an anonymous class;
        # D$Marker is empty but written by hand
        write(os.path.join(d, "A.java"), "class A { static class N { private N() { } } Object n() { return new N(); } }")
        write(os.path.join(d, "B.java"), "class B { int f(Thread.State s) { switch (s) { case NEW: return 1; default: return 2; } } }")
        write(os.path.join(d, "C.java"), "class C { Runnable r() { return new Runnable() { public void run() { } }; } }")
        write(os.path.join(d, "D.java"), "class D { interface Marker { } }")
        out = os.path.join(d, "classes")
        subprocess.run(["javac", "--release", "8", "-Xlint:-options", "-d", out] +
                       [os.path.join(d, f"{c}.java") for c in "ABCD"], check=True, capture_output=True)
        cache = os.path.join(d, "cache")
        ix, acc = concerns.index(cache, out), quality.class_access(cache, out)
        self.assertTrue({"A$1", "B$1", "C$1", "D$Marker"} <= set(ix), sorted(ix))
        self.assertEqual([c for c in sorted(ix) if machine.holds_nothing(ix, acc, c)], ["A$1"])

    def test_in_place_rules(self):
        import re
        tmp = tempfile.mkdtemp(prefix="architect-inplace-")
        self.addCleanup(shutil.rmtree, tmp, True)
        code, out = demo(tmp)
        run = Run(out["final"]["dir"])
        ins = machine.inputs(run)
        tree = run.tree()
        nid = sorted(n for n, v in tree["nodes"].items() if v["status"] == "leaf")[0]
        rel = "org/apache/commons/lang3/StringUtils.java"
        src = read(os.path.join(ins["sources"], rel))

        def build(text):
            d = tempfile.mkdtemp(dir=tmp)
            os.makedirs(os.path.dirname(os.path.join(d, "src", rel)))
            write(os.path.join(d, "src", rel), text)
            r = subprocess.run(["javac", "-nowarn", "-encoding", "UTF-8", "--release", "8", "-Xlint:-options",
                                "-cp", ins["jar"], "-d", os.path.join(d, "classes"), os.path.join(d, "src", rel)],
                               capture_output=True, text=True)
            self.assertEqual(r.returncode, 0, r.stderr[-2000:])
            return os.path.join(d, "classes")
        owned = ["org.apache.commons.lang3.StringUtils"]
        # a new private helper changes nothing anyone outside sees
        ok = src.replace("public class StringUtils {", "public class StringUtils {\n    private static int helper() { return 1; }", 1)
        v = machine._in_place(run, ins, tree, nid, build(ok), owned)
        self.assertEqual([x for x in v if "glue rewrites" not in x], [])     # the demo's glue rewrites StringUtils
        # removing a public method, or narrowing it, is refused
        m = re.search(r"\n    public static String reverse\(final String str\) \{.*?\n    \}\n", src, re.S)
        gone = src[:m.start()] + "\n" + src[m.end():]
        v = machine._in_place(run, ins, tree, nid, build(gone), owned)
        self.assertTrue(any("reverse(Ljava/lang/String;)Ljava/lang/String;" in x for x in v), v)
        narrowed = src.replace("public static String reverse(final String str)", "static String reverse(final String str)", 1)
        v = machine._in_place(run, ins, tree, nid, build(narrowed), owned)
        self.assertTrue(any("reverse(" in x for x in v), v)
        # a public constant other classes may have inlined keeps its value
        const = src.replace('public static final String EMPTY = "";', 'public static final String EMPTY = "x";', 1)
        self.assertNotEqual(const, src)
        v = machine._in_place(run, ins, tree, nid, build(const), owned)
        self.assertTrue(any(".EMPTY: a constant" in x for x in v), v)
        # an entry of the run's boundary that is not this node's may not change
        other = sorted(set(run.boundary()["entries"]) - set(tree["nodes"][nid]["interface"]))[0]
        name = other.split("(")[0].rsplit(".", 1)[-1]
        changed = re.sub(r"(public static String " + name + r"\([^)]*\) \{)", r"\1\n        if (false) { return null; }\n        int unused = 1;",
                         src, count=1)
        self.assertNotEqual(changed, src)
        v = machine._in_place(run, ins, tree, nid, build(changed), owned)
        self.assertTrue(any("boundary entry outside" in x for x in v), v)
