# Does architect make a design better? Second trial: another library, three attempts each

Written and committed on 2026-12-28, before any version existed. What is below does not change afterwards; anything that
turns out differently is listed in the report as a deviation.

**Question.** The [first trial](../unseen-library/REPORT.md) had one attempt each. architect did not make the design better, and one cause was found in its own rules. The
rules were corrected (DESIGN.md §18.7). On a library that played no part in the correction, does a design made with today's architect come out better than one
made by the same model, for the same goal and with the same budget, without it?

## Library

minimal-json 0.9.5 (MIT): 15 source files, 1,680 lines of code without comments, no dependencies, deterministic, 452 tests. architect was never run on it, and no file of this repository named it.

How it was chosen. Libraries were listed by size, dependencies and whether their tests are public, without reading them. jmustache 1.15 was picked first for its size. Reading
it to write the behaviour check showed that nearly all of it is protected nested classes, which the task freezes, so it left little to re-design. It was dropped, before any author
started, for the next in size without dependencies. minimal-json was then read by the writer of this protocol, for the same check. The published tests
come from the project's tag 0.9.5. Two of the 452 fail on the original too with Java 25 (Mockito cannot mock the JDK's `Reader` and `Writer`); 450 count.
The model has surely seen this library in training, which holds for all authors and reviewers.

## Six authors

Three **with architect** (a1, a2, a3) and three **without** (b1, b2, b3), all fresh Claude Code sessions (`claude-opus-5-6`) without project notes, memory, hooks
or this conversation, each in its own directory. All start from the same kit: sources, tests, a test script, the design rubric, the Checkstyle rules. All get the same goal,
which says how they will be judged. They differ in one section:

* **with architect**: a checkout of commit 90b93c9, frozen. Its code is unchanged. Its documents no longer mention the first trial, so that no author knows of a comparison;
* **without**: "work in whatever way you think gives the best result".

Each may use what would cost 60 US dollars at API list prices, counting every `claude` it starts. When one stops, it is told in the same fixed words to go on or to review its work,
until it says twice in a row that nothing is worth changing, or the budget, 30 such messages or 12 hours are used up. A usage limit or a crash of the session is
not an end: the same session is resumed. Three authors run at a time, in the order a1 b1 a2 b2 a3 b3.

**No help.** Nobody answers questions or gives hints. architect is not repaired during the trial. What counts is what is in the author's `src/main/java` at the end, frozen at that moment.
An architect run that does not finish counts with its last accepted state, and "it did not finish" is a result of its own.

**Subscription only.** Every session refuses to start if an API key is set, and an author stops at once on paid overage or when a usage window of the subscription reaches 80%.

## Measures

One script applies all of them to the original and the six versions, with the analyzers and the reviewer prompt of the frozen commit, after all six authors have ended.

1. **Behaviour.** The tests; the published API; the serialized form, with each version reading what the other saved; and a held-out check of 400,000 seeded random uses
   of the published API (parsing, events and positions, writing, editing, subclassing), compared with the original by results and exception classes. No author knows of it. It is deterministic and
   caught 149 of 160 bugs planted in the original. (Afterwards one line of it was changed, so that each case prints on one line.) Its source is published with the results; SHA-256 of `HeldOut.java`:
   `a462e6ecbf55bf099a14ae2f32dd6c678aedb13f0ec53ca3b2a96747d127450c`. Exception messages, and how output is cut into write calls, are compared too and reported separately.
2. **Side by side.** Each of the 9 pairs of one version with and one without architect goes to 3 fresh reviewers (`claude-fable-5-2`), with the order swapped between them. Each
   names the one they would rather own. The majority wins the pair.
3. **Scores.** Six fresh reviewers for each of the seven versions. They are not told what they are looking at. Score: the mean of the six criteria. Also: how many accept
   (every criterion at least 4) and the blocking findings.
4. **Analyzers.** Findings of PMD, CPD, SpotBugs and Checkstyle, and suppressions in the code. No exceptions are voted on.
5. **Usage** at API list prices, and hours. Reviewers' usage is measured too.

## What will be concluded

* **architect's designs are better** if they win at least 8 of the 9 pairs *and* their mean score, averaged over the three versions, is not lower. **They are worse** if the same holds the other way round.
  **Otherwise no difference in design was shown.** If the two groups did not differ at all, 8 or 9 of 9 one way would still happen about 1 time in 10, since only the six attempts are independent, not the 27 reviews.
  (The first trial asked for a score gap of 0.5 as well. Its reviewers gave equal scores and yet all chose the same version, so the side-by-side choice leads here.)
* **Behaviour** is reported apart from design. A version that breaks the API, the saved form or a test that passes on the original has failed, however good its design. Failed versions stay in the
  comparison of design, and the report says which they are.
* Three attempts each on one library can show a large effect. They cannot show a small one.

## Known weaknesses

* The person who asked for this trial owns architect, and the agent that wrote this protocol also wrote architect's corrected rules.
* The rubric and analyzers are the ones architect itself uses. The authors without architect get them as text, not as a gate.
* Authors and reviewers are models of one family and may share tastes. No human judges.
* The library is already fairly tidy, more so than Commons CSV, so there is less to gain for anyone.
* After the authors finish, their logs are searched for reads outside their directories and for later versions of the library. Any found are reported.
