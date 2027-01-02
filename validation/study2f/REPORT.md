# Result: with Claude's hand on both sides, the strict verdict agrees with maintainers

Run on 2 January 2027 by [`PROTOCOL.md`](PROTOCOL.md), pushed (`064569d`) before any rewriting or judgment. 80 commits (40 `merge`, 40 `split`) from libraries the model could not name classes of; both sides of each rewritten by `claude-opus-5-6` in sessions that knew nothing of
each other, the structure proven unchanged by a program; 19 sides rewritten a second time. 99 pairs, 198 questions, all answered. **Every bar passed.**

| bar | needed | result | |
|---|---|---|---|
| right when sure: the rewritten maintainers' side against the rewritten side left behind | 80% of the verdicts, as the mean of the kinds; at least 10 verdicts | **88.1%**; 39 of 44 verdicts (`split` 23 of 25, `merge` 16 of 19) | passed |
| rarely wrong | a wrong verdict in at most 10% of the pairs | 6.3%: 5 of 80 | passed |
| sure often enough | a verdict in 30% of the pairs | 55%: 44 of 80 | passed |
| no verdict between two rewritings of the same code | at most 2, of at least 10 pairs | **0 of 19** | passed |
| enough, and complete | 60 pairs; every question answered | 80; yes | passed |

The two bars that study 2e failed with Claude's hand on one side (63% right, a wrong verdict in 17.5% of pairs) are passed with it on both (88%, 6.3%).

## What the answers show besides (found by looking: exploratory)

* **Merged classes stay the weaker side,** as in every study: 84% of the verdicts right against 92%, and fewer verdicts (19 of 40 against 25 of 40).
* **Next to the answers on the same commits before any rewriting** (studies 2b and 2d, read strictly): 38 right verdicts stayed right, 3 were lost, 1 was gained; 4 commits without a verdict got a wrong one, and 1 wrong one stayed. So rewriting both sides apart adds some noise (5 wrong
  where there was 1) and keeps most of the signal. In a loop the two sides share most of their lines, which should add less noise than two rewritings made apart; that is not shown.
* All 38 answers on the null pairs say `slight`.

## What follows, by the protocol

* **Between two versions that Claude wrote, the strict verdict agrees with what maintainers chose.** With study 2e this draws the line: the verdict counts when the same kind of hand wrote both sides (people's in study 2d, Claude's here), and not across hands.
* `architect gradual` may start by rewriting the original in Claude's hand, with its structure proven unchanged and its tests passing, and compare every later tree with that. **A valid anchor against that rewritten original then counts as evidence that the structure got better,**
  within the size the judge was tested on, judged by the model that was tested, and written by the model that was tested.
* It is evidence about one tree, and it is what maintainers would probably have chosen, not proof: the verdict was wrong in 5 of 44 here and 5 of 93 in study 2d.
* **Whether the loop as a whole makes designs better is not shown by this.** That takes a trial on libraries not used so far, with a placebo (steps dictated by dice, which must not be accepted) and the same model re-designing in one go as the comparison.
* This was the last test of a Claude judge. The instrument is fixed: `claude-opus-5-6` as judge and as author, the question in `architect/suite/judge.md`, the strict rule.

## What went differently

* Three commits were left out because a side does not parse with this Java; the next commits in the order took their place, as the protocol says. One of the three was among the first ten merges, so there are 19 null pairs, not 20. 73 of the 80 commits come from study 2b's sample and 7 from study 2d's.
* Nothing in the cases, the rewriting, the question, the rule or the bars changed after the protocol.

## What it does not show

That the verdict holds for an author who aims at the judge over many steps; that the rewritings kept the behaviour (nothing here is compiled; in a loop the tests decide that); anything about another author model, another judge, or code beyond 1,200 lines on a side rewritten and 5,000 judged.
