"""The validation service: a designer sends sources, the service says accepted or rejected (DESIGN.md §18.16).

The one who designs and the one who checks are kept apart. The designer (an agent, or a person) gets a kit to start from and
sends back sources. The service holds them to everything architect knows how to check and answers with the result and nothing
of how it was reached. Rejected means: back to the drawing board.

    the operator, who owns the system:
      python3 -m architect service HOME register NAME --src SRC --tests TESTS [--lib JAR]... --test-lib JAR... [--no-hand]
      python3 -m architect service HOME serve [--port 8765] [--feedback verdict|counts|full]
      python3 -m architect service HOME attempts NAME          everything the service knows about each attempt
    the designer, who knows only the address:
      python3 -m architect kit URL NAME OUT                    what to start from: src/, tests/, lib/, check.sh
      python3 -m architect validate URL NAME SRC               send the sources under SRC; exit 0 accepted, 20 rejected
      python3 -m architect design URL NAME WORK --attempts N   fresh authors, one per attempt, each from the drawing board

What a tree is held to, the cheap things first; the first group that fails ends it:
  constraints  what people demand and is not up for trade: it compiles alone, every published member of the original is still
               published, the original's code still calls every overridable hook, every test that passes on the original passes.
               These are told in full: a designer has to know what it broke.
  analyzers    the owner's rule (§18.12, §18.13) over seven outside analyzers (extra.py): no rule finds more than in the
               original, and at most the owner's share of the original's findings is left.
  design       the judge's strict verdict names the tree against the one the kit holds, with a neutral and a planted control in
               the same batch (gradual.compare); and the panel of three accepts it (review.hold), which is the owner's
               "team of three agents". A tree too large to be judged (more than gradual.FILES files or gradual.LINES lines differ)
               is rejected as such.

What the designer is told is set by the operator (`--feedback`):
  verdict  accepted or rejected, which group failed, and for constraints what broke. The default: a check that is aimed at
           stops telling (§18.12), so the tools, their rules, the judge and the panel stay out of sight.
  counts   and how far off: findings left and allowed, rules over the original, the panel's mean scores.
  full     and every finding, the judge's reasons and the panel's findings.
HOME holds everything and is the operator's: the designer never reads it. Run the service under another account or on another
machine if the designer must not be able to.

The kit holds the original in the author's hand when `register` made it (gradual.hand; the default): the judge agrees with
maintainers only when the same kind of hand wrote both sides (validation/study2e, study2f). An answer is evidence of a better
structure only then, and only for a designer that is the model that was tested.
"""
import collections
import http.server
import io
import json
import os
import shutil
import subprocess
import tarfile
import tempfile
import threading
import urllib.error
import urllib.request

from architect import baseline, canon, gradual, review

FEEDBACK = ("verdict", "counts", "full")
ATTEMPTS = 20                   # per system: a designer cannot feel its way to what the checks are
MOST = 20 * 1024 * 1024         # bytes of one submission
_locks = collections.defaultdict(threading.Lock)


class Refused(Exception):
    pass


def _home(home, name):
    if not name or not all(c.isalnum() or c in "-_." for c in name) or name.startswith("."):
        raise Refused("a system's name is letters, digits, - _ and .")
    return os.path.join(os.path.realpath(home), "systems", name)


def system(home, name):
    d = _home(home, name)
    if not os.path.exists(os.path.join(d, "gradual.json")):
        raise Refused(f"no system {name}")
    return gradual.Gradual(d)


def systems(home):
    d = os.path.join(os.path.realpath(home), "systems")
    return sorted(x for x in os.listdir(d) if os.path.exists(os.path.join(d, x, "gradual.json"))) if os.path.isdir(d) else []


def register(home, name, src, tests, libs=(), test_libs=(), hand=True, share=baseline.SHARE, say=lambda *a: None):
    """Take a system in: copy it, see that it stands, and (unless told not to) rewrite it in the author's hand."""
    d = _home(home, name)
    try:
        r = gradual.init(d, src, tests, libs, test_libs, share, tools="seven")
        if hand:
            h = gradual.hand(gradual.Gradual(d), say=say)
            r["hand"] = {k: h[k] for k in ("files", "parts", "moved")}
    except gradual.Refused as e:
        raise Refused(str(e))
    return r


def attempts(g):
    p = g.p("attempts.jsonl")
    if not os.path.exists(p):
        return []
    with open(p, encoding="utf-8") as f:
        return [json.loads(x) for x in f if x.strip()]


# ---------------------------------------------------------------- the kit

