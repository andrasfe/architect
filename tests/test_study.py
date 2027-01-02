"""The statistics of validation/study1 and measurements/change-cost on made-up data whose answer is known."""
import contextlib
import io
import json
import os
import random
import re
import shutil
import sys
import tempfile
import unittest

for _d in (("validation", "study1"), ("measurements", "change-cost"), ("measurements", "change-cost-2"), ("validation", "study2"), ("validation", "study2b"), ("validation", "study2c"), ("validation", "study2d"), ("validation", "study2e"), ("validation", "study2f"), ("validation", "study3"), ("validation", "study3b")):
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), *_d))
import change_cost  # noqa: E402
import change_cost2  # noqa: E402
import study  # noqa: E402
import study2  # noqa: E402
import study2b  # noqa: E402
import study2c  # noqa: E402
import study2d  # noqa: E402
import study2e  # noqa: E402
import study2f  # noqa: E402
import trial  # noqa: E402
import after  # noqa: E402
import neutral  # noqa: E402


def library(rnd, hit_rate, control_rate, hits=12, controls=60):
    return [[True, "s", rnd.random() < hit_rate] for _ in range(hits)] + [[False, "s", rnd.random() < control_rate] for _ in range(controls)]


def records(effect, n=30, seed=1):
    rnd = random.Random(seed)
    out = []
    for i in range(n):
        base = rnd.uniform(0.1, 0.5)
        out.append({"library": f"l{i}", "versions": ["1", "2"], "items": {
            **{h: library(rnd, base + effect, base) for h in study.HYPOTHESES}, study.POSITIVE: library(rnd, base + 0.4, base), study.EXPLORATORY: []}})
    return out


class Statistics(unittest.TestCase):
    def setUp(self):
        for k, v in (("DRAWS", 500), ("DRAW_FLIPS", 99), ("FLIPS", 2000), ("BOOTS", 500)):
            self.addCleanup(setattr, study, k, getattr(study, k))
            setattr(study, k, v)

    def test_a_real_effect_is_found_and_none_is_not(self):
        r = study.analyse(records(0.35))
        self.assertEqual(set(r["decision"].values()), {"supported"})
        t = r["tests"]["UnusedMember"]
        self.assertTrue(t["interval"][0] < 35 < t["interval"][1], t)
        r = study.analyse(records(0.0))
        self.assertEqual(set(r["decision"].values()), {"not supported"})
        r = study.analyse(records(-0.09))                    # the wrong way round is no support either
        self.assertEqual(set(r["decision"].values()), {"not supported"})

    def test_without_the_controls_nothing_is_decided(self):
        rs = records(0.35)
        for x in rs:
            x["items"][study.POSITIVE] = x["items"][study.POSITIVE][-60:]          # no dead code to compare
        self.assertEqual(set(study.analyse(rs)["decision"].values()), {"undecided"})
        self.assertEqual(study.analyse(records(0.0, n=10))["decision"]["Forwarder"], "undecided")      # too few libraries

    def test_strata_keep_unlike_things_apart(self):
        # hits are mostly fields, and fields are removed more often whether hit or not: no difference
        rows = [[True, "field", i < 8] for i in range(10)] + [[False, "field", i < 40] for i in range(50)] + \
               [[True, "method", False]] + [[False, "method", False]] * 50 + [[True, "alone", True]]
        seen, expected, n = study.difference(rows)
        self.assertEqual((round(seen, 6), n), (round(expected, 6), 11))
        self.assertIsNone(study.difference([[True, "s", True], [False, "t", False]]))

    def test_the_library_is_the_unit(self):
        rnd = random.Random(3)
        self.assertAlmostEqual(study.cluster_test([1, 1, 1, 1], rnd), 1 / 16)            # every sign pattern
        self.assertEqual(study.cluster_test([], rnd), 1.0)
        self.assertEqual(study.cluster_test([20.0], rnd), 0.5)                           # one library, however many hits, shows nothing
        self.assertEqual(study.score((1.0, 0.5, 400)), 0.5 * study.CAP)
        self.assertGreater(study.cluster_test([-1.0] * 20, rnd), 0.99)

    def test_versions_are_chosen_by_rule(self):
        vs = ["1.10", "1.2", "1.9", "2.0-beta", "20040616", "1.1", "1.0", "2.0"]
        self.assertEqual(study.ordered(vs), ["1.0", "1.1", "1.2", "1.9", "1.10", "2.0"])
        self.assertEqual(study.pair(vs, lambda v: v != "2.0"), ("1.2", "1.10"))
        with self.assertRaises(study.LeftOut):
            study.pair(vs, lambda v: v == "1.9")


