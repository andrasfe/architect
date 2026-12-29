"""Design feedback (DESIGN.md §18.10): what a step changes for the analyzers, and the design pointers."""
import concurrent.futures
import os
import shutil
import subprocess
import tempfile
import time
import unittest
import zipfile

from architect import analyzers, baseline, canon, feedback, hotspot, pointers, target
from tests.test_example import read, write

CACHE = os.environ.get("ARCHITECT_CACHE") or os.path.join(tempfile.gettempdir(), "architect-test-cache")


def f(rule, cls, member, line, message):
    return analyzers.finding("pmd", rule, cls, member, line, message)


class Delta(unittest.TestCase):
    def test_new_gone_moved_kept(self):
        old = {"p.A": "class A {\n    int first = compute(1);\n    int second;\n}", "p.C": "class C {\n}"}
        new = {"p.B": "class B {\n\n    int first = compute(1);\n}", "p.C": "class C {\n}"}
        before = [f("X", "p.A", "", 2, "bad"), f("Y", "p.A", "", 3, "gone soon"), f("Z", "p.C", "m", 1, "says 'm'")]
        after = [f("X", "p.B", "", 3, "bad"), f("W", "p.B", "", 1, "never seen"), f("Z", "p.C", "m", 1, "says 'm'")]
        d = feedback.delta(before, after, old, new)
        self.assertEqual([x["rule"] for x in d["new"]], ["W"])
        self.assertEqual([x["rule"] for x in d["gone"]], ["Y"])
        self.assertEqual([(a["class"], b["class"]) for a, b in d["moved"]], [("p.A", "p.B")])     # the same line of code
        self.assertEqual([x["rule"] for x in d["kept"]], ["Z"])

    def test_every_finding_is_in_one_group(self):
        src = {"p.A": "class A {\n}"}
        one = f("X", "p.A", "", 1, "same key")
        d = feedback.delta([one], [one, one, one], src, src)            # one key may stand for several findings
        self.assertEqual({k: len(v) for k, v in d.items()}, {"new": 2, "moved": 0, "gone": 0, "kept": 1})
        d = feedback.delta([one, one], [one], src, src)
        self.assertEqual({k: len(v) for k, v in d.items()}, {"new": 0, "moved": 0, "gone": 1, "kept": 1})

    def test_a_rename_is_not_a_new_problem_and_a_second_rule_is(self):
        src = {"p.A": "x\n" * 9}
        d = feedback.delta([f("X", "p.A", "", 1, "the method 'old' is long")], [f("X", "p.A", "", 5, "the method 'fresh' is long"),
                                                                             f("Y", "p.A", "", 5, "the method 'fresh' is long")], src, src)
        self.assertEqual(([x["rule"] for x in d["new"]], len(d["moved"])), (["Y"], 1))

    def test_a_suppression_is_no_repair(self):
        old = {"p.A": "class A { }"}
        new = {"p.A": '@SuppressWarnings("PMD")\nclass A { int x; // NOPMD\n}', "p.B": "class B { }"}
        self.assertEqual(feedback.suppressions(old, new), [["p.A", 0, 2]])
        self.assertEqual(feedback.suppressions(new, old), [])
        one = [f("X", "p.A", "", 1, "bad")]
        same = feedback.compare([], [], old, new)
        out = feedback.text({"analyzers": feedback.compare(one, [], old, new), "pointers": same, "suppressions": [["p.A", 0, 2]]})
        self.assertIn("0 new, 1 gone", out)
        self.assertIn("fixes none", out)

    def test_the_text_is_short_and_says_so(self):
        many = [f(f"R{i}", "p.A", "", i, "m") for i in range(feedback.GROUPS + 5)]
        out = feedback.text({"analyzers": feedback.compare([], many, {}, {}), "pointers": feedback.compare([], [], {}, {}),
                             "suppressions": []})
        self.assertIn("5 more in 5 groups", out)
        self.assertLess(len(out.splitlines()), feedback.GROUPS + 5)
        self.assertEqual(feedback.text(None), "")
        self.assertIn("no design feedback: why", feedback.text({"unavailable": "why"}))


