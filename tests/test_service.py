"""The validation service (DESIGN.md §18.16): what a designer is told and what not, what a tree is held to, and the
round trip over HTTP. The judge, the panel and the author are programs that stand in for the model."""
import json
import os
import shutil
import sys
import tempfile
import threading
import unittest

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path[:0] = [HERE, os.path.join(HERE, "tests")]
from architect import cli, extra, gradual, hotspot, service  # noqa: E402
from test_gradual import CACHE, LIBS, PRICE, TEST, read, write  # noqa: E402

# the judge names the side with more marks BETTER; the panel gives every criterion 5, or 2 to code marked UGLY
FAKE = r'''
import json, os, sys
text = sys.stdin.read()
def code(d): return "".join(open(os.path.join(dp, f)).read() for dp, _, fs in os.walk(d) for f in fs if f.endswith(".java"))
open(os.environ["FAKE_LOG"], "a").write(("judge" if os.path.isdir("one") else "vote" if os.path.exists("items.json") else "review") + "\n")
if os.path.isdir("one"):
    a, b = (x.count("BETTER") - x.count("WORSE") for x in (code("one"), code("two")))
    pick = "one" if a > b else "two" if b > a else None
    print(json.dumps({"better": pick or "one", "margin": "clear" if pick else "slight", "knows_later": False, "why": "the judge's secret reasons"}))
elif os.path.exists("items.json"):
    print(json.dumps({"votes": [{"id": i["id"], "blocking": True, "forced": False, "why": "looked"} for i in json.load(open("items.json"))]}))
else:
    f = next(os.path.join(d, f) for d, _, fs in sorted(os.walk("code")) for f in sorted(fs) if f.endswith(".java"))
    s = 2 if "UGLY" in code("code") else 5
    print(json.dumps({"scores": {c: {"score": s, "evidence": f + ":1"} for c in ("cohesion", "coupling", "one_place", "encapsulation", "simplicity", "changeability")}, "findings": []}))
'''