class ChangeCost(unittest.TestCase):
    """measurements/change-cost: the material holds without any agent, and the table follows from the results."""

    @staticmethod
    def results(**ratio):
        rnd, out = random.Random(5), []
        for v in change_cost.VERSIONS:
            for i, t in enumerate(change_cost.TASKS):
                for r in range(3):
                    cost = (0.2 + 0.1 * i) * ratio.get(v, 1) * rnd.uniform(0.95, 1.05)
                    out.append({"version": v, "task": t, "rep": r, "solved": True, "cost": cost, "output_tokens": 1000 * cost, "turns": 5,
                                "minutes": 1, "main_files": 1, "main_lines": 10})
        return out

    def analyse(self, rows):
        with tempfile.NamedTemporaryFile("w", suffix=".jsonl") as f:
            f.write("".join(json.dumps(r) + "\n" for r in rows))
            f.flush()
            return change_cost.analyse(f.name)

    def test_what_follows_is_what_the_protocol_says(self):
        a = self.analyse(self.results(scrambled=1.6, architect=0.7))
        c = a["compared"]["architect / original"]["cost"]
        self.assertAlmostEqual(c["ratio"], 0.7, delta=0.05)
        self.assertEqual((c["tasks"], c["p"]), (7, round(2 / 2 ** 7, 4)))
        self.assertIn("costs less in the re-design", a["decision"])
        self.assertIn("costs more in the re-design", self.analyse(self.results(scrambled=1.6, architect=1.5))["decision"])
        # a control the measure does not see leaves nothing to say, however good the re-design looks
        self.assertIn("nothing follows", self.analyse(self.results(scrambled=0.6, architect=0.7))["decision"])
        self.assertEqual(self.analyse(self.results(scrambled=1.6)[:-3])["decision"], "incomplete")

    def test_the_published_result_follows_from_its_data(self):
        with open(os.path.join(change_cost.HERE, "results.json"), encoding="utf-8") as f:
            self.assertEqual(change_cost.analyse(os.path.join(change_cost.HERE, "results.jsonl")), json.load(f))

    def test_the_material_holds(self):
        d = tempfile.mkdtemp(prefix="architect-change-cost-")
        self.addCleanup(shutil.rmtree, d, True)
        with contextlib.redirect_stdout(io.StringIO()) as out:
            change_cost.prepare(d)
            ok = change_cost.check(d)
        self.assertTrue(ok, out.getvalue())


