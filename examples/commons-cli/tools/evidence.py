"""Resolve evidence quotes to line ranges in the pinned Commons CLI 1.4 sources.

    python3 tools/evidence.py SRC.json OUT.json MAIN_DIR TEST_DIR

SRC.json: {"_doc": ..., "evidence": [{"id", "kind", "source": "main"|"test", "file",
"fragments": [...]}]}. Each entry gets "lines": the smallest window holding its fragments in
order (the rule architect's evidence gate checks), and "quote": the fragments joined by " … ".
"""
import json
import re
import sys


def norm(text):
    lines = []
    for line in text.split("\n"):
        line = re.sub(r"^(/\*\*?|\*/|\*|//)\s?", "", line.strip())
        lines.append(line.strip())
    return re.sub(r"\s+", " ", " ".join(lines)).strip()


def found(lines, a, b, frags):
    hay, at = norm("\n".join(lines[a:b])), 0
    for q in frags:
        i = hay.find(norm(q), at)
        if i < 0:
            return False
        at = i + len(norm(q))
    return True


def resolve(text, frags):
    lines = text.split("\n")
    best = None
    for a in range(len(lines)):
        if norm(frags[0]).split(" ")[0] not in lines[a]:
            continue
        for b in range(a + 1, min(len(lines), a + 80) + 1):
            if found(lines, a, b, frags):
                if best is None or b - a < best[1] - best[0]:
                    best = (a, b)
                break
    if best is None:
        raise SystemExit(f"not found: {frags}")
    return [best[0] + 1, best[1]]


def main():
    src, out, main_dir, test_dir = sys.argv[1:5]
    spec = json.load(open(src))
    res = []
    for e in spec["evidence"]:
        root = main_dir if e["source"] == "main" else test_dir
        text = open(f"{root}/{e['file']}", encoding="utf-8").read()
        res.append({"id": e["id"], "kind": e["kind"], "source": e["source"], "file": e["file"],
                    "lines": resolve(text, e["fragments"]), "quote": " … ".join(e["fragments"])})
    json.dump({"_doc": spec["_doc"], "evidence": res}, open(out, "w"), indent=1, ensure_ascii=False)
    open(out, "a").write("\n")


main()
