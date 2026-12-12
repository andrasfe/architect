"""The concern scan (DESIGN.md §14.6): for each proposed child, everything the old code under
it can reach, and which of that is a concern two children could couple through.

A concern names a *resource* that code shares or an effect it has, so two children that touch
the same resource through different calls still collide (one sets a system property, the
other reads one). The methods that touch it are kept as evidence.

    static:<owner>.<field>           a static field that is not final, or a static final one
                                     that holds a mutable object (array, collection, map,
                                     builder, atomic, lock object)
    sync:<lock>                      a lock: a static field, a class, or this-of-a-class
    reflection:<owner>.<member>      Class.forName, java.lang.reflect, method handles, loaders
                                     (reported, but not a coupling by itself: see SHARED)
    thread:spawn | thread:locals     starting threads, executors, timers; ThreadLocal
    native:<method>                  a native method of the scanned code (reported only)
    env:<resource>                   system-properties, environment, clock, default-locale,
                                     default-timezone, randomness, runtime
    io:<resource>                    filesystem, stdout, stderr, stdin
    process:spawn                    ProcessBuilder, Runtime.exec
    network:<owner>.<member>         sockets (java.net, NIO channels), HTTP, TLS, RMI
    serialization:java-serialization Java serialization

The scan is untrusted and needs no proof: it only rejects splits early. It is deterministic
(the same bytecode and the same start methods give the same result), and its version is part
of every record key that uses it (§16.4).

Reachability is rapid type analysis over the bytecode (javap -v): a static or special call
reaches its declaration (inherited, or a default method of an interface); a virtual or
interface call reaches the override in every class instantiated in reachable code (and in the
start classes); a lambda or method reference reaches its target; a class's static
initialiser, and its superclasses', run when it is first used. JDK code may call back into
the scanned classes (toString, run, compare, ...): every instance method of an instantiated
class that does not override another scanned class's method is treated as reachable when the
class has a JDK supertype. Calls into the JDK are not followed; they are classified.
"""
import json
import os
import re
import subprocess

from architect import canon

VERSION = "concern-scan-3"
# Scan versions a run can choose (run.json "concern_scan"; default 3, what every earlier run
# recorded). 4: a JDK marker interface (Serializable, Cloneable, RandomAccess, EventListener:
# no methods) gives the JDK nothing to call back, so it no longer makes every instance method of
# a class reachable (DESIGN.md §17.18; the Commons CLI run's CommandLine is Serializable and
# capped seven parts at G1).
VERSIONS = {3: "concern-scan-3", 4: "concern-scan-4"}
MARKERS = {"java.io.Serializable", "java.lang.Cloneable", "java.util.RandomAccess", "java.util.EventListener"}


def version_of(config):
    """The scan version a run uses (run.json "concern_scan")."""
    v = (config or {}).get("concern_scan", 3)
    if v not in VERSIONS:
        raise ScanError(f"run.json concern_scan {v}: one of {sorted(VERSIONS)}")
    return v
CODE = __import__("hashlib").sha256(open(__file__, "rb").read()).hexdigest()[:12]   # caches follow the parser

# Network I/O does not run on jvm2lean's proof machine (JVM.run): every socket read and write
# is `unsupported` there, HTTP and TLS run only on the threads machine. A child that reaches
# a network concern stays unverified (G1) until that gap is closed.
NETWORK_GAP = "G-9"
NETWORK_ISSUE = 14         # jvm2lean#14: proofs over the threads machine (where HTTP and TLS run)


class ScanError(RuntimeError):
    pass


_NETWORK = ("java.net.", "javax.net.", "jdk.net.", "javax.ws.", "java.rmi.", "javax.rmi.", "sun.net.",
            "java.nio.channels.SocketChannel", "java.nio.channels.ServerSocketChannel",
            "java.nio.channels.DatagramChannel", "java.nio.channels.AsynchronousSocketChannel",
            "java.nio.channels.AsynchronousServerSocketChannel", "java.nio.channels.NetworkChannel",
            "java.nio.channels.spi.", "javax.naming.")
_REFLECT = ("java.lang.reflect.", "java.lang.invoke.", "java.lang.ClassLoader", "java.net.URLClassLoader",
            "java.util.ServiceLoader")