README = """# What to start from

`src/` is the code to re-design. `tests/` are its tests and `lib/` the jars they need; `sh check.sh` compiles `src/` alone for
Java 8 and runs the tests. It must end with `ALL PASS`.

When your design is ready, send `src/` to the service. It answers accepted or rejected. It does not say how it decides.

What must stay as it is, and is told when broken:
* every public and protected class and member, with its signature;
* every call the code makes to a public or protected method that a subclass could override;
* what the code does: the tests in `tests/` (do not edit them) pass.

Beyond that the design is yours, and it is judged as a whole: each class with one clear reason to change, few and sensible
dependencies, each rule in one place, helpers and state hidden where they belong, small clear methods, likely changes local,
nothing a careful reviewer or a code analyzer would stop at. Do not silence an analyzer with a comment or an annotation.
If the answer is rejected, do not patch: go back to the design.
"""


def kit(g):
    """A gzipped tar of what a designer starts from."""
    work = tempfile.mkdtemp(prefix="architect-kit-")
    try:
        d = gradual.workspace(g, os.path.join(work, "kit"))
        for f in ("WEAK.md", "STEP.md"):
            os.remove(os.path.join(d, f))
        with open(os.path.join(d, "README.md"), "w", encoding="utf-8") as f:
            f.write(README)
        buf = io.BytesIO()
        with tarfile.open(fileobj=buf, mode="w:gz") as tf:
            tf.add(d, arcname=".")
        return buf.getvalue()
    finally:
        shutil.rmtree(work, ignore_errors=True)


def unpack(raw):
    """{path: text} of the Java sources in a gzipped tar: those under a top `src/` if there is one, else all."""
    if len(raw) > MOST:
        raise Refused("the submission is too large")
    out = {}
    try:
        with tarfile.open(fileobj=io.BytesIO(raw), mode="r:*") as tf:
            for m in tf:
                parts = [x for x in m.name.split("/") if x not in ("", ".")]
                if m.isfile() and m.name.endswith(".java") and ".." not in parts and not m.name.startswith("/") and m.size <= MOST:
                    out["/".join(parts)] = tf.extractfile(m).read().decode("utf-8", "replace")
    except (tarfile.TarError, EOFError, OSError) as e:
        raise Refused(f"the submission is no gzipped tar: {e}")
    if any(p.startswith("src/") for p in out):
        out = {p[4:]: t for p, t in out.items() if p.startswith("src/")}
    if not out:
        raise Refused("the submission holds no Java sources")
    return out


def pack(src):
    buf = io.BytesIO()
    with tarfile.open(fileobj=buf, mode="w:gz") as tf:
        tf.add(src, arcname="src", filter=lambda m: m if m.isdir() or m.name.endswith(".java") else None)
    return buf.getvalue()


# ---------------------------------------------------------------- validation

def _panel(g, files, model):
    work = tempfile.mkdtemp(prefix="architect-panel-")
    try:
        gradual.write_tree(files, os.path.join(work, "code"))
        return review.hold(os.path.join(work, "code"), g.p("original", "src"), [], {}, model, tests=g.p("original", "tests"))
    finally:
        shutil.rmtree(work, ignore_errors=True)


def inspect(g, files, model=gradual.MODEL):
    """Everything the service finds out about a tree, until the first group fails: the record the operator keeps."""
    orig, first = gradual.look(g, g.original()), gradual.base(g)
    rec = {"tree": gradual.digest(files), "accepted": False, "failed": None}
    if gradual.digest(files) == gradual.digest(first):
        return dict(rec, failed="constraints", constraints=["nothing was changed"])
    c, problems = gradual.gates(g, files, orig)
    if problems:
        return dict(rec, failed="constraints", constraints=problems)
    over, added = baseline.over(c["findings"], orig["findings"])
    left, allowed = sum(baseline.left(c["findings"], orig["findings"]).values()), baseline.allowed(orig["findings"], g.config["share"])
    rec["analyzers"] = {"findings": len(c["findings"]), "original": len(orig["findings"]), "left": left, "allowed": allowed, "over": over,
                        "added": [{k: x[k] for k in ("tool", "rule", "class", "line", "message")} for x in added]}
    if over or left > allowed:
        return dict(rec, failed="analyzers")
    j = gradual.compare(g, first, files, model)
    rec["judge"] = j
    if not j["as_tested"]:
        return dict(rec, failed="design", too_large=True)
    if not j["valid"]:
        return dict(rec, undecided=True)            # a control came out wrong: the service cannot tell, and says so
    if j["verdict"] != "better":
        return dict(rec, failed="design")
    try:
        p = _panel(g, files, None)
    except review.ReviewError as e:
        return dict(rec, undecided=True, panel_error=str(e)[-300:])
    rec["panel"] = {"verdict": p["verdict"], "reviews": p["reviews"], "models": p["models"]}
    return dict(rec, accepted=True) if p["verdict"]["accepted"] else dict(rec, failed="design")


