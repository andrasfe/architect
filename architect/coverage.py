"""Coverage of a tree's code (DESIGN.md §17.15): which lines and branch outcomes of the tree's
methods the checks actually run, measured through the debugger (Cover.java) while the
original's suite, the root cases and the recorded cases run on the tree. No class file is
rewritten and no coverage library is used (JaCoCo is EPL, OpenClover is not needed).

Probes come from the class files (javap -c -l): every line of the LineNumberTable, and every
conditional branch (if*, ifnull, ifnonnull) with its two destinations and every switch with
its distinct destinations. A branch outcome counts once its destination is reached from that
instruction. Results are pure functions of the classes and the runs, cached.
"""
import os
import re
import subprocess

from architect import canon, concerns, hotspot

VERSION = "coverage-1"
_IF = re.compile(r"^\s*(\d+): (if\w+|ifnull|ifnonnull)\s+(\d+)")
_INSN = re.compile(r"^\s*(\d+): (\w+)")
_SWITCH_ARM = re.compile(r"^\s*(?:-?\d+|default): (\d+)")


def probes(classes_dir, cls):
    """{sig: {"lines": [line...], "branches": {offset: [destination...]}}} of one class."""
    path = os.path.join(classes_dir, cls.replace(".", os.sep) + ".class")
    # -c with -l: newer JDKs (25) refuse -l alone and print no line table
    r = subprocess.run(["javap", "-c", "-l", "-p", "-s", path], capture_output=True, text=True)
    if r.returncode:
        raise concerns.ScanError(f"javap failed on {path}:\n{r.stdout}{r.stderr}")
    return _parse(r.stdout, cls)


def _parse(text, cls):
    out, cur, name, sw, last = {}, None, None, None, []
    for line in text.splitlines():
        s = line.strip()
        if line.startswith("  ") and not line.startswith("   ") and s.endswith(";"):
            cur, sw = None, None
            if s == "static {};":
                name = "<clinit>"
            elif "(" in s:
                tok = concerns.strip_generics(s[:-1]).split("(")[0].split()[-1]
                name = "<init>" if tok == cls or tok == cls.rsplit(".", 1)[-1] or "." in tok else tok
            else:
                name = None
            continue
        if s.startswith("descriptor:") and name:
            cur = name + s.split(":", 1)[1].strip()
            out[cur] = {"lines": set(), "branches": {}}
            name = None
            continue
        if not cur:
            continue
        if sw is not None:
            if s == "}":
                out[cur]["branches"][sw] = sorted(set(out[cur]["branches"][sw]))
                sw = None
            else:
                m = _SWITCH_ARM.match(s)
                if m:
                    out[cur]["branches"][sw].append(int(m.group(1)))
            continue
        m = _INSN.match(line)
        if m:
            off = int(m.group(1))
            # the instruction after a conditional branch is its fall-through destination
            while last:
                c, o, tgt = last.pop()
                out[c]["branches"][o] = sorted({tgt, off})
        m2 = _IF.match(line)
        if m2:
            last.append((cur, int(m2.group(1)), int(m2.group(3))))
            continue
        if m:
            if m.group(2) in ("tableswitch", "lookupswitch"):
                sw = off
                out[cur]["branches"][sw] = []
            continue
        if s.startswith("line "):
            out[cur]["lines"].add(int(s.split()[1].rstrip(":")))
    return {k: {"lines": sorted(v["lines"]), "branches": {o: d for o, d in sorted(v["branches"].items())}}
            for k, v in out.items()}


def all_probes(cache, classes_dir, classes):
    """probes() of many classes: javap on a hundred class files at a time, cached by content."""
    classes = sorted(classes)
    files = [os.path.join(classes_dir, c.replace(".", os.sep) + ".class") for c in classes]
    key = canon.digest_obj([VERSION, [[c, canon.sha256_file(f)] for c, f in zip(classes, files)],
                            concerns.javap_version(), canon.sha256_file(__file__)])[:20]
    path = os.path.join(cache, "coverage-probes", key + ".json")
    if os.path.exists(path):
        return {c: {s: dict(v, branches={int(o): d for o, d in v["branches"].items()}) for s, v in ms.items()}
                for c, ms in canon.load(path).items()}
    out = {}
    for i in range(0, len(files), 100):
        r = subprocess.run(["javap", "-c", "-l", "-p", "-s"] + files[i:i + 100], capture_output=True, text=True)
        chunks = re.split(r"(?m)^(?=Compiled from )", r.stdout)
        texts = [x for x in chunks if x.strip()]
        if len(texts) == len(files[i:i + 100]):
            for c, text in zip(classes[i:i + 100], texts):
                out[c] = _parse(text, c)
        else:                       # a class file without a SourceFile attribute: one at a time
            for c in classes[i:i + 100]:
                out[c] = probes(classes_dir, c)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    canon.dump(path, out)
    return out


