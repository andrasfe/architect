# Study 2: may a judge that is not a person say that a design got better?

Written and pushed on 1 January 2027, before the judge was asked about any case here and before any analyzer was run on one.

## Why

The owner asked for empirical evidence that architect's re-designs are better than the originals, without human judges, fully automatic, and with one AI only. An AI's opinion of an
AI's work proves nothing by itself. But people have already judged Java designs, and their judgments are on record. So the instruments are tested on those first. **Only an instrument
that agrees with what people decided may be used on architect's re-designs (study 3).** There are two kinds: one Claude judge, and the outside analyzers, which involve no AI.

## The cases (`cases.json`, frozen)

| part | cases | what people decided |
|---|---:|---|
| experts | 52 pairs of classes, 5 systems | 70 professionals rated 304 classes ([Schnappinger et al.](https://figshare.com/articles/dataset/A_Software_Maintainability_Dataset/12801215)). Pairs from one system, within 20% of each other's length, at least 0.75 apart on the scale from 0 to 3; no class twice, the largest differences first |
| maintainers | 137 commits, 58 libraries | a restructuring that the maintainers made before 2022 and still had a year later (`mine.py` has the whole rule). 91 leave more files (`split`), 46 fewer (`merge`) |
| planted | 24 edits | a known defect put into a finished design (`../Plant.java`), three of each of eight kinds |
| neutral | 25 edits | renamed, reordered or reformatted, no better and no worse |

Length is matched for the experts because length alone nearly gives their ratings (`../REPORT.md`, section 3). Commons CLI, Commons CSV and minimal-json are in the last two parts only.

**What was changed after looking, before any judgment.** The first list had 164 commits. Reading their subjects showed some that add or move functions. Two rules were added for all: neither side more than 1.25 times as long as the
other, and no subject that says add, initial, undo or backpedal. A rehearsal on two commits of Commons CSV, which are not in the sample, showed that the judge recognises the library and knows which version came later; the
bar "not from memory" was added for that.

## What the instruments do

**The judge.** One fresh Claude session per question (`claude-opus-5-6`, reading tools only, in an empty directory), which sees the files that differ, as `one/` and `two/`, and names the better one (`JUDGE.md`, `JUDGE_CLASS.md`).
Licence texts and lines with a version, a date or an author are blanked. Every case is asked twice with the sides swapped. A case scores 1 when both answers are as people decided, 0 when neither is, 0.5 when the judge goes with the position.

**The analyzers** (`measures.py`), on the maintainers' and the planted cases: all findings of PMD, its copy-paste detector and Checkstyle; PMD's alone; cyclomatic complexity of the worst method and in total; cognitive complexity of the worst method;
repeated tokens. SpotBugs needs compiled code, which half a commit does not give. A case scores 1 when the measure is lower on the side the maintainers chose and 0 when it is higher; equal values are left out and counted.

## The bars

The unit of the maintainers' part is the library: each counts once. Intervals are 95%, from 10,000 bootstrap samples.

| bar for the judge | |
|---|---|
| experts | right in at least 70%, and the interval above 50% |
| maintainers | right in at least 70% by library, and the interval above 50% |
| no taste for more or fewer files | at least 60% in `split` and in `merge` |
| not from memory | at least 60% in the maintainers' cases where the judge says in both answers that it does not know which version came later, and at least 20 such cases |
| planted defects | at least 80% |
| neutral edits | the original is preferred in 25% to 75% |
| order | at most 25% of the cases go with the position |
| complete | every question is answered |

**A measure of the analyzers** agrees with people when it is lower on the maintainers' side in at least 60% by library, with at least 20 libraries where it differs, and the interval, corrected for six measures (99.2%), is above 50%.

Chance: a coin passes the experts' bar in 0.2% of tries and the maintainers' in fewer than 1 in 300. Power: a judge that is right in 75%, 80% or 85% of cases passes the experts' bar in 79%, 96% and nearly all tries, and the maintainers' in 89%, 99% and all.

## What follows

| result | what follows |
|---|---|
| the judge passes every bar | it may judge architect's re-designs against the originals in study 3, whose protocol comes first |
| the judge fails one | its verdict on a re-design is no evidence. It is not asked again with another prompt on these cases |
| a measure agrees with people | its change from original to re-design counts as evidence in study 3, next to the judge or without it |
| a measure does not | its change is reported and is no evidence that a design got better. What the owner demands of the analyzers (`DESIGN.md` §18.13) is not touched: that is a decision, not a finding |
| nothing passes | there is no instrument yet, and architect makes no claim that its designs are better |

Every result is published. Missing answers are asked again until every question has one; a question that has an answer is never asked twice.

## What even a clear result does not show

* **That the judge is fair to its own work.** Every case here was written by people. A re-design by Claude could please Claude for reasons people do not share. Study 3 has to face that.
* That a maintainer's restructuring was better in every eye. It was made and kept, by people who own the code. Some of the disagreement will be theirs.
* That the judge did not remember. It says itself whether it does; nobody can check that. The experts' ratings are public as well.
* Anything about whole systems. Experts saw one class, and the judge sees the files that changed, at most 5,000 lines on a side.

The source of the rated classes and the ratings are not in this repository, because the record states no licence; `cases.json` has the SHA-256 of `labels.csv`.
