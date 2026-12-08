# Commons CLI 1.4, as one system

A second real refactoring with architect, sized to finish: [Apache Commons CLI 1.4](https://commons.apache.org/proper/commons-cli/)
(Apache-2.0, 22 source files, 6,268 lines), re-architected top down as one system run
(`runs/commons-cli`) that grows wave by wave (`architect grow`, `waves/`).

Why it needs it: four parsers (Basic, Gnu, Posix, Default) that share no tokenizing code, a
deprecated builder (`OptionBuilder`) that keeps its state in static fields, naming rules
spread over three classes, and a 1,100-line `HelpFormatter`. It is plain strings and
collections, with no threads or sockets, so jvm2lean's model runs all of it (G2).

| wave | scope | entries | node |
|---|---|---|---|
| (harvest) | the option model: `Option` and its `Builder`, `OptionGroup`, `Options`, `OptionBuilder`, `PatternOptionBuilder` | 79 | N0, split: N1 `Names`, N2 `Patterns` |
| W1 | the parsers (`DefaultParser`, `Parser` with Basic, Gnu and Posix flattening), `CommandLine` and its `Builder`, `TypeHandler` | 38 | N3, split: N4 `Tokens`, N5 `Required`, N6 `Lookup` |
| W2 | `HelpFormatter`: settings, wrapping, the options table, usage lines, the whole help on a `PrintWriter` | 31 | N7, split: N8 `Wrap`, N9 `Usage`, N10 `Table` |

## Inputs

* `run.json`: the pinned jar, sources and test sources (SHA-256), the seed.
* `boundary.json`: the public entries; objects are observed through their getters
  (`Option`'s ten getters, `Options.getOptions`, `getRequiredOptions` and `toString`,
  `OptionGroup`'s options, selection and flag, a `Builder` by what it builds), JDK
  collections through `Collection.toArray` and classes by name.
* `harvest/`: root statements R1-R9 (`statements/*.lean`, sketches over `lean/Cli.lean`), their
  executable mirror (`oracle/examples/cli/RootOracle.java`), evidence E1-E33 quoted from the
  Javadoc and the tests (checked line by line against the pinned sources), and 3,877
  written-out cases (`tools/gen_harvest.py`). Arguments are built from recipes through the
  public API only (`Recipes.java`), so the same recipe builds the same client-visible object
  on the original and on any refactoring.
* `scripted/N<k>-propose/`: each split as submitted.
* `tools/`: the generators of the case files and proposals, and `evidence.py`, which finds
  the line range of each quote.

## Harvest: the option model (N0)

R1 builder and Builder, R2 getters, setters and predicates of `Option`, R3 its values, R4
equals, hashCode, clone, toString, R5 `OptionGroup`, R6 adding to `Options`, R7 lookups in
`Options`, R8 `OptionBuilder.create`, R9 `PatternOptionBuilder`. Left open (FREE): the value
of `hashCode` (equal options must agree), `getValuesList` of an option without values (the
code returns an empty list, its Javadoc says null), `getId` of an option without a key, a
null name to `getMatchingOptions`, `setType(Object)` with a non-Class.

The split of N0 moves the naming rules (legal short names, stripping hyphens, matching
partial long names), spread over `OptionValidator`, `Util` and `Options`, into N1 `Names`, and
the pattern codes, kept in two parallel switch statements, into N2 `Patterns`. Every
`Options` lookup goes through `Names.strip`, `getMatchingOptions` is `Names.matching`,
`parsePattern` is one loop over the pattern. Both children are direct leaves.

Grades: the nine roots and both leaf contracts are G2 (every sampled case agrees between
HotSpot and jvm2lean's model); N0's composition is G1, because no Lean proof is possible yet
(jvm2lean #1, #2, #6, #9, #10).

The run was harvested and split before `architect evidence` enabled the model gate: with the
gate on, the first split of N0 would add a composition obligation (G1) to N0, whose roots are
G2, and the ratchet refuses a node's grade to drop. Later waves are split with the gate on.

## Wave W1: parsers, command lines, conversions (N3)

R10 `DefaultParser.parse` and R11 `Parser.parse` (all four overloads each): a well-formed
command line (every option one of the Options', by both names, with no more values than it
takes; left-over arguments are pieces of tokens; everything after "--" is left over) or one of
the ParseExceptions the Javadoc names, only under its condition, and in each case exactly the
original's. R12 `flatten` of the three legacy parsers, R13 the queries of a `CommandLine`, R14
its `Builder`, R15 and R16 `TypeHandler`. Left open: what the Options read after a parse (the
legacy parsers write values into the Options' own options), a value getter called with a
hyphenated name, `createValue` for a type outside `PatternOptionBuilder`'s, messages on
standard error. 6,787 written-out cases (`tools/gen_w1.py`, which also writes `wave.json`).

The split of N3 (`tools/mk_n3_proposal.py`) replaces DefaultParser's state machine, whose
state sat in protected fields and whose token tests were private methods mixed into the
dispatch, by a glue class `TokenParse` (one object per parse, one dispatch per token) over
three direct leaves: N4 `Tokens` (strip, unquote, isArgument, longPrefix, isJavaProperty), N5
`Required` (start, update, check, selected: required options and group selections) and N6
`Lookup` (find, values, properties among a command line's options). The two legacy
flattenings become functions in the glue class `LegacyTokens` (PosixParser's state no longer
outlives a call), and four `CommandLine` queries delegate to `Lookup`. The original's failure
on a token `-=value` (StringIndexOutOfBoundsException) is kept.

Grades: R10-R14 and R16 are G2, R15 G1 (TypeHandler builds URLs: network code). N4-N6 are
G1: the concern scan makes every boundary type live, and `CommandLine` is `Serializable`, so
all its methods, and through `getParsedOptionValue` TypeHandler's URL code, count as reachable
from any new code. Each child states those concerns; the URL caps it at G1. A narrower scan
(marker interfaces such as `Serializable` give the JDK no methods to call back) would lift
this, but it changes the scan of 117 classes of the Commons Math run, so it waits for a new
scan version.

## Wave W2: the help formatter (N7)

R17 the settings (each setter sets its setting and no other; getters and defaults are the
original's), R18 wrapping (renderWrappedText, findWrapPos, createPadding, rtrim, printWrapped),
R19 the options table (renderOptions, printOptions), R20 usage lines and the whole help on a
given `PrintWriter`. Rendered text is pinned by comparison with the original; what the print
methods write is pinned through the rendered text and the usage line (the oracle reads the
`StringWriter` under the `PrintWriter`). Not admitted: a width below 2 (the original wraps
forever on a word longer than the line). Left open: `createPadding` of a negative length. The
six `printHelp` overloads that print to `System.out` are outside the boundary. 6,240 cases
(`tools/gen_w2.py`).

The split of N7 (`tools/mk_n7_proposal.py`) moves the wrapping algorithm, before a web of
protected overridable methods, into N8 `Wrap` (wrap, wrapPos, pad, rtrim: pure functions), the
usage items, before spread over three methods, into N9 `Usage` (items, group) and the left
column of the options table into N10 `Table` (prefix). `renderOptions` becomes two passes
(left columns and their widest, then rows), `printUsage` the prefix, the application and
`Usage.items`. Grades: R17-R20 are G2; N8-N10 are G1 for the reason given under W1.

## Coverage

All 22 source files (6,268 lines) are behind the boundary except the six System.out
`printHelp` overloads (about 60 lines) and the exception classes (413 lines), which are
boundary types used as they are.
