"""The concern scan (DESIGN.md §14.6): for each proposed child, everything the old code under
it can reach, and which of that is a concern two children could couple through.

A concern is an effect or a piece of shared state in reachable bytecode:

    static:<owner>.<field>        a static field that is not final (shared mutable state)
    reflection:<owner>.<member>   Class.forName, java.lang.reflect, method handles
    sync:<method>                 a synchronized method or a monitorenter
    thread:<owner>.<member>       threads and java.util.concurrent
    native:<method>               a native method of the old code
    env:<owner>.<member>          environment, clock, default locale or time zone, randomness
    io:<owner>.<member>           files and the standard streams
    network:<owner>.<member>      sockets, HTTP, TLS
    serialization:<owner>         Java serialization

The scan is untrusted and needs no proof: it only rejects splits early. It is deterministic
(the same jar and the same start methods give the same result) and its version is part of
every record key that uses it (§16.4).

Reachability is a conservative call graph over the old jar: a call reaches the named method,
the method it inherits if the class does not declare it, and every override of it in a
subclass of the jar. Calls into the JDK are not followed; they are concerns or nothing.
"""
import json
import os
import re
import subprocess

from architect import canon

VERSION = "concern-scan-1"

# Network I/O does not run on jvm2lean's proof machine (JVM.run): every socket read and write
# is `unsupported` there, HTTP and TLS run only on the threads machine. A child that reaches
# a network concern stays unverified (G1) until that gap is closed.
NETWORK_GAP = "G-9"
NETWORK_ISSUE = 14         # jvm2lean#14: proofs over the threads machine (where HTTP and TLS run)

_REFLECT = ("java.lang.reflect.", "java.lang.invoke.")
_REFLECT_CLASS = {"forName", "newInstance", "getMethod", "getMethods", "getDeclaredMethod", "getDeclaredMethods",
                  "getField", "getFields", "getDeclaredField", "getDeclaredFields", "getConstructor",
                  "getConstructors", "getDeclaredConstructor", "getDeclaredConstructors"}
_ENV = {("java.lang.System", m) for m in ("getenv", "getProperty", "getProperties", "setProperty", "currentTimeMillis",
                                          "nanoTime", "exit", "lineSeparator", "identityHashCode")} | \
       {("java.util.Locale", "getDefault"), ("java.util.Locale", "setDefault"), ("java.util.TimeZone", "getDefault"),
        ("java.util.TimeZone", "setDefault"), ("java.lang.Math", "random"), ("java.util.Random", "<init>"),
        ("java.lang.Runtime", "getRuntime"), ("java.time.Clock", "systemDefaultZone"), ("java.time.Instant", "now"),
        ("java.time.LocalDate", "now"), ("java.time.LocalDateTime", "now"), ("java.util.Date", "<init>")}
_STREAMS = {("java.lang.System", f) for f in ("out", "err", "in")}

_INSN = re.compile(r"\b(invoke\w+|getstatic|putstatic|getfield|putfield|new|monitorenter)\b(?:\s+#\d+(?:,\s*\d+)?\s+//\s+(\w+)\s+(\S+))?")


def _javap(paths):
    r = subprocess.run(["javap", "-c", "-p", "-s"] + paths, capture_output=True, text=True)
    if r.returncode:
        raise RuntimeError(f"javap failed:\n{r.stdout}{r.stderr}")
    return r.stdout


def _target(cls, kind, t):
    """'java/lang/String.indexOf:(I)I' -> ('java.lang.String', 'indexOf', '(I)I')."""
    if kind == "class":
        return t.strip('"').replace("/", "."), "", ""
    name, _, desc = t.partition(":")
    if "." in name:
        owner, name = name.rsplit(".", 1)
    else:
        owner = cls
    return owner.strip('"').replace("/", "."), name.strip('"'), desc


