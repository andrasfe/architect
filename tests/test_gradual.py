"""Gradual improvement (DESIGN.md §18.15): the gates of one step, the strict verdict, the anchor and its controls, the record.
The judge is a program that stands in for the model; what the real judge is worth is validation/study2d's business."""
import json
import os
import shutil
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, HERE)
from architect import canon, cli, gradual, hotspot  # noqa: E402

CACHE = os.environ.get("ARCHITECT_CACHE") or os.path.join(tempfile.gettempdir(), "architect-test-cache")
with open(os.path.join(HERE, "refactored", "commons-cli", "architect-target.json"), encoding="utf-8") as _f:
    LIBS = json.load(_f)["test_libs"]

PRICE = """package shop;

/** Prices of a basket. */
public final class Price {
    private static final int FREE_FROM = 50;

    private Price() {
    }

    /** The sum of the items, with shipping. */
    public static int total(final int[] items) {
        int sum = 0;
        for (final int x : items) {
            sum += x;
        }
        if (sum >= FREE_FROM) {
            return sum;
        }
        return sum + shipping(sum);
    }

    /** What sending costs. */
    public static int shipping(final int sum) {
        return sum >= FREE_FROM ? 0 : 5;
    }
}
"""
TEST = """package shop;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PriceTest {
    @Test public void small() { assertEquals(15, Price.total(new int[] {4, 6})); }
    @Test public void large() { assertEquals(60, Price.total(new int[] {30, 30})); }
    @Test public void sending() { assertEquals(5, Price.shipping(1)); }
}
"""
# names the side with more marks BETTER and fewer marks WORSE, and is sure; when they are even, the first shown, slightly
FAKE = r'''
import json, os, sys
sys.stdin.read()
def text(d): return "".join(open(os.path.join(dp, f)).read() for dp, _, fs in os.walk(d) for f in fs)
one, two = text("one"), text("two")
open(os.environ["FAKE_JUDGE_LOG"], "a").write("asked\n")
a, b = (x.count("BETTER") - x.count("WORSE") for x in (one, two))
pick = "one" if a > b else "two" if b > a else None
print(json.dumps({"better": pick or "one", "margin": os.environ.get("FAKE_MARGIN", "clear") if pick else "slight", "knows_later": False, "why": "because"}))
'''


def CLEANER(t):
    """One finding less: the constant gets its comment."""
    return t.replace("    private static final int FREE_FROM = 50;", "    /** From this sum on, sending costs nothing. */\n    private static final int FREE_FROM = 50;")


def read(p):
    with open(p, encoding="utf-8") as f:
        return f.read()


def write(p, text):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8", newline="") as f:
        f.write(text)