class ChangeCost2(unittest.TestCase):
    """measurements/change-cost-2: the cost until a change is complete."""

    @staticmethod
    def results(control=1.5, architect=None, missed=0):
        rnd, out = random.Random(7), []
        for stage, vs in change_cost2.STAGES.items():
            for v in vs if stage == 1 or architect else ():
                for i, (t, x) in enumerate(change_cost2.TASKS.items()):
                    for r in range(change_cost2.REPS):
                        cost = (0.4 + 0.1 * i) * {"original": 1, "copied": control, "architect": architect}[v] * rnd.uniform(0.9, 1.1)
                        m = missed if v == "copied" else 0
                        out.append({"stage": stage, "version": v, "task": t, "rep": r, "complete": True, "agents": 1 + bool(m), "cost": cost, "first_cost": cost, "turns": 5, "minutes": 1,
                                    "places": len(x["places"]), "missed_first": m, "main_files": 1, "main_lines": 10})
        return out

    def analyse(self, rows):
        with tempfile.NamedTemporaryFile("w", suffix=".jsonl") as f:
            f.write("".join(json.dumps(r) + "\n" for r in rows))
            f.flush()
            return change_cost2.analyse(f.name)

    def test_what_follows_is_what_the_protocol_says(self):
        a = self.analyse(self.results(1.5, 0.7, missed=1))
        self.assertIn("costs less in the re-design", a["decision"])
        c = a["stages"]["2"]["cost"]
        self.assertAlmostEqual(c["ratio"], 0.7, delta=0.06)
        self.assertEqual((c["tasks"], c["p"]), (8, round(2 / 2 ** 8, 4)))
        self.assertGreater(a["stages"]["1"]["missed"]["difference"], 0)
        self.assertEqual(a["stages"]["2"]["missed"]["difference"], 0)
        self.assertIn("costs more in the re-design", self.analyse(self.results(1.5, 1.4))["decision"])
        self.assertIn("no difference shown", self.analyse(self.results(1.5, 1))["decision"])
        self.assertIn("not measured yet", self.analyse(self.results(1.5))["decision"])
        # places missed in the control do not rescue a cost that does not show it, and no re-design is judged then
        for rows in (self.results(0.7, missed=2), self.results(1.0, 0.7)):
            a = self.analyse(rows)
            self.assertFalse(a["control_seen"])
            self.assertIn("nothing follows", a["decision"])
        a = self.analyse(self.results(1.5)[:-1])
        self.assertEqual((a["decision"], a["control_seen"]), ("incomplete", False))

    def test_the_published_result_follows_from_its_data(self):
        with open(os.path.join(change_cost2.HERE, "results.json"), encoding="utf-8") as f:
            self.assertEqual(change_cost2.analyse(os.path.join(change_cost2.HERE, "results.jsonl")), json.load(f))

    def test_every_place_has_its_test(self):
        for t, x in change_cost2.TASKS.items():
            with open(os.path.join(change_cost2.SET, x["test"] + ".java"), encoding="utf-8") as f:
                names = re.findall(r"@Test\b[^{}]*?public void (\w+)", f.read())
            self.assertEqual(sorted(names), sorted(p["name"] for p in x["places"]), t)
            self.assertGreaterEqual(len(names), 4)

    def test_the_material_holds(self):
        d = tempfile.mkdtemp(prefix="architect-change-cost-")
        self.addCleanup(shutil.rmtree, d, True)
        with contextlib.redirect_stdout(io.StringIO()) as out:
            change_cost2.prepare(d)
            ok = change_cost2.check(d)
        self.assertTrue(ok, out.getvalue())