_REFLECT_CLASS = {"forName", "newInstance", "getMethod", "getMethods", "getDeclaredMethod", "getDeclaredMethods",
                  "getField", "getFields", "getDeclaredField", "getDeclaredFields", "getConstructor",
                  "getConstructors", "getDeclaredConstructor", "getDeclaredConstructors", "getClassLoader"}
_ENV = {
    ("java.lang.System", "getProperty"): "system-properties", ("java.lang.System", "getProperties"): "system-properties",
    ("java.lang.System", "setProperty"): "system-properties", ("java.lang.System", "setProperties"): "system-properties",
    ("java.lang.System", "clearProperty"): "system-properties", ("java.lang.Integer", "getInteger"): "system-properties",
    ("java.lang.Long", "getLong"): "system-properties", ("java.lang.Boolean", "getBoolean"): "system-properties",
    ("java.lang.System", "getenv"): "environment",
    ("java.lang.System", "currentTimeMillis"): "clock", ("java.lang.System", "nanoTime"): "clock",
    ("java.time.Clock", "*"): "clock", ("java.time.Instant", "now"): "clock", ("java.time.LocalDate", "now"): "clock",
    ("java.time.LocalDateTime", "now"): "clock", ("java.time.LocalTime", "now"): "clock",
    ("java.time.ZonedDateTime", "now"): "clock", ("java.time.OffsetDateTime", "now"): "clock",
    ("java.util.Date", "<init>"): "clock", ("java.util.Calendar", "getInstance"): "clock",
    ("java.util.Locale", "getDefault"): "default-locale", ("java.util.Locale", "setDefault"): "default-locale",
    ("java.util.TimeZone", "getDefault"): "default-timezone", ("java.util.TimeZone", "setDefault"): "default-timezone",
    ("java.time.ZoneId", "systemDefault"): "default-timezone",
    ("java.lang.Math", "random"): "randomness", ("java.lang.StrictMath", "random"): "randomness",
    ("java.util.Random", "<init>"): "randomness", ("java.security.SecureRandom", "*"): "randomness",
    ("java.util.concurrent.ThreadLocalRandom", "*"): "randomness", ("java.util.UUID", "randomUUID"): "randomness",
    ("java.lang.System", "exit"): "runtime", ("java.lang.Runtime", "exit"): "runtime", ("java.lang.Runtime", "halt"): "runtime",
    ("java.lang.Runtime", "addShutdownHook"): "runtime", ("java.lang.System", "gc"): "runtime",
    ("java.lang.System", "identityHashCode"): "identity-hash",
}
_STREAMS = {("java.lang.System", "out"): "stdout", ("java.lang.System", "err"): "stderr", ("java.lang.System", "in"): "stdin",
            ("java.lang.System", "setOut"): "stdout", ("java.lang.System", "setErr"): "stderr", ("java.lang.System", "setIn"): "stdin",
            ("java.lang.System", "console"): "stdout"}
# static final fields of these types hold state that can change behind `final`
_MUTABLE_TYPES = re.compile(
    r"^(\[|Ljava/util/(List|Map|Set|Collection|Deque|Queue|ArrayList|LinkedList|HashMap|LinkedHashMap|TreeMap|"
    r"HashSet|LinkedHashSet|TreeSet|Properties|Hashtable|Vector|Stack|ArrayDeque|PriorityQueue|IdentityHashMap|"
    r"WeakHashMap|EnumMap|EnumSet|BitSet|Random|SortedMap|SortedSet|NavigableMap|NavigableSet|Calendar|Date|"
    r"Iterator|ListIterator|Timer);|Ljava/util/concurrent/[\w/$]*;"
    r"|Ljava/lang/(StringBuilder|StringBuffer|Object|ThreadLocal|InheritableThreadLocal|Thread);"
    r"|Ljava/io/|Ljava/nio/)")
# concern kinds that couple two children when both reach the same one; the others (reflection,
# native) are reported as evidence for a person and for lessons, but are not a shared resource
SHARED = ("static:", "sync:", "env:", "io:", "process:", "network:", "serialization:", "thread:")

_ANY = re.compile(r"^\d+:\s+(\w+)(?:\s+(\S+))?(?:.*//\s+(\w+)\s+(.+))?$")
_INSN = re.compile(r"^\d+:\s+(invoke\w+|getstatic|putstatic|getfield|putfield|new|monitorenter)\b"
                   r"(?:\s+#\d+(?:,\s*\d+)?\s+//\s+(\w+)\s+(.+))?$")
