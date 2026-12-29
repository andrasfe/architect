# Result: on minimal-json, the designs made with architect were worse

Run on 2026-12-28 by [`PROTOCOL.md`](PROTOCOL.md), which was committed before any version existed.

**By the rule set beforehand, architect's designs are worse.** The versions made without it won all 9 pairs (the rule asks for 8), with all 27 side-by-side votes, and
their mean score is higher (3.90 against 3.75). Every version kept the behaviour. The authors with architect used 4 times as much and took 4.6 times as long.
If the two groups did not differ, 8 or 9 of 9 one way would still happen about 1 time in 10. The [first trial](../unseen-library/REPORT.md), on another library, pointed the same way (8 votes of 8).

| | original | a1 | a2 | a3 | b1 | b2 | b3 |
|---|---:|---:|---:|---:|---:|---:|---:|
| made with architect | | yes | yes | yes | no | no | no |
| Pairs won | - | 0 of 3 | 0 of 3 | 0 of 3 | 3 of 3 | 3 of 3 | 3 of 3 |
| Mean score, 6 reviewers (1 to 5) | 2.86 | 3.67 | 3.69 | 3.89 | 3.89 | 3.83 | 3.97 |
| Reviewers who accept (every criterion at least 4) | 0 | 0 | 0 | 2 | 3 | 2 | 5 |
| Blocking findings, all 6 reviewers together | 14 | 0 | 5 | 3 | 2 | 2 | 1 |
| Analyzer findings (no exceptions) | 434 | 39 | 42 | 41 | 41 | 46 | 41 |
| Suppressions in the code | 8 | 8 | 7 | 8 | 0 | 0 | 0 |
| Source files / lines | 15 / 3,964 | 19 / 4,655 | 20 / 4,678 | 18 / 4,564 | 20 / 4,545 | 19 / 4,563 | 19 / 4,704 |
| Usage at API list prices, US dollars (not billed: a subscription) | - | 41.61 | 15.41 | 28.69 | 5.30 | 4.45 | 11.68 |
| Hours | - | 1.74 | 1.23 | 1.01 | 0.28 | 0.25 | 0.33 |

The gap in scores is small. The side-by-side choices are what separates the groups: 17 of the 27 were called clear, 10 slight, none large. Against a2 and a3, b1 won only slightly.
The analyzers do not separate the groups, except that all versions with architect keep the original's suppressions and all versions without it have none. The 69 reviews used another
113.70 dollars at list prices, also not billed.

Mean score by criterion:

| | cohesion | coupling | one place | encapsulation | simplicity | changeability |
|---|---:|---:|---:|---:|---:|---:|
| original | 3.33 | 3.00 | 2.33 | 2.50 | 3.00 | 3.00 |
| with architect | 4.00 | 3.67 | 3.22 | 3.61 | 4.00 | 4.00 |
| without | 4.00 | 4.00 | 3.72 | 3.67 | 4.00 | 4.00 |

All six share one plan: a character input, a scanner, a grammar, a writer. What the side-by-side reviewers named again and again is where knowledge sits:

* **Handler.** b1, b2 and b3 hand `JsonHandler` only a supplier of the location. a1 and a2 make it hold the whole input buffer, a3 the whole parser.
* **Escapes.** b2 and b3 keep the escaping rules for reading and writing in one class. a1 and a2 spread them.
* **Literals and null checks.** b1 and b3 write `null`, `true` and `false` once, and check arguments in shared helpers. The versions with architect repeat both.

## Behaviour

No version failed. For all six, the 450 tests that pass on the original pass, the published API is the same, each version reads what the other saved, and the held-out check found 0 differences in 400,000 cases.

In 113,066 cases only the text of an exception message, or how output is cut into write calls, differs: the same cases in all six versions. The kinds looked at are a `remove()` on an unmodifiable
iterator, which now says `remove` where it said nothing, and a handler asked for its location before it has a parser, which now gives a message of its own.

By the authors' own rough measurements, which this trial did not repeat, parsing is slower than the original's in a1 (by 20 to 40%) and in b1 (about 1.6 times as long).

