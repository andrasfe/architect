"""Claude Code hooks for a coding agent driving architect (DESIGN.md §16.8, layer 3).

    python3 -m architect.hooks pre-tool-use   # PreToolUse on Edit|Write|MultiEdit|NotebookEdit
    python3 -m architect.hooks stop           # Stop: `architect status --check` on every run

These only save wasted work. Soundness comes from the gates and CI (layer 1), which re-check
everything whoever edited it; a shell command can get past a hook, never past CI.

pre-tool-use blocks edits inside a run directory (a directory with run.json) once the run
has started (roots.lock exists), except under nodes/<id>/work/, where the creative steps
happen. In a worktree made by `architect assign <node>`, only nodes/<node>/work/ is writable.
State files change only through `architect` commands; human files only through a person's
signed commit.
"""
import json
import os
import subprocess
import sys


def _run_dir(path):
    d = os.path.dirname(os.path.abspath(path))
    while d != os.path.dirname(d):
        if os.path.exists(os.path.join(d, "run.json")):
            return d
        d = os.path.dirname(d)
    return None


def _assigned(run):
    """The node a worktree was assigned to by `architect assign` (§16.8), if any."""
    try:
        with open(os.path.join(run, ".architect-assigned.json"), encoding="utf-8") as f:
            return json.load(f)["node"]
    except (OSError, ValueError, KeyError):
        return None


def pre_tool_use():
    ev = json.load(sys.stdin)
    inp = ev.get("tool_input", {})
    path = inp.get("file_path") or inp.get("notebook_path")
    if not path:
        return 0
    run = _run_dir(path)
    if run is None or not os.path.exists(os.path.join(run, "roots.lock")):
        return 0
    rel = os.path.relpath(os.path.abspath(path), run).split(os.sep)
    if len(rel) >= 4 and rel[0] == "nodes" and rel[2] == "work":
        mine = _assigned(run)
        if mine is None or rel[1] == mine:
            return 0
        print(f"architect: this worktree is assigned to {mine}; write only under nodes/{mine}/work/.", file=sys.stderr)
        return 2
    print(f"architect: {'/'.join(rel)} is run state or a frozen/human file. Write only under nodes/<id>/work/ "
          f"and change state with `architect submit|climb`; see CLAUDE.md.", file=sys.stderr)
    return 2


def stop():
    root = subprocess.run(["git", "rev-parse", "--show-toplevel"], capture_output=True, text=True).stdout.strip() or "."
    bad = []
    for dp, dns, fs in os.walk(root):
        dns[:] = [d for d in dns if d not in (".git", ".cache", "node_modules", "records")]
        if "run.json" in fs and "roots.lock" in fs:
            r = subprocess.run([sys.executable, "-m", "architect", "--run", dp, "status", "--check"],
                               capture_output=True, text=True, cwd=os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
            if r.returncode:
                bad.append(f"{os.path.relpath(dp, root)}:\n{r.stdout}{r.stderr}")
    if bad:
        print("architect: state check failed; fix it before stopping:\n" + "\n".join(bad), file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    sys.exit({"pre-tool-use": pre_tool_use, "stop": stop}[sys.argv[1]]())