_HANDLE = re.compile(r"REF_(\w+)\s+(\S+)")


def _javap(paths):
    r = subprocess.run(["javap", "-c", "-p", "-s", "-v"] + paths, capture_output=True, text=True)
    if r.returncode:
        raise ScanError(f"javap failed:\n{r.stdout}{r.stderr}")
    return r.stdout


_JAVAP_VERSION = {}


def javap_version():
    path = os.environ.get("PATH", "")
    if path not in _JAVAP_VERSION:
        r = subprocess.run(["javap", "-version"], capture_output=True, text=True)
        _JAVAP_VERSION[path] = r.stdout.strip() or "unknown"   # stderr carries JVM banners ("Picked up ..."), not the version
    return _JAVAP_VERSION[path]


def strip_generics(s):
    while "<" in s:
        t = re.sub(r"<[^<>]*>", "", s)
        if t == s:
            break
        s = t
    return s


def _owner_member(cls, t):
    """'java/lang/String.indexOf:(I)I' -> ('java.lang.String', 'indexOf', '(I)I')."""
    name, _, desc = t.partition(":")
    if "." in name.split("(")[0]:
        owner, name = name.rsplit(".", 1)
    else:
        owner = cls
    return owner.strip('"').replace("/", "."), name.strip('"'), desc


def parse(text):
    """javap -c -p -s -v output of one or more classes ->
    {class: {super, interfaces, kind, fields: {name: [flags, desc]}, methods: {name+desc: {flags, insns}}}}.
    An instruction is [op, owner, member, desc]; an invokedynamic is replaced by the method
    handles of its bootstrap arguments, as op "handle"."""
    classes, cls, current, pending, section = {}, None, None, None, None
    for line in text.splitlines():
        s = line.strip()
        if line.startswith("Classfile ") or line.startswith("Compiled from"):
            section = "head"
            continue
        if section == "head" and not line.startswith(" ") and s:
            head = strip_generics(s).split()
            kw = next((i for i, w in enumerate(head) if w in ("class", "interface", "enum", "record")), None)
            if kw is None:
                continue
            cls = head[kw + 1]
            rest = " ".join(head[kw + 2:])
            kind = "interface" if head[kw] == "interface" else "class"
            m_ext = re.search(r"extends ([\w.$, ]+?)(?: implements |$)", rest)
            m_imp = re.search(r"implements ([\w.$, ]+)$", rest)
            ext = [x.strip() for x in m_ext.group(1).split(",")] if m_ext else []
            imps = [x.strip() for x in m_imp.group(1).split(",")] if m_imp else []
            if kind == "interface":
                sup, imps = "java.lang.Object", ext
            else:
                sup = ext[0] if ext else ("java.lang.Object" if cls != "java.lang.Object" else None)
            classes[cls] = {"super": sup, "interfaces": sorted(imps), "kind": kind, "fields": {}, "methods": {}}
            section = "attrs"
            continue
        if cls is None:
            continue
        if section == "attrs":
            if s.startswith("super_class:") and "//" in s:
                classes[cls]["super"] = s.split("//", 1)[1].strip().replace("/", ".")
            if s == "Constant pool:":
                section = "pool"
            continue
        if section == "pool":
            if line == "{":
                section = "members"
            continue
        if section == "members":
            if line == "}":
                section, current, pending = "tail", None, None
                continue
            if line.startswith("  ") and not line.startswith("   ") and s.endswith(";"):
                words = strip_generics(s[:-1])
                if "(" in words or words == "static {}":
                    if words == "static {}":
                        name = "<clinit>"
                    else:
                        tok = words.split("(")[0].split()[-1]
                        name = "<init>" if "." in tok or tok == cls else tok   # constructors print the class name
                    pending = ["m", name, None]
                else:
                    pending = ["f", words.split()[-1], None]
                current = None
                continue
            if pending and s.startswith("descriptor:"):
                pending[2] = s.split(":", 1)[1].strip()
                continue
            if pending and s.startswith("flags:"):
                flags = sorted({f[4:].lower() for f in re.findall(r"ACC_\w+", s)})
                kind, name, desc = pending
                pending = None
                if kind == "f":
                    classes[cls]["fields"][name] = [flags, desc]
                else:
                    current = name + desc
                    classes[cls]["methods"][current] = {"flags": flags, "insns": []}
                    raw = []
                continue
            if current is None:
                continue
            ra = _ANY.match(s)
            if ra:
                raw.append(ra.groups())
            m = _INSN.match(s)
            if not m:
                continue
            op, kind, t = m.groups()
            insns = classes[cls]["methods"][current]["insns"]
            if op == "putstatic" and current == "<clinit>()V" and len(raw) >= 3 and \
                    raw[-2][0] in ("newarray", "anewarray") and raw[-3][0] == "iconst_0":
                classes[cls].setdefault("empty_arrays", []).append(_owner_member(cls, t)[1])
            if op == "monitorenter":
                insns.append(["monitorenter", _lock(cls, current, classes[cls]["methods"][current]["flags"], raw), "", ""])
            elif op == "invokedynamic" and kind == "InvokeDynamic":
                bsm = int(t.split(":")[0].lstrip("#"))
                insns.append(["indy", str(bsm), "", ""])
            elif kind in ("Method", "InterfaceMethod", "Field"):
                insns.append([op, *_owner_member(cls, t)])
            elif kind == "class":
                insns.append([op, t.strip('"').replace("/", "."), "", ""])
            continue
        # after the members: attributes and the bootstrap table, read by _finish
    return classes


