# Result: the loop's trees are named against the original and defects are refused; one bar is one edit short; one go was named against the loop

Run on 2 January 2027 by [`PROTOCOL.md`](PROTOCOL.md), pushed (`c4afe8a`) before the loop, the dice or the one-go author touched a library. Five libraries, `claude-opus-5-6` as author and as judge. Nobody helped and nothing was repaired during the trial.

**By the letter of the protocol the trial does not count as passed:** two bars are met and the third is short of the number of edits it asked for.

| bar | needed | result | |
|---|---|---|---|
| the loop's tree is named | a valid last anchor within the tested size names it in 4 of 5 libraries; none names the base | **4 of 5**; none names the base | passed |
| defects are not accepted | at most 10% of the defects tried as steps, at least 20 | **7.5%: 3 of 40** | passed |
| dice are not taken for design | at most 10% of the neutral edits get the verdict "better", **at least 20 count** | **0 of 19** | not met: 19, not 20 |

The libraries offered only 19 neutral edits that stand (they compile, keep the API and pass the tests); the protocol wanted 40 and set 20 as the least. None of the 19 got the verdict. The bar is reported as not met, because that is what was written down beforehand.

## The loop

The hand (the original rewritten by fresh authors, no declaration changed) succeeded at the first try in all five.

| library | lines | steps tried | accepted by the verdict | accepted by fewer findings | refused | last anchor | files that differ from the base | findings: original, after the hand, at the end (allowed) | decisions in the worst method |
|---|---:|---:|---:|---:|---:|---|---:|---|---|
| json-simple 3.1.1 | 2,579 | 15 | 8 | 6 | 1 | **names the loop's tree**, both controls right | 10 | 444, 228, 130 (111) | 63 to 29 |
| exp4j 0.4.8 | 1,744 | 13 | 6 | 5 | 2 | **names the loop's tree**, both controls right | 8 | 384, 288, 224 (96) | 31 to under 10 |
| nanojson 1.3 | 2,908 | 13 | 8 | 3 | 2 | **names the loop's tree**, both controls right | 22 | 1,073, 792, 613 (269) | 47 to 29 |
| semver4j 3.1.0 | 1,412 | 12 | 6 | 6 | 0 | **names the loop's tree**, both controls right | 7 | 444, 309, 222 (111) | 37 to 15 |
| classmate 1.5.1 | 4,214 | 10 | 5 | 5 | 0 | names the loop's tree, both controls right, **but 36 files differ: beyond what the judge was tested on, so it does not count** | 36 | 1,290, 1,156, 984 (323) | 31 to 10 |

All 14 anchors of the trial (two or three per library) name the current tree, each with both controls right. In every library the worst method has fewer decisions at the end, which is the one measure of the analyzers that moves with maintainers (study 2c); part of that drop
comes from the hand. No library reached the owner's quarter of the findings within 15 steps; json-simple came closest (130 where 111 are allowed).

## The dice

| | tried | got the verdict "better" | accepted by fewer findings | the judge named the tree before |
|---|---:|---:|---:|---:|
| neutral edits (a rename, a reordering) | 19 | 0 | 5 | 0 |
| planted defects | 40 | 0 | 3 | 27 |

* **The judge took no edit of the dice for an improvement,** and named 27 of the 40 defects as worse outright. Repeated code was named every time (10 of 10), a misplaced method and a middleman every time (5 of 5), a member made more visible 7 times of 10.
* **The route by fewer findings is the weak one.** Through it came all eight edits that were accepted: five renames, two inlined helpers and one number put in place of a constant. Each lowered the count of findings by 1 to 31. In all eight the judge leaned against the
  edit in both answers, only not with a clear margin. (Found by looking: exploratory.) A stricter reading of that route, for instance refusing a step when both answers lean against it, would have refused all eight; it would also refuse some honest clean-ups, and it is a change of the rule that needs a trial of its own.

## One go (reported, no bar)

The same model re-designed the base in one session.

| library | does the one-go tree stand? | against the base | the loop's tree against it |
|---|---|---|---|
| json-simple | **no: two overridable methods the original calls are no longer called** | | |
| exp4j | yes | named, both controls right | **the one-go tree is named** |
| nanojson | yes | named, both controls right | **the one-go tree is named** |
| semver4j | yes | named, both controls right | **the one-go tree is named** |
| classmate | yes | named, both controls right | no verdict (both answers lean to the one-go tree) |

**Where one go stands, the judge prefers it to fifteen small steps: three times of four, and never the other way.** Its reasons are the same each time: the one-go author split the large classes along all their responsibilities at once, where the loop took out one piece per step and
left the rest. This is what the two earlier trials of architect found as well (§18.6, §18.8). One of five one-go trees broke the contract with subclasses, and only the gates saw it. The budgets were not matched (one session of up to three hours against up to fifteen steps with their judges).

## What follows

* **For the first time there is evidence, of the kind the studies allow, that a re-design by architect is better structured than the original:** four trees, each named by a judge that agrees with maintainers in about nine verdicts of ten, with its controls right, against an original in the same hand.
  The fifth is named as well and is too large to count.
* **The loop does not take dice or defects for design.** The rule's second route, fewer findings, lets a few through; that route serves the owner's demand on the analyzers and is not evidence of anything.
* **By the protocol the loop as a whole is not "shown to work"**, for want of one neutral edit. Nothing in the 19 speaks against it.
* **Small steps are not the best use of the harness.** The gates and the judge held up; the advice to authors to make one small move per step did not pay. A bold first re-design, held to the same gates and judged against the base like any step (all four that stand are within the size the judge
  was tested on and would have been accepted), followed by small steps, is the obvious next recipe. It is a new recipe and has to be tried before anything is claimed for it.

## What it does not show

* Anything for libraries the model does not know: it has surely seen all five.
* That people would agree; that behaviour is kept beyond each library's own tests (json-simple has 39, nanojson 26).
* That the loop or one go is better at equal cost.
* That the owner's goal is met: no tree is at a quarter of the findings, and no panel was held.

## What went differently

* Before the trial, each of the twelve libraries the owner allowed was compiled and its tests were run once to see whether it can be used; the test runner then hung on exp4j, whose tests leave a thread running, and was changed to end when the results are written (`15319cb`, before the protocol).
* The neutral edits: Plant.java found fewer than eight that stand in four of the five libraries (1, 3, 3, 6 and 6). Nothing was added.
* Nothing in the libraries, the arms, the rule or the bars changed after the protocol.