def answer(rec, n, left, feedback):
    """What the designer is told of a record."""
    out = {"accepted": rec["accepted"], "attempt": n, "attempts_left": left, "failed": rec["failed"]}
    if rec.get("undecided"):
        out["undecided"] = "the service could not decide (one of its own controls came out wrong); this attempt does not count, send it again"
    if rec["failed"] == "constraints":
        out["constraints"] = rec["constraints"]
    if rec.get("too_large"):
        ch = rec["judge"]["changed"]
        out["too_large"] = (f"{ch['files']} files differ from the kit, with {max(ch['lines'])} lines on a side; the design can be judged up to "
                            f"{gradual.FILES} files and {gradual.LINES} lines. Re-design less of it at once")
    if feedback in ("counts", "full"):
        if "analyzers" in rec:
            a = rec["analyzers"]
            out["analyzers"] = {"findings": a["findings"], "original": a["original"], "left": a["left"], "allowed": a["allowed"], "rules_over": len(a["over"])}
        if "judge" in rec:
            out["judge"] = rec["judge"]["verdict"]
        if "panel" in rec:
            scores = collections.defaultdict(list)
            for r in rec["panel"]["reviews"]:
                for k, v in r["scores"].items():
                    scores[k].append(v["score"])
            out["panel"] = {"accepted": rec["panel"]["verdict"]["accepted"], "scores": {k: round(sum(v) / len(v), 2) for k, v in sorted(scores.items())}}
    if feedback == "full":
        if "analyzers" in rec:
            out["analyzers"].update(over=rec["analyzers"]["over"], added=rec["analyzers"]["added"])
        if "judge" in rec:
            out["judge_reasons"] = [a["why"] for a in rec["judge"]["answers"]["design"]]
        if "panel" in rec:
            out["panel_findings"] = [f for r in rec["panel"]["reviews"] for f in r["findings"]]
    return out


def validate(g, files, feedback="verdict", model=gradual.MODEL):
    """Hold a tree to everything and keep the record; returns what the designer is told. A tree that was sent before
    gets the answer it got, and uses no attempt."""
    if feedback not in FEEDBACK:
        raise Refused("feedback is verdict, counts or full")
    with _locks[g.dir]:
        before = attempts(g)
        counted = [a for a in before if not a.get("undecided")]
        same = next((a for a in counted if a["tree"] == gradual.digest(files)), None)
        if same:
            return answer(same, same["n"], ATTEMPTS - len(counted), feedback)
        if len(counted) >= ATTEMPTS:
            raise Refused(f"all {ATTEMPTS} attempts at this system are used up; the operator decides what happens next")
        rec = dict(inspect(g, files, model), n=len(before) + 1)
        gradual.write_tree(files, g.p("attempts", str(rec["n"])))
        with open(g.p("attempts.jsonl"), "a", encoding="utf-8") as f:
            f.write(json.dumps(rec, sort_keys=True, ensure_ascii=False) + "\n")
        return answer(rec, rec["n"], ATTEMPTS - len(counted) - (not rec.get("undecided")), feedback)


# ---------------------------------------------------------------- over HTTP

def handler(home, feedback):
    class H(http.server.BaseHTTPRequestHandler):
        def log_message(self, *a):
            pass

        def send(self, code, body, kind="application/json"):
            if not isinstance(body, bytes):
                body = (json.dumps(body, sort_keys=True, ensure_ascii=False) + "\n").encode("utf-8")
            self.send_response(code)
            self.send_header("Content-Type", kind)
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)

        def route(self, post):
            parts = [x for x in self.path.split("?")[0].split("/") if x]
            try:
                if parts == ["systems"] and not post:
                    return self.send(200, {"systems": systems(home)})
                if len(parts) == 3 and parts[0] == "systems":
                    g = system(home, parts[1])
                    if parts[2] == "kit" and not post:
                        return self.send(200, kit(g), "application/gzip")
                    if parts[2] == "attempts" and not post:
                        a = attempts(g)
                        left = ATTEMPTS - sum(not x.get("undecided") for x in a)
                        return self.send(200, {"attempts": [answer(x, x["n"], left, "verdict") for x in a]})
                    if parts[2] == "validate" and post:
                        n = int(self.headers.get("Content-Length") or 0)
                        if not 0 < n <= MOST:
                            raise Refused("send a gzipped tar of the sources as the body")
                        return self.send(200, validate(g, unpack(self.rfile.read(n)), feedback))
                self.send(404, {"error": "no such address"})
            except (Refused, gradual.Refused) as e:
                self.send(400, {"error": str(e)})
            except Exception as e:                      # the service's fault, not the designer's
                self.send(500, {"error": f"{type(e).__name__}: {str(e)[:300]}"})

        def do_GET(self):
            self.route(False)

        def do_POST(self):
            self.route(True)
    return H


