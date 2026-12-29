"""Architecture rules and design metrics on the bytecode of a hybrid (DESIGN.md §16.10).

The behavioural gates show that a hybrid does what the original did. This module shows what
its *structure* is like, with the rules of an architecture checker (as ArchUnit states them)
and the class metrics of Chidamber and Kemerer (as CK computes them), both read from the class
files with javap, which architect already uses everywhere. Neither tool is a dependency: CK
needs Eclipse JDT (EPL-2.0) and ArchUnit bundles ASM (BSD-3), and this project takes only
MIT or Apache-2.0 code. Everything here is deterministic: the same class files give the same
result, and nothing is sampled.

Rules (blocking; `gate`). The per-node gates already check, node by node, that glue refers
only to its children and the JDK and that a leaf refers only to its own classes, its
interface types and the boundary's exceptions (machine._glue_gate, machine._leaf_gate):
"no FastMath or LocalizedFormats in new code" is one of their consequences, so it is not
checked twice. What they cannot see is how the nodes' code fits together in one hybrid:

    layering      a node's new classes are used only by the node itself, by its parent's
                  glue (glue classes, and the methods of the classes the parent rewrites), and
                  by nodes whose interface names one of them as a type. Dependencies follow the
                  decomposition tree downwards; siblings never use each other's code.
    node-cycles   the nodes are the slices: no two nodes' new code depends on each other in
                  a cycle (the classes of one node, one unit of work, may refer to each other,
                  and a type a node's interface names is its contract, not a dependency).
    package-cycles the hybrid has no package cycle the original lacks: two packages that
                  depend on each other in the hybrid already did so in the original.

Metrics (`measure`, `report`). Per class: WMC (sum of the cyclomatic complexity of its
methods: 1 + branches + switch cases + exception handlers), CBO (distinct other classes of
the subject it uses; the JDK is not counted), RFC (its methods plus the distinct methods they
call), LCOM (CK's: method pairs sharing no field minus pairs sharing one, at least 0), DIT
(superclasses within the subject, +1 for a JDK superclass) and NOC (direct subclasses).

Measuring a mixed old/new state fairly. A hybrid keeps old code below its frontier, and an
old helper stays in the jar even when nothing refactored calls it any more, so totals over
"the touched classes" would charge new code twice. The unit of comparison is therefore a
boundary entry: everything an entry may run (its closure: static and special calls to their
declarations, virtual and interface calls to every override in the subject, static
initialisers; calls into the JDK are not followed) is measured in the original and in the
hybrid. Behaviour is the same in both (the root theorems hold), so the difference is only in
how the code that delivers it is organised. Old code that is still behind an adapter is in
both closures, measured on the same bytes, and cancels out.

    cost(e)       sum of the cyclomatic complexity of the methods in e's closure: how much
                  branching logic one must read to know what e does
    footprint(e)  number of distinct top-level classes in e's closure: what e is coupled to

Ratchet (blocking; `gate`), the analogue of the grade ratchet: new structure never gets
worse. Code is *new* once a node wrote it (a new class, or a method glue rewrote). When a
step replaces new code (a leaf replacing an adapter), no entry that ran the replaced code may
get costlier or touch more classes than before the step; a split's replacing of its own
node's witness is decomposition and exempt. Rewriting old code for the first time is measured against the original and reported,
not blocked: like a new obligation, it starts at whatever it reaches and can only go down
from there. (A per-entry rule "never costlier once refactored" would also block the first
refactoring of a shared old helper, whose glue adds a class to every entry that calls it.)

In a run held to good design (target.py's `design_check`, DESIGN.md §18.5) splitting a class up is
not "worse": an entry may touch more classes than before the step when each one more is a class the
step itself makes or one the entry ran in the original. Neither is sharing a rule between two methods:
an entry may cost more than before the step while it costs no more than in the original, and all
entries together cost no more than before the step.

A target of the second edition (target.py's `rules`, DESIGN.md §18.7) counts decisions instead: an entry
costs the cyclomatic complexity of what it may run minus 1 per method. There an entry may cost more
than before the step up to the target's limit for it (target.cost_limit of its cost in the original).
Under the third (§18.9) there is no ratchet unless the target budgets `entries_costlier`.
"""
import json
import os
import re
import subprocess

from architect import canon, concerns, hotspot

VERSION = "architecture-1"
METRICS = ("wmc", "cbo", "rfc", "lcom", "dit", "noc")


# ---------------------------------------------------------------- complexity from javap -c

_BRANCH = re.compile(r"^\d+: if\w*\b")
_SWITCH = re.compile(r"^\d+: (tableswitch|lookupswitch)\b")
_CASE = re.compile(r"^-?\d+: \d+$")
_HANDLER = re.compile(r"^\d+\s+\d+\s+\d+\s+")


