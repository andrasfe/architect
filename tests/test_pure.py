"""Tests of the pure parts: grades and the ratchet, digests, the forbidden-construct scan,
text surgery, case generation, and the climb target."""
import os
import shutil
import tempfile
import unittest

import subprocess

from architect import canon, concerns, gates, grades, hotspot, machine


def ob(node, grade, kind="contract", basis=None):
    return {"node": node, "grade": grade, "kind": kind, "basis": basis or {}}


class Ratchet(unittest.TestCase):
    def test_grade_of(self):
        self.assertEqual(grades.grade_of({"hotspot": {"status": "pass"}}), "G1")
        self.assertEqual(grades.grade_of({"hotspot": {"status": "pass"}, "model": {"status": "unavailable"}}), "G1")
        self.assertEqual(grades.grade_of({"hotspot": {"status": "pass"}, "model": {"status": "agree"}}), "G2")
        self.assertEqual(grades.grade_of({"lean_bounded": {"status": "proved"}}), "G3")
        self.assertEqual(grades.grade_of({"lean_universal": {"status": "proved"}}), "G4")
        self.assertEqual(grades.grade_of({"lean_universal": {"status": "unavailable"}}), "G1")

    def test_drop_needs_downgrade(self):
        old = {"obligations": {"a": ob("N1", "G3")}}
        new = {"obligations": {"a": ob("N1", "G2")}}
        self.assertTrue(grades.ratchet(old, new))
        # an entry written into grades.lock itself excuses nothing
        new["downgrades"] = [{"obligation": "a", "from": "G3", "to": "G2"}]
        self.assertTrue(grades.ratchet(old, new))
        signed = [{"obligation": "a", "from": "G3", "to": "G2", "reason": "x"},
                  {"obligation": "node:N1", "from": "G3", "to": "G2", "reason": "x"}]
        self.assertEqual(grades.ratchet(old, new, signed), [])

    def test_raise_is_fine(self):
        self.assertEqual(grades.ratchet({"obligations": {"a": ob("N1", "G1")}}, {"obligations": {"a": ob("N1", "G4")}}), [])

    def test_disappear_needs_retire(self):
        old = {"obligations": {"a": ob("N1", "G2")}}
        self.assertTrue(grades.ratchet(old, {"obligations": {}}))
        self.assertEqual(grades.ratchet(old, {"obligations": {}, "retired": {"a": ob("N1", "G2")}}), [])

    def test_node_grade_cannot_drop_by_replacement(self):
        # a leaf replacing an adapter: old obligation retired, new one lower -> node drops
        old = {"obligations": {"real": ob("N1", "G3", "realizability")}}
        new = {"obligations": {"leaf": ob("N1", "G2")}, "retired": {"real": ob("N1", "G3", "realizability")}}
        self.assertEqual(len(grades.ratchet(old, new)), 1)

    def test_smaller_sample_is_a_drop(self):
        s = lambda n: {"sample": {"generator": "g", "cases": n}}
        old = {"obligations": {"a": ob("N1", "G2", basis=s(100))}}
        self.assertTrue(grades.ratchet(old, {"obligations": {"a": ob("N1", "G2", basis=s(50))}}))
        self.assertEqual(grades.ratchet(old, {"obligations": {"a": ob("N1", "G2", basis=s(200))}}), [])

    def test_smaller_domain_is_a_drop(self):
        d = lambda xs: {"domain": {"max": xs}}
        old = {"obligations": {"a": ob("N1", "G3", basis=d([0, 1, 2]))}}
        self.assertTrue(grades.ratchet(old, {"obligations": {"a": ob("N1", "G3", basis=d([0, 1]))}}))

    def test_retired_record_is_kept(self):
        r = {"a": ob("N1", "G2")}
        self.assertTrue(grades.ratchet({"retired": r}, {"retired": {}}))
        self.assertTrue(grades.ratchet({"obligations": r}, {"retired": {"a": ob("N1", "G4")}}))


class Text(unittest.TestCase):
    def tmp(self, text):
        f = tempfile.NamedTemporaryFile("w", suffix=".lean", delete=False, encoding="utf-8")
        f.write(text)
        f.close()
        self.addCleanup(os.unlink, f.name)
        return f.name

    def test_forbid(self):
        ok = self.tmp("-- sorry in a comment\n/- axiom -/ def x := \"native_decide\"\n| opaque\n")
        self.assertEqual(gates.forbid([ok], "/")["status"], "pass")
        bad = self.tmp("theorem t : True := by sorry\n")
        self.assertEqual(gates.forbid([bad], "/")["status"], "fail")
        self.assertEqual(gates.forbid([self.tmp("axiom a : False\n")], "/")["status"], "fail")
        self.assertEqual(gates.forbid([self.tmp("theorem t : False := sorryAx False false\n")], "/")["status"], "fail")
        self.assertEqual(gates.forbid([self.tmp("elab \"x\" : tactic => pure ()\n")], "/")["status"], "fail")

    def test_imports_are_exact(self):
        d = tempfile.mkdtemp()
        self.addCleanup(lambda: __import__("shutil").rmtree(d))
        with open(os.path.join(d, "Replace.lean"), "w") as f:
            f.write("import JVM\n")
        for imp, ok in (("Architect.Replace", True), ("Architect.Evil.Replace", False), ("Lean", False), ("Gen.Prog", False)):
            with open(os.path.join(d, "R.lean"), "w") as f:
                f.write(f"import JVM\nimport {imp}\n")
            _, problems = gates.statement_files(d, {"lean": "R.lean", "depends": ["Replace.lean"]})
            self.assertEqual(not problems, ok, imp)

    def test_evidence_quotes_in_order_and_non_empty(self):
        d = tempfile.mkdtemp()
        self.addCleanup(lambda: __import__("shutil").rmtree(d))
        with open(os.path.join(d, "A.java"), "w") as f:
            f.write("/** first part.\n * second part. */\n")
        e = lambda q: {"id": "E", "file": "A.java", "lines": [1, 2], "quote": q}
        check = lambda q: gates.evidence([e(q)], lambda s: d)["status"]
        self.assertEqual(check("first part. … second part."), "pass")
        self.assertEqual(check("second part. … first part."), "fail")
        self.assertEqual(check(""), "fail")
        self.assertEqual(check("nowhere"), "fail")

    def test_digest_sees_every_change(self):
        p = self.tmp("def R : Prop := True\n")
        base, f = os.path.dirname(p), os.path.basename(p)
        pin = {"commit": "x"}
        d0 = gates.statement_digest(base, [f], pin)
        self.assertEqual(d0, gates.statement_digest(base, [f], pin))
        self.assertNotEqual(d0, gates.statement_digest(base, [f], {"commit": "y"}))   # another model
        with open(p, "w") as fh:
            fh.write("def R : Prop := True -- now with a comment\n")
        self.assertNotEqual(d0, gates.statement_digest(base, [f], pin))
        with open(p, "w", newline="") as fh:                                       # whitespace only
            fh.write("def R : Prop := True   \r\n")
        self.assertEqual(d0, gates.statement_digest(base, [f], pin))

    def test_rewrite_methods(self):
        src = ("class A {\n    static int f(int x) {\n        if (x > 0) { return 1; }\n        return 0;\n    }\n"
               "    static int g() {\n        return 2;\n    }\n}\n")
        out = hotspot.rewrite_methods(src, {"static int f(int x)": "return B.f(x);"})
        self.assertIn("return B.f(x);", out)
        self.assertNotIn("return 1", out)
        self.assertIn("return 2;", out)
        with self.assertRaises(hotspot.GateError):
            hotspot.rewrite_methods(src, {"static int h()": "return 3;"})

    def test_rewrite_methods_counts_only_code_braces(self):
        """A brace in a char, a string or a comment does not end (or extend) a body."""
        src = ("class A {\n    static int f(String s) {\n        // }\n        char c = '}'; /* } */\n"
               "        String t = \"\\\"}{{\";\n        return s.indexOf('{');\n    }\n"
               "    static int g() {\n        return 2;\n    }\n}\n")
        out = hotspot.rewrite_methods(src, {"static int f(String s)": "return 1;"})
        self.assertEqual(out, "class A {\n    static int f(String s) {\n        return 1;\n    }\n"
                              "    static int g() {\n        return 2;\n    }\n}\n")
        with self.assertRaises(hotspot.GateError):          # no end: rejected, not a crash
            hotspot.rewrite_methods("class A { int f() { return 1; // }\n", {"int f()": "return 2;"})

    def test_generate_is_deterministic(self):
        spec = {"domain": {"alphabet": "ab", "max_len": 3, "null": True, "ints": [0, 1]}, "samples_per_entry": 20,
                "entries": [{"sig": "A.f(Ljava/lang/String;I)I", "args": ["str", "int"]}]}
        self.assertEqual(hotspot.generate(spec, 1), hotspot.generate(spec, 1))
        self.assertNotEqual(hotspot.generate(spec, 1), hotspot.generate(spec, 2))
        self.assertEqual(len(hotspot.generate(spec, 1)), 20)

    def test_types_in(self):
        sig = "p.R.replace(Ljava/lang/String;ILp/M;)Ljava/lang/String;"
        self.assertEqual(gates.types_in(sig), {"p.R", "java.lang.String", "p.M"})


class Climb(unittest.TestCase):
    tree = {"nodes": {
        "N0": {"parent": None, "status": "frozen"},
        "N1": {"parent": "N0", "status": "frozen"},
        "N2": {"parent": "N0", "status": "open"},
        "N11": {"parent": "N1", "status": "open"},
        "N12": {"parent": "N1", "status": "leaf"},
    }}

    def test_lca(self):
        self.assertEqual(machine.lowest_common_ancestor(self.tree, ["N11", "N12"]), "N1")
        self.assertEqual(machine.lowest_common_ancestor(self.tree, ["N11", "N2"]), "N0")

    def test_target(self):
        # a leaf fails and the explanation names its sibling: withdraw their parent's split
        self.assertEqual(machine.climb_target(self.tree, "N11", ["N12"]), "N1")
        # the explanation reaches across the first split: climb to the root's split
        self.assertEqual(machine.climb_target(self.tree, "N11", ["N2"]), "N0")
        # only the node itself: its parent is the lowest node with a split
        self.assertEqual(machine.climb_target(self.tree, "N11", []), "N1")

    def test_subtree(self):
        self.assertEqual(machine.subtree(self.tree, "N1"), ["N1", "N11", "N12"])


class Concerns(unittest.TestCase):
    """The concern scan (§14.6) on small classes compiled here."""
    SRC = {
        "Shared.java": "package p; public class Shared { static int counter; static final int K = 1; "
                       "public static void bump() { counter++; } public static int k() { return K; } }",
        "Net.java": "package p; public class Net { public static void ping() throws Exception { new java.net.Socket(\"h\", 1).close(); } }",
        "Base.java": "package p; public class Base { public void go() {} }",
        "Sub.java": "package p; public class Sub extends Base { public void go() { Shared.bump(); } }",
        "A.java": "package p; public class A { public static void a(Base b) { b.go(); } }",
        "B.java": "package p; public class B { public static void b() throws Exception { Net.ping(); } }",
        "C.java": "package p; public class C { static { Shared.bump(); } public static void c() {} }",
        "D.java": "package p; public class D { public static synchronized int d() { return Shared.k(); } }",
        "More.java": 'package q;\nimport java.util.*;\nabstract class B2 implements Comparable<B2> { public String toString() { return "b"; } }\nfinal class S2 extends B2 { static int hits; public String toString() { hits++; return "s"; }\n  public int compareTo(B2 o) { System.setProperty("k", "v"); return 0; } }\nclass Foo { static int fh; void bar() { fh++; } }\nclass Foo2 extends Foo { void bar() { fh += 2; } }\nclass Inh { static int ih; public void run() { hook(); } void hook() {} }\nclass InhSub extends Inh { void hook() { ih++; } }\npublic class More {\n  static final Object LOCK = new Object();\n  static final String[] EMPTY = new String[0];\n  static final int[] TABLE = new int[4];\n  static String show() { return "x" + new S2(); }\n  static void sort() { List<B2> l = new ArrayList<>(); l.add(new S2()); Collections.sort(l); }\n  static void viaList(List<Foo> l) { l.get(0).bar(); }\n  static void m1() { Object o = LOCK; synchronized (More.class) { } }\n  static synchronized void m2() { }\n  static void m3() { synchronized (LOCK) { } }\n  static int empty() { return EMPTY.length + java.lang.reflect.Array.getLength(EMPTY); }\n  static int table() { return TABLE[0]; }\n}\n',
        "All.java": 'package q;\nimport java.util.*;\nclass Base { public void hook() {} }\nclass Gen<T extends Comparable<T>> extends Base implements java.util.function.Supplier<List<T>> {\n  static int counter; public void hook() { counter++; } public List<T> get() { return null; } }\nclass Task implements Runnable { static int ran; public void run() { ran++; } public String toString() { Shared.bump(); return ""; } }\nclass Shared { static int counter; static final int K = 1; static final Map<String,Integer> CACHE = new HashMap<>();\n  static final Object LOCK = new Object(); static final String NAME = "x";\n  public static void bump() { counter++; } public static int k() { return K + NAME.length(); }\n  static void put() { CACHE.put("a", 1); } static void lock() { synchronized (LOCK) { } } }\ninterface Ifc { default void d() { Shared.bump(); } }\nclass Impl implements Ifc {}\nabstract class Abs { abstract void go(); }\nclass Conc extends Abs { void go() { Shared.bump(); } }\nclass Sup { static int s; static { s = 1; Shared.bump(); } }\nclass Sub2 extends Sup { static void m() {} }\npublic class All {\n  static void viaGenBase(Base b) { b.hook(); }\n  static void makeGen() { new Gen<String>(); }\n  static void viaRunnable() { Runnable r = new Task(); r.run(); }\n  static void viaObject() { Object o = new Task(); o.toString(); }\n  static void viaLambda() { Runnable r = () -> Shared.bump(); r.run(); }\n  static void viaRef() { Runnable r = Shared::bump; r.run(); }\n  static void nio() throws Exception { java.nio.channels.SocketChannel.open(); }\n  static void proc() throws Exception { new ProcessBuilder("ls").start(); }\n  static void tl() { new ThreadLocal<String>(); }\n  static void cache() { Shared.put(); }\n  static void lk() { Shared.lock(); }\n  static void k() { Shared.k(); }\n  static void dflt() { new Impl().d(); }\n  static void sup() { Sub2.m(); }\n  static void anon() { new Runnable() { public void run() { try { new java.net.Socket("h", 1).close(); } catch (Exception e) {} } }.run(); }\n  static void props() { System.getProperty("a"); }\n  static void props2() { System.setProperty("a", "b"); }\n}\n',
    }

    @classmethod
    def setUpClass(cls):
        cls.tmp = tempfile.mkdtemp(prefix="architect-concerns-")
        src = os.path.join(cls.tmp, "src")
        os.makedirs(src)
        for n, t in cls.SRC.items():
            with open(os.path.join(src, n), "w") as f:
                f.write(t)
        out = os.path.join(cls.tmp, "classes")
        subprocess.run(["javac", "-d", out] + [os.path.join(src, n) for n in cls.SRC], check=True)
        cls.ix = concerns.index(os.path.join(cls.tmp, "cache"), out)

    def scan(self, mid):
        return set(concerns.scan(self.ix, {mid})["concerns"])

    def test_virtual_call_reaches_overrides(self):
        self.assertIn("static:p.Shared.counter", self.scan("p.A.a(Lp/Base;)V"))

    def test_network(self):
        c = self.scan("p.B.b()V")
        self.assertEqual(concerns.network(c), ["network:java.net.Socket.<init>", "network:java.net.Socket.close"])

    def test_class_initialisation_is_reached(self):
        self.assertIn("static:p.Shared.counter", self.scan("p.C.c()V"))

    def test_final_constants_are_not_concerns_but_sync_is(self):
        self.assertEqual(self.scan("p.D.d()I"), {"sync:class:p.D"})

    def q(self, m, **kw):
        return set(concerns.scan(self.ix, {"q.All." + m}, **kw)["concerns"])

    def test_generic_headers(self):
        self.assertEqual((self.ix["q.Gen"]["super"], self.ix["q.Gen"]["interfaces"]), ("q.Base", ["java.util.function.Supplier"]))
        # a Base argument may be a Gen made by the caller: its override is reached
        self.assertIn("static:q.Gen.counter", self.q("viaGenBase(Lq/Base;)V"))

    def test_jdk_typed_calls_reach_overrides(self):
        self.assertIn("static:q.Task.ran", self.q("viaRunnable()V"))
        self.assertIn("static:q.Shared.counter", self.q("viaObject()V"))      # Task.toString

    def test_lambdas_and_method_references(self):
        self.assertIn("static:q.Shared.counter", self.q("viaLambda()V"))
        self.assertIn("static:q.Shared.counter", self.q("viaRef()V"))

    def test_nested_classes_of_new_code_are_scanned(self):
        live = concerns.with_nested(self.ix, ["q.All"])
        self.assertIn("q.All$1", live)
        c = concerns.scan(self.ix, concerns.starts_of(self.ix, ["q.All"]), live)["concerns"]
        self.assertIn("network:java.net.Socket.<init>", c)

    def test_more_effects(self):
        self.assertEqual(concerns.network(self.q("nio()V")), ["network:java.nio.channels.SocketChannel.open"])
        self.assertEqual(self.q("proc()V"), {"process:spawn"})
        self.assertEqual(self.q("tl()V"), {"thread:locals"})

    def test_mutable_state_behind_final(self):
        self.assertEqual(self.q("cache()V"), {"static:q.Shared.CACHE"})
        self.assertEqual(self.q("lk()V"), {"static:q.Shared.LOCK", "sync:static:q.Shared.LOCK"})
        self.assertEqual(self.q("k()V"), set())                 # final int and final String are not state

    def test_resources_not_members(self):
        self.assertEqual(self.q("props()V"), self.q("props2()V"))   # get and set of system properties collide

    def test_default_methods_superclass_initialisers_abstract_starts(self):
        self.assertIn("static:q.Shared.counter", self.q("dflt()V"))
        self.assertIn("static:q.Shared.counter", self.q("sup()V"))
        self.assertIn("static:q.Shared.counter", set(concerns.scan(self.ix, {"q.Abs.go()V"})["concerns"]))
        with self.assertRaises(concerns.ScanError):
            concerns.scan(self.ix, {"q.All.nope()V"})

    def m(self, m, **kw):
        return set(concerns.scan(self.ix, {"q.More." + m}, **kw)["concerns"])

    def test_jdk_callbacks_to_overriding_methods(self):
        self.assertIn("static:q.S2.hits", self.m("show()Ljava/lang/String;"))      # toString in a concatenation
        self.assertIn("env:system-properties", self.m("sort()V"))                   # compareTo in a sort

    def test_objects_from_containers(self):
        c = self.m("viaList(Ljava/util/List;)V")
        self.assertIn("static:q.Foo.fh", c)

    def test_inherited_start_reaches_overrides(self):
        self.assertIn("static:q.Inh.ih", set(concerns.scan(self.ix, {"q.InhSub.run()V"})["concerns"]))

    def test_locks_are_named_by_monitor(self):
        self.assertEqual(self.m("m1()V"), {"sync:class:q.More", "static:q.More.LOCK"})
        self.assertEqual(self.m("m2()V"), {"sync:class:q.More"})
        self.assertEqual(self.m("m3()V"), {"sync:static:q.More.LOCK", "static:q.More.LOCK"})

    def test_empty_arrays_and_array_reads_are_not_state(self):
        self.assertEqual(self.m("empty()I"), set())
        self.assertEqual(self.m("table()I"), {"static:q.More.TABLE"})

    def test_gate_needs_shared_concerns_stated(self):
        scans = {"N1": {"methods": 3, "concerns": {"static:p.Shared.counter": ["p.A.a"], "env:x": ["p.A.a"]}},
                 "N2": {"methods": 2, "concerns": {"static:p.Shared.counter": ["p.C.c"]}}}
        orig = machine.node_scan
        machine.node_scan = lambda run, ins, tree, cid, classes=None: scans[cid]
        try:
            p = {"children": {"N1": {}, "N2": {}}}
            g = machine._concern_gate(None, None, None, p, None)
            self.assertEqual(g["status"], "fail")
            self.assertIn("['N1', 'N2'] do not state it", g["violations"][0])
            p = {"children": {"N1": {"concerns": ["static:p.Shared.counter"]}, "N2": {}}}
            self.assertIn("['N2'] do not state it", machine._concern_gate(None, None, None, p, None)["violations"][0])
            p = {"children": {"N1": {"concerns": ["static:p.Shared.counter"]}, "N2": {"concerns": ["static:p.Shared.counter"]}}}
            self.assertEqual(machine._concern_gate(None, None, None, p, None)["status"], "pass")
            scans["N1"]["concerns"]["reflection:java.lang.Class.forName"] = ["x"]       # reported, not shared
            scans["N2"]["concerns"]["reflection:java.lang.Class.forName"] = ["y"]
            self.assertEqual(machine._concern_gate(None, None, None, p, None)["status"], "pass")
        finally:
            machine.node_scan = orig


