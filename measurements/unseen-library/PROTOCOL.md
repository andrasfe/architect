# Does architect make a design better? A trial on a library it has not seen

Written and committed on 2026-12-28, before either version existed. What is below does not change afterwards; anything that
turns out differently is listed in the report as a deviation.

**Question.** architect's one accepted design (Commons CLI) was made while its rules were being adjusted on that same
library. On another library, does a design made with architect come out better than one made by the same model, for the same
goal and with the same budget, without it?

## Library

Apache Commons CSV 1.4: 11 source files, 3,885 lines, no dependencies, 240 tests. Chosen for size (close to Commons CLI), for being
deterministic and for having published tests, before anyone here looked at its design. architect was never run on it. The model has surely
seen Commons CSV in training, later versions included; that holds for both authors and for the reviewers.

## Two authors

Both are fresh Claude Code sessions (`claude-opus-5-6`) without project notes, memory, hooks or this conversation. Both start from the
same kit: sources, tests, a test script, the design rubric and the Checkstyle rules. Both get the same goal (`goal-common.md`), so the
one without architect also knows how it will be judged. They differ in one section:

* **with architect** (`goal-tool.md`): a checkout of commit 58a3e3b, frozen, with its documents and example runs;
* **without** (`goal-free.md`): "work in whatever way you think gives the best result".

Each may spend 60 US dollars of model use, counting every `claude` it starts, such as architect's own panels. `author.py` runs them. When one
stops, it is told in the same fixed words to go on or to review its work, until it says twice in a row that nothing is worth
changing, or the budget, 30 such messages or 12 hours are used up. A usage limit or a crash of the session is not an end: the same session is resumed.

**No help.** Nobody answers questions or gives hints. If architect itself crashes, the author has to cope; architect is not repaired during the trial.
What counts is what is in the author's `src/main/java` at the end. An architect run that does not finish counts with its last accepted
state, and "it did not finish" is reported as a result of its own.

## Measures

`judge.py` applies all of them to the original and both versions, with the analyzers and the reviewer prompt of the frozen commit.

1. **Behaviour.** The 240 tests; the published API and serialized form; and a held-out check: 400,000 seeded random uses of the published API
   (formats, parsing, printing), compared with the original by results and exception classes. Neither author knows of it. It is deterministic
   and caught 72 of 77 bugs planted in the original. Its source, `HeldOut.java`, is published with the results; SHA-256:
   `f7975eb7ae0ffc1199f6beda940b73ceea461548e82229b22c4f95d60377a362`.
   Exception messages are compared too and reported separately.
2. **Design, scored.** Six fresh reviewers for each of the three versions (`claude-fable-5-2`, rubric and tests shown). They are not told what
   they are looking at. Score: the mean of the six criteria. Also: how many accept (every criterion at least 4) and how many blocking findings.
3. **Design, side by side.** Eight fresh reviewers see both versions, half of them in each order, and name the one they would rather own.
4. **Analyzers.** Findings of PMD, CPD, SpotBugs and Checkstyle, and suppressions in the code. No exceptions are voted on.
5. **Cost.** Dollars and hours.

## What will be concluded

* **architect's design is better** if its mean score is higher by 0.5 or more *and* at least 7 of 8 side-by-side reviewers prefer it.
  **It is worse** if the same holds the other way round. **Otherwise no difference in design was shown.** (On identical code, two groups of
  reviewers have differed by half a point. With a coin toss, 7 of 8 one way happens 1 time in 28.)
* **Behaviour** is reported apart from design: every kind of difference from the original the held-out check finds, for each version. A version that breaks the
  API or a test has failed, however good its design.
* One library with one attempt each is a trial of the method. It can show that something is badly off; it cannot settle the question.

## Known weaknesses

* The person who asked for this trial owns architect, and the agent that wrote this protocol also worked on architect.
* The rubric and analyzers are the ones architect itself uses. The author without architect gets them as text, not as a gate.
* Authors and reviewers are models of one family and may share tastes. No human judges.
* After the authors finish, their logs are searched for reads outside their directories and for uses of later versions of the library. Any found are reported.

## Changes after the start

* 2026-12-28, minutes after both authors started and before either had delivered anything: `judge.py` checks the serialized form as promised
  above, by its fields and by reading objects saved by the other version (`Fields.java`). The first commit compared only the version number.
