# Study 2c: do three measures of the analyzers agree with maintainers, on libraries they were never run on?

Written and pushed on 1 January 2027, before any analyzer was run on a case here. No AI takes part: the cases are found by rule, the measures are computed by PMD and its copy-paste detector, and a program compares them.

## Why

The owner wants evidence that a design got better, without people and with one AI only, and pointed at the analyzers. In [study 2](../study2/REPORT.md) three of their measures leaned the way the maintainers went, on too few libraries to tell:
repeated code, and the complexity of the worst method, counted two ways. The totals (all findings, all decisions) did not. So the three are tested once more, on libraries no analyzer has seen. This is a replication of a hint, with the bars set beforehand.

**Looked at afterwards in study 2's own numbers** (exploratory, and the reason for the headline below): the totals follow the number of files. Where maintainers split classes, the total of decisions is lower on their side in 28%, where they merged in 78%.
A measure like that says "fewer files", not "better". The three measures tested here lean the right way in both kinds.

## The cases (`cases.json`, frozen)

All 1,213 commits of [study 2b](../study2b/PROTOCOL.md)'s pool: 975 libraries, at most one commit that leaves more files (`split`, 839) and one that leaves fewer (`merge`, 374) per library, found by study 2's rule (`../study2/mine.py`), unchanged.
Whether the model remembers a library does not matter here, so none is left out. None of these libraries is in study 2.

A hash of the library's name puts it in one of two parts:

| part | libraries | commits | used for |
|---|---:|---:|---|
| `explore` | 324 | 404 | looking around: other measures, other thresholds. Proves nothing |
| `confirm` | 651 | 809 | the test below, once |

## The measures

As in study 2 (`../study2/measures.py`), on the sources of both sides as the judge would see them:

* `repeated`: tokens in code that the copy-paste detector finds repeated (50 tokens or more);
* `decisions_worst`: cyclomatic complexity of the worst method;
* `cognitive_worst`: cognitive complexity of the worst method.

A commit counts for a measure when the two sides differ in it; it scores 1 when the measure is lower on the side the maintainers chose.

**The headline is the mean of the share in `split` and the share in `merge`.** A measure that only follows the number of files gets a half.

## The bars, for each of the three

| bar | |
|---|---|
| headline | at least 60% |
| interval of the headline | above 50%; 10,000 bootstrap samples of libraries, corrected for three measures (98.3%) |
| each kind alone | at least 55%, and at least 20 commits that differ |
| complete | every commit of `confirm` is measured, or is left out because an analyzer cannot read a file; those are counted |

Also reported, with no bar: how often the sides differ at all (a measure that is silent on most commits is of little use), the same without commits whose subject says simplify, consolidate, combine or merge (they name what a measure counts),
and the totals, the lines, the statements of the longest method and the share of statements in methods with more than ten decisions.

## What follows

| result | what follows |
|---|---|
| a measure passes | it moves the way kept restructurings by people move, more often than chance. Its change from an original to a re-design is evidence, weak for one pair and stronger over many. A step-by-step improvement may use it to choose what to work on and may show it; alone it accepts nothing |
| a measure fails | its change is no evidence. It is not tested again on maintainers' commits |
| something in `explore` looks good | it needs a protocol and a test of its own on commits that were not looked at for it |

The rule the owner set for the analyzers (`DESIGN.md` §18.13: no rule finds more, at most a quarter of the findings left) is a decision and is not touched by any result here.

## What even a pass does not show

* That lower is better in every case. At 60 to 70% a measure is wrong about one pair in three.
* That it holds for an author who aims at the measure. Maintainers did not; architect's gates do look at repeated code and complexity. A number that is aimed at stops telling (`DESIGN.md` §18.12).
* That the maintainers were right. Their restructurings were made and kept; many of these projects have one author.
* Anything about whole systems: a side is the files of one commit, at most 5,000 lines.

## A fault of study 2 found while preparing this

Study 2 reported "all findings of PMD, its copy-paste detector and Checkstyle". Checkstyle stops at the first file it cannot read, and did so early in that run: for nearly all of the maintainers' cases its findings were not counted.
That line of study 2 is PMD and the copy-paste detector only. Its verdict ("not shown") stands; run again with Checkstyle going on, the headline for all findings on those cases is 52%. Here Checkstyle is told to go on, and a commit with a file it cannot read is left out.
