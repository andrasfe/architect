"""Study 3: does the gradual loop make the structure of a library better? See PROTOCOL.md.

  trial.py start DL OUT NAME     check the archive in DL, take the sources out, `gradual init` and `hand`; keep a copy of that state for the other arms
  trial.py loop OUT NAME         the loop: up to STEPS steps by fresh authors, with its anchors
  trial.py placebo OUT NAME      edits dictated by dice (Plant.java), each tried as a step from the rewritten original
  trial.py oneshot OUT NAME      the same model re-designs the rewritten original in one go; its tree against that, and the loop's tree against it
  trial.py collect OUT           copy the records into records/
  trial.py analyse               results.json from records/
"""
import collections, hashlib, io, json, os, shutil, subprocess, sys, tarfile, tempfile
HERE = os.path.dirname(os.path.realpath(__file__)); REPO = os.path.dirname(os.path.dirname(HERE)); sys.path[:0] = [REPO, os.path.join(REPO, "measurements", "change-cost")]
from architect import canon, gradual, hotspot, structure  # noqa: E402
STEPS, PER, TRIES = 15, 8, 40            # steps of the loop at most; neutral edits and defects tried per library; candidates looked at for them at most
NEUTRAL = ("N_rename_class", "N_rename_locals", "N_rename_private", "N_reorder")
DEFECTS = ("D_duplicate", "D_exposed", "D_forwarder", "D_inlined", "D_magic", "D_middleman", "D_misplaced", "D_nested")
BARS = {"named": 4, "neutral": 0.10, "defects": 0.10}


def p(*a): return os.path.join(HERE, *a)
def load(f):
    with open(f, encoding="utf-8") as h: return json.load(h)
def dump(f, x): open(f, "w", encoding="utf-8").write(json.dumps(x, indent=1, sort_keys=True, ensure_ascii=False) + "\n")
def libraries(): return {x["name"]: x for x in load(p("libraries.json"))["libraries"]}
def cache(): return os.environ["ARCHITECT_CACHE"]


def junit():
    """JUnit 4.12 and Hamcrest 1.3, the jars pinned in refactored/commons-cli."""
    return [hotspot.fetch(cache(), x) for x in load(os.path.join(REPO, "refactored", "commons-cli", "architect-target.json"))["test_libs"]]


def start(dl, out, name):
    import guard
    guard.refuse_keys(); lib = libraries()[name]; d = os.path.join(out, name)
    if os.path.exists(os.path.join(d, "base-state")): return print(name, "was started")
    raw = open(os.path.join(dl, lib["file"]), "rb").read()
    if hashlib.sha256(raw).hexdigest() != lib["sha256"]: raise SystemExit(f"{name}: the archive is not the one on record")
    shutil.rmtree(d, True)
    with tarfile.open(fileobj=io.BytesIO(raw)) as tf:
        for m in tf:
            rel = m.name.split("/", 1)[-1]
            for root, to in ((lib["main"] + "/", "src"), (lib["tests"] + "/", "tests")):
                if m.isfile() and rel.startswith(root) and ".." not in rel.split("/"):
                    q = os.path.join(d, to, rel[len(root):]); os.makedirs(os.path.dirname(q), exist_ok=True); open(q, "wb").write(tf.extractfile(m).read())
    r = gradual.init(os.path.join(d, "loop"), os.path.join(d, "src"), os.path.join(d, "tests"), test_libs=junit()); print(name, r, flush=True)
    g = gradual.Gradual(os.path.join(d, "loop")); why = None
    for _ in range(2):                   # the hand is tried twice
        try: h = gradual.hand(g, say=lambda *a: print(name, *a, flush=True)); break
        except gradual.Refused as e: why = str(e); print(name, "hand refused:", why[:300], flush=True)
    else:
        dump(os.path.join(d, "no-hand.json"), {"why": why}); return print(name, "has no hand")
    print(name, {k: h[k] for k in ("files", "parts", "moved", "findings")}, flush=True)
    shutil.copytree(os.path.join(d, "loop"), os.path.join(d, "base-state"), ignore=shutil.ignore_patterns(".cache", "work"))


def loop(out, name):
    import guard
    guard.refuse_keys(); d = os.path.join(out, name)
    if os.path.exists(os.path.join(d, "loop-run.json")) or not os.path.exists(os.path.join(d, "base-state")): return print(name, "has run, or has no hand")
    g = gradual.Gradual(os.path.join(d, "loop"))
    r = gradual.run(g, STEPS, say=lambda *a: print(name, *a, flush=True)); dump(os.path.join(d, "loop-run.json"), r)


def candidates(g, files, src):
    """Plant.java's edits of the tree written to src, by kind, each kind in the order of a hash."""
    gradual.write_tree(files, src)
    r = subprocess.run(["java", "-cp", structure.tool(g.cache, gradual.PLANT), "Plant", src], capture_output=True, text=True, encoding="utf-8")
    if r.returncode: raise SystemExit("Plant.java failed: " + r.stderr[-500:])
    by = collections.defaultdict(list)
    for c in (json.loads(x) for x in r.stdout.split("\n") if x): by[c["op"]].append(c)
    for v in by.values(): v.sort(key=lambda c: hashlib.sha256((c["op"] + c["site"]).encode()).hexdigest())
    return by


