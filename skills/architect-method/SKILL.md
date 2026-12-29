---
name: architect-method
description: Change what architect checks, enforces or claims about design quality without fooling yourself. Use when asked to add, remove, loosen, tighten or re-sort an analyzer rule, a design check, a threshold or a gate of this repository, to judge whether a design measure works, to plan or run a trial or study of architect, or to report evidence about design quality to the owner.
---

# Changing what architect holds a design to

`skills/architect/SKILL.md` is for the agent that re-designs a system. This file is for the agent that changes architect itself:
its checks, thresholds and claims. It works for any coding agent. The reasons are in `DESIGN.md` §18.11 and §18.12; the evidence
on record is in `validation/REPORT.md`.

## Who decides what

| decision | who |
|---|---|
| what good design means, what a rule demands by default, any change of the ground rules | the owner |
| a rule demands more, or less, than the default | a study registered before its data |
| does the API, the behaviour or a test force this finding | three voters, never the author |
| is a rule over the original's count; is everything due fixed or excepted | architect, by arithmetic |

You may propose anything. You decide none of the first two rows, and you never present one of them as done.

## Ground rules

1. **First the hypothesis, then the data.** Before you collect anything, push a protocol: the claim, the sample, a control that must
   show an effect and one that must not, the analysis, the cut-off, and what follows from each outcome. `validation/study1/PROTOCOL.md`
   is the pattern. Once data exists, change none of it.
2. **New data.** Never confirm a check on the code it was made from, and never on a library a run was blocked on. A library you have
   looked at is used up; `DESIGN.md` §18.11 lists them.
3. **Agents' behaviour is no evidence.** How often an agent fixes a finding, excuses it or grants an excuse says nothing about the rule:
   one model writes, reviews and votes. Evidence is what people did or judged who neither wrote the code nor saw the finding, or an
   outcome you can measure. Agents' opinions may only suggest what to test.
4. **Count libraries.** Many findings or votes about one library are one observation. Take the sample size from a power calculation
   and state what the study will probably miss.
5. **Never change a rule's weight by hand.** A check gets more or less power only in a new edition of the rules (`target.RULES`)
   that names the study behind it, and never in a commit that changes how an open or recorded run ends. Runs keep their edition.
6. **A check earns its place** (`DESIGN.md` §18.11): off, shown, due. Shown takes the same result every time, 80% of the planted
   defects it claims and at most 5% of the neutral edits (`validation/validate.py`). Nothing refuses a step for a design count.
7. **Publish every result,** also the ones against your own work, and apply the consequence the protocol named. Do not look for a
   better test on the same data.
8. **Say what each claim rests on:** confirmatory, exploratory (found by looking), or judgment. A number counted afterwards is exploratory.
9. **Reviewers are not people.** They are one model. Do not let their agreement stand for independent opinions, never show them
   counts or feedback, and do not let them judge a new kind of reason before a check with planted reasons shows they refuse false ones.
10. **One decision at a time for the owner:** the numbers, the file they are in, your advice, and the strongest case against it.
    If a trial uses the owner's usage limit, ask first.

## Is it a re-sorting on evidence, or a weakened check?

All four must hold, and a third party can check each in git:

1. The protocol was pushed before the data.
2. The data excludes every library on which a run was blocked by the check.
3. CI recomputes the result from the data, and the new rule follows from the protocol's own table.
4. The commit changes the outcome of no run on record: `python3 -m architect --run <dir> status --check --full` passes for each.

If one fails, it is weakening a check to get a pass, which `CLAUDE.md` forbids.

## Before you push

* `python3 -m unittest discover -s tests`, and the replay of every run in `runs/`.
* For every tree in `refactored/` with a target: `python3 -m architect --run runs/<name> report refactored/<name> --target
  refactored/<name>/architect-target.json --check`. A report on file must not change because the code did.
* `python3 validation/validate.py --all`: every check that is shown still sees what it claims.
* `python3 validation/study1/study.py analyse` changes no file.
* The documents say what was not shown, next to what was.
