"""The design checks (DESIGN.md §18): the outside analyzers, the panel's rules, and both in a
run. The reviewers are a script here: what is tested is what follows from their answers."""
import contextlib
import io
import json
import os
import shutil
import subprocess
import sys
import tempfile
import unittest

from architect import analyzers, assemble, baseline, cli, hotspot, machine, plans, pointers, review, target, verify
from architect.state import Run
from tests.test_example import SCRIPTED, compared, demo, put_work, read, some_plans, write

CACHE = os.environ.get("ARCHITECT_CACHE") or os.path.join(tempfile.gettempdir(), "architect-test-cache")

# a reviewer: answers from $FAKE_REVIEW, and notes what it was given
FAKE = '''import json, os, sys
text = sys.stdin.read()
if "What will be asked of this library next?" in text:
    assert os.listdir(".") == ["original"]
    print(json.dumps({"changes": [{"change": f"read format {i}", "why": "asked for"} for i in range(6)]}))
    sys.exit()
if "Which of these designs should be built?" in text:
    ps = {f[0]: json.load(open("plans/" + f)) for f in sorted(os.listdir("plans"))}
    ids = [c["id"] for c in json.load(open("changes.json"))]
    best = sorted(ps, key=lambda x: (-len(ps[x]["classes"]), x))
    print(json.dumps({"order": best, "why": "it has the most classes", "plans": [{"plan": x, "strongest": "s", "weakest": "w", "touches":
          [{"change": i, "classes": sorted(ps[x]["classes"])[:1]} for i in ids]} for x in ps]}))
    sys.exit()
plan = json.load(open(os.environ["FAKE_REVIEW"]))
vote = "Votes on a design review" in text
with open(os.environ["FAKE_REVIEW"] + ".seen", "a") as f:
    f.write(json.dumps({"vote": vote, "files": sorted(os.listdir(".")), "prompt": text}) + "\\n")
code = next(os.path.join(d, f) for d, _, fs in sorted(os.walk("code")) for f in sorted(fs) if f.endswith(".java"))
if vote:
    print(json.dumps({"votes": [{"id": i["id"], "blocking": plan["blocking"], "forced": plan["forced"],
                                 "why": "looked"} for i in json.load(open("items.json"))]}))
else:
    s = {c: {"score": plan["score"], "evidence": code + ":1"} for c in
         ("cohesion", "coupling", "one_place", "encapsulation", "simplicity", "changeability")}
    print(json.dumps({"scores": s, "findings": [{"severity": "MUST", "where": code + ":1", "problem": p, "forced": False}
                                                for p in plan["must"]]}))
'''


def answer(score=5, must=(), findings=None):
    return {"scores": {c: {"score": score, "evidence": "p/A.java:1"} for c in review.CRITERIA},
            "findings": findings if findings is not None else
            [{"severity": "MUST", "where": "p/A.java:1", "problem": m, "forced": False} for m in must]}


