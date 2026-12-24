"""Turn the raw outside-tool output in raw/ into results.json and TABLES.md.

Every number here comes from a tool that is not part of architect (SonarQube, PMD, Checkstyle,
SpotBugs, CK, jdeps). The only computation done here is aggregation (sum, max, median) and,
for the jdeps class graph, the standard graph measures named in TABLES.md.

    python3 measurements/commons-cli/compare.py
"""
import collections
import csv
import json
import math
import os
import re
import statistics
import xml.etree.ElementTree as ET

HERE = os.path.dirname(os.path.abspath(__file__))
RAW = os.path.join(HERE, "raw")
TREES = ["v14", "A", "B", "final"]
NAMES = {"v14": "Commons CLI 1.4", "A": "A: architect run, assembled", "B": "B: clean tree before rounds",
         "final": "final: after design rounds"}
PKG = "org.apache.commons.cli."


def raw(name):
    return os.path.join(RAW, name)


def pct(xs, p):
    xs = sorted(xs)
    if not xs:
        return 0
    k = (len(xs) - 1) * p
    lo, hi = math.floor(k), math.ceil(k)
    return xs[lo] + (xs[hi] - xs[lo]) * (k - lo)


def top(cls):
    return cls.split("$")[0]


# ---- readers ------------------------------------------------------------------------------------

def lines(t):
    return int(open(raw(f"lines-{t}.txt")).read().split()[0])


def checkstyle(t):
    vals = collections.defaultdict(list)
    pat = re.compile(r"^(.*?) (?:for this (method|class|file) )?is ([\d,]+)")
    for e in ET.parse(raw(f"checkstyle-{t}.xml")).iter("error"):
        src = e.get("source").rsplit(".", 1)[1].replace("Check", "")
        m = pat.match(e.get("message"))
        if not m:
            continue
        key = src + (":" + m.group(2) if m.group(2) else "")
        vals[key].append(int(m.group(3).replace(",", "")))
    return vals


def pmd(t, ruleset):
    rules = collections.Counter()
    for f in json.load(open(raw(f"pmd-{ruleset}-{t}.json")))["files"]:
        for v in f["violations"]:
            rules[v["rule"]] += 1
    return rules


def cpd(t):
    root = ET.parse(raw(f"cpd-{t}.xml")).getroot()
    dups = [d for d in root.iter() if d.tag.endswith("duplication")]
    return len(dups), sum(int(d.get("tokens")) for d in dups), sum(int(d.get("lines")) for d in dups)


def spotbugs(t):
    root = ET.parse(raw(f"spotbugs-{t}.xml")).getroot()
    bugs = [b for b in root.iter("BugInstance")]
    return len(bugs), collections.Counter(b.get("category") for b in bugs), collections.Counter(b.get("type") for b in bugs)


def ck(t):
    return list(csv.DictReader(open(raw(f"ck-class-{t}.csv"))))


def jdeps(t):
    """Internal class graph from jdeps -verbose:class, nested classes folded into their top-level class."""
    g = collections.defaultdict(set)
    nodes = set()
    cur = None
    for ln in open(raw(f"jdeps-{t}.txt")):
        m = re.match(r"^\s+(\S+)\s+->\s+(\S+)", ln)
        if not m:
            continue
        a, b = m.groups()
        if a.startswith(PKG):
            nodes.add(top(a))
            if b.startswith(PKG) and top(a) != top(b):
                g[top(a)].add(top(b))
                nodes.add(top(b))
    return nodes, g


def graph_measures(nodes, g):
    nodes = sorted(nodes)
    n = len(nodes)
    reach = {}
    for s in nodes:
        seen, stack = {s}, [s]
        while stack:
            for o in g.get(stack.pop(), ()):
                if o not in seen:
                    seen.add(o)
                    stack.append(o)
        reach[s] = seen
    ccd = sum(len(r) for r in reach.values())  # Lakos: cumulative component dependency (self included)
    balanced = (n + 1) * math.log2(n + 1) - n  # CCD of a balanced binary tree of n components
    # strongly connected components (mutual reachability)
    sccs, done = [], set()
    for s in nodes:
        if s in done:
            continue
        comp = {o for o in reach[s] if s in reach[o]}
        done |= comp
        sccs.append(comp)
    cyc = [c for c in sccs if len(c) > 1]
    edges = sum(len(v) for v in g.values())
    fan_in = collections.Counter(o for v in g.values() for o in v)
    return {
        "classes": n,
        "edges": edges,
        "mean_fan_out": round(edges / n, 2),
        "max_fan_out": max((len(g.get(x, ())) for x in nodes), default=0),
        "max_fan_in": max(fan_in.values(), default=0),
        "cycle_groups": len(cyc),
        "classes_in_cycles": sum(len(c) for c in cyc),
        "largest_cycle": max((len(c) for c in cyc), default=0),
        "cycle_members": sorted(sorted(x.replace(PKG, "") for x in c) for c in cyc),
        "propagation_cost_pct": round(100 * ccd / (n * n), 1),  # MacCormack et al. 2006
        "acd": round(ccd / n, 2),
        "nccd": round(ccd / balanced, 2),
    }


