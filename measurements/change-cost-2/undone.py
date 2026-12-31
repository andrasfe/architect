"""Can the check of the places fail? Every reference solution with one of its changes undone, eight of them at random for each change and version.

  undone.py WORK OUT      WORK as change_cost2.py prepare left it, OUT an empty directory
"""
import collections, concurrent.futures, os, random, re, shutil, subprocess, sys
import change_cost2 as c


def one(work, out, v, t, i, h, files):
    d = os.path.join(out, f"{v}.{t}.{i}.{h}")
    shutil.copytree(os.path.join(work, "versions", v), d, ignore=shutil.ignore_patterns("target", "test"))
    hunks = re.split(r"(?=^@@ )", files[i], flags=re.M)
    del hunks[h + 1]
    left = files[:i] + (["".join(hunks)] if len(hunks) > 1 else []) + files[i + 1:]
    with open(os.path.join(d, "p"), "w", encoding="utf-8") as f:
        f.write("".join(left))
    c.patch(d, "p")
    try:
        c.first.compile_only(d)
    except subprocess.CalledProcessError:
        return "does not compile"
    finally:
        os.remove(os.path.join(d, "p"))
    return "caught" if any(c.places(d, t).values()) else "not seen"


def main(work, out):
    rnd, jobs = random.Random(3), []
    for v in c.STAGES[1]:
        for t in c.TASKS:
            with open(os.path.join(c.SET, "reference", f"{t}.{v}.patch"), encoding="utf-8") as f:
                files = re.split(r"(?=^--- )", f.read(), flags=re.M)[1:]
            spots = [(i, h) for i, x in enumerate(files) for h in range(len(re.findall(r"^@@ ", x, re.M)))]
            jobs += [(v, t, i, h, files) for i, h in rnd.sample(spots, min(8, len(spots)))]
    with concurrent.futures.ThreadPoolExecutor(6) as ex:
        got = list(ex.map(lambda j: one(work, out, *j), jobs))
    for v in c.STAGES[1]:
        print(v, dict(collections.Counter(g for g, j in zip(got, jobs) if j[0] == v)))


if __name__ == "__main__":
    main(*map(os.path.realpath, sys.argv[1:]))
