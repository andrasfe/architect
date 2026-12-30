---
name: architect
description: Re-design a legacy Java system with architect so that checks show its behaviour stays the same and the new design is good and much better than the original, meaning no code quality analyzer finds more than in the original, at most a quarter of the original's findings is left, and a panel of three reviewers accepts it. Use when asked to re-architect, restructure or modernise Java code with this repository, to start or continue an architect run, or to judge a finished run's design.
---

# Re-designing a Java system with architect

You make the design decisions and write the code. The `architect` command line holds the state, says
which step is legal next, and accepts or rejects your work through gates you cannot argue with. This
file works for any coding agent that can run commands and edit files.

**What counts as success.** Both of these, not one:

1. **Same behaviour**: every root check, the original's own tests and the recorded calls agree with the
   original.
2. **Good design, much better than the original**: no rule of PMD, its copy-paste detector, SpotBugs or Checkstyle finds
   more than it finds in the original, at most a quarter of the original's findings is left, and at least two of three
   independent reviewers accept the design with no blocking problem left open.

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
2. **Choose the design, before the first split.** Start from real problems:
   * rules or knowledge written in more than one place;
   * classes with several reasons to change;
   * state that leaks between calls;
   * long methods with nested branches.

   Run `architect plans` to put likely later changes on file. Write three to five plans that really differ (AGENTS.md, "plans"), and
   let `architect plans A.json B.json C.json` choose: three fresh judges order them, and a majority decides. Never write a weak plan
   to help another win, never judge them yourself, and never merge two. Then write the target for the chosen plan (AGENTS.md,
   "target"): the modules and who may use whom, the classes you will not touch (`keep_old`), and budgets.
3. **Split and implement** what `next` offers. `architect candidates <node>` computes what belongs together.
   Prefer a leaf that edits the original classes in place when an extraction would only add a layer.
4. **Improve** while `next` says `improve`: one round toward one unmet goal.
5. **Review** when `next` says `review`: `architect review`. See below.
6. **Deliver** when `next` says `done`: `architect assemble OUT`, `check-tree OUT`, `tests OUT`, `report OUT`.
   Take every number you state from `OUT/REPORT.md`.

## Ground rules for what the analyzers and the reviewers say

You decide the design. You do not decide the standard: the owner does, and architect holds you to it (DESIGN.md §18.12, §18.13).

1. **Behaviour first.** Never change the behaviour, the published API or the saved form to satisfy an analyzer or a reviewer.
   If the original has a defect, report it; do not repair it.
2. **The original is the measure.** `architect audit` names every rule that finds more than in the original. That much is due:
   fix it, or ask for an exception whose reason names the published member, the behaviour or the test that rules a fix out.
3. **Much better than the original.** Of the findings the original has, at most a quarter may be left (goal `analyzer_share`;
   `architect audit` names the rules with the most left). Fix the others in the code. Which ones go is your design decision, so
   start where the design gains: a split in arbitrary halves or branches hidden in a table pass a tool and fail the panel. No
   exception lowers this count, and what is left within the quarter asks for nothing. The share is the owner's number: your
   target may state a smaller `analyzer_share`, never a larger one. If the system cannot reach it, stop and report what is left,
   rule by rule, and what forces it. Only the owner states another share (`run.json`).
4. **Never silence a tool.** No `@SuppressWarnings`, `NOPMD` or the like: each counts as a finding. No rename, wrapper, forwarder
   or nested class that only gets under a count.
5. **When they disagree,** behaviour, API and tests come first, then the reviewers, then an analyzer's rule. Keep the design you
   can defend, and say in your report where they disagreed.
6. **Never judge your own reason.** Three voters do. "The tool is wrong", "it is much work" and "the design is better this way"
   are refused; a refused reason means fix it.
7. **Report what you left.** Per rule: how many findings the original has, how many you fixed, how many were excepted, how many are left.
   Say of each claim about the design whether a check showed it or you judge it so.
8. **Bring the owner one decision at a time,** with the numbers, the file they are in, and the best case against your advice.

## Writing code that passes both design checks

`architect check` prints what your draft changes for the analyzers since the step before, and a few design pointers (DESIGN.md §18.10).
Read it each time. A new finding does not refuse a step in a new run, but the run ends only when no rule finds more than in the original
and at most a quarter of the original's findings is left.
A pointer is a question about the design, not an error: if the code is right as it is, leave it. Write new code clean:

* `final` parameters, never reassigned; private fields; no magic numbers; complete Javadoc.
* Short methods with one job; no deeply nested branches; no exceptions as control flow.
* Keep what the original guarantees: `final` fields, immutability, checks in one constructor. Reviewers put these above
  a smaller count, and small methods without a decision cost nothing in a new run (DESIGN.md §18.7).
* No parameter that only repeats a field, and no `Supplier` or wrapper that serves a single caller.
* Names that say everything the method does. One that also handles errors is not a "find".

Split a class with several jobs into classes of their own, at top level: under `design_check` the size limits allow for
that (DESIGN.md §18.5). Nesting them in one class to keep a count down is what a panel rejects.


## The review

`architect review` starts three reviewers that see only the code, then three more that vote on every blocking
finding and every exception. You never review, score or vote yourself, and comments never address reviewers.

* **A rule that is over, and a fix is ruled out.** `architect review --list exceptions.json` writes the findings that may be the
  new ones. Fix all you can. For the rest, state which published member, observable behaviour or test of the original's suite
  rules a fix out, delete the keys you give no reason for, then run `architect review --exceptions exceptions.json`. Voters check
  each reason against the original and its tests. A finding within the original's count gets no exception: it needs none.
* **Rejected.** `next` lists what is open. Start a round with `architect reopen <leaf> --goal design_panel`, or
  `architect revisit <node> --goal design_panel --why ...` if the split itself is the problem. The same code is
  never reviewed twice.

## When to stop and tell the person

* Exit 11: a person must sign off. Never sign for them.
* Exit 12 (`budget`, `plateau`): report what the run reached and which goals are unmet, in plain words.
* Exit 1: an error. Report it; do not work around it.

Say what is not proven, too: checks cover the inputs that were tried, a panel gives a judgment, and performance is
not checked.
