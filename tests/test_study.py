"""The statistics of validation/study1 on made-up data whose answer is known."""
import os
import random
import sys
import unittest

sys.path.insert(0, os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "validation", "study1"))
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


if __name__ == "__main__":
    unittest.main()
