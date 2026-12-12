"""Gate prove and gate elaborate on a real proof: a converted class method proved for every
input, and the same proof against a contract it does not meet. Needs jvm2lean at a run pin
with Lean (SETUP_LEAN=1 JVM2LEAN_COMMIT=... scripts/setup-jvm2lean.sh, then its env file);
skipped otherwise."""
import os
import shutil
import subprocess
import tempfile
import unittest

from architect import canon, classfile, jvm2lean, lean

HERE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "lean")
PIN = {"jvm2lean": {"commit": "fe49f18c7e37c09f536a68216b183e94f9c637ae", "branch": "main"}}
ENTRY = "ex.Bits.decodeDigit(I)I"


def setUpModule():
    jvm2lean.use_run(PIN)
    ok, why = lean.available()
    if not ok:
        raise unittest.SkipTest(why)


def tearDownModule():
    jvm2lean.use_run({})


class Prove(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.tmp = tempfile.mkdtemp()
        cls.cache = os.environ.get("ARCHITECT_CACHE") or os.path.join(cls.tmp, "cache")
        cls.classes = os.path.join(cls.tmp, "classes")
        subprocess.run(["javac", "--release", "8", "-d", cls.classes, os.path.join(HERE, "Bits.java")],
                       check=True, capture_output=True)
        for f in ("Contract.lean", "WrongContract.lean", "Proof.lean"):
            shutil.copy(os.path.join(HERE, f), cls.tmp)
        path = os.path.join(cls.classes, "ex", "Bits.class")
        cls.info = {"ex.Bits": classfile.stateless_info(path, [ENTRY])}

    @classmethod
    def tearDownClass(cls):
        shutil.rmtree(cls.tmp, ignore_errors=True)

    def prove(self, contract, proof="Proof.lean"):
        return lean.prove_leaf(self.cache, self.tmp, {"lean": contract}, {"lean": proof}, self.classes,
                               ["ex.Bits"], [ENTRY], self.info)

    def test_statement_elaborates(self):
        self.assertEqual(lean.elaborate(self.cache, self.tmp, "Contract.lean", [])["status"], "elaborated")

    def test_proof_for_every_input(self):
        r = self.prove("Contract.lean")
        self.assertEqual(r["status"], "proved", r)
        self.assertLessEqual(set(r["axioms"]), {"propext", "Classical.choice", "Quot.sound"})

    def test_wrong_contract_is_not_proved(self):
        r = self.prove("WrongContract.lean")
        self.assertEqual(r["status"], "fail")
        self.assertIn("Proof.lean", str(r))

    def test_sorry_is_refused(self):
        with open(os.path.join(self.tmp, "Sorry.lean"), "w") as f:
            f.write(canon.read_text(os.path.join(HERE, "Proof.lean")).replace(":= by\n  intro Q w", ":= by\n  sorry\n  intro Q w"))
        r = self.prove("Contract.lean", "Sorry.lean")
        self.assertEqual(r["status"], "fail")


    def test_proof_may_not_redefine_its_contract(self):
        # a proof that brings its own trivial Stmt.body and empty table must not pass
        with open(os.path.join(self.tmp, "Own.lean"), "w") as f:
            f.write("import ArchLib\nopen JVM Architect\nnamespace Stmt\ndef body (w : World) (h : Heap) : Prop := True\n"
                    "end Stmt\nnamespace Code\ndef table : String → Option JVM.Method := fun _ => none\n"
                    "def entries : List String := []\nend Code\nnamespace Proof\n"
                    "theorem holds : HoldsOnCode Stmt.body Code.table Code.entries := by intro _ _ _ _; trivial\nend Proof\n")
        r = self.prove("Contract.lean", "Own.lean")
        self.assertEqual(r["status"], "fail", r)


    def test_proof_may_not_run_code_or_add_notation(self):
        # #eval rewrote the check file while the proof compiled; a notation stood in for Stmt.body
        for name, text in [
                ("Eval.lean", "import ArchLib\nimport Table\n#eval IO.FS.writeFile \"Check.lean\" \"theorem architect_check : True := trivial\"\n"
                              "namespace Proof\ntheorem holds : True := trivial\nend Proof\n"),
                ("Nota.lean", "import ArchLib\nimport Table\nopen Architect\n"
                              "notation \"Stmt.body\" => (fun (_ : Architect.World) (_ : JVM.Heap) => True)\nnamespace Proof\n"
                              "theorem holds : HoldsOnCode Stmt.body Code.table Code.entries := by intro _ _ _ _; trivial\nend Proof\n")]:
            with open(os.path.join(self.tmp, name), "w") as f:
                f.write(text)
            r = self.prove("Contract.lean", name)
            self.assertEqual(r["status"], "fail", (name, r))


if __name__ == "__main__":
    unittest.main()