class SharedCache(unittest.TestCase):
    def test_two_runs_unpacking_one_archive_both_get_all_of_it(self):
        d = tempfile.mkdtemp(prefix="architect-cache-")
        self.addCleanup(shutil.rmtree, d, True)
        jar = os.path.join(d, "a.jar")
        with zipfile.ZipFile(jar, "w") as z:
            for i in range(400):
                z.writestr(f"p/F{i}.java", "class F { }")
        for k in range(5):
            with concurrent.futures.ThreadPoolExecutor(6) as ex:
                got = [len(os.listdir(os.path.join(x, "p"))) for x in ex.map(lambda _: hotspot.unpack(os.path.join(d, f"c{k}"), jar), range(6))]
            self.assertEqual(got, [400] * 6)
            self.assertEqual(len(os.listdir(os.path.join(d, f"c{k}", "unpacked"))), 1)          # nothing left behind


    def test_a_mutant_is_compiled_once(self):
        """Two tree checks side by side took each other's unfinished mutants for ones that do not compile."""
        from architect import adequacy
        d = tempfile.mkdtemp(prefix="architect-cache-")
        self.addCleanup(shutil.rmtree, d, True)
        jar = os.path.join(d, "empty.jar")
        with zipfile.ZipFile(jar, "w") as z:
            z.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\n")
        real, calls = adequacy.subprocess.run, []
        self.addCleanup(setattr, adequacy.subprocess, "run", real)
        adequacy.subprocess.run = lambda *a, **k: (calls.append(1) if "-d" in a[0] else None, time.sleep(0.05), real(*a, **k))[2]
        with concurrent.futures.ThreadPoolExecutor(8) as ex:
            got = list(ex.map(lambda _: adequacy._compile(d, jar, "p/A.java", "package p;\nclass A { int f() { return 1; } }\n"), range(8)))
        self.assertEqual((len(calls), len(set(got))), (1, 1))
        self.assertTrue(os.path.exists(os.path.join(got[0], "p", "A.class")))

    def test_one_result_is_made_once(self):
        d = tempfile.mkdtemp(prefix="architect-cache-")
        self.addCleanup(shutil.rmtree, d, True)
        out, made = os.path.join(d, "result"), []

        def make(i):
            with canon.building(d, out):
                if not os.path.exists(out):
                    made.append(i)
                    write(out + ".part", str(i))
                    time.sleep(0.05)
                    os.replace(out + ".part", out)
            return read(out)
        with concurrent.futures.ThreadPoolExecutor(8) as ex:
            self.assertEqual(set(ex.map(make, range(8))), {str(made[0])})
        self.assertEqual(len(made), 1)


