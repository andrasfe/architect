"""Design quality of a program version, measured deterministically from its class files
(DESIGN.md §17). architecture.py checks rules between nodes and the cost of each boundary
entry. This module measures the program as a whole, the way a reviewer of the finished code
sees it, so that a run can be held to a target design (target.py) and stop only when the
target is met:

  api          the published API: public and protected members of exported classes
  live         every method the API may run (class hierarchy analysis, as for entry costs)
  dead         methods and classes nothing in the API can reach: old code left behind
  live_cc      cyclomatic complexity of the live code, each method counted once
  max_cc       the most complex live method
  classes      top-level classes with live code
  forwarders   live non-API methods whose whole body passes its call on to one other method
  lcom4        per class, the number of groups of methods that share no field and no call
  clones       groups of live methods with the same or nearly the same bytecode

All of it is read from javap output (concerns.index, architecture.cc_index, the canonical
code of hotspot.methods_code) and class file headers parsed here. Nothing here runs code.
"""
import os
import re
import struct

from architect import architecture, canon, concerns

VERSION = "quality-1"
CODE = __import__("hashlib").sha256(open(__file__, "rb").read()).hexdigest()[:12]   # caches follow the code

# Methods the JDK calls on a program's objects: reachable whenever their class is, whatever
# the API says (toString through string concatenation, compareTo through sorting, ...).
JDK_CALLBACKS = {
    "toString()Ljava/lang/String;", "hashCode()I", "equals(Ljava/lang/Object;)Z", "clone()Ljava/lang/Object;",
    "finalize()V", "compareTo(Ljava/lang/Object;)I", "compare(Ljava/lang/Object;Ljava/lang/Object;)I",
    "run()V", "call()Ljava/lang/Object;", "iterator()Ljava/util/Iterator;", "hasNext()Z",
    "next()Ljava/lang/Object;", "remove()V", "close()V", "get()Ljava/lang/Object;",
    "accept(Ljava/lang/Object;)V", "apply(Ljava/lang/Object;)Ljava/lang/Object;", "test(Ljava/lang/Object;)Z",
    "readObject(Ljava/io/ObjectInputStream;)V", "writeObject(Ljava/io/ObjectOutputStream;)V",
    "readResolve()Ljava/lang/Object;", "writeReplace()Ljava/lang/Object;", "getMessage()Ljava/lang/String;",
    "getLocalizedMessage()Ljava/lang/String;", "uncaughtException(Ljava/lang/Thread;Ljava/lang/Throwable;)V",
}


# ---------------------------------------------------------------- class access, from the class file

def _class_access(path):
    """access_flags of a class file (JVMS §4.1), read past the constant pool."""
    with open(path, "rb") as f:
        b = f.read()
    if b[:4] != b"\xca\xfe\xba\xbe":
        raise concerns.ScanError(f"{path}: not a class file")
    n = struct.unpack(">H", b[8:10])[0]
    i, k = 10, 1
    while k < n:
        tag = b[i]
        if tag == 1:
            i += 3 + struct.unpack(">H", b[i + 1:i + 3])[0]
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            i += 5
        elif tag in (5, 6):
            i += 9
            k += 1
        elif tag in (7, 8, 16, 19, 20):
            i += 3
        elif tag == 15:
            i += 4
        else:
            raise concerns.ScanError(f"{path}: unknown constant pool tag {tag}")
        k += 1
    return struct.unpack(">H", b[i:i + 2])[0]


def class_access(cache, classes_dir):
    """{class name: access flags} of every class file under classes_dir (a nested class
    declared public or protected is public in its class file), cached by content."""
    out = {}
    store = os.path.join(cache, "quality", VERSION, "access")
    for dp, _, fs in os.walk(classes_dir):
        for f in fs:
            if not f.endswith(".class") or f in ("module-info.class", "package-info.class"):
                continue
            p = os.path.join(dp, f)
            h = canon.sha256_file(p)
            c = os.path.join(store, h[:2], h)
            if os.path.exists(c):
                acc = int(canon.read_text(c))
            else:
                acc = _class_access(p)
                os.makedirs(os.path.dirname(c), exist_ok=True)
                with open(c, "w") as w:
                    w.write(str(acc))
            out[os.path.relpath(p, classes_dir)[:-6].replace(os.sep, ".")] = acc
    return out