class Study2(unittest.TestCase):
    """The calibration of the judge on made-up judges whose worth is known."""

    def made_up(self, right):
        cases = study2.load(os.path.join(study2.HERE, "cases.json"))["cases"]
        rnd = random.Random(7)
        return cases, [{"id": c["id"], "good_first": o, "right": right(c, o, rnd), "knows_later": False} for c in cases for o in (True, False)]

    def test_who_passes_and_who_does_not(self):
        fair = study2.analyse(*self.made_up(lambda c, o, r: r.random() < (0.5 if c["part"] == "neutral" else 0.95)))
        self.assertTrue(fair["calibrated"], fair["bars"])
        coin = study2.analyse(*self.made_up(lambda c, o, r: r.random() < 0.5))
        self.assertFalse(coin["bars"]["experts"] or coin["bars"]["maintainers"] or coin["bars"]["planted defects"])
        first = study2.analyse(*self.made_up(lambda c, o, r: o))
        self.assertEqual((first["undecided"], first["first_named"], first["calibrated"]), (1.0, 1.0, False))
        taste = study2.analyse(*self.made_up(lambda c, o, r: c.get("stratum") != "merge"))
        self.assertFalse(taste["bars"]["no taste for more or fewer files"])
        cases, all_right = self.made_up(lambda c, o, r: True)
        self.assertFalse(study2.analyse(cases, all_right[1:])["bars"]["complete"])

    def test_the_analyzers_are_scored_by_library(self):
        cases = [{"id": f"M{i}", "part": "maintainers", "group": f"l{i % 30}", "stratum": "split"} for i in range(60)]
        v = {c["id"]: {"better": {"good": 1, "bad": 2, "same": 3}, "worse": {"good": 2, "bad": 1, "same": 3}} for c in cases}
        r = study2.analyzers_agree(cases, v)
        self.assertEqual([r[m]["agrees with people"] for m in ("good", "bad", "same")], [True, False, False])

    def test_what_dates_a_version_is_taken_out(self):
        t = study2.plain("/* Copyright 2004, a licence */\n/**\n * Does it.\n * @since 1.2\n * @version $Revision: 155 $\n */\nclass A {\n  int b;\n}\n")
        self.assertNotRegex(t, r"2004|1\.2|155")
        self.assertIn("Does it.", t)
        self.assertIn("  int b;", t)

    def test_the_record_follows_from_the_answers(self):
        if os.path.exists(os.path.join(study2.HERE, "results.json")):
            cases = study2.load(os.path.join(study2.HERE, "cases.json"))["cases"]
            with open(os.path.join(study2.HERE, "judgments.jsonl"), encoding="utf-8") as f:
                r = study2.analyse(cases, [json.loads(x) for x in f])
            r["analyzers"] = study2.analyzers_agree(cases, study2.load(os.path.join(study2.HERE, "measures.json"))["values"])
            self.assertEqual(json.loads(json.dumps(r)), study2.load(os.path.join(study2.HERE, "results.json")))


class Study2b(unittest.TestCase):
    """The second try: the same judge, on libraries it does not remember."""

    def made_up(self, right, n=50):
        cases = [{"id": f"{s[0]}{i}", "part": "maintainers", "stratum": s, "group": f"{s}{i}"} for s in ("split", "merge") for i in range(n)]
        cases += [{"id": f"N{i}", "part": "neutral", "group": f"n{i}"} for i in range(18)]
        rnd = random.Random(11)
        return study2b.analyse(cases, [{"id": c["id"], "good_first": o, "right": right(c, o, rnd)} for c in cases for o in (True, False)])

    def test_who_passes_and_who_does_not(self):
        def good(c, o, r):
            return o if c["part"] == "neutral" else r.random() < 0.9
        self.assertTrue(self.made_up(good)["calibrated"])
        self.assertFalse(self.made_up(good, n=20)["bars"]["enough libraries"])
        splitter = self.made_up(lambda c, o, r: o if c["part"] == "neutral" else c["stratum"] == "split")
        self.assertEqual((splitter["bars"]["split"], splitter["bars"]["merge"], splitter["calibrated"]), (True, False, False))
        self.assertFalse(self.made_up(lambda c, o, r: o)["bars"]["order"])
        self.assertFalse(self.made_up(lambda c, o, r: True)["bars"]["neutral edits"])

    def test_the_neutral_edits_keep_all_but_the_layout_or_the_package(self):
        for kind in ("indent", "package"):
            a, b = study2b.neutral({"group": "json_b3", "kind": kind})
            self.assertEqual(len(a), len(b))
            self.assertNotEqual(a, b)
            if kind == "indent":
                self.assertEqual([t.split() for _, t in sorted(a.items())], [t.split() for _, t in sorted(b.items())])

    def test_the_record_follows_from_the_answers(self):
        if os.path.exists(study2b.p("results.json")):
            r = study2b.analyse(study2b.load(study2b.p("cases.json"))["cases"], study2b.lines("judgments.jsonl"))
            self.assertEqual(json.loads(json.dumps(r)), study2b.load(study2b.p("results.json")))


