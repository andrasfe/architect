"""author.py WORKSPACE LOGDIR CAP: run one author to the end of its work or of its budget.

A fresh Claude Code session with every customisation off (no project notes, memory, hooks or MCP
servers) works in WORKSPACE on GOAL.md there. When it stops, it gets the same fixed message
(NUDGE), until it answers DONE twice in a row or the cap is reached. The cap covers the session
and every `claude` it starts itself (run/claude notes those)."""
import json, os, re, subprocess, sys, time, uuid
WS, LOG, CAP = os.path.realpath(sys.argv[1]), os.path.realpath(sys.argv[2]), float(sys.argv[3])
MODEL, MAX_TURNS_OF_NUDGE, HOURS = "claude-opus-5-6", 30, 12
HERE = os.path.dirname(os.path.realpath(__file__))
NUDGE = ("If the work in GOAL.md is not finished, go on with it. If it is, read the whole result once more against "
         "GOAL.md and design-rubric.md as a critical senior reviewer would, and fix what is worth fixing. "
         "End your answer with a line that says only DONE if you changed nothing because nothing is worth changing, "
         "and with a line that says only MORE otherwise.")
DENY = [f"{t}(/{p}/**)" for t in ("Read", "Edit") for p in
        ("/Users/andraslferenczi/architect", "/Users/andraslferenczi/.claude", os.path.dirname(HERE))]
os.makedirs(LOG, exist_ok=True)
state_p = os.path.join(LOG, "state.json")
st = json.load(open(state_p)) if os.path.exists(state_p) else {"session": str(uuid.uuid4()), "turns": [], "started": time.time()}
nested_log = os.path.join(LOG, "nested.jsonl")
env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDECODE", "CLAUDE_CODE_", "ARCHITECT_"))}
env.update(REAL_CLAUDE="/Users/andraslferenczi/.local/bin/claude", NESTED_LOG=nested_log, PATH=HERE + os.pathsep + env["PATH"])

def nested():
    if not os.path.exists(nested_log): return 0.0
    return sum(json.loads(l)["cost"] or 0 for l in open(nested_log))

def save():
    json.dump(st, open(state_p, "w"), indent=1)

while True:
    done = [t["done"] for t in st["turns"]]
    own = max([t["cost"] or 0 for t in st["turns"]] or [0])
    spent = own + nested()
    why = ("finished" if done[-2:] == [True, True] else "cap" if CAP - spent < 1 else
           "turns" if len(done) > MAX_TURNS_OF_NUDGE else "time" if time.time() - st["started"] > HOURS * 3600 else None)
    if why:
        st["end"], st["spent"], st["own"], st["nested"] = why, round(spent, 2), round(own, 2), round(nested(), 2)
        st["hours"] = round((time.time() - st["started"]) / 3600, 2)
        save(); print(json.dumps({k: st[k] for k in ("end", "spent", "own", "nested", "hours")})); break
    n = len(st["turns"])
    argv = [env["REAL_CLAUDE"], "-p", "--safe-mode", "--strict-mcp-config", "--model", MODEL, "--permission-mode", "auto",
            "--permission-prompts", "none", "--tools", "Bash,Read,Edit,Write,Glob,Grep", "--settings",
            json.dumps({"permissions": {"deny": DENY}}), "--max-budget-usd", f"{CAP - nested():.2f}",
            "--output-format", "stream-json", "--verbose"] + (["--resume", st["session"]] if n else ["--session-id", st["session"]])
    prompt = NUDGE if n else open(os.path.join(WS, "GOAL.md")).read()
    out = os.path.join(LOG, f"turn{n:02d}.jsonl")
    t0 = time.time()
    with open(out, "w") as f, open(out + ".err", "w") as e:
        subprocess.run(argv, input=prompt, text=True, stdout=f, stderr=e, cwd=WS, env=env)
    res = {}
    for l in open(out):
        try: d = json.loads(l)
        except ValueError: continue
        if d.get("type") == "result": res = d
    last = (res.get("result") or "").strip().splitlines()[-1:] or [""]
    st["turns"].append({"cost": res.get("total_cost_usd"), "subtype": res.get("subtype"), "error": bool(res.get("is_error")),
                        "minutes": round((time.time() - t0) / 60, 1), "done": bool(n) and re.sub(r"\W", "", last[0]) == "DONE"})
    save(); print(json.dumps(st["turns"][-1]), flush=True)
    if not res or res.get("is_error") and "budget" not in (res.get("subtype") or ""):
        print("stopped by an error, not by the author: look at", out); break
