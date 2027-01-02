"""Peeling layer by layer (DESIGN.md §18.17): the layers, the exam and its mark, the gates of a design, the majority, the way back.
Programs stand in for the agents; what real ones are worth is not tested here."""
import json
import os
import shutil
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, HERE)
from architect import canon, cli, gradual, hotspot, peel  # noqa: E402

CACHE = os.environ.get("ARCHITECT_CACHE") or os.path.join(tempfile.gettempdir(), "architect-test-cache")
with open(os.path.join(HERE, "refactored", "commons-cli", "architect-target.json"), encoding="utf-8") as _f:
    LIBS = json.load(_f)["test_libs"]

SRC = {"shop/Basket.java": """package shop;

/** A basket of items. */
public final class Basket {
    private final int[] items;

    /** @param items the prices */
    public Basket(final int[] items) {
        this.items = items.clone();
    }

    /** @return what the basket costs, sending included */
    public int cost() {
        int sum = 0;
        for (final int x : items) {
            sum = sum + x;
        }
        return Price.total(sum);
    }
}
""", "shop/Price.java": """package shop;

/** Prices. */
public final class Price {
    private Price() {
    }

    /** @param sum the sum of the items
     *  @return the sum with sending */
    public static int total(final int sum) {
        return sum + Rates.sending(sum);
    }
}
""", "shop/Rates.java": """package shop;

/** What sending costs. */
public final class Rates {
    private static final int FREE_FROM = 50;

    private Rates() {
    }

    /** @param sum the sum of the items
     *  @return the cost of sending them */
    public static int sending(final int sum) {
        return sum >= FREE_FROM ? 0 : 5;
    }
}
"""}
TESTS = {"shop/BasketTest.java": """package shop;
import static org.junit.Assert.assertEquals;
import org.junit.Test;
public class BasketTest {
    @Test public void small() { assertEquals(15, new Basket(new int[] {4, 6}).cost()); }
    @Test public void large() { assertEquals(60, new Basket(new int[] {30, 30}).cost()); }
}
""", "shop/RatesTest.java": """package shop;
import static org.junit.Assert.assertEquals;
import org.junit.Test;
public class RatesTest {
    @Test public void low() { assertEquals(5, Rates.sending(1)); }
    @Test public void edge() { assertEquals(0, Rates.sending(50)); }
}
"""}


def put(d, files):
    for f, t in files.items():
        os.makedirs(os.path.dirname(os.path.join(d, f)), exist_ok=True)
        with open(os.path.join(d, f), "w", encoding="utf-8") as h:
            h.write(t)


class Pure(unittest.TestCase):
    def test_layers_go_down_and_keep_a_circle_together(self):
        deps = {"A": ["B", "C"], "B": ["C", "D"], "C": ["B"], "D": [], "E": ["D"]}
        self.assertEqual(peel.layers(deps), [["A", "E"], ["B", "C"], ["D"]])       # D is below B, so below E's level too

    def test_a_level_too_large_is_cut(self):
        deps = {f"T{i}": [] for i in range(5)}
        self.assertEqual([len(x) for x in peel.layers(deps, most=2)], [2, 2, 1])

    def test_the_mark_is_the_overlap_and_says_what_silence_scores(self):
        qs = [{"id": "f1", "fails": ["shop.ATest"]}, {"id": "f2", "fails": []}]
        self.assertEqual(peel.mark(qs, {"f1": ["ATest"], "f2": []})["mark"], 1.0)
        m = peel.mark(qs, {"f1": [], "f2": []})
        self.assertEqual((m["mark"], m["naming nothing"]), (0.5, 0.5))
        self.assertEqual(peel.mark(qs, {"f1": ["ATest", "BTest"], "f2": ["ATest"]})["mark"], 0.25)

    def test_the_majority_decides(self):
        yes, no = {"accept": True, "direction": "continue"}, {"accept": False, "direction": "continue"}
        back = lambda n: {"accept": False, "direction": "restructure", "from_layer": n}
        self.assertEqual(peel.decide([yes, yes, no], 2), ("accept", None))
        self.assertEqual(peel.decide([yes, no, no], 2), ("repair", None))
        self.assertEqual(peel.decide([back(0), yes, yes], 2), ("accept", None))            # one voice sends nothing back
        self.assertEqual(peel.decide([back(1), back(2), yes], 2), ("restructure", 2))      # only one wants layer 1 done again
        self.assertEqual(peel.decide([back(0), back(1), back(2)], 2), ("restructure", 1))
        self.assertEqual(peel.decide([back(7), back(None), yes], 2), ("restructure", 2))   # never deeper than the layer in hand
        gone = {"accept": False, "direction": "discard"}
        self.assertEqual(peel.decide([gone, gone, yes], 2), ("discard", None))
        self.assertEqual(peel.decide([gone, back(0), yes], 2), ("discard", None))            # they agree only that the step goes
        self.assertEqual(peel.decide([gone, yes, yes], 2), ("accept", None))

    def test_feedback_is_by_place_and_agreement_comes_first(self):
        reviews = [{"objections": [{"place": "shop/Basket.java", "objection": "does two things", "blocking": True}, {"place": "Price", "objection": "a"}]},
                   {"objections": [{"place": "shop.Basket", "objection": "two jobs"}]}, {"objections": []}]
        found = [{"class": "shop.Rates", "rule": "R"}, {"class": "shop.Rates", "rule": "R"}, {"class": "shop.Basket", "rule": "Q"}]
        reviews[2]["objections"] = [{"place": "Basket.cost (the loop)", "objection": "long"}]
        items = peel.consolidate(reviews, found, [{"class": "shop.Rates", "rule": "R"}], {"Basket", "Price", "Rates"})
        self.assertEqual([x["place"] for x in items], ["Basket", "Price", "Rates"])
        self.assertEqual((items[0]["reviewers"], items[0]["blocking"], items[0]["findings"]), (3, 1, 1))
        self.assertEqual((items[2]["reviewers"], items[2]["findings"], items[2]["findings in the original"]), (0, 2, 1))


