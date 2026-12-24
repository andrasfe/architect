# Commons CLI: target design and measured result

This file records three things for the Commons CLI 1.4 refactoring:

* the design it aims at;
* the goals that decide when it is done;
* where it stands now.

Every goal is a number that a tool or a review round produces (goal 6: `architect check-tree`;
goal 7: counted by review). `tools/measure.py` computes the same cost and CK metrics as
`architect metrics`, over all 148 boundary entries, and compiles 1.4 and the tree with the same
javac. (`architect metrics` on the run reports a smaller 1.4 figure because it sums only the
entries that run new code in the run's hybrid.)

## Constraint: the 1.4 API and its behaviour stay

* The public and protected API of 1.4 stays, deprecated parts included, down to signatures, exceptions and messages.
* A protected method that a subclass may override is still called wherever 1.4 called it. That covers `HelpFormatter`'s wrap, padding and trim hooks, `DefaultParser.handleConcatenatedOptions` and `PosixParser.burstToken`. `DefaultParser`'s protected fields still hold the parse state.
* The 1.4 test suite passes unchanged.
* Behaviour is identical for every caller, except two documented defect fixes, the number of calls to some overridable getters and `Options` queries, and the text of a `NullPointerException` (README.md, "Behaviour").

## What was wrong with 1.4, and what was done

1. **Two parse engines with duplicated rules.** `DefaultParser` and `Parser` each kept their own copy of two things:
   * the required-option and group bookkeeping, including clearing group selections;
   * the rule for default properties.

   *Done:* `Required` and `Defaults` hold them and both engines use them. `DefaultParser`'s token tests are grouped as its token rules (design round 23 folded the separate `Tokens` class back in, which removed four class dependencies).
2. **Control flow by exception.** `Parser.processArgs` adds values until `Option` throws, and `processProperties` adds a value inside a catch. *Kept:* a pre-check differs from the catch for options with only an optional argument and for overridden `Option` getters, so removing it would change behaviour of the deprecated parsers.
3. **State leaking between calls.** `PosixParser` carried its last option into the next parse. *Done:* each flatten starts afresh. This is one of the two documented fixes.
4. **Type codes in parallel switches.** *Done:* `PatternOptionBuilder` has one code table (a code string and a parallel type array), built from its public constants.
5. **`HelpFormatter` rendering.** *Done:* the left column is a single method. The line-splitting reader stays: a hook that throws an undeclared `IOException` is swallowed there in 1.4.

The first plan had more parts, but measurement and review showed them to be worse than 1.4:

* **`Names`, `Lookup`, `LegacyTokens` and `Wrap`** made callers pay for an extra hop on every call. `Util`, `OptionValidator`, `CommandLine` and `Options` were already the right homes.
* **`Wrap`, `Usage` and `Table`** also bypassed `HelpFormatter`'s overridable methods.
* **`TokenParse`** (one object per parse) removed `DefaultParser`'s protected fields and its hook.
* **Hand-tidied code in overridable classes** (routing `Options.addOption` overloads directly, `OptionGroup.toString` over the map, a pre-check instead of the catch in `Parser`) changed what subclasses see; 1.4's call structure is back in each case.
* **Moving `OptionBuilder` onto `Option.Builder`** was dropped: `OptionBuilder`'s static fields are its API.

## Goals

| # | goal | measure | 1.4 | now | target |
|---|---|---|---:|---:|---:|
| 1 | complexity callers pay | summed cost of the 148 boundary entries | 2,990 | 2,988 | ≤ 2,990 |
| 2 | no entry much costlier | entries more than 10% costlier than in 1.4 | – | 0 (17 cheaper) | 0 |
| 3 | small classes | median WMC | 14 | 13 | ≤ 14 |
| 4 | low coupling | median CBO | 2 | 2 | ≤ 2 |
| 5 | no new cycles | class cycles (the one in 1.4, `OptionGroup` ↔ `AlreadySelectedException`, is public API) | 1 | 1 | ≤ 1 |
| 6 | no dead code | removable dead methods (REPORT.md; constructors of static-only classes do not count) | 0 | see REPORT.md | 0 |
| 7 | one place per rule | implementations of the required bookkeeping, the defaults rule, the code table | 2 each | 1 | 1 |
| 8 | behaviour | original suite, root cases and perturbed root cases against 1.4 (REPORT.md); differential reviews | – | see REPORT.md | no failing test or case |
| 9 | tests reach the code | branch coverage (OpenClover, `tools/quality.py`) | – | 99.5% | ≥ 90% |
| 10 | tests detect changes | mutation score of the tree's own tests (PIT, STRONGER, `tools/quality.py`); the roots' kill rate on mutants of 1.4 is in REPORT.md | – | 98.8% | ≥ 90% |
| 11 | design review | independent review rounds with a MUST or SHOULD finding | – | rounds 1-7, 9, 10 and 13 found some (round 13: three cases where hooks throw undeclared exceptions or re-enter the parser); rounds 8, 11 and 12 none; round 14 found two comments and a re-entrant-parse case, now declared unsupported (README.md, "Behaviour"); rounds 15-18 found no behaviour difference (about 4 million scenarios), but false sentences in README and here, and missing tests (fixed) | the last two find none |
| 12 | small methods | largest cyclomatic complexity of a live method, not counting `TypeHandler.createValue` (a flat dispatch over nine types, CC 10; `design-target.json` says why) | 31 | 8 | ≤ 8 (7 tried, see ROUNDS.md) |

Goals 1-10 and 12 are met (goals 1-5 by `tools/measure.py`, 12 by `tools/rounds.py measure`, 6 and 8 by REPORT.md, 9-10 by `tools/quality.py`). `tools/quality.py --survivors` lists the 12 surviving mutants:

* two are returns after calls that always throw in 1.4 (`TypeHandler.createDate`, `createFiles`), never reached;
* the other 10 no test tells apart: conditions whose other outcome led to the same result on every input the reviews tried (not proven equivalent), or that matter only to subclasses that override getters or hooks, for example `rest.length() > width` in `renderWrappedText`, kept because 1.4 has it.

Review rounds 17 and 18 turned six earlier survivors into tests (`Required.update`, `Option.equals`/`hashCode`, `PosixParser`, `DefaultParser`).

Goal 11 decides when this is finished: review rounds continue until two in a row find nothing.

Goal 12 and the numbers of goals 1-3 come from the design rounds in [ROUNDS.md](ROUNDS.md)
(generated from `rounds.jsonl` by `tools/rounds.py log`). The rounds traded some of the margin of
goals 1-3 for smaller methods: before them the entry cost was 2,913 (22 entries cheaper than 1.4),
median WMC 12 and the largest method CC 14. Every step stayed within goals 1-3, and a step that
broke one was rejected (steps 5, 6, 9, 11 and 18).

### Class-graph measures (after architect PR 65)

architect later added measures of the class graph and of method shape: NPath, cognitive
complexity, method length, class dependencies, propagation cost, and the largest class's WMC and
response set (RFC). Against 1.4 the tree is better or equal on all of them except two:

| measure | 1.4 | now |
|---|---:|---:|
| class dependencies | 56 | 65 |
| largest response set (`HelpFormatter`) | 131 | 142 |

Design rounds 23-25 worked on them. Round 23 (the token rules into `DefaultParser`) cut class
dependencies from 69 to 65 and was kept. Rounds 24 and 25 folded `Required` and `Defaults` into a
parser: that cut class dependencies further (to 55) but raised propagation cost above 1.4's, so
both were rejected. The two measures pull against the method-level goals: fewer small classes
means larger, more connected ones, and every helper a long method is split into adds to its
class's response set. On 2026-12-10 the trade-off was accepted: smaller methods and lower
complexity everywhere, at the price of these two numbers. The run records the same decision
(`runs/commons-cli/targets/T1.json`: one improvement round, then it stops at plateau with these
goals unmet).