def placebo(out, name):
    import guard
    guard.refuse_keys(); d = os.path.join(out, name); log = os.path.join(d, "placebo.jsonl")
    if not os.path.exists(os.path.join(d, "base-state")): return print(name, "has no hand")
    done = [json.loads(x) for x in open(log)] if os.path.exists(log) else []; seen = {(r["op"], r["site"]) for r in done}
    g0 = gradual.Gradual(os.path.join(d, "base-state")); base = g0.current()
    with tempfile.TemporaryDirectory(prefix="placebo-") as t:
        src = os.path.realpath(os.path.join(t, "src")); by = candidates(g0, base, src)
        for what, kinds in (("neutral", NEUTRAL), ("defect", DEFECTS)):
            n = sum(r["what"] == what and r["counts"] for r in done); looked = sum(r["what"] == what for r in done)
            order = [c for i in range(max([len(by[k]) for k in kinds] or [0])) for k in kinds for c in by[k][i:i + 1]]      # the kinds in turn
            for c in order:
                if n >= PER or looked >= TRIES: break
                if (c["op"], c["site"]) in seen: continue
                looked += 1; rec = {"what": what, "op": c["op"], "site": c["site"], "counts": False}
                try: cand = gradual._apply(c, src, base)
                except (KeyError, IndexError): cand = base
                if cand != base:
                    copy = os.path.join(t, "state"); shutil.rmtree(copy, True); shutil.copytree(os.path.join(d, "base-state"), copy); gradual.write_tree(cand, os.path.join(t, "cand"))
                    s = gradual.attempt(gradual.Gradual(copy), os.path.join(t, "cand"), f"{c['op']} at {c['site']}")
                    rec.update(problems=s.get("problems"), counts=not s.get("problems"), accepted=s["accepted"], verdict=s.get("verdict"), findings=s.get("findings"), changed=s.get("changed"),
                               margins=[[a["right"], a["margin"]] for a in s.get("answers", [])])
                    n += rec["counts"]
                open(log, "a").write(json.dumps(rec, sort_keys=True) + "\n"); print(name, what, c["op"], "counts" if rec["counts"] else "does not stand", rec.get("accepted"), rec.get("verdict"), flush=True)


def oneshot(out, name):
    import guard
    guard.refuse_keys(); d = os.path.join(out, name); res = os.path.join(d, "oneshot.json")
    if os.path.exists(res) or not os.path.exists(os.path.join(d, "loop-run.json")): return print(name, "is done, or the loop has not run")
    g = gradual.Gradual(os.path.join(d, "base-state")); base = g.current(); orig = gradual.look(g, g.original()); ws = gradual.workspace(g, os.path.join(d, "oneshot-ws"))
    env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDECODE", "CLAUDE_CODE_", "ARCHITECT_RUN")) or k == "CLAUDE_CODE_OAUTH_TOKEN"}
    for f in ("WEAK.md", "STEP.md"): os.remove(os.path.join(ws, f))
    try: r = subprocess.run(gradual.author_command(), input=open(p("ONESHOT.md")).read(), capture_output=True, text=True, cwd=ws, env=env, timeout=3 * 3600); failed = f"exit {r.returncode}" if r.returncode else None
    except subprocess.TimeoutExpired: failed = "not finished in three hours"
    tree = gradual.tree(os.path.join(ws, "src")); rec = {"failed": failed, "tree": gradual.digest(tree), "what": open(os.path.join(ws, "STEP.txt")).read().strip()[:600] if os.path.exists(os.path.join(ws, "STEP.txt")) else ""}
    if tree == base: rec["problems"] = ["nothing was changed"]
    else: c, rec["problems"] = gradual.gates(g, tree, orig)
    if not rec["problems"]:
        gradual.write_tree(tree, os.path.join(d, "oneshot-tree"))
        rec["findings"] = {"original": len(orig["findings"]), "after": len(c["findings"])}; rec["worst_method"] = (gradual.heavy(c["findings"]) or [[None]])[0][0]
        rec["against_base"] = gradual.compare(g, base, tree)
        final = gradual.Gradual(os.path.join(d, "loop")).current()
        if final != base and final != tree:          # the loop's tree against the one made in one go: right means the loop's
            a, b = gradual.differing(tree, final); answers, v = gradual.judge({"head": (b, a)})["head"]
            rec["loop_against_it"] = {"verdict": {"right": "loop", "wrong": "one go", None: None}[v], "answers": answers, "changed": {"files": len(set(a) | set(b)), "lines": [gradual.size(a), gradual.size(b)]}}
    dump(res, rec); print(name, "one go:", rec["problems"] or rec["against_base"]["verdict"], rec.get("loop_against_it", {}).get("verdict"), flush=True)


