"""Tests of the pure parts: grades and the ratchet, digests, the forbidden-construct scan,
text surgery, case generation, and the climb target."""
import os
import tempfile
import unittest

from architect import canon, gates, grades, hotspot, machine


def ob(node, grade, kind="contract", basis=None):
    return {"node": node, "grade": grade, "kind": kind, "basis": basis or {}}


class Ratchet(unittest.TestCase):
    def test_grade_of(self):
        self.assertEqual(grades.grade_of({"hotspot": {"status": "pass"}}), "G1")
        self.assertEqual(grades.grade_of({"hotspot": {"status": "pass"}, "model": {"status": "unavailable"}}), "G1")
        self.assertEqual(grades.grade_of({"hotspot": {"status": "pass"}, "model": {"status": "agree"}}), "G2")
        self.assertEqual(grades.grade_of({"lean_bounded": {"status": "proved"}}), "G3")
        self.assertEqual(grades.grade_of({"lean_universal": {"status": "proved"}}), "G4")
        self.assertEqual(grades.grade_of({"lean_universal": {"status": "unavailable"}}), "G1")

    def test_drop_needs_downgrade(self):
        old = {"obligations": {"a": ob("N1", "G3")}}
        new = {"obligations": {"a": ob("N1", "G2")}}
        self.assertTrue(grades.ratchet(old, new))
        # an entry written into grades.lock itself excuses nothing
        new["downgrades"] = [{"obligation": "a", "from": "G3", "to": "G2"}]
        self.assertTrue(grades.ratchet(old, new))
        signed = [{"obligation": "a", "from": "G3", "to": "G2", "reason": "x"},
                  {"obligation": "node:N1", "from": "G3", "to": "G2", "reason": "x"}]
        self.assertEqual(grades.ratchet(old, new, signed), [])

    def test_raise_is_fine(self):
        self.assertEqual(grades.ratchet({"obligations": {"a": ob("N1", "G1")}}, {"obligations": {"a": ob("N1", "G4")}}), [])

    def test_disappear_needs_retire(self):
        old = {"obligations": {"a": ob("N1", "G2")}}
        self.assertTrue(grades.ratchet(old, {"obligations": {}}))
        self.assertEqual(grades.ratchet(old, {"obligations": {}, "retired": {"a": ob("N1", "G2")}}), [])

    def test_node_grade_cannot_drop_by_replacement(self):
        # a leaf replacing an adapter: old obligation retired, new one lower -> node drops
        old = {"obligations": {"real": ob("N1", "G3", "realizability")}}
        new = {"obligations": {"leaf": ob("N1", "G2")}, "retired": {"real": ob("N1", "G3", "realizability")}}
        self.assertEqual(len(grades.ratchet(old, new)), 1)

    def test_smaller_sample_is_a_drop(self):
        s = lambda n: {"sample": {"generator": "g", "cases": n}}
        old = {"obligations": {"a": ob("N1", "G2", basis=s(100))}}
        self.assertTrue(grades.ratchet(old, {"obligations": {"a": ob("N1", "G2", basis=s(50))}}))
        self.assertEqual(grades.ratchet(old, {"obligations": {"a": ob("N1", "G2", basis=s(200))}}), [])

    def test_smaller_domain_is_a_drop(self):
        d = lambda xs: {"domain": {"max": xs}}
        old = {"obligations": {"a": ob("N1", "G3", basis=d([0, 1, 2]))}}
        self.assertTrue(grades.ratchet(old, {"obligations": {"a": ob("N1", "G3", basis=d([0, 1]))}}))

    def test_retired_record_is_kept(self):
        r = {"a": ob("N1", "G2")}
        self.assertTrue(grades.ratchet({"retired": r}, {"retired": {}}))
        self.assertTrue(grades.ratchet({"obligations": r}, {"retired": {"a": ob("N1", "G4")}}))


