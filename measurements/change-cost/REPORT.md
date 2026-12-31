# Result: the measure did not see its control, so it says nothing about the re-design

Run on 2026-12-29 by [`PROTOCOL.md`](PROTOCOL.md), which was pushed before (commit `9e4c40c`). 63 sessions, none stopped or run again, 24.10 US dollars at list prices (a subscription, not billed). The
numbers follow from `results.jsonl` by `change_cost.py analyse`.

**By the rule set beforehand nothing follows about architect's design.** The control, a version made harder to read on purpose, had to cost more. It cost **less**: 0.82 times the original, in all seven changes.

| | original | architect | scrambled (control) |
|---|---:|---:|---:|
| Mean cost of a session, US dollars at list prices | 0.39 | 0.44 | 0.31 |
| Cost against the original, change by change | - | 1.12 (p = 0.20) | **0.82 (p = 0.016)** |
| Solved, by the hidden test | 20 of 21 | 19 of 21 | 21 of 21 |
| Turns | 6.6 | 7.7 | 5.2 |
| Files / lines changed under `src/main` | 1.4 / 79 | 1.9 / 80 | 1.4 / 68 |
| Size of `src/main`, characters | 191,180 | 198,131 | 95,115 |

## Why, as far as can be seen

Everything in this section was found by looking afterwards.

* **The control was badly made.** It took away the names and the comments together. Without comments the code is half as long, and an agent pays for what it reads: input per session went down by about a third. Names that say
  nothing did not make up for that. The control should have changed one thing and kept the length.
* **The changes are small.** Each took about a minute and mostly one file. At this size the cost is mostly reading, and little of it is design. (A [study of 465 pull requests](https://arxiv.org/abs/2610.21914) reports the same for another
  measure of code quality: its link with cost went away once file size was accounted for.)
* **The noise is small.** Two sessions on the same version and change typically differ by a factor of 1.10, less than the 30% assumed.

## Against architect, and not a finding

The re-design was not cheaper in any way that shows. The two changes that go furthest into the parser cost more in it, 1.5 times (`partial-matching`) and 1.33 times (`keep-quotes`), and touched two to three files where the original needed one: the
parsing rules it moved into classes of their own have to be handed the new setting. That is what one would look for next. It is not evidence, because the measure failed its control and the differences over all changes are within chance.

## Faults of this pilot

* One hidden test asked for more than the task said. `deprecated-options` asks for a line with "the option's name"; the test accepts the long name only. The three sessions it failed printed the short one. By the task, all 63 are solved.
  The cost counts solved or not, so the result does not change.
* No session's log names another version of the library. Whether the model remembered the later releases cannot be seen.

## What follows

By the protocol the measure is changed or dropped. It is **not to be used** as it is, for architect or against it. Before another try:

1. a control with a defect of design and the same length, such as a rule written in three places instead of one, that has to cost more first;
2. changes large enough that finding every place matters more than reading a file once;
3. what a change misses as a second measure: did it reach every place it had to;
4. a protocol of its own, pushed first, and new sessions. These data are used up.

That was done: [`../change-cost-2`](../change-cost-2/REPORT.md). It did not see its control either, and the measure is dropped.