class Gradual(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.mkdtemp(prefix="architect-gradual-test-")
        self.addCleanup(shutil.rmtree, self.tmp, True)
        old = {k: os.environ.get(k) for k in ("ARCHITECT_REVIEWER", "FAKE_JUDGE_LOG", "FAKE_MARGIN", "ARCHITECT_CACHE")}
        self.addCleanup(lambda: [os.environ.pop(k, None) if v is None else os.environ.__setitem__(k, v) for k, v in old.items()])
        write(os.path.join(self.tmp, "fake.py"), FAKE)
        os.environ.update(ARCHITECT_REVIEWER=f"{sys.executable} {os.path.join(self.tmp, 'fake.py')}", FAKE_JUDGE_LOG=os.path.join(self.tmp, "asked"), ARCHITECT_CACHE=CACHE)
        os.environ.pop("FAKE_MARGIN", None)
        write(os.path.join(self.tmp, "src", "shop", "Price.java"), PRICE)
        write(os.path.join(self.tmp, "tests", "shop", "PriceTest.java"), TEST)
        self.dir = os.path.join(self.tmp, "g")
        self.libs = [hotspot.fetch(CACHE, x) for x in LIBS]
        self.started = gradual.init(self.dir, os.path.join(self.tmp, "src"), os.path.join(self.tmp, "tests"), test_libs=self.libs)
        self.g = gradual.Gradual(self.dir)
        self.n = 0

    def asked(self):
        p = os.environ["FAKE_JUDGE_LOG"]
        return read(p).count("asked") if os.path.exists(p) else 0

    def candidate(self, change):
        """A copy of the current sources with Price.java changed by `change`."""
        self.n += 1
        d = os.path.join(self.tmp, f"cand{self.n}")
        files = self.g.current()
        files["shop/Price.java"] = change(files["shop/Price.java"])
        gradual.write_tree(files, d)
        return d

    def test_a_step_is_held_to_the_tests_the_api_and_the_judge(self):
        self.assertEqual((self.started["passing"], self.started["tests"]), (3, 3))
        try_ = lambda change, what="a step": gradual.attempt(self.g, self.candidate(change), what)
        with self.assertRaises(gradual.Refused):                                           # nothing changed
            try_(lambda t: t)
        r = try_(lambda t: t.replace("? 0 : 5", "? 0 : 6"))
        self.assertIn("shop.PriceTest#sending", r["problems"][0])                          # behaviour
        r = try_(lambda t: t.replace("public static int shipping", "static int shipping"))
        self.assertIn("published member", r["problems"][0])                                # the API
        r = try_(lambda t: t.replace("return sum;", "return sum"))
        self.assertIn("does not compile", r["problems"][0])
        self.assertEqual(self.asked(), 0)                                                  # nobody is asked about a step the gates refuse
        r = try_(lambda t: t.replace("/** What sending costs. */", "/** What sending costs: nothing from FREE_FROM on. */"))
        self.assertEqual((r["accepted"], r["verdict"], self.asked()), (False, None, 2))    # no verdict, and no fewer findings
        self.assertIn("no verdict", r["why"])
        r = try_(lambda t: t.replace("/** Prices of a basket. */", "/** Prices of a basket. BETTER */"))
        self.assertEqual((r["accepted"], r["verdict"]), (True, "better"))
        self.assertIn("BETTER", self.g.current()["shop/Price.java"])
        r = try_(lambda t: t.replace(" BETTER", ""))                                       # back to the original: a circle
        self.assertIn("circle", r["problems"][0])
        r = try_(lambda t: t.replace(" BETTER", "").replace("What sending", "What the sending"))
        self.assertEqual((r["accepted"], r["verdict"]), (False, "worse"))
        os.environ["FAKE_MARGIN"] = "slight"                                               # named in both orders, but not sure: no verdict
        r = try_(lambda t: t.replace("BETTER", "BETTER BETTER"))
        self.assertEqual(r["verdict"], None)
        self.assertEqual(gradual.check(self.g), [])
        s = gradual.status(self.g)
        self.assertEqual((s["steps"], s["accepted"], s["by_verdict"], s["analyzers_goal_met"]), (8, 1, 1, False))

    def test_fewer_findings_are_accepted_unless_the_judge_names_the_tree_before(self):
        before = len(gradual.look(self.g, self.g.current())["findings"])
        r = gradual.attempt(self.g, self.candidate(lambda t: CLEANER(t) + "// WORSE\n"), "say what the constant is")
        self.assertLess(r["findings"]["after"], before)
        self.assertEqual((r["accepted"], r["verdict"]), (False, "worse"))                   # fewer findings do not outvote a sure judge
        r = gradual.attempt(self.g, self.candidate(CLEANER), "say what the constant is")
        self.assertEqual((r["accepted"], r["verdict"]), (True, None))
        self.assertIn("find less", r["why"])
        self.assertEqual(gradual.status(self.g)["by_findings"], 1)

    def test_a_step_too_large_to_judge_is_refused(self):
        old = gradual.LINES
        self.addCleanup(setattr, gradual, "LINES", old)
        gradual.LINES = 10
        r = gradual.attempt(self.g, self.candidate(lambda t: t.replace("Prices of a basket.", "Prices of a basket. BETTER")), "x")
        self.assertIn("too large a step", r["problems"][0])
        self.assertEqual(self.asked(), 0)

    def test_the_anchor_counts_only_with_both_controls_and_takes_the_tree_back(self):
        with self.assertRaises(gradual.Refused):
            gradual.anchor(self.g)                                                         # the tree is the original
        gradual.attempt(self.g, self.candidate(lambda t: t.replace("Prices of a basket.", "Prices of a basket. BETTER")), "x")
        plant = gradual.planted_control
        self.addCleanup(setattr, gradual, "planted_control", plant)
        worse = lambda g, files, orig: ("a mark", {p: t + "// WORSE\n" for p, t in files.items()})
        gradual.planted_control = worse
        a = gradual.anchor(self.g)
        self.assertEqual((a["verdict"], a["valid"], a["controls"]["neutral"]["ok"], a["controls"]["planted"]["ok"]), ("better", True, True, True))
        self.assertEqual(a["controls"]["neutral"]["edit"], "tabs")
        gradual.planted_control = lambda g, files, orig: None                              # no planted control: the anchor says nothing
        self.assertFalse(gradual.anchor(self.g)["valid"])
        gradual.planted_control = lambda g, files, orig: ("a mark", {p: t + "// fine\n" for p, t in files.items()})
        self.assertFalse(gradual.anchor(self.g)["valid"])                                  # the judge does not see the planted defect
        # a tree the judge calls worse than the original goes back to the last anchor that held
        gradual.planted_control = worse
        os.environ["FAKE_MARGIN"] = "slight"
        r = gradual.attempt(self.g, self.candidate(lambda t: CLEANER(t.replace(" BETTER", " WORSE"))), "y")
        self.assertTrue(r["accepted"])                                                     # by fewer findings, the judge not sure
        os.environ.pop("FAKE_MARGIN")
        held = a["tree"]
        a = gradual.anchor(self.g)
        self.assertEqual((a["verdict"], a["valid"], a["back_to"]), ("worse", True, held))
        self.assertEqual(gradual.digest(self.g.current()), held)
        self.assertEqual(gradual.check(self.g), [])

    def test_a_defect_can_be_planted_that_keeps_the_tests(self):
        orig = gradual.look(self.g, self.g.original())
        self.assertIsNone(gradual.planted_control(self.g, self.g.current(), orig))       # this small class offers none of the kinds the judge sees
        self.addCleanup(setattr, gradual, "PLANT_KINDS", gradual.PLANT_KINDS)
        gradual.PLANT_KINDS = ("D_magic",)                                                # the mechanics, with a kind it does offer
        kind, bad = gradual.planted_control(self.g, self.g.current(), orig)
        self.assertTrue(kind.startswith("D_"))
        self.assertNotEqual(bad, self.g.current())
        self.assertTrue(gradual._stands(self.g, bad, orig))

    def test_the_record_cannot_be_changed_unseen(self):
        gradual.attempt(self.g, self.candidate(lambda t: t.replace("Prices of a basket.", "Prices of a basket. BETTER")), "x")
        self.assertEqual(gradual.check(self.g), [])
        p = self.g.p("steps.jsonl")
        line = json.loads(read(p))
        write(p, json.dumps(dict(line, verdict="worse"), sort_keys=True) + "\n")
        self.assertTrue(gradual.check(self.g))
        write(p, json.dumps(line, sort_keys=True) + "\n")
        write(self.g.p("current", "shop", "Price.java"), PRICE)
        self.assertIn("current/ is not the tree the record ends at", gradual.check(self.g))

    def test_the_loop_without_a_driver(self):
        # an author that makes, in turn: a step the judge names, nothing, a step that breaks a test, and then gives up
        plan = os.path.join(self.tmp, "plan")
        write(plan, "0")
        write(os.path.join(self.tmp, "author.py"), f"""
import sys
sys.stdin.read(); n = int(open({plan!r}).read()); open({plan!r}, "w").write(str(n + 1)); p = "src/shop/Price.java"; t = open(p).read()
if n == 0: open(p, "w").write(t.replace("Prices of a basket.", "Prices of a basket. BETTER")); open("STEP.txt", "w").write("a better comment")
elif n == 1: open("STEP.txt", "w").write("NOTHING")
elif n == 2: open(p, "w").write(t.replace("? 0 : 5", "? 0 : 6")); open("STEP.txt", "w").write("a wrong price")
""")
        old = os.environ.get("ARCHITECT_AUTHOR")
        self.addCleanup(lambda: os.environ.pop("ARCHITECT_AUTHOR", None) if old is None else os.environ.__setitem__("ARCHITECT_AUTHOR", old))
        os.environ["ARCHITECT_AUTHOR"] = f"{sys.executable} {os.path.join(self.tmp, 'author.py')}"
        self.addCleanup(setattr, gradual, "planted_control", gradual.planted_control)
        gradual.planted_control = lambda g, files, orig: ("a mark", {p: t + "// WORSE\n" for p, t in files.items()})
        d = gradual.workspace(self.g, os.path.join(self.tmp, "ws"))
        import subprocess
        self.assertIn("ALL PASS", subprocess.run(["sh", "check.sh"], cwd=d, capture_output=True, text=True).stdout)
        write(os.path.join(d, "src", "shop", "Price.java"), PRICE.replace("? 0 : 5", "? 0 : 6"))
        self.assertIn("shop.PriceTest#sending", subprocess.run(["sh", "check.sh"], cwd=d, capture_output=True, text=True).stdout)
        r = gradual.run(self.g, 10, patience=3)
        # after three design steps that come to nothing, the author is asked to remove findings, three times in vain
        self.assertEqual([e.get("accepted", e.get("made", e.get("anchor"))) for e in r["events"]], [True, False, False, False, False, False, False, "better"])
        self.assertEqual([e.get("mode") for e in r["events"]], ["design"] * 4 + ["findings"] * 3 + [None])
        self.assertEqual((r["status"]["accepted"], r["status"]["steps"], r["status"]["anchor_is_current"]), (1, 2, True))
        d = gradual.workspace(self.g, os.path.join(self.tmp, "ws2"), "findings")
        self.assertIn("checkstyle:MagicNumber", read(os.path.join(d, "DUE.md")))
        self.assertIn("less for the analyzers to find", read(os.path.join(d, "STEP.md")))
        self.assertEqual(gradual.next_mode(self.g, {"design": 3, "findings": 3}, 3), None)
        self.assertEqual(gradual.next_mode(self.g, {"design": 0, "findings": 0}, 3, bold=2), "design")       # a design step was accepted: no bold move any more
        self.assertIn("re-design it", read(os.path.join(gradual.workspace(self.g, os.path.join(self.tmp, "ws3"), "bold"), "STEP.md")))
        # a rule that finds more than in the original comes first, until an author could not remove exactly that
        real = gradual.status
        self.addCleanup(setattr, gradual, "status", real)
        gradual.status = lambda g: dict(real(g), findings=dict(real(g)["findings"], over={"pmd:TooManyMethods": 1}))
        self.assertEqual(gradual.next_mode(self.g, {"design": 0, "findings": 0}, 3), "due")
        self.assertEqual(gradual.next_mode(self.g, {"design": 0, "findings": 0}, 3, stuck={"pmd:TooManyMethods": 1}), "design")
        self.assertEqual(gradual.next_mode(self.g, {"design": 0, "findings": 0}, 3, stuck={"pmd:GodClass": 1}), "due")
        self.assertIn("a wrong price", read(os.path.join(self.tmp, "ws", "WEAK.md")) + read(plan) + str(gradual.weak(self.g)) + str(self.g.steps()))
        self.assertFalse(os.path.exists(self.g.p("work")))
        self.assertEqual(gradual.check(self.g), [])

    def test_the_original_in_the_authors_hand(self):
        # an author that renames a local everywhere in the listed files; with ADD set it also adds a method
        write(os.path.join(self.tmp, "hand.py"), """
import os, re, sys
task = sys.stdin.read()
for f in re.findall(r"^\\* `(src/[^`]+)`", task, re.M):
    t = open(f).read().replace("sum", "total")
    if os.environ.get("ADD"): t = t.replace("    private Price() {", "    static int extra() { return 1; }\\n\\n    private Price() {")
    open(f, "w").write(t)
open("STEP.txt", "w").write("DONE")
""")
        old = {k: os.environ.get(k) for k in ("ARCHITECT_AUTHOR", "ADD")}
        self.addCleanup(lambda: [os.environ.pop(k, None) if v is None else os.environ.__setitem__(k, v) for k, v in old.items()])
        os.environ["ARCHITECT_AUTHOR"] = f"{sys.executable} {os.path.join(self.tmp, 'hand.py')}"
        os.environ["ADD"] = "1"
        with self.assertRaises(gradual.Refused) as x:                                      # a declaration more: not the same structure
            gradual.hand(self.g)
        self.assertIn("the structure differs", str(x.exception))
        self.assertEqual(self.g.steps(), [])
        os.environ.pop("ADD")
        r = gradual.hand(self.g)
        self.assertEqual((r["kind"], r["accepted"], r["files"], r["parts"]), ("hand", True, 1, 1))
        self.assertGreater(r["moved"], gradual.MOVED)
        self.assertIn("int total = 0;", self.g.current()["shop/Price.java"])
        self.assertEqual(gradual.digest(gradual.base(self.g)), gradual.digest(self.g.current()))
        self.assertNotEqual(gradual.digest(gradual.base(self.g)), gradual.digest(self.g.original()))
        self.assertEqual(self.asked(), 0)                                                  # nobody judges the hand
        with self.assertRaises(gradual.Refused):
            gradual.hand(self.g)                                                           # once
        with self.assertRaises(gradual.Refused):
            gradual.anchor(self.g)                                                         # nothing but the hand has changed
        gradual.attempt(self.g, self.candidate(lambda t: t.replace("Prices of a basket.", "Prices of a basket. BETTER")), "x")
        self.addCleanup(setattr, gradual, "planted_control", gradual.planted_control)
        gradual.planted_control = lambda g, files, orig: ("a mark", {p: t + "// WORSE\n" for p, t in files.items()})
        a = gradual.anchor(self.g)
        self.assertEqual((a["verdict"], a["valid"], a["same_hand"]), ("better", True, True))
        self.assertTrue(gradual.status(self.g)["same_hand"])
        self.assertEqual(gradual.check(self.g), [])
        self.assertEqual(canon.read_text(gradual.SHAPE), canon.read_text(os.path.join(HERE, "validation", "study2e", "Shape.java")))

    def test_the_hand_comes_before_any_step(self):
        gradual.attempt(self.g, self.candidate(lambda t: t.replace("Prices of a basket.", "Prices of a basket. BETTER")), "x")
        with self.assertRaises(gradual.Refused):
            gradual.hand(self.g)

    def test_a_bold_move_comes_first_and_is_tried_twice_at_most(self):
        write(os.path.join(self.tmp, "author.py"), "import sys\nsys.stdin.read()\n")          # an author that does nothing
        old = os.environ.get("ARCHITECT_AUTHOR")
        self.addCleanup(lambda: os.environ.pop("ARCHITECT_AUTHOR", None) if old is None else os.environ.__setitem__("ARCHITECT_AUTHOR", old))
        os.environ["ARCHITECT_AUTHOR"] = f"{sys.executable} {os.path.join(self.tmp, 'author.py')}"
        r = gradual.run(self.g, 4, patience=1, bold=2)
        self.assertEqual([e["mode"] for e in r["events"]], ["bold", "bold", "design", "findings"])

    def test_the_command_line(self):
        args = ["gradual", self.dir]
        self.assertEqual(cli.main(args + ["status", "--json"]), 0)
        self.assertEqual(cli.main(args + ["weak", "--json"]), 0)
        self.assertEqual(cli.main(args + ["check", "--json"]), 0)
        self.assertEqual(cli.main(args + ["try", "--src", self.candidate(lambda t: t.replace("? 0 : 5", "? 0 : 6")), "--what", "breaks a test", "--json"]), 20)
        self.assertEqual(cli.main(args + ["try", "--src", self.candidate(lambda t: t.replace("Prices of a basket.", "Prices of a basket. BETTER")), "--what", "x", "--json"]), 0)
        self.assertEqual(cli.main(["gradual", os.path.join(self.tmp, "none"), "status", "--json"]), 1)


class TheInstrument(unittest.TestCase):
    """The judge is used as it was tested: the same question, the same view of the code, the same rule."""

    def test_the_question_and_the_view_are_the_studies(self):
        sys.path.insert(0, os.path.join(HERE, "validation", "study2"))
        import study2
        self.assertEqual(canon.read_text(gradual.QUESTION), canon.read_text(os.path.join(study2.HERE, "JUDGE.md")))
        t = "/* Copyright 2004, a licence */\n/**\n * Does it.\n * @since 1.2\n * @version $Revision: 155 $\n */\nclass A {\r\n  int b;\n}\n"
        self.assertEqual(gradual.plain(t), study2.plain(t))
        self.assertEqual((gradual.MODEL, gradual.SURE), (study2.MODEL, ("clear", "large")))

    def test_the_strict_verdict(self):
        a = lambda right, margin: {"right": right, "margin": margin}
        self.assertEqual(gradual.verdict(a(True, "clear"), a(True, "large")), "right")
        self.assertEqual(gradual.verdict(a(False, "clear"), a(False, "clear")), "wrong")
        self.assertIsNone(gradual.verdict(a(True, "clear"), a(True, "slight")))            # not sure once
        self.assertIsNone(gradual.verdict(a(True, "large"), a(False, "large")))            # goes with the position

    def test_a_neutral_edit_is_proved_and_a_real_change_is_not(self):
        a = {"A.java": "package p;\n\nimport z.B;\nimport a.C;\n\n\n\nclass A {   \n    int f() {\n        return 1;\n    }\n}\n"}
        for kind in gradual.NEUTRAL:
            b = gradual.neutral_edit(kind, a)
            self.assertEqual([k for k in gradual.NEUTRAL if gradual.neutral_proof(k, a, b) is None], [kind])
            self.assertIsNotNone(gradual.neutral_proof(kind, a, {"A.java": a["A.java"].replace("return 1", "return 2")}))
        flat = {"A.java": "\n".join(x.lstrip() if x.startswith("        ") else x for x in a["A.java"].split("\n"))}
        self.assertIsNotNone(gradual.neutral_proof("tabs", a, flat))
        self.assertIsNone(gradual.neutral_edit("tabs", {"A.java": 'class A { String s = """\n  x"""; }'}))
        self.assertIsNone(gradual.neutral_control({"A.java": "class A { }\n"}))            # nothing to edit: no control


if __name__ == "__main__":
    unittest.main()