def _parse_cc(text):
    """javap -c -p -s output -> {class: {method sig: [cyclomatic complexity, instructions]}}."""
    out, cls, pending, cur, state = {}, None, None, None, None
    for line in text.splitlines():
        s = line.strip()
        if line and not line.startswith(" ") and line.endswith("{"):
            head = concerns.strip_generics(s).split()
            kw = next((i for i, w in enumerate(head) if w in ("class", "interface", "enum", "record")), None)
            cls = head[kw + 1] if kw is not None else None
            if cls:
                out[cls] = {}
            pending = cur = state = None
            continue
        if cls is None:
            continue
        if line.startswith("  ") and not line.startswith("   ") and s.endswith(";"):
            words = concerns.strip_generics(s[:-1])
            if words == "static {}":
                pending = "<clinit>"
            elif "(" in words:
                tok = words.split("(")[0].split()[-1]
                pending = "<init>" if "." in tok or tok == cls else tok
            else:
                pending = None
            cur = state = None
            continue
        if pending and s.startswith("descriptor:"):
            cur = pending + s.split(":", 1)[1].strip()
            out[cls][cur] = [1, 0]
            pending = None
            continue
        if cur is None:
            continue
        if s.startswith("Exception table:"):
            state = "handlers"
        elif state == "handlers":
            if _HANDLER.match(s):
                out[cls][cur][0] += 1
        elif state == "switch":
            if s == "}":
                state = None
            elif _CASE.match(s):
                out[cls][cur][0] += 1
        elif re.match(r"^\d+: ", s):
            out[cls][cur][1] += 1
            if _BRANCH.match(s):
                out[cls][cur][0] += 1
            elif _SWITCH.match(s):
                state = "switch"
    return out


def cc_index(cache, classes_dir):
    """{class: {method sig: [cyclomatic complexity, instructions]}} for every class file under
    classes_dir. Cached per class file content, so a hybrid that differs from the previous one
    in a few classes costs a javap of those classes only."""
    files = sorted(os.path.relpath(os.path.join(dp, f), classes_dir)
                   for dp, _, fs in os.walk(classes_dir) for f in fs if f.endswith(".class"))
    store = os.path.join(cache, "architecture", VERSION, canon.digest_obj([_javap_version(), _listing_code()])[:12])
    out, todo = {}, []
    for f in files:
        h = canon.sha256_file(os.path.join(classes_dir, f))
        p = os.path.join(store, h[:2], h + ".json")
        got = canon.load(p) if os.path.exists(p) else None
        if got is None:
            todo.append((f, p))
        else:
            out.update(got)
    for i in range(0, len(todo), 200):
        batch = todo[i:i + 200]
        r = subprocess.run(["javap", "-c", "-p", "-s"] + [os.path.join(classes_dir, f) for f, _ in batch],
                           capture_output=True, text=True)
        if r.returncode:
            raise concerns.ScanError(f"javap failed:\n{r.stdout}{r.stderr}")
        parsed = _parse_cc(r.stdout)
        for f, p in batch:
            name = f[:-6].replace(os.sep, ".")
            if name not in parsed and not name.endswith(("module-info", "package-info")):
                raise concerns.ScanError(f"javap output for {f} names no class {name}: cannot measure it")
            one = {name: parsed.get(name, {})}
            os.makedirs(os.path.dirname(p), exist_ok=True)
            canon.dump(p, one)
            out.update(one)
    return out


# ---------------------------------------------------------------- the model of one hybrid

def top(c):
    return c.split("$")[0]


def package(c):
    return c.rsplit(".", 1)[0] if "." in c else ""


def _desc_types(desc):
    return {t.replace("/", ".") for t in re.findall(r"L([\w/$]+);", desc or "")}


def class_refs(ix, c):
    """The subject classes class c uses: supertypes, field and method signature types, and the
    owners of everything its code calls, reads, writes, makes, casts or names. Per method,
    so a rewritten method can be told from an untouched one: {method sig or '': {classes}}."""
    v = ix[c]
    head = {x for x in [v["super"]] + v["interfaces"] if x}
    for _, desc in v["fields"].values():
        head |= _desc_types(desc)
    out = {"": head}
    for sig, m in v["methods"].items():
        s = _desc_types(sig[sig.index("("):])
        for op, owner, name, desc in m["insns"]:
            if owner:
                s.add(owner.lstrip("[").split("[")[0])
            s |= _desc_types(desc)
        out[sig] = s
    return {k: {x for x in s if x in ix and top(x) != top(c)} for k, s in out.items()}


_LISTING = []


