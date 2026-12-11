"""jvm2lean's model gate (architect/model.py): the parts that need no jvm2lean run everywhere;
the rest runs where `architect capabilities` says the model gate runs (scripts/setup-jvm2lean.sh;
CI runs it in its own step). Needs a warm cache or network access, as tests/test_example.py."""
import contextlib
import io
import json
import os
import shutil
import tempfile
import unittest
from unittest import mock

from architect import cli, grades, jvm2lean, machine, model, verify
from architect.state import Run

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MATH3 = os.path.join(HERE, "examples", "commons-math3")


class Baseline(unittest.TestCase):
    """A gate a run has not enabled is recorded the same on every machine."""

    def test_baseline_names_every_need(self):
        b = jvm2lean.baseline("model_differential")
        self.assertEqual(b["status"], "unavailable")
        self.assertEqual(b["missing"], jvm2lean.manifest()["gates"]["model_differential"])
        with mock.patch.dict(os.environ, {"ARCHITECT_JVM2LEAN": "/nonexistent"}):
            self.assertEqual(jvm2lean.baseline("model_differential"), b)

    def test_capability_record(self):
        none = jvm2lean.baseline_capabilities()
        self.assertFalse(any(none.values()))
        on = jvm2lean.baseline_capabilities(["model_differential"])
        self.assertEqual(sorted(k for k, v in on.items() if v), sorted(jvm2lean.manifest()["wired"]["model_differential"]))

    def test_compositional_is_only_g4(self):
        self.assertEqual(grades.compositional(["G4", "G4"]), "G4")
        self.assertEqual(grades.compositional(["G4", "G2"]), "G1")
        self.assertEqual(grades.compositional([]), "G1")


class Summary(unittest.TestCase):
    RAN = {"version": model.VERSION, "jvm2lean": "x", "jdk": "25.0.2", "system": "Linux x86_64",
           "verdicts": {"c0": "agree", "c1": "pre", "c2": "agree", "c3": "unsupported:a native method",
                        "c4": "differ:ret int 1 | ret int 2", "c5": "skipped:HotSpot: time"}}

    def test_agree_only_when_every_admitted_case_agrees(self):
        self.assertEqual(model.summarize(self.RAN, ["c0", "c1", "c2"])["status"], "agree")
        self.assertEqual(model.summarize(self.RAN, ["c0", "c3"])["status"], "partial")
        self.assertEqual(model.summarize(self.RAN, ["c0", "c5"])["status"], "partial")
        self.assertEqual(model.summarize(self.RAN, ["c0", "c3", "c4"])["status"], "differ")
        self.assertEqual(model.summarize(self.RAN, ["c1"])["status"], "partial")     # nothing admitted
        self.assertEqual(model.summarize(self.RAN, ["c9"])["status"], "partial")     # never ran

    def test_slice_per_entry(self):
        cases = [[f"c{i}", "A.f()V" if i < 6 else "A.g()V"] for i in range(9)]
        verdict = {"g-c0": "pre", "g-c7": "fail:no", "g-c8": "skipped:HotSpot: budget"}
        out = model._slice([("g", None, None, cases)], verdict, 2)
        # f: c1..c5 admitted, 3 left out; g: c6 and c8 admitted (a skipped case is admitted), none left out
        self.assertEqual(len([c for c in out if int(c[3:]) < 6]), 3)
        self.assertFalse([c for c in out if int(c[3:]) >= 6])
        self.assertEqual(out, model._slice([("g", None, None, list(reversed(cases)))], verdict, 2))
        self.assertEqual(model._slice([("g", None, None, cases)], verdict, None), {})
        ran = dict(self.RAN, verdicts=dict(self.RAN["verdicts"], c6="unsampled"), slice=2)
        s = model.summarize(ran, ["c0", "c2", "c6"])
        self.assertEqual((s["status"], s["admitted"], s["slice"]), ("agree", 2, 2))

    def test_g2_needs_agree(self):
        hs = {"status": "pass", "sample": {"generator": "g", "seed": 1, "cases": 3}}
        self.assertEqual(grades.grade_of({"hotspot": hs, "model": model.summarize(self.RAN, ["c0", "c2"])}), "G2")
        self.assertEqual(grades.grade_of({"hotspot": hs, "model": model.summarize(self.RAN, ["c0", "c3"])}), "G1")

    def test_oracle_objects_are_made_by_their_maker(self):
        self.assertEqual(model._with_maker("Xf:1/2", "a.M"), "Xa.M#f:1/2")
        self.assertEqual(model._with_maker("VLx/F;{Xf:1/2,N,Xf:3/4}", "a.M"), "VLx/F;{Xa.M#f:1/2,N,Xa.M#f:3/4}")
        self.assertEqual(model._with_maker("I3", "a.M"), "I3")
        self.assertEqual(model._with_maker("Xf:1/2", None), "Xf:1/2")


