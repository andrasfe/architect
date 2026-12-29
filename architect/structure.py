"""Source measures of methods and graph measures of classes (DESIGN.md §17.14).

Cyclomatic complexity and the CK metrics (architecture.py) come from bytecode. Some measures
that people use to judge a design need the source's structure, and some describe the class
graph as a whole. Outside tools compute them (PMD, SonarQube, jdeps), but none passes the rule
that architect's own dependencies are MIT or Apache-2.0. So architect computes them itself,
with the JDK's compiler API (com.sun.source, part of the JDK architect already runs) and its
own class graph:

  per method (Structure.java, on the source):
    npath       Nejmeh's NPath, as PMD's NPathComplexity rule counts it (the number of acyclic
                execution paths; it multiplies along a sequence, so it grows fast)
    cognitive   SonarSource's Cognitive Complexity (white paper 1.7): structure that breaks the
                linear flow, weighted by nesting
    statements  executable statements
  per program (from bytecode, over live top-level classes):
    class_deps        ordered pairs of classes where one refers to the other
    propagation_cost  MacCormack et al.: the share of (class, class) pairs, self included,
                      where the first reaches the second through dependencies (percent)
    nccd              Lakos: cumulative component dependency over that of a balanced binary
                      tree of the same size (below 1 is flatter than a balanced tree)
    wmc_max, rfc_max  the worst class's weighted methods and response set (CK)

Checked against the outside tools on Commons CLI 1.4 and its refactored tree: worst NPath 774
and 36, total cognitive complexity 481 and 387, as PMD and SonarQube report them.

Lambdas, anonymous and local classes count toward the member that contains them.
"""
import math
import os
import re
import subprocess

from architect import canon, hotspot

VERSION = "structure-1"
TOOL = os.path.join(os.path.dirname(os.path.abspath(__file__)), "suite", "Structure.java")
_PKG = re.compile(r"^\s*package\s+([\w.]+)\s*;", re.M)


def tool(cache, source=TOOL):
    """The directory with the compiled one-file tool `source`, built once per JDK and content."""
    name = os.path.basename(source)[:-5]
    key = canon.digest_obj([VERSION, canon.sha256_file(source), hotspot.java_version()])[:16]
    d = os.path.join(cache, f"{name.lower()}-tool", key)
    if not os.path.exists(os.path.join(d, f"{name}.class")):
        tmp = f"{d}.part{os.getpid()}"
        os.makedirs(tmp, exist_ok=True)
        r = subprocess.run(["javac", "-nowarn", "-d", tmp, source], capture_output=True, text=True)
        if r.returncode:
            raise hotspot.GateError(f"{name}.java does not compile:\n" + (r.stdout + r.stderr)[-2000:])
        try:
            os.replace(tmp, d)
        except OSError:
            if not os.path.exists(os.path.join(d, f"{name}.class")):
                raise
    return d


def rel_of(path):
    """A source file's path under its source root, from its package declaration."""
    m = _PKG.search(canon.read_text(path))
    return os.path.join(*(m.group(1).split(".") if m else []), os.path.basename(path))


def overlay(*layers):
    """{relative path: file} of a program's sources: later layers replace earlier ones. A layer
    is a source root (a directory) or a list of files (placed by their package)."""
    out = {}
    for layer in layers:
        if layer is None:
            continue
        if isinstance(layer, str):
            for dp, _, fs in os.walk(layer):
                for f in fs:
                    if f.endswith(".java") and f not in ("package-info.java", "module-info.java"):
                        p = os.path.join(dp, f)
                        out[os.path.relpath(p, layer)] = p
        else:
            for p in layer:
                out[rel_of(p)] = p
    return dict(sorted(out.items()))


