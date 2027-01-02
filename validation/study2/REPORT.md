# Result: the judge is not calibrated, and no measure of the analyzers agrees with people

Run on 1 January 2027 by [`PROTOCOL.md`](PROTOCOL.md), which was pushed (`c5c54ac`) before any judgment. 476 questions, all answered. `results.json` follows from
`judgments.jsonl` and `measures.json` by `study2.py analyse`.

**By the rule set beforehand, nothing here may be used yet to say that a re-design of architect's is better.** The judge passed six of eight bars and had to pass all.

| bar | needed | result | |
|---|---|---|---|
| experts, 52 pairs | 70%, interval above 50% | 86.5% (77 to 95) | passed |
| maintainers, 137 commits, 58 libraries | 70%, interval above 50% | 89.7% by library (84 to 95) | passed |
| no taste for more or fewer files | 60% in both | split 95.1%, merge 71.7% | passed |
| **not from memory** | 60% of 20 or more cases it does not recognise | **12.5% of 4** | **failed** |
| planted defects, 24 | 80% | 100% | passed |
| **neutral edits, 25** | the original preferred in 25 to 75% | **100%** | **failed** |
| order | at most 25% go with the position | 2.9% | passed |
| complete | all | all | passed |

## Why the two failed (found by reading the answers afterwards: exploratory)

* **The neutral edits are not neutral.** They give classes, helpers and variables a suffix that means nothing (`JsonInputPart`, `readValueNow`), take comments out or turn the order of methods round. In nearly every answer the judge says that the design is the same and
  names exactly that as its reason. So this bar tested the control and not the judge. That is the fault of whoever wrote the protocol, and it does not turn the failure into a pass.
* **The judge nearly always says that it knows which version came later,** in 259 of 274 answers on maintainers' commits. Whether it remembers or infers it from the code cannot be told. In the 15 other answers it was right 5 times, and in the 12 of those about
  merged files 3 times. That is too little to conclude anything, and it points the wrong way: **without memory, the judge may just like more files.** The gap between split and merge points there too.
* The experts' part does not have this weakness: these are unlike classes, the judge never said it knew their ratings, and length is matched. It is about single classes only.

## The analyzers

Cases in which the measure differs between the two sides; each library counts once; the interval is corrected for six measures.

| measure | lower on the maintainers' side | interval | libraries | agrees with people |
|---|---:|---|---:|---|
| repeated tokens | 67.6% | 47 to 85 | 34 | not shown |
| decisions in the worst method | 67.5% | 43 to 90 | 20 | not shown |
| cognitive complexity of the worst method | 64.3% | 38 to 88 | 21 | not shown |
| PMD's findings | 54.6% | 40 to 69 | 56 | not shown |
| all findings | 54.3% | 39 to 68 | 56 | not shown |
| decisions in total | 45.0% | 32 to 58 | 52 | not shown |

**Correction, 1 January 2027, found while preparing [study 2c](../study2c/PROTOCOL.md):** "all findings" in this table is PMD and its copy-paste detector only. Checkstyle stops at the first file it cannot read and did so early in this run, so for nearly all
of the maintainers' cases its findings were not counted. The verdict does not change: measured again with Checkstyle going on, all findings are lower on the maintainers' side in 30% of the splits and 74% of the merges, a half on balance.

Three maintainers' and three planted cases have a file PMD cannot read and are left out. With 20 to 34 libraries the first three could well have been missed: "not shown" is not "shown to be useless". For the number of findings, 56 libraries give
no sign of agreement.

## What follows

* The judge's verdict on a re-design is no evidence, and it is not asked again about these cases.
* A change in any of the six measures is reported and is no evidence that a design got better. The owner's share (`DESIGN.md` §18.13) is a decision and stays.
* What is missing is known: libraries that the judge cannot remember, as many merges as splits, and a neutral control that is neutral. That takes new cases and a new protocol, with the same judge and the same question. **It is tried once.** If it
  fails there, this judge is given up; repeating until something passes would prove nothing.
