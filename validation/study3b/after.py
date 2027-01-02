"""Study 3b: after a bold re-design, do small steps add anything? See PROTOCOL.md.

  after.py go OUT NAME       from study 3's rewritten original: the one-go tree tried as a step, then up to STEPS small steps, then the result against the one-go tree
  after.py collect OUT       copy the records into records/
  after.py analyse           results.json from records/
"""
import json, os, shutil, sys
HERE = os.path.dirname(os.path.realpath(__file__)); sys.path.insert(0, os.path.join(os.path.dirname(HERE), "study3"))
import trial  # noqa: E402
from architect import gradual  # noqa: E402
STEPS, LIBRARIES, BAR = 10, ("exp4j", "classmate", "nanojson", "semver4j"), 3      # the libraries whose one-go tree stands


def p(*a): return os.path.join(HERE, *a)


def go(out, name):
    import guard
    guard.refuse_keys(); d = os.path.join(out, name); res = os.path.join(d, "bold.json")
    if os.path.exists(res): return print(name, "is done")
    shutil.rmtree(os.path.join(d, "bold"), True); shutil.copytree(os.path.join(d, "base-state"), os.path.join(d, "bold"))
    g = gradual.Gradual(os.path.join(d, "bold")); one = gradual.tree(os.path.join(d, "oneshot-tree"))
    first = gradual.attempt(g, os.path.join(d, "oneshot-tree"), "[bold] " + trial.load(os.path.join(d, "oneshot.json"))["what"])
    rec = {"bold": {k: first.get(k) for k in ("accepted", "verdict", "problems", "findings", "changed")}}
    print(name, "the one-go tree as a step:", "ACCEPTED" if first["accepted"] else "refused", flush=True)
    if first["accepted"]:
        rec["run"] = gradual.run(g, STEPS, say=lambda *a: print(name, *a, flush=True)); final = g.current()
        if final != one: rec["against_one_go"] = gradual.compare(g, one, final)
    trial.dump(res, rec); print(name, "against the one-go tree:", (rec.get("against_one_go") or {}).get("verdict"), flush=True)


def collect(out):
    for name in LIBRARIES:
        d = os.path.join(out, name); to = p("records", name); os.makedirs(to, exist_ok=True)
        for f, as_ in (("bold/steps.jsonl", "steps.jsonl"), ("bold.json", "bold.json")):
            if os.path.exists(os.path.join(d, f)): shutil.copyfile(os.path.join(d, f), os.path.join(to, as_))


def analyse(records):
    """records: {library: bold.json}"""
    libs = {}
    for name, r in sorted(records.items()):
        a = r.get("against_one_go"); st = (r.get("run") or {}).get("status")
        libs[name] = {"bold_accepted": r["bold"]["accepted"], "steps": st and st["steps"] - 1, "accepted": st and st["accepted"] - 1, "by_verdict": st and st["by_verdict"] - (r["bold"]["verdict"] == "better"),
                      "findings": st and st["findings"], "worst_method": st and st["worst_method"], "against_one_go": a and {k: a[k] for k in ("verdict", "valid", "as_tested", "changed")}}
        libs[name]["adds"] = bool(a) and a["valid"] and a["as_tested"] and a["verdict"] == "better"; libs[name]["takes_away"] = bool(a) and a["valid"] and a["verdict"] == "worse"
    out = {"libraries": libs, "adds": sum(o["adds"] for o in libs.values()), "takes_away": sum(o["takes_away"] for o in libs.values()), "bold_accepted": sum(o["bold_accepted"] for o in libs.values())}
    return dict(out, small_steps_add=out["adds"] >= BAR and not out["takes_away"])


if __name__ == "__main__":
    what = sys.argv[1]
    if what == "analyse": r = analyse({n: trial.load(p("records", n, "bold.json")) for n in LIBRARIES if os.path.exists(p("records", n, "bold.json"))}); trial.dump(p("results.json"), r); print(json.dumps(r, indent=1))
    elif what == "collect": collect(os.path.realpath(sys.argv[2]))
    else: go(os.path.realpath(sys.argv[2]), sys.argv[3])