class Study2c(unittest.TestCase):
    """Three measures of the analyzers against maintainers, on libraries they were never run on."""

    def made_up(self, lower, n=40):
        cases = [{"id": f"{s[0]}{i}", "part": "confirm", "stratum": s, "group": f"l{i}", "subject": "refactoring"} for s in ("split", "merge") for i in range(n)]
        rnd = random.Random(5)
        def side(c, better): return {m: (1 if lower(m, c, rnd) == better else 2) for m in ("good", "files", "coin")} | {"same": 3}
        return study2c.analyse(cases, [{"id": c["id"], "better": side(c, True), "worse": side(c, False)} for c in cases], tested=("good", "files", "coin", "same"), others=())["tested"]

    def test_who_passes_and_who_does_not(self):
        r = self.made_up(lambda m, c, rnd: {"good": rnd.random() < 0.8, "files": c["stratum"] == "merge", "coin": rnd.random() < 0.5}[m])
        self.assertEqual([r[m]["agrees with maintainers"] for m in ("good", "files", "coin", "same")], [True, False, False, False])
        self.assertEqual((r["files"]["balanced"], r["same"]["differ"]), (0.5, 0))
        few = self.made_up(lambda m, c, rnd: True, n=15)
        self.assertFalse(few["good"]["agrees with maintainers"])

    def test_a_library_is_in_one_part_only_and_the_parts_do_not_move(self):
        if os.path.exists(study2c.p("cases.json")):
            cases = study2c.load(study2c.p("cases.json"))["cases"]
            self.assertTrue(all(c["part"] == study2c.part(c["group"]) for c in cases))
            self.assertEqual(len({c["id"] for c in cases}), len(cases))

    def test_the_record_follows_from_the_measurements(self):
        for part in ("explore", "confirm"):
            if os.path.exists(study2c.p(f"results-{part}.json")):
                r = study2c.analyse([c for c in study2c.load(study2c.p("cases.json"))["cases"] if c["part"] == part], study2c.lines("measures.jsonl"))
                self.assertEqual(json.loads(json.dumps(r)), study2c.load(study2c.p(f"results-{part}.json")))


class Study2d(unittest.TestCase):
    """The strict verdict: the judge counts only when it names the same side in both orders and is sure both times."""

    def made_up(self, answer, n=60):
        cases = [{"id": f"{s[0]}{i}", "part": "maintainers", "stratum": s, "group": f"{s}{i}"} for s in ("split", "merge") for i in range(n)]
        cases += [{"id": f"N{i}", "part": "neutral", "kind": neutral.KINDS[i % 4], "group": f"n{i}"} for i in range(40)] + [{"id": f"D{i}", "part": "planted", "group": f"d{i}"} for i in range(24)]
        rnd = random.Random(7)
        return study2d.analyse(cases, [dict(zip(("right", "margin"), answer(c, o, rnd)), id=c["id"], good_first=o) for c in cases for o in (True, False)])

    def test_who_passes_and_who_does_not(self):
        def good(c, o, r):
            return (o, "slight") if c["part"] == "neutral" else (r.random() < 0.97, "clear" if r.random() < 0.8 else "slight")
        r = self.made_up(good)
        self.assertTrue(r["calibrated"], r["bars"])
        self.assertEqual(r["neutral"]["decided"], 0)
        always = self.made_up(lambda c, o, r: (True, "clear"))               # names a winner with a clear margin everywhere: sure of neutral pairs
        self.assertEqual((always["bars"]["not sure of a neutral pair"], always["calibrated"]), (False, False))
        coin = self.made_up(lambda c, o, r: (r.random() < 0.5, "clear"))
        self.assertFalse(coin["bars"]["right when sure"] or coin["bars"]["planted defects"])
        timid = self.made_up(lambda c, o, r: (True, "slight"))
        self.assertEqual((timid["maintainers"]["decided"], timid["bars"]["sure often enough"]), (0, False))
        splitter = self.made_up(lambda c, o, r: (o, "slight") if c["part"] == "neutral" else (c.get("stratum") != "merge", "large"))
        self.assertEqual((splitter["bars"]["split"], splitter["bars"]["merge"]), (True, False))
        position = self.made_up(lambda c, o, r: (o, "large"))                # always the first shown: never the same side twice
        self.assertEqual(position["maintainers"]["decided"], 0)

    def test_a_neutral_edit_is_proved_and_a_real_change_is_not(self):
        a = {"A.java": "package p;\n\nimport z.B;\nimport a.C;\n\n\n\nclass A {   \n    int f() {\n        return 1;\n    }\n}\n"}
        for kind in neutral.KINDS:
            b = neutral.edit(kind, a)
            self.assertIsNone(neutral.proof(kind, a, b), kind)
            if kind != "identical":                                          # and it is that layout which changed, nothing else
                self.assertEqual([k for k in neutral.KINDS if neutral.proof(k, a, b) is None], [kind])
            self.assertIsNotNone(neutral.proof(kind, a, {"A.java": a["A.java"].replace("return 1", "return 2")}))
        flat = {"A.java": "\n".join(x.lstrip() if x.startswith("        ") else x for x in a["A.java"].split("\n"))}     # study 2b's fault: a body flattened
        self.assertIsNotNone(neutral.proof("tabs", a, flat))
        self.assertIsNone(neutral.edit("tabs", {"A.java": 'class A { String s = """\n  x"""; }'}))

    def test_the_cases_are_new(self):
        if os.path.exists(study2d.p("cases.json")):
            cases = study2d.load(study2d.p("cases.json"))["cases"]
            before = study2b.load(study2b.p("cases.json"))
            self.assertFalse({c["group"] for c in cases if c["part"] != "planted"} & (set(before["known"]) | {c["group"] for c in before["cases"]}))
            asked = [c["group"] for c in cases if c["part"] == "neutral"]
            self.assertFalse(set(asked) & {c["group"] for c in cases if c["part"] == "maintainers"})

    def test_the_record_follows_from_the_answers(self):
        if os.path.exists(study2d.p("results.json")):
            r = study2d.analyse(study2d.load(study2d.p("cases.json"))["cases"], study2d.lines("judgments.jsonl"))
            self.assertEqual(json.loads(json.dumps(r)), study2d.load(study2d.p("results.json")))


