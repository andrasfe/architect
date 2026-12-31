"""One fresh Claude Code agent on the subscription, in the directory given, with the text given. For making the material; nothing it does is data.

  ask.py DIR PROMPT_FILE [MINUTES]
"""
import json, os, subprocess, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.dirname(os.path.realpath(__file__))), "change-cost"))
import guard

guard.refuse_keys()
d, prompt, minutes = os.path.realpath(sys.argv[1]), open(sys.argv[2], encoding="utf-8").read(), int((sys.argv + ["40"])[3])
deny = [f"{t}(/{p}/**)" for t in ("Read", "Edit") for p in ("~/architect", "~/.claude", "~/.m2")]
env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDECODE", "CLAUDE_CODE_", "ARCHITECT_"))}
p = subprocess.Popen(["claude", "-p", "--safe-mode", "--strict-mcp-config", "--model", "claude-opus-5-6", "--permission-mode", "auto", "--permission-prompts", "none",
                      "--no-session-persistence", "--tools", "Bash,Read,Edit,Write,Glob,Grep", "--settings", json.dumps({"permissions": {"deny": deny}}),
                      "--output-format", "stream-json", "--verbose"], stdin=subprocess.PIPE, stdout=subprocess.PIPE, text=True, cwd=d, env=env)
import threading
clock = threading.Timer(minutes * 60, p.terminate)
clock.start()
p.stdin.write(prompt)
p.stdin.close()
bad = None
with open(d.rstrip("/") + ".log", "w") as log:
    for line in p.stdout:
        log.write(line)
        try:
            x = json.loads(line)
        except ValueError:
            continue
        bad = bad or guard.problem(x)
        if bad:
            p.terminate()
            break
        if x.get("type") == "result":
            print(os.path.basename(d), x.get("subtype"), x.get("num_turns"), "turns:", (x.get("result") or "")[-1500:])
p.wait()
clock.cancel()
sys.exit(f"stopped: {bad}" if bad else p.returncode)