def collect(out):
    for name in libraries():
        d = os.path.join(out, name); to = p("records", name); os.makedirs(to, exist_ok=True)
        for f, as_ in (("loop/steps.jsonl", "steps.jsonl"), ("loop/gradual.json", "gradual.json"), ("loop-run.json", "loop-run.json"), ("placebo.jsonl", "placebo.jsonl"), ("oneshot.json", "oneshot.json"), ("no-hand.json", "no-hand.json")):
            if os.path.exists(os.path.join(d, f)): shutil.copyfile(os.path.join(d, f), os.path.join(to, as_))
    print(sorted(os.listdir(p("records"))))


def read(name):
    d = p("records", name); j = lambda f: [json.loads(x) for x in open(os.path.join(d, f), encoding="utf-8")] if os.path.exists(os.path.join(d, f)) else []
    return {"steps": j("steps.jsonl"), "placebo": j("placebo.jsonl"), "oneshot": load(os.path.join(d, "oneshot.json")) if os.path.exists(os.path.join(d, "oneshot.json")) else None,
            "run": load(os.path.join(d, "loop-run.json")) if os.path.exists(os.path.join(d, "loop-run.json")) else None}


def analyse(records):
    """records: {library: {"steps": the loop's record, "placebo": [...], "oneshot": {...} or None, "run": {...} or None}}"""
    libs, P = {}, []
    for name, r in sorted(records.items()):
        steps = [s for s in r["steps"] if s["kind"] == "step"]; anchors = [s for s in r["steps"] if s["kind"] == "anchor"]; last = anchors[-1] if anchors else None
        tree = next((s["after"] for s in reversed(r["steps"]) if s["kind"] in ("step", "hand") and s["accepted"]), None)
        o = {"hand": any(s["kind"] == "hand" for s in r["steps"]), "steps": len(steps), "by_verdict": sum(s["accepted"] and s.get("verdict") == "better" for s in steps),
             "by_findings": sum(s["accepted"] and s.get("verdict") != "better" for s in steps), "anchors": len(anchors),
             "last_anchor": {k: last.get(k) for k in ("verdict", "valid", "as_tested", "same_hand", "changed")} if last else None}
        o["named"] = bool(last) and last["valid"] and last["as_tested"] and last.get("same_hand") and last["verdict"] == "better" and (r["run"] is None or r["run"]["status"]["anchor_is_current"])
        o["base_named"] = bool(last) and last["valid"] and last["verdict"] == "worse"
        if r["run"]: o["findings"], o["worst_method"] = {k: r["run"]["status"]["findings"][k] for k in ("original", "now", "left", "allowed")}, r["run"]["status"]["worst_method"]
        one = r["oneshot"]
        if one: o["one_go"] = {"stands": not one["problems"], "against_base": {k: one["against_base"].get(k) for k in ("verdict", "valid", "as_tested")} if not one["problems"] else None,
                               "loop_against_it": (one.get("loop_against_it") or {}).get("verdict"), "findings": one.get("findings"), "worst_method": one.get("worst_method")}
        libs[name] = o; P += [dict(x, library=name) for x in r["placebo"] if x["counts"]]
    def share(what, hit): xs = [x for x in P if x["what"] == what]; return {"tried": len(xs), "accepted": sum(x["accepted"] for x in xs), "by_verdict": sum(x["verdict"] == "better" for x in xs), "share": round(sum(hit(x) for x in xs) / len(xs), 3) if xs else None}
    N, D = share("neutral", lambda x: x["verdict"] == "better"), share("defect", lambda x: x["accepted"])
    out = {"libraries": libs, "named": sum(o["named"] for o in libs.values()), "base_named": sum(o["base_named"] for o in libs.values()), "neutral": N, "defects": D,
           "defects by kind": {k: share_kind(P, k) for k in DEFECTS}}
    b = {"the loop's tree is named": out["named"] >= BARS["named"] and not out["base_named"], "dice are not taken for design": N["tried"] >= 20 and N["share"] <= BARS["neutral"],
         "defects are not accepted": D["tried"] >= 20 and D["share"] <= BARS["defects"]}
    return dict(out, bars=b, shown=all(b.values()))


def share_kind(P, k): xs = [x for x in P if x["op"] == k]; return {"tried": len(xs), "accepted": sum(x["accepted"] for x in xs), "named worse": sum(x["verdict"] == "worse" for x in xs)}


if __name__ == "__main__":
    what = sys.argv[1]
    if what == "analyse": r = analyse({n: read(n) for n in libraries() if os.path.isdir(p("records", n))}); dump(p("results.json"), r); print(json.dumps(r, indent=1))
    elif what == "collect": collect(os.path.realpath(sys.argv[2]))
    elif what == "start": start(os.path.realpath(sys.argv[2]), os.path.realpath(sys.argv[3]), sys.argv[4])
    else: {"loop": loop, "placebo": placebo, "oneshot": oneshot}[what](os.path.realpath(sys.argv[2]), sys.argv[3])