def _lock(cls, method, flags, raw):
    """Which monitor a monitorenter takes, from the instruction that pushed it (javac emits
    `<push>; dup; astore; monitorenter`). Unknown pushers give one conservative name."""
    ops = [r for r in raw[:-1] if not (r[0] == "dup" or r[0].startswith("astore"))]
    if not ops:
        return "unknown"
    op, arg, kind, t = ops[-1]
    if op == "getstatic" and kind == "Field":
        o, n, _ = _owner_member(cls, t)
        return f"static:{o}.{n}"
    if op in ("ldc", "ldc_w") and kind == "class":
        return f"class:{t.strip().strip(chr(34)).replace('/', '.')}"
    if op == "aload_0" and "static" not in flags:
        return f"instance:{cls}"
    return "unknown"


def _finish(classes, text):
    """Second pass for the bootstrap table: attach every bootstrap method's handle arguments
    to the invokedynamic instructions that use it."""
    for block in re.split(r"(?m)^Classfile ", text):
        m = re.search(r"(?m)^\s*this_class: #\d+\s+// (\S+)$", block)
        if not m:
            continue
        cls = m.group(1).replace("/", ".")
        if cls not in classes:
            continue
        table = {}
        bs = block.split("\nBootstrapMethods:\n", 1)
        if len(bs) == 2:
            cur = None
            for line in bs[1].splitlines():
                s = line.strip()
                mm = re.match(r"^(\d+): #\d+ ", s)
                if mm and line.startswith("  ") and not line.startswith("   "):
                    cur = int(mm.group(1))
                    table[cur] = []
                    continue
                if not line.startswith("  "):
                    break
                h = _HANDLE.search(s)
                if h and cur is not None and s.startswith("#"):
                    table[cur].append(list(_owner_member(cls, h.group(2))))
        for meth in classes[cls]["methods"].values():
            out = []
            for i in meth["insns"]:
                if i[0] == "indy":
                    out += [["handle", *hd] for hd in table.get(int(i[1]), [])]
                else:
                    out.append(i)
            meth["insns"] = out
    return classes


def index(cache, classes_dir):
    """The parsed bytecode of every class under classes_dir, cached by its content, the scan
    version and the javap that read it."""
    files = sorted(os.path.relpath(os.path.join(dp, f), classes_dir)
                   for dp, _, fs in os.walk(classes_dir) for f in fs if f.endswith(".class"))
    key = canon.digest_obj({"v": VERSION, "code": CODE, "javap": javap_version(),
                            "files": [[f, canon.sha256_file(os.path.join(classes_dir, f))] for f in files]})[:20]
    path = os.path.join(cache, "concerns", key + ".json")
    if os.path.exists(path):
        return canon.load(path)
    out = {}
    for i in range(0, len(files), 100):
        text = _javap([os.path.join(classes_dir, f) for f in files[i:i + 100]])
        out.update(_finish(parse(text), text))
    canon.dump(path, out)
    return out


