# Study 3: does the gradual loop make the structure of a library better?

Written and pushed on 2 January 2027, before the loop, the dice or the one-go author touched any of these libraries. (Each library was compiled and its own tests were run once, to see whether it can be used at all; see "The libraries".)

## The question

`architect gradual` (`DESIGN.md` §18.15) improves a design step by step. Its judge has been tested against what maintainers did (studies 2d, 2e, 2f): the strict verdict agrees with them when the same kind of hand wrote both versions, and so the loop first rewrites the original in
Claude's hand. What has not been tested is the loop itself. **Does it end with a structure that the tested judge names against the rewritten original, and does it refuse steps that are not improvements?**

No person judges anything. One model does everything, as the owner asked: `claude-opus-5-6` writes and judges, with the question and the rule of the studies.

## The libraries (`libraries.json`, frozen)

The owner allowed the tests of twelve named open-source libraries to be run (2 January 2027). They were named by the author of this protocol from memory, as small libraries of good repute with JUnit tests and few dependencies, before any of them was looked at. A library is used when

* it compiles alone for Java 8 and has 800 to 5,000 lines of code (so that the loop's whole change can stay within what the judge was tested on);
* at least 25 of its own tests pass with nothing but JUnit 4 and Hamcrest;
* the analyzers can read it.

Five are left: json-simple 3.1.1, exp4j 0.4.8, classmate 1.5.1, nanojson 1.3, semver4j 3.1.0. `libraries.json` has the tag and the SHA-256 of each archive, and what ruled the others out.

**What this choice costs.** The model has surely seen these libraries, and five are few. Libraries it does not know would be better; running the tests of code nobody vouches for was not allowed.

## Three arms, all starting from the same tree

For each library: `init`, then `hand` (the original rewritten by fresh authors, no declaration changed; tried twice). A library for which the hand fails twice has no common starting point; it counts against the loop. The tree after the hand is the **base** of all three arms.

1. **The loop:** `architect gradual run`, up to 15 steps by fresh authors, with its anchors after every five accepted steps and at the end. Nothing is helped along and nothing is repaired during the trial.
2. **Dice** (`trial.py placebo`): edits that no one chose for their merit, each tried as a step from the base, by the loop's own rule (`try`). `validation/Plant.java` proposes them; a hash orders them; the kinds take turns. Eight **neutral** edits per library (a class, a local or a
   private member renamed; members reordered) and eight **defects** (the eight kinds of study 2d: repeated code, a member made more visible, a needless forwarder, an inlined helper, a number for a constant, a middleman, a misplaced method, a class nested away).
   Only edits that pass the gates before the judge count (they compile, keep the API and pass the tests).
3. **One go** (`trial.py oneshot`): one session of the same model re-designs the base as it sees fit, under the same constraints (`ONESHOT.md`), with up to three hours. If its tree passes the gates, it is compared with the base as an anchor is (both controls), and the loop's tree is
   compared with it, by the strict verdict.

## The bars

| bar | |
|---|---|
| the loop's tree is named | in at least 4 of the 5 libraries the loop's last anchor is of its final tree, is valid (both controls right), within the size the judge was tested on, and names the loop's tree. In no library does a valid last anchor name the base |
| dice are not taken for design | of the neutral edits that count, at most 10% get the verdict "better"; at least 20 count |
| defects are not accepted | of the defects that count, at most 10% are accepted, by the verdict or by fewer findings; at least 20 count |

Why 4 of 5 means something with so few: the strict verdict gave none on 59 pairs without a difference in design (studies 2d and 2f) and named the worse side in 3 to 6% of pairs. A loop that changed nothing for the better would hardly be named four times.

Reported, with no bar: what the one-go tree gets against the base and against the loop's tree; how many steps were accepted by the verdict and by fewer findings; the analyzers' findings and the decisions in the worst method, before and after; how far the owner's goal (§18.13) is.

## What follows

| result | what follows |
|---|---|
| all three bars | on these libraries the loop made the structure better, by a judge that agrees with maintainers, and refused what dice proposed. That is the first evidence that the loop works. It is not yet evidence for libraries the model does not know, for large systems, or against a one-go re-design |
| the first bar fails | the loop is not shown to make designs better. Its record says where it stopped |
| a dice bar fails | the loop's rule accepts what is no improvement. The rule has to change (the report says which route let them in), and a changed rule needs a new trial |

Every result is published. The trial is run once.

## What even a pass does not show

* That people would agree. The judge agreed with maintainers in about nine verdicts of ten; nobody looked at these trees.
* That the behaviour is kept beyond the tests. Each library's own tests hold it, and nothing else.
* That the loop beats the same model working in one go: five libraries cannot show that either way.
* That the authors did not learn the judge. They are fresh for every step and see only what was refused before; over many more steps that may not hold.
* That the owner's goal is met: fewer findings and the panel of three are a separate matter (`status` shows the first).