def measure(cache, files, classpath):
    """{"Class.sig": [npath, cognitive, statements]} of every member in `files`, attributed
    against `classpath` (a jar or directory). Cached by the files' content."""
    files = sorted(files)
    key = canon.digest_obj([VERSION, canon.sha256_file(TOOL), hotspot.java_version(),
                            [canon.sha256_file(f) for f in files],
                            canon.sha256_file(classpath) if classpath and os.path.isfile(classpath) else classpath])[:24]
    p = os.path.join(cache, "structure", key + ".json")
    if os.path.exists(p):
        return canon.load(p)
    r = subprocess.run(["java", "-cp", tool(cache), "Structure", classpath or ""], input="\n".join(files) + "\n",
                       capture_output=True, text=True)
    if r.returncode == 3:
        raise hotspot.GateError("the sources do not resolve against the classpath, so their members cannot be named "
                                "as the bytecode names them (no member is measured):\n" + hotspot._quiet(r.stderr)[-3000:])
    if r.returncode:
        raise hotspot.GateError("the source measures failed:\n" + (r.stdout + r.stderr)[-3000:])
    out = {}
    for line in r.stdout.splitlines():
        parts = line.split("\t")
        if len(parts) == 5:
            out[f"{parts[0]}.{parts[1]}"] = [int(parts[2]), int(parts[3]), int(parts[4])]
    canon.dump(p, out)
    return out


_DESC = re.compile(r"\[*(?:[ZBCSIJFD]|L[^;]+;)")


def match(measured, methods):
    """Measured members keyed by the bytecode's method ids. Only a constructor's id can differ:
    an inner class's takes its outer instance first, an enum's its name and ordinal; such a
    constructor is matched when exactly those leading parameters are what is missing."""
    out = {m: v for m, v in measured.items() if m in methods}
    for mid, v in measured.items():
        if mid in methods or ".<init>(" not in mid:
            continue
        cls = mid.split(".<init>(")[0]
        params = _DESC.findall(mid.split(".<init>(")[1].split(")")[0])
        outer = "L" + cls.rsplit("$", 1)[0].replace(".", "/") + ";"
        for extra in ([outer], ["Ljava/lang/String;", "I"]):
            cand = f"{cls}.<init>(" + "".join(extra + params) + ")V"
            if cand in methods and cand not in measured:
                out[cand] = v
                break
    return out


def methods(measured, live):
    """[(npath, cognitive, statements, method)] of live members, worst first by npath."""
    return sorted(((v[0], v[1], v[2], m) for m, v in measured.items() if m in live), key=lambda x: (-x[0], x[3]))


def summary(rows, exempt=()):
    """The method goals' values from methods(). `exempt` methods are left out of the worst-method
    values, never out of the total (an exemption says a method may be complex, not that its
    complexity is free)."""
    worst = [r for r in rows if r[3] not in exempt]
    return {"npath_max": max((r[0] for r in worst), default=0), "cognitive_max": max((r[1] for r in worst), default=0),
            "cognitive": sum(r[1] for r in rows), "longest_method": max((r[2] for r in worst), default=0),
            "npath_over_200": sum(1 for r in worst if r[0] > 200), "measured_methods": len(rows)}


# ---------------------------------------------------------------- the class graph

def graph(deps):
    """Graph measures of {class: set of classes it depends on} (the classes are the nodes)."""
    nodes = sorted(deps)
    n = len(nodes)
    if not n:
        return {"class_deps": 0, "propagation_cost": 0.0, "nccd": 0.0}
    edges = sum(len(deps[c] - {c}) for c in nodes)
    reach_total = 0
    for c in nodes:
        seen, todo = {c}, [c]
        while todo:
            x = todo.pop()
            for y in deps.get(x, ()):
                if y in deps and y not in seen:
                    seen.add(y)
                    todo.append(y)
        reach_total += len(seen)
    balanced = (n + 1) * math.log2(n + 1) - n
    return {"class_deps": edges, "propagation_cost": round(100.0 * reach_total / (n * n), 1),
            "nccd": round(reach_total / balanced, 2) if balanced else 0.0}
