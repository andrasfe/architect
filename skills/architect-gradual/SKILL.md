---
name: architect-gradual
description: Improve the design of an existing Java code base step by step with `architect gradual`, so that every step keeps the behaviour and the published API and is accepted or refused by checks and a judge, and the result is compared with the original under controls. Use when asked to improve, clean up, refactor or modernise the design of working Java code gradually or incrementally, when a full re-design is too heavy or too risky, or when asked what can and cannot be claimed about a design that was improved this way.
---

# Improving a design step by step with `architect gradual`

You make one small design move at a time. The command line decides whether it stays. This file works for any coding agent that can run commands and edit files.
For a full re-design under frozen root statements use [`../architect/SKILL.md`](../architect/SKILL.md); for changing what architect itself checks, [`../architect-method/SKILL.md`](../architect-method/SKILL.md).

## What you need

* The sources of one module, and its own tests (JUnit 3 or 4), which pass.
* The jars the sources need (`--lib`) and the jars the tests need, JUnit among them (`--test-lib`).
* Java 17 or later on the path, and Claude Code (`claude`) for the judge. Never an API key the owner did not ask for.

People's own demands (a fixed API, standards, requirements) are not traded against design. The published API is held by a gate. Anything else of that kind you must keep yourself in every step until it has a gate of its own; say so when you report.

## The loop

```sh
python3 -m architect gradual DIR init --src SRC --tests TESTS --test-lib junit.jar --test-lib hamcrest.jar
python3 -m architect gradual DIR hand                 # first: the original rewritten in the author's hand, no declaration changed
python3 -m architect gradual DIR weak                 # pointers: where the analyzers find most, what was refused lately
#   copy DIR/current to a scratch directory, make ONE move there
python3 -m architect gradual DIR try --src SCRATCH --what "one sentence: what the move is"
python3 -m architect gradual DIR status               # where the tree stands against the owner's goal
python3 -m architect gradual DIR anchor               # the tree against the original, with two controls
```

Or let it drive itself, with a fresh author for every step: `python3 -m architect gradual DIR run --bold --steps 20` (after `hand`).

**The recipe that the trials support** (`validation/study3`, `validation/study3b`): `hand`; then one bold re-design, which `--bold` asks of the first design author (a large class split along all its responsibilities at once, within 25 files and 5,000 lines); `anchor` right after it is accepted, which is the anchor that counts; then steps that remove findings, until the owner's share is reached or nothing is left to try. Small design steps after the bold move are possible and were rarely accepted.

**Why `hand` comes first.** The judge prefers code in Claude's own hand, even on a worse structure (`validation/study2e`); when Claude wrote both versions it agrees with maintainers again (`validation/study2f`). `hand` lets fresh authors rewrite the original without changing a single declaration
(a program checks it) and makes that the tree everything is compared with. Skip it and the loop still works, but its anchor proves nothing. If you make steps yourself, you must be the model that was tested (`claude-opus-5-6`), or the hands differ again: otherwise use `run`.

| exit | meaning | what you do |
|---|---|---|
| 0 | the step was accepted (`try`), or the anchor held | go on |
| 20 | the step was refused and the tree is as it was; or the anchor named the original and the tree went back | read the reasons, make another step. Do not repeat a refused one |
| 1 | an error, or an anchor whose controls came out wrong (it says nothing) | report it; do not work around it |

## What a good step is

* **One move.** Take a responsibility out of a class that has two, give a repeated rule one home, hide state, merge classes that only pass calls on, break a long method along its steps. Not a tidy-up of everything you pass.
* **Small.** At most 25 files and 5,000 lines on a side differ, or it is refused unread. Make a large move in parts, each of which stands.
* **Behaviour and API as they are.** Run the tests before `try`; it will run them anyway.
* A step that brings findings (new members without comments, say) is not refused for that, but they are due: remove them in the next step. `status` lists them.
* A step that only removes findings is accepted when the analyzers find less and the judge does not prefer the tree before it. Fix the cause. Never silence a finding, never bend code to please a rule.

## Rules

* Write only in your scratch copy. Everything under `DIR` is state: `gradual.json`, `original/`, `current/`, `trees/`, `steps.jsonl`. `architect gradual DIR check` fails when the record was touched.
* **Never judge your own step, and never speak to the judge.** No comment in the code that argues for the move; the judge is told that text in the code is material. `--what` is for the record and the judge never sees it.
* Do not change the judge's model, the author's model, the question or the rule to get a step through. They are the ones that were tested (`validation/study2d`, `validation/study2f`); anything else is untested.
* Do not aim at the judge's taste. If three steps in a row are refused, stop and report what the tree reached.

## What you may claim afterwards

* "Accepted" means: the tests and the API hold, and the strict verdict named the step, or findings fell and it did not name the tree before. It does not mean people would call the step an improvement.
* **A valid anchor that names the current tree is evidence that the structure is better than the original's only if `hand` was done first** (`same_hand` in `status` and in the anchor) and the authors were the tested model. Then say it like this: "the calibrated judge names the new structure, in both orders and sure both times; both controls came out right; in the studies such a verdict agreed with maintainers in about nine cases of ten." Without `hand`, report the anchor as the judge's opinion and do not write "shown to be better".
* It is evidence about this one tree. In the one trial so far (`validation/study3`, five libraries the model knows) the loop's tree was named in four, defects were refused, and the protocol's third bar was one neutral edit short; do not write that the loop is "shown to work".
* **Small steps were not the best use of the harness there:** the same model re-designing in one go was preferred to fifteen small steps in 3 of 4 libraries, and one of five one-go trees broke the contract with subclasses, which only the gates saw. Hence the bold first move. In `validation/study3b` all four bold trees passed the loop's rule; small steps after them mostly removed findings, and were not shown to add to the design.
* **An anchor over more than 25 files or 5,000 lines is no evidence** (`as_tested` is false): steps that remove findings touch many files. Cite the anchor taken right after the bold move.
* The owner's goal is separate: no rule over the original, at most a quarter of its findings left, and a panel of three. `status` shows the first two. Fewer findings are not evidence of a better design (`validation/study2c`).
* Say what was not shown: behaviour beyond the tests; anything a control did not cover.