def _listing_code():
    """A digest of the code that writes a method listing (hotspot.methods_code and its helpers,
    _code's switch-map rule) and of the cc parser: part of every cache key of theirs, so a
    long-lived cache never serves listings an older version wrote under the same VERSION
    (which made methods look changed in one cache and not in another)."""
    if not _LISTING:
        import inspect
        fs = [hotspot.methods_code, hotspot._listed_name, hotspot._strip_pool, hotspot._canonical_offsets, hotspot._anon_names,
              hotspot._javap, hotspot._run, hotspot._quiet, _code, _parse_cc]
        _LISTING.append(canon.digest_obj([inspect.getsource(f) for f in fs] +
                                         [_SWITCHMAP.pattern, _BRANCH.pattern, _SWITCH.pattern, _CASE.pattern,
                                          _HANDLER.pattern])[:16])
    return _LISTING[0]


def _family_key(classes_dir, cls):
    t = top(cls).replace(".", os.sep)
    d = os.path.dirname(os.path.join(classes_dir, t))
    base = os.path.basename(t)
    files = sorted(f for f in os.listdir(d) if f == base + ".class" or (f.startswith(base + "$") and f.endswith(".class"))) \
        if os.path.isdir(d) else []
    return canon.digest_obj({"v": VERSION + "-code-2", "code": _listing_code(), "javap": _javap_version(), "cls": cls,
                             "files": [[f, canon.sha256_file(os.path.join(d, f))] for f in files]})[:24]


def _family(classes_dir, t):
    """Class names of t and its nested classes in a directory of class files."""
    d = os.path.join(classes_dir, os.path.dirname(t.replace(".", os.sep)))
    base = t.rsplit(".", 1)[-1]
    pkg = t.rsplit(".", 1)[0] + "." if "." in t else ""
    return sorted(pkg + f[:-6] for f in (os.listdir(d) if os.path.isdir(d) else [])
                  if f.endswith(".class") and (f == base + ".class" or f.startswith(base + "$")))


def _code(cache, classes_dir, cls):
    """hotspot.methods_code of one class (its methods' bytecode with pool indices, offsets and
    anonymous-class numbering taken out), cached by the content of its class family."""
    p = os.path.join(cache, "architecture", VERSION, "code", _family_key(classes_dir, cls) + ".json")
    if os.path.exists(p):
        return canon.load(p)
    # an enum switch reads a synthetic switch-map class (Outer$1.$SwitchMap$...) that holds
    # the maps of every enum switch in the outer class, so rewriting one switch changes the
    # digest every other switch sees; the map is compiler bookkeeping, not code
    out = {k: _SWITCHMAP.sub("$switchmap", v) for k, v in hotspot.methods_code(classes_dir, cls).items()}
    canon.dump(p, out)
    return out


_SWITCHMAP = re.compile(r"\$(?:anon:[0-9a-f]+|\?\$\d+)(?=\.\$SwitchMap\$)")


def _switch_map(ix, c):
    """javac's synthetic holder of enum switch maps (only $SwitchMap$ fields)."""
    f = ix.get(c, {}).get("fields", {})
    return bool(f) and all(n.startswith("$SwitchMap$") for n in f)


def _digest_code(cache, classes_dir, cls):
    return canon.digest_obj(sorted(_code(cache, classes_dir, cls).values()))


_JAVAP = []


def _javap_version():
    if not _JAVAP:
        _JAVAP.append(concerns.javap_version())
    return _JAVAP[0]


class Model:
    """One hybrid seen next to the original: the merged bytecode index, who owns which new
    class, which classes were rewritten and which of their methods changed."""

    def __init__(self, cache, orig_dir, hybrid_dir, tree, recompile=None):
        self.orig = concerns.index(cache, orig_dir)
        hyb = concerns.index(cache, hybrid_dir) if hybrid_dir else {}
        self.ix = dict(self.orig)
        self.ix.update(hyb)
        self.cc_orig = cc_index(cache, orig_dir)
        self.cc = dict(self.cc_orig)
        if hybrid_dir:
            self.cc.update(cc_index(cache, hybrid_dir))
        self.tree = tree
        self.owner, self.rewriters, self.iface_types = {}, {}, {}
        for nid, n in sorted(tree["nodes"].items()):
            if n["status"] == "withdrawn":
                continue
            if n["status"] == "frozen":
                for c in n["glue"].get("classes", []):
                    self.owner[c] = nid
                for c in n["glue"].get("rewrites", {}):
                    self.rewriters.setdefault(c, set()).add(nid)
            if n["status"] != "frozen" and n["impl"]["kind"] != "old":     # a split's witness is gone
                for c in n["impl"].get("classes", []):
                    self.owner.setdefault(c, nid)
            self.iface_types[nid] = {t for sig in n["interface"] for t in _desc_types(sig[sig.find("("):])} | \
                {sig.split("(")[0].rsplit(".", 1)[0] for sig in n["interface"]}
        # What is new code is read from the bytecode with javac's own numbering taken out:
        # removing one anonymous class renumbers the others (Outer$2 becomes Outer$1), and
        # their code, and the methods that make them, are not new for that (methods_code
        # names an anonymous class by the digest of its code). Synthetic methods (lambda
        # bodies, accessors) belong to the method that uses them and are not compared.
        self.cache, self.orig_dir, self.dir, self.hyb = cache, orig_dir, hybrid_dir, set(hyb)
        self.new, self.changed = set(), {}
        tops = sorted({top(c) for c in hyb})
        # the baseline of a rewritten class is its original source compiled by the same javac
        # as the hybrid (the jar's own bytecode comes from another compiler, which would make
        # every method of a recompiled class look changed); `recompile` gives that build, one
        # class at a time so that it is cached across steps
        for t in tops:
            fam = sorted(c for c in hyb if top(c) == t)
            if t in self.owner or t not in self.orig:
                self.new |= set(fam)
                continue
            base = recompile([t]) if recompile else orig_dir
            was = {_digest_code(cache, base, d) for d in _family(base, t) if d != t}
            for c in fam:
                if c != t and not _switch_map(hyb, c) and _digest_code(cache, hybrid_dir, c) not in was:
                    self.new.add(c)
            if t in hyb:
                a, b = _code(cache, base, t), _code(cache, hybrid_dir, t)
                syn = {sig for ix in (self.orig, hyb) for sig, m in ix[t]["methods"].items() if "synthetic" in m["flags"]}
                self.changed[t] = {sig for sig in set(a) | set(b) if a.get(sig) != b.get(sig) and sig not in syn}

    def code(self, c):
        """The canonical code of class c as this hybrid runs it ({} if it does not have c)."""
        if c in self.hyb:
            return _code(self.cache, self.dir, c)
        return _code(self.cache, self.orig_dir, c) if c in self.orig else {}

    def node_of(self, c):
        return self.owner.get(top(c))

    def parent(self, nid):
        return self.tree["nodes"][nid]["parent"]