class HumanGates(unittest.TestCase):
    def test_declared_file_sets(self):
        self.assertEqual(gates.outside_gate(["ex/roots.lock"], "ex", "roots"), [])
        self.assertEqual(gates.outside_gate(["ex/roots.lock", "ex/tree.lock"], "ex", "roots"), ["ex/tree.lock"])
        self.assertEqual(gates.outside_gate(["ex/roots.lock", "ex/relaxations/R2.json"], "ex", "relaxation"), [])
        self.assertEqual(gates.outside_gate(["ex/downgrades.json", "ex/grades.lock"], "ex", "downgrade"), ["ex/grades.lock"])
        self.assertEqual(gates.outside_gate(["a[1]/roots.lock"], "a[1]", "roots"), [])      # metacharacters in the path
        self.assertEqual(gates.outside_gate(["roots.lock"], ".", "roots"), [])


class Survival(unittest.TestCase):
    """§14.4 on a synthetic tree: a new child with the contract of a withdrawn split inherits
    that split's whole subtree, and the obligations its withdrawal retired come back."""
    class Run:
        def __init__(self, nogoods=None):
            self.ng = nogoods or {}

        def lessons(self, key):
            return {"contract": key, "lessons": [], "nogoods": [{"digest": d} for d in self.ng.get(key, [])]}

    def tree(self):
        def n(parent, status, **kw):
            return dict({"parent": parent, "status": status, "interface": ["a.B.f()V"],
                         "contract": {"kind": "child"}, "impl": {"kind": "adapter", "classes": []}}, **kw)
        return {"hybrid": 3, "nodes": {
            "N0": n(None, "frozen", contract={"kind": "root"}),
            "N1": n("N0", "withdrawn", withdrawn_from="frozen", glue={"sources": [], "classes": []},
                    split={"children": ["N11", "N12"], "digest": "S"},
                    retired_obligations=["composition:N1:abc"]),
            "N11": n("N1", "withdrawn", withdrawn_from="leaf", retired_obligations=["contract:N11:x"]),
            "N12": n("N1", "withdrawn", withdrawn_from="frozen", glue={"sources": [], "classes": []},
                     split={"children": ["N121"], "digest": "S12"}),
            "N121": n("N12", "withdrawn", withdrawn_from="leaf"),
            "N13": n("N1", "withdrawn", withdrawn_from="leaf",       # an older, replaced child of N1
                     retired_obligations=["contract:N13:y"]),
            "N7": n("N0", "open"),
            "N8": n("N0", "open"),
        }}

    def survive(self, t, node, children, keys, run=None):
        orig = machine.contract_key
        machine.contract_key = keys if callable(keys) else (lambda run, tree, nid: keys[nid])
        try:
            machine._survive(run or self.Run(), t, node, {"children": children})
        finally:
            machine.contract_key = orig

    KEYS = {"N1": "k1", "N7": "k1", "N8": "k8", "N11": "k11", "N12": "k12", "N121": "k121", "N13": "k13"}

    def test_subtree_revives_under_the_new_child(self):
        before = self.tree()
        t = self.tree()
        self.survive(t, "N0", {"N7": {}, "N8": {}}, self.KEYS)
        v = t["nodes"]
        self.assertEqual((v["N7"]["status"], v["N7"]["survived_from"], v["N1"]["revived_as"]), ("frozen", "N1", "N7"))
        self.assertEqual(v["N7"]["split"]["children"], ["N11", "N12"])
        self.assertEqual({k: (v[k]["status"], v[k]["parent"]) for k in ("N11", "N12", "N121", "N13")},
                         {"N11": ("leaf", "N7"), "N12": ("frozen", "N7"), "N121": ("leaf", "N12"),
                          "N13": ("withdrawn", "N1")})
        self.assertEqual(v["N8"]["status"], "open")
        gl = {"obligations": {}, "retired": {
            "composition:N1:abc": {"node": "N1", "kind": "composition", "grade": "G1"},
            "composition:N1:old": {"node": "N1", "kind": "composition", "grade": "G1"},   # an older split of N1
            "contract:N11:x": {"node": "N11", "kind": "contract", "grade": "G2"},
            "realizability:N11:w": {"node": "N11", "kind": "realizability", "grade": "G2"},  # replaced by its leaf
            "contract:N13:y": {"node": "N13", "kind": "contract", "grade": "G2"}}}
        machine._revive_grades(before, t, gl)
        self.assertEqual(sorted(gl["obligations"]), ["composition:N7:abc", "contract:N11:x"])
        self.assertEqual(len(gl["retired"]), 5)                  # still listed as retired (the ratchet)
        self.assertEqual(grades.ratchet({"obligations": {}, "retired": dict(gl["retired"])}, gl), [])
        # a later freeze that revives nothing brings nothing back
        gl2 = {"obligations": {}, "retired": dict(gl["retired"])}
        machine._revive_grades(t, t, gl2)
        self.assertEqual(gl2["obligations"], {})

    def test_fresh_opts_out(self):
        t = self.tree()
        self.survive(t, "N0", {"N7": {"fresh": True}, "N8": {}}, lambda run, tree, nid: "same")
        self.assertEqual(t["nodes"]["N7"]["status"], "open")
        self.assertEqual(t["nodes"]["N8"].get("survived_from"), "N1")

    def test_a_nogood_split_is_not_inherited(self):
        t = self.tree()
        self.survive(t, "N0", {"N7": {}, "N8": {}}, self.KEYS, run=self.Run({"k1": ["S"]}))
        self.assertEqual(t["nodes"]["N7"]["status"], "open")
        self.assertNotIn("revived_as", t["nodes"]["N1"])

    def test_only_work_below_the_node_survives(self):
        t = self.tree()
        t["nodes"]["N2"] = dict(t["nodes"]["N7"], parent="N0", status="frozen")
        t["nodes"]["N30"] = dict(t["nodes"]["N7"], parent="N2")
        keys = dict(self.KEYS, N2="k2", N30="k1")
        self.assertEqual(machine.reusable(t, "N2"), [])
        orig = machine.contract_key
        machine.contract_key = lambda run, tree, nid: keys[nid]
        try:
            self.assertIsNone(machine.survivor(self.Run(), t, "N2", "N30"))
            self.assertEqual(machine.survivor(self.Run(), t, "N0", "N7"), "N1")
        finally:
            machine.contract_key = orig

    def test_lessons_apply_to_a_revived_split(self):
        t = self.tree()
        keys = dict(self.KEYS, N0="k0")
        run = self.Run()
        run.lessons = lambda key: {"contract": key, "nogoods": [], "lessons":
                                   [{"kind": "ban-contract", "contracts": ["k121"]}] if key == "k0" else []}
        orig = machine.contract_key
        machine.contract_key = lambda run, tree, nid: keys[nid]
        try:
            machine._split_lessons(run, t, "N12", {"N11": []})
            with self.assertRaises(machine.Rejected):
                machine._split_lessons(run, t, "N12", {"N121": []})     # banned at N0, two levels up
        finally:
            machine.contract_key = orig

    def test_work_comes_back_once(self):
        # N8 has N11's contract (a leaf inside N1's split), N9 has N1's: whichever comes first,
        # N11 is not revived twice
        for leafchild, splitchild in (("N8", "N9"), ("N9", "N8")):
            t = self.tree()
            t["nodes"]["N9"] = dict(t["nodes"]["N8"])
            keys = dict(self.KEYS, **{leafchild: "k11", splitchild: "k1"})
            self.survive(t, "N0", {"N7": {"fresh": True}, "N8": {}, "N9": {}}, keys)
            holders = [c for c in ("N8", "N9") if t["nodes"][c].get("survived_from")]
            self.assertEqual(len(holders), 1, (leafchild, holders))
            n11 = t["nodes"]["N11"]
            self.assertTrue(n11["status"] == "withdrawn" or not n11.get("revived_as"))

    def test_ids_in_numeric_order(self):
        self.assertEqual(sorted(["N10", "N2", "N1"], key=machine._idkey), ["N1", "N2", "N10"])


class Explain(unittest.TestCase):
    """§14.2 on recorded calls: which contract a failing root call points to."""
    from architect import explain as ex
    TREE = {"nodes": {
        "N0": {"parent": None, "status": "frozen", "contract": {"kind": "root"}},
        "N1": {"parent": "N0", "status": "leaf", "contract": {"kind": "child"}},
        "N2": {"parent": "N0", "status": "frozen", "contract": {"kind": "child"}},
        "N21": {"parent": "N2", "status": "leaf", "contract": {"kind": "child"}},
        "N3": {"parent": "N0", "status": "leaf", "contract": {"kind": "child"}}}}

    @staticmethod
    def calls(*rows):
        return [{"index": i, "parent": p, "node": n, "role": "-", "entry": "a.B.f()V", "args": []}
                for i, p, n in rows]

    def kinds(self, rows, verdicts, work=()):
        calls = self.ex._merge(self.calls(*rows))
        v = {c["index"]: verdicts[c["index"]] for c in calls}
        return [(f["kind"], f["nodes"]) for f in self.ex.findings(self.TREE, calls, v, set(work))]

    def test_a_leaf_that_breaks_its_own_contract(self):
        self.assertEqual(self.kinds([(0, -1, "N0"), (1, 0, "N1"), (2, 0, "N3")], ["root", "FAIL:x", "ok"]),
                         [("implementation", ["N1"])])

    def test_relying_on_more_than_a_sibling_promises(self):
        # N3 (accepted code) calls into N1 (a matcher passed to it); N1 meets its contract,
        # N3 breaks its own: N3 relied on more than N1 promises
        self.assertEqual(self.kinds([(0, -1, "N0"), (1, 0, "N3"), (2, 1, "N1")], ["root", "FAIL:x", "ok"], work=["N1"]),
                         [("contract", ["N1", "N3"])])

    def test_the_work_is_held_to_its_own_contract(self):
        # the same shape, but N3 is the leaf being explained: it must not rely on more than
        # N1 promises, so it is its code that is wrong
        self.assertEqual(self.kinds([(0, -1, "N0"), (1, 0, "N3"), (2, 1, "N1")], ["root", "FAIL:x", "ok"], work=["N3"]),
                         [("implementation", ["N3"])])

    def test_an_unchecked_callee_decides_nothing(self):
        self.assertEqual(self.kinds([(0, -1, "N0"), (1, 0, "N3"), (2, 1, "N1")], ["root", "FAIL:x", "unknown:?"]),
                         [("unknown", ["N1", "N3"])])

    def test_a_call_at_two_nodes_is_not_attributed(self):
        rows = [(0, -1, "N0"), (1, 0, "N3"), (2, 1, "N1"), (2, 1, "N21")]
        calls = self.ex._merge(self.calls(*rows))
        self.assertEqual([c["nodes"] for c in calls], [["N0"], ["N3"], ["N1", "N21"]])
        self.assertEqual(self.kinds(rows, ["root", "FAIL:x", "unknown:two"]), [("unknown", ["N1", "N3", "N21"])])

    def test_nothing_recorded(self):
        self.assertEqual(self.kinds([(0, -1, "N0")], ["root"]), [("unknown", [])])

    def test_the_deepest_broken_contract_is_the_event(self):
        self.assertEqual(self.kinds([(0, -1, "N0"), (1, 0, "N2"), (2, 1, "N21")], ["root", "FAIL:x", "FAIL:y"]),
                         [("implementation", ["N21"])])

    def test_a_split_whose_children_keep_their_contracts(self):
        self.assertEqual(self.kinds([(0, -1, "N0"), (1, 0, "N2"), (2, 1, "N21")], ["root", "FAIL:x", "ok"]),
                         [("contract", ["N2", "N21"])])

    def test_a_call_outside_the_callees_precondition(self):
        self.assertEqual(self.kinds([(0, -1, "N0"), (1, 0, "N3"), (2, 1, "N1")], ["root", "ok", "pre"]),
                         [("contract", ["N1", "N3"])])

    def test_every_call_kept_its_contract(self):
        self.assertEqual(self.kinds([(0, -1, "N0"), (1, 0, "N1"), (2, 0, "N3")], ["root", "ok", "ok"]),
                         [("contract", ["N1", "N3"])])
        self.assertEqual(self.kinds([(0, -1, "N0"), (1, 0, "N1"), (2, 0, "N3")], ["root", "ok", "unknown:?"]),
                         [("unknown", ["N1", "N3"])])

    def test_targets(self):
        t = {"nodes": {
            "N0": {"parent": None, "status": "frozen", "interface": ["p.S.r()V"], "impl": {"kind": "old"},
                   "glue": {"classes": ["p.Api", "p.M"]}},
            "N1": {"parent": "N0", "status": "leaf", "interface": ["p.M.find(I)I"], "impl": {"kind": "leaf", "classes": ["p.Cs"]}},
            "N2": {"parent": "N0", "status": "open", "interface": ["p.R.go()V"], "impl": {"kind": "old"}},
            "N3": {"parent": "N0", "status": "withdrawn", "interface": ["p.X.y()V"], "impl": {"kind": "old"}}}}
        got = self.ex.targets(t)
        self.assertIn(("N1", "leaf", "p.Cs", "find(I)I", "p.M.find(I)I"), got)
        self.assertIn(("N2", "old", "p.R", "go()V", "p.R.go()V"), got)
        self.assertIn(("N0", "split", "p.S", "r()V", "p.S.r()V"), got)
        self.assertIn(("-", "owner", "p.M", "-", "-"), got)
        self.assertFalse([x for x in got if x[0] == "N3"])


