# Result: after a bold re-design, small steps mostly remove findings; the bar for "they add to the design" is not met

Run on 2 January 2027 by [`PROTOCOL.md`](PROTOCOL.md), pushed (`029312d`) before any step. Four libraries of study 3, each started from study 3's one-go tree.

**The bar is not met:** in no library is the tree after the small steps named against the one-go tree by a comparison that is both valid and within the size the judge was tested on (3 of 4 were needed). In none is the one-go tree named.

| library | the one-go tree as a step | further steps tried | accepted by the verdict | accepted by fewer findings | refused | final tree against the one-go tree | files that differ | findings: original, at the end (allowed) |
|---|---|---:|---:|---:|---:|---|---:|---|
| exp4j | accepted by the verdict | 6 | 0 | 6 | 0 | no verdict | 26 | 384, 55 (96) |
| semver4j | accepted by the verdict | 8 | 0 | 5 | 3 | no verdict | 11 | 444, 210 (111) |
| classmate | accepted by the verdict | 10 | 1 | 6 | 3 | named, both controls right, **but 31 files differ: does not count** | 31 | 1,290, 873 (323) |
| nanojson | accepted by the verdict | 7 | 2 | 4 | 1 | named, both controls right, **but 28 files differ: does not count** | 28 | 1,073, 353 (269) |

## What it shows (the first point by the protocol, the rest found by looking: exploratory)

* **The bold move passes the loop's own rule.** All four one-go trees were accepted as a step by the strict verdict, each within 25 files and 5,000 lines.
* **After it, authors find few design moves the judge accepts:** 3 of the 31 further steps. The rest that were accepted (21) removed findings.
* **The judge's answers fit that.** Where design steps were added (classmate 1, nanojson 2) it names the final tree, clearly in both orders. Where only findings were removed (exp4j, semver4j) it gives no verdict: it does not take clean-up for design. But steps that remove findings
  touch many files (a missing comment here, a `final` there), and so three of the four comparisons are over more files than the judge was tested on and cannot count.
* **The findings fall a long way** once the structure is set: exp4j ends at 55 where the original has 384, below the owner's quarter (96), though two rules still find more than in the original (4 findings). nanojson ends at 353 of 1,073, classmate at 873 of 1,290, semver4j at 210 of 444.

## What follows, by the protocol

* After a bold re-design, small design steps add nothing this judge can be shown to see. **The recipe is: the hand, a bold re-design, and steps that remove findings** (`architect gradual run --bold`). Small design steps stay possible; they are not what to expect improvement from.
* **Take the anchor that counts right after the bold move.** There the change is one coherent re-design within the tested size (10 to 24 files in study 3, all four named with both controls right). Later anchors still guard against drift, but once steps that remove findings have touched most files they are
  beyond the size the judge was tested on and are no evidence.

## What it cannot show

The libraries were used in study 3 and the model knows them; four are few; nothing here compares costs. Whether small design steps would add something that a judge tested on more than 25 files could see is open.