# ---------------------------------------------------------------- rules

def layering(m):
    """A node's new classes are used only by itself, its parent's glue and nodes whose
    interface names them."""
    bad = []
    for u in sorted(set(m.new) | set(m.changed)):
        un = m.node_of(u)
        for sig, used in sorted(class_refs(m.ix, u).items()):
            if u in m.changed and un is None and sig and sig not in m.changed[u]:
                continue                     # an untouched method of a rewritten class
            for o in sorted(used):
                x = m.node_of(o)
                if x is None or x == un:
                    continue
                users = {un} if un else (m.rewriters.get(top(u), set()) if sig else set())
                ok = any(y is not None and (y == x or y == m.parent(x) or top(o) in m.iface_types.get(y, set()))
                         for y in users)
                if not ok:
                    who = f"{un}'s {u}" if un else f"{u}.{sig or '<class>'} (old code)"
                    bad.append(f"layering: {who} uses {o}, a class of {x}; only {x} itself and its parent "
                               f"{m.parent(x)}'s glue may use it")
    return sorted(set(bad))


def _sccs(graph):
    """Strongly connected components of {node: {successors}} (Tarjan, iterative), each with
    more than one member, sorted."""
    index, low, on, stack, out, k = {}, {}, set(), [], [], [0]
    for root in sorted(graph):
        if root in index:
            continue
        work = [(root, iter(sorted(graph.get(root, ()))))]
        index[root] = low[root] = k[0]
        k[0] += 1
        stack.append(root)
        on.add(root)
        while work:
            v, it = work[-1]
            nxt = next(it, None)
            if nxt is not None:
                if nxt not in index:
                    index[nxt] = low[nxt] = k[0]
                    k[0] += 1
                    stack.append(nxt)
                    on.add(nxt)
                    work.append((nxt, iter(sorted(graph.get(nxt, ())))))
                elif nxt in on:
                    low[v] = min(low[v], index[nxt])
                continue
            work.pop()
            if work:
                low[work[-1][0]] = min(low[work[-1][0]], low[v])
            if low[v] == index[v]:
                comp = []
                while True:
                    w = stack.pop()
                    on.discard(w)
                    comp.append(w)
                    if w == v:
                        break
                if len(comp) > 1:
                    out.append(sorted(comp))
    return sorted(out)


def node_cycles(m):
    """Nodes are the slices: the new code of two nodes never depends on each other both ways
    (classes of one node may, as one unit of work, refer to each other freely)."""
    graph = {}
    for c in sorted(set(m.new) | set(m.changed)):
        un = m.node_of(c)
        for sig, used in class_refs(m.ix, c).items():
            if un is None and c not in m.new and (not sig or sig not in m.changed.get(c, ())):
                continue
            users = {un} if un else m.rewriters.get(top(c), set())
            for o in sorted(used):
                x = m.node_of(o)
                if x is None:
                    continue
                # a changed method of a class several nodes rewrite belongs to one of them; the
                # bytecode does not say which, so it is charged to the one it may legitimately
                # belong to (x's parent, or x), and to all of them only when none fits
                fits = sorted((y for y in users if y == x or y == m.parent(x)), key=lambda y: y != m.parent(x))
                for y in (fits[:1] if fits else sorted(users)):
                    # a type the user's own interface names is part of its contract, not a
                    # dependency on another node's implementation (a parent may own an
                    # interface its children implement)
                    if y and x != y and top(o) not in m.iface_types.get(y, set()):
                        graph.setdefault(y, set()).add(x)
    return [f"node-cycles: the new code of these nodes depends on each other in a cycle: {', '.join(s)}"
            for s in _sccs(graph)]