class Observers(unittest.TestCase):
    """A returned object of a boundary type is seen through the boundary's observers, so two
    versions with different fields compare equal when every observation agrees (§5.6)."""
    def test_two_representations_observed_alike(self):
        import subprocess
        import tempfile
        d = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, d, True)
        outs = []
        for name, body in (("a", "final int n, m; Frac(int n, int m) { this.n = n; this.m = m; }"
                                  " public int num() { return n; } public int den() { return m; }"),
                           ("b", "final long packed; Frac(int n, int m) { packed = ((long) n << 32) | (m & 0xffffffffL); }"
                                  " public int num() { return (int) (packed >> 32); } public int den() { return (int) packed; }")):
            src = os.path.join(d, name, "src", "q")
            os.makedirs(src)
            with open(os.path.join(src, "Frac.java"), "w") as f:
                f.write("package q; public final class Frac { " + body +
                        " public static Frac half(int k) { return new Frac(k, 2 * k); } }")
            out = os.path.join(d, name, "out")
            subprocess.run(["javac", "-d", out, os.path.join(src, "Frac.java")], check=True, capture_output=True)
            outs.append(out)
        cache = os.path.join(d, "cache")
        cases = [["c0", "q.Frac.half(I)Lq/Frac;", "I3"]]
        obs = ["q.Frac.num()I", "q.Frac.den()I"]
        a = hotspot.run_cases(cache, [outs[0]], cases, observers=obs)
        b = hotspot.run_cases(cache, [outs[1]], cases, observers=obs)
        self.assertEqual(a["c0"][1], "Oq.Frac{I3,I6}")
        self.assertEqual(hotspot.compare(cases, a, b)["status"], "same")
        self.assertTrue(hotspot.run_cases(cache, [outs[0]], cases)["c0"][1].startswith("?"))   # unobserved: unencodable


class Capabilities(unittest.TestCase):
    """capabilities.json is well formed: every probe can run, every gate names known ones."""
    def test_manifest(self):
        import re
        from architect import jvm2lean
        m = jvm2lean.manifest()
        for name, cap in m["capabilities"].items():
            p = cap["probe"]
            self.assertIn(p["kind"], ("tool", "checkout", "pinned_jdk", "file", "glob", "lean_symbol", "grep", "missing", "model_jdk"), name)
            for rx in p.get("all", [p["regex"]] if "regex" in p else []):
                re.compile(rx)
        for gate, need in m["gates"].items():
            self.assertTrue(set(need) <= set(m["capabilities"]), gate)

    def test_probes_on_a_fake_checkout(self):
        import tempfile
        from architect import jvm2lean
        d = tempfile.mkdtemp()
        os.makedirs(os.path.join(d, "JVM"))
        with open(os.path.join(d, "JVM", "Facts.lean"), "w") as f:
            f.write("structure HasGlue (Q : Program) : Prop where\n")
        caps = jvm2lean.capabilities(d)
        self.assertTrue(caps["blocksim_any_program"]["ok"])
        self.assertFalse(caps["traced_run"]["ok"])
        self.assertFalse(caps["composition_instance_methods"]["ok"])      # not delivered yet
        os.makedirs(os.path.join(d, "Specs"))
        with open(os.path.join(d, "Specs", "S.lean"), "w") as f:
            f.write("theorem indexOf_units : True := trivial\n")
        jvm2lean.capabilities.cache_clear()
        self.assertFalse(jvm2lean.capabilities(d)["jdk_loop_lemmas"]["ok"])    # every lemma must be there
        with open(os.path.join(d, "Specs", "S.lean"), "a") as f:
            f.write("theorem regionMatches_runs : True := trivial\ntheorem sb_append : True := trivial\n")
        jvm2lean.capabilities.cache_clear()
        self.assertTrue(jvm2lean.capabilities(d)["jdk_loop_lemmas"]["ok"])


class DownloadRetry(unittest.TestCase):
    def test_rate_limits_wait_longer(self):
        import urllib.error
        from architect import hotspot
        e = urllib.error.HTTPError("u", 429, "Too Many Requests", {"Retry-After": "90"}, None)
        self.assertEqual(hotspot._retry_delay(e, 0), 90)
        e = urllib.error.HTTPError("u", 429, "Too Many Requests", {}, None)
        self.assertEqual([hotspot._retry_delay(e, a) for a in range(4)], [30, 60, 120, 240])
        e = urllib.error.HTTPError("u", 503, "Unavailable", {"Retry-After": "9999"}, None)
        self.assertEqual(hotspot._retry_delay(e, 0), 300)
        self.assertEqual(hotspot._retry_delay(OSError("reset"), 3), 8)


class PoolIndices(unittest.TestCase):
    def test_padding_after_pool_indices_is_ignored(self):
        from architect import hotspot
        a = "8: getstatic     #99                 // Field X.F:I"
        b = "8: getstatic     #1234               // Field X.F:I"
        self.assertEqual(hotspot._strip_pool(a), hotspot._strip_pool(b))
        self.assertNotEqual(hotspot._strip_pool(a), hotspot._strip_pool("8: getstatic     #9 // Field X.G:I"))
        self.assertEqual(hotspot._strip_pool("3: invokeinterface #7,  1            // InterfaceMethod I.m:()V"),
                         hotspot._strip_pool("3: invokeinterface #1234,  1         // InterfaceMethod I.m:()V"))

    def test_offsets_shifted_by_ldc_w_are_ignored(self):
        """A larger constant pool turns ldc into ldc_w and moves every later offset; the
        method is the same. A changed instruction or branch target still differs."""
        from architect import hotspot
        a = ["0: ldc           #  // String x", "2: iload_0", "3: ifge          9",
             "6: iconst_1", "7: goto          10", "9: iconst_0", "10: ireturn"]
        b = ["0: ldc_w         #  // String x", "3: iload_0", "4: ifge          10",
             "7: iconst_1", "8: goto          11", "10: iconst_0", "11: ireturn"]
        canon = hotspot._canonical_offsets
        self.assertEqual(canon(a), canon(b))
        c = list(b); c[2] = "4: ifge          7"
        self.assertNotEqual(canon(a), canon(c))
        d = list(b); d[3] = "7: iconst_2"
        self.assertNotEqual(canon(a), canon(d))
        e = list(b); e[0] = "0: ldc_w         #  // String x  y"
        f = list(b); f[0] = "0: ldc_w         #  // String x y"
        self.assertNotEqual(canon(e), canon(f))      # whitespace inside a constant counts


class ListedMethods(unittest.TestCase):
    """What the parsers of javap's output call a method, on classes compiled here."""

    def build(self, src):
        d = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, d, True)
        os.makedirs(os.path.join(d, "p"))
        _put(os.path.join(d, "p", "A.java"), src)
        subprocess.run(["javac", "-g", "-d", d, os.path.join(d, "p", "A.java")], check=True, capture_output=True)
        return d

    def test_a_dollar_in_a_name_keeps_methods_apart(self):
        src = "package p; public class A { static int a$x(int i) { return %s; } static int b$x(int i) { return %s; } }"
        one, two = self.build(src % ("i", "Math.abs(i)")), self.build(src % ("i + 1", "Math.abs(i)"))
        a, b = hotspot.methods_code(one, "p.A"), hotspot.methods_code(two, "p.A")
        self.assertEqual(sorted(a), ["A()V", "a$x(I)I", "b$x(I)I"])
        self.assertEqual([m for m in a if a[m] != b[m]], ["a$x(I)I"])      # the change is seen, and where it is
        self.assertEqual({r[0] for r in hotspot.references(one, "p.A") if r[2] == "abs"}, {"b$x(I)I"})
        self.assertFalse([r for r in hotspot.references(one, "p.A", {"a$x(I)I"}) if r[2] == "abs"])

    def test_constructors_keep_their_simple_name(self):
        d = self.build("package p; public class A { A(int i) { } static class B$C { B$C(long j) { } } }")
        self.assertEqual(list(hotspot.methods_code(d, "p.A")), ["A(I)V"])
        self.assertEqual(list(hotspot.methods_code(d, "p.A$B$C")), ["C(J)V"])

    def test_line_ranges(self):
        """Read on any JDK: javap 25 refuses -l without -c."""
        from architect import assemble, concerns
        d = self.build("package p;\npublic class A {\n  static int k = 1;\n  static int f(int x) {\n    if (x > 0)\n"
                       "      return 1;\n    return 2;\n  }\n  native int n();\n}\n")
        self.assertEqual(assemble.line_ranges(d, "p.A"), {"<init>()V": (2, 2), "f(I)I": (5, 7), "<clinit>()V": (3, 3)})
        with self.assertRaises(concerns.ScanError):         # a failing javap is not an empty table
            assemble.line_ranges(d, "p.Gone")


class AnonymousClasses(unittest.TestCase):
    def test_renumbered_anonymous_classes_compare_by_code(self):
        """Dropping an anonymous class from one method renumbers those of later methods; their
        methods are unchanged. A method whose anonymous class does other things differs."""
        import subprocess, tempfile
        from architect import hotspot
        def build(m1, m2_body):
            d = tempfile.mkdtemp()
            src = ("package p; public class A {"
                   " public Runnable m1() { " + m1 + " }"
                   " public Runnable m2() { return new Runnable() { public void run() { " + m2_body + " } }; } }")
            os.makedirs(os.path.join(d, "p"))
            with open(os.path.join(d, "p", "A.java"), "w") as f:
                f.write(src)
            subprocess.run(["javac", "-d", d, os.path.join(d, "p", "A.java")], check=True, capture_output=True)
            return hotspot.methods_code(d, "p.A")
        a = build("return new Runnable() { public void run() { System.gc(); } };", "System.exit(1);")
        b = build("return null;", "System.exit(1);")
        c = build("return null;", "System.exit(2);")
        k = [m for m in a if m.startswith("m2")][0]
        self.assertEqual(a[k], b[k])
        self.assertNotEqual(a[k], c[k])
        nest = "return new Runnable() { public void run() { new Runnable() { public void run() { %s } }.run(); } };"
        d = build("return null;", nest.replace("return ", "") % "System.exit(1);")
        e = build("return null;", nest.replace("return ", "") % "System.exit(2);")
        self.assertNotEqual(d[k], e[k])               # a nested anonymous class's code counts
        f = build("return null;", "String s = \"p.A$1\";")
        g = build("return null;", "String s = \"p.A$2\";")
        self.assertNotEqual(f[k], g[k])               # a string constant is not a class reference


class LongArguments(unittest.TestCase):
    def test_long_cases_generate_and_decode(self):
        from architect import hotspot
        spec = {"domain": {"longs": [-(2 ** 63), 0, 2 ** 62]}, "samples_per_entry": 5,
                "entries": [{"sig": "p.C.of(JJ)Lp/F;", "args": ["long", "long"]}]}
        cases = hotspot.generate(spec, 1)
        self.assertEqual(len(cases), 5)
        for c in cases:
            self.assertTrue(all(a.startswith("J") for a in c[2:]))
            self.assertIn(hotspot.dec_value(c[2]), spec["domain"]["longs"])


class DoubleAndArrayArguments(unittest.TestCase):
    def test_doubles_and_arrays_reach_hotspot_bit_for_bit(self):
        from architect import hotspot
        cache = tempfile.mkdtemp(prefix="architect-harness-")
        self.addCleanup(shutil.rmtree, cache, True)
        neg0 = hotspot.enc_double("-0.0")
        cases = [["c0", "java.lang.Math.copySign(DD)D", hotspot.enc_double(2.5), neg0],
                 ["c1", "java.util.Arrays.copyOf([DI)[D", "VD{" + hotspot.enc_double("NaN") + "," + neg0 + "}", "I3"],
                 ["c2", "java.util.Arrays.deepToString([Ljava/lang/Object;)Ljava/lang/String;",
                  "V[D{VD{" + hotspot.enc_double(1) + "},VD{}}"],
                 ["c3", "java.lang.Boolean.logicalXor(ZZ)Z", "Z1", "Z0"],
                 ["c4", "java.math.BigInteger.gcd(Ljava/math/BigInteger;)Ljava/math/BigInteger;",
                  "G-123456789012345678901234567890", "G36"],
                 ["c5", "java.util.Arrays.asList([Ljava/lang/Object;)Ljava/util/List;", "VLjava/lang/Integer;{I2,I3}"]]
        res = hotspot.run_cases(cache, [], cases)
        self.assertEqual(hotspot.dec_value(res["c0"][1]), -2.5)
        self.assertEqual(res["c1"][1], "A3[D7ff8000000000000,D8000000000000000,D0]")    # raw bits, NaN and -0.0 kept
        self.assertEqual(hotspot.dec_value(res["c2"][1]), "[[1.0], []]")
        self.assertEqual(res["c3"][1], "Z1")
        self.assertEqual(res["c4"][1], "G18")                    # BigInteger by value, receiver first
        self.assertEqual(hotspot.dec_value(res["c4"][1]), 18)
        self.assertEqual(res["c5"][1], "Q2[I2,I3]")             # a list by its elements


class MutantThatDoesNotInitialize(unittest.TestCase):
    def test_it_fails_its_cases_and_other_harness_failures_still_raise(self):
        """A planted bug can stop a class from initializing, and with it the harness: the mutant
        is caught, not the check broken. For any other program and failure the error stays."""
        from architect import hotspot
        cache = tempfile.mkdtemp(prefix="architect-init-")
        self.addCleanup(shutil.rmtree, cache, True)
        outs = []
        for name, size in (("tree", "1"), ("mutant", "-1")):
            src, out = os.path.join(cache, name, "A.java"), os.path.join(cache, name, "o")
            os.makedirs(out)
            _put(src, "package t; public class A { static final int[] X = new int[%s];"
                      " public static int f(int i) { return i; } }" % size)
            subprocess.run(["javac", "-d", out, src], check=True)
            outs.append(out)
        cases = [["c0", "t.A.f(I)I", "I3"]]
        tree = hotspot.run_mutant(cache, outs[:1], cases)
        self.assertEqual(tree, hotspot.run_cases(cache, outs[:1], cases))
        now = hotspot.run_mutant(cache, outs[1:], cases)
        self.assertEqual(hotspot.compare(cases, tree, now)["status"], "differ")
        self.assertNotEqual(hotspot.summarize(cases, now, 1, "R1")["status"], "pass")
        with self.assertRaises(hotspot.InitError):
            hotspot.run_cases(cache, outs[1:], cases)
        with self.assertRaises(hotspot.GateError):          # no such class: not something a mutant does
            hotspot.run_mutant(cache, outs[:1], [["c0", "t.B.f(I)I", "I3"]])


def _put(path, text):
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)


