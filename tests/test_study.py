"""The statistics of validation/study1 and measurements/change-cost on made-up data whose answer is known."""
import contextlib
import io
import json
import os
import random
import shutil
import sys
import tempfile
import unittest

for _d in (("validation", "study1"), ("measurements", "change-cost")):
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), *_d))
import change_cost  # noqa: E402
import study  # noqa: E402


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


if __name__ == "__main__":
    unittest.main()