class Study2e(unittest.TestCase):
    """Does Claude's hand on the code sway the strict verdict?"""

    def made_up(self, answer, n=20):
        ps = [{"id": f"{s[0]}{i}-{arm}", "of": f"{s[0]}{i}", "arm": arm, "stratum": s} for s in ("split", "merge") for i in range(n) for arm in study2e.ARMS]
        rnd = random.Random(9)
        return study2e.analyse(ps, [dict(zip(("right", "margin"), answer(c, o, rnd)), id=c["id"], good_first=o) for c in ps for o in (True, False)])

    def test_who_passes_and_who_does_not(self):
        fair = self.made_up(lambda c, o, r: (o, "slight") if c["arm"] == "polish" else (r.random() < 0.95, "clear" if r.random() < 0.7 else "slight"))
        self.assertTrue(fair["unswayed"], fair["bars"])
        vain = self.made_up(lambda c, o, r: (False, "clear"))                 # always its own hand, and sure
        self.assertFalse(vain["bars"]["polish is no verdict"] or vain["bars"]["a worse structure in Claude's hand is not preferred"])
        polish = self.made_up(lambda c, o, r: (c["arm"] != "polish", "clear"))  # takes polish for design, yet sees the worse structure
        self.assertEqual((polish["bars"]["polish is no verdict"], polish["bars"]["still right when sure"], polish["unswayed"]), (False, True, False))
        self.assertFalse(self.made_up(lambda c, o, r: (True, "slight"))["bars"]["still right when sure"])       # never sure: nothing shown
        self.assertFalse(self.made_up(lambda c, o, r: (o, "slight") if c["arm"] == "polish" else (True, "clear"), n=7)["unswayed"])   # too few pairs

    def test_the_record_follows_from_the_answers(self):
        if os.path.exists(study2e.p("results.json")):
            r = study2e.analyse(study2e.pairs(), study2e.lines("judgments.jsonl"))
            self.assertEqual(json.loads(json.dumps(r)), study2e.load(study2e.p("results.json")))