class Growth(unittest.TestCase):
    def test_an_oracle_may_not_shadow_a_program_class(self):
        d = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, d, True)
        for root, rel in (("o", "examples/Check.class"), ("o", "org/x/Fraction.class"), ("p", "org/x/Fraction.class"),
                          ("h", "org/x/Exact.class")):
            os.makedirs(os.path.dirname(os.path.join(d, root, rel)), exist_ok=True)
            open(os.path.join(d, root, rel), "wb").close()
        self.assertEqual(hotspot.shadowing(os.path.join(d, "o"), [os.path.join(d, "p"), os.path.join(d, "h")]),
                         ["org.x.Fraction"])
        self.assertEqual(hotspot.shadowing(None, [d]), [])

    def test_a_stopped_run_does_not_grow(self):
        from unittest import mock
        from architect.state import Run
        d = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, d, True)
        _put(os.path.join(d, "run.json"), "{}")
        w = os.path.join(d, "W9")
        os.makedirs(w)
        _put(os.path.join(w, "wave.json"), '{"name": "W9"}')
        with mock.patch.object(machine, "roots_approved", return_value=(True, "")), \
                mock.patch.object(machine, "decide", return_value={"action": "budget", "why": "N0 spent"}):
            with self.assertRaises(machine.Rejected) as x:
                machine.grow(Run(d), w)
        self.assertEqual(x.exception.gate, "state")
        self.assertFalse(os.path.exists(os.path.join(d, "harvest")))


class SettledEntries(unittest.TestCase):
    """New code may call settled boundary entries (DESIGN.md §5.2a): which entries are
    settled, the code check, the scan stopping there, the grade cap and the withdrawal guard."""
    F, G, H, K, W, A, B, C = ("p.U.f(I)I", "p.U.g(I)I", "p.U.h(I)I", "p.U.k(I)I", "p.W.w(I)I", "p.U.a(I)I", "p.U.b(I)I",
                              "p.Q.c(I)I")
    ORIG = {
        "U.java": "package p; public class U { public static int f(int x) { return Old.g(x) * 2; } "
                  "public static int g(int x) { return Old.g(x); } public static int h(int x) { return Old.g(x) + 1; } "
                  "public static int a(int x) { return x; } public static int b(int x) { return x; } "
                  "public int k(int x) { return x; } }",
        "Old.java": "package p; public class Old { static int cnt; public static int g(int x) { cnt++; return x; } "
                    "public static int init() { return 1; } }",
        "Q.java": "package p; public class Q { static final int[] T = new int[Old.init()]; "
                  "public static int c(int x) { return x; } }",
        "W.java": "package p; public class W { public static int w(int x) { return x; } }",
    }
    # the hybrid: f and h are new (h calls the settled f), g still runs old code, a and b call each
    # other and a also old code, Q.c is new but loading Q runs Old.init
    HYB = dict(ORIG, **{
        "U.java": "package p; public class U { public static int f(int x) { return UImpl.f(x); } "
                  "public static int g(int x) { return Old.g(x); } public static int h(int x) { return f(x) + 1; } "
                  "public static int a(int x) { return b(x) + Old.g(x); } public static int b(int x) { return a(x); } "
                  "public int k(int x) { return x; } }",
        "Q.java": "package p; public class Q { static final int[] T = new int[Old.init()]; "
                  "public static int c(int x) { return UImpl.f(x); } }",
        "UImpl.java": "package p; public final class UImpl { public static int f(int x) { return 2 * x; } }",
        "Leaf.java": "package p; public final class Leaf { public static int run(int x) { return U.f(x) + U.h(x); } "
                     "public static int bad(int x) { return U.g(x) + new U().k(x); } }",
    })

    def setUp(self):
        self.tmp = tempfile.mkdtemp(prefix="architect-settled-")
        d = self.tmp
        canon.dump(os.path.join(d, "run.json"), {"seed": 1})
        ents = [self.F, self.G, self.H, self.K, self.W, self.A, self.B, self.C]
        canon.dump(os.path.join(d, "boundary.json"), {"entries": ents, "exceptions": [], "types": ["p.U"]})
        canon.dump(os.path.join(d, "roots.lock"), {"statements": {
            "R1": {"entries": [e for e in ents if e != self.W]}, "R2": {"entries": [self.W]}}})
        leaf = {"kind": "leaf", "classes": ["p.UImpl"], "sources": []}
        old = {"kind": "old", "classes": [], "sources": []}
        n1 = [self.F, self.G, self.H, self.K, self.A, self.B, self.C]
        rw = {"p.U": {"public static int f(int x)": "", "public static int h(int x)": "",
                      "public static int a(int x)": "", "public static int b(int x)": ""},
              "p.Q": {"public static int c(int x)": ""}}
        self.tree = {"format": machine.STATE_FORMAT, "hybrid": 3, "nodes": {
            "N0": {"parent": None, "status": "frozen", "interface": ents, "impl": old,
                   "glue": {"classes": [], "sources": []}, "split": {"children": ["N1", "N3", "N5"]}, "contract": {}},
            "N1": {"parent": "N0", "status": "frozen", "interface": n1, "impl": old,
                   "glue": {"classes": [], "sources": [], "rewrites": rw}, "split": {"children": ["N2"]}, "contract": {}},
            "N2": {"parent": "N1", "status": "leaf", "interface": ["p.UImpl.f(I)I"], "impl": leaf, "contract": {}},
            "N3": {"parent": "N0", "status": "open", "interface": [], "impl": old, "contract": {}},
            "N5": {"parent": "N0", "status": "frozen", "interface": [self.W], "impl": old,
                   "glue": {"classes": [], "sources": []}, "split": {"children": ["N6"]}, "contract": {}},
            "N6": {"parent": "N5", "status": "open", "interface": ["p.WImpl.w(I)I"], "impl": old, "contract": {}}}}
        canon.dump(os.path.join(d, "tree.lock"), self.tree)
        self.run_ = machine.Run(d)

    def tearDown(self):
        shutil.rmtree(self.tmp, ignore_errors=True)

    def test_candidates_by_the_tree(self):
        self.assertTrue(machine.closed(self.tree, "N1"))
        self.assertFalse(machine.closed(self.tree, "N0"))      # N3 is open below it
        self.assertFalse(machine.closed(self.tree, "N5"))      # N6 is open below it
        c = machine.settled_candidates(self.run_, self.tree, "N3")
        self.assertEqual({e: v["node"] for e, v in c.items()},
                         {e: "N1" for e in (self.F, self.G, self.H, self.K, self.A, self.B, self.C)})
        self.assertEqual(c[self.F]["roots"], ["R1"])
        # never an entry of the caller's own ancestors or descendants: that would be a cycle
        self.assertEqual(machine.settled_candidates(self.run_, self.tree, "N2"), {})
        # an entry no root statement names is not pinned, so not callable
        canon.dump(self.run_.p("roots.lock"), {"statements": {"R1": {"entries": [self.F]}}})
        self.assertEqual(list(machine.settled_candidates(self.run_, self.tree, "N3")), [self.F])

    def _compile(self, files, out, cp=None):
        src = os.path.join(self.tmp, os.path.basename(out) + "-src", "p")
        os.makedirs(src)
        for n, t in files.items():
            with open(os.path.join(src, n), "w") as f:
                f.write(t)
        subprocess.run(["javac", "-d", out] + (["-cp", cp] if cp else []) + [os.path.join(src, n) for n in files],
                       check=True, capture_output=True)
        return os.path.dirname(src)

    def _classes(self):
        orig = os.path.join(self.tmp, "orig")
        srcs = self._compile(self.ORIG, orig)
        jar = os.path.join(self.tmp, "orig.jar")
        subprocess.run(["jar", "cf", jar, "-C", orig, "."], check=True, capture_output=True)
        hyb = os.path.join(self.tmp, "hybrid")
        self._compile({k: v for k, v in self.HYB.items() if k not in ("Old.java", "W.java")}, hyb, cp=jar)
        return hyb, {"jar": jar, "sources": srcs, "classes": orig}

    def test_code_check_and_leaf_references(self):
        classes, ins = self._classes()
        self.assertIn(("run(I)I", "p.U", "f(I)I", "invokestatic"), hotspot.references(classes, "p.Leaf", typed=True))
        cand = machine.settled_candidates(self.run_, self.tree, "N3")
        for order in ([self.A, self.B], [self.B, self.A]):
            check = machine._entry_check(self.run_, ins, self.tree, classes, cand)
            got = {e: check(*gates.method_key(e)) for e in order}
            self.assertIn("cycle", got[self.B])          # whatever the order: b -> a -> Old.g is old code
            self.assertIsNotNone(got[self.A])
        check = machine._entry_check(self.run_, ins, self.tree, classes, cand)
        self.assertIsNone(check("p.U", "f(I)I"))
        self.assertIsNone(check("p.U", "h(I)I"))                # calls only the settled f
        self.assertIn("original", check("p.U", "g(I)I"))        # no glue rewrote it: old code
        self.assertIn("not a settled", check("p.U", "z(I)I"))
        self.assertIn("loading its class runs old code", check("p.Q", "c(I)I"))
        r = gates.references_only(self.run_.cache, classes, ["p.Leaf"], {"p.Leaf"}, methods={"p.Leaf": {"run(I)I"}},
                                  what="a leaf", entry=check)
        self.assertEqual((r["status"], r["uses"]), ("pass", [self.F, self.H]))
        r = gates.references_only(self.run_.cache, classes, ["p.Leaf"], {"p.Leaf"}, methods={"p.Leaf": {"bad(I)I"}},
                                  what="a leaf", entry=check)
        self.assertEqual(r["status"], "fail")
        self.assertTrue(any("p.U.g(I)I" in v for v in r["violations"]))       # not new code
        self.assertTrue(any("refers to p.U" in v for v in r["violations"]))   # an instance call: not admitted
        # without the callback nothing changes: a leaf may not call U at all
        r = gates.references_only(self.run_.cache, classes, ["p.Leaf"], {"p.Leaf"}, methods={"p.Leaf": {"run(I)I"}},
                                  what="a leaf")
        self.assertEqual((r["status"], r["uses"]), ("fail", []))
        # an entry rewritten by glue outside the settling node's subtree is not settled
        t = canon.json.loads(canon.json.dumps(self.tree))
        t["nodes"]["N5"]["glue"]["rewrites"] = {"p.U": {"public static int f(int x)": ""}}
        check = machine._entry_check(self.run_, ins, t, classes, cand)
        self.assertIn("not rewritten by the glue of N1's subtree alone", check("p.U", "f(I)I"))

    def test_scan_stops_at_a_settled_entry(self):
        classes, ins = self._classes()
        ix = dict(concerns.index(os.path.join(self.tmp, "cache"), ins["classes"]))
        ix.update(concerns.index(os.path.join(self.tmp, "cache"), classes))
        self.assertIn("static:p.Old.cnt", concerns.scan(ix, {"p.Leaf.bad(I)I"})["concerns"])
        s = concerns.scan(ix, {"p.Leaf.bad(I)I"}, stop={self.G})
        self.assertNotIn("static:p.Old.cnt", s["concerns"])
        self.assertEqual(s["uses"], [self.G])
        self.assertNotIn("uses", concerns.scan(ix, {"p.Leaf.run(I)I"}))     # unchanged when nothing stops it

    def gl(self, sub="G2", root_gates=None, own_lean="proved"):
        def gates_of(g):
            return {"G1": {"hotspot": "pass"}, "G2": {"hotspot": "pass", "model": "agree"},
                    "G4": {"lean": "proved"}}[g]
        return {"retired": {}, "obligations": {
            "composition:N1:a": {"node": "N1", "kind": "composition", "grade": sub, "gates": gates_of(sub)},
            "contract:N2:b": {"node": "N2", "kind": "contract", "grade": sub, "gates": gates_of(sub)},
            "root:R1": {"node": "N0", "kind": "root", "grade": "G1", "gates": root_gates or {"hotspot": "pass"}},
            "contract:N4:c": {"node": "N4", "kind": "contract", "grade": "G4", "gates": {"lean": own_lean},
                              "uses": {self.F: {"node": "N1", "relies_on": ["composition:N1:a", "contract:N2:b",
                                                                              "root:R1"]}}}}}

    def test_caller_is_capped_by_its_callee(self):
        # a caller proved for all inputs is still no better than the entry it relies on
        self.assertEqual(machine.regrade(self.gl("G2"))["contract:N4:c"], "G2")
        self.assertEqual(machine.regrade(self.gl("G1"))["contract:N4:c"], "G1")
        # the entry's roots proved end to end are evidence for it too (the better of the two)
        self.assertEqual(machine.regrade(self.gl("G1", {"lean": "proved"}))["contract:N4:c"], "G4")
        # and a caller is never raised above its own evidence
        self.assertEqual(machine.regrade(self.gl("G2", own_lean=None))["contract:N4:c"], "G1")
        # evidence the obligation names but grades.lock lacks counts as G1
        g = self.gl("G2")
        del g["obligations"]["contract:N2:b"]
        self.assertEqual(machine.regrade(g)["contract:N4:c"], "G1")

    def test_withdrawal_may_not_unsettle_a_used_entry(self):
        t = self.tree
        t["nodes"]["N3"].update(status="leaf", impl={"kind": "leaf", "classes": ["p.Leaf"], "sources": [],
                                                     "uses": {self.F: "N1"}})
        canon.dump(self.run_.p("tree.lock"), t)
        with self.assertRaises(machine.Rejected) as e:
            machine._withdraw(self.run_, "N1", "climb")
        self.assertEqual(e.exception.gate, "uses")
        self.assertIn("N3 calls p.U.f(I)I", e.exception.detail)
        # the same for a withdrawal below the settling node (N2 under N1)
        t["nodes"]["N2"]["status"] = "frozen"
        t["nodes"]["N2"].update(glue={"classes": [], "sources": []}, split={"children": ["N7"]})
        t["nodes"]["N7"] = {"parent": "N2", "status": "leaf", "interface": [], "contract": {},
                            "impl": {"kind": "leaf", "classes": ["p.UImpl"], "sources": []}}
        canon.dump(self.run_.p("tree.lock"), t)
        with self.assertRaises(machine.Rejected) as e:
            machine._withdraw(self.run_, "N2", "revisit")
        self.assertIn("N3 calls p.U.f(I)I", e.exception.detail)


