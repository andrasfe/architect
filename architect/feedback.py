"""What a draft changes in the eyes of the analyzers and the design pointers (DESIGN.md §18.10).

`machine.check` computes it beside the gates: it rejects nothing, no goal or grade reads it, and a replay
does not need it. Everything here is a pure function of two lists of findings and the sources they are in.

  new    in the draft and not in the step before it
  moved  the same problem at another place or under another name: neither fixed nor new
  gone   in the step before and no longer in the draft
  kept   in both
"""
import os
import re

from architect import canon

VERSION = "feedback-1"
GROUPS = 10             # groups of new findings printed; check.json holds all
SUPPRESSES = re.compile(r"@(?:java\.lang\.)?SuppressWarnings\b|@(?:[\w.]+\.)?SuppressFBWarnings\b|\bNOPMD\b|\bCPD-OFF\b|\bCHECKSTYLE[:.]\s*(?:OFF|SUPPRESS)", re.I)


def sources(src):
    """{class: its file's text} of a source tree, by the class name findings use."""
    out = {}
    for dp, _, fs in os.walk(src):
        for f in fs:
            if f.endswith(".java"):
                p = os.path.join(dp, f)
                out[os.path.relpath(p, src)[:-5].replace(os.sep, ".")] = canon.read_text(p)
    return out


def _line(src, x):
    ls = src.get(x["class"], "").split("\n")
    return " ".join(ls[x["line"] - 1].split()) if 0 < x["line"] <= len(ls) else ""


def _names(x):
    """The message without quoted names and numbers: what stays when something is renamed."""
    return re.sub(r"'[^']*'|\"[^\"]*\"|\d+", "#", x["message"])


def delta(before, after, before_src, after_src):
    """{"new", "moved", "gone", "kept"}: lists of findings (moved: [before, after] pairs). Equal keys are paired
    first, as often as they occur on both sides. Of what is left, two findings of one rule are one problem that
    moved when the line of code they are at is the same, or the class and member, or the class and message are."""
    pool, kept, new = {}, [], []
    for x in before:
        pool.setdefault(x["key"], []).append(x)
    for x in after:
        if pool.get(x["key"]):
            pool[x["key"]].pop(0)
            kept.append(x)
        else:
            new.append(x)
    gone, moved = [x for v in pool.values() for x in v], []

    def rule(x):
        return x["tool"], x["rule"]
    for same in (lambda x, s: rule(x) + (_line(s, x),) if len(_line(s, x)) >= 12 else None,
                 lambda x, s: rule(x) + (x["class"], x["member"]) if x["member"] else None,
                 lambda x, s: rule(x) + (x["class"], _names(x))):
        at, rest = {}, []
        for x in gone:
            k = same(x, before_src)
            if k:
                at.setdefault(k, []).append(x)
        for x in new:
            k = same(x, after_src)
            if k and at.get(k):
                y = at[k].pop(0)
                gone.remove(y)
                moved.append([y, x])
            else:
                rest.append(x)
        new = rest
    return {"new": new, "moved": moved, "gone": gone, "kept": kept}


def suppressions(before_src, after_src):
    """[[class, how many before, how many now]] where a class has more of them than before."""
    n = {c: len(SUPPRESSES.findall(t)) for c, t in before_src.items()}
    return [[c, n.get(c, 0), k] for c, t in sorted(after_src.items()) for k in [len(SUPPRESSES.findall(t))] if k > n.get(c, 0)]


def compare(before, after, before_src, after_src, original=()):
    """The feedback on one step for one list of findings. `original`: the findings on the original, which tell
    what is kept from it and what an earlier step of the run made."""
    d = delta(before, after, before_src, after_src)
    had = {x["key"] for x in original}
    return {"before": len(before), "now": len(after), "new": d["new"], "gone": len(d["gone"]), "moved": len(d["moved"]),
            "from_the_original": sum(x["key"] in had for x in d["kept"])}


def _grouped(found):
    groups = {}
    for x in found:
        groups.setdefault((x["rule"], x["class"]), []).append(x)
    return sorted(groups.items(), key=lambda kv: (-len(kv[1]), kv[0]))


def _lines(found):
    gs = _grouped(found)
    out = []
    for (rule, cls), xs in gs[:GROUPS]:
        x = xs[0]
        out.append(f"  {rule} {cls}:{x['line']}{' ' + x['member'] if x['member'] else ''}: {x['message'][:160]}"
                   + (f" (and {len(xs) - 1} more in this class)" if len(xs) > 1 else ""))
    if len(gs) > GROUPS:
        out.append(f"  ... and {sum(len(v) for _, v in gs[GROUPS:])} more in {len(gs) - GROUPS} groups: see `feedback` in the JSON output")
    return out


def text(fb):
    """The feedback for a person or an agent at a terminal, or ''."""
    if not fb:
        return ""
    if "unavailable" in fb:
        return f"no design feedback: {fb['unavailable']}"
    a, p, out = fb["analyzers"], fb["pointers"], []
    out.append(f"analyzers, against the step before: {len(a['new'])} new, {a['gone']} gone, {a['moved']} moved; {a['now']} in all, "
               f"{a['from_the_original']} of them as in the original")
    out += _lines(a["new"])
    if a["new"]:
        out.append("  A new finding does not refuse the step. `architect audit` says what has to be gone before the run ends.")
    for cls, was, now in fb["suppressions"]:
        out.append(f"  {cls} suppresses warnings in {now} place(s), {was} before: that hides findings, it fixes none")
    if p["now"] or p["gone"]:
        out.append(f"design pointers: {len(p['new'])} new, {p['gone']} gone, {p['now']} in all. Each is a question, not an error; "
                   "leave the code as it is where the answer is that it is right.")
        out += _lines(p["new"])
    return "\n".join(out)
