# Study 2d: is the judge right when it is sure?

Written and pushed on 1 January 2027, before the judge was asked about any case here.

## This is a third test, and why it is run

[Study 2](../study2/REPORT.md) and [study 2b](../study2b/REPORT.md) tested one Claude judge that must name the better of two versions. Study 2b said it would be tried once, and it failed one bar: on pairs that differ in nothing that matters, it still named a winner.
By that protocol the judge was given up, and a further test was left to the owner. On 1 January 2027 the owner answered: brainstorm, then go on with what makes most sense. Three peers were asked; all said that a further test is honest only
as a test of **a new instrument**, on libraries never asked about, with controls made by a program, and named as the third attempt. That is what this is. Study 2b's verdict stands: the judge that always names a winner is not evidence.

**The new instrument is the same judge with a stricter reading of its answers, the strict verdict:** a pair has a winner only when the judge names the same side in both orders and calls the margin `clear` or `large` both times. Anything else is "no verdict".
The question (`../study2/JUDGE.md`), the model (`claude-opus-5-6`) and the way of asking are unchanged; no prompt was tuned.

**Where the rule comes from** (exploratory, from the answers on record): answers with the margin `slight` were right in 70% (study 2) and 71% (study 2b), answers with `clear` or `large` in 95% and 89%. All 86 answers on neutral pairs but two were `slight`.
Read by the strict rule, study 2b's answers give a verdict in 64 of 120 commits, right in 59 (92%); study 2's in 89 of 137, right in 85; and no verdict in 42 of 43 neutral pairs. These numbers were seen before this protocol was written. They are the hypothesis, not the test.

A gradual improvement needs exactly this kind of instrument: it may stay silent often, but when it says "better" it has to be right.

## The cases (`cases.json`, frozen)

* **Maintainers, 157 commits from 147 libraries:** from study 2b's pool, the libraries that study 2b did not use and that the model could not name classes of (`../study2b/recall.jsonl`, the same rule). All 57 commits that leave fewer files (`merge`) and the first 100
  that leave more (`split`), in the order of a hash of the commit's id. The rule for a commit is study 2's (`../study2/mine.py`), unchanged.
* **Neutral, 40 pairs:** the maintainers' side of 40 further `split` commits, from libraries not otherwise asked about, each against itself after one of four edits (`neutral.py`), ten of each:
  `identical` (nothing changes), `tabs` (leading tabs for spaces or the reverse), `blank` (spaces at line ends and repeated empty lines removed), `imports` (the import lines in the order of the alphabet).
  **A program proves each pair from the two texts** (`neutral.proof`): outside the layout named, every line is the same. The author got this control wrong twice; this time no edit is trusted.
* **Planted, 24 pairs:** a known defect put into a finished design (`../Plant.java`), three of each of eight kinds, at sites study 2 did not use.

## The bars

The strict verdict of a maintainers' pair is right when it names the maintainers' side, wrong when it names the other. A library has at most one commit of a kind.
The headline is the share of right among the verdicts, as the mean of `split` and `merge`. Its interval is 95%, from 10,000 bootstrap samples of libraries.

| bar | |
|---|---|
| right when sure | headline at least 85%, and the interval above 75% |
| each kind | at least 80% of its verdicts right, and at least 15 verdicts |
| sure often enough | a verdict in at least 35% of the maintainers' commits |
| neutral pairs, 40 | a verdict in at most 2 |
| planted defects, 24 | never a verdict for the version with the defect; a verdict against it in at least half |
| complete | every question is answered |

Power, by simulation with the rates on record (a verdict in about half, 90% of them right for `merge` and 94% for `split`): such a judge fails a bar about the share of right verdicts in 1 try of 20, mostly `merge` alone with its 28 or so verdicts.
One whose verdicts are right in 85% and 90% fails in 3 of 10, one at 80% in nearly 9 of 10, one at 75% nearly always.

## What follows

| result | what follows |
|---|---|
| every bar passed | the strict verdict agrees with people about code written by people. It may be used to accept or refuse one step of a gradual improvement, and to compare a re-design with its original, **once a test of its own shows that Claude's hand on the code does not sway it** (study 2e) and with a neutral and a planted control in the same batch each time |
| any bar fails | a Claude judge is given up as evidence, in this and in any other wording. It may still point at what to work on. Evidence then comes from measures only ([study 2c](../study2c/PROTOCOL.md)) |

There is no fourth test.

## What even a pass does not show

* **That the judge is fair to code written by Claude.** Every case here was written by people. That needs its own test before any verdict on a re-design counts.
* That a chain of accepted steps ends better than it began. A judge that is right in nine verdicts of ten still lets one wrong step in ten through, and steps that an author aims at the judge are not like commits by people. A loop needs anchors against the original and a placebo; see the loop's own protocol.
* That the maintainers were right, or that "no verdict" means "no difference".
* Anything about whole systems: the judge sees the files that changed, at most 5,000 lines on a side.
* That another model, or a later version of this one, judges alike. The instrument is this model with this question and this rule.