def server(home, port=8765, feedback="verdict", host="127.0.0.1"):
    if feedback not in FEEDBACK:
        raise Refused("feedback is verdict, counts or full")
    return http.server.ThreadingHTTPServer((host, port), handler(os.path.realpath(home), feedback))


# ---------------------------------------------------------------- the designer's side

def _call(url, data=None):
    req = urllib.request.Request(url, data=data, method="POST" if data is not None else "GET",
                                 headers={"Content-Type": "application/gzip", "User-Agent": "architect"} if data is not None else {"User-Agent": "architect"})
    try:
        with urllib.request.urlopen(req, timeout=6 * 3600) as r:
            return r.read()
    except urllib.error.HTTPError as e:
        with e:
            body = e.read().decode("utf-8", "replace")
        try:
            why = json.loads(body)["error"]
        except (ValueError, KeyError, TypeError):
            why = f"the service answered {e.code}"
        raise Refused(why)
    except (urllib.error.URLError, OSError) as e:
        raise Refused(f"the service cannot be reached: {e}")


def fetch_kit(url, name, out):
    if os.path.exists(out) and os.listdir(out):
        raise Refused(f"{out} is not empty")
    raw = _call(f"{url.rstrip('/')}/systems/{name}/kit")
    os.makedirs(out, exist_ok=True)
    with tarfile.open(fileobj=io.BytesIO(raw), mode="r:gz") as tf:
        for m in tf:
            parts = [x for x in m.name.split("/") if x not in ("", ".")]
            if ".." in parts or m.name.startswith("/") or not (m.isfile() or m.isdir()):
                raise Refused("the kit holds a path it must not")
        tf.extractall(out, filter="data")
    return out


def submit(url, name, src):
    if not os.path.isdir(src):
        raise Refused(f"no such directory: {src}")
    return json.loads(_call(f"{url.rstrip('/')}/systems/{name}/validate", pack(src)).decode("utf-8"))


TASK = """# Re-design this library

`README.md` says what is in this directory and what must stay as it is. Read it first.

Re-design the code in `src/` so that its design is as good as you can make it. When you are done, it is sent to a service that
accepts or rejects it. The service does not say how it decides, and nobody answers questions: decide and carry on.
Leave the code working: `sh check.sh` must end with `ALL PASS`.

{before}When you are done, write one sentence that says what your design is to `DESIGN.txt`. Work only inside this directory.
"""


def design(url, name, work, tries=5, author_model=gradual.MODEL, say=lambda *a: None):
    """Fresh authors, one per attempt, each from the kit: design, send, and on a rejection start again from the drawing
    board, knowing only what was tried and what the service answered."""
    out = []
    env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDECODE", "CLAUDE_CODE_", "ARCHITECT_RUN", "ARCHITECT_CACHE"))
           or k in ("CLAUDE_CODE_OAUTH_TOKEN", "CLAUDE_CODE_USE_BEDROCK", "CLAUDE_CODE_USE_VERTEX")}
    for i in range(1, tries + 1):
        d = fetch_kit(url, name, os.path.join(work, f"attempt-{i}"))
        before = "" if not out else "Earlier designs were rejected. Do not repeat them; think again about the design as a whole:\n\n" + "".join(
            f"* {o['what'] or 'a design'}: " + ("it broke what must stay: " + "; ".join(o["answer"].get("constraints", []))[:800] if o["answer"].get("failed") == "constraints"
                                               else o["answer"].get("too_large") or "rejected") + "\n" for o in out) + "\n"
        try:
            r = subprocess.run(gradual.author_command(author_model), input=TASK.format(before=before), capture_output=True, text=True, cwd=d, env=env,
                               timeout=3 * gradual.AUTHOR_TIMEOUT)
            failed = f"the author failed (exit {r.returncode})" if r.returncode else None
        except subprocess.TimeoutExpired:
            failed = "the author did not finish in time"
        p = os.path.join(d, "DESIGN.txt")
        what = canon.read_text(p).strip()[:600] if os.path.exists(p) else ""
        if failed:
            out.append({"attempt": i, "what": what, "answer": {"accepted": False, "failed": None, "error": failed}})
            say(f"attempt {i}: {failed}")
            continue
        a = submit(url, name, os.path.join(d, "src"))
        out.append({"attempt": i, "what": what, "answer": a})
        say(f"attempt {i}: {'ACCEPTED' if a['accepted'] else 'undecided' if a.get('undecided') else 'rejected (' + str(a['failed']) + ')'}: {what[:160]}")
        if a["accepted"]:
            break
    return {"accepted": bool(out) and out[-1]["answer"]["accepted"], "attempts": out}
