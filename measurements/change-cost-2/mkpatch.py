"""mkpatch.py BEFORE AFTER OUT: the difference of two src/main trees as a patch without times or paths of this machine."""
import os, re, subprocess, sys, tempfile
b, a, out = map(os.path.abspath, sys.argv[1:])
with tempfile.TemporaryDirectory() as t:
    for n, p in (("a", b), ("b", a)):
        os.makedirs(os.path.join(t, n, "src")); os.symlink(os.path.join(p, "src", "main"), os.path.join(t, n, "src", "main"))
    r = subprocess.run(["diff", "-ruN", "a/src/main/", "b/src/main/"], cwd=t, capture_output=True, text=True).stdout
r = re.sub(r"^diff .*\n", "", r, flags=re.M)
r = re.sub(r"^((?:---|\+\+\+) [ab]/\S+)\t.*$", lambda m: m.group(1), r, flags=re.M)
open(out, "w", encoding="utf-8").write(r)