# ---------------------------------------------------------------- the class hierarchy

def _supers(ix, c):
    """c's proper supertypes (classes and interfaces), scanned or not, nearest first."""
    out, todo = [], [c]
    while todo:
        x = todo.pop(0)
        v = ix.get(x)
        if v is None:
            continue
        for p in ([v["super"]] if v["super"] else []) + v["interfaces"]:
            if p not in out:
                out.append(p)
                todo.append(p)
    return out


def _is_subtype(ix, c, owner):
    return c == owner or owner in _supers(ix, c)


def _lookup(ix, c, sig):
    """The method a call of sig on an object of class c runs: up the superclass chain, then
    default methods of its interfaces."""
    x = c
    while x in ix:
        m = ix[x]["methods"].get(sig)
        if m is not None and "abstract" not in m["flags"]:
            return f"{x}.{sig}"
        x = ix[x]["super"]
    for i in _supers(ix, c):
        m = ix.get(i, {}).get("methods", {}).get(sig)
        if m is not None and "abstract" not in m["flags"] and ix[i]["kind"] == "interface":
            return f"{i}.{sig}"
    return None


def _declared(ix, owner, sig):
    """The declaration a static or special call names (the class itself or inherited)."""
    x = owner
    while x in ix:
        if sig in ix[x]["methods"]:
            return f"{x}.{sig}"
        x = ix[x]["super"]
    for i in _supers(ix, owner):
        if sig in ix.get(i, {}).get("methods", {}):
            return f"{i}.{sig}"
    return None


def _initialisers(ix, c):
    """Static initialisers that run when c is first used: c's and its superclasses'."""
    out, x = [], c
    while x in ix:
        if "<clinit>()V" in ix[x]["methods"]:
            out.append(f"{x}.<clinit>()V")
        x = ix[x]["super"]
    return out


def _callbacks(ix, c, version=3):
    """Instance methods JDK code may call on an object of class c (toString in a string
    concatenation, compareTo in a sort, run on an executor, ...): when c has a JDK supertype
    other than Object, or declares one of Object's callbacks, every instance method that c
    runs for a signature declared in c or a scanned supertype."""
    sups = _supers(ix, c)
    sigs = set()
    for x in [c] + [s for s in sups if s in ix]:
        for sig, m in ix[x]["methods"].items():
            if "static" not in m["flags"] and not sig.startswith("<"):
                sigs.add(sig)
    ignore = {"java.lang.Object"} | (MARKERS if version >= 4 else set())
    jdk_super = any(s not in ix and s not in ignore for s in sups)
    if not jdk_super and not any(sig.split("(")[0] in ("toString", "equals", "hashCode", "compareTo", "finalize", "close")
                                 for sig in sigs):
        return []
    return sorted({t for t in (_lookup(ix, c, sig) for sig in sigs) if t})


def split_mid(mid):
    """'pkg.Cls.name(desc)ret' -> ('pkg.Cls', 'name(desc)ret')."""
    cls = mid.split("(")[0].rsplit(".", 1)[0]
    return cls, mid[len(cls) + 1:]


def resolve_start(ix, mid):
    """Methods a start point stands for: its declaration (or the inherited one), and, when it
    is abstract or virtual, every override in the scanned code (callers are outside the scan,
    so any subclass may be the receiver). Raises ScanError if it names nothing."""
    cls, sig = split_mid(mid)
    if cls not in ix:
        raise ScanError(f"start {mid}: class {cls} is not in the scanned code")
    d = _declared(ix, cls, sig)
    if d is None:
        raise ScanError(f"start {mid}: no such method in {cls} or its supertypes")
    out = {d} if "abstract" not in ix[split_mid(d)[0]]["methods"][sig]["flags"] else set()
    if "static" not in ix[split_mid(d)[0]]["methods"][sig]["flags"]:
        for c in sorted(ix):
            if c != cls and _is_subtype(ix, c, cls):
                t = _lookup(ix, c, sig)
                if t:
                    out.add(t)
    return out


# ---------------------------------------------------------------- concerns of one method

def _env(owner, member):
    return _ENV.get((owner, member)) or _ENV.get((owner, "*"))


