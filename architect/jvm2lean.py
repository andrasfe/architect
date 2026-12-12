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
import platform
import re
import shutil
import subprocess

from architect import canon

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ISSUES = "https://github.com/andrasfe/jvm2lean/issues/"


# A run may pin its own jvm2lean (run.json "jvm2lean": {"commit": ..., "branch": ...}, DESIGN.md
# §17.18): a fresh run can use a newer jvm2lean while older runs keep replaying at theirs.
_RUN_PIN = None


def use_run(config):
    """Make the pin of the run whose run.json is `config` the one every gate uses."""
    global _RUN_PIN
    want = (config or {}).get("jvm2lean")
    if want != _RUN_PIN:
        _RUN_PIN = want
        capabilities.cache_clear()


def pin():
    base = canon.load(os.path.join(REPO_ROOT, "architect.lock"))["jvm2lean"]
    return {**base, **_RUN_PIN, "from": "run.json"} if _RUN_PIN else base


def manifest():
    return canon.load(os.path.join(REPO_ROOT, "capabilities.json"))


def _head(d):
    try:
        return subprocess.run(["git", "-C", d, "rev-parse", "HEAD"], capture_output=True, text=True,
                              timeout=60).stdout.strip()
    except (OSError, subprocess.TimeoutExpired):
        return ""


def checkout_dir():
    """The jvm2lean checkout for the current pin: ARCHITECT_JVM2LEAN if it is at the pin, else the
    one scripts/setup-jvm2lean.sh made for that commit (ARCHITECT_JVM2LEAN_HOME, default
    ~/.cache/architect-jvm2lean, folder jvm2lean-<first 12 digits>), else ARCHITECT_JVM2LEAN as it
    is (the checkout probe then reports the mismatch)."""
    d = os.environ.get("ARCHITECT_JVM2LEAN")
    if _RUN_PIN:
        commit = pin()["commit"]
        if d and _head(d) == commit:
            return d
        home = os.environ.get("ARCHITECT_JVM2LEAN_HOME") or os.path.expanduser("~/.cache/architect-jvm2lean")
        alt = os.path.join(home, f"jvm2lean-{commit[:12]}")
        if os.path.isdir(alt):
            return alt
    return d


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


def model_java_version():
    """The version of the JDK architect runs the model gate with (ARCHITECT_JVM2LEAN_JDK, else
    the java on PATH)."""
    home = os.environ.get("ARCHITECT_JVM2LEAN_JDK")
    java = os.path.join(home, "bin", "java") if home else "java"
    env = {k: v for k, v in os.environ.items() if k not in ("_JAVA_OPTIONS", "JDK_JAVA_OPTIONS")}
    try:
        out = subprocess.run([java, "-XshowSettings:properties", "-version"], capture_output=True,
                             text=True, timeout=60, env=env).stderr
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
    if kind == "model_jdk":
        want = _subject_lock(root).get("JDK_VERSION")
        have, _ = model_java_version()
        system = f"{platform.system()} {platform.machine()}"
        ok = have is not None and have == want and system in probe.get("systems", ["Linux x86_64"])
        return ok, f"java {have} on {system} for the model (ARCHITECT_JVM2LEAN_JDK); the model is of {want}, compared on Linux x86_64"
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


def wired_status(gate, root=None):
    """(available, missing) for architect's implementation of a gate (capabilities.json `wired`)."""
    need = manifest().get("wired", {}).get(gate)
    if need is None:
        return False, ["not wired in architect"]
    caps = capabilities(root)
    missing = [c for c in need if not caps[c]["ok"]]
    return not missing, missing


def wired_gates():
    return sorted(manifest().get("wired", {}))


def baseline(gate):
    """A gate a run has not enabled: unavailable, as on a machine with nothing (every
    capability it needs missing). Machine-independent, so a run's records replay anywhere."""
    caps = manifest()["capabilities"]
    need = manifest()["gates"][gate]
    return {"status": "unavailable", "missing": list(need),
            "issues": sorted({caps[m]["issue"] for m in need if caps[m].get("issue")})}


def baseline_capabilities(enabled=()):
    """The capability record of a hybrid: those the run's enabled gates need, as present (a
    step that runs them fails without them), every other one as absent."""
    need = {c for g in enabled for c in manifest().get("wired", {}).get(g, [])}
    caps = manifest()["capabilities"]
    # a capability added later ("since") is recorded only where a gate needs it, so the records
    # of runs that never used it stay as they were
    return {n: n in need for n in sorted(caps) if "since" not in caps[n] or n in need}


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