def package_graph(ix):
    g = {}
    for c in ix:
        for used in class_refs(ix, c).values():
            for o in used:
                if package(o) != package(c):
                    g.setdefault(package(c), set()).add(package(o))
    return g


def _cyclic_pairs(graph):
    return {(a, b) for s in _sccs(graph) for a in s for b in s if a < b}


def package_cycles(m, orig_pairs=None):
    """Package pairs that are mutually dependent in the hybrid but not in the original, with
    the new code's edges that close them."""
    before = orig_pairs if orig_pairs is not None else _cyclic_pairs(package_graph(m.orig))
    after = _cyclic_pairs(package_graph(m.ix))
    fresh = sorted(after - before)
    if not fresh:
        return []
    pk = {p for pair in fresh for p in pair}
    edges = sorted({f"{c} -> {o}" for c in sorted(set(m.new) | set(m.changed)) for used in class_refs(m.ix, c).values()
                    for o in used if package(c) in pk and package(o) in pk and package(o) != package(c)})
    return [f"package-cycles: {a} and {b} now depend on each other (they did not in the original); "
            f"new code's edges among them: {', '.join(edges[:6])}" for a, b in fresh]


# ---------------------------------------------------------------- metrics

def _subtypes(ix):
    subs = {}
    for c in ix:
        if ix[c]["kind"] == "interface":
            continue
        for s in [c] + concerns._supers(ix, c):
            subs.setdefault(s, set()).add(c)
    return subs


def closure(ix, subs, starts, memo=None):
    """The subject methods an entry may run (class hierarchy analysis; see the module doc)."""
    seen, todo = set(), []
    look = memo if memo is not None else {}

    def lookup(c, sig):
        k = (c, sig)
        if k not in look:
            look[k] = concerns._lookup(ix, c, sig)
        return look[k]

    def add(mid):
        if mid and mid not in seen:
            todo.append(mid)
    for s in starts:
        c, sig = concerns.split_mid(s)
        if c not in ix:
            continue
        add(concerns._declared(ix, c, sig))
        for x in sorted(subs.get(c, ())):
            add(lookup(x, sig))
    while todo:
        mid = todo.pop()
        if mid in seen:
            continue
        seen.add(mid)
        cls, sig = concerns.split_mid(mid)
        meth = ix[cls]["methods"][sig]
        for i in concerns._initialisers(ix, cls):
            add(i)
        if "abstract" in meth["flags"]:
            continue
        for op, owner, name, desc in meth["insns"]:
            if owner not in ix:
                continue
            if op in ("getstatic", "putstatic", "new"):
                for i in concerns._initialisers(ix, owner):
                    add(i)
            elif op in ("invokestatic", "invokespecial"):
                add(concerns._declared(ix, owner, name + desc))
                for i in concerns._initialisers(ix, owner):
                    add(i)
            elif op in ("invokevirtual", "invokeinterface", "handle"):
                if op == "handle":
                    add(concerns._declared(ix, owner, name + desc))
                for x in sorted(subs.get(owner, ())):
                    add(lookup(x, name + desc))
    return seen


def entry_costs(ix, cc, entries, decisions=False):
    """{entry: {"cost", "footprint", "methods", "new"}}; "new" is whether the closure runs
    any code the original does not have (set by the caller's model). `decisions`: a method costs
    its decisions, so one without any costs nothing."""
    subs, memo, out = _subtypes(ix), {}, {}
    for e in sorted(entries):
        ms = closure(ix, subs, [e], memo)
        cost = 0
        for mid in ms:
            c, sig = concerns.split_mid(mid)
            cost += cc.get(c, {}).get(sig, [1, 0])[0] - (1 if decisions else 0)
        out[e] = {"cost": cost, "footprint": len({top(concerns.split_mid(x)[0]) for x in ms}),
                  "methods": len(ms), "_closure": ms}
    return out


def refactored(m, closure_ids):
    """Whether a closure runs new code: a new class's method or a changed method."""
    for mid in closure_ids:
        c, sig = concerns.split_mid(mid)
        if c in m.new or sig in m.changed.get(c, ()):
            return True
    return False


