"""The original as the measure of what the analyzers may find (DESIGN.md §18.12).

From the fourth edition of the rules on, a re-design is held to this: no rule of an outside analyzer finds
more than it finds in the original. Counting per rule, and not pairing findings by class and member, means
that a new name neither frees a finding nor makes an old one count as new. What is over is due: fixed, or
excepted by the panel for a reason that can be checked. The rest is shown and asks for nothing.

A mark that silences an analyzer counts as a finding of the rule `architect:Suppression`, in the original
too, so that hiding a finding is no way to get under the original's count.

From the fifth edition on the re-design also has to be much better than the original (§18.13): of the findings the
original has, at most a share may be left. What is left is counted per rule like the rest: as many findings as the
rule has now, up to what it has in the original. No exception lowers that count, because the panel is asked only about
what a rule finds beyond the original. The share is the owner's number: SHARE by default, or `analyzer_share` in the
run's run.json.
"""
import collections
import fnmatch
import math
import re

from architect import analyzers, feedback

EDITION = 4                 # target.py's `rules` from which this holds
SHARE_EDITION = 5           # ... and from which a new target states the share of findings that may be left
SHARE = 0.25                # the default for the owner's "much better": three of four findings of the original are gone
MARKS = re.compile(r'@(?:java\.lang\.)?SuppressWarnings\s*\([^)]*"(?:PMD[^"]*|all|unused|CPD-START|checkstyle:[^"]*)"[^)]*\)'
                   r"|@(?:[\w.]+\.)?SuppressFBWarnings\b|\bNOPMD\b|\bCPD-OFF\b|\bCHECKSTYLE[:.]\s*OFF\b")


def marks(sources):
    """One finding for every place in `sources` ({class: text}) that tells an analyzer to be silent."""
    return [analyzers.finding("architect", "Suppression", cls, "", text.count("\n", 0, m.start()) + 1,
                              "a mark that silences an analyzer: it hides findings and fixes none")
            for cls, text in sorted(sources.items()) for m in MARKS.finditer(text)]


def of(cache, src, classes, keep_old=()):
    """What counts on the original: the analyzers' findings and the marks, without the classes the target
    keeps as they are, which are not judged in the re-design either."""
    sources = feedback.sources(src)
    kept = {c for c in sources if any(fnmatch.fnmatchcase(c, p) for p in keep_old)}
    return analyzers.without(analyzers.analyze(cache, src, classes) + marks(sources), kept)


def over(found, original):
    """({rule: how many more findings than in the original}, the findings that may be the added ones: those of
    such a rule whose key the original does not have as often). There are never fewer of them than are over."""
    now, was = analyzers.rules(found), analyzers.rules(original)
    more = {r: n - was.get(r, 0) for r, n in now.items() if n > was.get(r, 0)}
    have, added = collections.Counter(x["key"] for x in original), []
    for x in found:
        if have[x["key"]] > 0:
            have[x["key"]] -= 1
        elif f"{x['tool']}:{x['rule']}" in more:
            added.append(x)
    return more, added


def left(found, original):
    """{rule: how many of the original's findings are left}: what the rule finds now, up to what it finds in the original."""
    now, was = analyzers.rules(found), analyzers.rules(original)
    return {r: min(n, was[r]) for r, n in now.items() if r in was}


def allowed(original, share):
    """How many of the original's findings may be left: `share` of them, rounded up."""
    return math.ceil(round(share * len(original), 9))