def _spec(pr):
    spec = [["class", c] for c in sorted(pr)]
    for c, ms in sorted(pr.items()):
        for sig, v in sorted(ms.items()):
            for o, d in v["branches"].items():
                spec.append(["branch", c, sig, str(o), str(len(d))])
    return spec


def run(cache, pr, classpath, main, args, props=()):
    """Run `main args` under Cover.java with the probes `pr` (an argument recorder.OUT is a
    file the program writes); returns (lines, taken): sets of
    (cls, line) and (cls, sig, offset, destination). `props`: (name, file) system properties
    passed on (architect.scripts, architect.observers). Cached."""
    from architect import recorder
    harness = hotspot.compile_harness(cache)
    stamp = canon.load(os.path.join(harness, ".stamp.json"))["digest"]
    spec = _spec(pr)
    key = canon.digest_obj([VERSION, stamp, spec, [recorder._dir_digest(c) for c in classpath], main,
                            recorder.arg_key(args), [[k, canon.sha256_file(v)] for k, v in props],
                            hotspot.java_version()])[:20]
    d = os.path.join(cache, "coverage", key)
    out = os.path.join(d, "hits.tsv")
    args = [os.path.join(d, "program-out") if x == recorder.OUT else x for x in args]
    with canon.building(cache, out):
        if not os.path.exists(out):
            os.makedirs(d, exist_ok=True)
            sf = os.path.join(d, "spec.tsv")
            with open(sf, "w", encoding="utf-8", newline="\n") as f:
                f.write("\n".join("\t".join(x) for x in spec) + "\n")
            try:
                r = subprocess.run(["java"] + [f"-D{k}={v}" for k, v in props] +
                                   ["-cp", harness, "architect.harness.Cover", sf, out + ".part",
                                    os.pathsep.join([harness] + list(classpath)), main] + list(args),
                                   capture_output=True, text=True, timeout=7200)
            except subprocess.TimeoutExpired:
                raise hotspot.GateError("coverage run did not finish within two hours")
            if r.returncode == 3:
                raise hotspot.GateError("coverage run stopped: a case did not terminate")
            if r.returncode:
                raise hotspot.GateError("coverage failed:\n" + hotspot._quiet(r.stdout + r.stderr)[-3000:])
            os.replace(out + ".part", out)
    lines, taken = set(), set()
    for line in canon.read_lines(out):
        f = line.split("\t")
        if f[0] == "L":
            lines.add((f[1], int(f[2])))
        elif f[0] == "B":
            taken.add((f[1], f[2], int(f[3]), int(f[4])))
    return lines, taken


def summary(pr, lines, taken, methods=None):
    """Covered/total lines and branch outcomes, over all methods or the `methods` given
    (cls.sig); plus the uncovered lines per source file."""
    tl = cl = tb = cb = 0
    missed = {}
    for c, ms in pr.items():
        for sig, v in ms.items():
            if methods is not None and f"{c}.{sig}" not in methods:
                continue
            for ln in v["lines"]:
                tl += 1
                if (c, ln) in lines:
                    cl += 1
                else:
                    missed.setdefault(c.split("$")[0], set()).add(ln)
            for o, ds in v["branches"].items():
                for x in ds:
                    tb += 1
                    cb += (c, sig, o, x) in taken
    return {"lines": [cl, tl], "branches": [cb, tb],
            "line_rate": round(cl / tl, 4) if tl else None, "branch_rate": round(cb / tb, 4) if tb else None,
            "missed_lines": {k: sorted(v) for k, v in sorted(missed.items())}}
