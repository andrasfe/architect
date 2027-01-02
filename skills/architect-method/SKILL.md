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
| what good design means, what a rule demands by default, how much better than the original a re-design must be (`analyzer_share`), any change of the ground rules | the owner |
| a rule demands more, or less, than the default | a study registered before its data |
| does the API, the behaviour or a test force this finding | three voters, never the author |
| is a rule over the original's count; is everything due fixed or excepted; is at most the owner's share of the original's findings left | architect, by arithmetic |

You may propose anything. You decide none of the first two rows, and you never present one of them as done.

The owner has decided three times so far (`DESIGN.md` §18.12, §18.13): not every finding has to be met, and a re-design has to be much better
than the original. Hence the fifth edition: no rule finds more than in the original, and at most a quarter of the original's findings
is left. These are the owner's decisions, not findings; the quarter is the number proposed for "much better", the owner's to confirm
or change. Do not cite them as evidence that fewer findings mean a better design.
The third decision (`DESIGN.md` §18.14, sixth edition): a design is chosen among several plans before any code, and what a later change costs is
to be measured (tried twice; neither try saw its control, and the measure is dropped). Reviewers from another family of models were declined: do not send code to another provider.

## Ground rules

1. **First the hypothesis, then the data.** Before you collect anything, push a protocol: the claim, the sample, a control that must
   show an effect and one that must not, the analysis, the cut-off, and what follows from each outcome. `validation/study1/PROTOCOL.md`
   is the pattern. Once data exists, change none of it.
2. **New data.** Never confirm a check on the code it was made from, and never on a library a run was blocked on. A library you have
   looked at is used up; `DESIGN.md` §18.11 lists them.
3. **Agents' behaviour is no evidence.** How often an agent fixes a finding, excuses it or grants an excuse says nothing about the rule:
   one model writes, reviews and votes. Evidence is what people did or judged who neither wrote the code nor saw the finding, or an
   outcome you can measure, such as defects or changes in the history of real projects. What a later change costs an agent is no such outcome on a library it can read as a whole: heavy copying did not show (`measurements/change-cost-2`). Agents' opinions may only suggest what to test. One exception has been earned, narrowly defined: the **strict verdict** of one Claude judge (`claude-opus-5-6`, the question in `architect/suite/judge.md`; the same side named in both orders, the margin clear or large both times) agreed with maintainers in 88 of 93 verdicts on
   libraries it did not know, and gave none on 40 neutral pairs (`validation/study2d`). A single answer of that judge, a majority of answers, another question or another model is no evidence (`validation/study2b`); and **a verdict across two hands is no evidence**: with Claude's hand on the worse side only, the verdict went to it in 7 of 40 commits and was right in only 12 of 19 (`validation/study2e`). With Claude's hand on both sides it agreed with maintainers again (39 of 44 verdicts, none on 19 null pairs, `validation/study2f`). So a verdict on Claude's code counts only against code that `claude-opus-5-6` also wrote: `architect gradual` rewrites the original first, structure proven unchanged (`DESIGN.md` §18.15). No further test of a Claude judge is planned; do not propose one without the owner. The loop itself was tried once (`validation/study3`): two of three bars met, the third one edit short, and one go preferred to small steps; nothing there may be cited as "the loop works". Neither is a lower number of findings: on 651 libraries it says nothing about which version maintainers chose (`validation/study2c`). Of the analyzers' measures only the complexity of the worst method moves with them (62% where it differs): weak evidence over many re-designs, none for one.
4. **Count libraries.** Many findings or votes about one library are one observation. Take the sample size from a power calculation
   and state what the study will probably miss.
5. **Never change a rule's weight by hand.** A check gets more or less power only in a new edition of the rules (`target.RULES`)
   that names what it rests on: the owner's decision for what every rule demands by default, a study for a single rule. Never in
   a commit that changes how an open or recorded run ends. Runs keep their edition. The owner's number (`baseline.SHARE`, a run's
   `analyzer_share`) changes only on the owner's word: if a system cannot reach the share, report what is left and what forces it, and ask.
6. **A check earns its place** (`DESIGN.md` §18.11): off, shown, due. Shown takes the same result every time, 80% of the planted
   defects it claims and at most 5% of the neutral edits (`validation/validate.py`). Nothing refuses a step for a design count.
7. **Publish every result,** also the ones against your own work, and apply the consequence the protocol named. Do not look for a
   better test on the same data.
8. **Say what each claim rests on:** confirmatory, exploratory (found by looking), or judgment. A number counted afterwards is exploratory.
9. **Reviewers are not people.** They are one model. Do not let their agreement stand for independent opinions, never show them
   counts or feedback, and do not let them judge a new kind of reason before a check with planted reasons shows they refuse false ones.
10. **One decision at a time for the owner:** the numbers, the file they are in, your advice, and the strongest case against it.
    A trial on the owner's subscription needs no question (their word, 29 December 2026); say afterwards
    what it used. Never use an API key or paid overage.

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