class Panel(unittest.TestCase):
    """review.judge and the checks of answers."""

    def judge(self, scores, must=(), votes=(), exceptions=None):
        rs = [answer(s, must if i == 0 else ()) for i, s in enumerate(scores)]
        found = [{"key": k, "message": "m", "class": "p.A", "line": 1} for k in (exceptions or {})]
        its = review.items(rs, exceptions or {}, found)
        vs = [{i["id"]: {"blocking": b, "forced": f, "why": "w"} for i in its} for b, f in votes]
        return review.judge(rs, its, vs)

    def test_two_of_three_accept(self):
        self.assertTrue(self.judge([5, 4, 3])["accepted"])
        v = self.judge([5, 3, 3])
        self.assertFalse(v["accepted"])
        self.assertEqual(len(v["problems"]), len(review.CRITERIA))

    def test_a_blocking_finding_needs_two_votes_to_stand_or_to_be_forced(self):
        yes, no, forced = (True, False), (False, False), (True, True)
        self.assertFalse(self.judge([5, 5, 5], ["x"], [yes, yes, no])["accepted"])
        self.assertTrue(self.judge([5, 5, 5], ["x"], [yes, no, no])["accepted"])
        self.assertFalse(self.judge([5, 5, 5], ["x"], [forced, yes, yes])["accepted"])
        v = self.judge([5, 5, 5], ["x"], [forced, forced, yes])
        self.assertTrue(v["accepted"])
        self.assertEqual(v["excused"], ["M1"])

    def test_an_exception_needs_two_votes(self):
        ex = {"pmd:GodClass p.A: big": "the API is one class"}
        self.assertEqual(self.judge([5] * 3, (), [(True, True), (True, True), (True, False)], ex)["granted"], list(ex))
        self.assertEqual(self.judge([5] * 3, (), [(False, True), (False, False), (False, False)], ex)["refused"], list(ex))

    def test_answers_are_checked(self):
        code = {"p/A.java": 10}
        review.check_review(answer(4, ["bad"]), code)
        for a in ({}, answer(6), answer(True), dict(answer(), scores={}),
                  answer(findings=[{"severity": "MUST", "where": "p/A.java:11", "problem": "x", "forced": False}]),
                  answer(findings=[{"severity": "MUST", "where": "p/B.java:1", "problem": "x", "forced": False}])):
            with self.assertRaises(review.ReviewError):
                review.check_review(a, code)
        v = {"id": "M1", "blocking": True, "forced": False, "why": "w"}
        review.check_votes({"votes": [v]}, ["M1"])
        for votes in ([], [v, v], [dict(v, id="M2")], [dict(v, why=" ")]):
            with self.assertRaises(review.ReviewError):
                review.check_votes({"votes": votes}, ["M1"])

    def test_a_record_is_judged_again(self):
        rs = [answer(5), answer(5), answer(2)]
        rec = {"reviews": rs, "items": [], "votes": [], "exceptions": {}, "verdict": review.judge(rs, [], [])}
        self.assertEqual(review.problems_of(rec, "V1"), [])
        self.assertTrue(review.problems_of(dict(rec, reviews=[answer(5), answer(2), answer(2)]), "V1"))
        self.assertTrue(review.problems_of(dict(rec, reviews=rs[:2]), "V1"))
        self.assertTrue(review.problems_of(dict(rec, reviews=[answer(5, ["hidden"])] + rs[1:]), "V1"))   # never voted on


class Plans(unittest.TestCase):
    """plans.py: what may be compared, and what follows from the judges' orders (DESIGN.md §18.14)."""

    def test_the_choice_follows_from_the_orders(self):
        c = plans.choose(["a", "b", "c"], [["a", "b", "c"], ["a", "c", "b"], ["c", "b", "a"]])
        self.assertEqual((c["chosen"], c["wins"], c["unanimous"]), ("a", {"a": 2, "b": 0, "c": 1}, False))
        # a plan that is second for everybody beats one that is first for one judge only
        c = plans.choose(["a", "b", "c", "d"], [["a", "b", "c", "d"], ["c", "b", "d", "a"], ["d", "b", "a", "c"]])
        self.assertEqual(c["chosen"], "b")
        c = plans.choose(["a", "b", "c"], [["a", "b", "c"], ["b", "c", "a"], ["c", "a", "b"]])     # a circle: still the same plan every time
        self.assertEqual((c["chosen"], set(c["wins"].values())), ("a", {1}))

    def test_what_may_be_compared(self):
        ps = some_plans()
        self.assertEqual(plans.problems_of_set(ps), [])
        self.assertTrue(plans.problems_of_set({k: ps[k] for k in ("big", "mid")}))
        self.assertTrue(plans.problems_of_set(dict(ps, copy=dict(ps["big"], idea=ps["big"]["idea"] + " again"))))      # one design twice
        for bad in ({"idea": "short"}, {"classes": {}}, {"classes": {"p.A": " "}}, {"modules": {"m": {"classes": []}}}, {"score": 5}, {"keep_old": "p.A"}):
            self.assertTrue(plans.problems_of_set(dict(ps, mid=dict(ps["mid"], **bad))), bad)

    def test_every_judge_gets_another_order(self):
        got = [plans.letters(["x", "y", "z"], j) for j in range(3)]
        self.assertEqual([[g[a] for g in got] for a in "ABC"], [["x", "y", "z"], ["y", "z", "x"], ["z", "x", "y"]])

    def test_a_judges_answer_is_checked(self):
        by = {"A": "x", "B": "y"}
        p = [{"plan": l, "strongest": "s", "weakest": "w", "touches": [{"change": "X1", "classes": ["p.A"]}]} for l in "AB"]
        ok = {"plans": p, "order": ["B", "A"], "why": "w"}
        self.assertEqual(plans.check_judge(ok, by, ["X1"])["order"], ["y", "x"])
        for bad in ({"order": ["B"]}, {"order": ["B", "B"]}, {"plans": p[:1]}, {"why": ""}, {"plans": [p[0], dict(p[1], touches=[])]}):
            with self.assertRaises(review.ReviewError):
                plans.check_judge(dict(ok, **bad), by, ["X1"])

    def test_a_record_is_judged_again(self):
        ps = some_plans()
        rec, changes = compared(ps, [["big", "mid", "small"]] * 3)
        self.assertEqual(plans.problems_of(rec, changes, "C1"), [])
        self.assertTrue(plans.problems_of(dict(rec, choice=dict(rec["choice"], chosen="small")), changes, "C1"))
        self.assertTrue(plans.problems_of(dict(rec, judges=rec["judges"][:2]), changes, "C1"))
        self.assertTrue(plans.problems_of(rec, {"changes": []}, "C1"))                                     # other changes than those on file
        self.assertTrue(plans.problems_of(dict(rec, judges=rec["judges"][::-1]), changes, "C1"))           # not the letters each was due

    def test_the_owners_changes(self):
        self.assertEqual([c["id"] for c in plans.ask_changes("/nowhere", ["a", "b", "c"])["changes"]], ["X1", "X2", "X3"])
        for bad in (["a"], "abc", ["a", "b", " "]):
            with self.assertRaises(review.ReviewError):
                plans.ask_changes("/nowhere", bad)