def concerns_of(ix, mid):
    """The concerns of one method's own code (not of what it calls)."""
    cls, sig = split_mid(mid)
    m = ix[cls]["methods"][sig]
    out = set()
    if "synchronized" in m["flags"]:
        out.add(f"sync:class:{cls}" if "static" in m["flags"] else f"sync:instance:{cls}")
    if "native" in m["flags"]:
        out.add(f"native:{mid}")
    in_clinit = sig == "<clinit>()V"
    for op, owner, name, desc in m["insns"]:
        if op == "monitorenter":
            out.add(f"sync:{owner}")
        elif op in ("getstatic", "putstatic"):
            if (owner, name) in _STREAMS:
                out.add(f"io:{_STREAMS[(owner, name)]}")
                continue
            decl, fl = _field(ix, owner, name)
            if decl is None:
                continue
            flags, fdesc = fl
            if in_clinit and decl == cls:
                continue          # a class initialising its own fields shares nothing yet
            if "final" in flags and name in ix[decl].get("empty_arrays", []):
                continue          # a final empty array cannot hold anything
            if "final" not in flags or _MUTABLE_TYPES.match(fdesc or ""):
                out.add(f"static:{decl}.{name}")
        elif op.startswith("invoke") or op in ("new", "handle"):
            member = name or "<init>"
            if owner.startswith(_NETWORK):
                out.add(f"network:{owner}.{member}")
            elif owner == "java.lang.reflect.Array" and member in ("getLength", "get", "newInstance"):
                pass              # plain array access
            elif owner.startswith(_REFLECT) or (owner == "java.lang.Class" and member in _REFLECT_CLASS):
                out.add(f"reflection:{owner}.{member}")
            elif owner in ("java.io.ObjectOutputStream", "java.io.ObjectInputStream"):
                out.add("serialization:java-serialization")
            elif owner == "java.lang.ProcessBuilder" or (owner == "java.lang.Runtime" and member == "exec"):
                out.add("process:spawn")
            elif _env(owner, member):
                out.add(f"env:{_env(owner, member)}")
            elif (owner, member) in _STREAMS:
                out.add(f"io:{_STREAMS[(owner, member)]}")
            elif owner in ("java.lang.ThreadLocal", "java.lang.InheritableThreadLocal"):
                out.add("thread:locals")
            elif (owner == "java.lang.Thread" and member in ("start", "<init>", "ofPlatform", "ofVirtual",
                                                             "startVirtualThread")) \
                    or owner in ("java.util.Timer", "java.util.concurrent.Executors", "java.util.concurrent.ForkJoinPool",
                                 "java.util.concurrent.ThreadPoolExecutor",
                                 "java.util.concurrent.ScheduledThreadPoolExecutor") \
                    or (owner == "java.util.concurrent.CompletableFuture" and member.endswith("Async")) \
                    or (owner in ("java.util.concurrent.Executor", "java.util.concurrent.ExecutorService")
                        and member in ("execute", "submit", "invokeAll", "invokeAny")):
                out.add("thread:spawn")
            elif owner.startswith(("java.io.File", "java.nio.file.", "java.nio.channels.", "java.io.RandomAccessFile",
                                   "java.util.zip.ZipFile", "java.util.jar.JarFile")):
                out.add("io:filesystem")
    return out


def _field(ix, owner, name):
    x = owner
    while x in ix:
        if name in ix[x]["fields"]:
            return x, ix[x]["fields"][name]
        for i in ix[x]["interfaces"]:
            if name in ix.get(i, {}).get("fields", {}):
                return i, ix[i]["fields"][name]
        x = ix[x]["super"]
    return None, None


# ---------------------------------------------------------------- reachability