class GithubMergeGate(unittest.TestCase):
    def setUp(self):
        import subprocess
        self.d = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, self.d, True)
        self.git = lambda *a: subprocess.run(["git", "-C", self.d, "-c", "user.name=t", "-c", "user.email=t@example.invalid",
                                              "-c", "commit.gpgsign=false", *a], check=True, capture_output=True, text=True).stdout
        self.git("init", "-q")
        self.git("remote", "add", "origin", "https://github.com/o/r.git")
        _put(os.path.join(self.d, "run.json"), "{}")
        self.git("add", "-A")
        self.git("commit", "-q", "-m", "setup")
        self.commit_roots("{}")

    def commit_roots(self, text, extra=None):
        _put(os.path.join(self.d, "roots.lock"), text)
        if extra:
            _put(os.path.join(self.d, extra), text)
        self.git("add", "-A")
        self.git("commit", "-q", "-m", "approve")
        self.sha = self.git("rev-parse", "HEAD").strip()

    def answers(self, **over):
        a = {
            "commit": {"commit": {"verification": {"verified": True, "reason": "valid"}}, "committer": {"login": "web-flow"}},
            "pulls": [{"number": 7, "merged_at": "2026-12-03T00:00:00Z", "merge_commit_sha": self.sha}],
            "pr": {"number": 7, "base": {"ref": "main"}, "head": {"sha": "f" * 40}, "commits": 1, "merged_by": {"login": "person"}},
            "repo": {"default_branch": "main"},
            "files": [{"filename": "roots.lock"}],
        }
        a.update(over)
        return a

    def gate(self, **over):
        from unittest import mock
        from architect import gates
        a = self.answers(**over)
        table = {f"repos/o/r/commits/{self.sha}": a["commit"], f"repos/o/r/commits/{self.sha}/pulls": a["pulls"],
                 "repos/o/r/pulls/7": a["pr"], "repos/o/r": a["repo"], "repos/o/r/pulls/7/files?per_page=100": a["files"]}
        with mock.patch.object(gates, "_gh_api", lambda p: (table.get(p), None if table.get(p) is not None else "unreachable")), \
                mock.patch.dict(os.environ, {"GITHUB_REPOSITORY": "o/r"}):     # CI sets it to the real repository
            return gates.github_merge_gate(self.d, os.path.join(self.d, "roots.lock"))

    def test_a_squash_merge_of_a_one_commit_pr_into_the_default_branch_passes(self):
        ok, why = self.gate()
        self.assertTrue(ok, why)
        self.assertIn("#7 by person", why)

    def test_each_missing_condition_fails(self):
        bad = {
            "unverified": {"commit": {"commit": {"verification": {"verified": False, "reason": "unsigned"}}, "committer": {"login": "web-flow"}}},
            "not web-flow": {"commit": {"commit": {"verification": {"verified": True, "reason": "valid"}}, "committer": {"login": "someone"}}},
            "no pr": {"pulls": []},
            "other merge commit": {"pulls": [{"number": 7, "merged_at": "x", "merge_commit_sha": "0" * 40}]},
            "not merged": {"pulls": [{"number": 7, "merged_at": None, "merge_commit_sha": self.sha}]},
            "other base": {"pr": {"number": 7, "base": {"ref": "side"}, "head": {"sha": "f" * 40}, "commits": 1}},
            "fast-forwarded head": {"pr": {"number": 7, "base": {"ref": "main"}, "head": {"sha": self.sha}, "commits": 1}},
            "pr touches more": {"files": [{"filename": "roots.lock"}, {"filename": "boundary.json"}]},
            "github unreachable": {"repo": None},
        }
        for name, over in bad.items():
            ok, why = self.gate(**over)
            self.assertFalse(ok, f"{name}: {why}")

    def test_a_commit_touching_more_than_the_gate_fails(self):
        self.commit_roots("{ }", extra="boundary.json")
        ok, why = self.gate()
        self.assertFalse(ok)
        self.assertIn("outside", why)

    def test_repository_of_a_remote(self):
        from architect.gates import github_repo_of
        for url in ["https://github.com/o/r.git", "https://github.com/o/r/", "https://GitHub.com/o/r", "git@github.com:o/r.git",
                    "ssh://git@github.com:22/o/r.git", "http://local_proxy@127.0.0.1:4567/git/o/r"]:
            self.assertEqual(github_repo_of(url), "o/r", url)
        for url in ["https://gitlab.com/git/o/r", "https://evil.example/github.com/x/y", "https://example.com/git/o/r"]:
            self.assertIsNone(github_repo_of(url), url)

    def switch_policy(self, with_roots=False):
        import json as _json
        _put(os.path.join(self.d, "run.json"), _json.dumps({"human_gate": "github-merge"}))
        if with_roots:
            _put(os.path.join(self.d, "roots.lock"), _json.dumps({"approval": {"by": "p"}}))
        self.git("add", "-A")
        self.git("commit", "-q", "-m", "switch")
        return self.git("rev-parse", "HEAD").strip()

    def policy_problems(self, signed_sha=None):
        from unittest import mock
        from architect import gates, verify
        from architect.state import Run
        real = gates._last_gate_commit

        def fake_signed(repo_dir, path, kind="roots", at=None):
            sha, _, why = real(repo_dir, path, kind, at)
            if sha is None:
                return False, why
            return (sha == signed_sha, "no good signature")
        with mock.patch.object(gates, "git_human_gate", fake_signed), \
                mock.patch.object(gates, "github_merge_gate", lambda *a, **k: (True, "a merge")):
            return verify._gate_policy(Run(self.d))

    def test_switching_to_the_weak_gate_needs_a_signed_commit_not_a_merge(self):
        self.switch_policy(with_roots=True)
        probs = self.policy_problems()                 # a GitHub merge would pass; it does not count here
        self.assertEqual(len(probs), 1)
        self.assertIn("without a signed commit", probs[0])

    def test_a_signed_switch_passes_and_is_found_from_history(self):
        sha = self.switch_policy(with_roots=True)
        self.assertEqual(self.policy_problems(signed_sha=sha), [])
        import json as _json
        _put(os.path.join(self.d, "run.json"), _json.dumps({"human_gate": "github-merge", "seed": 1}))
        self.git("add", "-A")
        self.git("commit", "-q", "-m", "later")
        self.assertEqual(self.policy_problems(signed_sha=sha), [])

    def test_a_merge_that_restores_the_weak_gate_is_not_hidden(self):
        import json as _json
        signed = self.switch_policy()
        self.git("checkout", "-q", "-b", "side")
        _put(os.path.join(self.d, "other.txt"), "x")
        self.git("add", "-A")
        self.git("commit", "-q", "-m", "side work")
        self.git("checkout", "-q", "-")
        _put(os.path.join(self.d, "run.json"), _json.dumps({"human_gate": "signed-commit"}))
        self.git("add", "-A")
        self.git("commit", "-q", "-m", "the person reverts")
        self.git("merge", "-q", "--no-edit", "-s", "recursive", "-X", "theirs", "side")
        # take side's run.json (the weak policy) in the merge
        self.git("checkout", "side", "--", "run.json")
        self.git("commit", "-q", "--amend", "--no-edit")
        probs = self.policy_problems(signed_sha=signed)
        self.assertEqual(len(probs), 1, probs)

    def test_the_gate_kinds_allow_the_switch_and_the_approval_in_one_commit(self):
        from architect.gates import outside_gate
        self.assertEqual(outside_gate(["run.json", "roots.lock"], ".", "gate-policy"), [])
        self.assertEqual(outside_gate(["run.json", "roots.lock"], ".", "roots"), [])
        self.assertEqual(outside_gate(["boundary.json"], ".", "roots"), ["boundary.json"])


if __name__ == "__main__":
    unittest.main()


class Architecture(unittest.TestCase):
    """architecture.py on small compiled classes: complexity from javap, the rules, the
    closures and the ratchet."""

    def _compile(self, d, sources, cp=None):
        src = os.path.join(d, "src")
        out = os.path.join(d, "classes")
        os.makedirs(out, exist_ok=True)
        files = []
        for name, text in sources.items():
            p = os.path.join(src, name.replace(".", os.sep) + ".java")
            os.makedirs(os.path.dirname(p), exist_ok=True)
            with open(p, "w") as f:
                f.write(text)
            files.append(p)
        subprocess.run(["javac", "-nowarn", "-d", out] + (["-cp", cp] if cp else []) + files, check=True, capture_output=True)
        return out

    def setUp(self):
        self.d = tempfile.mkdtemp(prefix="architecture-test-")
        self.cache = os.path.join(self.d, "cache")

    def tearDown(self):
        shutil.rmtree(self.d, ignore_errors=True)

    def test_cyclomatic_complexity(self):
        from architect import architecture
        out = self._compile(self.d, {"p.A": """package p;
public class A {
  public static int f(int x) { if (x > 0 && x < 9) return 1; return 0; }
  public static int g(int x) { switch (x) { case 1: return 1; case 2: return 2; case 7: return 3; default: return 0; } }
  public static int h(int x) { try { return 10 / x; } catch (ArithmeticException e) { return 0; } }
  public static int k(int x) { return x + 1; }
}"""})
        cc = architecture.cc_index(self.cache, out)["p.A"]
        self.assertEqual(cc["f(I)I"][0], 3)       # two conditions
        self.assertEqual(cc["g(I)I"][0], 4)       # three cases
        self.assertEqual(cc["h(I)I"][0], 2)       # one handler
        self.assertEqual(cc["k(I)I"][0], 1)
        self.assertEqual(architecture.cc_index(self.cache, out)["p.A"], cc)    # from the cache

    def test_sccs(self):
        from architect import architecture
        g = {"a": {"b"}, "b": {"c"}, "c": {"a", "d"}, "d": set(), "e": {"e"}}
        self.assertEqual(architecture._sccs(g), [["a", "b", "c"]])

    def _model(self, orig, hyb, tree):
        from architect import architecture
        o = self._compile(os.path.join(self.d, "o"), orig)
        h = self._compile(os.path.join(self.d, "h"), hyb) if hyb else None
        return architecture.Model(self.cache, o, h, tree), o, h

    def _tree(self, **nodes):
        t = {"nodes": {}}
        for nid, (parent, glue, rewrites, impl, iface) in nodes.items():
            t["nodes"][nid] = {"parent": parent, "status": "frozen" if glue is not None else "leaf",
                               "glue": {"classes": glue or [], "rewrites": {c: {} for c in rewrites}},
                               "impl": {"kind": "direct" if impl else "old", "classes": impl},
                               "interface": iface}
        return t

    ORIG = {"p.Api": """package p;
public class Api {
  public static int f(int x) { if (x > 0) return Help.twice(x); return Help.neg(x); }
  public static int g(int x) { return x; }
}""", "p.Help": """package p;
public class Help {
  static int twice(int x) { if (x > 100) return 0; return 2 * x; }
  static int neg(int x) { if (x < -100) return 0; return -x; }
}"""}

    def test_layering_and_cycles_and_costs(self):
        from architect import architecture
        good = {"p.Api": """package p;
public class Api {
  public static int f(int x) { return Leaf.f(x); }
  public static int g(int x) { return x; }
}""", "p.Leaf": """package p;
public class Leaf { public static int f(int x) { return x > 0 ? 2 * x : -x; } }"""}
        tree = self._tree(N0=(None, [], ["p.Api"], [], ["p.Api.f(I)I", "p.Api.g(I)I"]),
                          N1=("N0", None, [], ["p.Leaf"], ["p.Leaf.f(I)I"]))
        m, o, h = self._model(self.ORIG, good, tree)
        self.assertEqual(architecture.layering(m), [])
        self.assertEqual(architecture.node_cycles(m), [])
        self.assertEqual(m.changed["p.Api"], {"f(I)I"})
        per = architecture.measure_entries(m, ["p.Api.f(I)I", "p.Api.g(I)I"])
        self.assertTrue(per["p.Api.f(I)I"]["refactored"])
        self.assertFalse(per["p.Api.g(I)I"]["refactored"])
        self.assertLess(per["p.Api.f(I)I"]["now"]["cost"], per["p.Api.f(I)I"]["original"]["cost"])
        # a sibling's leaf using another sibling's class breaks layering, and both ways a cycle
        bad = dict(good)
        bad["p.Leaf"] = """package p;
public class Leaf { public static int f(int x) { return Other.f(x); } }"""
        bad["p.Other"] = """package p;
public class Other { public static int f(int x) { return x == 0 ? Leaf.f(1) : x; } }"""
        tree2 = self._tree(N0=(None, [], ["p.Api"], [], ["p.Api.f(I)I", "p.Api.g(I)I"]),
                           N1=("N0", None, [], ["p.Leaf"], ["p.Leaf.f(I)I"]),
                           N2=("N0", None, [], ["p.Other"], ["p.Other.f(I)I"]))
        m2, _, _ = self._model(self.ORIG, bad, tree2)
        self.assertTrue(any("N1's p.Leaf uses p.Other" in v for v in architecture.layering(m2)))
        self.assertEqual(len(architecture.node_cycles(m2)), 1)

    def test_ratchet_blocks_a_costlier_step_on_a_refactored_entry(self):
        from architect import architecture
        leaf = {"p.Api": """package p;
public class Api {
  public static int f(int x) { return Leaf.f(x); }
  public static int g(int x) { return x; }
}""", "p.Leaf": """package p;
public class Leaf { public static int f(int x) { return x > 0 ? 2 * x : -x; } }"""}
        worse = dict(leaf)
        worse["p.Leaf"] = """package p;
public class Leaf { public static int f(int x) { if (x == 5) return 10; if (x == 6) return 12; return x > 0 ? 2 * x : -x; } }"""
        tree = self._tree(N0=(None, [], ["p.Api"], [], ["p.Api.f(I)I", "p.Api.g(I)I"]),
                          N1=("N0", None, [], ["p.Leaf"], ["p.Leaf.f(I)I"]))
        o = self._compile(os.path.join(self.d, "o"), self.ORIG)
        a = self._compile(os.path.join(self.d, "a"), leaf)
        b = self._compile(os.path.join(self.d, "b"), worse)
        entries = ["p.Api.f(I)I", "p.Api.g(I)I"]
        first = architecture.gate(self.cache, o, None, {"nodes": {}}, a, tree, entries)
        self.assertEqual(first["status"], "pass")
        self.assertEqual(first["refactored_first_here"], 1)
        again = architecture.gate(self.cache, o, a, tree, b, tree, entries)
        self.assertEqual(again["status"], "fail")
        self.assertTrue(any("p.Api.f(I)I: cost rose" in v for v in again["violations"]))
        back = architecture.gate(self.cache, o, b, tree, a, tree, entries)
        self.assertEqual(back["status"], "pass")

    def test_the_second_edition_counts_decisions_not_methods(self):
        # §18.7: splitting a method into steps without a decision is not "costlier"; a new decision still is
        from architect import architecture, target
        def leaf(body):
            return {"p.Api": """package p;
public class Api {
  public static int f(int x) { return Leaf.f(x); }
  public static int g(int x) { return x; }
}""", "p.Leaf": "package p;\npublic class Leaf { " + body + " }"}
        one = leaf("public static int f(int x) { return x > 0 ? 2 * x : -x; }")
        split = leaf("""public static int f(int x) { return x > 0 ? up(x) : down(x); }
  private static int up(int x) { return two() * x; } private static int down(int x) { return minus(x); }
  private static int two() { return 2; } private static int minus(int x) { return -x; }""")
        worse = leaf("public static int f(int x) { " + " ".join(f"if (x == {i}) return {2 * i};" for i in range(5, 15)) +
                     " return x > 0 ? 2 * x : -x; }")
        tree = self._tree(N0=(None, [], ["p.Api"], [], ["p.Api.f(I)I", "p.Api.g(I)I"]),
                          N1=("N0", None, [], ["p.Leaf"], ["p.Leaf.f(I)I"]))
        o, a, b, c = (self._compile(os.path.join(self.d, n), s) for n, s in
                      (("o", self.ORIG), ("a", one), ("b", split), ("c", worse)))
        entries = ["p.Api.f(I)I", "p.Api.g(I)I"]
        limit = ("decisions+0.1", lambda cost: target.cost_limit(cost, 0.1))

        def gate(before, after, **k):
            return architecture.gate(self.cache, o, before, tree, after, tree, entries, **k)
        self.assertEqual(gate(a, b)["status"], "fail")                       # the first edition: five methods cost more than one
        r = gate(a, b, limit=limit)
        self.assertEqual((r["status"], r["cost"]), ("pass", [1, 1]))
        r = gate(a, c, limit=limit)
        self.assertEqual(r["status"], "fail")
        self.assertTrue(any("p.Api.f(I)I: cost rose" in v for v in r["violations"]))
        self.assertEqual(gate(a, c, limit=("panel", None))["status"], "pass")          # the third edition: the panel judges it

    def test_the_second_edition_of_a_target(self):
        from architect import target
        self.assertEqual([target.cost_limit(c, 0.1) for c in (0, 1, 3, 10, 11, 20)], [0, 2, 4, 11, 13, 22])
        one, two = target.normalized({"design_check": True}), target.normalized({"design_check": True, "rules": 2})
        self.assertEqual(one["rules"], 1)                                    # targets on record keep their rules
        self.assertEqual({k: one["budgets"][k] for k in target.JUDGED}, {k: "original" for k in target.JUDGED})
        self.assertEqual({k for k in target.GOALS if one["budgets"][k] != two["budgets"][k]}, set(target.JUDGED))
        three = target.normalized({"design_check": True, "rules": 3})       # §18.9: behaviour, API, modules, analyzers, panel
        self.assertEqual({k for k in target.GOALS if three["budgets"][k] is not None},
                         {"old_live_cc", "api_removed", "hooks_bypassed", "modules", "analyzer_findings", "api_unbound",
                          "thin_entries", "free_heavy", "design_panel"})
        self.assertEqual((target.unheld(two), target.unheld(three)), ((), ("analyzer_findings",)))
        self.assertEqual(target.normalized({"rules": 3, "budgets": {"max_cc": 9}})["budgets"]["max_cc"], 9)
        self.assertEqual(target.normalized({"rules": 2, "budgets": {"rfc_max": 9}})["budgets"]["rfc_max"], 9)
        self.assertTrue(target.validate({"rules": target.RULES + 1}) and target.validate({"rules": True}))
        self.assertEqual(target.normalized({"design_check": True, "rules": 4})["budgets"]["max_cc"], None)     # §18.12 keeps §18.9
        self.assertEqual(target.validate({"rules": 2}), [])
        original = {k: 10 for k in target.ORIGINAL_OK}
        self.assertTrue(target.looser(one, two, original))                   # a run keeps its edition
        self.assertEqual(target.looser(two, two, original), [])
        x, s = {"live_methods": 30}, {"live_cc": 100}
        self.assertEqual((target.live_cc(x, s, one), target.live_cc(x, s, two)), (100, 70))

    def test_what_nobody_outside_the_owned_files_sees_is_internal(self):
        from architect import architecture, concerns, machine, quality
        src = {"p.Api": """package p;
public class Api extends Base {
  static class Step { public int go() { return 1; } }
  public static class Shown { public int go() { return 2; } }
  public Runnable r() { return new Runnable() { public void run() { new Tokens(); } }; }
  int c() { return Inlined.LIMIT; }
}""", "p.Base": "package p;\nclass Base { public int inherited() { return 1; } }",
               "p.Tokens": "package p;\nclass Tokens { public int next() { return 1; } }",
               "p.Inlined": "package p;\nclass Inlined { static final int LIMIT = 7; }",
               "p.Shared": "package p;\nclass Shared { public static int s() { return 1; } }",
               "p.Seen": "package p;\nclass Seen { public int n; }",
               "p.Other": "package p;\npublic class Other { public int f() { return Shared.s() + Inlined.LIMIT; } }"}
        o = self._compile(os.path.join(self.d, "o"), src)
        sources = os.path.join(self.d, "sources")
        for c, text in src.items():
            os.makedirs(os.path.join(sources, "p"), exist_ok=True)
            with open(os.path.join(sources, c.replace(".", "/") + ".java"), "w") as f:
                f.write(text)
        ix, acc = concerns.index(self.cache, o), quality.class_access(self.cache, o)

        class R:
            def boundary(self):
                return {"entries": ["p.Api.r()Ljava/lang/Runnable;"], "observers": ["p.Seen.n:I"], "types": ["p.Seen"]}
        tops = {"p.Api", "p.Base", "p.Tokens", "p.Inlined", "p.Shared", "p.Seen"}
        self.assertNotIn("Inlined", str(architecture.class_refs(ix, "p.Other")))         # inlined: only the source tells
        # not Shown (public), Base (Api publishes what it inherits), Seen (the boundary), Shared and Inlined (Other uses them)
        self.assertEqual(machine._internal(R(), {"sources": sources}, ix, acc, ix, tops), {"p.Api$Step", "p.Api$1", "p.Tokens"})

    def test_ratchet_lets_a_first_refactoring_of_a_shared_helper_through(self):
        from architect import architecture
        step1 = {"p.Api": """package p;
public class Api {
  public static int f(int x) { return Leaf.f(x) + Help.neg(x); }
  public static int g(int x) { return x; }
}""", "p.Leaf": """package p;
public class Leaf { public static int f(int x) { return 2 * x; } }"""}
        step2 = dict(step1)
        step2["p.Help"] = """package p;
public class Help {
  static int twice(int x) { if (x > 100) return 0; return 2 * x; }
  static int neg(int x) { return Neg.of(x); }
}"""
        step2["p.Neg"] = """package p;
public class Neg { static int of(int x) { if (x < -100) return 0; if (x == 0) return 0; return -x; } }"""
        t1 = self._tree(N0=(None, [], ["p.Api"], [], ["p.Api.f(I)I", "p.Api.g(I)I"]),
                        N1=("N0", None, [], ["p.Leaf"], ["p.Leaf.f(I)I"]))
        t2 = self._tree(N0=(None, [], ["p.Api"], [], ["p.Api.f(I)I", "p.Api.g(I)I"]),
                        N1=("N0", None, [], ["p.Leaf"], ["p.Leaf.f(I)I"]),
                        N2=(None, [], ["p.Help"], [], ["p.Help.neg(I)I"]),
                        N3=("N2", None, [], ["p.Neg"], ["p.Neg.of(I)I"]))
        o = self._compile(os.path.join(self.d, "o"), self.ORIG)
        a = self._compile(os.path.join(self.d, "a"), step1, cp=o)
        b = self._compile(os.path.join(self.d, "b"), step2, cp=o)
        entries = ["p.Api.f(I)I", "p.Api.g(I)I"]
        r = architecture.gate(self.cache, o, a, t1, b, t2, entries)
        self.assertGreater(r["cost"][1], r["cost"][0])     # the entry got costlier ...
        self.assertEqual(r["status"], "pass")               # ... but only old code was replaced

    def test_renumbered_anonymous_classes_are_not_new_code(self):
        from architect import architecture
        orig = {"p.A": """package p;
public class A {
  public static int f() { Runnable r = new Runnable() { public void run() { System.out.println(1); } }; r.run(); return 1; }
  public static int g() { Runnable r = new Runnable() { public void run() { System.out.println(2); } }; r.run(); return 2; }
}"""}
        hyb = {"p.A": """package p;
public class A {
  public static int f() { return 1; }
  public static int g() { Runnable r = new Runnable() { public void run() { System.out.println(2); } }; r.run(); return 2; }
}"""}
        tree = self._tree(N0=(None, [], ["p.A"], [], ["p.A.f()I", "p.A.g()I"]))
        m, _, _ = self._model(orig, hyb, tree)
        self.assertEqual(m.changed["p.A"], {"f()I"})     # g's A$2 became A$1, same code
        self.assertEqual(m.new, set())


