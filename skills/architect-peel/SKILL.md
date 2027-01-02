---
name: architect-peel
description: Drive architect's layer-by-layer re-design of a Java source tree, where architect decides the flow and you only spawn the agents it names. Use when asked to peel a system, to re-design it top-down with readers, a designer and three reviewers, or to run a re-design without architect starting any model itself.
---

# Peeling a system layer by layer

`architect peel` holds the state and decides every step (`DESIGN.md` §18.17). You are the driver: you spawn the agents it names and
pass nothing else on. This file works for any coding agent that can start sub-agents.

## The loop

```sh
python3 -m architect peel DIR init --src SRC --tests TESTS [--lib JAR]... --test-lib JUNIT.jar [--depth N]
python3 -m architect peel DIR next --json
python3 -m architect peel DIR submit --model NAME --json     # NAME: the model your agents ran on, as you know it
python3 -m architect peel DIR out NEW-DIRECTORY
```

1. `next` answers with a step (`probe`, `hand`, then per layer `understand`, `design`, `review`, and `verdict` at the end) and a list `spawn`. Exit 10 means: spawn. Exit 0 with `done`: finished. Exit 12: stopped; report why.
2. For every entry of `spawn`, start **one fresh agent** and give it **exactly** the text under `say`. Start the agents of one step together. Wait for all of them.
   A review names four agents: three reviewers and a control, whose step only plants a known defect. The control does not vote; if it accepts, the round does not count.
3. `submit`. It reads the answers, marks or checks them, and decides. Exit 20: an answer is missing or does not carry its brief's token; spawn that agent again.
4. `next` again.

`status` shows where the run is, what was understood, what was withdrawn, and the findings against the owner's goal.

## Rules

* Never write or change a brief, an answer, a statement or anything else under `DIR`. You may read the record (`DIR/peel/log.jsonl`) to report.
* Say nothing to an agent beyond its line: no hint, no summary of earlier rounds, no opinion. A reviewer that you told something is your vote, not a review.
* After a review, `submit` and the log name the planted defect; that is for the record. Before it, do not look for which reviewer is the control, and do not read the exam's answers in `DIR/peel.json`.
* Do not re-run a review to get another result. A tree gets one review; a new one needs a new design.
* The majority of the reviewers decides the flow. It is no evidence that the design is better: do not report it as such (`skills/architect-method/SKILL.md`).
  Evidence is the `verdict` step, and only if nothing keeps it from counting: report it with every reservation `next` or `status` prints, and never as proven for a model other than the one the studies asked (`claude-opus-5-6`).
* Any model will do. Use one model for the whole run, so that both sides of the last comparison are in one hand, and name it in every `submit`. If your tool only takes a family name, find out which version answered.

## What the numbers mean

* **probe:** a program that pins down what the library does, also where no test looks. Every later tree has to print the same. `strength` says how many of 12 seeded faults the suite, the probe, or neither sees.
* **mark, faults, naming nothing:** the reader was shown `faults` one-token faults and named the test classes that fail with each. `mark` is how well that fits what really fails (1 is all), `naming nothing` what an empty answer would get.
  Without a fault to seed there is no mark, and the statement alone is asked.
* **A design is held to this** before anyone reviews it: it compiles alone, every public and protected member stays, the hooks the original calls are still called, every test that passed on the original passes, the probe prints the same, closed
  files are untouched, the designer says the behaviour is the same, and it is not a design that was withdrawn. `problems: []` means all of that held.
* A test that already fails on the original is not held against anyone (`init` prints how many pass).

## What comes back to the designer

`FEEDBACK.md` in the designer's workspace: one item per class, with what the reviewers objected to there, how many of them, and what the analyzers
find there now and found in the original. `TRIED.md`: designs that were withdrawn. `CLOSED.txt`: files that must stay byte for byte, because their layer is not opened yet.

## When it ends

`done`: every opened layer was designed, or left as it was (three designs not accepted, or readers who failed the exam twice). Report per layer what happened,
the verdict with its reservations, the directory `out` wrote, and that the owner's share of the analyzers' findings is a clean-up still to do if `status` shows more than the goal.
