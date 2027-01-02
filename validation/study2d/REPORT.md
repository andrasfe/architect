# Result: when the judge is sure, it agrees with the maintainers, and it is sure of no neutral pair

Run on 1 January 2027 by [`PROTOCOL.md`](PROTOCOL.md), pushed (`89924fc`) before any judgment. 442 questions, all answered by `claude-opus-5-6`. **Every bar passed.**

The strict verdict: a pair has a winner only when the judge names the same side in both orders and calls the margin `clear` or `large` both times.

| bar | needed | result | |
|---|---|---|---|
| right when sure: 157 maintainers' commits, 147 libraries | headline 85%, interval above 75% | **91.6%** (83.7 to 97.9); 88 of 93 verdicts | passed |
| `split`, 100 | 80% of its verdicts, at least 15 | 98.5%: 66 of 67 | passed |
| `merge`, 57 | 80% of its verdicts, at least 15 | 84.6%: 22 of 26 | passed |
| sure often enough | a verdict in 35% of the commits | 59%: 93 of 157 | passed |
| neutral pairs, 40 | a verdict in at most 2 | **0** | passed |
| planted defects, 24 | never for the defect; against it in half | 0 for, 20 against | passed |
| complete | | yes | passed |

The headline is the mean of the two kinds, as registered. The libraries are ones the model could not name classes of and that no study had asked about.

## What the answers show besides (found by looking: exploratory)

* **All 80 answers on neutral pairs say `slight`.** The judge still names a side there, as study 2b found, and 43 of 80 times it is the unedited one. Read strictly, that is no verdict, in all four kinds of edit, the ten identical copies among them.
* **Every answer taken alone** is right in 82.2% of the maintainers' commits, the same as in study 2b (82.0%). The gain comes from leaving out what the judge itself calls slight: those answers are right in 63%, the sure ones in 93%.
* **Merged classes are the weak side.** The judge gives a verdict on fewer of them (46% against 67%) and four of its five wrong verdicts are there. It passed the bar with little to spare: with one more wrong verdict `merge` would stand at 81%.
* **Two planted defects mostly get no verdict:** a constant replaced by its number (0 of 3 here, 1 of 3 in study 2's answers) and a member made more visible (2 of 3, 0 of 3). The other six kinds got a verdict against the defect in 17 of 18 here. A control that plants a defect should use kinds the judge sees.
* In 18 of 314 answers the judge said it knew which version came later. The libraries were chosen so that it should not.

## What follows, by the protocol

* **The strict verdict agrees with people about code written by people.** It may be used to accept or refuse one step of a gradual improvement and to compare a re-design with its original, **once a test of its own shows that Claude's hand on the code does not sway it** (study 2e), and with a neutral and a planted control in the same batch each time.
* Study 2b's verdict stands: the judge's single answer, or a majority of such answers, is no evidence. Only the strict verdict is, and "no verdict" is not "no difference".
* There is no fourth test of this kind. The instrument is this model with this question and this rule; another model, or a later version, is another instrument and starts over.

## What it does not show

* That the judge is fair to code written by Claude: every case here was written by people.
* That a chain of accepted steps ends better than it began. One wrong verdict in twelve, on steps that an author aims at the judge, is not the same as on commits by people. A loop needs anchors against the original and a placebo.
* That the maintainers were right; anything about whole systems (the judge saw at most 5,000 lines on a side, the files of one commit).

## What went differently

Nothing in the cases, the question, the rule or the bars. The neutral pairs were frozen twice before the protocol was pushed: the first count of changed lines counted every line after a removed empty line, so the cases were drawn again with a proper count (`neutral.changed`), before any judgment.
