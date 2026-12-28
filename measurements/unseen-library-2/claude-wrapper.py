#!/usr/bin/env python3
"""Stands in for `claude` on the PATH: refuses to run on an API key, runs the real one unchanged and notes its usage."""
import json, os, subprocess, sys
sys.path.insert(0, os.path.dirname(os.path.realpath(__file__)))
import guard
guard.refuse_keys()
r = subprocess.run([os.environ["REAL_CLAUDE"]] + sys.argv[1:], stdout=subprocess.PIPE)
sys.stdout.buffer.write(r.stdout); sys.stdout.flush()
cost = None
try:
    d = json.loads(r.stdout); d = d if isinstance(d, dict) else d[-1]; cost = d.get("total_cost_usd")
except Exception:
    for l in r.stdout.splitlines():
        try: cost = json.loads(l).get("total_cost_usd", cost)
        except Exception: pass
with open(os.environ["NESTED_LOG"], "a") as f:
    f.write(json.dumps({"cost": cost, "exit": r.returncode, "argv": sys.argv[1:][:12]}) + "\n")
sys.exit(r.returncode)