def api(ix, access):
    """The published API: {"methods": {owner.sig}, "fields": {owner.name:desc}}. A member is
    published if its class and every enclosing class are public and it is public, or
    protected in a class that is not final (a subclass outside the package can use it).
    Synthetic and bridge members are compiler artefacts and not published."""
    def exported(c):
        parts = c.split("$")
        return all(access.get("$".join(parts[:i + 1]), 0) & 0x0001 for i in range(len(parts))) and \
            not any(p[:1].isdigit() for p in parts[1:])
    methods, fields = set(), set()
    for c, v in ix.items():
        if not exported(c):
            continue
        final = bool(access.get(c, 0) & 0x0010)
        for sig, m in v["methods"].items():
            fl = m["flags"]
            if "synthetic" in fl or "bridge" in fl or sig.startswith("<clinit>"):
                continue
            if "public" in fl or ("protected" in fl and not final):
                methods.add(f"{c}.{sig}")
        for name, (fl, desc) in v["fields"].items():
            if "synthetic" in fl:
                continue
            if "public" in fl or ("protected" in fl and not final):
                fields.add(f"{c}.{name}:{desc}")
    return {"methods": methods, "fields": fields}


# ---------------------------------------------------------------- reachability

def live(ix, roots):
    """Methods the roots may run, plus the JDK's callbacks on every class the live code
    makes, iterated to a fixed point."""
    subs = architecture._subtypes(ix)
    memo, seen = {}, set()
    todo = set(roots)
    while True:
        seen |= architecture.closure(ix, subs, sorted(todo - seen), memo)
        made = {owner for mid in seen for op, owner, _, _ in ix[concerns.split_mid(mid)[0]]["methods"]
                [concerns.split_mid(mid)[1]]["insns"] if op == "new" and owner in ix}
        made |= {concerns.split_mid(m)[0] for m in seen}
        cb = set()
        for c in made:
            for s in [c] + concerns._supers(ix, c):
                for sig in ix.get(s, {}).get("methods", {}):
                    if sig in JDK_CALLBACKS:
                        cb.add(f"{s}.{sig}")
        new = cb - seen
        if not new:
            return seen
        todo = new


# ---------------------------------------------------------------- code shape

_OP = re.compile(r"^\d+:\s+(\w+)")
_CALLEE = re.compile(r"//\s+(?:Method|InterfaceMethod|Field)\s+(\S+)")


def _ops(text):
    """Opcodes of a canonical method listing, with the member each call or field access names."""
    ops, full = [], []
    for line in text.split("\n"):
        m = _OP.match(line.strip())
        if not m:
            continue
        op = m.group(1)
        # type-2 normalisation: a local slot or a pushed constant is not what makes code alike
        base = re.sub(r"_\d$", "", op)
        base = {"iconst": "const", "lconst": "const", "fconst": "const", "dconst": "const", "bipush": "const",
                "sipush": "const", "ldc": "const", "ldc_w": "const", "ldc2_w": "const"}.get(base, base)
        ops.append(base)
        c = _CALLEE.search(line)
        full.append(base + (":" + c.group(1).split(":")[0].split(".")[-1] if c else ""))
    return ops, full


def _shingles(ops, k=5):
    return {canon.digest_obj(ops[i:i + k])[:12] for i in range(len(ops) - k + 1)}


