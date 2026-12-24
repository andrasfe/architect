"""Java source text, minimally lexed: which characters are code, and where a block ends.

Text surgery on sources (glue rewrites in hotspot.py, pruning in assemble.py, mutation sites in
adequacy.py) must not take a brace inside a comment, a string or a char literal for code.
"""


def skip(text, i):
    """The end of the comment, string or char literal that starts at `i`, or None when `i` is
    code. `i` itself must not be inside one."""
    n = len(text)
    if text.startswith("//", i):
        j = text.find("\n", i)
        return n if j < 0 else j
    if text.startswith("/*", i):
        j = text.find("*/", i + 2)
        return n if j < 0 else j + 2
    if text[i] in "\"'":
        j = i + 1
        while j < n and text[j] != text[i]:
            j += 2 if text[j] == "\\" else 1
        return min(j + 1, n)
    return None


def code_mask(text):
    """For each character: True when it is code (not in a comment, string or char literal)."""
    mask = [True] * len(text)
    i = 0
    while i < len(text):
        j = skip(text, i)
        if j is None:
            i += 1
        else:
            mask[i:j] = [False] * (j - i)
            i = j
    return mask


def block(text, i):
    """(index of the first code `{` at or after `i`, index of the `}` that closes it), or None
    when there is no such block. `i` must be code."""
    start, depth = None, 0
    while i < len(text):
        j = skip(text, i)
        if j is not None:
            i = j
            continue
        if text[i] == "{":
            start = i if start is None else start
            depth += 1
        elif text[i] == "}" and start is not None:
            depth -= 1
            if depth == 0:
                return start, i
        i += 1
    return None