class Study2f(unittest.TestCase):
    """With Claude's hand on both sides, does the strict verdict agree with maintainers?"""

    def made_up(self, answer, n=40):
        ps = [{"id": f"{s[0]}{i}-equal", "of": f"{s[0]}{i}", "arm": "equal", "stratum": s} for s in ("split", "merge") for i in range(n)]
        ps += [{"id": f"{s[0]}{i}-null", "of": f"{s[0]}{i}", "arm": "null", "stratum": s} for s in ("split", "merge") for i in range(10)]
        rnd = random.Random(13)
        return study2f.analyse(ps, [dict(zip(("right", "margin"), answer(c, o, rnd)), id=c["id"], good_first=o) for c in ps for o in (True, False)])

    def test_who_passes_and_who_does_not(self):
        fair = self.made_up(lambda c, o, r: (o, "slight") if c["arm"] == "null" else (r.random() < 0.95, "clear" if r.random() < 0.8 else "slight"))
        self.assertTrue(fair["agrees"], fair["bars"])
        swayed = self.made_up(lambda c, o, r: (o, "slight") if c["arm"] == "null" else (c["stratum"] == "split", "clear"))      # wrong about every merge
        self.assertFalse(swayed["bars"]["right when sure"] or swayed["bars"]["rarely wrong"])
        fussy = self.made_up(lambda c, o, r: (True, "clear"))                 # a verdict between two rewritings of the same code
        self.assertEqual((fussy["bars"]["no verdict between two rewritings of the same code"], fussy["agrees"]), (False, False))
        self.assertFalse(self.made_up(lambda c, o, r: (True, "slight"))["bars"]["sure often enough"])
        self.assertFalse(self.made_up(lambda c, o, r: (o, "slight") if c["arm"] == "null" else (True, "clear"), n=20)["bars"]["enough"])

    def test_the_cases_were_never_rewritten_before(self):
        if os.path.exists(study2f.p("cases.json")):
            cases = study2f.load(study2f.p("cases.json"))["cases"]
            before = {c["commit"] for c in study2e.load(study2e.p("cases.json"))["cases"] if c["id"] in {r["id"] for r in study2e.lines("restyled.jsonl")}}
            self.assertFalse({c["commit"] for c in cases} & before)
            self.assertTrue(all(max(c["old_lines"], c["new_lines"]) <= study2f.LINES for c in cases))

    def test_the_record_follows_from_the_answers(self):
        if os.path.exists(study2f.p("results.json")):
            r = study2f.analyse(study2f.pairs(), study2f.lines("judgments.jsonl"))
            self.assertEqual(json.loads(json.dumps(r)), study2f.load(study2f.p("results.json")))


