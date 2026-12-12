"""The mechanical part of a wave, from the original's bytecode and Javadoc (DESIGN.md §17.10).

A wave (AGENTS.md, `grow`) has a mechanical part and a part that needs judgment. The
mechanical part is computed here, so the agent writes only the statements, oracles and cases:

  * entries: the public and protected methods the named classes declare (constructors,
    synthetic and bridge methods aside) that the boundary does not have yet;
  * types: program types in those signatures that the boundary does not have yet;
  * exceptions: program exception classes that the entries can throw (thrown by code in their
    class-hierarchy closure, or named in a signature), not in the boundary yet;
  * evidence: each entry's Javadoc, at its exact lines, quoted as fragments of the comment
    itself (first sentence, then each block tag), so the evidence gate accepts it as written;
  * root skeletons: one root per class with its entries and evidence ids, and a statement file
    that says what is still to be written;
  * hints (scaffold.json): per entry, whether it is static, its parameter types, what its
    Javadoc says about null, and the original test files that call a method of that name
    (where root cases can be recorded from).

The result is not growable until the TODO parts are written: `grow` will say what is missing.
Deterministic: the same run and class list give the same files.
"""
import os
import re

from architect import adequacy, architecture, canon, concerns, gates, target

VERSION = "scaffold-1"


def _desc_types(sig):
    return re.findall(r"L([\w/$]+);", sig[sig.index("("):])


def _params(sig):
    d = sig[sig.index("(") + 1:sig.index(")")]
    out, i = [], 0
    while i < len(d):
        j = i
        while d[j] == "[":
            j += 1
        if d[j] == "L":
            k = d.index(";", j)
            out.append(d[i:j].replace("[", "[]") + d[j + 1:k].replace("/", "."))
            i = k + 1
        else:
            out.append(d[i:j].replace("[", "[]") + {"I": "int", "J": "long", "Z": "boolean", "D": "double", "F": "float",
                                                    "C": "char", "B": "byte", "S": "short"}[d[j]])
            i = j + 1
    return out


def javadoc(text, first_line, name=None):
    """(first line, last line) of the Javadoc comment right above the declaration whose code
    starts at first_line, or None. Walks up over the header and annotations only: never past a
    class header, and the lines between the comment and the code must name the method."""
    lines = text.split("\n")
    k = first_line - 1
    head_end = k
    # up to the declaration header: the line where the code begins may be the header itself
    while k > 0 and not lines[k - 1].strip().endswith("*/"):
        s = lines[k - 1].strip()
        if s.endswith(";") or s.endswith("}") or k < first_line - 12 or \
                re.search(r"\b(class|interface|enum)\s+\w", s):
            return None
        k -= 1
    if k == 0:
        return None
    end = k
    header = "\n".join(lines[end:head_end + 1])
    if name and not re.search(r"\b" + re.escape(name) + r"\s*\(", header):
        return None
    while k > 0 and "/**" not in lines[k - 1]:
        if "*/" in lines[k - 1] and k != end:
            return None
        k -= 1
    if k == 0 or not lines[k - 1].strip().startswith("/**"):
        return None
    return k, end


def fragments(text, a, b):
    """Quote fragments of a Javadoc block (lines a..b): its first sentence, then each block tag,
    each cut to 150 characters, all exact substrings of the normalised comment."""
    s = gates._norm("\n".join(text.split("\n")[a - 1:b]))
    s = s.replace("*/", "").strip()
    parts = re.split(r"(?=@(?:param|return|throws|exception|deprecated|since)\b)", s)
    out = []
    body = parts[0].strip()
    if body:
        m = re.search(r"\.\s", body + " ")
        out.append(body[:m.start() + 1 if m else len(body)][:150].strip())
    for p in parts[1:]:
        p = p.strip()
        if p:
            out.append(p[:150].strip())
    return [f for f in out if f]


def _next_ids(run):
    """Numbers after the highest root id and evidence id the run has."""
    st = run.roots()["statements"]
    r = max([int(k[1:]) for k in st if k[1:].isdigit()] + [0]) + 1
    ev = {e for v in st.values() for e in v.get("evidence", [])}
    for f in ("harvest/evidence.json",):
        if os.path.exists(run.p(f)):
            ev |= {e["id"] for e in canon.load(run.p(f)).get("evidence", [])}
    e = max([int(x[1:]) for x in ev if x[1:].isdigit()] + [0]) + 1
    return r, e


