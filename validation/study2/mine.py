"""mine.py GITDIR OUT [REPO...]: re-designs that maintainers made and kept, found by rule and not by reading.

A case is a commit to the main Java sources of a library that (all of it read from git, nothing judged):
  * is no merge, and was made before 2022, when no agent wrote such commits;
  * says in its subject that it restructures (WANTED) and names nothing that changes behaviour or only text (UNWANTED);
  * adds or deletes at least one source file that git does not see as a rename (-M50%);
  * changes 2 to 25 main source files and 80 or more lines, and those files have at most 5,000 lines on either side;
  * leaves about as much code as before: neither side is more than 1.25 times as long as the other, so that it moves code and adds or drops little;
  * was kept: a year later every file it added is there, by name, every file it deleted is not, and the library was still changed after that.
Stratum `split` leaves more files than before, `merge` fewer; commits that leave as many are not used. At most PER commits per
library and stratum, in the order of a hash of the commit's id, so that nobody picks."""
import collections, concurrent.futures as cf, hashlib, json, os, re, subprocess, sys
WANTED = re.compile(r"\b(refactor\w*|extract\w*|split\w*|restructur\w*|reorgani[sz]\w*|decoupl\w*|encapsulat\w*|inlin\w*|consolidat\w*|simplif\w*|merg(?:e|ed|ing)|combin\w*|redesign\w*|mov(?:e|ed|ing))\b", re.I)
UNWANTED = re.compile(r"\b(fix\w*|bugs?|support\w*|features?|deprecat\w*|javadocs?|tests?|testing|format\w*|renam\w*|licen[sc]es?|packages?|pull request|branch|generat\w*|java ?\d+|upgrad\w*|revert\w*|performance|faster|optimi[sz]\w*|modules?|maven|gradle|examples?|benchmarks?|add(?:s|ed|ing)?|initial|undo\w*|backpedal\w*)\b", re.I)
BEFORE, YEAR, PER, FILES, CHANGED, LINES, RATIO = 1640995200, 365 * 86400, 2, (2, 25), 80, 5000, 1.25


def git(repo, *a):
    r = subprocess.run(["git", "-C", repo, "-c", "core.quotepath=off", *a], capture_output=True)
    if r.returncode: raise RuntimeError(r.stderr.decode("utf-8", "replace")[-300:])
    return r.stdout.decode("utf-8", "replace")


def main_java(p):
    q = "/" + p.lower()
    return p.endswith(".java") and not re.search(r"/(test|tests|testing|example|examples|sample|samples|demo|benchmark|benchmarks|jmh|integration|it|package-info\.java|module-info\.java)(/|$)|test[^/]*\.java$|/src/(test|it|jmh)|-tests?/|-benchmarks?/", q)


def names(repo, rev):
    return {os.path.basename(p) for p in git(repo, "ls-tree", "-r", "--name-only", rev).split("\n") if p.endswith(".java")}


def size(repo, rev, paths):
    return sum(git(repo, "show", f"{rev}:{p}").count("\n") for p in paths)


def cases(repo):
    lib = os.path.basename(repo)[:-4]; why = collections.Counter(); found = []
    end = int(git(repo, "log", "-1", "--format=%ct", "HEAD"))
    for line in git(repo, "log", "--no-merges", "--format=%H%x09%P%x09%ct%x09%s", "HEAD", "--", "*.java").split("\n"):
        if not line: continue
        sha, parent, t, subject = line.split("\t", 3); t = int(t)
        if t >= BEFORE or not parent or not WANTED.search(subject) or UNWANTED.search(subject): continue
        why["says it restructures"] += 1
        st = [x.split("\t") for x in git(repo, "diff-tree", "-r", "-M50%", "--name-status", parent, sha).split("\n") if x]
        st = [x for x in st if any(main_java(p) for p in x[1:])]
        add, dele = [x[1] for x in st if x[0] == "A"], [x[1] for x in st if x[0] == "D"]
        if len(add) == len(dele): why["as many files"] += 1; continue
        if not FILES[0] <= len(st) <= FILES[1]: why["files"] += 1; continue
        ch = sum(int(a) + int(b) for a, b, p in (x.split("\t") for x in git(repo, "diff-tree", "-r", "-M50%", "--numstat", parent, sha).split("\n") if x) if a != "-" and p.rstrip("}").endswith(".java"))
        if ch < CHANGED: why["lines"] += 1; continue
        old, new = [x[1] for x in st if x[0] != "A"], [x[-1] for x in st if x[0] != "D"]
        if not old or not new: why["one side is empty"] += 1; continue
        lo, ln = size(repo, parent, old), size(repo, sha, new)
        if max(lo, ln) > LINES: why["too long"] += 1; continue
        if max(lo, ln) > RATIO * min(lo, ln): why["adds or drops too much"] += 1; continue
        if end < t + YEAR: why["no year after it"] += 1; continue
        later = names(repo, git(repo, "rev-list", "-1", f"--before={t + YEAR}", "HEAD").strip())
        if any(os.path.basename(p) not in later for p in add) or any(os.path.basename(p) in later for p in dele): why["not kept"] += 1; continue
        found.append({"library": lib, "commit": sha, "parent": parent, "time": t, "subject": subject, "stratum": "split" if len(add) > len(dele) else "merge",
                      "old": sorted(old), "new": sorted(new), "old_lines": lo, "new_lines": ln, "added": len(add), "deleted": len(dele)})
    found.sort(key=lambda c: hashlib.sha256(c["commit"].encode()).hexdigest()); n = collections.Counter(); kept = []
    for c in found:
        n[c["stratum"]] += 1
        if n[c["stratum"]] <= PER: kept.append(c)
    return lib, kept, dict(why, eligible=len(found))


if __name__ == "__main__":
    d, out = sys.argv[1:3]; repos = sys.argv[3:] or sorted(x[:-4] for x in os.listdir(d) if x.endswith(".git"))
    with cf.ThreadPoolExecutor(6) as ex: res = list(ex.map(lambda r: cases(f"{d}/{r}.git"), repos))
    json.dump({"cases": [c for _, k, _ in res for c in k], "left_out": {l: w for l, _, w in res}}, open(out, "w"), indent=1); print(json.dumps({l: w for l, _, w in res}))
    for _, k, _ in res:
        for c in k: print(c["library"], c["stratum"], c["commit"][:8], c["old_lines"], c["new_lines"], c["subject"][:90])