def measure_entries(m, entries):
    """Per entry: its cost and footprint in the original and in this hybrid, and whether
    the hybrid's closure runs new code."""
    before = entry_costs(m.orig, m.cc_orig, entries)
    after = entry_costs(m.ix, m.cc, entries)
    out = {}
    for e in sorted(entries):
        a, b = before[e], after[e]
        out[e] = {"original": {k: a[k] for k in ("cost", "footprint", "methods")},
                  "now": {k: b[k] for k in ("cost", "footprint", "methods")},
                  "refactored": refactored(m, b["_closure"])}
    return out


def ck(ix, cc, classes):
    """The CK metrics of each class in `classes` (top-level names; nested classes are folded
    in, as a source-level tool would see one file)."""
    subs_direct = {}
    for c, v in ix.items():
        if v["super"] in ix and top(c) != top(v["super"]):
            subs_direct.setdefault(top(v["super"]), set()).add(top(c))
    out = {}
    for t in sorted(classes):
        members = [c for c in ix if top(c) == t]
        if not members:
            continue
        wmc, used, calls, fields_of, nom = 0, set(), set(), [], 0
        for c in members:
            for sig, refs in class_refs(ix, c).items():
                used |= {top(o) for o in refs}
            for sig, meth in ix[c]["methods"].items():
                nom += 1
                wmc += cc.get(c, {}).get(sig, [1, 0])[0]
                touched = set()
                for op, owner, name, desc in meth["insns"]:
                    if op.startswith("invoke"):
                        calls.add((owner, name + desc))
                    elif op in ("getfield", "putfield", "getstatic", "putstatic") and owner == c:
                        touched.add((c, name))
                if not sig.startswith("<"):
                    fields_of.append(touched)
        p = q = 0
        for i in range(len(fields_of)):
            for j in range(i + 1, len(fields_of)):
                if fields_of[i] & fields_of[j]:
                    q += 1
                else:
                    p += 1
        dit, x = 0, t
        while x in ix and ix[x]["super"]:
            dit += 1
            x = ix[x]["super"]
            if x not in ix:
                break
        out[t] = {"wmc": wmc, "cbo": len(used - {t}), "rfc": nom + len(calls), "lcom": max(p - q, 0),
                  "dit": dit, "noc": len(subs_direct.get(t, ()))}
    return out


# ---------------------------------------------------------------- the gate of one step

def _shape(tree):
    """What the gate reads of a tree: who owns which classes, who rewrites which, interfaces."""
    return sorted([nid, n["status"], n["parent"], n.get("glue", {}).get("classes", []) if n["status"] == "frozen" else [],
                   sorted(n.get("glue", {}).get("rewrites", {})) if n["status"] == "frozen" else [],
                   n["impl"]["kind"], n["impl"].get("classes", []), n["interface"]]
                  for nid, n in tree["nodes"].items())


def gate(cache, orig_dir, before_dir, before_tree, after_dir, after_tree, entries, exempt=(), recompile=None,
         splitting=False, limit=None):
    """The architecture gate of a step: the rules on the candidate hybrid, and the ratchet
    from the hybrid before the step to the candidate. Returns a result dict for check.json.
    Cached by everything it reads (hybrid directories are named by the digest of what was
    compiled into them), so the same step checked twice (a submit, then CI's replays) costs
    one computation. `splitting`: the run's target has design_check, so the footprint may grow
    by classes split off, and cost may move between entries (module doc). `limit`: under a target of the second edition,
    (its name, the function from an entry's decisions in the original to what it may cost); no function: no ratchet (§18.9)."""
    def dkey(d):
        if not d:
            return None
        if os.path.abspath(d).startswith(os.path.abspath(cache) + os.sep):     # named by content
            return os.path.relpath(d, cache)
        return canon.digest_obj(sorted([os.path.relpath(os.path.join(dp, f), d), canon.sha256_file(os.path.join(dp, f))]
                                       for dp, _, fs in os.walk(d) for f in fs))
    key = canon.digest_obj({"v": VERSION, "javap": _javap_version(), "orig": dkey(orig_dir),
                            "before": dkey(before_dir), "after": dkey(after_dir),
                            "bt": _shape(before_tree), "at": _shape(after_tree),
                            "entries": sorted(entries), "exempt": sorted(exempt),
                            **({"splitting": 2} if splitting else {}),
                            **({"limit": limit[0]} if limit else {})})[:24]
    p = os.path.join(cache, "architecture", VERSION, "gates", key + ".json")
    if os.path.exists(p):
        return canon.load(p)
    out = _gate(cache, orig_dir, before_dir, before_tree, after_dir, after_tree, entries, exempt, recompile, splitting,
                limit[1] if limit else None, ratcheted=not limit or limit[1] is not None)
    canon.dump(p, out)
    return out