def sonar(t):
    p = raw(f"sonar-measures-{t}.json")
    if not os.path.exists(p):
        return None
    m = {x["metric"]: x["value"] for x in json.load(open(p))["component"]["measures"]}
    iss = json.load(open(raw(f"sonar-issues-{t}.json")))
    rules = collections.Counter()
    for i in iss["issues"]:
        rules[i["rule"]] += 1
    return m, iss["total"], rules


# ---- assemble -----------------------------------------------------------------------------------

def measure(t):
    r = {}
    kloc = lines(t) / 1000
    cs = checkstyle(t)
    cc = cs["CyclomaticComplexity"]
    np_ = cs["NPathComplexity"]
    r["size"] = {
        "physical_lines": lines(t),
        "ncss": sum(cs.get("JavaNCSS:file", [])),
        "methods": len(cc),
    }
    r["complexity"] = {
        "cc_total": sum(cc), "cc_max": max(cc), "cc_mean": round(statistics.mean(cc), 2),
        "cc_p90": round(pct(cc, 0.9), 1), "methods_cc_over_10": sum(c > 10 for c in cc),
        "npath_max": max(np_), "methods_npath_over_200": sum(c > 200 for c in np_),
        "bool_expr_max": max(cs.get("BooleanExpressionComplexity", [0])),
        "ncss_method_max": max(cs.get("JavaNCSS:method", [0])),
        "ncss_class_max": max(cs.get("JavaNCSS:class", [0])),
    }
    rows = [x for x in ck(t) if "$" not in x["class"] and "." not in x["class"].replace(PKG, "")]  # top-level classes
    f = lambda k: [float(x[k]) for x in rows if x[k] not in ("", "NaN")]
    r["ck"] = {
        "classes": len(rows),
        "wmc_total": int(sum(f("wmc"))), "wmc_max": int(max(f("wmc"))), "wmc_median": statistics.median(f("wmc")),
        "cbo_mean": round(statistics.mean(f("cbo")), 2), "cbo_median": statistics.median(f("cbo")), "cbo_max": int(max(f("cbo"))),
        "rfc_median": statistics.median(f("rfc")), "rfc_max": int(max(f("rfc"))),
        "lcom_star_mean": round(statistics.mean([v for v in f("lcom*") if v >= 0]), 3),
        "lcom_max": int(max(f("lcom"))),
        "tcc_mean": round(statistics.mean([v for v in f("tcc") if v >= 0]), 3),
        "fanout_max": int(max(f("fanout"))), "fanin_max": int(max(f("fanin"))),
    }
    r["ck_classes"] = {x["class"].replace(PKG, ""): {"wmc": int(x["wmc"]), "cbo": int(x["cbo"]), "rfc": int(x["rfc"]),
                        "lcom*": round(float(x["lcom*"]), 2) if x["lcom*"] not in ("", "NaN") else None}
                       for x in rows if "$" not in x["class"] and "." not in x["class"].replace(PKG, "")}
    fo, dac = cs.get("ClassFanOutComplexity", [0]), cs.get("ClassDataAbstractionCoupling", [0])
    r["checkstyle_coupling"] = {"class_fan_out_max": max(fo), "class_fan_out_mean": round(statistics.mean(fo), 2),
                                "data_abstraction_coupling_max": max(dac)}
    r["dependency_graph"] = graph_measures(*jdeps(t))
    d = pmd(t, "design")
    q = pmd(t, "quickstart")
    n, tok, ln = cpd(t)
    r["pmd"] = {"design_violations": sum(d.values()), "design_per_kloc": round(sum(d.values()) / kloc, 1),
                "design_rules": dict(sorted(d.items())), "quickstart_violations": sum(q.values()),
                "quickstart_per_kloc": round(sum(q.values()) / kloc, 1), "quickstart_rules": dict(sorted(q.items())),
                "cpd_clones": n, "cpd_duplicated_tokens": tok, "cpd_duplicated_lines": ln}
    nb, cats, types = spotbugs(t)
    r["spotbugs"] = {"total": nb, "by_category": dict(sorted(cats.items())), "by_type": dict(sorted(types.items()))}
    s = sonar(t)
    if s:
        m, total, rules = s
        num = lambda k: float(m[k]) if k in m else None
        r["sonar"] = {"ncloc": int(num("ncloc")), "complexity": int(num("complexity")),
                      "cognitive_complexity": int(num("cognitive_complexity")),
                      "issues": total, "issues_per_kloc": round(total / (num("ncloc") / 1000), 1),
                      "maintainability_issues": int(num("software_quality_maintainability_issues")),
                      "debt_minutes": int(num("software_quality_maintainability_remediation_effort")),
                      "debt_ratio_pct": num("software_quality_maintainability_debt_ratio"),
                      "maintainability_rating": "ABCDE"[int(num("software_quality_maintainability_rating")) - 1],
                      "duplicated_lines_pct": num("duplicated_lines_density"),
                      "rules": dict(sorted(rules.items()))}
    return r


