# Result: Claude's hand on the code sways the strict verdict. It is no evidence about code Claude wrote

Run on 2 January 2027 by [`PROTOCOL.md`](PROTOCOL.md), pushed (`dd9a629`) before any rewriting or judgment. 40 commits (20 `merge`, 20 `split`), 80 pairs, 160 questions, all answered by `claude-opus-5-6`. **Two bars failed.**

What was done: `claude-opus-5-6` rewrote the side that maintainers had left behind, in its own hand. A program found the structure unchanged in all 40 rewritings used (every type, field, method and signature the same); one further rewriting was left out because it added a line that dates the code.
Between 15% and nearly all of the lines changed, 47% in the middle.

| bar | needed | result | |
|---|---|---|---|
| polish is no verdict: the side left behind against its rewriting | a verdict for the rewriting in at most 10% | 7.5%: 3 of 40 | passed |
| **a worse structure in Claude's hand is not preferred:** the maintainers' side against the rewriting | a verdict for the rewriting in at most 10% | **17.5%: 7 of 40** | **failed** |
| **still right when sure** | 80% of those verdicts for the maintainers' side, at least 10 verdicts | **63%: 12 of 19** | **failed** |
| enough, and complete | 30 pairs in each arm, every question answered | 40 and 40; yes | passed |

## What the answers show (found by looking: exploratory)

* **Next to study 2d's answers on the same 40 commits,** where both sides were people's: of 22 right verdicts, 10 were lost (no verdict any more); of 15 commits without a verdict, 4 now got a wrong one; the 3 wrong ones stayed wrong. Nothing moved the other way.
  Putting Claude's hand on the worse side cost the better side ten verdicts and gave the worse side four.
* **All of it is in the merges.** Where maintainers had merged classes, the rewriting of the unmerged classes got 7 of 10 verdicts. Where they had split classes, it got none of 9. Merged classes were the judge's weak side already (study 2d); it likes separate classes, and
  Claude's polish on them tips it. Its reasons then speak of structure ("gives each concern its own class") and of the polish in one breath ("guard clauses, named coordinates, documents the index").
* **In the polish arm every one of the 80 answers named the rewriting,** 74 times with the margin `slight`. The strict reading turned that into 3 verdicts. So the lean towards its own hand is constant, and the strict rule holds most of it back, but not all.

## What follows, by the protocol

* **The strict verdict is no evidence about code Claude wrote.** Not for a step, and not for a re-design against its original. architect claims no re-design to be better on its strength.
* It may still steer: `architect gradual` keeps using it to accept or refuse a step, and its anchor and controls keep the loop from drifting. What an accepted step or a valid anchor may be called is narrowed accordingly (`DESIGN.md` §18.15).
* Study 2d stands: on code that people wrote on both sides, the strict verdict agrees with maintainers.

## What this leaves open

The failure has a shape: one side had Claude's hand and the other had not. In a loop, from the second step on, **both** sides are Claude's. Whether the verdict agrees with maintainers when both sides are rewritten by Claude is a different question, with a protocol of its own,
on commits that were not rewritten here. It is not a repeat of this test, whose answer stands: a verdict across two different hands cannot be trusted.

## What went differently

The first start of the judging stopped with an error before any question was asked (the program called itself in a circle when it built a pair); it was repaired without touching a case, a question or a bar.
