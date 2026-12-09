# Commons CLI: target design

The design the refactoring of Commons CLI 1.4 aims at. It is written before the splits that
realise it. Every goal has a number that `architect metrics`, the build or a review can
check, so "done" is decided by measurement, not by opinion.

## Constraint: the 1.4 API stays

The public and protected API of 1.4 stays, the deprecated parts too (`OptionBuilder`,
`Parser`, `BasicParser`, `GnuParser`, `PosixParser`). The roots of `runs/commons-cli` pin its
behaviour exactly, and the original test suite must pass unchanged. Deprecated classes become
thin layers over the new design.

The exceptions are hooks that the new design no longer calls, which are removed rather than
kept inert:

* `DefaultParser`'s protected fields and `handleConcatenatedOptions`;
* `PosixParser.burstToken`.

`HelpFormatter`'s protected render methods stay, because tests and subclasses call them.

## What is wrong with the original

1. **Four parsers, two engines, no shared code.**
   * `DefaultParser` is a 700-line state machine whose state lives in protected fields.
   * `Parser` (with Basic, Gnu and Posix) first rewrites the tokens (`flatten`) and then runs
     a second loop.
   * They duplicate the token tests, the required-option bookkeeping and the handling of
     default properties.
   * `PosixParser` keeps state in instance fields across calls.
2. **Control flow by exception.** `Parser.processArgs` and `processProperties` add values
   until `Option` throws a `RuntimeException` ("list full").
3. **Naming rules in three places.** Valid names are in `OptionValidator`, hyphen stripping in
   `Util`, and partial-name matching in `Options`.
4. **Type codes in three places.** They appear in `PatternOptionBuilder.getValueClass`, in
   `isValueCode`, and in `TypeHandler.createValue`'s if-chain.
5. **`CommandLine` repeats the name test** in four lookups.
6. **`HelpFormatter`** is 1,100 lines. Layout runs through overridable methods, and the usage
   line is spread over three methods.
7. **`OptionBuilder`** keeps a whole builder in static fields and duplicates `Option.Builder`.

## Target structure

All of it stays in package `org.apache.commons.cli`, because the API and package-private
access require it. The new classes are package-private.

| layer | parts | responsibility |
|---|---|---|
| model | `Option`, `Option.Builder`, `OptionGroup`, `Options`; `Names`; `OptionBuilder` → `Option.Builder` | options and their rules; one home for naming rules |
| tokens | `Tokens` | what a token is (option or argument, long-name prefix, Java property, quotes) |
| requirements | `Required` | what a parse still owes the Options (required options, group selection) |
| engines | `TokenParse` (default); `LegacyParse` (the `Parser` loop); `LegacyTokens` (Gnu and Posix flattening as functions) | one object per parse, state in locals, not in fields of the parser |
| defaults | `Defaults` | default properties applied after the tokens, shared by both engines, differences as parameters |
| results | `CommandLine`, `CommandLine.Builder`; `Lookup` | the parsed result and its lookups |
| conversion | `TypeCodes` (code → class), `Converters` (class → conversion) | one table for pattern codes, one for conversions; `TypeHandler` and `PatternOptionBuilder` delegate |
| help | `HelpFormatter` (settings and facade); `Wrap`, `Usage`, `Table` | pure layout functions; the formatter only passes its settings |

Dependencies point downwards only: help and engines use model, tokens, requirements and
results; model uses nothing above it.

## Goals (measured)

| # | goal | measure | original | first pass | target |
|---|---|---|---:|---:|---:|
| 1 | complexity callers pay | `metrics` cost, summed over re-architected entries | 2,687 | 2,873 | ≤ 2,687 |
| 2 | no entry much costlier | entries whose cost grew by more than 10% | – | ? | 0 |
| 3 | small classes | median WMC of new classes | 14 | 23.5 | ≤ 14 |
| 4 | low coupling | median CBO of new classes | 2 | 1.5 | ≤ 2 |
| 5 | no cycles | package pairs in a cycle; architecture rules | 0 | 0 | 0 |
| 6 | no dead code | unreachable private or package members in the tree | many | some | 0 |
| 7 | one place per rule | duplicate implementations (strip, unquote, codes, required bookkeeping) | 3-4 each | 1-2 | 1 |
| 8 | behaviour | original suite; root cases against the original | pass; – | pass; 0 diffs | pass; 0 diffs |
| 9 | tests reach the code | branch coverage (OpenClover, Apache-2.0) | ? | ? | ≥ 90% |
| 10 | tests detect changes | mutation score (PIT, Apache-2.0) | ? | ? | ≥ 85% |
| 11 | design review | independent review rounds with an actionable finding | – | – | last two: none |

The iteration stops when every goal is met, or when two consecutive rounds improve none of
goals 1-7 and the remaining gaps are explained here.
