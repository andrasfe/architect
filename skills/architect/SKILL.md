---
name: architect
description: Re-design a legacy Java system with architect so that checks show its behaviour stays the same and the new design is good, meaning every code quality analyzer passes and a panel of three reviewers accepts it. Use when asked to re-architect, restructure or modernise Java code with this repository, to start or continue an architect run, or to judge a finished run's design.
---

# Re-designing a Java system with architect

You make the design decisions and write the code. The `architect` command line holds the state, says
which step is legal next, and accepts or rejects your work through gates you cannot argue with. This
file works for any coding agent that can run commands and edit files.

**What counts as success.** Both of these, not one:

1. **Same behaviour**: every root check, the original's own tests and the recorded calls agree with the
   original.
2. **Good design**: PMD, its copy-paste detector, SpotBugs and Checkstyle find nothing, and at least two
   of three independent reviewers accept the design with no blocking problem left open.

Before you start, read `CLAUDE.md` (the rules and exit codes) and keep `AGENTS.md` open (the exact
files each step needs). `DESIGN.md` explains why; §17 and §18 cover targets and good design.

You need Python 3.11+ and a JDK. `git` and network access are needed for the pinned downloads. The design
panel needs the `claude` command, or `ARCHITECT_REVIEWER` set to another reviewer program.

## The loop

```sh
python3 -m architect --run <run-dir> next --json      # the one legal next step
python3 -m architect --run <run-dir> run --json       # do every step that needs no judgment
python3 -m architect --run <run-dir> check <node>     # try your work against the gates, changing nothing
python3 -m architect --run <run-dir> submit <node> propose|implement --json
```

Write only under `nodes/<id>/work/`. When a gate rejects your work, read its reasons, fix the work and submit
again. Never edit state, a frozen file, a check or a review.

## The steps of a run

1. **Pin the behaviour.** Describe the system's published API and what it must do, then `run` harvests it on
   the original. `architect adequacy` shows changes to the original that your checks would miss: add
   cases for them.
2. **Decide the design, before the first split.** Write the target (AGENTS.md, "target"): the modules and who may
   use whom, the classes you will not touch (`keep_old`), and budgets. Start from real problems:
   * rules or knowledge written in more than one place;
   * classes with several reasons to change;
   * state that leaks between calls;
   * long methods with nested branches.

   For each, note where the fix belongs. Compare at least two designs on paper and keep the one in which the
   likely next changes touch the fewest places.
3. **Split and implement** what `next` offers. `architect candidates <node>` computes what belongs together.
   Prefer a leaf that edits the original classes in place when an extraction would only add a layer.
4. **Improve** while `next` says `improve`: one round toward one unmet goal.
5. **Review** when `next` says `review`: `architect review`. See below.
6. **Deliver** when `next` says `done`: `architect assemble OUT`, `check-tree OUT`, `tests OUT`, `report OUT`.
   Take every number you state from `OUT/REPORT.md`.

## Writing code that passes both design checks

`architect check` prints what your draft changes for the analyzers since the step before, and a few design pointers (DESIGN.md §18.10).
Read it each time. A new finding does not refuse a step in a new run, but the run ends only when each is fixed or excepted. A pointer is a
question about the design, not an error: if the code is right as it is, leave it. Write new code clean:

* `final` parameters, never reassigned; private fields; no magic numbers; complete Javadoc.
* Short methods with one job; no deeply nested branches; no exceptions as control flow.
* Keep what the original guarantees: `final` fields, immutability, checks in one constructor. Reviewers put these above
  a smaller count, and small methods without a decision cost nothing in a new run (DESIGN.md §18.7).
* No parameter that only repeats a field, and no `Supplier` or wrapper that serves a single caller.
* Names that say everything the method does. One that also handles errors is not a "find".

Split a class with several jobs into classes of their own, at top level: under `design_check` the size limits allow for
that (DESIGN.md §18.5). Nesting them in one class to keep a count down is what a panel rejects.

Improve the design, not the number. Splitting a method in arbitrary halves or hiding branches in a table may
pass a tool, but the panel reads the code.

## The review

`architect review` starts three reviewers that see only the code, then three more that vote on every blocking
finding and every exception. You never review, score or vote yourself, and comments never address reviewers.

* **A finding you cannot fix.** `architect review --list exceptions.json` writes what is left. Fix all you can. For the
  rest, state which published member, observable behaviour or test of the original's suite rules a fix out, then run
  `architect review --exceptions exceptions.json`. Voters check each reason against the original and its tests.
* **Rejected.** `next` lists what is open. Start a round with `architect reopen <leaf> --goal design_panel`, or
  `architect revisit <node> --goal design_panel --why ...` if the split itself is the problem. The same code is
  never reviewed twice.

## When to stop and tell the person

* Exit 11: a person must sign off. Never sign for them.
* Exit 12 (`budget`, `plateau`): report what the run reached and which goals are unmet, in plain words.
* Exit 1: an error. Report it; do not work around it.

Say what is not proven, too: checks cover the inputs that were tried, a panel gives a judgment, and performance is
not checked.
