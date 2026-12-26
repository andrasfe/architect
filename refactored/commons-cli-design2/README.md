# Apache Commons CLI 1.4, re-designed

Commons CLI 1.4 with the same public and protected API and a new design inside, made with
architect and judged as DESIGN.md §18 says: every outside code analyzer passes, or a panel granted
the exception, and a panel of three reviewers accepts the design. This is a standalone Maven
project; only `tools/check_roots.py` needs the architect checkout around it.

```sh
mvn test                                     # 1.4's own suite (src/test) and the new tests (src/test-new)
python3 tools/check_roots.py                 # every root case of the run on this tree, against 1.4
# from the architect root: is REPORT.md current, and is src/main what the run assembles?
python3 -m architect --run runs/commons-cli-design2 report refactored/commons-cli-design2 \
    --target refactored/commons-cli-design2/architect-target.json --check
python3 -m architect --run runs/commons-cli-design2 assemble refactored/commons-cli-design2 --check
```

Every number about behaviour, tests, mutants and analyzers is in [REPORT.md](REPORT.md), which is
generated and which CI checks is current.

## The design

1.4 has two generations of parsers, `DefaultParser` and `Parser` (Basic, Gnu, Posix), and wrote most
rules once in each. Here they share them:

| class (package-private) | job |
|---|---|
| `Token` | reads one token of the command line against the `Options`; reading changes nothing |
| `Match` | what a token means: an option, and the values that are part of the token |
| `Cluster` | several short options written as one token, like `-abc` |
| `PendingOptions` | what a parse has not been given yet: what is required, which default values apply |
| `OptionSyntax` | how help text writes one option |

Everything 1.4 publishes stays where it is, and the hooks a subclass can override are still called.

## Where it behaves differently from 1.4

Two defects of 1.4 are fixed on purpose, in ways its own suite does not cover
(`src/test-new/.../DefectFixesTest.java`; its tests fail on 1.4):

* **`PosixParser` keeps no state between parses.** 1.4 remembers the last option of the previous parse.
* **A token whose name is empty or cannot be looked up is unrecognized.** For `-=x`, 1.4 throws
  `StringIndexOutOfBoundsException`; for `---z` with a long name `-z`, `NullPointerException`. Here both
  are an `UnrecognizedOptionException`, or an argument when parsing stops at non-options.

Two more differences can only be seen by a subclass:

* An `IOException` that a `HelpFormatter` hook throws without declaring it reaches the caller. 1.4
  swallows it and cuts the text short.
* The older parsers ask the overridable `Parser.getRequiredOptions()` at other moments than 1.4 does.

These are the ones we know of. The checks compare a large sample of calls, not all of them.

## What the acceptance means, and what it does not

* **It took several panels.** An earlier run, `runs/commons-cli-design`, was turned down by eight
  panels and ended at a plateau. This run started from an improved version of its design. Its first two
  panels said no with one of three reviewers accepting, and the third accepted with three of three.
  Panels vary: asking more of them makes a yes likelier, so read this one as "good", not as "proved good".
* **One rule changed in between.** Since the earlier run, reviewers are shown 1.4's test suite, which
  the code must pass (DESIGN.md §18.5). The version they saw at the time scored higher with it.
* **The analyzers still report findings**, all of them excepted by the panel, mostly because 1.4
  published the field or method concerned. REPORT.md lists each with its reason.
* **`TypeHandler` is unchanged and was not judged.** It loads classes by name, which a step of
  architect may not do.
* **The reviewers accepted it with suggestions left open**, such as the message
  "Unrecognized option: " written in both parsers. They are in
  `runs/commons-cli-design2/reviews/V3.json`.
* **The Lean proofs were not part of this run.** The evidence is tests and comparisons on HotSpot.
