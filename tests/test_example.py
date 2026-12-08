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

from architect import cli, explain, hotspot, machine, verify
from architect.state import Run

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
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


def git(d, *a):
    return subprocess.run(["git", "-C", d, "-c", "user.name=t", "-c", "user.email=t@example.invalid",
                           "-c", "commit.gpgsign=false", *a], check=True, capture_output=True, text=True).stdout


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


class CommonsMathHarvest(unittest.TestCase):
    """The first slice of the real refactoring: Fraction of Commons Math 3.6.1. Every root
    statement holds on the original program, none is vacuous, and the run waits for the
    split of N0. The roots are approved automatically."""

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
        # wave W2 (CombinatoricsUtils, Primes): N4, split into Counting and IntPrimes
        r = machine.grow(run, os.path.join(MATH3, "waves", "W2"))
        self.assertEqual((r["node"], r["entries"]), ("N4", 6))
        put_work(run, "N4", os.path.join(MATH3, "scripted", "N4-propose"))
        r = machine.submit(run, "N4", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "5.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 22)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R18"]["free"], 0)     # stirlingS2, n >= 26
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W3 (BigFraction): N7, split onto one normal form, N8 BigRationals.of
        r = machine.grow(run, os.path.join(MATH3, "waves", "W3"))
        self.assertEqual((r["node"], r["entries"]), ("N7", 27))
        put_work(run, "N7", os.path.join(MATH3, "scripted", "N7-propose"))
        r = machine.submit(run, "N7", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "7.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 31)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W4 (Complex arithmetic): N9, the scaled kernels split off into N10 Scaled
        r = machine.grow(run, os.path.join(MATH3, "waves", "W4"))
        self.assertEqual(r["node"], "N9")
        put_work(run, "N9", os.path.join(MATH3, "scripted", "N9-propose"))
        r = machine.submit(run, "N9", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "9.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 39)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertTrue(all(not e2e["roots_on_hotspot"][f"R{i}"].get("free") for i in range(31, 39)))
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W5 (StatUtils descriptive statistics): N11, the kernels split off into N12 Moments
        r = machine.grow(run, os.path.join(MATH3, "waves", "W5"))
        self.assertEqual((r["node"], r["entries"]), ("N11", 24))
        put_work(run, "N11", os.path.join(MATH3, "scripted", "N11-propose"))
        r = machine.submit(run, "N11", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "11.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 50)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R43"]["free"], 0)     # variance(null, mean), overflowing ranges
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W6 (ArrayRealVector arithmetic): N13, one operand rule, the loops in N14 DenseOps
        r = machine.grow(run, os.path.join(MATH3, "waves", "W6"))
        self.assertEqual((r["node"], r["entries"]), ("N13", 22))
        put_work(run, "N13", os.path.join(MATH3, "scripted", "N13-propose"))
        r = machine.submit(run, "N13", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "13.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 60)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W7 (Array2DRowRealMatrix): N15, shape rules in the glue, the loops in N16 DenseMatrix
        r = machine.grow(run, os.path.join(MATH3, "waves", "W7"))
        self.assertEqual((r["node"], r["entries"]), ("N15", 13))
        put_work(run, "N15", os.path.join(MATH3, "scripted", "N15-propose"))
        r = machine.submit(run, "N15", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "15.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 66)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W8 (MathArrays helpers): N17, argument rules in the glue, the loops in N18 ArrayKernels
        r = machine.grow(run, os.path.join(MATH3, "waves", "W8"))
        self.assertEqual((r["node"], r["entries"]), ("N17", 24))
        put_work(run, "N17", os.path.join(MATH3, "scripted", "N17-propose"))
        r = machine.submit(run, "N17", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "17.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 77)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R69"]["free"], 0)     # int distances that overflow
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W9 (Precision comparisons, MathUtils helpers): N19, rules in the glue, arithmetic in N20 Closeness
        r = machine.grow(run, os.path.join(MATH3, "waves", "W9"))
        self.assertEqual((r["node"], r["entries"]), ("N19", 16))
        put_work(run, "N19", os.path.join(MATH3, "scripted", "N19-propose"))
        r = machine.submit(run, "N19", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "19.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 84)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R77"]["free"], 0)     # maxUlps < 1
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W10 (ArithmeticUtils powers): N21, rules in the glue, arithmetic in N22 Exponentiation.
        # ArithmeticUtils was rewritten by N2 (W1) already: the glue gate charges N21 only for its own methods
        r = machine.grow(run, os.path.join(MATH3, "waves", "W10"))
        self.assertEqual((r["node"], r["entries"]), ("N21", 8))
        put_work(run, "N21", os.path.join(MATH3, "scripted", "N21-propose"))
        r = machine.submit(run, "N21", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "21.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 88)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R85"]["free"], 0)     # deprecated powers that wrap
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W11 (Frequency): N23, rules in the glue, the table arithmetic in N24 Tally
        r = machine.grow(run, os.path.join(MATH3, "waves", "W11"))
        self.assertEqual((r["node"], r["entries"]), ("N23", 29))
        put_work(run, "N23", os.path.join(MATH3, "scripted", "N23-propose"))
        r = machine.submit(run, "N23", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "23.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 95)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R90"]["free"], 0)     # tables with a non-positive count
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W12 (Mean and Variance evaluate): N25, argument rules in the glue, formulas in N26 Spread
        r = machine.grow(run, os.path.join(MATH3, "waves", "W12"))
        self.assertEqual((r["node"], r["entries"]), ("N25", 12))
        put_work(run, "N25", os.path.join(MATH3, "scripted", "N25-propose"))
        r = machine.submit(run, "N25", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "25.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 99)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R98"]["free"], 0)     # weighted calls on invalid ranges
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W13 (Sum, SumOfSquares, Product evaluate): N27, argument rules in the glue, folds in N28 Totals
        r = machine.grow(run, os.path.join(MATH3, "waves", "W13"))
        self.assertEqual((r["node"], r["entries"]), ("N27", 8))
        put_work(run, "N27", os.path.join(MATH3, "scripted", "N27-propose"))
        r = machine.submit(run, "N27", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "27.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 103)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R100"]["free"], 0)    # weighted calls on invalid or empty ranges
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W14 (Max and Min evaluate): N29, argument rules in the glue, folds in N30 Extremes
        r = machine.grow(run, os.path.join(MATH3, "waves", "W14"))
        self.assertEqual((r["node"], r["entries"]), ("N29", 4))
        put_work(run, "N29", os.path.join(MATH3, "scripted", "N29-propose"))
        r = machine.submit(run, "N29", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "29.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 105)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R103"]["free"], 0)    # range ends past Integer.MAX_VALUE
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W15 (SemiVariance evaluate): N31, the split follows the Javadoc where the original strays
        r = machine.grow(run, os.path.join(MATH3, "waves", "W15"))
        self.assertEqual((r["node"], r["entries"]), ("N31", 6))
        put_work(run, "N31", os.path.join(MATH3, "scripted", "N31-propose"))
        r = machine.submit(run, "N31", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "31.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 108)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R107"]["free"], 0)    # where the Javadoc and the original differ
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W16 (Covariance of two arrays): N33, argument rules in the glue, arithmetic in N34 CoMoments
        r = machine.grow(run, os.path.join(MATH3, "waves", "W16"))
        self.assertEqual((r["node"], r["entries"]), ("N33", 2))
        put_work(run, "N33", os.path.join(MATH3, "scripted", "N33-propose"))
        r = machine.submit(run, "N33", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "33.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 109)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R108"]["free"], 0)    # null arrays
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W17 (Skewness evaluate): N35, argument rules in the glue, arithmetic in N36 Skews
        r = machine.grow(run, os.path.join(MATH3, "waves", "W17"))
        self.assertEqual((r["node"], r["entries"]), ("N35", 2))
        put_work(run, "N35", os.path.join(MATH3, "scripted", "N35-propose"))
        r = machine.submit(run, "N35", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "35.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 110)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R109"]["free"], 0)    # whole arrays where the two paths differ, NaN bits
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W18 (MathArrays argument checks): N37, every throw in the glue, the scans in N38 Scans
        r = machine.grow(run, os.path.join(MATH3, "waves", "W18"))
        self.assertEqual((r["node"], r["entries"]), ("N37", 12))
        put_work(run, "N37", os.path.join(MATH3, "scripted", "N37-propose"))
        r = machine.submit(run, "N37", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "37.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 114)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R110"]["free"], 0)    # empty arrays, NaN, null directions
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W19 (MathArrays.linearCombination): N39, the length check in the glue, the algorithm in N40 Accurate
        r = machine.grow(run, os.path.join(MATH3, "waves", "W19"))
        self.assertEqual((r["node"], r["entries"]), ("N39", 4))
        put_work(run, "N39", os.path.join(MATH3, "scripted", "N39-propose"))
        r = machine.submit(run, "N39", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "39.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 115)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R114"]["free"], 0)    # NaN bits, null and empty arrays
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W20 (Vector3D): N41, the vector shape in the glue, the arithmetic on three components in N42 Triples
        r = machine.grow(run, os.path.join(MATH3, "waves", "W20"))
        self.assertEqual((r["node"], r["entries"]), ("N41", 28))
        put_work(run, "N41", os.path.join(MATH3, "scripted", "N41-propose"))
        r = machine.submit(run, "N41", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "41.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 120)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R119"]["free"], 0)    # hashCode of -0.0, lost norms, NaN bits
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W21 (Vector2D): N43, the vector shape in the glue, the arithmetic on two components in N44 Planar
        r = machine.grow(run, os.path.join(MATH3, "waves", "W21"))
        self.assertEqual((r["node"], r["entries"]), ("N43", 25))
        put_work(run, "N43", os.path.join(MATH3, "scripted", "N43-propose"))
        r = machine.submit(run, "N43", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "43.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 125)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R124"]["free"], 0)    # hashCode of -0.0, lost norms, NaN bits
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W22 (Precision.round, MathUtils.normalizeAngle): N45, special cases in the glue, decimal rounding in N46 Decimals
        r = machine.grow(run, os.path.join(MATH3, "waves", "W22"))
        self.assertEqual((r["node"], r["entries"]), ("N45", 3))
        put_work(run, "N45", os.path.join(MATH3, "scripted", "N45-propose"))
        r = machine.submit(run, "N45", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "45.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 127)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R125"]["free"], 0)    # the two readings of x differ, NaN bits
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W23 (Percentile, Median): N47, the argument checks in the glue, the estimate in N48 Quantiles
        r = machine.grow(run, os.path.join(MATH3, "waves", "W23"))
        self.assertEqual((r["node"], r["entries"]), ("N47", 4))
        put_work(run, "N47", os.path.join(MATH3, "scripted", "N47-propose"))
        r = machine.submit(run, "N47", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "47.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 129)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R127"]["free"], 0)    # NaN kept or removed, zero signs, exception subclasses
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W24 (Kurtosis): N49, the range checks in the glue, the arithmetic (FastMath.pow's double-double power included) in N50 Kurts
        r = machine.grow(run, os.path.join(MATH3, "waves", "W24"))
        self.assertEqual((r["node"], r["entries"]), ("N49", 2))
        put_work(run, "N49", os.path.join(MATH3, "scripted", "N49-propose"))
        r = machine.submit(run, "N49", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "49.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 130)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R129"]["free"], 0)    # range form or increment path, NaN bits
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W25 (StandardDeviation): N51, the range checks in the glue, the arithmetic in N52 Deviations
        r = machine.grow(run, os.path.join(MATH3, "waves", "W25"))
        self.assertEqual((r["node"], r["entries"]), ("N51", 4))
        put_work(run, "N51", os.path.join(MATH3, "scripted", "N51-propose"))
        r = machine.submit(run, "N51", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "51.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 131)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R130"]["free"], 0)    # NaN bits, null array with a given mean
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W26 (StatUtils.percentile): N53, the checks in the glue, the LEGACY estimate in N54 Pcts
        r = machine.grow(run, os.path.join(MATH3, "waves", "W26"))
        self.assertEqual((r["node"], r["entries"]), ("N53", 2))
        put_work(run, "N53", os.path.join(MATH3, "scripted", "N53-propose"))
        r = machine.submit(run, "N53", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "53.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 132)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R131"]["free"], 0)    # NaN kept or removed, NaN p, wide slices
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W27 (StatUtils.mode): N55, the checks in the glue, the counting in N56 Modes
        r = machine.grow(run, os.path.join(MATH3, "waves", "W27"))
        self.assertEqual((r["node"], r["entries"]), ("N55", 2))
        put_work(run, "N55", os.path.join(MATH3, "scripted", "N55-propose"))
        r = machine.submit(run, "N55", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "55.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 133)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R132"]["free"], 0)    # both zeros, slices past the end
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W28 (MathArrays.safeNorm, cosAngle): N57, null checks in the glue, the norm in N58 Norms
        r = machine.grow(run, os.path.join(MATH3, "waves", "W28"))
        self.assertEqual((r["node"], r["entries"]), ("N57", 2))
        put_work(run, "N57", os.path.join(MATH3, "scripted", "N57-propose"))
        r = machine.submit(run, "N57", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "57.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 134)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R133"]["free"], 0)    # NaN bits, empty pairs, overflowing products
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W29 (MathArrays.verifyValues): N59, the checks in the glue, the weight scan in N60 Weights
        r = machine.grow(run, os.path.join(MATH3, "waves", "W29"))
        self.assertEqual((r["node"], r["entries"]), ("N59", 4))
        put_work(run, "N59", os.path.join(MATH3, "scripted", "N59-propose"))
        r = machine.submit(run, "N59", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "59.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 135)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R134"]["free"], 0)    # wide slices, weighted slices outside or empty
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W30 (MathArrays.sortInPlace, MathUtils.hash): N61, checks in the glue, N62 Orders and Hashes
        r = machine.grow(run, os.path.join(MATH3, "waves", "W30"))
        self.assertEqual((r["node"], r["entries"]), ("N61", 4))
        put_work(run, "N61", os.path.join(MATH3, "scripted", "N61-propose"))
        r = machine.submit(run, "N61", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "61.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 137)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R135"]["free"], 0)    # null direction, null list, aliasing
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W31 (Precision on floats, copySign on byte and short): N63, rules in the glue, N64 FloatCloseness and NarrowSigns
        r = machine.grow(run, os.path.join(MATH3, "waves", "W31"))
        self.assertEqual((r["node"], r["entries"]), ("N63", 8))
        put_work(run, "N63", os.path.join(MATH3, "scripted", "N63-propose"))
        r = machine.submit(run, "N63", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "63.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 140)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R137"]["free"], 0)    # maxUlps = 0 on the same float
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W32 (AbstractRealMatrix generic operations): N65, shape rules in the glue, N66 Grids
        r = machine.grow(run, os.path.join(MATH3, "waves", "W32"))
        self.assertEqual((r["node"], r["entries"]), ("N65", 9))
        put_work(run, "N65", os.path.join(MATH3, "scripted", "N65-propose"))
        r = machine.submit(run, "N65", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "65.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 143)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R141"]["free"], 0)    # getNorm column or row sums, Frobenius overflow
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W33 (AbstractRealMatrix sub-matrices): N67, index checks in the glue, N68 Blocks
        r = machine.grow(run, os.path.join(MATH3, "waves", "W33"))
        self.assertEqual((r["node"], r["entries"]), ("N67", 6))
        put_work(run, "N67", os.path.join(MATH3, "scripted", "N67-propose"))
        r = machine.submit(run, "N67", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "67.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 146)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R145"]["free"], 0)    # null, empty destinations, partial writes
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W34 (AbstractRealMatrix setters): N69, index checks in the glue, N70 Writes
        r = machine.grow(run, os.path.join(MATH3, "waves", "W34"))
        self.assertEqual((r["node"], r["entries"]), ("N69", 4))
        put_work(run, "N69", os.path.join(MATH3, "scripted", "N69-propose"))
        r = machine.submit(run, "N69", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "69.json")))["gates"]
        self.assertEqual(sorted(e2e["roots_on_hotspot"]), sorted(f"R{i}" for i in range(1, 148)))
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R146"]["free"], 0)    # null arrays
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W60 (FastMath exp, expm1, log, log1p, log10, pow): N71, delegations in the glue, N72 ExpLog
        r = machine.grow(run, os.path.join(MATH3, "waves", "W60"))
        self.assertEqual((r["node"], r["entries"]), ("N71", 9))
        put_work(run, "N71", os.path.join(MATH3, "scripted", "N71-propose"))
        r = machine.submit(run, "N71", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "71.json")))["gates"]
        self.assertEqual(len(e2e["roots_on_hotspot"]), 150)
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R300"]["free"], 0)    # NaN bits, expm1's lost overflow
        self.assertGreater(e2e["roots_on_hotspot"]["R301"]["free"], 0)    # log(base, x) zero rules
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W61 (Gamma and Erf): N73, delegations in the glue, N74 Specials (own exp/log copy)
        r = machine.grow(run, os.path.join(MATH3, "waves", "W61"))
        self.assertEqual((r["node"], r["entries"]), ("N73", 15))
        put_work(run, "N73", os.path.join(MATH3, "scripted", "N73-propose"))
        r = machine.submit(run, "N73", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "73.json")))["gates"]
        self.assertEqual(len(e2e["roots_on_hotspot"]), 153)
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R303"]["vacuous"], 0)  # digamma below -5000
        self.assertGreater(e2e["roots_on_hotspot"]["R304"]["free"], 0)     # P, Q at x = +Infinity
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W62 (Beta): N75, delegations in the glue, N76 Betas (own Gamma and exp/log copies)
        r = machine.grow(run, os.path.join(MATH3, "waves", "W62"))
        self.assertEqual((r["node"], r["entries"]), ("N75", 6))
        put_work(run, "N75", os.path.join(MATH3, "scripted", "N75-propose"))
        r = machine.submit(run, "N75", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "75.json")))["gates"]
        self.assertEqual(len(e2e["roots_on_hotspot"]), 155)
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertGreater(e2e["roots_on_hotspot"]["R307"]["free"], 0)     # ConvergenceException left open
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
        # wave W63 (FastMath sin, cos, tan, atan, atan2, asin, acos): N77, delegations, N78 Trigs
        r = machine.grow(run, os.path.join(MATH3, "waves", "W63"))
        self.assertEqual((r["node"], r["entries"]), ("N77", 7))
        put_work(run, "N77", os.path.join(MATH3, "scripted", "N77-propose"))
        r = machine.submit(run, "N77", "propose")
        self.assertEqual(r["result"], "frozen", r)
        self.assertEqual(machine.run_loop(run)[1], "done")
        e2e = json.loads(read(run.p("hybrids", "77.json")))["gates"]
        self.assertEqual(len(e2e["roots_on_hotspot"]), 158)
        self.assertTrue(all(s["status"] == "pass" for s in e2e["roots_on_hotspot"].values()))
        self.assertEqual(e2e["compare_with_original"]["status"], "same")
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
