# Result: on Commons CSV, architect did not make the design better

Run on 2026-12-28 by [`PROTOCOL.md`](PROTOCOL.md), which was committed before either version existed.

**By the rule set beforehand: no difference in design was shown.** Mean scores were equal (3.69 with architect, 3.67 without), and the
rule asks for a gap in both measures. The other measure was not equal: **all 8 side-by-side reviewers preferred the version made
without architect**, 7 of them clearly. architect also cost 3.5 times as much and took 5 times as long, and its run did not finish.
Nothing here supports the claim that architect leads to a better design than the same model working with the same goal and rubric.

| | original | with architect | without |
|---|---:|---:|---:|
| Mean score, 6 reviewers (1 to 5) | 2.33 | 3.69 | 3.67 |
| Reviewers who accept (every criterion at least 4) | 0 of 6 | 0 of 6 | 0 of 6 |
| Blocking findings, all 6 reviewers together | 15 | 0 | 0 |
| Preferred side by side | - | 0 of 8 | **8 of 8** |
| Analyzer findings (no exceptions) | 239 | 14 | 18 |
| Suppressions in the code | 0 | 0 | 0 |
| Source files / lines | 11 / 3,885 | 21 / 4,313 | 22 / 4,584 |
| Library's tests | 240 of 240 | 240 of 240 | 240 of 240 |
| Published API and serialized form | - | same | same |
| Held-out check: different results in 400,000 cases | - | 0 | 0 |
| Held-out check: only the message text differs | - | 0 | 36,413 |
| Usage at API list prices, in US dollars, as Claude Code reports it; the runs used a subscription, so this was not billed (author itself + sessions it started) | - | 43.29 (19.23 + 24.06) | 12.44 (7.30 + 5.14) |
| Hours | - | 2.19 | 0.44 |

Mean score by criterion:

| | cohesion | coupling | one place | encapsulation | simplicity | changeability |
|---|---:|---:|---:|---:|---:|---:|
| original | 2.00 | 3.00 | 2.00 | 3.00 | 2.00 | 2.00 |
| with architect | 4.00 | 3.50 | 3.83 | 3.17 | 3.83 | 3.83 |
| without | 4.00 | 4.00 | 3.00 | 4.00 | 4.00 | 3.00 |

The two designs differ in one central choice. Without architect, `CSVFormat` keeps all fields `final` and every `with` method goes through one
constructor that always validates; the price is that the 16 settings are listed in two classes (the 3s for one place and
changeability). With architect the settings are listed once, but 15 of 16 fields are no longer `final`, each `with` method changes a copy, and
each has to remember to validate. All eight side-by-side reviewers named that as the reason for their choice.

## Behaviour

Neither version failed: tests, published API, serialized form and all 400,000 held-out results are the same as the original's.

* **With architect.** Java no longer guarantees that a `CSVFormat` handed to another thread without synchronization is seen complete; 1.4 guaranteed it.
  The checks here cannot see this. The author also reports other texts in some `NullPointerException`s, and other bytes, with equal content, for a saved
  record with an empty comment and an empty value.
* **Without.** All 36,413 message differences are of one kind: `remove()` on the parser's iterator throws the same exception, with the text
  `remove` where the original had none. The author also reports one deliberate change: `CSVParser.parse(File, ...)` closes the file when it fails.
  Records with an empty comment may be saved with other bytes and equal content.

## How the run with architect ended

Not done. Four accepted leaf steps, two panels, neither accepting (the last: 1 of 3), 14 analyzer findings open, 5 rounds left. The author
stopped because it found nothing more that was worth changing *and* that the gates would take. `check-tree` never completed: recording the library's
tests under a debugger ran into architect's own limit of one hour. The author set aside its run directory twice and began again.

## Why: architect's own gate refuses the design the reviewers prefer

The author's first complete draft kept `CSVFormat` immutable with a builder. Gate **target** refused it: 80 published methods had become
"costlier" than in the original, and two smaller measures were just over their budgets (`live_cc` 488 of 470, `lcom4_over_1` 8 of 7). The author then gave up the `final` fields.
Its closing message calls this the most serious weakness and says: "Every fix I tried or measured is refused by architect's checks."

After the trial, the version made without architect was put through the same gates in a throwaway copy of the run. It is refused too:

1. **leaf-shape**, 15 violations, among them members of package-private classes, internal constants and the names of anonymous classes. No user of the library can see any of these.
2. With that check switched off for the diagnosis, **architecture**: 82 violations, all of them "cost rose".

That cost is the cyclomatic complexity of every method a published method may run, summed. Two things in it are wrong as a measure of design:

* **Class set-up is charged to every method of the class.** `getDelimiter()`, which returns a field, costs 50 in the original and 83 in this version. Without static initialisers it costs 1 in both.
* **Every method counts at least 1, even one without a decision.** Splitting code into small straight-line methods makes it "costlier".

| Summed over the 102 published methods | original | with architect | without |
|---|---:|---:|---:|
| cost as the gate counts it | 5,667 | 4,622 | 8,238 |
| decisions only (complexity minus 1 per method) | 3,360 | 1,879 | 2,006 |
| methods more than 10% costlier, as the gate counts it | - | 0 | 82 |
| methods more than 10% costlier, decisions only | - | 0 | 5 (by one decision each) |

(Measured on the judge's builds; the totals architect printed during the run are 1 to 2% lower.)

By decisions, the preferred design is 40% simpler than the original. The gate calls it 45% worse. So the gate did not only fail to help here: it steered the
author away from the design all eight reviewers preferred. This is one author's path on one library; whether a corrected gate would lead to a better design is not shown.

*Added after the trial:* runs started later follow corrected rules (DESIGN.md §18.7). Everything above is about commit 58a3e3b, without them. Because the correction was made
after looking at Commons CSV, this library can no longer serve as an unseen one.

## Deviations and checks

* `judge.py` was changed once after the start, as the protocol records: it checks the whole serialized form.
* The logs of both authors were searched for paths outside their directories, downloads and later versions of Commons CSV. The search found no read of the other author's work, of this
  repository or of the judge's files, and no later version. The one with architect downloaded
  the published jars of version 1.4 itself (classes, sources, tests), which is the version it was given. Both downloaded libraries or analyzers.
* architect's code in the author's checkout was unchanged at the end, and `status --check` found the run consistent.
* The version without architect was finished first. It was frozen, and neither judged nor looked at until the other was done.
* All six reviewers of the version without architect gave the same six scores, and so did the six of the original. Their answers are
  26 different texts, so these are separate reviews; but reviewers of one model are not independent opinions, and 8 of 8 is weaker evidence than eight people would be.

## Limits

One library, one attempt each, authors and reviewers of one model family, no human judge; the other weaknesses are in the protocol. What architect adds
besides design was not at stake: it leaves a replayable record of how behaviour was checked, and the other version has none.

## Files

`results/mechanical.json` and `results/reviews.json` (every score, finding and choice), `results/with-architect` and `results/without-architect` (the two
versions, derived from Apache Commons CSV 1.4; `LICENSE.txt` and `NOTICE.txt` are the library's), `results/author-*.json` (turns, cost, hours), `HeldOut.java` (the held-out check;
its SHA-256 is the one in the protocol). The author's run directory (3 GB) is not kept here.