def _runs_here():
    try:
        return jvm2lean.wired_status("model_differential")[0]
    except Exception:
        return False


@unittest.skipUnless(_runs_here(), "jvm2lean's model gate does not run here (scripts/setup-jvm2lean.sh)")
class Evidence(unittest.TestCase):
    """Commons Math's first harvest, then `evidence`: the roots' own cases run in jvm2lean's
    model and on HotSpot. Where every admitted case agrees, a root rises to G2 on its sample;
    the step is in the log, and the full replay repeats it to the same bytes."""

    def test_roots_rise_to_g2_and_replay(self):
        tmp = tempfile.mkdtemp(prefix="architect-model-")
        self.addCleanup(shutil.rmtree, tmp, True)
        d = os.path.join(tmp, "run")
        shutil.copytree(MATH3, d, ignore=shutil.ignore_patterns(".cache", "scripted", "waves", "README.md"))
        old = os.environ.get("ARCHITECT_CACHE")
        os.environ["ARCHITECT_CACHE"] = old or os.path.join(MATH3, ".cache")
        self.addCleanup(lambda: os.environ.pop("ARCHITECT_CACHE", None) if old is None else None)
        run = Run(d)
        # the harvest, and then (the model gate runs here) the evidence step, automatically
        results, key = machine.run_loop(run)
        self.assertEqual(key, "await-proposal")
        self.assertEqual([e["cmd"] for e in run.log_entries()], ["harvest", "approve", "evidence"])
        self.assertEqual(machine.enabled(run), ["model_differential"])
        self.assertEqual(machine.model_slice(run), machine.DEFAULT_MODEL_SLICE)
        gl = run.grades()
        roots = {k: o for k, o in gl["obligations"].items() if o["kind"] == "root"}
        self.assertEqual(len(roots), 10)
        e2e = run.hybrid(run.tree()["hybrid"])["gates"]["model_differential"]
        self.assertEqual(e2e["status"], "per-root")
        for k, o in roots.items():
            m = e2e["per_root"][k.split(":")[1]]
            self.assertEqual(o["gates"]["model"], m["status"])
            self.assertEqual(o["grade"], "G2" if m["status"] == "agree" else "G1", m)
            if o["grade"] == "G2":
                self.assertEqual(o["basis"]["sample"]["cases"], m["cases"])
        self.assertTrue(any(o["grade"] == "G2" for o in roots.values()), {k: e2e["per_root"][k.split(':')[1]] for k in roots})
        # the hybrid record names the capabilities the run uses, not the machine's
        self.assertEqual(run.hybrid(run.tree()["hybrid"])["capabilities"], jvm2lean.baseline_capabilities(["model_differential"]))
        self.assertEqual(run.hybrid(0)["capabilities"], jvm2lean.baseline_capabilities())
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], v["problems"])
        # a second evidence step has nothing to enable, and the slice does not shrink
        with contextlib.redirect_stdout(io.StringIO()):
            self.assertEqual(cli.main(["--run", d, "evidence"]), 20)
            self.assertEqual(cli.main(["--run", d, "evidence", "--model-slice", "3"]), 20)
        # a machine without the model cannot continue a run that uses it
        with mock.patch.object(jvm2lean, "wired_status", return_value=(False, ["jvmrun"])):
            self.assertEqual(machine.decide(run)["action"], "error")