def scaffold(run, classes, out, name, first_root=None, first_evidence=None, force=False):
    from architect import machine
    if os.path.exists(os.path.join(out, "wave.json")) and not force:
        raise machine.Rejected("state", f"{out}/wave.json exists: scaffold writes a new wave (--force overwrites it)")
    nr, ne = _next_ids(run)
    first_root = first_root or nr
    first_evidence = first_evidence or ne
    ins = machine.inputs(run)
    ix = concerns.index(run.cache, ins["classes"])
    b = canon.load(run.p("boundary.json"))
    have_e, have_t, have_x = set(b["entries"]), set(b.get("types", [])), set(b.get("exceptions", []))
    missing = [c for c in classes if c not in ix]
    if missing:
        raise machine.Rejected("syntax", f"not classes of the original: {missing}")
    subs, memo = architecture._subtypes(ix), {}
    entries, types, excs, evidence, roots, hints = [], [], set(), [], {}, {}
    tests_dir = ins.get("tests")
    test_texts = {}
    if tests_dir:
        for dp, _, fs in os.walk(tests_dir):
            for f in sorted(fs):
                if f.endswith(".java"):
                    p = os.path.join(dp, f)
                    test_texts[os.path.relpath(p, tests_dir).replace(os.sep, "/")] = canon.read_text(p)
    rno, eno = first_root, first_evidence
    for c in classes:
        rel = architecture.top(c).replace(".", "/") + ".java"
        src = os.path.join(ins["sources"], rel)
        text = canon.read_text(src) if os.path.exists(src) else None
        lines = adequacy.line_ranges(ins["classes"], c)
        mine, ev_ids = [], []
        for sig, m in sorted(ix[c]["methods"].items()):
            fl = set(m["flags"])
            if sig.startswith("<") or {"synthetic", "bridge"} & fl or not {"public", "protected"} & fl:
                continue
            mid = f"{c}.{sig}"
            if mid in have_e:
                continue
            mine.append(mid)
            for t in _desc_types(sig):
                t = t.replace("/", ".")
                if t in ix:
                    if target._throwable(ix, t):
                        excs.add(t)
                    elif t not in have_t and t not in types:
                        types.append(t)
            for x in architecture.closure(ix, subs, [mid], memo):
                xc, xs = concerns.split_mid(x)
                for o, owner, _, _ in ix[xc]["methods"][xs]["insns"]:
                    if o == "new" and owner in ix and target._throwable(ix, owner):
                        excs.add(owner)
            h = {"static": "static" in fl, "params": _params(sig), "evidence": None}
            jd = javadoc(text, lines[sig][0], sig.split("(")[0]) if text and sig in lines else None
            if jd:
                fr = fragments(text, *jd)
                if fr:
                    eid = f"E{eno}"
                    eno += 1
                    evidence.append({"id": eid, "kind": "javadoc", "source": "main", "file": rel,
                                     "lines": [jd[0], jd[1]], "quote": " … ".join(fr)})
                    ev_ids.append(eid)
                    h["evidence"] = eid
                    block = "\n".join(text.split("\n")[jd[0] - 1:jd[1]])
                    h["null"] = sorted({ln.strip() for ln in gates._norm(block).split("@") if "null" in ln})[:4]
            mname = sig.split("(")[0]
            h["tests"] = sorted(f for f, t in test_texts.items() if re.search(r"\." + re.escape(mname) + r"\s*\(", t))[:10]
            hints[mid] = h
        if not mine:
            continue
        if c not in have_t and not target._throwable(ix, c) and c not in types:
            types.insert(0, c)
        rid = f"R{rno}"
        rno += 1
        roots[rid] = {"lean": f"statements/{rid}.lean", "depends": [], "entries": mine, "evidence": ev_ids,
                      "oracle_sources": []}
        entries += mine
    excs = sorted(excs - have_x)
    types += [e for e in excs if e not in have_t and e not in types]      # an exception type is a type too
    wave = {"_doc": f"Wave {name}, scaffolded by `architect scaffold` ({VERSION}) from {', '.join(classes)}. TODO: "
                    "the statements, the oracle and the cases; trim entries that are out of scope.",
            "name": name,
            "boundary": {"entries": entries, "types": types, "observers": [], "exceptions": excs},
            "group": {"oracle_class": "TODO", "cases": "cases.json"},
            "roots": roots,
            "evidence": evidence,
            "observations": {f"what {name} pins and leaves free": {"value": "TODO"}}}
    os.makedirs(os.path.join(out, "statements"), exist_ok=True)
    canon.dump(os.path.join(out, "wave.json"), wave)
    for rid, r in roots.items():
        p = os.path.join(out, r["lean"])
        if not os.path.exists(p):
            with open(p, "w", encoding="utf-8", newline="\n") as f:
                f.write(f"-- {rid}: TODO, the statement over\n" + "".join(f"--   {e}\n" for e in r["entries"]))
    check = gates.evidence(evidence, machine._source_roots(run, ins))
    canon.dump(os.path.join(out, "scaffold.json"), {"version": VERSION, "classes": classes, "entries": hints,
                                                    "evidence_check": check["status"],
                                                    "todo": ["statements/*.lean", "oracle sources and group.oracle_class",
                                                             "cases.json", "observers for new types",
                                                             "observations"]})
    return {"result": "scaffolded", "dir": out, "entries": len(entries), "types": len(types),
            "exceptions": len(excs), "roots": sorted(roots), "evidence": len(evidence),
            "evidence_check": check["status"], "violations": check["violations"][:5],
            "without_javadoc": sorted(m for m, h in hints.items() if not h["evidence"])}


