# Result: the judge agrees with maintainers it cannot remember, and fails the neutral control again

Run on 1 January 2027 by [`PROTOCOL.md`](PROTOCOL.md), pushed (`84e68a8`) before any judgment. 276 questions, all answered.

**By the rule set beforehand the judge is not calibrated, and its verdict is no evidence that a re-design of architect's is better.** One bar failed, and the protocol says "anything else fails: given up".

| bar | needed | result | |
|---|---|---|---|
| all maintainers' cases, 120 commits, 114 libraries | 70%, interval above 50% | 82.0% (75 to 89) | passed |
| `split`, 60 | 60%, interval above 50% | 85.8% (77 to 93) | passed |
| `merge`, 60 | 60%, interval above 50% | 77.5% (67 to 88) | passed |
| **neutral edits, 18** | the original preferred in 25 to 75% | **100%** | **failed** |
| order | at most 25% go with the position | 3.3% | passed |
| complete; 30 libraries of each kind | | yes; 60 and 60 | passed |

So the two doubts study 2 left did not hold up here: on libraries whose classes the model could not name, it agreed with the maintainers, and it did so for merged classes too.

## Why the neutral control failed (found by reading the answers afterwards: exploratory)

* **In all 18 pairs the judge says that the design is the same,** and every margin is "slight", in 36 of 36 answers. The question allows no tie. It then falls back on something trivial, the same way each time: a package name that fits the Javadoc, or the indent.
  A judge that breaks ties consistently cannot pass this bar. The bar asked for a coin flip where the sensible answer is "neither".
* **The indent edit was wrong as well.** The six designs of minimal-json are indented by two spaces already; the edit flattened method bodies onto their signatures. That is worse code, and the judge said so.
* This is the second faulty control by the same author. It is not used here to turn the failure into a pass.
* **What the failure does show:** without a tie, this judge names a winner where there is none. Used as it is on a re-design, a "slight" win could rest on polish and not on design.

## What follows

* Nothing of architect's is judged with it, and no claim is made that a design got better.
* The protocol said that this is tried once. A third test, with a question that allows a tie and with new neutral pairs, would change a consequence after the data was seen. That is not for an agent to decide: it is put to the owner, with the case against it.
* The other way stays open: outcomes that can be measured, on a system too large to be read whole.