class Analyzers(unittest.TestCase):
    def test_every_tool_reports(self):
        d = tempfile.mkdtemp(prefix="architect-analyzers-")
        self.addCleanup(shutil.rmtree, d, True)
        body = "".join(f"        if (a[{i}] > {i + 40}) {{ s += a[{i}] * {i + 3}; }}\n" for i in range(12))
        os.makedirs(os.path.join(d, "src", "p"))
        for c in "AB":
            write(os.path.join(d, "src", "p", f"{c}.java"),
                  f"package p;\n\npublic class {c} {{\n    public int[] data;\n    public String t;\n"
                  "    public boolean same(String o) {\n        return t == o;\n    }\n"
                  f"    public int sum(int[] a) {{\n        int s = 0;\n{body}        return s;\n    }}\n}}\n")
        cls = os.path.join(d, "classes")
        os.makedirs(cls)
        srcs = [os.path.join(d, "src", "p", f"{c}.java") for c in "AB"]
        subprocess.run(["javac", "--release", "8", "-Xlint:-options", "-g", "-d", cls] + srcs, check=True, capture_output=True)
        found = analyzers.analyze(CACHE, os.path.join(d, "src"), cls)
        rules = analyzers.rules(found)
        for r in ("pmd:CyclomaticComplexity", "cpd:DuplicatedCode", "spotbugs:ES_COMPARING_PARAMETER_STRING_WITH_EQ",
                  "checkstyle:MagicNumber"):
            self.assertIn(r, rules)
        self.assertFalse([r for r in rules if "Whitespace" in r or "LineLength" in r])        # layout is not design
        x = next(x for x in found if x["rule"] == "CyclomaticComplexity")
        self.assertEqual((x["class"], x["member"]), ("p.A", "sum"))
        # the key survives code moving down, and scaffolding is left out
        write(srcs[0], read(srcs[0]).replace("package p;", "package p;\n\n\n"))
        self.assertEqual({y["key"] for y in analyzers.analyze(CACHE, os.path.join(d, "src"), cls)}, {y["key"] for y in found})
        self.assertFalse([y for y in analyzers.without(found, {"p.B"}) if y["class"] == "p.B" or y["tool"] == "cpd"])
        # code a tool cannot read is an error, never "no findings"
        write(srcs[0], "package p; public class A { int }")
        with self.assertRaises(hotspot.GateError):
            analyzers.analyze(CACHE, os.path.join(d, "src"), cls)

    def test_no_rule_may_rise(self):
        def g(**n):
            fs = [analyzers.finding("pmd", r, "p.A", "", i, r) for r, k in n.items() for i in range(k)]
            return [target.analyzer_goal(fs, (), 0)]
        self.assertEqual(target.ratchet(g(X=3, Y=1), g(X=1, Y=1)), [])
        self.assertTrue(target.ratchet(g(X=3), g(X=1, Y=1)))              # fewer in all, but a new one
        self.assertTrue(target.ratchet(machine._began(g(X=3), {"analyzer_findings": 2}), g(X=3)))   # against a round's start
        fs = [analyzers.finding("pmd", "X", "p.A", "", 1, "m")]
        self.assertTrue(target.analyzer_goal(fs, {fs[0]["key"]}, 0)["met"])