# ---------------------------------------------------------------- a wave of recorded cases (§17.17)

RECORDED_ORACLE = """package {pkg};

/**
 * The oracle of the recorded root {rid} (wave {name}, written by `architect scaffold --recorded`):
 * every recorded call is admitted and its outcome is pinned, so the gates compare it with the
 * original's (outcome, value through the observers, identity, exception class).
 */
public final class RecordedOracle implements architect.harness.Oracle {{
    @Override
    public String check(String entry, Object[] args, Object result, Throwable thrown) {{
        return null;
    }}
}}
"""


LEAN_CASE_LIMIT = 4096          # elements of a string or array argument a Lean case states in full
CASE_BYTES = 8192               # a recorded case with its scripts, as JSON
CASES_PER_ENTRY = 150


def _hexunits(s):
    return [int(s[i:i + 4], 16) for i in range(0, len(s), 4)]


def _split_top(s):
    """`a,b{c,d},e` -> [a, b{c,d}, e] (braces and brackets nest)."""
    out, depth, cur = [], 0, ""
    for ch in s:
        if ch in "{[":
            depth += 1
        elif ch in "}]":
            depth -= 1
        if ch == "," and depth == 0:
            out.append(cur)
            cur = ""
        else:
            cur += ch
    if cur:
        out.append(cur)
    return out


def _lean_list(xs):
    return "[" + ", ".join(str(x) if not isinstance(x, int) or x >= 0 else f"({x})" for x in xs) + "]"


def _lean_units(us):
    """Code units as Lean: a short list as is, a longer one as hex (Architect.U), which Lean
    elaborates in a fraction of the time."""
    return _lean_list(us) if len(us) <= 8 else "(Architect.U \"" + "".join(f"{u:04x}" for u in us) + "\")"


def _lean_bytes(bs):
    return _lean_list(bs) if len(bs) <= 8 else "(Architect.B \"" + "".join(f"{b & 0xff:02x}" for b in bs) + "\")"