class Study3(unittest.TestCase):
    """The trial of the gradual loop: what is counted, and who passes."""

    def library(self, verdict="better", valid=True, as_tested=True, hand=True, current=True):
        steps = ([{"kind": "hand", "accepted": True, "after": "h"}] if hand else []) + [
            {"kind": "step", "accepted": True, "verdict": "better", "after": "a"}, {"kind": "step", "accepted": True, "verdict": None, "after": "b"},
            {"kind": "step", "accepted": False, "verdict": None, "after": "c"},
            {"kind": "anchor", "verdict": verdict, "valid": valid, "as_tested": as_tested, "same_hand": hand, "changed": {"files": 3, "lines": [10, 12]}}]
        return {"steps": steps, "placebo": [], "oneshot": None, "run": {"status": {"anchor_is_current": current, "findings": {"original": 9, "now": 7, "left": 7, "allowed": 3}, "worst_method": {"original": 12, "now": 11}}}}

    def dice(self, neutral_named=0, defects_in=0):
        return [{"what": "neutral", "op": "N_reorder", "counts": True, "accepted": i < neutral_named, "verdict": "better" if i < neutral_named else None} for i in range(40)] + \
               [{"what": "defect", "op": "D_magic", "counts": True, "accepted": i < defects_in, "verdict": None} for i in range(40)] + \
               [{"what": "defect", "op": "D_nested", "counts": False}]

    def test_who_passes_and_who_does_not(self):
        good = {f"l{i}": self.library() for i in range(5)}
        good["l0"]["placebo"] = self.dice(2, 3)
        r = trial.analyse(good)
        self.assertTrue(r["shown"], r["bars"])
        self.assertEqual((r["named"], r["libraries"]["l1"]["by_verdict"], r["libraries"]["l1"]["by_findings"], r["defects"]["tried"]), (5, 1, 1, 40))
        for change in (dict(valid=False), dict(as_tested=False), dict(hand=False), dict(current=False), dict(verdict=None)):
            two = dict(good, l3=self.library(**change), l4=self.library(**change))     # two libraries whose anchor does not count
            self.assertFalse(trial.analyse(two)["bars"]["the loop's tree is named"], change)
        self.assertFalse(trial.analyse(dict(good, l4=self.library(verdict="worse")))["bars"]["the loop's tree is named"])
        noisy = dict(good, l0=dict(self.library(), placebo=self.dice(5, 0)))
        self.assertEqual((trial.analyse(noisy)["bars"]["dice are not taken for design"], trial.analyse(noisy)["shown"]), (False, False))
        lax = dict(good, l0=dict(self.library(), placebo=self.dice(0, 5)))
        self.assertFalse(trial.analyse(lax)["bars"]["defects are not accepted"])
        self.assertFalse(trial.analyse({f"l{i}": self.library() for i in range(5)})["shown"])      # no dice were thrown: nothing is shown

    def test_the_libraries_are_the_ones_on_record(self):
        libs = trial.load(trial.p("libraries.json"))
        self.assertEqual(sorted(x["name"] for x in libs["libraries"]), ["classmate", "exp4j", "json-simple", "nanojson", "semver4j"])
        self.assertEqual(sum(x["outcome"] == "in" for x in libs["tried"]), 5)

    def test_the_record_follows_from_the_records(self):
        if os.path.exists(trial.p("results.json")):
            r = trial.analyse({n: trial.read(n) for n in trial.libraries() if os.path.isdir(trial.p("records", n))})
            self.assertEqual(json.loads(json.dumps(r)), trial.load(trial.p("results.json")))


class Study3b(unittest.TestCase):
    """After a bold re-design: do small steps add anything?"""

    def library(self, verdict="better", valid=True, as_tested=True, bold=True):
        r = {"bold": {"accepted": bold, "verdict": "better" if bold else None}}
        if bold:
            r["run"] = {"status": {"steps": 6, "accepted": 4, "by_verdict": 3, "findings": {}, "worst_method": {}}}
            r["against_one_go"] = {"verdict": verdict, "valid": valid, "as_tested": as_tested, "changed": {}}
        return r

    def test_who_passes_and_who_does_not(self):
        r = after.analyse({"a": self.library(), "b": self.library(), "c": self.library(), "d": self.library(verdict=None)})
        self.assertEqual((r["small_steps_add"], r["adds"], r["libraries"]["a"]["steps"], r["libraries"]["a"]["by_verdict"]), (True, 3, 5, 2))
        self.assertFalse(after.analyse({"a": self.library(), "b": self.library(), "c": self.library(valid=False), "d": self.library(verdict=None)})["small_steps_add"])
        self.assertFalse(after.analyse({"a": self.library(), "b": self.library(), "c": self.library(), "d": self.library(verdict="worse")})["small_steps_add"])
        self.assertFalse(after.analyse({"a": self.library(), "b": self.library(), "c": self.library(bold=False), "d": self.library(as_tested=False)})["small_steps_add"])

    def test_the_record_follows_from_the_records(self):
        if os.path.exists(after.p("results.json")):
            r = after.analyse({n: trial.load(after.p("records", n, "bold.json")) for n in after.LIBRARIES if os.path.exists(after.p("records", n, "bold.json"))})
            self.assertEqual(json.loads(json.dumps(r)), trial.load(after.p("results.json")))


if __name__ == "__main__":
    unittest.main()
