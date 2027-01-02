# Result: one measure of three agrees with maintainers, weakly. Repeated code does not

Run on 1 January 2027 by [`PROTOCOL.md`](PROTOCOL.md), pushed (`a693314`) before any analyzer was run on a case here. No AI took part. 809 commits of 651 libraries in the part kept for the test; 795 measured, 14 left out because an analyzer cannot read a file.

| measure | the sides differ in | lower on the maintainers' side: split | merge | headline | interval (98.3%) | needed: 60%, interval above 50%, each kind 55% and 20 commits | |
|---|---:|---:|---:|---:|---|---|---|
| **complexity of the worst method** (cyclomatic) | 166 of 795 | 60.7% of 117 | 63.3% of 49 | **62.0%** | 51.9 to 71.8 | | **passed** |
| cognitive complexity of the worst method | 185 | 57.4% of 136 | 59.2% of 49 | 58.3% | 48.3 to 68.1 | | failed |
| repeated code | 264 | 47.1% of 187 | 54.5% of 77 | 50.8% | 43.2 to 58.7 | | failed |

**What this says.** When maintainers restructure and the worst method's count of decisions changes, it goes down in about six commits of ten, whether they split classes or merged them. That is more than chance, and not much more.
Repeated code, the strongest hint of study 2, shows nothing on these libraries: a coin. The cognitive count of the same method leans the same way as the cyclomatic one and misses the bar.

**How far the pass carries** (honest limits, the first two found by looking: exploratory):

* In the third that was for looking around (`results-explore.json`), the same measure is at 49.5% of 67 commits. Both parts together give 58.6% (49.7 to 66.9). The pass rests on the part that was set aside for it, as registered; the other part does not support it.
* It is silent in four commits of five: the worst method is the same on both sides.
* Without commits whose subject says simplify, consolidate, combine or merge: 64.1% (52.4 to 74.5). The pass does not come from commits that announce it.

**Reported only, no bar, no claim:**

| | split | merge | headline |
|---|---:|---:|---:|
| all findings of the analyzers | 20.0% | 75.5% | 47.8% |
| PMD's findings | 37.0% | 66.4% | 51.7% |
| all decisions | 18.7% | 75.3% | 47.0% |
| lines | 13.4% | 82.0% | 47.7% |
| statements of the longest method | 58.6% | 65.8% | 62.2% (55.6 to 68.6, 95%) |
| share of statements in methods with more than ten decisions | 75.7% | 37.9% | 56.8% |

The totals follow the number of files, as in study 2: splitting raises them four times in five, merging lowers them three times in four. **On 651 libraries, the number of findings says nothing about which version the maintainers chose.**
The longest method behaves like the worst method. It was not registered, so it would need a test of its own on commits not yet looked at for it.

## What follows, by the protocol

* **Complexity of the worst method:** its change from an original to a re-design is evidence, weak for one pair and stronger over many. A step-by-step improvement may show it and use it to choose what to work on. Alone it accepts nothing.
* **Repeated code and cognitive complexity:** their change is no evidence that a design got better. They are not tested again on maintainers' commits.
* The rule the owner set for the analyzers (`DESIGN.md` §18.13) is a decision and stands as it is. What this study adds to it: meeting that rule is what the owner asked for; it is not a sign that people would call the design better.

## What went differently

* **A look at part of the data.** The first measuring run stopped with an error after 560 of the 809 commits (PMD gives up on a whole run for one file of commit `S0863`). The analysis was run once on those before the stop was noticed. It showed the same three verdicts (62.0%, 58.5%, 51.5%). Nothing was changed for it but the handling of such a file.
* **Three repairs of the program after the protocol, none of a measure or a bar:** a pool commit's two sides are built the way study 2 builds a maintainers' case (the first run stopped before measuring anything); a batch that PMD gives up on is halved until the commit with the file stands alone, and that commit is left out; the count of measured commits no longer includes the other part's.
* Study 2's "all findings" line was PMD and its copy-paste detector only (Checkstyle had stopped early); corrected there.

## What it does not show

That lower is better in any one case; that it holds for an author who aims at the measure (architect's gates look at complexity); that the maintainers were right; anything about whole systems.