class Flow(unittest.TestCase):
    def setUp(self):
        os.environ["ARCHITECT_CACHE"] = CACHE
        self.t = tempfile.mkdtemp(prefix="peel-test-")
        self.addCleanup(shutil.rmtree, self.t, True)
        put(os.path.join(self.t, "src"), SRC)
        put(os.path.join(self.t, "tests"), TESTS)
        self.d = os.path.join(self.t, "run")
        r = peel.init(self.d, os.path.join(self.t, "src"), os.path.join(self.t, "tests"), [], [hotspot.fetch(CACHE, x) for x in LIBS], hand=False, probe=False)
        self.assertEqual(r["layers"], [1, 1, 1])

    def asks(self):
        peel.next_step(peel.Peel(self.d))
        return peel.Peel(self.d).s["pending"]

    def answer(self, ask, **kw):
        with open(ask["answer"], "w", encoding="utf-8") as f:
            json.dump(dict(kw, token=ask["token"]), f)

    def read(self, good=True):
        pending = self.asks()
        ask = pending["asks"][0]
        with open(os.path.join(ask["dir"], "statement.md"), "w") as f:
            f.write("It adds up.\n")
        self.answer(ask, predictions={q["id"]: q["fails"] if good else ["shop.NoSuchTest"] for q in pending["exam"]})
        return peel.submit(peel.Peel(self.d))

    def design(self, edit):
        ask = self.asks()["asks"][0]
        src = os.path.join(ask["dir"], "work", "src")
        files = gradual.tree(src)
        shutil.rmtree(src)
        put(src, edit(files))
        self.answer(ask, summary="a change")
        return peel.submit(peel.Peel(self.d))

    def review(self, verdicts):
        pending = self.asks()
        real = iter(verdicts)
        for a in pending["asks"]:
            self.answer(a, **({"accept": False, "objections": [], "direction": "continue"} if a["who"] == "control" else next(real)))
        return peel.submit(peel.Peel(self.d))

    def test_the_whole_way_down_and_back(self):
        yes = {"accept": True, "objections": [], "direction": "continue", "from_layer": None, "why": ""}
        no = {"accept": False, "objections": [{"place": "shop/Basket.java", "objection": "still one lump", "blocking": True}], "direction": "continue"}
        back = {"accept": False, "objections": [], "direction": "restructure", "from_layer": 0, "why": "the top is cut wrongly"}
        renamed = lambda fs: dict(fs, **{"shop/Basket.java": fs["shop/Basket.java"].replace("int sum = 0", "int all = 0").replace("sum = sum + x", "all = all + x").replace("total(sum)", "total(all)")})
        first = peel.Peel(self.d).s["current"]
        # the exam comes from the suite: the fault in Basket fails BasketTest
        pending = self.asks()
        self.assertEqual(pending["stage"], "understand")
        self.assertTrue(any(q["fails"] == ["shop.BasketTest"] for q in pending["exam"]), pending["exam"])
        self.assertNotIn("fails", canon.load(os.path.join(pending["asks"][0]["dir"], "EXAM.json"))[0])
        # an answer that does not carry the brief's token is not an answer
        with open(pending["asks"][0]["answer"], "w") as f:
            json.dump({"token": "mine", "predictions": {}}, f)
        with self.assertRaises(peel.Refused):
            peel.submit(peel.Peel(self.d))
        self.assertTrue(self.read()["passed"])
        # a closed layer stays byte for byte; the gates hold the rest
        r = self.design(lambda fs: dict(fs, **{"shop/Rates.java": fs["shop/Rates.java"].replace("? 0 : 5", "? 0 : 5 ")}))
        self.assertIn("not opened yet", r["problems"][0])
        r = self.design(lambda fs: dict(fs, **{"shop/Basket.java": fs["shop/Basket.java"].replace("Price.total(sum)", "Price.total(sum) + 1")}))
        self.assertIn("do not pass", " ".join(r["problems"]))
        self.assertEqual(self.design(renamed)["problems"], [])
        # two of three do not accept: repair, with the objection by place; then two accept
        r = self.review([yes, no, no])
        self.assertEqual((r["decision"], r["items"][0]["place"], r["items"][0]["reviewers"]), ("repair", "Basket", 2))
        p = peel.Peel(self.d)
        self.assertEqual((p.s["stage"], p.s["layer"], p.s["current"]), ("design", 0, first))
        self.assertIn("still one lump", p.s["feedback"])
        self.assertEqual(self.design(lambda fs: dict(fs, **{"shop/Basket.java": fs["shop/Basket.java"].replace("int all", "int whole").replace("all = all + x", "whole = whole + x").replace("total(all)", "total(whole)")}))["problems"], [])
        self.assertEqual(self.review([yes, yes, no])["decision"], "accept")
        p = peel.Peel(self.d)
        top = p.s["current"]
        self.assertEqual((p.s["stage"], p.s["layer"]), ("understand", 1))
        self.assertNotEqual(top, first)
        # layer 1: understood, designed, and the majority sends everything back to layer 0
        self.assertTrue(self.read()["passed"])
        inlined = lambda fs: dict(fs, **{"shop/Price.java": fs["shop/Price.java"].replace("return sum + Rates.sending(sum);", "final int sending = Rates.sending(sum);\n        return sum + sending;")})
        self.assertEqual(self.design(inlined)["problems"], [])
        r = self.review([back, back, yes])
        self.assertEqual((r["decision"], r["back to"]), ("restructure", 0))
        p = peel.Peel(self.d)
        self.assertEqual((p.s["stage"], p.s["layer"], p.s["current"], len(p.s["withdrawn"])), ("design", 0, first, 1))
        self.assertIn("the top is cut wrongly", p.s["feedback"])
        # a second restructuring from the same layer is refused, so the loop ends
        self.assertEqual(self.design(renamed)["problems"], [])
        r = self.review([back, back, yes])
        self.assertEqual(r["decision"], "discard")
        self.assertIn("already", r["restructure refused"])
        p = peel.Peel(self.d)
        self.assertEqual((p.s["stage"], p.s["layer"], p.s["candidate"], len(p.s["withdrawn"])), ("design", 0, None, 2))
        # the record is a chain
        with open(os.path.join(self.d, "peel", "log.jsonl")) as f:
            kinds = [json.loads(x)["kind"] for x in f]
        self.assertEqual(kinds[:4], ["init", "understand", "design", "design"])

    def start(self, name):
        self.d = os.path.join(self.t, name)
        peel.init(self.d, os.path.join(self.t, "src"), os.path.join(self.t, "tests"), [], [hotspot.fetch(CACHE, x) for x in LIBS], depth=1)

    PROBE = """import shop.Basket;
public class Probe {
    public static void main(String[] a) {
        java.util.Random r = new java.util.Random(1);
        for (int i = 0; i < 1200; i++) {
            int[] x = new int[i % 4];
            for (int j = 0; j < x.length; j++) x[j] = r.nextInt(60);
            System.out.println(java.util.Arrays.toString(x) + " " + new Basket(x).cost());
        }
    }
}
"""

    def probe(self, text):
        pending = self.asks()
        self.assertEqual(pending["stage"], "probe")
        put(os.path.join(pending["asks"][0]["dir"], "work", "probe"), {"Probe.java": text})
        self.answer(pending["asks"][0], covers="the basket")
        return peel.submit(peel.Peel(self.d))

    def rewrite(self, edit):
        """Every author of this round applies `edit` to its files."""
        pending = self.asks()
        self.assertEqual(pending["stage"], "hand")
        for a in pending["asks"]:
            src = os.path.join(a["dir"], "work", "src")
            put(src, {f: edit(t) for f, t in gradual.tree(src).items()})
            self.answer(a)
        return peel.submit(peel.Peel(self.d), "some-model")

    def judged(self, name):
        """The final comparison, by judges who name the side `name(pair)` says is right, or waver."""
        pending = self.asks()
        self.assertEqual(pending["stage"], "verdict")
        for a in pending["asks"]:
            right = name(a["pair"])
            self.answer(a, better="one" if right is None or right == a["good_first"] else "two", margin="slight" if right is None else "clear", knows_later=False, why="x")
        return pending, peel.submit(peel.Peel(self.d), "some-model")

    OWN = staticmethod(lambda t: "\n".join(x + " // " + str(i) if x.strip().endswith((";", "{")) else x for i, x in enumerate(t.split("\n"))))

    def test_one_hand_first_and_a_verdict_last_by_any_model(self):
        self.start("whole")
        r = self.probe(self.PROBE.replace("new Basket(x).cost()", "new Basket(x)"))          # an identity hash code: no two runs alike
        self.assertIn("two runs", r["problems"][0])
        r = self.probe(self.PROBE)
        self.assertEqual((r["accepted"], r["lines"]), (True, 1200), r)
        self.assertGreater(r["strength"]["probe sees"], 0)
        r = self.rewrite(lambda t: t.replace("public int cost()", "public long cost()"))      # a declaration changed: sent back
        self.assertEqual((r["same_hand"], list(r["sent_back"])), (False, ["0"]))
        self.assertIn("structure", r["sent_back"]["0"])
        r = self.rewrite(self.OWN)
        self.assertEqual((r["same_hand"], r["model"]), (True, "some-model"), r)
        p = peel.Peel(self.d)
        base = p.s["base"]
        self.assertEqual((p.s["stage"], p.s["current"]), ("understand", base))
        self.assertTrue(self.read()["passed"])
        # no test asks what an empty basket costs: the suite lets this through, the probe does not
        r = self.design(lambda fs: dict(fs, **{"shop/Basket.java": fs["shop/Basket.java"].replace("int sum = 0;", "int sum = items.length == 0 ? 50 : 0;")}))
        self.assertIn("behaves differently", r["problems"][0])
        self.assertIn("original: [] 5", r["problems"][0])
        self.assertEqual(self.design(lambda fs: dict(fs, **{"shop/Basket.java": fs["shop/Basket.java"].replace("sum", "all")}))["problems"], [])
        yes = {"accept": True, "objections": [], "direction": "continue"}
        self.assertEqual(self.review([yes, yes, yes])["decision"], "accept")
        pending, r = self.judged(lambda pair: {"design": True, "planted": True, "neutral": None}[pair])
        self.assertEqual(sorted({a["pair"] for a in pending["asks"]})[0], "design")
        self.assertEqual((r["verdict"], r["same_hand"], r["model"]), ("better", True, "some-model"))
        self.assertEqual(r["valid"], bool(pending["neutral"] and pending["planted"]))           # a control that could not be made does not count as passed
        p = peel.Peel(self.d)
        self.assertEqual(peel.next_step(p)["step"], "done")
        out = os.path.join(self.t, "out")
        self.assertTrue(peel.out(p, out)["finished"])
        self.assertEqual(gradual.tree(out), p.current())
        with self.assertRaises(peel.Refused):
            peel.out(p, out)

    def test_a_hand_that_fails_twice_leaves_the_original(self):
        self.start("nohand")
        self.probe("no Java")
        self.assertIn("compile", self.probe("no Java")["problems"][0])          # twice: on without a probe, and the record says so
        self.assertIsNone(peel.status(peel.Peel(self.d))["probe"])
        first = peel.Peel(self.d).s["current"]
        self.rewrite(lambda t: t)
        r = self.rewrite(lambda t: t)
        self.assertIn("hardly anything", r["sent_back"]["0"])
        p = peel.Peel(self.d)
        self.assertEqual((p.s["stage"], p.s["current"], p.s["same_hand"]), ("understand", first, False))

    def test_a_change_the_designer_admits_is_refused(self):
        self.assertTrue(self.read()["passed"])
        ask = self.asks()["asks"][0]
        put(os.path.join(ask["dir"], "work", "src"), {"shop/Basket.java": SRC["shop/Basket.java"].replace("sum", "all")})
        self.answer(ask, summary="x", behaviour="an empty basket is now refused")
        self.assertIn("says it behaves differently", peel.submit(peel.Peel(self.d))["problems"][0])

    def test_a_layer_nobody_understands_is_left_as_it_is(self):
        self.assertFalse(self.read(good=False)["passed"])
        r = self.read(good=False)
        self.assertTrue(r["frozen"])
        p = peel.Peel(self.d)
        self.assertEqual((p.s["frozen"], p.s["layer"], p.s["stage"]), ([0], 1, "understand"))

    def test_the_command_line_names_the_agents_to_spawn(self):
        import contextlib
        import io
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            code = cli.main(["peel", self.d, "next", "--json"])
        r = json.loads(out.getvalue())
        self.assertEqual((code, r["step"], len(r["spawn"])), (10, "understand", 1))
        self.assertIn(r["spawn"][0]["brief"], r["spawn"][0]["say"])
        with contextlib.redirect_stdout(io.StringIO()):
            self.assertEqual(cli.main(["peel", self.d, "submit", "--json"]), 20)       # nobody answered


if __name__ == "__main__":
    unittest.main()