def _gate(cache, orig_dir, before_dir, before_tree, after_dir, after_tree, entries, exempt, recompile, splitting=False,
          limit=None, ratcheted=True):
    after = Model(cache, orig_dir, after_dir, after_tree, recompile)
    before = Model(cache, orig_dir, before_dir, before_tree, recompile)
    orig_pairs = _orig_pairs(cache, orig_dir, after.orig)
    v = layering(after) + node_cycles(after) + package_cycles(after, orig_pairs)
    # rules hold on the hybrid before the step too (an earlier step was checked by them),
    # so a violation here is this step's; report only what is new, stated once
    old = set(layering(before) + node_cycles(before) + package_cycles(before, orig_pairs))
    v = [x for x in v if x not in old]
    b = entry_costs(before.ix, before.cc, entries, bool(limit))
    a = entry_costs(after.ix, after.cc, entries, bool(limit))
    replaced = {mid for mid in _replaced(before, after) if top(concerns.split_mid(mid)[0]) not in set(exempt)}
    ratchet, first = [], 0
    o = entry_costs(after.orig, after.cc_orig, entries, bool(limit)) if splitting or limit else {}
    for e in sorted(entries):
        if not refactored(before, b[e]["_closure"]):
            first += refactored(after, a[e]["_closure"])
            continue
        hit = sorted(mid for mid in b[e]["_closure"] if mid in replaced)
        if not hit or not ratcheted:
            continue                   # this step replaces none of the new code the entry ran
        for k in ("cost", "footprint"):
            if a[e][k] > b[e][k]:
                if k == "footprint" and splitting and not coupled(b[e], a[e], o[e], before.ix):
                    continue
                if k == "cost" and (a[e]["cost"] <= limit(o[e]["cost"]) if limit else splitting and moved(b, a, o, e)):
                    continue
                ratchet.append(f"ratchet: {e}: {k} rose from {b[e][k]} to {a[e][k]}; this step replaces new code "
                               f"this entry ran ({', '.join(hit[:3])}), and new structure may not get worse")
    v += ratchet
    return {"status": "fail" if v else "pass", "version": VERSION, "violations": v,
            "entries": len(entries), "refactored_first_here": first,
            "cost": [sum(x["cost"] for x in b.values()), sum(x["cost"] for x in a.values())],
            "footprint": [sum(x["footprint"] for x in b.values()), sum(x["footprint"] for x in a.values())]}


def moved(before, after, orig, entry):
    """Whether the rise of an entry's cost is cost moved between entries, not added: the entry costs
    no more than in the original, and all entries together no more than before the step."""
    return (after[entry]["cost"] <= orig[entry]["cost"]
            and sum(x["cost"] for x in after.values()) <= sum(x["cost"] for x in before.values()))


def coupled(before, after, orig, had):
    """The classes an entry touches after a step and not before it that are not explained by
    splitting a class up: they were there before the step (`had`: its class index), and the entry
    did not run them in the original either."""
    def tops(v):
        return {top(concerns.split_mid(x)[0]) for x in v["_closure"]}
    return sorted(((tops(after) - tops(before)) & {top(c) for c in had}) - tops(orig))


def _replaced(before, after):
    """The methods of new code (new classes, changed methods) in the hybrid before a step
    that the step changes or removes, e.g. an adapter a leaf replaces. Compared on canonical
    code, so javac renumbering anonymous classes or lambdas replaces nothing."""
    out = set()
    fams = {}
    for c in sorted(before.new | set(before.changed)):
        if c in before.new:
            sigs = sorted(before.ix[c]["methods"])
            if c != top(c):         # a nested class: still there if its code is, whatever its number
                t = top(c)
                if t not in fams:
                    fams[t] = {canon.digest_obj(sorted(after.code(d).values())) for d in after.ix if top(d) == t and d != t}
                if canon.digest_obj(sorted(before.code(c).values())) in fams[t]:
                    continue
        else:
            sigs = sorted(before.changed[c])
        x, y = before.code(c), after.code(c)
        for sig in sigs:
            if x.get(sig) != y.get(sig):
                out.add(f"{c}.{sig}")
    return out


def _orig_pairs(cache, orig_dir, orig_ix):
    files = sorted(os.path.relpath(os.path.join(dp, f), orig_dir)
                   for dp, _, fs in os.walk(orig_dir) for f in fs if f.endswith(".class"))
    key = canon.digest_obj({"v": VERSION, "javap": _javap_version(),
                            "files": [[f, canon.sha256_file(os.path.join(orig_dir, f))] for f in files]})[:20]
    p = os.path.join(cache, "architecture", "orig-pairs-" + key + ".json")
    if os.path.exists(p):
        return {tuple(x) for x in canon.load(p)}
    pairs = _cyclic_pairs(package_graph(orig_ix))
    canon.dump(p, sorted(pairs))
    return pairs


# ---------------------------------------------------------------- the report (CI, `architect metrics`)