class Service(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.mkdtemp(prefix="architect-service-test-")
        self.addCleanup(shutil.rmtree, self.tmp, True)
        old = {k: os.environ.get(k) for k in ("ARCHITECT_REVIEWER", "ARCHITECT_AUTHOR", "FAKE_LOG", "ARCHITECT_CACHE")}
        self.addCleanup(lambda: [os.environ.pop(k, None) if v is None else os.environ.__setitem__(k, v) for k, v in old.items()])
        write(os.path.join(self.tmp, "fake.py"), FAKE)
        os.environ.update(ARCHITECT_REVIEWER=f"{sys.executable} {os.path.join(self.tmp, 'fake.py')}", FAKE_LOG=os.path.join(self.tmp, "asked"), ARCHITECT_CACHE=CACHE)
        write(os.path.join(self.tmp, "src", "shop", "Price.java"), PRICE)
        write(os.path.join(self.tmp, "tests", "shop", "PriceTest.java"), TEST)
        self.home = os.path.join(self.tmp, "home")
        libs = [hotspot.fetch(CACHE, x) for x in LIBS]
        # the whole of the original's findings may stay (share 1): here the analyzers ask only that no rule finds more
        self.reg = service.register(self.home, "shop", os.path.join(self.tmp, "src"), os.path.join(self.tmp, "tests"), test_libs=libs, hand=False, share=1.0)
        self.g = service.system(self.home, "shop")
        self.addCleanup(setattr, gradual, "planted_control", gradual.planted_control)
        gradual.planted_control = lambda g, files, orig: ("a mark", {p: t + "// WORSE\n" for p, t in files.items()})

    def asked(self):
        p = os.environ["FAKE_LOG"]
        return read(p).split() if os.path.exists(p) else []

    def tree(self, change):
        return {"shop/Price.java": change(PRICE)}

    def test_what_a_tree_is_held_to_and_what_the_designer_is_told(self):
        self.assertEqual(sorted({x["tool"] for x in gradual.look(self.g, self.g.original())["findings"]} - set(extra.NAMES)), [])     # the seven tools
        self.assertGreater(self.reg["findings"], 8)                                           # more than the four find in this class
        a = service.validate(self.g, self.tree(lambda t: t))
        self.assertEqual((a["accepted"], a["failed"], a["constraints"]), (False, "constraints", ["nothing was changed"]))
        a = service.validate(self.g, self.tree(lambda t: t.replace("? 0 : 5", "? 0 : 6")))
        self.assertEqual(a["failed"], "constraints")
        self.assertIn("shop.PriceTest#sending", a["constraints"][0])                          # what broke is told in full
        a = service.validate(self.g, self.tree(lambda t: t.replace("public static int shipping", "static int shipping")))
        self.assertIn("published member", a["constraints"][0])
        self.assertEqual(self.asked(), [])                                                    # nobody is asked about a tree that breaks a constraint
        # one finding more than the original has: rejected, and not a word about which tool or rule
        worse = self.tree(lambda t: t.replace("    private Price() {", "    public static int loose;\n\n    private Price() {"))
        a = service.validate(self.g, worse)
        self.assertEqual((a["accepted"], a["failed"]), (False, "analyzers"))
        self.assertEqual(sorted(a), ["accepted", "attempt", "attempts_left", "failed"])
        self.assertEqual(self.asked(), [])
        rec = service.attempts(self.g)[-1]
        self.assertTrue(rec["analyzers"]["over"])                                             # the operator's record has it all
        self.assertEqual(sorted(service.answer(rec, 4, 16, "counts")["analyzers"]), ["allowed", "findings", "left", "original", "rules_over"])
        self.assertIn("added", service.answer(rec, 4, 16, "full")["analyzers"])
        # the judge does not name it: rejected as design, nothing more
        a = service.validate(self.g, self.tree(lambda t: t.replace("What sending costs.", "What the sending costs.")))
        self.assertEqual((a["failed"], sorted(a)), ("design", ["accepted", "attempt", "attempts_left", "failed"]))
        self.assertEqual(self.asked().count("review"), 0)                                     # the panel is not held on a tree the judge does not name
        # the judge names it and the panel does not accept it
        a = service.validate(self.g, self.tree(lambda t: t.replace("Prices of a basket.", "Prices of a basket. BETTER UGLY")))
        self.assertEqual(a["failed"], "design")
        self.assertEqual(self.asked().count("review"), 3)
        # the judge names it and the panel of three accepts it
        good = self.tree(lambda t: t.replace("Prices of a basket.", "Prices of a basket. BETTER"))
        a = service.validate(self.g, good)
        self.assertEqual((a["accepted"], a["failed"], a["attempt"], a["attempts_left"]), (True, None, 7, service.ATTEMPTS - 7))
        self.assertNotIn("secret", json.dumps(a))
        self.assertIn("secret", json.dumps(service.answer(service.attempts(self.g)[-1], 7, 13, "full")))
        n = len(self.asked())
        self.assertEqual(service.validate(self.g, good), a)                                   # the same tree again: the same answer, no attempt used, nobody asked
        self.assertEqual((len(self.asked()), len(service.attempts(self.g))), (n, 7))

    def test_a_control_that_comes_out_wrong_costs_the_designer_nothing(self):
        gradual.planted_control = lambda g, files, orig: None
        a = service.validate(self.g, self.tree(lambda t: t.replace("Prices of a basket.", "Prices of a basket. BETTER")))
        self.assertEqual((a["accepted"], a["failed"], a["attempts_left"]), (False, None, service.ATTEMPTS))
        self.assertIn("does not count", a["undecided"])

    def test_the_attempts_run_out(self):
        old = service.ATTEMPTS
        self.addCleanup(setattr, service, "ATTEMPTS", old)
        service.ATTEMPTS = 2
        for i in (6, 7):
            service.validate(self.g, self.tree(lambda t: t.replace("? 0 : 5", f"? 0 : {i}")))
        with self.assertRaises(service.Refused):
            service.validate(self.g, self.tree(lambda t: t.replace("? 0 : 5", "? 0 : 8")))

    def test_over_http_with_fresh_authors(self):
        s = service.server(self.home, 0)
        self.addCleanup(s.server_close)
        self.addCleanup(s.shutdown)
        threading.Thread(target=s.serve_forever, daemon=True).start()
        url = f"http://127.0.0.1:{s.server_address[1]}"
        d = service.fetch_kit(url, "shop", os.path.join(self.tmp, "kit"))
        self.assertEqual(sorted(x for x in os.listdir(d) if not x.startswith(".")), ["README.md", "check.sh", "lib", "src", "tests"])
        self.assertEqual(read(os.path.join(d, "src", "shop", "Price.java")), PRICE)
        with self.assertRaises(service.Refused):
            service.fetch_kit(url, "none", os.path.join(self.tmp, "kit2"))
        write(os.path.join(d, "src", "shop", "Price.java"), PRICE.replace("? 0 : 5", "? 0 : 6"))
        self.assertEqual(cli.main(["validate", url, "shop", os.path.join(d, "src"), "--json"]), 20)
        # an author that breaks a test at its first attempt and marks the class BETTER at its second
        plan = os.path.join(self.tmp, "plan")
        write(plan, "0")
        write(os.path.join(self.tmp, "author.py"), f"""
import sys
task = sys.stdin.read(); n = int(open({plan!r}).read()); open({plan!r}, "w").write(str(n + 1)); open({plan!r} + ".task" + str(n), "w").write(task)
p = "src/shop/Price.java"; t = open(p).read()
open(p, "w").write(t.replace("? 0 : 5", "? 0 : 7") if n == 0 else t.replace("Prices of a basket.", "Prices of a basket. BETTER"))
open("DESIGN.txt", "w").write("design " + str(n))
""")
        os.environ["ARCHITECT_AUTHOR"] = f"{sys.executable} {os.path.join(self.tmp, 'author.py')}"
        r = service.design(url, "shop", os.path.join(self.tmp, "work"), tries=4)
        self.assertEqual((r["accepted"], [a["answer"]["failed"] for a in r["attempts"]]), (True, ["constraints", None]))
        self.assertNotIn("rejected", read(plan + ".task0"))
        self.assertIn("it broke what must stay", read(plan + ".task1"))                        # the second author knows what the first did, and the answer
        self.assertIn("shop.PriceTest", read(plan + ".task1"))
        self.assertEqual(cli.main(["service", self.home, "attempts", "shop", "--json"]), 0)
        self.assertEqual(cli.main(["service", self.home, "attempts", "none", "--json"]), 1)

    def test_a_submission_is_only_what_it_may_be(self):
        with self.assertRaises(service.Refused):
            service.unpack(b"not a tar")
        write(os.path.join(self.tmp, "x", "a", "B.java"), "class B { }\n")
        write(os.path.join(self.tmp, "x", "a", "notes.txt"), "no")
        self.assertEqual(service.unpack(service.pack(os.path.join(self.tmp, "x"))), {"a/B.java": "class B { }\n"})
        with self.assertRaises(service.Refused):
            service.system(self.home, "../shop")


if __name__ == "__main__":
    unittest.main()