class Quality(unittest.TestCase):
    """quality.py and target.py on small compiled classes: the published API, dead code,
    forwarders, clones, LCOM4, and the target's rules (validation, only stricter, ratchet)."""
    _compile, setUp, tearDown = Architecture._compile, Architecture.setUp, Architecture.tearDown

    SRC = {
        "p.Api": """package p;
public class Api {
    private int a, b;
    public int sumA(int[] xs) { int s = 0; for (int x : xs) { if (x > 0) s += x; else s -= x; } a = s; return Help.twice(s); }
    public int sumB(int[] ys) { int t = 0; for (int y : ys) { if (y > 0) t += y; else t -= y; } a = t; return Help.twice(t); }
    public int getB() { return b; }
    protected int fwd(int x) { return Help.twice(x); }
    private int unused(int x) { return x > 3 ? x : -x; }
    int pass(int x) { return Help.twice(x); }
    public int usesPass(int x) { return pass(x) + 1; }
}""",
        "p.Help": """package p;
final class Help {
    static int twice(int x) { return x + x; }
    static int never(int x) { if (x > 1) return 1; return 0; }
}""",
        "p.Gone": """package p;
class Gone { int f() { return 1; } }""",
    }

    def test_measures(self):
        from architect import architecture, quality
        out = self._compile(self.d, self.SRC)
        ix = concerns.index(self.cache, out)
        cc = architecture.cc_index(self.cache, out)
        acc = quality.class_access(self.cache, out)
        m = quality.measure(ix, cc, lambda c: architecture._code(self.cache, out, c), acc)
        self.assertIn("p.Api.fwd(I)I", m["api_methods"])               # protected in a non-final class
        self.assertNotIn("p.Help.twice(I)I", m["api_methods"])         # Help is not public
        self.assertIn("p.Api.unused(I)I", m["dead_methods"])
        self.assertIn("p.Help.never(I)I", m["dead_methods"])
        self.assertIn("p.Gone", m["dead_classes"])
        self.assertEqual(m["forwarders"], ["p.Api.pass(I)I"])          # fwd is API, so not counted
        self.assertEqual(m["clones"], [["p.Api.sumA([I)I", "p.Api.sumB([I)I"]])
        self.assertEqual(m["lcom4"]["over_1"], ["p.Api"])               # getB shares nothing with the rest
        removed = quality.compare_api(m, dict(m, api_methods=[x for x in m["api_methods"] if "getB" not in x]))
        self.assertEqual(removed, ["p.Api.getB()I"])
        # a lambda body belongs to its method; a static helper with arithmetic is no forwarder
        d2 = os.path.join(self.d, "two")
        out2 = self._compile(d2, {"q.L": """package q;
public class L {
    private int x;
    public int f() { java.util.function.IntSupplier s = () -> helper("a", x); return s.getAsInt(); }
    static int helper(String s, int k) { return s.length() + k; }
    public Runnable g() { return () -> toString(); }
}"""})
        ix2 = concerns.index(self.cache, out2)
        m2 = quality.measure(ix2, architecture.cc_index(self.cache, out2),
                             lambda c: architecture._code(self.cache, out2, c), quality.class_access(self.cache, out2))
        self.assertEqual(m2["forwarders"], [])
        # an overridable hook the original's code called and the new code does not
        ix3 = {c: dict(v, methods={s: dict(mm, insns=[i for i in mm["insns"] if i[2] != "getB"])
                                   for s, mm in v["methods"].items()}) for c, v in ix.items()}
        ix["p.Api"]["methods"]["usesPass(I)I"]["insns"].append(["invokevirtual", "p.Api", "getB", "()I"])
        self.assertEqual(quality.bypassed_hooks(ix, ix3, m["api_methods"], acc), ["p.Api.getB()I"])

    def test_target_rules(self):
        from architect import target
        self.assertEqual(target.validate({}), [])
        self.assertTrue(target.validate({"budgets": {"nosuch": 1}}))
        self.assertTrue(target.validate({"modules": {"a": {"classes": ["x.*"], "may_use": ["b"]},
                                                     "b": {"classes": ["y.*"], "may_use": ["a"]}}}))   # a cycle
        self.assertTrue(target.validate({"drop_api": {"x.Y.z()V": ""}}))                         # no reason
        self.assertTrue(target.validate({"budgets": {"thin_entries": "original"}}))   # no original value
        self.assertTrue(target.validate({"modules": {"a": {"classes": ["x.*"], "may_use": "b"}, "b": {"classes": ["y"]}}}))
        orig = {"live_cc": 100, "max_cc": 10, "classes": 5, "forwarders": 1, "clone_groups": 0, "lcom4_over_1": 2}
        a = target.normalized({"budgets": {"live_cc": 100}, "rounds": 3})
        self.assertEqual(target.looser(a, target.normalized({"budgets": {"live_cc": 90}, "rounds": 3}), orig), [])
        self.assertTrue(target.looser(a, target.normalized({"budgets": {"live_cc": 110}, "rounds": 3}), orig))
        self.assertTrue(target.looser(a, target.normalized({"budgets": {"live_cc": 100}, "rounds": 3,
                                                            "keep_old": ["p.X"]}), orig))
        # "original" stands for the original's number: a large number is looser than it
        d = target.normalized({})
        self.assertTrue(target.looser(d, target.normalized({"budgets": {"live_cc": 100000}}), orig))
        self.assertTrue(target.looser(d, target.normalized({"budgets": {"max_cc": None}}), orig, first=True))
        self.assertEqual(target.looser(d, target.normalized({"budgets": {"live_cc": 80}, "keep_old": ["p.X"],
                                                             "rounds": 9}), orig, first=True), [])
        m1 = target.normalized({"modules": {"a": {"classes": ["x.A*"]}}})
        self.assertTrue(target.looser(m1, target.normalized({"modules": {"a": {"classes": ["*"]}}}), orig))
        self.assertTrue(target.unmatched({"unbound": {"*": "everything"}}, [f"x.Y.m{i}()V" for i in range(50)], []))
        self.assertTrue(target.unmatched({"drop_api": {"x.Z.q()V": "gone"}}, ["x.Y.m()V"], []))
        before = target.goals({"live_cc": (90, 100, []), "clone_groups": (2, 0, ["x"])})
        self.assertEqual(target.ratchet(before, target.goals({"live_cc": (95, 100, []), "clone_groups": (1, 0, [])})), [])
        self.assertEqual(len(target.ratchet(before, target.goals({"live_cc": (101, 100, []), "clone_groups": (3, 0, [])}))), 2)
        self.assertEqual(target.gap(before), 2)
        sv = target.spec_values(target.normalized({}), {"e1": {"ok": 2, "free": 0, "pre": 0, "fail": 0},
                                                       "e2": {"ok": 9, "free": 30, "pre": 0, "fail": 0}}, ["e1", "e2"])
        self.assertEqual((sv["thin_entries"][0], sv["free_heavy"][0]), (1, 1))

    def test_tree_keys(self):
        """§17.11: what the finished tree is held to may only tighten; unsupported usage is
        declared up front."""
        from architect import target
        orig = {"live_cc": 100, "max_cc": 10, "classes": 5, "forwarders": 1, "clone_groups": 0, "lcom4_over_1": 2}
        self.assertEqual(target.validate({"min_kill": 0.8, "unsupported": {"width < 2": "loops in 1.4"},
                                          "test_libs": [{"url": "https://x/j.jar", "sha256": "0" * 64}],
                                          "tests": {"p.ATest#m": "tests a removed internal"}}), [])
        self.assertTrue(target.validate({"min_kill": 1.5}))
        self.assertTrue(target.validate({"unsupported": {"x": ""}}))
        self.assertTrue(target.validate({"test_libs": [{"url": "u"}]}))
        d = target.normalized({})
        first = target.normalized({"min_kill": 0.8, "unsupported": {"re-entrance": "state in fields"}})
        self.assertEqual(target.looser(d, first, orig, first=True), [])
        self.assertTrue(target.looser(d, target.normalized({"differential_seeds": 0}), orig, first=True))
        for later in ({"min_kill": 0.7, "unsupported": {"re-entrance": "state in fields"}},
                      {"unsupported": {"re-entrance": "state in fields"}},
                      {"min_kill": 0.8, "unsupported": {"re-entrance": "state in fields", "width": "loops"}},
                      {"min_kill": 0.8, "unsupported": {"re-entrance": "state in fields"}, "tests": {"p.T": "why"}}):
            self.assertTrue(target.looser(first, target.normalized(later), orig), later)
        self.assertEqual(target.looser(first, target.normalized({"min_kill": 0.9}), orig), [])
        lib = {"test_libs": [{"url": "https://x/j.jar", "sha256": "0" * 64}]}
        self.assertTrue(target.looser(target.normalized(lib), target.normalized({}), orig))
        self.assertTrue(target.validate({"min_kill": -0.1}))


    def test_improve_loop_lessons(self):
        """§17.13: max_cc's distance counts every method over the budget; exemptions with a
        reason leave methods out of the method-level goals; a round margin caps a trade-off;
        a constant-only static initialiser costs nothing in entry cost."""
        from architect import architecture, quality, target
        # gap tie-break: the worst method stays at 20, the second drops from 18 to 11
        a = target.goals({"max_cc": (20, 10, [], [20, 18, 4])})
        b = target.goals({"max_cc": (20, 10, [], [20, 11, 4])})
        self.assertLess(target.gap(b), target.gap(a))
        self.assertEqual((a[0]["over"], b[0]["over"]), (18, 11))
        self.assertEqual(target.ratchet(a, b), [])
        worse = target.ratchet(b, target.goals({"max_cc": (20, 10, [], [20, 13, 12])}))
        self.assertTrue(worse and "summed excess" in worse[0])
        # round margin: a met goal may rise only so far above the round's start
        g0 = target.goals({"live_cc": (2913, 2990, [])})
        g1 = target.goals({"live_cc": (2988, 2990, [])})
        self.assertEqual(target.ratchet(g0, g1), [])
        self.assertTrue(target.ratchet(g0, g1, {"live_cc": 0.01}, {"live_cc": 2913}))
        self.assertEqual(target.ratchet(g0, g1, {"live_cc": 0.03}, {"live_cc": 2913}), [])
        # validation and "only stricter"
        self.assertEqual(target.validate({"exempt": {"p.Api.sumA([I)I": "a flat dispatch reads best as one switch"},
                                          "round_margin": {"live_cc": 0.02}, "negative_control": 5}), [])
        self.assertTrue(target.validate({"exempt": {"p.*.sumA([I)I": "x"}}))
        self.assertTrue(target.validate({"exempt": {"p.Api.sum*": "x"}}))
        self.assertTrue(target.validate({"exempt": {"p.Api.sum(*": "every overload"}}))
        self.assertTrue(target.validate({"exempt": {"p.Api.sum": "no descriptor"}}))
        # value falls but the summed excess rises: one hot method split into several hot ones
        self.assertTrue(target.ratchet(target.goals({"max_cc": (20, 10, [], [20, 11])}),
                                       target.goals({"max_cc": (19, 10, [], [19, 19, 19])})))
        self.assertTrue(target.validate({"exempt": {"p.Api.sumA([I)I": ""}}))
        self.assertTrue(target.validate({"round_margin": {"thin_entries": 0.1}}))
        orig = {"live_cc": 100, "max_cc": 10, "classes": 5, "forwarders": 1, "clone_groups": 0, "lcom4_over_1": 2}
        t1 = target.normalized({"round_margin": {"live_cc": 0.02}})
        self.assertEqual(target.looser(target.normalized({}), t1, orig, first=True), [])
        self.assertTrue(target.looser(t1, target.normalized({"round_margin": {"live_cc": 0.05}}), orig))
        self.assertTrue(target.looser(t1, target.normalized({}), orig))
        self.assertTrue(target.looser(t1, target.normalized({"round_margin": {"live_cc": 0.02},
                                                             "exempt": {"p.A.m()V": "why"}}), orig))
        self.assertTrue(target.looser(t1, target.normalized({"round_margin": {"live_cc": 0.02},
                                                             "negative_control": 0}), orig))
        # exemptions on the measures of a compiled program
        out = self._compile(self.d, self.SRC)
        ix = concerns.index(self.cache, out)
        cc = architecture.cc_index(self.cache, out)
        m = quality.measure(ix, cc, lambda c: architecture._code(self.cache, out, c), quality.class_access(self.cache, out))
        self.assertEqual(m["cc_live"][0][0], m["max_cc"][0])
        ms = {"orig": m, "now": m, "entries": {}, "old_live_cc": 0, "old_live": [], "modules": []}
        v = target.design_values(target.normalized({}), ms, {"entries": []})
        self.assertEqual((v["forwarders"][0], v["clone_groups"][0]), (1, 1))
        ex = target.normalized({"exempt": {"p.Api.pass(I)I": "kept as the named step of usesPass",
                                           "p.Api.sumB([I)I": "the B half of a symmetric pair"}})
        v = target.design_values(ex, ms, {"entries": []})
        self.assertEqual((v["forwarders"][0], v["clone_groups"][0]), (0, 0))
        top = m["cc_live"][0][1]
        v = target.design_values(target.normalized({"exempt": {top: "why"}}), ms, {"entries": []})
        self.assertLessEqual(v["max_cc"][0], m["max_cc"][0])
        self.assertNotIn(top, " ".join(v["max_cc"][2]))
        # §18.5: under design_check, dependencies of classes split off may come on top of the original's
        g, had = m["graph"], m["graph"]["edges"]
        def deps(more, check=True, prop=0, budget="original", entries=None):
            now = dict(m, graph=dict(g, edges=had + more, class_deps=g["class_deps"] + len(more),
                                     propagation_cost=g["propagation_cost"] + prop))
            t = target.normalized({"design_check": check, "budgets": {"class_deps": budget}})
            v = target.design_values(t, dict(ms, now=now, entries=entries or {}), {"entries": []})
            return next(x["met"] for x in target.goals(v) if x["goal"] == "class_deps")
        self.assertEqual(g["class_deps"], len(had))
        split = [["p.Api", "p.Part"], ["p.Part", "p.Api"]]
        self.assertTrue(deps([]))
        self.assertTrue(deps(split))
        self.assertFalse(deps(split, check=False))                       # no panel judges the split
        self.assertFalse(deps(split, prop=0.1))                          # a change spreads further
        self.assertFalse(deps(split, budget=g["class_deps"]))            # a number is a number
        self.assertFalse(deps(split, entries={"e": {"original": {"cost": 10}, "now": {"cost": 20}}}))
        old = sorted({architecture.top(concerns.split_mid(x)[0]) for x in m["live"]} | set(m["dead_classes"]))
        self.assertFalse(deps(split + [[old[0], old[0]]]))               # one more between old classes
        # a static constant table is free in entry cost; a computed initialiser is not
        out2 = self._compile(os.path.join(self.d, "k"), {"k.K": """package k;
public class K {
    private static final java.util.List<String> NAMES = java.util.Arrays.asList("a", "b");
    public static int n() { return NAMES.size(); }
}""", "k.L": """package k;
public class L {
    private static final int SEED = System.getProperty("x") == null ? 1 : 2;
    public static int s() { return SEED; }
}"""})
        ix2 = concerns.index(self.cache, out2)
        cc2 = architecture.cc_index(self.cache, out2)
        self.assertTrue(target.free_clinit(ix2, cc2, "k.K"))
        self.assertFalse(target.free_clinit(ix2, cc2, "k.L"))      # it branches


    def test_lambdas_and_method_references(self):
        """A method reference's target is only in the bootstrap table: it counts as a reference,
        so a leaf cannot call old code through Old::m unseen. javac's lambda and string
        concatenation bootstraps are admitted; the lambda body is the class's own code."""
        from architect import gates, hotspot
        out = self._compile(self.d, {"q.Old": "package q;\npublic class Old { public static String m(String s) { return s; } }",
                                     "q.New": """package q;
public class New {
    public java.util.function.Function<String, String> f() { return Old::m; }
    public java.util.function.Supplier<String> g(int x) { return () -> "n" + x; }
}"""})
        refs = hotspot.references(out, "q.New", typed=True)
        self.assertIn(("f()Ljava/util/function/Function;", "q.Old", "m(Ljava/lang/String;)Ljava/lang/String;",
                       "invokestatic"), refs)
        self.assertFalse([r for r in refs if r[1] == "java.lang.invoke.<indy>"])
        v = gates.references_only(self.cache, out, ["q.New"], {"q.New"}, what="a leaf")
        self.assertEqual(v["status"], "fail")
        self.assertTrue(any("q.Old" in x for x in v["violations"]), v)
        self.assertEqual(gates.references_only(self.cache, out, ["q.New"], {"q.New", "q.Old"}, what="a leaf")["status"],
                         "pass")


