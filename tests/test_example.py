"""The worked example end to end (DESIGN.md §10), on HotSpot. Needs java/javac/javap and
either network access to Maven Central or a warm cache (ARCHITECT_CACHE)."""
import contextlib
import io
import json
import os
import shutil
import tempfile
import unittest

from architect import cli, machine, verify
from architect.state import Run

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCRIPTED = os.path.join(HERE, "examples", "commons-lang3-replace", "scripted")


def read(p):
    with open(p, encoding="utf-8") as f:
        return f.read()


def write(p, text):
    with open(p, "w", encoding="utf-8") as f:
        f.write(text)


def demo(d):
    buf = io.StringIO()
    with contextlib.redirect_stdout(buf):
        code = cli.main(["demo", "--dir", d, "--json"])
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


class Example(unittest.TestCase):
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
        c = run.p("nodes", "N3", "contract", "ReplaceSpec.lean")
        orig = read(c)
        try:
            write(c, orig + "-- edited\n")
            self.assertTrue(any(p.startswith("N3: frozen contract changed") for p in verify.verify(run)["problems"]))
        finally:
            write(c, orig)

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
        self.assertEqual(key, "await-human")
        machine.approve_roots(run, "demo")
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
        machine.run_loop(run)
        machine.approve_roots(run, "demo")
        _, key = machine.run_loop(run)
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


if __name__ == "__main__":
    unittest.main()