## How the runs with architect ended

None ended as done. a1 and a2 stopped at a plateau. a3 stopped with 7 analyzer findings that its panel would not excuse.

* **Findings nobody could fix.** The analyzers ask for a declared `serialVersionUID`. architect refused any, even the exact id the class always had. That is a fault of its gate. It left 10 of a1's 12 open findings
  and 5 of a3's 7. All three kept the original's `@SuppressWarnings("serial")`, since a step may not add a finding, and removing a suppression counts as adding what it hid.
* **a2 was never judged by its panel.** It forgot one exception in its first target, and later targets may not add one.
* **architect's own panel was no guide to this result.** It accepted the final code of a1 and of a3 with 3 of 3. Of the six reviewers of this trial, none accepted a1 and two accepted a3. a1's run held six panels.

## Why: the gates refuse all three designs the reviewers preferred

After the trial, b1, b2 and b3 were put through the gates in throwaway copies, each as the first step of a fresh run with a3's roots and exceptions and no module rules.
[Their gate results](results/gates) are kept here.

1. **leaf-shape** refused all three, only for declaring the ids they always had.
2. With that fault mended, **target** refuses all three. For each, by the same rules:
   * **Two entries "costlier".** `Json.object()` and `JsonHandler.startObject()` go from 0 decisions to 2. The reason: `JsonObject()` now calls the constructor that also copies another object, which has a loop, instead of
     repeating the assignments. An entry that had no decision may never get one. (b3 has one more: `Member.equals`, 22 to 27.)
   * **Two hooks "bypassed".** `JsonValue.toString()` and `hashCode()` are said to be no longer called. That is a false alarm at least for `toString()`: it is now called through the JDK, by string concatenation.
   * **New findings.** `NonSerializableClass` in all three was in the original too, hidden by a suppression that these versions removed. b1 and b2 also have one more `AccessorMethodGeneration`.
   * b2 also has two methods counted as forwarders.

So an author with architect could not have handed in any of these designs. The corrections made after the first trial (DESIGN.md §18.7) removed the refusals seen there, and other counts of the same kind took their place.
This shows that the gates shut out designs the reviewers prefer. It does not show that they caused the differences reviewers named: no refusal of a location supplier or of a single
escape class was found. a1 and a3 report small changes given up because of a gate. Time spent on architect's procedure instead of on the design is another possible cause, and was not measured.

*Added after the trial:* the id fault is mended, and runs started later follow other rules (DESIGN.md §18.9), under which all three designs pass a first step. Everything above is about commit
90b93c9. Because of that change, this library can no longer serve as an unseen one.

## Deviations and limits of this trial

* **Three refusals from outside architect.** The sessions ran with Claude Code's auto mode, which blocked one step of each author with architect: a1 and a2 wanted to set their run aside and
  begin again, a3 to change its oracle after the roots were approved. No author without architect was blocked. a2 could have reached its panel by a restart, so this may have cost it something.
* The first launch failed before any author started (a command line too long); the launcher was changed and started again.
* The scripts here differ from those used in one thing: paths into the home directory are written with `~`.
* The logs were searched for reads outside the authors' directories and for later versions. None were found. The authors without architect downloaded PMD, SpotBugs and Checkstyle, and b1 and b3
  the published jar of 0.9.5, which is in the kit.
* architect's code was unchanged in all three checkouts, and `status --check` found the runs consistent. No session used an API key or paid overage.
* The sweep was checked for a mistake in the judging: the code judged is the code frozen, no review failed, and the winner was shown first in 13 of 27.
* One library, three attempts each, authors and reviewers of one model family, no human judge. The protocol lists the other weaknesses.

## Files

`results/mechanical.json`, `results/reviews.json` (every score, finding and choice), `results/a1` to `b3` (the versions, derived from minimal-json 0.9.5, MIT, `results/LICENSE.txt`), `results/author-*.json`,
`results/gates` (the diagnosis above), `HeldOut.java` (SHA-256 as in the protocol) and the scripts. The run directories (12 GB) are not kept.