class Structure(unittest.TestCase):
    """§17.14: NPath (as PMD counts it), cognitive complexity (SonarSource) and statements per
    method from the source, with the JDK's compiler API; and the class graph's measures."""

    def test_source_measures(self):
        from architect import structure
        d = tempfile.mkdtemp(prefix="architect-structure-")
        self.addCleanup(shutil.rmtree, d, True)
        src = os.path.join(d, "p", "S1.java")
        os.makedirs(os.path.dirname(src))
        with open(src, "w") as f:
            f.write("""package p;
public class S1 {
    int a(int x) { if (x > 0 && x < 9 || x == 20) { return 1; } else if (x < -5) { for (int i = 0; i < x; i++) { if (i == 3) return 2; } } return x > 2 ? 1 : 0; }
    class In { In(String s) { } java.util.List<String> g(java.util.List<? extends Number> l, int[][] q) { Runnable r = () -> { if (q == null) return; }; return null; } }
    static { int k = 1; }
    int fact(int n) { return n <= 1 ? 1 : n * fact(n - 1); }
    int f = System.nanoTime() > 0 ? 1 : 2;
}
""")
        m = structure.measure(os.path.join(d, "cache"), [src], "")
        self.assertEqual(m["p.S1.a(I)I"], [14, 10, 8])         # the loop variable is no statement
        self.assertEqual(m["p.S1.fact(I)I"][:2], [2, 2])                      # a ternary and recursion
        self.assertEqual(m["p.S1$In.g(Ljava/util/List;[[I)Ljava/util/List;"][:2], [2, 2])   # if in a lambda: its paths and nesting
        self.assertEqual(m["p.S1.<init>()V"][:2], [2, 1])              # the field initializer's ternary runs in the constructor
        self.assertIn("p.S1.<clinit>()V", m)
        # an inner class's constructor takes the outer instance first in bytecode
        got = structure.match(m, {"p.S1$In.<init>(Lp/S1;Ljava/lang/String;)V", "p.S1.a(I)I"})
        self.assertIn("p.S1$In.<init>(Lp/S1;Ljava/lang/String;)V", got)
        self.assertEqual(structure.overlay(d), {"p/S1.java": src})
        rows = structure.methods(m, set(m))
        self.assertEqual(structure.summary(rows)["npath_max"], 14)
        ex = structure.summary(rows, exempt={"p.S1.a(I)I"})
        self.assertLess(ex["npath_max"], 14)
        self.assertEqual(ex["cognitive"], structure.summary(rows)["cognitive"])    # an exemption is not free
        # an exactly measured overload is never given another's numbers
        self.assertEqual(structure.match({"p.A.f(IJ)V": [1, 0, 0], "p.A.f(J)V": [99, 9, 9]}, {"p.A.f(IJ)V"}),
                         {"p.A.f(IJ)V": [1, 0, 0]})
        # sources that do not resolve are refused, not measured in part
        bad = os.path.join(d, "q", "B.java")
        os.makedirs(os.path.dirname(bad))
        with open(bad, "w") as f:
            f.write("package q; class B { void m(Missing x) { } }")
        with self.assertRaises(hotspot.GateError):
            structure.measure(os.path.join(d, "cache"), [bad], "")

    def test_footprint_may_grow_only_by_splitting(self):
        from architect import architecture

        def cost(*classes):
            return {"_closure": {f"{c}.f()V" for c in classes}}
        had = {"A": 1, "B": 1, "C": 1, "C$1": 1}
        def f(now, orig=("A",)):
            return architecture.coupled(cost("A"), cost(*now), cost(*orig), had)
        self.assertEqual(f(["A", "Part", "Part$1"]), [])                  # split off by the step
        self.assertEqual(f(["A", "B"]), ["B"])                            # coupled to a class there was
        self.assertEqual(f(["A", "C$1", "Part"]), ["C"])
        self.assertEqual(f(["A", "B", "Part"], orig=("A", "B")), [])      # the original's entry ran it

    def test_cost_may_move_but_not_grow(self):
        from architect import architecture

        def costs(**k):
            return {e: {"cost": n} for e, n in k.items()}
        orig = costs(f=9, g=9)
        def f(before, after):
            return architecture.moved(costs(**before), costs(**after), orig, "f")
        self.assertTrue(f({"f": 5, "g": 7}, {"f": 6, "g": 6}))            # a shared helper: f pays, g gains
        self.assertFalse(f({"f": 5, "g": 7}, {"f": 6, "g": 7}))           # the total grew
        self.assertFalse(f({"f": 9, "g": 9}, {"f": 10, "g": 5}))          # costlier than the original

    def test_graph(self):
        from architect import structure
        g = structure.graph({"a": {"b"}, "b": {"c"}, "c": set()})
        self.assertEqual(g["class_deps"], 2)
        self.assertEqual(g["propagation_cost"], round(100 * 6 / 9, 1))       # a reaches 3, b 2, c 1
        self.assertEqual(structure.graph({})["class_deps"], 0)


class Perturb(unittest.TestCase):
    """treecheck: perturbed arguments and how they are shown."""

    def test_perturb(self):
        import random
        from architect import treecheck, hotspot
        pool = [hotspot.enc_str("-a"), hotspot.enc_str("--b")]
        arr = "VLjava/lang/String;{" + hotspot.enc_str("-x") + "," + hotspot.enc_str("y") + "}"
        for v in (hotspot.enc_str("abc"), "I5", "J-2", "Z1", "N", arr):
            outs = {treecheck._perturb(v, pool, random.Random(i)) for i in range(30)}
            self.assertNotIn(None, outs, v)
            self.assertTrue(outs - {v}, v)
        self.assertIsNone(treecheck._perturb("Xp:o=a", pool, random.Random(0)))
        self.assertEqual(treecheck._perturb("I5", pool, random.Random(3)), treecheck._perturb("I5", pool, random.Random(3)))
        self.assertEqual(treecheck.show(arr), '["-x", "y"]')
        self.assertEqual(treecheck.show("N"), "null")


class AssembleText(unittest.TestCase):
    """The text surgery of assemble.py: removing one method with its Javadoc, leaving strings,
    comments and overloads alone; unused imports."""

    SRC = """package p;

import java.util.List;
import java.util.Map;

class A {
    /** keep */
    int keep(int x) { return x; }

    /**
     * gone, with "braces { in a string" and // a comment {
     */
    @Deprecated
    private int gone(int x) {
        String s = "}";
        return x + 1;
    }

    private int gone(String s) { return s.length(); }

    List<String> l;
}
"""

    def test_remove(self):
        from architect import assemble
        lines = self.SRC.split("\n")
        first = next(i for i, l in enumerate(lines, 1) if 'String s = "}"' in l)
        t = assemble.remove_method(self.SRC, "gone", first)
        self.assertNotIn('String s = "}"', t)
        self.assertNotIn("@Deprecated", t)
        self.assertIn("gone(String s)", t)                 # the overload stays
        self.assertIn("int keep(int x)", t)
        self.assertIn("/** keep */", t)
        u = assemble.unused_imports(t)
        self.assertIn("import java.util.List;", u)
        self.assertNotIn("import java.util.Map;", u)
        self.assertIsNone(assemble.remove_method(self.SRC, "nosuch", 8))

    def test_neighbours_kept(self):
        """Code above the method is never taken for its comment (review: a field line ending in a
        comment, or a continuation line starting with `*`)."""
        from architect import assemble
        src = ("package p;\nclass B {\n"
               "    private static final long serialVersionUID = 42L; /* bump on format change */\n"
               "    static final int K = 3\n        * 4;\n"
               "    private int dead() {\n        return 1;\n    }\n}\n")
        t = assemble.remove_method(src, "dead", 7)
        self.assertIn("serialVersionUID = 42L; /* bump on format change */", t)
        self.assertIn("* 4;", t)
        self.assertNotIn("dead()", t)

    def test_prune_keeps_what_source_names(self):
        """Dead classes named by remaining source (inlined constants, kept dead members) stay;
        a package-private method a subclass overrides stays; the result compiles."""
        import tempfile
        from architect import assemble, hotspot
        out = tempfile.mkdtemp()
        self.addCleanup(lambda: __import__("shutil").rmtree(out, ignore_errors=True))
        files = {
            "Api.java": "package p;\npublic class Api {\n    public int f() { new Helper(); return Consts.X + new T().m(); }\n}\n",
            "Consts.java": "package p;\nclass Consts { static final int X = 5; }\n",
            "Helper.java": "package p;\nclass Helper {\n    public void unused(Other o) { }\n}\n",
            "Other.java": "package p;\nclass Other { }\n",
            "S.java": "package p;\nclass S {\n    int m() { return 1; }\n}\n",
            "T.java": "package p;\nclass T extends S {\n    @Override int m() { return 2; }\n}\n",
        }
        for f, t in files.items():
            assemble._write(os.path.join(out, assemble.SRC, "p", f), t)
        cache = tempfile.mkdtemp()
        assemble.prune(cache, out)
        left = set(os.listdir(os.path.join(out, assemble.SRC, "p")))
        self.assertIn("Consts.java", left)
        self.assertIn("Other.java", left)
        self.assertIn("int m()", open(os.path.join(out, assemble.SRC, "p", "S.java")).read())

    def test_helper_of_a_kept_method_is_not_removable(self):
        """write(int) is dead only because the JDK alone calls it: it stays, and so does its private helper."""
        import subprocess
        import tempfile
        from architect import assemble, concerns
        d = tempfile.mkdtemp()
        self.addCleanup(lambda: __import__("shutil").rmtree(d, ignore_errors=True))
        with open(os.path.join(d, "W.java"), "w") as f:
            f.write("class W { public void write(int c) { room(); } private void room() { } private void idle() { deep(); } private void deep() { } }")
        subprocess.run(["javac", "--release", "8", "-Xlint:-options", "-d", d + "/c", d + "/W.java"], check=True, capture_output=True)
        ix = concerns.index(d + "/cache", d + "/c")
        dead = ["W.deep()V", "W.idle()V", "W.room()V", "W.write(I)V"]
        self.assertEqual(assemble._removable_dead(ix, dead), ["W.deep()V", "W.idle()V"])


class HarnessLines(unittest.TestCase):
    def test_only_a_newline_ends_a_line(self):
        """A text may hold what str.splitlines cuts at (the trial on minimal-json: U+2028 in a reason)."""
        import tempfile
        from architect import canon
        d = tempfile.mkdtemp()
        self.addCleanup(lambda: __import__("shutil").rmtree(d, ignore_errors=True))
        p = os.path.join(d, "out.tsv")
        rows = ["1\tR\ta\u2028b\x85c\rd\x0ce", "2\tR\tx", ""]
        for text, want in (("\n".join(rows) + "\n", rows), ("", []), ("one", ["one"])):
            with open(p, "w", encoding="utf-8", newline="") as f:
                f.write(text)
            self.assertEqual(canon.read_lines(p), want)