def parse(text):
    """javap -c -p -s output of one or more classes -> {class: {super, interfaces, fields, methods}}.
    methods: {name+desc: {"flags": [...], "insns": [[op, owner, name, desc], ...]}}."""
    classes, cls, current, pending = {}, None, None, None
    for line in text.splitlines():
        s = line.strip()
        if not line.startswith(" ") and s.endswith("{") and (" class " in f" {s}" or " interface " in f" {s}"
                                                              or s.startswith(("class ", "interface ", "enum "))):
            head = s[:-1].split()
            kw = next(i for i, w in enumerate(head) if w in ("class", "interface", "enum"))
            cls = head[kw + 1].split("<")[0]
            rest = " ".join(head[kw + 2:])
            sup = re.search(r"extends ([\w.$]+)", rest)
            imps = re.search(r"implements (.+)$", rest)
            classes[cls] = {"super": sup.group(1) if sup and head[kw] != "interface" else "java.lang.Object",
                            "interfaces": sorted(re.sub(r"<[^>]*>", "", imps.group(1)).replace(" ", "").split(","))
                            if imps else ([] if head[kw] != "interface" or not sup else
                                          sorted(re.sub(r"<[^>]*>", "", rest.split("extends", 1)[1]).replace(" ", "").split(","))),
                            "fields": {}, "methods": {}}
            current = None
            continue
        if cls is None:
            continue
        if line.startswith("  ") and not line.startswith("    ") and s.endswith(";"):
            words = re.sub(r"<[^>]*>", "", s[:-1])
            if "(" in words or words == "static {}":
                if words == "static {}":
                    name, flags = "<clinit>", ["static"]
                else:
                    pre = words.split("(")[0].split()
                    name = pre[-1]
                    name = "<init>" if "." in name or name == cls else name   # constructors print the class name
                    flags = [w for w in pre[:-1] if w in ("static", "synchronized", "native", "abstract")]
                pending = ("m", name, flags)
            else:
                pre = words.split()
                pending = ("f", pre[-1], [w for w in pre[:-1] if w in ("static", "final")])
            continue
        if pending and s.startswith("descriptor:"):
            desc = s.split(":", 1)[1].strip()
            kind, name, flags = pending
            pending = None
            if kind == "f":
                classes[cls]["fields"][name] = flags
                current = None
            else:
                current = name + desc
                classes[cls]["methods"][current] = {"flags": flags, "insns": []}
            continue
        if current is None:
            continue
        m = _INSN.search(s)
        if m and re.match(r"\d+:", s):
            op, kind, t = m.groups()
            if op == "monitorenter":
                classes[cls]["methods"][current]["insns"].append(["monitorenter", "", "", ""])
            elif kind in ("Method", "InterfaceMethod", "Field", "class"):
                classes[cls]["methods"][current]["insns"].append([op, *_target(cls, kind, t)])
    return classes


def index(cache, classes_dir):
    """The parsed bytecode of every class under classes_dir, cached by the directory's content."""
    files = sorted(os.path.relpath(os.path.join(dp, f), classes_dir)
                   for dp, _, fs in os.walk(classes_dir) for f in fs if f.endswith(".class"))
    key = canon.digest_obj({"v": VERSION, "files": [[f, canon.sha256_file(os.path.join(classes_dir, f))] for f in files]})[:20]
    path = os.path.join(cache, "concerns", key + ".json")
    if os.path.exists(path):
        return canon.load(path)
    out = {}
    for i in range(0, len(files), 200):
        out.update(parse(_javap([os.path.join(classes_dir, f) for f in files[i:i + 200]])))
    canon.dump(path, out)
    return out


def _subclasses(ix):
    subs = {}
    for c, v in ix.items():
        for p in [v["super"]] + v["interfaces"]:
            subs.setdefault(p, set()).add(c)
    return subs


def _resolve(ix, subs, owner, sig):
    """Methods a call to owner.sig may run in the jar: the declaration found up the class
    chain, and every override below owner."""
    out, c = set(), owner
    while c in ix:
        if sig in ix[c]["methods"]:
            out.add(f"{c}.{sig}")
            break
        c = ix[c]["super"]
    todo = list(subs.get(owner, ()))
    seen = set()
    while todo:
        c = todo.pop()
        if c in seen:
            continue
        seen.add(c)
        if sig in ix.get(c, {}).get("methods", {}):
            out.add(f"{c}.{sig}")
        todo += subs.get(c, ())
    return out


def _field_flags(ix, owner, name):
    c = owner
    while c in ix:
        if name in ix[c]["fields"]:
            return c, ix[c]["fields"][name]
        c = ix[c]["super"]
    return None, None