@unittest.skipUnless(_runs_here(), "jvm2lean's model gate does not run here (scripts/setup-jvm2lean.sh)")
class RecordedSequences(unittest.TestCase):
    """§17.17: a case that names recorded calls runs in the model as one of jvm2lean's
    sequences, where that runs exactly what architect's harness runs; otherwise it is skipped
    with the reason."""

    COUNTER = """package demo;
public class Counter {
    private int n;
    public Counter() {}
    public Counter(int start) { n = start; }
    public void add(int k) { if (k < 0) throw new IllegalArgumentException(); n += k; }
    public Counter plus(Counter o) { n += o.n; return this; }
    public int get() { return n; }
    public static Counter of(int k) { return new Counter(k); }
}
"""
    ORACLE = """package demo;
public final class AnyOracle implements architect.harness.Oracle {
    public String check(String entry, Object[] args, Object result, Throwable thrown) { return null; }
}
"""

    IDS = """package demo;
public class C {
    static int next;
    public final int id;
    public C() { id = ++next; }
    public static int ids(C a, Object x, C b) { return a.id * 10 + b.id; }
}
"""
    HOLDER = """package demo;
public class D {
    public static Object X = new C();
    public static int id(C c) { return c.id; }
}
"""

    def test_sequences(self):
        import subprocess
        from architect import hotspot
        tmp = tempfile.mkdtemp(prefix="architect-seq-")
        self.addCleanup(shutil.rmtree, tmp, True)
        cache = os.environ.get("ARCHITECT_CACHE") or os.path.join(tmp, "cache")
        for d, name, text in (("src", "Counter", self.COUNTER), ("src", "C", self.IDS), ("src", "D", self.HOLDER),
                              ("osrc", "AnyOracle", self.ORACLE)):
            os.makedirs(os.path.join(tmp, d, "demo"), exist_ok=True)
            with open(os.path.join(tmp, d, "demo", name + ".java"), "w") as f:
                f.write(text)
        subprocess.run(["javac", "-nowarn", "--release", "8", "-Xlint:-options", "-d", os.path.join(tmp, "cls"),
                        os.path.join(tmp, "src", "demo", "Counter.java"), os.path.join(tmp, "src", "demo", "C.java"),
                        os.path.join(tmp, "src", "demo", "D.java")], check=True, capture_output=True)
        jar = os.path.join(tmp, "demo.jar")
        subprocess.run(["jar", "cf", jar, "-C", os.path.join(tmp, "cls"), "."], check=True, capture_output=True)
        odir = hotspot.compile_oracles(cache, [os.path.join(tmp, "osrc", "demo", "AnyOracle.java")],
                                       [hotspot.compile_harness(cache)])
        empty = os.path.join(tmp, "empty")
        os.makedirs(empty)
        c = "demo.Counter."
        spec = {"domain": {"ints": [0], "alphabet": "a", "max_len": 0}, "entries": [], "samples_per_entry": 0,
                "scripts": {
                    "ok": [[c + "<init>()V"], [c + "add(I)V", "R0", "I3"], [c + "of(I)Ldemo/Counter;", "I4"],
                           [c + "add(I)V", "R2", "I1"]],
                    "used": [[c + "<init>()V"], [c + "plus(Ldemo/Counter;)Ldemo/Counter;", "R0", "R0"]],
                    "order": [[c + "<init>(I)V", "I1"], [c + "<init>(I)V", "I2"], [c + "add(I)V", "R0", "I5"]],
                    "throws": [[c + "<init>()V"], [c + "add(I)V", "R0", "I-1"]],
                    "two": [["demo.C.<init>()V"], ["demo.C.<init>()V"]],
                    "one": [["demo.C.<init>()V"]]},
                "literal": [{"sig": c + "get()I", "args": ["Yok.0"]},
                            {"sig": c + "plus(Ldemo/Counter;)Ldemo/Counter;", "args": ["Yok.0", "Yok.2"]},
                            {"sig": c + "plus(Ldemo/Counter;)Ldemo/Counter;", "args": ["Yused.1", "Yused.0"]},
                            {"sig": c + "plus(Ldemo/Counter;)Ldemo/Counter;", "args": ["Yorder.1", "Yorder.0"]},
                            {"sig": c + "get()I", "args": ["Ythrows.0"]},
                            # the static field's object would be made between the two recorded ones
                            {"sig": "demo.C.ids(Ldemo/C;Ljava/lang/Object;Ldemo/C;)I", "args": ["Ytwo.0", "Fdemo.D#X", "Ytwo.1"]},
                            # D would be initialised after the script, not before it
                            {"sig": "demo.D.id(Ldemo/C;)I", "args": ["Yone.0"]}]}
        cases = hotspot.generate(spec, 1)
        hs = hotspot.run_cases(cache, [odir, jar], cases, "demo.AnyOracle")
        self.assertEqual(hs["c0"][:2], ("R", "I3"))
        self.assertEqual(hs["c4"][:2], ("R", "I0"))            # the harness goes on after a step that throws
        v = model.run(cache, jar, empty, odir, "demo.AnyOracle", cases)["verdicts"]
        self.assertEqual(v["c0"], "agree")
        self.assertEqual(v["c1"], "agree")
        self.assertEqual(v["c2"], "skipped:the result of a recorded instance call is used later")
        self.assertEqual(v["c3"], "skipped:the sequence would run the recorded steps in another order")
        self.assertTrue(v["c4"].startswith("skipped:a recorded call throws java.lang.IllegalArgumentException"), v["c4"])
        self.assertEqual(v["c5"], "skipped:an object argument of the case would be built between recorded steps")
        self.assertTrue(v["c6"].startswith("skipped:the entry's class would be initialised later"), v["c6"])