# metric path, label, direction (+1: higher is better, -1: lower is better, 0: neutral)
ROWS = [
    ("size.physical_lines", "physical lines (with comments)", 0),
    ("size.ncss", "non-comment statements (Checkstyle NCSS)", 0),
    ("sonar.ncloc", "lines of code (SonarQube ncloc)", 0),
    ("size.methods", "methods, constructors and initializers (Checkstyle)", 0),
    ("dependency_graph.classes", "top-level classes", 0),
    ("complexity.cc_total", "cyclomatic complexity, total (Checkstyle)", -1),
    ("complexity.cc_max", "cyclomatic complexity, worst method", -1),
    ("complexity.cc_p90", "cyclomatic complexity, 90th percentile method", -1),
    ("complexity.methods_cc_over_10", "methods with cyclomatic complexity > 10", -1),
    ("complexity.npath_max", "NPath complexity, worst method", -1),
    ("complexity.methods_npath_over_200", "methods with NPath > 200", -1),
    ("complexity.ncss_method_max", "longest method (NCSS)", -1),
    ("complexity.ncss_class_max", "largest class (NCSS)", -1),
    ("sonar.cognitive_complexity", "cognitive complexity, total (SonarQube)", -1),
    ("ck.wmc_max", "WMC, worst class, whichever it is (CK)", -1),
    ("ck.wmc_median", "WMC, median class (CK)", -1),
    ("ck.cbo_median", "CBO coupling, median class (CK)", -1),
    ("ck.cbo_max", "CBO coupling, worst class, whichever it is (CK)", -1),
    ("ck.rfc_max", "RFC, worst class, whichever it is (CK)", -1),
    ("checkstyle_coupling.class_fan_out_max", "class fan-out, worst class (Checkstyle)", -1),
    ("checkstyle_coupling.data_abstraction_coupling_max", "data abstraction coupling, worst class (Checkstyle)", -1),
    ("ck.lcom_star_mean", "LCOM* lack of cohesion, mean (CK; 0 best, 1 worst)", -1),
    ("ck.tcc_mean", "TCC tight class cohesion, mean (CK; 1 best, 0 worst)", 1),
    ("dependency_graph.edges", "class-to-class dependencies (jdeps)", -1),
    ("dependency_graph.mean_fan_out", "dependencies per class (jdeps)", -1),
    ("dependency_graph.cycle_groups", "dependency cycles (groups of classes, jdeps)", -1),
    ("dependency_graph.classes_in_cycles", "classes inside a cycle (jdeps)", -1),
    ("dependency_graph.propagation_cost_pct", "propagation cost % (MacCormack, jdeps graph)", -1),
    ("dependency_graph.nccd", "NCCD (Lakos, jdeps graph; < 1 is flatter than a balanced tree)", -1),
    ("pmd.design_violations", "PMD design-rule findings", -1),
    ("pmd.design_per_kloc", "PMD design-rule findings per 1,000 lines", -1),
    ("pmd.quickstart_violations", "PMD quickstart findings", -1),
    ("pmd.cpd_clones", "copy-paste clones (PMD CPD, >= 50 tokens)", -1),
    ("pmd.cpd_duplicated_tokens", "duplicated tokens (PMD CPD)", -1),
    ("sonar.issues", "SonarQube issues (Sonar way comprehensive)", -1),
    ("sonar.issues_per_kloc", "SonarQube issues per 1,000 lines of code", -1),
    ("sonar.debt_minutes", "SonarQube technical debt (minutes to fix)", -1),
    ("sonar.debt_ratio_pct", "SonarQube debt ratio %", -1),
    ("sonar.maintainability_rating", "SonarQube maintainability rating", 0),
    ("sonar.duplicated_lines_pct", "SonarQube duplicated lines %", -1),
    ("spotbugs.total", "SpotBugs findings (max effort, all confidences)", -1),
]


