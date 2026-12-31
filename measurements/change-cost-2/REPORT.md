# Result: heavy copying did not cost enough to be seen, so the measure is dropped

Run on 30 December 2026 by [`PROTOCOL.md`](PROTOCOL.md), which was pushed before (commit `fc98c51`). 48 cases, none stopped or run again, 39.27 US dollars at list prices (a subscription, not billed). The numbers follow from `results.jsonl` by
`change_cost2.py analyse`.

**By the rule set beforehand nothing follows about architect's re-design, and it was not measured.** The control, 1.4 with its rules copied out so that a correct change touches 1.43 times as many spots, had to cost more. It cost 1.085 times the original, which is within
chance (p = 0.15). It was the second try, so the measure is dropped.

| | original | copied (control) |
|---|---:|---:|
| Cost until complete, mean, US dollars at list prices | 0.79 | 0.84 |
| Against the original, change by change | - | **1.085** (p = 0.15; 95% interval 0.97 to 1.21) |
| Complete after the first agent | 24 of 24 | 24 of 24 |
| **Places missed** | **0 of 183** | **0 of 183** |
| Turns | 11.8 | 12.3 |
| Files / lines changed under `src/main` | 3.9 / 165 | 4.3 / 184 |

The interval is a t interval over the eight changes; it is not in the protocol.

| change | control against original |
|---|---:|
| conversion-cause | 1.31 |
| group-max-selected | 1.28 |
| hidden-options | 1.18 |
| strict-queries | 1.08 |
| help-ansi-codes | 1.02 |
| frozen-options | 1.02 |
| option-aliases | 0.97 |
| max-occurrences | 0.90 |

Two cases of the same change on the same version typically differ by a factor of 1.07. So it is not the noise that hides a large effect: on this library there is none.

## Is a perfect score to be believed?

Looked at afterwards, because nobody missing anything in 48 cases is suspicious.

* No agent saw the material. Two logs name this repository, both times in the refusal of a command by the rule that keeps agents out of it.
* The check can fail. `undone.py` undoes one change at random in the reference solutions, 128 times. 45 of these no longer compile. Of the 83 that do, the places catch 36.
* **It does not see everything.** The other 47 pass: Javadoc, spots without an effect, and spots that no place covers. They were not told apart. "Nothing missed" holds for the places that were tested.

## What this suggests, and is not a finding

An agent of this kind reads most of a library of 6,000 lines before it changes anything, and then finds every copy. Copies of a rule are said to be bad because someone forgets one. This one did not, when everything fits into what it can read at once. Whether that ends with larger systems, where nobody
reads everything, is open, and it is the case the owner has: legacy systems are larger than this. Nothing here says that design does not matter to people, who were not measured.

It does say this: **on a library of this size, "a later change costs an agent less" cannot be used as evidence for a design, by architect or anybody else,** if heavy copying of the very rules that change makes at most a fifth of a difference.

## Limits

* One library, one model, and one that has surely seen Commons CLI.
* The control was at the edge of what was asked of it: 1.43 times the spots, with 1.4 as the least, and in `hidden-options` 64 against 62.
* A true ratio of about 1.1 would have been found in 14 to 23% of cases. "Not seen" is not "not there".

## What follows

By the protocol the measure is not tried a third time in this form. No rule of architect changes. architect still has no outcome that shows its designs to be better; what is on record are analyzers' counts, a panel of one model, and two trials that did not favour it (DESIGN.md §18.6, §18.8).