class SavedForm(unittest.TestCase):
    def test_declared_and_computed_ids(self):
        """A class may declare the id it always had; a wrong or drifting one is refused."""
        import subprocess
        import tempfile
        from architect import concerns, machine
        d = tempfile.mkdtemp()
        self.addCleanup(lambda: __import__("shutil").rmtree(d, ignore_errors=True))

        def build(name, body):
            os.makedirs(os.path.join(d, name))
            with open(os.path.join(d, name, "S.java"), "w") as f:
                f.write("public class S implements java.io.Serializable { int x; " + body + " }")
            out = os.path.join(d, name, "c")
            subprocess.run(["javac", "--release", "8", "-Xlint:-options", "-d", out, os.path.join(d, name, "S.java")],
                           check=True, capture_output=True)
            return out
        orig = build("orig", "")
        uid = machine._serial_id([orig], "S")
        ins = {"classes": orig, "jar": orig}
        a = concerns.index(d + "/cache", orig)

        def problems(name, body):
            c = build(name, body)
            return machine._saved_form(ins, c, a, "S", a["S"], concerns.index(d + "/cache", c)["S"])
        self.assertEqual(problems("same", "private void helper() { }"), [])
        self.assertEqual(problems("declared", f"private static final long serialVersionUID = {uid}L; public void more() {{ }}"), [])
        self.assertTrue(problems("wrong", "private static final long serialVersionUID = 1L;"))
        self.assertTrue(problems("drift", "public void more() { }"))
        self.assertTrue(problems("field", f"private static final long serialVersionUID = {uid}L; int y;"))


class MutationSites(unittest.TestCase):
    """adequacy.sites: operators in code only, on the given lines."""

    def test_sites(self):
        from architect import adequacy
        src = 'class A {\n  int f(int a) { return a < 2 ? a + 1 : -a; } // a < b\n  String s = "x == y";\n  boolean b = true;\n}\n'
        got = [(o, n) for _, o, n in adequacy.sites(src, {2, 3, 4})]
        self.assertEqual(got, [("<", "<="), ("+", "-"), ("-", "+"), ("true", "false")])
        self.assertEqual(adequacy.sites(src, {3}), [])

    def test_not_sites(self):
        """Type arguments, string concatenation and constant initializers are not mutated."""
        from architect import adequacy
        src = ('class A {\n  static final int K = 1 + 2;\n'
               '  java.util.List<String> f(java.util.Map<String, Integer> m, int a) { return a < 2 ? null : g("x" + a); }\n}\n')
        got = [(o, n) for _, o, n in adequacy.sites(src, {2, 3})]
        self.assertEqual(got, [("<", "<=")])

    def test_javadoc_not_borrowed(self):
        """A method without Javadoc does not get the class's."""
        from architect import scaffold
        src = "/** Class doc. */\npublic class Foo {\n  public int a(int x) { return x + 1; }\n  /** B doc. */\n  public int b() { return 2; }\n}\n"
        self.assertIsNone(scaffold.javadoc(src, 3, "a"))
        self.assertEqual(scaffold.javadoc(src, 5, "b"), (4, 4))


class ExportInPlace(unittest.TestCase):
    """assemble.export: an in-place leaf's whole class replaces the original file (§17.12);
    two new sources with one name, or glue and a leaf on one class, are refused."""

    def _tree(self, d):
        src = os.path.join(d, "orig", "p")
        os.makedirs(src)
        for n in ("A", "B"):
            with open(os.path.join(src, n + ".java"), "w") as f:
                f.write(f"package p;\npublic class {n} {{ int x() {{ return 1; }} }}\n")
        return os.path.join(d, "orig")

    def _new(self, d, name, body):
        path = os.path.join(d, "new", name + ".java")
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w") as f:
            f.write(f"package p;\npublic class {name} {{ {body} }}\n")
        return path

    def test_replace_and_refuse(self):
        from architect import assemble
        with tempfile.TemporaryDirectory() as d:
            orig = self._tree(d)
            a, c = self._new(d, "A", "int x() { return 2; }"), self._new(d, "C", "")
            r = assemble.export(None, None, {"rewrites": {}, "sources": [a, c]}, orig, os.path.join(d, "out"))
            self.assertEqual(r["replaced"], [os.path.join("p", "A.java")])
            self.assertEqual(r["new"], [os.path.join("p", "C.java")])
            self.assertEqual(r["original"], [os.path.join("p", "B.java")])
            with open(os.path.join(d, "out", assemble.SRC, "p", "A.java")) as f:
                self.assertIn("return 2", f.read())
            with self.assertRaises(concerns.ScanError):
                assemble.export(None, None, {"rewrites": {}, "sources": [c, c]}, orig, os.path.join(d, "o2"))


class ScriptedCases(unittest.TestCase):
    """§17.17: a case spec may carry recorded call scripts; its cases name them by content and
    every run of them gets the scripts."""

    SB = "java.lang.StringBuilder."
    SPEC = {"domain": {"ints": [0], "alphabet": "a", "max_len": 0}, "entries": [], "samples_per_entry": 0,
            "scripts": {"a": [[SB + "<init>()V"], [SB + "append(Ljava/lang/String;)Ljava/lang/StringBuilder;", "R0", "S0078"]]},
            "literal": [{"sig": SB + "toString()Ljava/lang/String;", "args": ["Ya.0"]},
                        {"sig": "java.util.Objects.toString(Ljava/lang/Object;)Ljava/lang/String;", "args": ["Xp:1,Ya.0"]}]}

    def test_generate_names_scripts_by_content(self):
        cs = hotspot.generate(self.SPEC, 1)
        sid = hotspot.script_id(self.SPEC["scripts"]["a"])
        self.assertEqual(cs[0][2], f"Y{sid}.0")
        self.assertEqual(cs[1][2], "Xp:1,Ya.0")                # an oracle object's name is not a reference
        self.assertEqual(hotspot.script_ids(cs), [sid])
        self.assertEqual(hotspot.generate(self.SPEC, 1), cs)
        bad = dict(self.SPEC, literal=[{"sig": self.SB + "toString()Ljava/lang/String;", "args": ["Yb.0"]}])
        with self.assertRaises(hotspot.GateError):
            hotspot.generate(bad, 1)
        with self.assertRaises(hotspot.GateError):
            hotspot.generate(dict(self.SPEC, scripts={"a b": [["="]]}), 1)
        with self.assertRaises(hotspot.GateError):          # a step may not name another script
            hotspot.generate(dict(self.SPEC, scripts={"a": [["=", "Yb.0"]]}), 1)
        with self.assertRaises(hotspot.GateError):          # a case naming a script nobody registered is never run
            hotspot.scripts_file(tempfile.gettempdir(), [["c0", "x.Y.f()V", "Ysdeadbeefdeadbeef.0"]])

    def test_tree_runner_replays_scripts(self):
        """§17.16/§17.17: the tree's own runner (architect tests) rebuilds recorded objects as the
        harness does, and agrees with it."""
        from architect import contracttests
        tmp = tempfile.mkdtemp(prefix="architect-scripted-runner-")
        self.addCleanup(shutil.rmtree, tmp, True)
        cs = hotspot.generate(self.SPEC, 1)[:1]
        oracle = os.path.join(tmp, "src", "t", "AnyOracle.java")
        os.makedirs(os.path.dirname(oracle))
        with open(oracle, "w") as f:
            f.write("package t; public final class AnyOracle implements architect.harness.Oracle {\n"
                    "  public String check(String e, Object[] a, Object r, Throwable x) { return null; } }\n")
        h = hotspot.run_cases(tmp, [hotspot.compile_oracles(tmp, [oracle], [hotspot.compile_harness(tmp)])], cs, "t.AnyOracle")
        res = os.path.join(tmp, "res", "architect", "contracts")
        os.makedirs(res)
        want = h["c0"]
        for name, text in (("index.tsv", "R1\tt.AnyOracle\t000-R1.tsv\tcompare\n"),
                           ("000-R1.tsv", "\t".join([cs[0][0]] + list(want) + cs[0][1:]) + "\n"),
                           ("observers.txt", ""),
                           ("scripts.tsv", canon.read_text(hotspot.scripts_file(tmp, cs)))):
            with open(os.path.join(res, name), "w") as f:
                f.write(text)
        srcs = contracttests.RUNTIME[:1] + [contracttests.ORACLE, oracle]
        r = subprocess.run(["javac", "-nowarn", "--release", "8", "-Xlint:-options", "-d", os.path.join(tmp, "cls")] + srcs,
                           capture_output=True, text=True)
        self.assertEqual(r.returncode, 0, r.stderr)
        got = os.path.join(tmp, "got.tsv")
        r = subprocess.run(["java", "-cp", os.pathsep.join([os.path.join(tmp, "cls"), os.path.join(tmp, "res")]),
                            "architect.contracts.ContractCases", got], capture_output=True, text=True)
        self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
        self.assertEqual(canon.read_text(got).split("\n")[0].split("\t")[2:], list(want))
        self.assertEqual(want[:2], ("R", "S0078"))

    def test_runs_get_the_scripts(self):
        tmp = tempfile.mkdtemp(prefix="architect-scripted-")
        self.addCleanup(shutil.rmtree, tmp, True)
        cs = hotspot.generate(self.SPEC, 1)[:1]
        self.assertEqual(hotspot.run_cases(tmp, [], cs)["c0"][:2], ("R", "S0078"))


class Recorded(unittest.TestCase):
    """§17.15: recorded calls sliced into replayable cases."""
    O = "p.Opts"

    def log(self):
        o, b = self.O, "p.B"
        return [
            "M",
            f"C\t0\t{o}.<init>()V\t@1:{o}",
            f"C\t1\t{b}.with(Ljava/lang/String;)Lp/B;\tS0061",          # static state on B
            f"R\t1\t@9:{b}",
            f"C\t2\t{b}.make()Lp/Opt;",
            f"R\t2\t@2:p.Opt",
            f"C\t3\t{o}.add(Lp/Opt;)Lp/Opts;\t@1:{o}\t@2:p.Opt",
            f"R\t3\t@1:{o}",
            f"C\t4\t{o}.all()[Lp/Opt;\t@1:{o}",
            f"R\t4\tLLp/Opt;{{@2:p.Opt,N}}",
            "M",
            f"C\t5\t{o}.get(Lp/Opt;)Z\t@1:{o}\t@2:p.Opt",                 # objects outlive the test mark
            f"R\t5\tZ1",
            f"C\t6\t{o}.add(Lp/Opt;)Lp/Opts;\t@1:{o}\t@7:p.Mine",       # the caller's own object
            f"C\t7\t{o}.<init>()V\t@8:p.MyOpts",                        # the caller's subclass
            f"C\t8\t{o}.size()I\t@8:p.MyOpts",
            f"C\t9\tp.U.pure(I)I\tI3",
        ]

    def test_slices(self):
        from architect import recorder
        o = self.O
        entries = {f"{o}.get(Lp/Opt;)Z", f"{o}.add(Lp/Opt;)Lp/Opts;", f"{o}.size()I", "p.U.pure(I)I"}
        rows, scripts, dropped = recorder.cases(self.log(), entries, {"p.B.with(Ljava/lang/String;)Lp/B;",
                                                                      "p.B.make()Lp/Opt;", "p.U.pure(I)I"})
        byent = {r[0].split(".")[2].split("(")[0]: r for r in rows}
        # add(Opt) on the first Options: its script builds the Options and, through B's static
        # state, the option
        add = byent["add"]
        sid = add[1][1:].split(".")[0]
        self.assertEqual([s[0].split(".")[-1].split("(")[0] for s in scripts[sid]], ["<init>", "with", "make"])
        self.assertEqual(add[1:], [f"Y{sid}.0", f"Y{sid}.2"])
        # get(): the add before it changed the Options, so it is in the script; the option came
        # back from all() as an array element too, but its origin is make()
        g = byent["get"]
        gs = scripts[g[1][1:].split(".")[0]]
        self.assertEqual(len(gs), 5)
        self.assertEqual(gs[3], [f"{o}.add(Lp/Opt;)Lp/Opts;", "R0", "R2"])
        self.assertEqual(byent["pure"], ["p.U.pure(I)I", "I3"])          # no objects, no script
        self.assertNotIn("size", byent)                                  # a subclass is not rebuilt
        self.assertEqual(dropped, {"object of unknown origin: p.Mine": 1, "object of unknown origin: p.MyOpts": 1})
        # reuse: the same call again on the same objects
        again = recorder.reuse(rows, scripts)
        r = [x for x in again if x[0] == add[0]][0]
        s2 = scripts[r[1][1:].split(".")[0]]
        self.assertEqual(s2[:-1], scripts[sid])
        self.assertEqual(s2[-1], [add[0], "R0", "R2"])
        x = recorder.reuse_x([["p.E.f(Lp/X;I)I", "Xa:1", "I2"]], scripts)[0]
        self.assertEqual(scripts[x[1][1:].split(".")[0]], [["=", "Xa:1"], ["p.E.f(Lp/X;I)I", "R0", "I2"]])
        # deterministic
        self.assertEqual(recorder.cases(self.log(), entries, set()), recorder.cases(self.log(), entries, set()))

    def test_array_elements(self):
        from architect import recorder
        o = self.O
        log = [f"C\t0\t{o}.<init>()V\t@1:{o}", f"C\t1\t{o}.all()[Lp/Opt;\t@1:{o}", f"R\t1\tLLp/Opt;{{N,@5:p.Opt}}",
               f"C\t2\tp.Opt.name()Ljava/lang/String;\t@5:p.Opt"]
        rows, scripts, _ = recorder.cases(log, {"p.Opt.name()Ljava/lang/String;"})
        sid = rows[0][1][1:].split(".")[0]
        self.assertEqual(rows[0][1], f"Y{sid}.1[1]")


class RecordingCap(unittest.TestCase):
    """§17.15: a test that makes very many calls is recorded up to the cap, and the next test in full."""

    def test_a_long_test_is_cut_and_the_next_one_is_not(self):
        from architect import recorder
        tmp = tempfile.mkdtemp(prefix="architect-cap-")
        self.addCleanup(shutil.rmtree, tmp, True)
        src = {"L": "public class L { int n; public L() { } public int add(int x) { n = plus(n, x); return n; } "
                    "private int plus(int a, int b) { return a + b; } }",
               "T": """public class T {
    static void started(String name) { }
    public static void main(String[] a) {
        started("short"); L s = new L(); s.add(1);
        started("long"); L l = new L(); for (int i = 0; i < 50000; i++) { l.add(i); }
        started("after"); L e = new L(); e.add(7); e.add(8);
    }
}"""}
        for c, text in src.items():
            with open(os.path.join(tmp, c + ".java"), "w") as f:
                f.write(text)
        subprocess.run(["javac", "-d", os.path.join(tmp, "classes")] + [os.path.join(tmp, c + ".java") for c in src], check=True)

        def record(*more):
            return recorder.record(tmp, [["call", "L", "*"], ["lib", "L"], ["mark", "T", "started"], *more],
                                   [os.path.join(tmp, "classes")], "T", [], timeout=120)
        lines = record(["cap", "10"])
        tests = "\n".join(lines).split("M")[1:]
        self.assertEqual([x.count("C\t") for x in tests], [2, 10, 3])
        self.assertEqual(["T" in x.split("\n") for x in tests], [False, True, False])
        self.assertIn("I8", tests[2])                                        # watched again, results included
        self.assertIn("I15", tests[2])
        rows, _, _ = recorder.cases(lines, {"L.add(I)I"})
        self.assertEqual(len(rows), 1 + 9 + 2)


class CoverageProbes(unittest.TestCase):
    def test_probes(self):
        from architect import coverage
        tmp = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, tmp, True)
        src = os.path.join(tmp, "C.java")
        with open(src, "w") as fh:
            fh.write("class C {\n  static int f(int x) {\n    if (x > 0) {\n      return 1;\n    }\n"
                     "    switch (x) { case -1: return 2; case -2: return 3; default: return 4; }\n  }\n}\n")
        subprocess.run(["javac", "-g", "-d", tmp, src], check=True, capture_output=True)
        pr = coverage.probes(tmp, "C")
        f = pr["f(I)I"]
        self.assertEqual(f["lines"], [3, 4, 6])
        dests = sorted(len(d) for d in f["branches"].values())
        self.assertEqual(dests, [2, 3])                       # the if's two ways, the switch's three
        s = coverage.summary({"C": pr}, {("C", 3), ("C", 6)}, set())
        self.assertEqual(s["lines"], [2, 4])                   # the constructor's line counts too
        self.assertEqual(s["missed_lines"], {"C": [1, 4]})
