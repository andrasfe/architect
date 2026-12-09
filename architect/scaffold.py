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
