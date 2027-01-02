# Study 3b: after a bold re-design, do small steps add anything?

Written and pushed on 2 January 2027, before the one-go trees were tried as steps and before any step was made on top of them.

## Why

[Study 3](../study3/REPORT.md) found that the judge prefers the same model's one-go re-design to the loop's fifteen small steps (3 of 4 libraries, never the other way), and that the gates caught the one one-go tree that broke a contract. So the harness held and the small steps did not pay.
The obvious recipe is to let the loop begin with a bold re-design, held to the gates and judged like any step, and to go on with small steps from there. `architect gradual run --bold` does that. **Is the second half worth anything: does the judge name the tree after the small steps against the bold tree it started from?**

## What is done

The four libraries of study 3 whose one-go tree stands (exp4j, classmate, nanojson, semver4j), and those very trees, so that no new author's luck comes in. For each, from study 3's rewritten original:

1. the one-go tree is tried as a step (`try`). The loop's rule decides; nothing is forced;
2. if it is accepted, `architect gradual run` makes up to 10 further steps, by fresh authors, with its anchors;
3. the final tree is compared with the one-go tree by the strict verdict, with a neutral and a planted control in the same batch.

## The bar

**Small steps add to a bold start** if in at least 3 of the 4 libraries that comparison is valid, within the size the judge was tested on, and names the final tree, and in none a valid comparison names the one-go tree.

Reported besides: whether the one-go tree is accepted as a step (study 3's anchors say it should be); how many of the further steps were accepted by the verdict and by fewer findings; findings and the worst method.

## What follows

| result | what follows |
|---|---|
| the bar is met | the recipe in the skill becomes: the hand, a bold re-design, then small steps (`run --bold`). It rests on four libraries that study 3 had already used, so it is a recommendation, not a finding about the loop in general |
| it is not met | after a bold re-design, small design steps add nothing this judge can see. The recipe becomes: the hand, a bold re-design, and steps that remove findings; small design steps stay possible and are not recommended |
| a one-go tree is refused as a step | reported with the reason; that library is left out of the bar and counts against it |

## What it cannot show

These libraries were used in study 3 and the model knows them. Four are few. Final and one-go tree share most of their lines, which is the easier case for the judge than study 2f's; a difference of a few small steps may be real and still get no verdict. Run once.
