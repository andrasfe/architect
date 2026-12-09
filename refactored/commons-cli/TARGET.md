# Commons CLI: target design and measured result

This file records three things for the Commons CLI 1.4 refactoring:

* the design it aims at;
* the goals that decide when it is done;
* where it stands now.

Every goal is a number that a tool or a review round produces (goal 6: `architect check-tree`; goal 7: counted by review). `tools/measure.py` computes the
same cost and CK metrics as `architect metrics`. It compiles both trees with the same javac, so
1.4 counts 2,990, where the jar's bytecode gives 2,687.

## Constraint: the 1.4 API and its behaviour stay

* The public and protected API of 1.4 stays, deprecated parts included, down to signatures, exceptions and messages.
* A protected method that a subclass may override is still called wherever 1.4 called it. That covers `HelpFormatter`'s wrap, padding and trim hooks, `DefaultParser.handleConcatenatedOptions` and `PosixParser.burstToken`. `DefaultParser`'s protected fields still hold the parse state.
* The 1.4 test suite passes unchanged.
* Behaviour is identical for every caller, except two documented defect fixes, the number of calls to some overridable getters and `Options` queries, and the text of a `NullPointerException` (README.md, "Behaviour").

## What was wrong with 1.4, and what was done

1. **Two parse engines with duplicated rules.** `DefaultParser` and `Parser` each kept their own copy of two things:
   * the required-option and group bookkeeping, including clearing group selections;
   * the rule for default properties.

   *Done:* `Required` and `Defaults` hold them and both engines use them. `DefaultParser`'s token tests moved to `Tokens`.
2. **Control flow by exception.** `Parser.processArgs` and `processProperties` add values until `Option` throws. *Kept:* a pre-check differs from the catch for options with only an optional argument and for overridden `Option` getters, so removing it would change behaviour of the deprecated parsers.
3. **State leaking between calls.** `PosixParser` carried its last option into the next parse. *Done:* each flatten starts afresh. This is one of the two documented fixes.
4. **Type codes in parallel switches.** *Done:* `PatternOptionBuilder` has one table, built from its public constants.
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
| 1 | complexity callers pay | summed cost of the 148 boundary entries | 2,990 | 2,913 | ≤ 2,990 |
| 2 | no entry much costlier | entries more than 10% costlier than in 1.4 | – | 0 (22 cheaper) | 0 |
| 3 | small classes | median WMC | 14 | 12 | ≤ 14 |
| 4 | low coupling | median CBO | 2 | 2 | ≤ 2 |
| 5 | no new cycles | class cycles (the one in 1.4, `OptionGroup` ↔ `AlreadySelectedException`, is public API) | 1 | 1 | ≤ 1 |
| 6 | no dead code | uncalled private or package members (bytecode scan; `architect assemble` prunes them) | 2 | 0 | 0 |
| 7 | one place per rule | implementations of the required bookkeeping, the defaults rule, the code table | 2 each | 1 | 1 |
| 8 | behaviour | original suite; root cases against 1.4; differential reviews | – | pass; 0 differences in 16,904; only documented differences in about 20 million | as now |
| 9 | tests reach the code | branch coverage (OpenClover) | – | 99.1% | ≥ 90% |
| 10 | tests detect changes | mutation score (PIT, STRONGER) | – | 98.1% | ≥ 90% |
| 11 | design review | independent review rounds with a MUST or SHOULD finding | – | rounds 1-7, 9, 10 and 13 found some (round 13: three cases where hooks throw undeclared exceptions or re-enter the parser); rounds 8, 11 and 12 none; round 14 found two comments and a re-entrant-parse case, now declared unsupported (README.md, "Behaviour"); round 15 found no behaviour difference in 1.7 million scenarios and one false README sentence | the last two find none |

Goals 1-10 are met. The surviving mutants fall into two groups:

* conditions that matter only when a subclass overrides a hook (for example `rest.length() > width` in `renderWrappedText`), so they stay;
* returns after calls that always throw in 1.4 (`createDate`, `createFiles`).

Goal 11 decides when this is finished: review rounds continue until two in a row find nothing.