def clones(code_of, methods, min_ops=24, threshold=0.8):
    """Groups of live methods with the same or nearly the same bytecode. Exact clones match on
    opcodes and called member names after removing constants and local slots (type 1 and 2);
    near clones share at least `threshold` of their 5-opcode shingles (type 3, Jaccard). Only
    methods of at least `min_ops` instructions count: short getters are alike by nature. A
    group is reported once, as the sorted list of its members."""
    shape = {}
    for mid in sorted(methods):
        c, sig = concerns.split_mid(mid)
        if sig.startswith("<clinit>"):
            continue
        text = code_of(c).get(sig)
        if not text:
            continue
        ops, full = _ops(text)
        if len(ops) >= min_ops:
            shape[mid] = (ops, full)
    parent = {m: m for m in shape}

    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    def union(a, b):
        a, b = find(a), find(b)
        if a != b:
            parent[max(a, b)] = min(a, b)
    exact = {}
    for mid, (_, full) in shape.items():
        exact.setdefault(canon.digest_obj(full), []).append(mid)
    for ms in exact.values():
        for m in ms[1:]:
            union(ms[0], m)
    sh = {m: _shingles(o) for m, (o, _) in shape.items()}
    inv = {}
    for m, s in sh.items():
        for x in s:
            inv.setdefault(x, []).append(m)
    pairs = set()
    for x, ms in inv.items():
        if len(ms) > 50:                 # a shingle every method has says nothing
            continue
        for i in range(len(ms)):
            for j in range(i + 1, len(ms)):
                pairs.add((ms[i], ms[j]) if ms[i] < ms[j] else (ms[j], ms[i]))
    for a, b in sorted(pairs):
        sa, sb = sh[a], sh[b]
        if sa and sb and len(sa & sb) / len(sa | sb) >= threshold:
            union(a, b)
    groups = {}
    for m in shape:
        groups.setdefault(find(m), []).append(m)
    return sorted(sorted(g) for g in groups.values() if len(g) > 1)


def forwarder(ix, cc, mid):
    """A method whose whole body calls one other method and returns: one invoke, nothing else
    the index records, complexity 1, and no more instructions than loading the arguments takes."""
    c, sig = concerns.split_mid(mid)
    m = ix[c]["methods"][sig]
    if sig.startswith("<") or "abstract" in m["flags"] or "native" in m["flags"]:
        return False
    insns = m["insns"]
    if len(insns) != 1 or not insns[0][0].startswith("invoke"):
        return False
    n = len(re.findall(r"\[*(?:L[^;]+;|[ZBCSIJFD])", sig[sig.index("(") + 1:sig.index(")")]))
    k = cc.get(c, {}).get(sig, [1, 0])
    return k[0] == 1 and k[1] <= n + 3


def lcom4(ix, c):
    """Connected components of c's methods, joined when they use a common field of c or one
    calls the other (Hitz and Montazeri's LCOM4). Constructors and initialisers are left out."""
    ms = [s for s, m in ix[c]["methods"].items() if not s.startswith("<") and "synthetic" not in m["flags"]
          and "abstract" not in m["flags"]]
    if not ms:
        return 0
    parent = {s: s for s in ms}

    def find(x):
        while parent[x] != x:
            x = parent[x]
        return x
    by_field = {}
    for s in ms:
        for op, owner, name, desc in ix[c]["methods"][s]["insns"]:
            if owner != c:
                continue
            if op in ("getfield", "putfield", "getstatic", "putstatic"):
                by_field.setdefault(name, []).append(s)
            elif op.startswith("invoke") and (name + desc) in parent:
                a, b = find(s), find(name + desc)
                if a != b:
                    parent[a] = b
    for users in by_field.values():
        for u in users[1:]:
            a, b = find(users[0]), find(u)
            if a != b:
                parent[a] = b
    return len({find(s) for s in ms})


# ---------------------------------------------------------------- the measures

