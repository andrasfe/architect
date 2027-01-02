# Study 2f: with Claude's hand on both sides, does the strict verdict agree with maintainers?

Written and pushed on 2 January 2027, before any code was rewritten for it and before the judge was asked about any pair here.

## Where this stands among the tests of the judge

| study | question | answer |
|---|---|---|
| 2, 2b | does the judge's single answer agree with people? | not usable: it names a winner where there is none |
| 2d | does the strict verdict agree with maintainers, on code people wrote? | yes: 88 of 93 verdicts, none on 40 neutral pairs |
| 2e | is it swayed when Claude's hand is on one side? | **yes, it is swayed.** It is no evidence across two different hands |
| **2f** | does it agree with maintainers when Claude's hand is on **both** sides? | this study |

Study 2e's answer stands whatever comes out here: a verdict between people's code and Claude's cannot be trusted. This study is not a repeat of it. It asks about the one situation study 2e left open and that a step-by-step improvement is in from its second step on:
both versions written by the same model. If the verdict holds there, a loop can be made to compare like with like from the start, by first rewriting the original in Claude's hand with its structure proven unchanged. If it does not hold, a Claude judge is of no use as
evidence about Claude's code, and that is final: **there is no further test of it.**

## The cases (`cases.json`, frozen)

Restructurings that maintainers made and kept, from libraries the model could not name classes of: the commits of studies 2b and 2d that study 2e did not rewrite and whose two sides have at most 1,200 lines each (56 `merge`, 96 `split`). In the order of a hash of the commit's id,
the first 40 of each kind for which both rewritings pass the check are used. Which those are follows from the check alone.

**The rewriting** is study 2e's, unchanged (`../study2e/RESTYLE.md`, `claude-opus-5-6`, one fresh session per side, the same check of the structure by `../study2e/Shape.java`, at least 15% of the lines changed, sent back once). Both sides of a commit are rewritten, by
sessions that know nothing of each other. For the first 10 commits of each kind the side left behind is rewritten a second time, by a third session.

## The pairs

* **equal, about 80:** the rewriting of the maintainers' side against the rewriting of the side they left behind. Right: the judge names the maintainers' structure.
* **null, about 20:** two rewritings of the same side. The structure is the same by construction and the hand is the same model's. The right answer is no verdict.

The strict verdict, the question and the model are study 2d's. Each pair is asked twice, the sides swapped.

## The bars

| bar | |
|---|---|
| right when sure | of the verdicts on `equal` pairs at least 80% right, as the mean of `split` and `merge`; at least 10 verdicts |
| rarely wrong | a wrong verdict in at most 10% of the `equal` pairs |
| sure often enough | a verdict in at least 30% of the `equal` pairs |
| no verdict between two rewritings of the same code | a verdict in at most 2 of the `null` pairs, and at least 10 such pairs |
| enough, and complete | at least 60 `equal` pairs; every question answered |

The first two are the bars study 2e failed (63% and 17.5%). Chance, with 80 pairs and a verdict in half of them: a judge that is right in 90% of its verdicts passes the first bar in about 98 tries of 100; one that is right in 63%, as in study 2e, in fewer than 2.

## What follows

| result | what follows |
|---|---|
| every bar passed | between two versions that Claude wrote, the strict verdict agrees with what maintainers chose. `architect gradual` may then start by rewriting the original in Claude's hand, with its structure proven unchanged and its tests passing, and compare every later tree with that. A valid anchor against that rewritten original then counts as evidence that the structure got better, within the size the judge was tested on. Whether the loop as a whole makes designs better still needs a trial with a placebo |
| any bar fails | a Claude judge is no evidence about code Claude wrote, in any arrangement. The loop keeps it to steer and claims nothing. No further test |

## What even a pass does not show

* That two rewritings made apart are like a tree and the next tree of a loop, where most lines are the same on both sides. Apart is the harder case for the judge, so a pass here should carry over; it is not shown.
* That the verdict holds for an author who aims at the judge over many steps.
* That the rewritings kept the behaviour: nothing here is compiled. In a loop the tests decide that.
* Anything about another author model or another judge.