def _lean_arg(tok):
    """A case argument (harness encoding) as an Architect.Arg, or None if Lean observers cannot
    state it (objects, scripts, other arrays)."""
    k = tok[:1]
    if k == "N":
        return "Architect.Arg.null"
    if k and k in "IBH":
        return f"Architect.Arg.int ({int(tok[1:])})"
    if k == "Z":
        return f"Architect.Arg.int {1 if tok[1:] == '1' else 0}"
    if k == "C":
        return f"Architect.Arg.int {int(tok[1:], 16)}"
    if k == "J":
        return f"Architect.Arg.long ({int(tok[1:])})"
    if k == "S":
        us = _hexunits(tok[1:])
        return None if len(us) > LEAN_CASE_LIMIT else f"Architect.Arg.str {_lean_units(us)}"
    if tok.startswith("VB{") or tok.startswith("VC{"):
        parts = _split_top(tok[3:-1])
        if len(parts) > LEAN_CASE_LIMIT:
            return None
        if tok[1] == "B":
            return f"Architect.Arg.bytes {_lean_bytes([int(x[1:]) for x in parts])}"
        return f"Architect.Arg.chars {_lean_units([int(x[1:], 16) for x in parts])}"
    return None


def _lean_out(ret, outcome, value):
    """A recorded outcome as an Architect.Out, or None if Lean observers cannot state it."""
    if outcome == "T":
        return f"Architect.Out.throws {canon.json.dumps(value.replace('.', '/'))}"
    if ret == "V":
        return "Architect.Out.void"
    k = value[:1]
    if k == "N":
        return "Architect.Out.null"
    if ret in ("I", "B", "S") and k and k in "IBH":
        return f"Architect.Out.int ({int(value[1:])})"
    if ret == "Z" and k == "Z":
        return f"Architect.Out.int {1 if value[1:] == '1' else 0}"
    if ret == "C" and k == "C":
        return f"Architect.Out.int {int(value[1:], 16)}"
    if ret == "J" and k == "J":
        return f"Architect.Out.long ({int(value[1:])})"
    if ret == "Ljava/lang/String;" and k == "S":
        us = _hexunits(value[1:])
        return None if len(us) > LEAN_CASE_LIMIT else f"Architect.Out.str {_lean_units(us)}"
    if ret in ("[B", "[C") and k == "A":
        inner = value[value.index("[") + 1:-1]
        parts = _split_top(inner) if inner else []
        if len(parts) > LEAN_CASE_LIMIT:
            return None
        if ret == "[B":
            return f"Architect.Out.bytes {_lean_bytes([int(x[1:]) for x in parts])}"
        return f"Architect.Out.chars {_lean_units([int(x[1:], 16) for x in parts])}"
    return None


IMMUTABLE = {"Z", "B", "C", "S", "I", "J", "F", "D", "Ljava/lang/String;", "java.lang.String"}


def fixed_statics(ix, cls):
    """True when every static field of `cls` is a final primitive or String: nothing a client
    does can change what its static methods read of their own class. Only such classes' calls
    are stated for every client heap (a recorded outcome was observed from a fresh start)."""
    for _, (flags, desc) in ix.get(cls, {}).get("fields", {}).items():
        if "static" in flags and ("final" not in flags or desc not in IMMUTABLE):
            return False
    return cls in ix


def lean_cases(rows, outcomes, stateful=lambda e: False):
    """The recorded cases Lean can state (DESIGN.md §17.18): [(Lean term, case index)] and the
    number left to the oracle alone. rows: [entry, arg, ...]; outcomes: [(outcome, value)];
    `stateful(entry)`: the entry's class keeps static state a client may change (its calls are
    left to the oracle: an outcome seen from a fresh start need not hold in every client heap)."""
    from architect import lean
    terms, rest = [], 0
    for i, (r, (oc, val)) in enumerate(zip(rows, outcomes)):
        e, args = r[0], r[1:]
        if stateful(e):
            rest += 1
            continue
        ret = e.rsplit(")", 1)[1]
        la = [_lean_arg(a) for a in args]
        lo = _lean_out(ret, oc, val)
        if lo is None or any(a is None for a in la):
            rest += 1
            continue
        terms.append((f"⟨{canon.json.dumps(lean.jvm_name(e))}, [{', '.join(la)}], {lo}⟩", i))
    return terms, rest