def reach(ix, starts, live=(), outside=(), stop=(), stopped=None, version=3):
    """Methods of the scanned code reachable from `starts` (method ids).

    A call whose owner is a scanned type reaches the target in every scanned subtype (class
    hierarchy analysis): the receiver may have been made anywhere, also outside the scan or
    inside a container. A call whose owner is a JDK type (Object.toString, Runnable.run,
    List.get) reaches only the classes known to be instantiated (rapid type analysis):
    classes made with `new` in reachable code, the `live` classes (new code's own classes),
    and every scanned subtype of an `outside` type (the boundary types callers may pass in).
    A method in `stop` (a settled boundary entry the new code calls, DESIGN.md §5.2a) is not
    followed: what it does is its roots' business, not the caller's; it is added to `stopped`."""
    seen, todo = set(), []
    live_set, jdk_calls = set(), set()

    def add(mid):
        if mid in stop:
            if stopped is not None:
                stopped.add(mid)
            return
        if mid and mid not in seen:
            todo.append(mid)

    def make_live(c):
        if c in live_set or c not in ix:
            return
        live_set.add(c)
        for i in _initialisers(ix, c):
            add(i)
        for owner, sig in sorted(jdk_calls):
            if _is_subtype(ix, c, owner):
                add(_lookup(ix, c, sig))
        for cb in _callbacks(ix, c, version):
            add(cb)

    def virtual(owner, sig):
        if owner in ix:
            for c in sorted(ix):
                if ix[c]["kind"] != "interface" and _is_subtype(ix, c, owner):
                    add(_lookup(ix, c, sig))
            add(_lookup(ix, owner, sig) if ix[owner]["kind"] != "interface" else None)
        elif (owner, sig) not in jdk_calls:
            jdk_calls.add((owner, sig))
            for c in sorted(live_set):
                if _is_subtype(ix, c, owner):
                    add(_lookup(ix, c, sig))

    for s_ in sorted(starts):
        for r in resolve_start(ix, s_):
            add(r)
    for c in sorted(live):
        make_live(c)
    for t in sorted(outside):
        for c in sorted(ix):
            if ix[c]["kind"] != "interface" and _is_subtype(ix, c, t):
                make_live(c)
    while todo:
        mid = todo.pop()
        if mid in seen:
            continue
        seen.add(mid)
        cls, sig = split_mid(mid)
        for i in _initialisers(ix, cls):
            add(i)
        for op, owner, name, desc in ix[cls]["methods"][sig]["insns"]:
            if op in ("getstatic", "putstatic"):
                for i in _initialisers(ix, owner):
                    add(i)
            elif op == "new":
                make_live(owner)
            elif op in ("invokestatic", "invokespecial"):
                add(_declared(ix, owner, name + desc))
                for i in _initialisers(ix, owner) if op == "invokestatic" else ():
                    add(i)
            elif op in ("invokevirtual", "invokeinterface"):
                virtual(owner, name + desc)
            elif op == "handle":
                if name == "<init>":
                    make_live(owner)
                    add(_declared(ix, owner, name + desc))
                elif owner in ix:
                    d = _declared(ix, owner, name + desc)
                    add(d)
                    if d and "static" not in ix[split_mid(d)[0]]["methods"][name + desc]["flags"]:
                        virtual(owner, name + desc)
    return seen


def scan(ix, starts, live=(), outside=(), stop=(), version=3):
    """{"methods": n, "concerns": {concern: [first methods that have it]}} for the code
    reachable from starts; with "uses", the settled entries in `stop` it reaches (not
    followed)."""
    stopped = set()
    ms = reach(ix, starts, live, outside, set(stop), stopped, version)
    out = {}
    for mid in sorted(ms):
        for c in concerns_of(ix, mid):
            out.setdefault(c, [])
            if len(out[c]) < 3:
                out[c].append(mid)
    res = {"version": VERSIONS[version], "methods": len(ms), "concerns": dict(sorted(out.items()))}
    if stopped:
        res["uses"] = sorted(stopped)
    return res


def with_nested(ix, classes):
    """The declared classes and every class nested in them (Outer$Inner, Outer$1)."""
    return sorted(c for c in ix if any(c == d or c.startswith(d + "$") for d in classes))


def starts_of(ix, classes):
    """Start points of new code: every method of the declared classes and of their nested
    classes (their own effects count, and they are what calls the old code)."""
    starts = set()
    for c in with_nested(ix, classes):
        for sig, m in ix[c]["methods"].items():
            if "abstract" not in m["flags"]:
                starts.add(f"{c}.{sig}")
    return starts


def network(concerns):
    return sorted(c for c in concerns if c.startswith("network:"))


if __name__ == "__main__":   # debugging aid: python3 -m architect.concerns <classes-dir> <method id>...
    import sys
    print(json.dumps(scan(index(os.environ.get("ARCHITECT_CACHE", ".cache"), sys.argv[1]), sys.argv[2:]), indent=1))