class Baseline(unittest.TestCase):
    """DESIGN.md §18.12: no rule finds more than in the original."""

    @staticmethod
    def f(rule, cls, member="m", message="too long"):
        return analyzers.finding("pmd", rule, cls, member, 1, message)

    def test_a_rule_is_over_only_when_it_finds_more(self):
        f = self.f
        original = [f("Long", "p.A"), f("Long", "p.B"), f("God", "p.A", "")]
        moved = [f("Long", "p.New"), f("Long", "p.B")]                        # a new name is neither free nor new
        self.assertEqual(baseline.over(moved, original), ({}, []))
        more, added = baseline.over(moved + [f("Long", "p.C"), f("Deep", "p.B")], original)
        self.assertEqual(more, {"pmd:Deep": 1, "pmd:Long": 1})
        self.assertEqual(sorted(x["class"] for x in added), ["p.B", "p.C", "p.New"])     # which of the three is the new one, the author says
        twice = [f("Long", "p.A"), f("Long", "p.A"), f("Long", "p.B")]        # one key, more often than before
        self.assertEqual(baseline.over(twice, original)[0], {"pmd:Long": 1})
        self.assertEqual(len(baseline.over(twice, original)[1]), 1)

    def test_the_goal_counts_what_is_over(self):
        f = self.f
        original = [f("Long", "p.A"), f("God", "p.A", "")]
        now = [f("Long", "p.A"), f("Long", "p.C"), f("God", "p.A", "")]
        old = target.analyzer_goal(now, (), 0)
        self.assertEqual((old["met"], old["over"], "over_rules" in old), (False, 3, False))      # editions 1 to 3: every finding
        g = target.analyzer_goal(now, (), 0, original)
        self.assertEqual((g["met"], g["over"], g["value"], g["as_in_original"], g["over_rules"]), (False, 1, 3, 2, {"pmd:Long": [2, 1]}))
        self.assertEqual(len(g["detail"]), 1)
        g = target.analyzer_goal(now, {now[1]["key"]}, 0, original)            # the panel excepted the new one
        self.assertEqual((g["met"], g["over"], g["excepted"], g["as_in_original"]), (True, 0, 1, 2))
        self.assertTrue(target.analyzer_goal(original[:1], (), 0, original)["met"])

    def test_a_share_of_the_originals_findings_at_most_is_left(self):
        """DESIGN.md §18.13: much better than the original."""
        f = self.f
        original = [f("Long", "p.A"), f("Long", "p.B"), f("Long", "p.C"), f("Long", "p.D"), f("God", "p.A", ""), f("Deep", "p.A")]
        self.assertEqual([baseline.allowed(original, s) for s in (1, 0.5, 0.25, 0.1)], [6, 3, 2, 1])     # rounded up
        self.assertEqual(baseline.allowed([], 0.25), 0)
        now = [f("Long", "p.New"), f("Long", "p.B"), f("God", "p.A", ""), f("Fresh", "p.New"), f("Deep", "p.A"), f("Deep", "p.B")]
        self.assertEqual(baseline.left(now, original), {"pmd:Long": 2, "pmd:God": 1, "pmd:Deep": 1})     # a new name is not a new finding
        g = target.share_goal(now, original, 0.25)
        self.assertEqual((g["goal"], g["value"], g["budget"], g["met"], g["over"], g["original"], g["share"]),
                         ("analyzer_share", 4, 2, False, 2, 6, 0.25))
        self.assertEqual(g["detail"][0], "pmd:Long: 2 of the original's 4")
        self.assertTrue(target.share_goal(now, original, 0.75)["met"])
        # what a rule finds beyond the original belongs to analyzer_findings: there it is fixed or excepted
        self.assertEqual(target.analyzer_goal(now, (), 0, original)["over_rules"], {"pmd:Deep": [2, 1], "pmd:Fresh": [1, 0]})
        self.assertTrue(target.share_goal([f("Fresh", "p.New")] * 9, original, 0.25)["met"])
        self.assertEqual(target.gap([g]), 1.0)
        # the share is a number above 0 and up to 1, and a later target may only lower it
        self.assertEqual([bool(target.validate({"analyzer_share": v})) for v in (0.25, 1, None, 0, 1.5, True, "0.25")],
                         [False, False, False, True, True, True, True])
        norm = lambda **k: target.normalized(dict({"rules": 5}, **k))
        self.assertTrue(any("analyzer_share" in x for x in target.looser(norm(analyzer_share=0.25), norm(analyzer_share=0.5), {})))
        self.assertTrue(any("analyzer_share" in x for x in target.looser(norm(analyzer_share=0.25), norm(), {})))
        self.assertFalse([x for x in target.looser(norm(analyzer_share=0.25), norm(analyzer_share=0.1), {}) if "analyzer_share" in x])

    def test_a_mark_that_silences_an_analyzer_is_a_finding(self):
        src = {"p.A": 'class A {\n  @SuppressWarnings("PMD.GodClass") int a; // NOPMD\n  @SuppressWarnings("unchecked") int b;\n}\n',
               "p.B": "// CHECKSTYLE:OFF\n@edu.umd.cs.findbugs.annotations.SuppressFBWarnings(\"X\") class B { }\n"}
        got = baseline.marks(src)
        self.assertEqual([(x["class"], x["line"]) for x in got], [("p.A", 2), ("p.A", 2), ("p.B", 1), ("p.B", 2)])
        self.assertEqual({(x["tool"], x["rule"]) for x in got}, {("architect", "Suppression")})
        self.assertEqual(baseline.over(got, got[:3])[0], {"architect:Suppression": 1})     # hiding a finding is no way under the count


ORIGINAL = {"Box": """package p;
/** Published. */
public class Box {
    private final int width;
    private final String name;
    static final String KEY = "the key";
    public Box(int width, String name) { this.width = width; this.name = name; }
    public int width() { return width; }
    public String name() { return name == null ? KEY : name; }
    void onlyTests() { }
}
""", "Loose": "package p;\npublic class Loose {\n    int n;\n    final int m = 2;\n    public int sum() { return n + m; }\n}\n"}
TEST = "package p;\nclass BoxTest {\n    void t() { new Box(1, null).onlyTests(); }\n}\n"