def recorded(run, classes, out, name, first_root=None, first_evidence=None, force=False, target_file=None,
             calls=None):
    """A whole wave, with nothing left to write: the entries `scaffold` finds in `classes`
    that the original's own tests call, and one root statement whose cases are those calls
    (recorder.from_suite), each pinned to the original's outcome. A call is kept only where
    the original runs it through to an outcome the observers can show, the same in two runs;
    the rest are counted by reason. An extension constrains only new entries, so entries the
    run has are not recorded here (check-tree replays those, §17.15). Evidence: each kept
    entry's Javadoc (as `scaffold` quotes it) and the declaration line of each test class the
    recorder ran (the recorder does not say which test made which call).

    With `calls` (DESIGN.md §17.21): a directory of JUnit tests written for this wave, for
    published members the original's tests never call. They are run on the original instead of
    its own tests, copied into the wave (calls/), and cited as evidence of kind "written": the
    root then pins the original's outcome on calls a person or agent chose, and says so."""
    from architect import hotspot, machine, recorder, treecheck
    if os.path.exists(os.path.join(out, "wave.json")) and not force:
        raise machine.Rejected("state", f"{out}/wave.json exists: scaffold writes a new wave (--force overwrites it)")
    if not re.fullmatch(r"W[0-9]+[a-z]?", name):
        raise machine.Rejected("syntax", f"wave name {name!r}: W<number>")
    nr, ne = _next_ids(run)
    rid, eno = f"R{first_root or nr}", first_evidence or ne
    ins = machine.inputs(run)
    t = canon.load(target_file) if target_file else (target.adopted(run)[0] or {})
    import tempfile
    import shutil
    work = tempfile.mkdtemp(prefix="architect-recorded-")
    try:
        sc = scaffold(run, classes, os.path.join(work, "scaffold"), name, first_root, first_evidence)
        base = canon.load(os.path.join(work, "scaffold", "wave.json"))
        hints = canon.load(os.path.join(work, "scaffold", "scaffold.json"))["entries"]
        if not base["boundary"]["entries"]:
            raise machine.Rejected("syntax", f"{', '.join(classes)}: no entry the boundary does not have yet")
        rec = recorder.from_suite(run, ins, t, work, base["boundary"]["entries"], calls=calls)
        if rec is None:
            raise machine.Rejected("syntax", "recorded cases need the original's tests (test_sources) and the "
                                             "target's test_libs (or --target FILE)")
        pkg = "recorded." + name.lower()
        osrc = os.path.join(work, "oracle", *pkg.split("."), "RecordedOracle.java")
        os.makedirs(os.path.dirname(osrc))
        with open(osrc, "w", encoding="utf-8", newline="\n") as f:
            f.write(RECORDED_ORACLE.format(pkg=pkg, rid=rid, name=name))
        odir = machine.oracle_dir(run, ins, [osrc], ins["classes"], [ins["jar"]])
        ocls = pkg + ".RecordedOracle"

        def named(rs):
            return sorted({m.group(2) for r in rs for a in r[1:] if a[:1] in "YV" for m in hotspot._YTOK.finditer(a)})
        # a case and its scripts must stay small enough to keep in the repository and to read
        # and an entry the tests call thousands of times (a stream's read) keeps its first cases
        rows, big, many, per = [], 0, 0, {}
        for r in rec["rows"]:
            size = len(canon.json.dumps(r)) + sum(len(canon.json.dumps(rec["scripts"][sid])) for sid in named([r]))
            if size > CASE_BYTES:
                big += 1
            elif per.get(r[0], 0) >= CASES_PER_ENTRY:
                many += 1
            else:
                per[r[0]] = per.get(r[0], 0) + 1
                rows.append(r)
        used = named(rows)
        spec_scripts = {sid: rec["scripts"][sid] for sid in used}
        cases = [[f"c{i}"] + r for i, r in enumerate(rows)]
        sf = recorder.write_scripts(os.path.join(work, "scripts.tsv"), spec_scripts)
        a = treecheck._run_all(run.cache, [odir, ins["jar"]], cases, ocls, "recw-a", machine.observers(run), scripts=sf)
        b = treecheck._run_all(run.cache, [odir, ins["jar"]], list(reversed(cases)), ocls, "recw-b",
                               machine.observers(run), scripts=sf)
        keep, keep_ids, why = [], [], {}
        if big:
            why[f"larger than {CASE_BYTES} bytes with its scripts"] = big
        if many:
            why[f"beyond the first {CASES_PER_ENTRY} recorded cases of an entry"] = many
        for c in cases:
            x, y = a[c[0]], b[c[0]]
            reason = ("does not run through on the original" if x[3] != "ok" else
                      "an outcome the observers cannot show" if "?" in x[1] else
                      "differs between two runs" if x[:3] != y[:3] else None)
            if reason:
                why[reason] = why.get(reason, 0) + 1
            else:
                keep.append(c[1:])
                keep_ids.append(c[0])
        if not keep:
            raise machine.Rejected("syntax", f"no recorded call is kept: {why}")
        used = named(keep)
        spec = {"_doc": f"Root cases of {rid} (wave {name}): the calls the original's tests make at the boundary, "
                        f"recorded by `architect scaffold --recorded` ({VERSION}); Y<script>.<step> is the object "
                        "step <step> of that script built (DESIGN.md §17.15, §17.17).",
                "domain": {"ints": [0], "alphabet": "a", "max_len": 0}, "entries": [], "samples_per_entry": 0,
                "scripts": {sid: rec["scripts"][sid] for sid in used},
                "literal": [{"sig": r[0], "args": r[1:]} for r in keep]}
        hotspot.generate(spec, 0)          # the spec is well formed
        entries = sorted({r[0] for r in keep})
        jd = {hints[e]["evidence"] for e in entries if hints[e].get("evidence")}
        evidence = [e for e in base["evidence"] if e["id"] in jd]
        eno = max([int(e["id"][1:]) for e in base["evidence"]] + [eno - 1]) + 1
        tsrc = calls or ins["tests"]
        ran = set(treecheck._test_classes(os.path.join(work, "rec-tests"), tsrc))
        for f in sorted(os.path.join(dp, x) for dp, _, fs in os.walk(tsrc) for x in fs if x.endswith(".java")):
            rel = os.path.relpath(f, tsrc).replace(os.sep, "/")
            cls = rel[:-5].replace("/", ".")
            if cls not in ran:
                continue
            lines = canon.read_text(f).split("\n")
            simple = cls.rsplit(".", 1)[-1]
            at = next((i for i, ln in enumerate(lines) if re.search(r"\bclass\s+" + re.escape(simple) + r"\b", ln)), None)
            if at is None:
                continue
            m = re.search(r"\bclass\s+" + re.escape(simple) + r"\b", lines[at])
            if calls:
                evidence.append({"id": f"E{eno}", "kind": "written", "source": "harvest",
                                 "file": f"waves/{name}/calls/{rel}", "lines": [at + 1, at + 1], "quote": m.group(0)})
            else:
                evidence.append({"id": f"E{eno}", "kind": "test", "source": "test", "file": rel, "lines": [at + 1, at + 1],
                                 "quote": m.group(0)})
            eno += 1
        if os.path.isdir(out) and force:
            shutil.rmtree(out)
        os.makedirs(os.path.join(out, "statements"))
        os.makedirs(os.path.join(out, "oracle", *pkg.split(".")))
        shutil.copy(osrc, os.path.join(out, "oracle", *pkg.split("."), "RecordedOracle.java"))
        if calls:
            shutil.copytree(calls, os.path.join(out, "calls"))
        canon.dump(os.path.join(out, "cases.json"), spec)
        ev_ids = [e["id"] for e in evidence]
        from architect import lean as lean_
        if lean_.enabled(run):
            outs = [(a[cid][0], a[cid][1]) for cid in keep_ids]
            ix = concerns.index(run.cache, ins["classes"])
            ver = concerns.version_of(run.config)

            def stateful(e):
                # anything the call reaches that a client could change or observe outside the
                # call (static state, environment, I/O, ...): the outcome is left to the oracle
                if not fixed_statics(ix, concerns.split_mid(e)[0]):
                    return True
                return any(c.startswith(concerns.SHARED) for c in concerns.scan(ix, [e], version=ver)["concerns"])
            terms, rest = lean_cases(keep, outs, stateful)
            with open(os.path.join(out, "statements", f"{rid}.lean"), "w", encoding="utf-8", newline="\n") as f:
                f.write(f"/-\nRoot statement {rid} (wave {name}, written by `architect scaffold --recorded`): of the calls\n"
                        "the original's own tests make at this wave's entries (cases.json), each one that Lean's observers\n"
                        f"can state ({len(terms)} of {len(keep)}: primitives, strings, byte and char arrays, null, exceptions\n"
                        "by class) has the original's outcome in every heap a client can be in, on any arguments with\n"
                        f"its arguments' contents. The other {rest} (objects the tests built, other values, classes with static\n"
                        "state a client may change) are checked by\n"
                        "the oracle alone, which compares every case with the original. Evidence: the entries' Javadoc and\n"
                        f"the test classes the recorder ran ({', '.join(ev_ids[:3])}{', ...' if len(ev_ids) > 3 else ''}).\n-/\n"
                        "import ArchLib\n\nopen JVM Architect\n\nnamespace Stmt\n\n"
                        "/-- The recorded calls Lean's observers can state, with the original's outcomes. -/\n"
                        + "".join(f"def cases{k} : List Architect.Case := [\n  " + ",\n  ".join(t for t, _ in terms[k * 100:(k + 1) * 100]) + "]\n\n"
                                  for k in range((len(terms) + 99) // 100))
                        + "def cases : List Architect.Case :=\n  " + (" ++ ".join(f"cases{k}" for k in range((len(terms) + 99) // 100)) or "[]") + "\n\n"
                        "def body (w : World) (h : Heap) : Prop := Recorded cases w h\n\nend Stmt\n")
        else:
          with open(os.path.join(out, "statements", f"{rid}.lean"), "w", encoding="utf-8", newline="\n") as f:
            f.write(f"/-\nRoot statement {rid} (wave {name}, written by `architect scaffold --recorded`). On each call\n"
                    "in cases.json, the calls the original's own tests make at this wave's entries that the original\n"
                    "runs through to an outcome the observers show, replayed with the objects the test built (its\n"
                    "scripts), the outcome is the original's. Evidence: the entries' Javadoc and the test classes\n"
                    f"the recorder ran ({', '.join(ev_ids[:3])}{', ...' if len(ev_ids) > 3 else ''}). SKETCH.\n-/\n"
                    "import JVM\n\nnamespace Architect.Roots\nopen JVM\n\n"
                    f"def {rid} : (Env → Program) → Prop := fun Q =>\n"
                    "  ∀ c ∈ RecordedCases, Root c.entry (fun P h args o => args = c.args → OriginalOutcome h args o) Q\n\n"
                    "end Architect.Roots\n")
        wave = {"_doc": f"Wave {name}: the calls the original's tests make at the boundary as root cases, written by "
                        f"`architect scaffold --recorded` ({VERSION}). Nothing in it is to be edited by hand.",
                "name": name,
                "boundary": {"entries": entries, "types": base["boundary"]["types"], "observers": [],
                             "exceptions": base["boundary"]["exceptions"]},
                "group": {"oracle_class": ocls, "cases": "cases.json"},
                "roots": {rid: {"lean": f"statements/{rid}.lean", "depends": [], "entries": entries, "evidence": ev_ids,
                                "oracle_sources": [f"oracle/{'/'.join(pkg.split('.'))}/RecordedOracle.java"]}},
                "evidence": evidence,
                "observations": {f"what {name} pins and leaves free": {
                    "value": "every recorded call's outcome is the original's; nothing is left free"}}}
        canon.dump(os.path.join(out, "wave.json"), wave)
        roots = machine._source_roots(run, ins)
        if calls:
            hv = os.path.join(work, "hv")
            os.makedirs(os.path.join(hv, "waves"))
            os.symlink(os.path.abspath(out), os.path.join(hv, "waves", name))
            check = gates.evidence(evidence, lambda s_: hv if s_ == "harvest" else roots(s_))
        else:
            check = gates.evidence(evidence, roots)
        return {"result": "scaffolded", "dir": out, "root": rid, "entries": len(entries),
                "not_called": sorted(set(base["boundary"]["entries"]) - set(entries)), "cases": len(keep),
                "scripts": len(used), "calls": rec["calls"], "recorded": len(rows), "left_out": why,
                "dropped_by_recorder": rec["dropped"], "evidence": len(evidence), "evidence_check": check["status"],
                "violations": check["violations"][:5]}
    finally:
        shutil.rmtree(work, ignore_errors=True)