class DesignInARun(unittest.TestCase):
    """The finished demo run under a target with the design checks."""

    def setUp(self):
        self.tmp = tempfile.mkdtemp(prefix="architect-design-")
        self.addCleanup(shutil.rmtree, self.tmp, True)
        _, out = demo(self.tmp)
        self.run_ = Run(out["final"]["dir"])
        self.plan = os.path.join(self.tmp, "plan.json")
        fake = os.path.join(self.tmp, "fake.py")
        write(fake, FAKE)
        old = {k: os.environ.get(k) for k in ("ARCHITECT_REVIEWER", "FAKE_REVIEW")}
        self.addCleanup(lambda: [os.environ.pop(k, None) if v is None else os.environ.__setitem__(k, v) for k, v in old.items()])
        os.environ["ARCHITECT_REVIEWER"] = f"{sys.executable} {fake}"
        os.environ["FAKE_REVIEW"] = self.plan

    def test_the_panel_gets_the_suite_the_tree_must_pass(self):
        d = {k: os.path.join(self.tmp, k) for k in ("new", "old", "suite")}
        for k, v in d.items():
            os.makedirs(os.path.join(v, "p"))
            write(os.path.join(v, "p", "ATest.java" if k == "suite" else "A.java"), "package p;\nclass A { }\n")
        self.answers(must=["a helper only a test calls"])
        r = review.hold(d["new"], d["old"], [], {}, tests=d["suite"], excused={"p.BTest": "why"})
        self.assertEqual((r["suite"], r["verdict"]["accepted"], r["verdict"]["excused"]), (True, True, ["M1", "M2", "M3"]))
        self.assertEqual(review.hold(d["new"], d["old"], [], {})["suite"], False)
        seen = [json.loads(l) for l in read(self.plan + ".seen").splitlines()]
        for s, (vote, suite) in zip(seen, [(False, True)] * 3 + [(True, True)] * 3 + [(False, False)] * 3 + [(True, False)] * 3):
            self.assertEqual(s["vote"], vote)
            self.assertEqual("original-tests" in s["files"], vote and suite)
            self.assertEqual("tests" in s["files"], suite and not vote)
            self.assertEqual("p.BTest" in s["prompt"], suite)
            self.assertFalse(not vote and "original" in s["prompt"])         # round 1 does not know of one

    def adopt(self, t):
        """The run's first target, after a comparison of plans that chose its keep_old."""
        run = self.run_
        machine.ask_changes(run)
        paths = []
        for n, p in some_plans(keep_old=t["keep_old"]).items():
            paths.append(os.path.join(self.tmp, n + ".json"))
            write(paths[-1], json.dumps(p))
        machine.compare_plans(run, paths)
        return machine.adopt_target(run, t)

    def test_a_design_is_chosen_among_several_before_the_first_target(self):
        """DESIGN.md §18.14."""
        run = self.run_
        refused = lambda why, f, *a: self.assertIn(why, self.refusal(f, *a))
        refused("no design is chosen yet", machine.adopt_target, {})
        ps = some_plans(keep_old=["org.*"], modules={"all": {"classes": ["*"]}})
        files = {}
        for n, p in ps.items():
            files[n] = os.path.join(self.tmp, n + ".json")
            write(files[n], json.dumps(p))
        refused("likely changes on file first", machine.compare_plans, list(files.values()))
        self.assertEqual(cli.main(["--run", run.dir, "plans"]), 0)
        refused("changes are fixed before", machine.ask_changes)
        refused("compare 3 to 5", machine.compare_plans, [files["big"], files["mid"]])
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            self.assertEqual(cli.main(["--run", run.dir, "plans"] + list(files.values())), 0)
        self.assertIn("chosen: big (all 3 judges put it first)", out.getvalue())
        refused("chose among other plans", machine.compare_plans, list(files.values()))        # the same plans get no second answer
        refused("not those of plan big", machine.adopt_target, {"keep_old": []})                # built whole, not merged
        files["more"] = os.path.join(self.tmp, "more.json")
        write(files["more"], json.dumps(dict(ps["big"], classes={f"q.C{i}": "one job" for i in range(4)}, keep_old=["org.apache.*"])))
        machine.compare_plans(run, list(files.values()))                                        # one more plan, all the others still in
        self.assertEqual(plans.chosen(run)[0], "more")
        machine.adopt_target(run, {})                                                           # filled in from the plan
        t = json.loads(read(run.p("targets", "T1.json")))
        self.assertEqual((t["rules"], t["keep_old"], t["modules"]), (target.RULES, ["org.apache.*"], {"all": {"classes": ["*"]}}))
        refused("a target is adopted", machine.compare_plans, list(files.values()))
        shown = machine.audit(run)["plan"]
        self.assertEqual((shown["plan"], shown["classes"], len(shown["missing"])), ("more", 4, 4))     # shown, held to nothing
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], (v["problems"], v["notes"]))
        rec = json.loads(read(run.p("plans", "C2.json")))
        rec["choice"]["chosen"] = "small"
        write(run.p("plans", "C2.json"), json.dumps(rec))
        self.assertTrue([p for p in verify.verify(run)["problems"] if "C2.json" in p])

    def refusal(self, f, *a):
        try:
            f(self.run_, *a)
        except machine.Rejected as e:
            return f"{e}"
        return "not refused"

    def answers(self, **k):
        write(self.plan, json.dumps(dict({"score": 5, "must": [], "blocking": True, "forced": True}, **k)))

    def test_the_original_is_the_measure(self):
        """DESIGN.md §18.12: what a rule finds in the original needs nothing; what it finds beyond that is due."""
        run = self.run_
        self.addCleanup(setattr, baseline, "SHARE", baseline.SHARE)
        baseline.SHARE = 1                        # as if the owner let all of the original's findings stay (§18.13)
        ins = machine.inputs(run)
        src = ins["sources"]
        every = sorted(os.path.relpath(os.path.join(d, f), src)[:-5].replace(os.sep, ".") for d, _, fs in os.walk(src) for f in fs if f.endswith(".java"))
        self.adopt({"keep_old": every})

        def goal(name="analyzer_findings"):
            return next(g for g in machine.audit(run)["goals"] if g["goal"] == name)

        def beyond(g):
            return {r: now - was for r, (now, was) in g["over_rules"].items()}
        new = goal()                                                          # only the demo's own classes are judged: all of it is new
        self.assertEqual((new["as_in_original"], new["met"], sum(beyond(new).values())), (0, False, new["over"]))
        # judge one class of the original too
        t = target.adopted(run)[0]
        per = {}
        for x in baseline.of(run.cache, src, ins["classes"]):
            per[x["class"]] = per.get(x["class"], 0) + 1
        tree = machine.clean_tree(run, ins, run.tree(), t)[0]
        cls = min((c for c in assemble.kept(tree, t) if c in per and "StringUtils" not in c), key=lambda c: (per[c], c))
        machine.adopt_target(run, {"keep_old": [c for c in every if c != cls]})
        both = goal()
        self.assertEqual((both["as_in_original"], beyond(both), both["value"]), (per[cls], beyond(new), new["value"] + per[cls]))
        share = goal("analyzer_share")
        self.assertEqual((share["value"], share["budget"], share["met"]), (per[cls], per[cls], True))
        # the panel is asked about what is over, and about nothing else
        real = machine._measured_goals
        machine._measured_goals = lambda *x: [dict(g, met=True, over=0) for g in real(*x)]
        self.addCleanup(setattr, machine, "_measured_goals", real)
        self.answers()
        found, due, base = machine.review_list(run)
        self.assertEqual((due, base["as_in_original"], [x for x in found if x["class"] == cls]), (both["over"], per[cls], []))
        t = target.adopted(run)[0]
        old = next(x["key"] for x in machine._findings(run, ins, run.tree(), t)[1] if x["class"] == cls)
        ex = {x["key"]: "the frozen API forces it" for x in found}
        for asked, why in ((dict(ex, **{old: "the original has it"}), "needs no exception"), ({}, "more than in the original")):
            with self.assertRaises(machine.Rejected) as e:
                machine.hold_review(run, asked)
            self.assertIn(why, str(e.exception))
        lst = os.path.join(self.tmp, "exceptions.json")
        self.assertEqual(cli.main(["--run", run.dir, "review", "--list", lst]), 0)
        self.assertEqual(sorted(json.loads(read(lst))), sorted(ex))
        self.assertTrue(machine.hold_review(run, ex)["accepted"])
        self.assertEqual(machine.decide(run)["action"], "done")                # with the original's findings still there
        # a tree's report says how much is within the original, and the report of an older edition keeps its form
        tree = machine.clean_tree(run, ins, run.tree(), t)[0]
        now, before = (assemble._design(run, tree, os.path.join(tree, "classes"), x) for x in (t, dict(t, rules=3)))
        self.assertEqual((now["within_original"], now["problems"]), (per[cls], []))
        self.assertEqual(sorted(before), ["accepted", "accepts", "excepted", "exceptions", "findings", "problems", "rules"])
        self.assertEqual(sorted(set(now) - set(before)), ["allowed", "left_of_original", "original", "share", "within_original"])
        self.assertEqual(sorted(set(assemble._design(run, tree, os.path.join(tree, "classes"), dict(t, analyzer_share=None))) - set(before)),
                         ["within_original"])                                  # the fourth edition's report keeps its form too
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], (v["problems"], v["notes"]))

    def test_much_better_than_the_original(self):
        """DESIGN.md §18.13: of the findings the original has a share at most is left, and no agent and no panel sets that share."""
        run = self.run_
        ins = machine.inputs(run)
        src = ins["sources"]
        every = sorted(os.path.relpath(os.path.join(d, f), src)[:-5].replace(os.sep, ".") for d, _, fs in os.walk(src) for f in fs if f.endswith(".java"))
        self.adopt({"keep_old": every})
        t1 = json.loads(read(run.p("targets", "T1.json")))
        self.assertEqual((t1["rules"], t1["analyzer_share"]), (target.RULES, baseline.SHARE))      # stated by architect, not by the agent

        def goal():
            return next(g for g in machine.audit(run)["goals"] if g["goal"] == "analyzer_share")
        self.assertEqual((goal()["value"], goal()["budget"], goal()["met"]), (0, 0, True))       # nothing of the original is judged yet
        # judge the class of the original the analyzers find the most in: the tree has it unchanged
        t = target.adopted(run)[0]
        per = {}
        for x in baseline.of(run.cache, src, ins["classes"]):
            per[x["class"]] = per.get(x["class"], 0) + 1
        tree = machine.clean_tree(run, ins, run.tree(), t)[0]
        cls = max((c for c in assemble.kept(tree, t) if c in per and "StringUtils" not in c), key=lambda c: (per[c], c))
        self.assertGreater(per[cls], 4)
        rest = [c for c in every if c != cls]
        for looser in (0.5, 1):                                               # how much better is the owner's number
            with self.assertRaises(machine.Rejected) as e:
                machine.adopt_target(run, {"keep_old": rest, "analyzer_share": looser})
            self.assertIn("owner", str(e.exception))
        machine.adopt_target(run, {"keep_old": rest})
        g = goal()
        cap = -(-per[cls] // 4)
        self.assertEqual((g["value"], g["budget"], g["original"], g["share"], g["met"], g["over"]), (per[cls], cap, per[cls], 0.25, False, per[cls] - cap))
        with self.assertRaises(machine.Rejected) as e:                        # run.json is part of what the roots were approved with
            run.config["analyzer_share"] = 1
            machine.adopt_target(run, {"keep_old": rest})
        self.assertIn("run.json changed after approval", str(e.exception))
        del run.config["analyzer_share"]
        self.addCleanup(setattr, baseline, "SHARE", baseline.SHARE)
        baseline.SHARE = 1                                                    # a later, larger default loosens no run that has a target
        with self.assertRaises(machine.Rejected) as e:
            machine.adopt_target(run, {"keep_old": rest, "analyzer_share": 0.5})
        self.assertIn("looser", str(e.exception))
        machine.adopt_target(run, {"keep_old": rest})
        self.assertEqual(goal()["budget"], cap)
        machine.adopt_target(run, {"keep_old": rest, "analyzer_share": 0.1})  # a target may ask for more
        self.assertEqual((goal()["budget"], goal()["share"]), (-(-per[cls] // 10), 0.1))
        # no panel sits while more of the original's findings are left than may be, and no exception lowers the count
        real = machine._measured_goals
        machine._measured_goals = lambda *x: [dict(g, met=True, over=0) for g in real(*x)]
        self.addCleanup(setattr, machine, "_measured_goals", real)
        a = machine.decide(run)
        self.assertEqual((a["action"], [g["goal"] for g in a["unmet"]]), ("improve", ["analyzer_findings", "analyzer_share"]))
        self.assertEqual(next(g for g in a["unmet"] if g["goal"] == "analyzer_share")["original"], per[cls])
        self.answers()
        with self.assertRaises(machine.Rejected) as e:
            machine.hold_review(run, {})
        self.assertEqual(e.exception.gate, "state")
        self.assertIn("analyzer_share", str(e.exception))
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            cli.main(["--run", run.dir, "audit"])
        self.assertIn(f"analyzer_share: {per[cls]} of the {per[cls]} finding(s)", out.getvalue())
        self.assertIn("No exception of the panel lowers this count", out.getvalue())
        t = target.adopted(run)[0]
        tree = machine.clean_tree(run, ins, run.tree(), t)[0]
        ds = assemble._design(run, tree, os.path.join(tree, "classes"), t)
        self.assertEqual((ds["original"], ds["left_of_original"], ds["allowed"], ds["share"]), (per[cls], per[cls], -(-per[cls] // 10), 0.1))
        self.assertTrue(any("more than the" in p for p in ds["problems"]), ds["problems"])
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], (v["problems"], v["notes"]))

    def test_done_waits_for_analyzers_and_panel(self):
        run = self.run_
        with self.assertRaises(machine.Rejected) as e:                       # an agent may not opt out
            machine.adopt_target(run, {"design_check": False})
        self.assertIn("design_check", str(e.exception))
        self.assertNotIn("analyzer_findings", [g["goal"] for g in machine.audit(run)["goals"]])     # no target yet
        # the demo adds classes beside the library's own, which it keeps: only its own are judged
        src = machine.inputs(run)["sources"]
        self.adopt({"keep_old": sorted(os.path.relpath(os.path.join(d, f), src)[:-5].replace(os.sep, ".")
                                                      for d, _, fs in os.walk(src) for f in fs if f.endswith(".java"))})
        t1 = json.loads(read(run.p("targets", "T1.json")))
        self.assertEqual((t1["design_check"], t1["rules"]), (True, target.RULES))
        machine.adopt_target(run, dict(t1, rules=1))                         # an agent may not pick older rules
        self.assertEqual(json.loads(read(run.p("targets", "T2.json")))["rules"], target.RULES)
        a = machine.decide(run)
        names = [g["goal"] for g in a["unmet"]]
        self.assertIn("analyzer_findings", names)
        self.answers()
        if names != ["analyzer_findings"]:
            with self.assertRaises(machine.Rejected) as e:               # the panel sits last
                machine.hold_review(run)
            self.assertEqual(e.exception.gate, "state")
        # the rest of the test is about the panel: let the other goals count as met
        real = machine._measured_goals
        machine._measured_goals = lambda *x: [dict(g, met=True, over=0) for g in real(*x)]
        self.addCleanup(setattr, machine, "_measured_goals", real)
        a = machine.decide(run)
        self.assertEqual((a["action"], [g["goal"] for g in a["unmet"]]), ("improve", ["analyzer_findings"]))
        self.assertIn("architect review", a["how"])
        with self.assertRaises(machine.Rejected) as e:                       # findings neither fixed nor excepted
            machine.hold_review(run)
        self.assertIn("not fixed", str(e.exception))
        lst = os.path.join(self.tmp, "exceptions.json")
        self.assertEqual(cli.main(["--run", run.dir, "review", "--list", lst]), 0)
        ex = json.loads(read(lst))
        self.assertTrue(all("lang3.Matcher" in k or "lang3.Replacer" in k for k in ex), ex)
        with self.assertRaises(machine.Rejected):                          # a reason may not be empty
            machine.hold_review(run, ex)
        ex = {k: "the frozen API forces it" for k in ex}
        # rejected: a blocking finding stands
        self.answers(must=["two rules in one class"], forced=False)
        r = machine.hold_review(run, ex)
        self.assertFalse(r["accepted"])
        self.assertEqual(sorted(r["refused"]), sorted(ex))
        a = machine.decide(run)
        self.assertEqual((a["action"], [g["goal"] for g in a["unmet"]]), ("improve", ["analyzer_findings", "design_panel"]))
        self.assertIn("reviews/V1.json", a["how"])
        seen = [json.loads(l) for l in read(self.plan + ".seen").splitlines()]
        self.assertEqual([s["files"] for s in seen], [["code"]] * 3 + [["code", "items.json", "original"]] * 3)
        self.assertTrue(all("lang3/StringUtils.java" in s["prompt"] for s in seen if not s["vote"]))      # out of scope
        self.assertFalse([s for s in seen if not s["vote"] and "the frozen API forces it" in s["prompt"]])
        self.answers()
        with self.assertRaises(machine.Rejected) as e:                       # no second opinion on the same code
            machine.hold_review(run, ex)
        self.assertIn("already", str(e.exception))
        # a round toward the panel's goal; new code leaves the verdict behind
        leaf = next(n for n, v in sorted(run.tree()["nodes"].items()) if v["status"] == "leaf")
        self.assertEqual(leaf, "N1")
        machine.reopen(run, leaf, "design_panel")
        new = os.path.join(self.tmp, "N1-new")
        shutil.copytree(os.path.join(SCRIPTED, "N1-implement"), new)
        java = os.path.join(new, "CsMatcher.java")
        good = read(java)
        # code with a new finding may be a step on the way (edition 3, §18.9), but no panel sits before it is fixed or argued
        write(java, good.rstrip()[:-1] + "    static int loose;\n}\n")
        put_work(run, leaf, new)
        plain = machine.check(run, leaf, run.p("nodes", leaf, "work"))        # what a replay runs: gates only
        self.assertNotIn("feedback", plain)
        status = dict(pointers.STATUS)
        self.addCleanup(pointers.STATUS.update, status)
        pointers.STATUS["UnusedMember"] = "shown"                             # whatever its standing is today
        r = machine.submit(run, leaf, "implement")
        self.assertEqual(r["result"], "leaf")
        fb = r["feedback"]                                                    # beside the gates, and it names the place
        self.assertIn("lang3.CsMatcher", " ".join(x["key"] for x in fb["analyzers"]["new"]))
        self.assertIn(("UnusedMember", "loose"), [(x["rule"], x["member"]) for x in fb["pointers"]["new"]])
        self.assertIn("loose", " ".join(x["key"] for x in machine.audit(run)["pointers"]))
        pointers.STATUS.update(status)
        left = next(g for g in machine.decide(run)["unmet"] if g["goal"] == "analyzer_findings")
        self.assertGreater(left["value"], len(ex))
        with self.assertRaises(machine.Rejected) as e:
            machine.hold_review(run, ex)
        self.assertIn("not fixed", str(e.exception))
        machine.reopen(run, leaf, "analyzer_findings")
        write(java, good.replace("{", "{ // same code, one more comment", 1))
        put_work(run, leaf, new)
        real_find = pointers.find                                             # feedback that fails refuses nothing
        pointers.find = lambda *a, **k: (_ for _ in ()).throw(hotspot.GateError("no compiler here"))
        self.addCleanup(setattr, pointers, "find", real_find)
        r = machine.submit(run, leaf, "implement")
        pointers.find = real_find
        self.assertEqual((r["result"], r["feedback"]["unavailable"]), ("leaf", "no compiler here"))
        self.assertEqual([g["goal"] for g in machine.decide(run)["unmet"]], ["analyzer_findings"])
        r = machine.hold_review(run, ex)
        self.assertTrue(r["accepted"], r)
        self.assertEqual(machine.decide(run)["action"], "done")
        v = verify.verify(run, full=True)
        self.assertTrue(v["ok"], (v["problems"], v["notes"]))
        # a verdict is never written by hand
        p = run.p("reviews", "V2.json")
        rec = json.loads(read(p))
        rec["reviews"][0]["scores"]["cohesion"]["score"] = 1
        write(p, json.dumps(rec))
        self.assertTrue(any("reviews/V2.json" in x for x in verify.verify(run)["problems"]))
        shutil.copy(p, run.p("reviews", "V3.json"))
        self.assertTrue(any("V3.json: not logged" in x for x in verify.verify(run)["problems"]))


if __name__ == "__main__":
    unittest.main()