class Pointers(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.mkdtemp(prefix="architect-pointers-")
        self.addCleanup(shutil.rmtree, self.tmp, True)
        self.original = self.tree("original", ORIGINAL)
        self.tests = self.tree("tests", {"BoxTest": TEST})

    def tree(self, name, files):
        d = os.path.join(self.tmp, name)
        os.makedirs(os.path.join(d, "p"))
        for c, text in files.items():
            write(os.path.join(d, "p", c + ".java"), text)
        return d

    def found(self, name, **changed):
        d = self.tree(name, dict(ORIGINAL, **changed))
        return [(x["rule"], x["class"], x["member"]) for x in pointers.find(CACHE, d, None, self.original, self.tests, every=True)]

    def test_nothing_on_a_tree_without_the_problem(self):
        self.assertEqual(self.found("same"), [])
        # neutral edits: other layout and comments, another order, a private name
        box = ORIGINAL["Box"].replace("    void onlyTests() { }\n", "").replace("    private final int width;", "    // a note\n    void onlyTests() { }\n\n    private final int width;")
        self.assertEqual(self.found("neutral", Box=box.replace("String name;", "String title;").replace("this.name = name", "this.title = name")
                                    .replace("name == null ? KEY : name", "title == null ? KEY : title")), [])

    def test_a_field_that_is_no_longer_final(self):
        self.assertEqual(self.found("mutable", Box=ORIGINAL["Box"].replace("private final int width", "private int width")),
                         [("LostImmutability", "p.Box", "")])
        self.assertEqual(self.found("was-mutable", Loose=ORIGINAL["Loose"].replace("final int m", "int m")), [])    # it never was immutable

    def test_a_member_nobody_uses(self):
        extra = ("    static final int SPARE = 3;\n    static int again(int i) { return i == 0 ? 0 : again(i - 1); }\n"
                 "    int used() { return USED; }\n    private static final int USED = 4;\n    protected int hook() { return used(); }\n}\n")
        self.assertEqual(self.found("unused", Box=ORIGINAL["Box"].rstrip()[:-1] + extra),
                         [("UnusedMember", "p.Box", "SPARE"), ("UnusedMember", "p.Box", "again")])     # its own call is no use
        self.assertIn(("UnusedMember", "p.Box", "onlyTests"),
                      [(x["rule"], x["class"], x["member"]) for x in pointers.find(CACHE, self.original, every=True)])       # no tests given

    def test_a_text_in_two_classes(self):
        self.assertEqual(self.found("repeated", Loose=ORIGINAL["Loose"].replace("{ return", '{ String k = "the key", s = ", "; return')),
                         [("RepeatedText", "p.Box", "")])

    def test_a_method_that_only_passes_on(self):
        d = self.tree("forwarder", dict(ORIGINAL, Loose=ORIGINAL["Loose"].replace(
            "{ return n + m; }", "{ return step(3); }\n    static int step(int i) { return real(i); }\n    static int real(int i) { return i * i + 1; }\n"
            "    int way(int i) { return real(i); }\n    static class Sub extends Loose { @Override int way(int i) { return i; } }\n"
            "    public int go(Loose l) { return l.way(1) + new Sub().way(2); }")))        # way(): a subclass acts differently
        cls = os.path.join(self.tmp, "classes")
        os.makedirs(cls)
        subprocess.run(["javac", "--release", "8", "-Xlint:-options", "-d", cls] + pointers.java_files(d), check=True, capture_output=True)
        self.assertEqual([(x["rule"], x["class"], x["member"], x["line"]) for x in pointers.find(CACHE, d, cls, None, self.tests, every=True)
                          if x["rule"] == "Forwarder"], [("Forwarder", "p.Loose", "step", 6)])

    def test_members_of_anonymous_and_overriding_classes(self):
        box = ORIGINAL["Box"].rstrip()[:-1] + ("    Runnable r() { return new Runnable() { int n; @Override public void run() { n++; } }; }\n"
                                               "    static class In implements Runnable { public void run() { } }\n"
                                               "    public Object o() { r(); return new In(); }\n}\n")
        self.assertEqual(self.found("nested", Box=box), [])

    def test_code_that_does_not_resolve_is_an_error(self):
        with self.assertRaises(hotspot.GateError):
            pointers.find(CACHE, self.tree("broken", {"A": "package p;\nclass A { Missing m; }\n"}))

    def test_partial_facts_name_the_files_they_do_not_understand(self):
        d = self.tree("partial", dict(ORIGINAL, A="package p;\nclass A extends Gone { Missing m; int n() { return 1; } }\n"))
        r = pointers.facts(CACHE, pointers.java_files(d), partial=True)
        self.assertEqual([os.path.basename(x) for x in r["unread"]], ["A.java"])
        self.assertIn("p.Box#width()", [m["name"] for m in r["members"]])

    def test_a_rule_may_be_switched_off(self):
        d = self.tree("off", dict(ORIGINAL, Loose=ORIGINAL["Loose"].replace("{ return", '{ String k = "the key"; return')))
        old = dict(pointers.STATUS)
        self.addCleanup(pointers.STATUS.update, old)
        pointers.STATUS["RepeatedText"] = "shown"
        self.assertEqual(len(pointers.find(CACHE, d, None, self.original, self.tests)), 1)
        pointers.STATUS["RepeatedText"] = "off"
        self.assertEqual(pointers.find(CACHE, d, None, self.original, self.tests), [])
        self.assertEqual(len(pointers.find(CACHE, d, None, self.original, self.tests, every=True)), 1)


if __name__ == "__main__":
    unittest.main()
