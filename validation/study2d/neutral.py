"""Edits that change nothing a compiler or a reader of the design can see, each with a check that proves it from the two texts alone."""
import difflib, re
KINDS = ("identical", "tabs", "blank", "imports")
IMPORT = re.compile(r"\s*import\s+[\w.*\s]+;\s*$")


def lead(l): return l[:len(l) - len(l.lstrip(" \t"))]


def tabs(t):
    """Leading whitespace only: four spaces become a tab, or, in a file that indents with tabs, a tab becomes four spaces."""
    ls = t.split("\n"); to_spaces = sum(lead(l).startswith("\t") for l in ls) > sum(lead(l).startswith("    ") for l in ls)
    return "\n".join((lead(l).replace("\t", "    ") if to_spaces else lead(l).replace("    ", "\t")) + l[len(lead(l)):] for l in ls)


def blank(t):
    """No spaces at the end of a line, and never more than one empty line in a row."""
    out = []
    for l in (x.rstrip(" \t") for x in t.split("\n")):
        if l or not out or out[-1]: out.append(l)
    return "\n".join(out)


def block(ls):
    """First and last line of the imports, when nothing but imports and empty lines stands between them."""
    at = [i for i, l in enumerate(ls) if IMPORT.match(l)]
    if len(at) < 2 or any(ls[i].strip() and not IMPORT.match(ls[i]) for i in range(at[0], at[-1] + 1)): return None
    return at[0], at[-1] + 1


def imports(t):
    """The import lines in the order of the alphabet, as one block."""
    ls = t.split("\n"); b = block(ls)
    if not b: return t
    return "\n".join(ls[:b[0]] + sorted((l.strip() for l in ls[b[0]:b[1]] if l.strip()), key=lambda l: (l.startswith("import static"), l)) + ls[b[1]:])


def edit(kind, files):
    """The files after the edit, or None when a file has a text block (whose whitespace counts)."""
    if any('"""' in t for t in files.values()): return None
    return {p: t if kind == "identical" else globals()[kind](t) for p, t in files.items()}


def changed(a, b):
    """Lines of either side that the other does not have in that place."""
    n = 0
    for p in a:
        x, y = a[p].split("\n"), b[p].split("\n")
        n += sum(max(i2 - i1, j2 - j1) for op, i1, i2, j1, j2 in difflib.SequenceMatcher(None, x, y, autojunk=False).get_opcodes() if op != "equal")
    return n


def proof(kind, a, b):
    """None when b is a from which nothing but the layout named by kind differs; else what is wrong. It reads the two texts and trusts no edit."""
    if set(a) != set(b): return "other files"
    for p in a:
        x, y = a[p].split("\n"), b[p].split("\n")
        if '"""' in a[p]: return p + ": a text block"
        if kind == "identical":
            if x != y: return p + ": differs"
        elif kind == "tabs":
            if len(x) != len(y) or any(l[len(lead(l)):] != m[len(lead(m)):] for l, m in zip(x, y)): return p + ": more than leading whitespace differs"
            if any(lead(l).replace("\t", "    ") != lead(m).replace("\t", "    ") for l, m in zip(x, y)): return p + ": the depth of a line differs"
        elif kind == "blank":
            if [l.rstrip(" \t") for l in x if l.strip()] != [l for l in y if l.strip()]: return p + ": more than empty lines and trailing spaces differs"
        elif kind == "imports":
            i, j = block(x), block(y)
            if x == y: continue
            if not i or not j or x[:i[0]] != y[:j[0]] or x[i[1]:] != y[j[1]:]: return p + ": something outside the imports differs"
            if sorted(l.strip() for l in x[i[0]:i[1]] if l.strip()) != sorted(l.strip() for l in y[j[0]:j[1]] if l.strip()): return p + ": the imports are not the same"
    return None