def get(r, path):
    a, b = path.split(".")
    return r.get(a, {}).get(b)


def verdict(old, new, d):
    if d == 0 or old is None or new is None or isinstance(old, str):
        return ""
    if new == old:
        return "same"
    rel = (new - old) / abs(old) if old else math.inf
    if abs(rel) < 0.02:
        return "same (<2%)"
    better = (new - old) * d > 0
    return ("better" if better else "worse") + f" ({rel:+.0%})"


def fmt(v):
    if v is None:
        return "n/a"
    if isinstance(v, float):
        return f"{v:,.2f}".rstrip("0").rstrip(".") if v != int(v) else f"{int(v):,}"
    if isinstance(v, int):
        return f"{v:,}"
    return str(v)


def main():
    res = {t: measure(t) for t in TREES if os.path.exists(raw(f"lines-{t}.txt"))}
    env = os.path.join(RAW, "env.txt")
    if os.path.exists(env):
        res["_env"] = dict(l.rstrip("\n").split(" ", 1) for l in open(env) if " " in l)
    json.dump(res, open(os.path.join(HERE, "results.json"), "w"), indent=1, sort_keys=True)
    ts = [t for t in TREES if t in res]
    out = ["# Outside-tool measurements: Commons CLI 1.4 against its refactored designs",
           "", "Generated by `compare.py` from `raw/` (written by `run.sh`); do not edit.", "",
           "Designs: " + "; ".join(f"**{t}** = {NAMES[t]}" for t in ts) + ".",
           "The last column compares **final** with **v14** (2% either way counts as the same).", "",
           "| measure | " + " | ".join(ts) + " | final vs 1.4 |", "|---|" + "---:|" * len(ts) + "---|"]
    for path, label, d in ROWS:
        vals = [get(res[t], path) for t in ts]
        if all(v is None for v in vals):
            continue
        out.append(f"| {label} | " + " | ".join(fmt(v) for v in vals) + f" | {verdict(vals[0], vals[-1], d)} |")
    big = sorted(res["v14"]["ck_classes"], key=lambda c: -res["v14"]["ck_classes"][c]["wmc"])[:8]
    out += ["", "## The largest classes of 1.4 (CK: WMC / CBO / RFC / LCOM*)", "",
            "| class | " + " | ".join(ts) + " |", "|---|" + "---:|" * len(ts)]
    for c in big:
        cells = []
        for t in ts:
            m = res[t]["ck_classes"].get(c)
            cells.append(f"{m['wmc']} / {m['cbo']} / {m['rfc']} / {m['lcom*']}" if m else "-")
        out.append(f"| {c} | " + " | ".join(cells) + " |")
    new = sorted(set(res[ts[-1]]["ck_classes"]) - set(res["v14"]["ck_classes"]))
    if new:
        out += ["", "Classes of **final** that 1.4 lacks: " + ", ".join(
            f"{c} ({res[ts[-1]]['ck_classes'][c]['wmc']} / {res[ts[-1]]['ck_classes'][c]['cbo']} / "
            f"{res[ts[-1]]['ck_classes'][c]['rfc']} / {res[ts[-1]]['ck_classes'][c]['lcom*']})" for c in new) + "."]
    out += ["", "## Dependency cycles (jdeps, top-level classes)", ""]
    for t in ts:
        out.append(f"* **{t}**: " + ("; ".join("{" + ", ".join(c) + "}" for c in res[t]["dependency_graph"]["cycle_members"]) or "none"))
    for key, title in (("pmd", "design_rules"), ("sonar", "rules"), ("spotbugs", "by_type")):
        names = sorted({k for t in ts for k in (res[t].get(key) or {}).get(title, {})})
        if not names:
            continue
        out += ["", f"## {key} findings by rule", "", "| rule | " + " | ".join(ts) + " |", "|---|" + "---:|" * len(ts)]
        for n in names:
            vals = [(res[t].get(key) or {}).get(title, {}).get(n, 0) for t in ts]
            out.append(f"| {n} | " + " | ".join(str(v) for v in vals) + " |")
    open(os.path.join(HERE, "TABLES.md"), "w").write("\n".join(out) + "\n")
    print("\n".join(out[:len(ROWS) + 8]))


if __name__ == "__main__":
    main()
