# What has been checked of the measures

Three kinds of evidence are kept apart here, from weak to strong:

* **Exploratory:** found by looking at data. Good for ideas, and never a proof. Section 2, and most of section 1.
* **Working as claimed:** a planted defect is seen and a neutral edit is not (section 1).
* **Confirmatory:** a hypothesis, a sample nobody had looked at and a decision rule, all published before the data. Study 1
  ([protocol](study1/PROTOCOL.md), [result](study1/REPORT.md)) is the first of these. **It supported none of the pointers it tested,** and they are off.

What was *not* done properly at first, so that nobody relies on it:

* The bar "a third of the hits must be something a reviewer named" was set after the numbers it judges were known. It is dropped; study 1 decides now.
* Two rules were changed after their hits had been read: a repeated text needs a letter in it, and a method that is overridden is no forwarder.
* One AI rater sorted the reviewers' findings, and nobody repeated it. The reviewers are one model, so their agreement is not that of independent people.

architect may only learn from a measure that has shown it measures something (DESIGN.md §18.11). This file says what was tried,
what came out, and what it does not show. Dated 29 December 2026. All reviewers mentioned are AI models, not people.

## 1. Planted defects (`validate.py`, on every push)

`Plant.java` edits finished designs of this repository without changing their behaviour. Some edits make the design worse in a
known way, others leave it as good as it was. `results.json` holds every number, `criteria.json` the claims and thresholds, and says
which of them were fixed before a result was read. Current table: `python3 validation/validate.py`.

The kinds `duplicate` to `nested` and the neutral edits come from a pilot in which every edit compiled and gave the original's
test results. `loosened`, `leftover` and `retyped` were made for the pointers, one for each. That a pointer passes its own plant
shows that it works, not that it matters.

Of the pointers, `LostImmutability`, `UnusedMember` and `Forwarder` pass on all 340 edits. **`RepeatedText` fails** and is off: it sees 21 of 27 texts written again (when
a text is already in two classes, a third one is not reported as new), and it reacts to 4 of 63 neutral edits (a class is renamed). A quick look at 47 of the edits had passed it.

The pilot (259 edits, nine designs) also measured architect's own counts:

| measure | result |
|---|---|
| `forwarders`, `cognitive`, `live_cc`, Checkstyle in total | pass |
| `propagation_cost` | **better** in 16 of 26 needless middlemen |
| `class_deps`, entry footprint | **better** in 26 of 26 cases of one class nested in another, which a panel had rejected (§18.5) |
| `max_cc`, `npath_max`, `longest_method`, `cognitive_max`, `wmc_max`, `rfc_max`, `lcom4_over_1` | miss most defects: they see only the worst case |
| `clone_groups`, CPD | see 16 and 14 of 26 copied helpers |
| all analyzer findings together | did not rise in 25 of 26 middlemen and 23 of 26 nestings |

## 2. What blind reviewers said

The 806 findings that reviewers wrote in the two trials, sorted by one AI rater:

* On the eight finished designs they raised 392 problems the author was free to fix. The four analyzers report 3 of them.
* Of 282 analyzer findings on the same designs, reviewers raised 2 as something to fix.
* Of eight repairs that reviewers had asked for, made in copies, seven gave a new analyzer finding.

Hits of the pointers on the eight designs, with the original and its tests given as in a run:

| pointer | hits | named by at least one reviewer |
|---|---:|---:|
| LostImmutability | 1 | 1 (all 8 side-by-side votes gave it as a reason) |
| UnusedMember | 6 | 6 (by all six reviewers of that design) |
| RepeatedText | 31 | 14 |
| Forwarder | 10 | 2 |

The pointers were written by someone who had read these findings, so the table is not a test of them. On Commons CLI, which was not
looked at, 1 of 2 hits matched a complaint; a cruder first version of the same checks had 1 of 6. Study 1 then tested three of
them on libraries nobody had looked at and supported none.

## 3. Ratings by experts

On 304 Java classes that professionals rated for maintainability ([Schnappinger et al.](https://figshare.com/articles/dataset/A_Software_Maintainability_Dataset/12801215)),
lines of code alone separate the hard from the easy ones (AUC 0.945). With size held constant, the rank correlation with "hard to maintain" is

| measure | correlation (95% interval) |
|---|---|
| decisions in the worst method, files of 50 lines or more | 0.54 (0.39 to 0.66) |
| PMD `CognitiveComplexity` | 0.36 (0.30 to 0.41) |
| all PMD findings | 0.20 (0.09 to 0.32) |
| **all PMD and Checkstyle findings** | **-0.02 (-0.12 to 0.11)** |

The experts saw single classes, so this says nothing about coupling or duplication. The record states no licence, so the data is not in this repository.

## 4. What this does not show

* **That feedback leads to better designs.** Only a trial on libraries nobody has looked at can.
* **That any measure predicts which design wins.** There are two libraries. A measure that is right 80% of the time needs about 18 to show it.
* **That the plants are what reviewers would call defects.** Only the nested class has a rejection by a panel behind it.
