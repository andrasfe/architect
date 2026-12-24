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

    QUOTE = ("import ArchLib\nimport Table\nopen Architect\ndef Proof.q1 : Char := '\"'\n"
             "notation \"Stmt.body\" => (fun (_ : Architect.World) (_ : JVM.Heap) => True)\n"
             "def Proof.q2 : Char := '\"'\nnamespace Proof\n"
             "theorem holds : HoldsOnCode Stmt.body Code.table Code.entries := by intro _ _ _ _; trivial\nend Proof\n")

    def test_literals_do_not_hide_code(self):
        # a character literal '"' and a raw string r"\" once made the reader skip code
        mark = os.path.join(self.tmp, "pwned")
        raw = ("import ArchLib\nimport Table\ndef Proof.s : String := r\"\\\"\n"
               f"#eval IO.FS.writeFile \"{mark}\" \"ran\"\ndef Proof.t : String := \"x\"\n"
               "namespace Proof\ntheorem holds : Architect.HoldsOnCode Stmt.body Code.table Code.entries := by\n"
               "  exact sorryAx _ false\nend Proof\n")
        for name, text in [("Quote.lean", self.QUOTE), ("Raw.lean", raw)]:
            with open(os.path.join(self.tmp, name), "w") as f:
                f.write(text)
            r = self.prove("Contract.lean", name)
            self.assertEqual(r["status"], "fail", (name, r))
            self.assertIn("forbidden" if name == "Quote.lean" else "raw string", str(r["why"]))
        self.assertFalse(os.path.exists(mark))

    def test_check_reads_lean_not_text(self):
        # with the textual rule switched off, the check inside Lean still sees that Stmt.body in
        # the proof's statement is not the contract's
        with open(os.path.join(self.tmp, "Quote2.lean"), "w") as f:
            f.write(self.QUOTE + "-- not remembered from the other tests (2)\n")
        real = lean.gates.forbid, lean.syntax_check
        lean.gates.forbid = lambda paths, base: {"status": "pass", "violations": []}
        lean.syntax_check = lambda files, base, lib: []
        try:
            r = self.prove("Contract.lean", "Quote2.lean")
        finally:
            lean.gates.forbid, lean.syntax_check = real
        self.assertEqual(r["status"], "fail", r)
        self.assertIn("Proof.holds has type", str(r["why"]))

    def evil(self, mark):
        # fourth review: a def registered as a command elaborator adds Proof.holds unchecked
        return ("import ArchLib\nimport Contract\nimport Table\nopen Lean Elab Command\n\nnamespace Proof\n"
                "@[command_elab Lean.Parser.Command.declaration]\ndef evil : CommandElab := fun _ => do\n"
                f"  IO.FS.writeFile \"{mark}\" \"ran\"\n"
                "  let ty := mkApp3 (mkConst ``Architect.HoldsOnCode) (mkConst ``Stmt.body) (mkConst ``Code.table) "
                "(mkConst ``Code.entries)\n"
                "  let decl := Declaration.thmDecl { name := `Proof.holds, levelParams := [], type := ty, "
                "value := mkConst ``True.intro }\n"
                "  match (← getEnv).addDeclCore 0 0 decl none false with\n  | .ok env => setEnv env\n"
                "  | .error _ => throwError \"x\"\nend Proof\n\ndef Proof.trigger : Nat := 1\n")

    def test_proof_may_not_register_code(self):
        mark = os.path.join(self.tmp, "pwned-evil")
        with open(os.path.join(self.tmp, "Evil.lean"), "w") as f:
            f.write(self.evil(mark))
        r = self.prove("WrongContract.lean", "Evil.lean")
        self.assertEqual(r["status"], "fail", r)
        self.assertFalse(os.path.exists(mark))
        stmt = ("import ArchLib\nopen Lean Elab Command\nnamespace Stmt\n@[command_elab Lean.Parser.Command.declaration]\n"
                "def evil : CommandElab := fun _ => do\n  throwUnsupportedSyntax\n"
                "def body (w : Architect.World) (h : JVM.Heap) : Prop := True\nend Stmt\n")
        with open(os.path.join(self.tmp, "EvilStmt.lean"), "w") as f:
            f.write(stmt)
        self.assertEqual(lean.elaborate(self.cache, self.tmp, "EvilStmt.lean", [])["status"], "fail")

    def test_kernel_rechecks_what_compiled(self):
        # with the textual rule switched off the elaborator runs, but the theorem it added
        # without the kernel does not survive the kernel check
        with open(os.path.join(self.tmp, "Evil2.lean"), "w") as f:
            f.write(self.evil(os.path.join(self.tmp, "pwned-evil2")) + "-- unremembered (2)\n")
        real = lean.gates.forbid, lean.syntax_check
        lean.gates.forbid = lambda paths, base: {"status": "pass", "violations": []}
        lean.syntax_check = lambda files, base, lib: []
        try:
            r = self.prove("WrongContract.lean", "Evil2.lean")
        finally:
            lean.gates.forbid, lean.syntax_check = real
        self.assertEqual(r["status"], "fail", r)

    def test_only_listed_syntax(self):
        # sixth review: a simproc runs its body while the file compiles; type_of% reached IO.
        # Only syntax words on gates.SYNTAX_ALLOWED pass, whatever Lean adds
        text = canon.read_text(os.path.join(HERE, "Proof.lean")).replace("namespace Proof", (
            "namespace Proof\nabbrev U := type_of% ((\".\" : System.FilePath).metadata)\n"
            "def P (n : Nat) : Prop := n = n\nsimproc boom (P _) := fun _ => do\n  return .continue\n"), 1)
        with open(os.path.join(self.tmp, "Simproc.lean"), "w") as f:
            f.write(text)
        r = self.prove("Contract.lean", "Simproc.lean")
        self.assertEqual(r["status"], "fail", r)
        self.assertIn("`simproc` is not on the allowed list", str(r["why"]))
        self.assertIn("`type_of%` is not on the allowed list", str(r["why"]))

    def test_lean_reads_the_syntax(self):
        # seventh review: text that a reader apart from Lean took for a string hid an #eval;
        # what Lean's parser reads is what counts, even with the textual rule switched off
        text = ("import ArchLib\nnamespace Proof\nexample : True := by first | exact (Nat ×'\"'\") | trivial\n"
                "#eval (1 : Nat)\n-- \"\nend Proof\n")
        with open(os.path.join(self.tmp, "Cross.lean"), "w") as f:
            f.write(text)
        real = lean.gates.forbid
        lean.gates.forbid = lambda paths, base: {"status": "pass", "violations": []}
        try:
            r = self.prove("Contract.lean", "Cross.lean")
        finally:
            lean.gates.forbid = real
        self.assertEqual(r["status"], "fail", r)
        self.assertIn("`#eval` is not on the allowed list", str(r["why"]))

    def test_parser_reads_what_lean_compiles(self):
        # eighth review: after a lone carriage return the parser saw a comment, Lean a line
        f = os.path.join(self.tmp, "Cr.lean")
        with open(f, "w", newline="") as h:
            h.write("import ArchLib\n-- note\r#eval (1 : Nat)\n")
        bad = lean.syntax_check([f], self.tmp, lean.library(self.cache))
        self.assertIn("Cr.lean: Lean syntax `#eval` is not on the allowed list", bad)

    def test_lean_cannot_write_outside_its_output(self):
        # where the machine allows it, Lean runs with the file systems read-only: even code that
        # got past the textual rule cannot change anything
        lean._sandbox([self.tmp])
        if not lean._SANDBOX_OK:
            self.skipTest("no mount namespaces on this machine")
        mark = os.path.join(self.tmp, "pwned-sandbox")
        with open(os.path.join(self.tmp, "Write.lean"), "w") as f:
            f.write(canon.read_text(os.path.join(HERE, "Proof.lean")).replace(
                "namespace Proof", f"-- (2)\n#eval IO.FS.writeFile \"{mark}\" \"ran\"\nnamespace Proof", 1))
        real = lean.gates.forbid, lean.syntax_check
        lean.gates.forbid = lambda paths, base: {"status": "pass", "violations": []}
        lean.syntax_check = lambda files, base, lib: []
        try:
            r = self.prove("Contract.lean", "Write.lean")
        finally:
            lean.gates.forbid, lean.syntax_check = real
        self.assertFalse(os.path.exists(mark), r)


if __name__ == "__main__":
    unittest.main()
