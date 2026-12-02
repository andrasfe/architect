"""The thin, versioned integration layer with jvm2lean.

jvm2lean is a given and still work in progress. architect never changes it: it pins one
commit (architect.lock) and asks, at run time, what that checkout can do (capabilities.json).
A gate that needs a missing capability does not approximate it; its obligation is reported as
unverified, with links to the jvm2lean issues that would supply it. So features light up when
the issues land and the pin is moved, without touching the orchestrator's control flow.
"""
import functools
import glob
import os
import re
import shutil
import subprocess

from architect import canon

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ISSUES = "https://github.com/andrasfe/jvm2lean/issues/"


def pin():
    return canon.load(os.path.join(REPO_ROOT, "architect.lock"))["jvm2lean"]


def manifest():
    return canon.load(os.path.join(REPO_ROOT, "capabilities.json"))


def checkout_dir():
    return os.environ.get("ARCHITECT_JVM2LEAN")


def _subject_lock(root):
    d = {}
    p = os.path.join(root, "scripts", "subject.lock")
    if os.path.exists(p):
        for line in canon.read_text(p).splitlines():
            if "=" in line and not line.startswith("#"):
                k, v = line.strip().split("=", 1)
                d[k] = v.strip('"')
    return d


def _java_version():
    try:
        out = subprocess.run(["java", "-XshowSettings:properties", "-version"], capture_output=True,
                             text=True, timeout=60).stderr
    except (OSError, subprocess.TimeoutExpired):
        return None, None
    v = re.search(r"java\.version = (\S+)", out)
    return (v.group(1) if v else None), out


def _probe(probe, root):
    kind = probe["kind"]
    if kind == "tool":
        ok = shutil.which(probe["name"]) is not None
        return ok, f"{probe['name']} {'found' if ok else 'not on PATH'}"
    if root is None or not os.path.isdir(root):
        return False, "no jvm2lean checkout (set ARCHITECT_JVM2LEAN)"
    if kind == "checkout":
        r = subprocess.run(["git", "-C", root, "rev-parse", "HEAD"], capture_output=True, text=True)
        head = r.stdout.strip()
        ok = head == pin()["commit"]
        return ok, f"checkout at {head[:12] or '?'}, pin {pin()['commit'][:12]}"
    if kind == "pinned_jdk":
        lock = _subject_lock(root)
        want, plat = lock.get("JDK_VERSION"), lock.get("JDK_PLATFORM")
        have, _ = _java_version()
        here = f"{os.uname().sysname} {os.uname().machine}"
        ok = have == want and (plat is None or plat == here)
        return ok, f"java {have} on {here}; model is of {want} on {plat}"
    if kind == "file":
        ok = os.path.exists(os.path.join(root, probe["path"]))
        return ok, f"{probe['path']} {'present' if ok else 'absent'}"
    if kind == "glob":
        ok = bool(glob.glob(os.path.join(root, probe["pattern"])))
        return ok, f"{probe['pattern']} {'matches' if ok else 'matches nothing'}"
    if kind in ("lean_symbol", "grep"):
        # one regex, or several that must all match (each somewhere under dirs)
        exts = (".lean",) if kind == "lean_symbol" else (".java", ".py", ".sh", ".lean")
        found = []
        for pat in probe.get("all", [probe.get("regex")]):
            rx, hit = re.compile(pat), None
            for d in probe["dirs"]:
                for dp, _, fs in sorted(os.walk(os.path.join(root, d))):
                    for fn in sorted(fs):
                        if hit is None and fn.endswith(exts):
                            with open(os.path.join(dp, fn), encoding="utf-8", errors="replace") as f:
                                if rx.search(f.read()):
                                    hit = os.path.relpath(os.path.join(dp, fn), root)
            if hit is None:
                return False, f"/{pat}/ not found under {', '.join(probe['dirs'])}"
            found.append(hit)
        return True, "found in " + ", ".join(sorted(set(found)))
    if kind == "missing":
        return False, probe["why"]
    raise ValueError(f"unknown probe kind {kind}")


@functools.lru_cache(maxsize=None)
def capabilities(root=None):
    """{name: {"ok": bool, "why": str, "issue": int|None, "what": str}} for the current machine."""
    root = root if root is not None else checkout_dir()
    out = {}
    for name, cap in manifest()["capabilities"].items():
        ok, why = _probe(cap["probe"], root)
        out[name] = {"ok": ok, "why": why, "issue": cap.get("issue"), "what": cap["what"]}
    return out


def gate_status(gate, root=None):
    """(available, missing) for a jvm2lean-backed gate. `missing` lists capability names."""
    caps = capabilities(root)
    need = manifest()["gates"][gate]
    missing = [c for c in need if not caps[c]["ok"]]
    return not missing, missing


def unavailable(gate, root=None):
    """A gate result for a gate that cannot run here: status 'unavailable', with the reasons and
    the jvm2lean issues that would supply what is missing. Grades treat it as no evidence."""
    _, missing = gate_status(gate, root)
    caps = capabilities(root)
    return {
        "status": "unavailable",
        "missing": missing,
        "issues": sorted({caps[m]["issue"] for m in missing if caps[m]["issue"]}),
    }


def issue_links(issues):
    return [f"{ISSUES}{i}" for i in issues]
