# Study 2b: the same judge, on libraries it does not remember

Written and pushed on 1 January 2027, before the judge was asked about any case here.

[Study 2](../study2/REPORT.md) failed on two bars: the judge nearly always knew the library, and the neutral control was not neutral. In the few cases it did not know it was mostly wrong, above all about merged files. So the
question left open is: **does one Claude judge agree with maintainers about a restructuring when it cannot remember what they did, and also when they merged classes?** The same judge, the same question (`../study2/JUDGE.md`), the same way of asking
(twice, sides swapped). **This is tried once.** If a bar fails, this judge is given up as evidence.

## The cases (`cases.json`, frozen)

* **Maintainers:** 60 commits that leave fewer files (`merge`) and 60 that leave more (`split`), from 114 libraries, at most one of each kind per library. The rule for a commit is study 2's, unchanged (`../study2/mine.py`): made before 2022, says that it restructures,
  kept for a year, neither side more than 1.25 times as long as the other.
* **Where from:** 5,197 Java repositories on GitHub with 5 to 40 stars, 0.3 to 12 MB, created before 2016, last changed from 2012 to 2023, no forks, as its search gave them for twelve words in the description and then per quarter of creation. In 975 of them a commit qualifies.
* **Not remembered:** the model was asked about each of the 975 by name, without any code, which classes of it it remembers (`RECALL.md`, `recall.jsonl`). A library is left out when two or more of up to ten names are right, or one that the commit adds or removes. That left out 554.
  Lucky guesses count as memory, so this errs on the strict side.
* Of what was left, the first 60 of each kind in the order of a hash of the commit's id.
* **Neutral:** nine finished designs, each against itself with two spaces of indent for four, and against itself under another package name. Nothing else changes.

**Changed after looking, before any judgment:** the first pool of 1,848 repositories left 31 cases of each kind. That is too few (see power), so the search per quarter was added. The subjects of the first pool's commits were seen; no rule was changed for them.

## The bars

A library counts once. Intervals are 95%, from 10,000 bootstrap samples of libraries.

| bar | |
|---|---|
| all maintainers' cases | right in at least 70%, interval above 50% |
| `split` alone | right in at least 60%, interval above 50% |
| `merge` alone | right in at least 60%, interval above 50% |
| neutral edits, 18 | the original preferred in 25% to 75% |
| order | at most 25% of the maintainers' cases go with the position |
| complete, and at least 30 libraries of each kind | |

Power for one kind with 60 cases: a judge that is right in 70%, 75% or 80% of them passes in 90%, 98% and all tries; one that guesses in about 3%, and it would have to pass twice.

## What follows

| result | what follows |
|---|---|
| every bar passed | with the experts' and the planted bars it passed in study 2, the judge counts as calibrated. It may compare architect's re-designs with the originals in study 3, under a protocol of its own |
| `merge` fails and the rest passes | the judge likes more files. architect's re-designs have more files than the originals, so its verdict on them is no evidence. Given up |
| anything else fails | given up |

After a failure, evidence has to come from outcomes that can be measured, on a system too large to be read whole (`DESIGN.md` §18.14).

## What a pass would not show

* That the judge is fair to code written by Claude. Everything here was written by people.
* That the maintainers were right. Many of these are small projects with one author, and some of the subjects say "refactoring" of a change that did more. This lowers the agreement that any judge can reach.
* That the judge judges whole systems: it sees the files that changed.