def measure(ix, cc, code_of, access, excluded=()):
    """The design measures of one program version (module doc). `access`: class access flags
    (class_access); `excluded`: API members the target drops on purpose (not roots of
    reachability)."""
    a = api(ix, access)
    roots = sorted(m for m in a["methods"] if m not in set(excluded))
    alive = live(ix, roots)
    program = [c for c in ix]
    every = {f"{c}.{s}" for c in program for s, m in ix[c]["methods"].items()
             if "synthetic" not in m["flags"] and "bridge" not in m["flags"] and not s.startswith("<clinit>")}
    dead = sorted(every - alive)
    live_classes = sorted({architecture.top(concerns.split_mid(m)[0]) for m in alive})
    dead_classes = sorted({architecture.top(c) for c in program} - set(live_classes)
                          - {architecture.top(c) for c in program if ix[c]["kind"] == "interface"})

    def k(mid):
        c, sig = concerns.split_mid(mid)
        return cc.get(c, {}).get(sig, [1, 0])[0]
    live_cc = sum(k(m) for m in alive)
    worst = max(alive, key=lambda m: (k(m), m)) if alive else None
    fwd = sorted(m for m in alive if m not in a["methods"] and forwarder(ix, cc, m))
    lc = {}
    for c in sorted({concerns.split_mid(m)[0] for m in alive}):
        # cohesion through shared state: a class with no instance field (a set of static
        # functions, an interface) has none to share, and LCOM4 says nothing about it
        if ix[c]["kind"] != "interface" and any("static" not in fl for fl, _ in ix[c]["fields"].values()):
            lc[c] = lcom4(ix, c)
    cl = clones(code_of, alive)
    return {
        "api": len(a["methods"]) + len(a["fields"]),
        "api_methods": sorted(a["methods"]), "api_fields": sorted(a["fields"]),
        "live_methods": len(alive), "live_cc": live_cc,
        "max_cc": [k(worst), worst] if worst else [0, None],
        "classes": len(live_classes),
        "dead_methods": dead, "dead_classes": dead_classes,
        "forwarders": fwd,
        "lcom4": {"max": max(lc.values()) if lc else 0, "over_1": sorted(c for c, v in lc.items() if v > 1)},
        "clones": cl, "cloned_methods": sum(len(g) for g in cl),
    }


def compare_api(orig_api, now_api, excluded=()):
    """Published members of the original that the version does not publish (binary
    compatibility), minus those the target drops on purpose."""
    ex = set(excluded)
    gone = sorted((set(orig_api["api_methods"]) - set(now_api["api_methods"])) - ex)
    gone += sorted((set(orig_api["api_fields"]) - set(now_api["api_fields"])) - ex)
    return gone


def of_hybrid(cache, orig_dir, hybrid_dir, tree, recompile=None, excluded=()):
    """The measures of the original and of a hybrid (architecture.Model's view of it)."""
    m = architecture.Model(cache, orig_dir, hybrid_dir, tree, recompile)
    acc_o = class_access(cache, orig_dir)
    acc = dict(acc_o)
    if hybrid_dir:
        acc.update(class_access(cache, hybrid_dir))
    key = canon.digest_obj({"v": VERSION, "code": CODE, "orig": architecture._javap_version(),
                            "ex": sorted(excluded)})[:8]
    orig = _cached(cache, "orig", orig_dir, key,
                   lambda: measure(m.orig, m.cc_orig, lambda c: architecture._code(cache, orig_dir, c), acc_o, excluded))
    now = measure(m.ix, m.cc, m.code, acc, excluded)
    return orig, now, m


def _cached(cache, tag, d, key, f):
    files = sorted(os.path.relpath(os.path.join(dp, x), d) for dp, _, fs in os.walk(d) for x in fs if x.endswith(".class"))
    k = canon.digest_obj({"k": key, "files": [[x, canon.sha256_file(os.path.join(d, x))] for x in files]})[:24]
    p = os.path.join(cache, "quality", VERSION, tag + "-" + k + ".json")
    if os.path.exists(p):
        return canon.load(p)
    out = f()
    canon.dump(p, out)
    return out


def summary(x):
    """The numbers of a measure, without the lists (for goals and reports)."""
    return {"api": x["api"], "live_cc": x["live_cc"], "max_cc": x["max_cc"][0], "classes": x["classes"],
            "dead_methods": len(x["dead_methods"]), "dead_classes": len(x["dead_classes"]),
            "forwarders": len(x["forwarders"]), "lcom4_max": x["lcom4"]["max"],
            "lcom4_over_1": len(x["lcom4"]["over_1"]), "clone_groups": len(x["clones"]),
            "cloned_methods": x["cloned_methods"], "live_methods": x["live_methods"]}