class Text(unittest.TestCase):
    def tmp(self, text):
        f = tempfile.NamedTemporaryFile("w", suffix=".lean", delete=False, encoding="utf-8")
        f.write(text)
        f.close()
        self.addCleanup(os.unlink, f.name)
        return f.name

    def test_forbid(self):
        ok = self.tmp("-- sorry in a comment\n/- axiom -/ def x := \"native_decide\"\n| opaque\n")
        self.assertEqual(gates.forbid([ok], "/")["status"], "pass")
        bad = self.tmp("theorem t : True := by sorry\n")
        self.assertEqual(gates.forbid([bad], "/")["status"], "fail")
        self.assertEqual(gates.forbid([self.tmp("axiom a : False\n")], "/")["status"], "fail")
        self.assertEqual(gates.forbid([self.tmp("theorem t : False := sorryAx False false\n")], "/")["status"], "fail")
        self.assertEqual(gates.forbid([self.tmp("elab \"x\" : tactic => pure ()\n")], "/")["status"], "fail")

    def test_imports_are_exact(self):
        d = tempfile.mkdtemp()
        self.addCleanup(lambda: __import__("shutil").rmtree(d))
        with open(os.path.join(d, "Replace.lean"), "w") as f:
            f.write("import JVM\n")
        for imp, ok in (("Architect.Replace", True), ("Architect.Evil.Replace", False), ("Lean", False), ("Gen.Prog", False)):
            with open(os.path.join(d, "R.lean"), "w") as f:
                f.write(f"import JVM\nimport {imp}\n")
            _, problems = gates.statement_files(d, {"lean": "R.lean", "depends": ["Replace.lean"]})
            self.assertEqual(not problems, ok, imp)

    def test_evidence_quotes_in_order_and_non_empty(self):
        d = tempfile.mkdtemp()
        self.addCleanup(lambda: __import__("shutil").rmtree(d))
        with open(os.path.join(d, "A.java"), "w") as f:
            f.write("/** first part.\n * second part. */\n")
        e = lambda q: {"id": "E", "file": "A.java", "lines": [1, 2], "quote": q}
        check = lambda q: gates.evidence([e(q)], lambda s: d)["status"]
        self.assertEqual(check("first part. … second part."), "pass")
        self.assertEqual(check("second part. … first part."), "fail")
        self.assertEqual(check(""), "fail")
        self.assertEqual(check("nowhere"), "fail")

    def test_digest_sees_every_change(self):
        p = self.tmp("def R : Prop := True\n")
        base, f = os.path.dirname(p), os.path.basename(p)
        pin = {"commit": "x"}
        d0 = gates.statement_digest(base, [f], pin)
        self.assertEqual(d0, gates.statement_digest(base, [f], pin))
        self.assertNotEqual(d0, gates.statement_digest(base, [f], {"commit": "y"}))   # another model
        with open(p, "w") as fh:
            fh.write("def R : Prop := True -- now with a comment\n")
        self.assertNotEqual(d0, gates.statement_digest(base, [f], pin))
        with open(p, "w", newline="") as fh:                                       # whitespace only
            fh.write("def R : Prop := True   \r\n")
        self.assertEqual(d0, gates.statement_digest(base, [f], pin))

    def test_rewrite_methods(self):
        src = ("class A {\n    static int f(int x) {\n        if (x > 0) { return 1; }\n        return 0;\n    }\n"
               "    static int g() {\n        return 2;\n    }\n}\n")
        out = hotspot.rewrite_methods(src, {"static int f(int x)": "return B.f(x);"})
        self.assertIn("return B.f(x);", out)
        self.assertNotIn("return 1", out)
        self.assertIn("return 2;", out)
        with self.assertRaises(hotspot.GateError):
            hotspot.rewrite_methods(src, {"static int h()": "return 3;"})

    def test_generate_is_deterministic(self):
        spec = {"domain": {"alphabet": "ab", "max_len": 3, "null": True, "ints": [0, 1]}, "samples_per_entry": 20,
                "entries": [{"sig": "A.f(Ljava/lang/String;I)I", "args": ["str", "int"]}]}
        self.assertEqual(hotspot.generate(spec, 1), hotspot.generate(spec, 1))
        self.assertNotEqual(hotspot.generate(spec, 1), hotspot.generate(spec, 2))
        self.assertEqual(len(hotspot.generate(spec, 1)), 20)

    def test_types_in(self):
        sig = "p.R.replace(Ljava/lang/String;ILp/M;)Ljava/lang/String;"
        self.assertEqual(gates.types_in(sig), {"p.R", "java.lang.String", "p.M"})


class Climb(unittest.TestCase):
    tree = {"nodes": {
        "N0": {"parent": None, "status": "frozen"},
        "N1": {"parent": "N0", "status": "frozen"},
        "N2": {"parent": "N0", "status": "open"},
        "N11": {"parent": "N1", "status": "open"},
        "N12": {"parent": "N1", "status": "leaf"},
    }}

    def test_lca(self):
        self.assertEqual(machine.lowest_common_ancestor(self.tree, ["N11", "N12"]), "N1")
        self.assertEqual(machine.lowest_common_ancestor(self.tree, ["N11", "N2"]), "N0")

    def test_target(self):
        # a leaf fails and the explanation names its sibling: withdraw their parent's split
        self.assertEqual(machine.climb_target(self.tree, "N11", ["N12"]), "N1")
        # the explanation reaches across the first split: climb to the root's split
        self.assertEqual(machine.climb_target(self.tree, "N11", ["N2"]), "N0")
        # only the node itself: its parent is the lowest node with a split
        self.assertEqual(machine.climb_target(self.tree, "N11", []), "N1")

    def test_subtree(self):
        self.assertEqual(machine.subtree(self.tree, "N1"), ["N1", "N11", "N12"])


if __name__ == "__main__":
    unittest.main()