def report(cache, orig_dir, hybrid_dir, tree, entries, recompile=None):
    """Original against the current hybrid: rules, per-entry cost and footprint, per-node
    totals, and the CK metrics of every new and rewritten class (the rewritten ones before
    and after)."""
    m = Model(cache, orig_dir, hybrid_dir, tree, recompile)
    rules = layering(m) + node_cycles(m) + package_cycles(m, _orig_pairs(cache, orig_dir, m.orig))
    per = measure_entries(m, entries)
    nodes = {}
    for nid, n in sorted(tree["nodes"].items()):
        es = [e for e in n["interface"] if e in per]
        if not es or n["status"] == "withdrawn":
            continue
        nodes[nid] = {k: [sum(per[e]["original"][k] for e in es), sum(per[e]["now"][k] for e in es)]
                      for k in ("cost", "footprint")}
        nodes[nid]["entries"] = len(es)
    new_tops = sorted({top(c) for c in m.new})
    rew = sorted({top(c) for c in m.changed if m.changed[c]})
    ck_new = ck(m.ix, m.cc, new_tops)
    ck_before, ck_after = ck(m.orig, m.cc_orig, rew), ck(m.ix, m.cc, rew)
    ck_orig_all = ck(m.orig, m.cc_orig, sorted({top(c) for c in m.orig}))
    ref = [e for e in per if per[e]["refactored"]]
    tot = {k: [sum(per[e]["original"][k] for e in ref), sum(per[e]["now"][k] for e in ref)]
           for k in ("cost", "footprint")}
    return {"version": VERSION, "rules": rules, "entries": per, "nodes": nodes,
            "summary": {"entries": len(per), "refactored": len(ref), "totals_refactored": tot,
                        "better": sorted(e for e in ref if per[e]["now"]["cost"] < per[e]["original"]["cost"]),
                        "worse": sorted(e for e in ref if per[e]["now"]["cost"] > per[e]["original"]["cost"]),
                        "new_classes": len(new_tops), "rewritten_classes": len(rew),
                        "package_cycles": [len(_orig_pairs(cache, orig_dir, m.orig)),
                                           len(_cyclic_pairs(package_graph(m.ix)))]},
            "ck": {"new": ck_new, "rewritten": {c: {"original": ck_before.get(c), "now": ck_after.get(c)} for c in rew},
                   "original_median": {k: _median([v[k] for v in ck_orig_all.values()]) for k in METRICS},
                   "new_median": {k: _median([v[k] for v in ck_new.values()]) for k in METRICS}}}


def _median(xs):
    xs = sorted(xs)
    if not xs:
        return None
    n = len(xs)
    return xs[n // 2] if n % 2 else (xs[n // 2 - 1] + xs[n // 2]) / 2


def markdown(rep, title):
    s = rep["summary"]
    t = s["totals_refactored"]
    lines = [f"### Architecture: {title}", "",
             f"{s['refactored']} of {s['entries']} boundary entries run new code. Over those entries, compared with the "
             f"original:", "",
             "| | original | now |", "|---|---:|---:|",
             f"| cost (cyclomatic complexity an entry may run, summed) | {t['cost'][0]} | {t['cost'][1]} |",
             f"| footprint (classes an entry may touch, summed) | {t['footprint'][0]} | {t['footprint'][1]} |",
             f"| package pairs in a dependency cycle | {s['package_cycles'][0]} | {s['package_cycles'][1]} |", "",
             f"Cheaper than the original: {len(s['better'])} entries. Costlier: {len(s['worse'])}.", "",
             "Architecture rules: " + ("all hold." if not rep["rules"] else f"{len(rep['rules'])} violated:"), ""]
    lines += [f"- {r}" for r in rep["rules"][:20]]
    om, nm = rep["ck"]["original_median"], rep["ck"]["new_median"]
    lines += ["", f"CK metrics, median per class ({s['new_classes']} new classes against the original's classes):", "",
              "| | " + " | ".join(m.upper() for m in METRICS) + " |", "|---|" + "---:|" * len(METRICS),
              "| original | " + " | ".join(str(om[m]) for m in METRICS) + " |",
              "| new | " + " | ".join(str(nm[m]) for m in METRICS) + " |", ""]
    worst = sorted(((e, v) for e, v in rep["entries"].items() if v["refactored"]),
                   key=lambda kv: kv[1]["original"]["cost"] - kv[1]["now"]["cost"])[:8]
    if worst and worst[0][1]["now"]["cost"] > worst[0][1]["original"]["cost"]:
        lines += ["Costliest against the original:", "", "| entry | cost | footprint |", "|---|---:|---:|"]
        for e, v in worst:
            if v["now"]["cost"] <= v["original"]["cost"]:
                break
            lines.append(f"| `{e.split('(')[0]}` | {v['original']['cost']} → {v['now']['cost']} | "
                         f"{v['original']['footprint']} → {v['now']['footprint']} |")
    return "\n".join(lines) + "\n"


def dumps(rep):
    return json.dumps({k: v for k, v in rep.items()}, indent=1, sort_keys=True)