def split_mid(mid):
    """'pkg.Cls.name(desc)ret' -> ('pkg.Cls', 'name(desc)ret')."""
    cls = mid.split("(")[0].rsplit(".", 1)[0]
    return cls, mid[len(cls) + 1:]


def concerns_of(ix, mid):
    """The concerns of one method's own code (not of what it calls)."""
    cls, sig = split_mid(mid)
    m = ix[cls]["methods"][sig]
    out = set()
    if "synchronized" in m["flags"]:
        out.add(f"sync:{mid}")
    if "native" in m["flags"]:
        out.add(f"native:{mid}")
    for op, owner, name, desc in m["insns"]:
        if op == "monitorenter":
            out.add(f"sync:{mid}")
        elif op in ("getstatic", "putstatic"):
            decl, flags = _field_flags(ix, owner, name)
            if decl is not None and "final" not in flags:
                out.add(f"static:{decl}.{name}")
            elif (owner, name) in _STREAMS:
                out.add(f"io:{owner}.{name}")
        elif op.startswith("invoke") or op == "new":
            member = name or "<init>"
            if owner.startswith(("java.net.", "javax.net.", "java.net.http.", "jdk.net.", "javax.ws.", "java.rmi.")):
                out.add(f"network:{owner}.{member}")
            elif owner.startswith(_REFLECT) or (owner == "java.lang.Class" and member in _REFLECT_CLASS):
                out.add(f"reflection:{owner}.{member}")
            elif owner in ("java.io.ObjectOutputStream", "java.io.ObjectInputStream"):
                out.add(f"serialization:{owner}")
            elif owner == "java.lang.Thread" or owner.startswith("java.util.concurrent."):
                if member not in ("currentThread", "interrupted", "isInterrupted"):
                    out.add(f"thread:{owner}.{member}")
            elif (owner, member) in _ENV:
                out.add(f"env:{owner}.{member}")
            elif owner.startswith(("java.io.File", "java.nio.file.", "java.nio.channels.", "java.io.RandomAccessFile")):
                out.add(f"io:{owner}.{member}")
    return out


def reach(ix, starts):
    """Methods of the indexed code reachable from `starts` (method ids), and the calls that
    leave it."""
    subs = _subclasses(ix)
    seen, todo = set(), sorted(starts)
    while todo:
        mid = todo.pop()
        if mid in seen:
            continue
        seen.add(mid)
        cls, sig = split_mid(mid)
        if "<clinit>()V" in ix[cls]["methods"]:
            todo.append(f"{cls}.<clinit>()V")        # a method runs only once its class is initialised
        for op, owner, name, desc in ix[cls]["methods"][sig]["insns"]:
            if op.startswith("invoke") and owner in ix:
                todo += sorted(_resolve(ix, subs, owner, name + desc) - seen)
            if op in ("invokestatic", "getstatic", "putstatic", "new") and owner in ix \
                    and "<clinit>()V" in ix[owner]["methods"]:
                todo.append(f"{owner}.<clinit>()V")    # class initialisation runs old code too
    return seen


def scan(ix, starts):
    """{"methods": n, "concerns": {concern: [first methods that have it]}} for code reachable
    from starts."""
    ms = reach(ix, {s for s in starts if split_mid(s)[1] in ix.get(split_mid(s)[0], {}).get("methods", {})})
    out = {}
    for mid in sorted(ms):
        for c in concerns_of(ix, mid):
            out.setdefault(c, [])
            if len(out[c]) < 3:
                out[c].append(mid)
    return {"version": VERSION, "methods": len(ms), "concerns": dict(sorted(out.items()))}


def starts_of(ix_new, classes):
    """Old-code methods a set of new classes calls (their start points in the old jar), plus
    the new classes' own methods (their own effects count too)."""
    starts = set()
    for c in classes:
        for sig in ix_new.get(c, {}).get("methods", {}):
            starts.add(f"{c}.{sig}")
    return starts


def network(concerns):
    return sorted(c for c in concerns if c.startswith("network:"))


if __name__ == "__main__":   # debugging aid: python3 -m architect.concerns <classes-dir> <method id>...
    import sys
    print(json.dumps(scan(index(os.environ.get("ARCHITECT_CACHE", ".cache"), sys.argv[1]), sys.argv[2:]), indent=1))
