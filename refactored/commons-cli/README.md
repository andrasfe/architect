# Apache Commons CLI 1.4, refactored

Commons CLI 1.4 with the same public and protected API, re-architected inside. This is a
standalone Maven project: it contains no harness, oracles, adapters or wave scaffolding.
`mvn` needs nothing else; `tools/check_roots.py` and `tools/measure.py` need the architect
checkout around it (they import `architect` and read `../../runs/commons-cli`).

```sh
mvn test                                     # the original 1.4 suite (src/test) and the new tests (src/test-new)
python3 tools/check_roots.py                 # every root case of runs/commons-cli on this tree, against 1.4
python3 tools/measure.py [--all]             # cost, CK metrics and cycles against 1.4 (TARGET.md goals 1-5)
python3 tools/quality.py --survivors         # branch coverage (OpenClover) and mutation score (PIT)
python3 -m architect --run runs/commons-cli report refactored/commons-cli --target refactored/commons-cli/architect-target.json [--check]
                                             # from the architect root: writes REPORT.md (roots, original suite, perturbed cases, API, hooks, dead code, root adequacy)
tools/new_tests_on_original.sh 1.4.jar       # the new public-behaviour tests must pass on 1.4 too
```

The design and its goals are in [TARGET.md](TARGET.md). Every number about behaviour, the
original suite, root adequacy and dead code is in [REPORT.md](REPORT.md), which
`architect report` generates from `architect-target.json` (the scope this tree promises,
declared up front) and CI checks is current.

## How the design evolved

After the first clean version, the design was improved in measured rounds
([ROUNDS.md](ROUNDS.md)). Round 1 compared three designs; from round 2 on, `tools/rounds.py`
measured the tree against `design-target.json`, named the worst parts, and kept a candidate change
only if it passed every check (the 1.4 suite, the new tests on the tree and on 1.4, and
`architect check-tree`) and no goal got worse. Independent design reviews could veto a change the
numbers accepted (two were undone). The rounds stopped after two rejected steps in a row and a
review with no MUST or SHOULD finding.

The architect run `runs/commons-cli` holds this design as one in-place leaf at its root
(DESIGN.md §17.12): `architect assemble` reproduces `src/main/java` byte for byte, and CI checks
that with `architect assemble refactored/commons-cli --check` (`assembly.json`).

```sh
python3 tools/rounds.py measure [DIR]              # goals, gap and worst parts (from the architect root's env)
python3 tools/rounds.py accept DIR --goal G --why TEXT [--record]   # keep or reject a candidate copy
python3 tools/rounds.py log                        # regenerate ROUNDS.md
```

## What changed against 1.4

| area | 1.4 | now |
|---|---|---|
| `DefaultParser` | 700 lines: every token rule as a private method, required-option bookkeeping and default properties inline | a state machine with one dispatch per token, its state still in the protected fields of 1.4. Its token rules (what a token is) are grouped in one section, the required-option bookkeeping is in `Required`, and the rule for default properties in `Defaults`; the last two are shared with `Parser`. |
| `Parser` (Basic, Gnu, Posix) | a parse loop with an "eat the rest" flag; its own copy of the bookkeeping and the defaults rule | one decision per token; it shares `Required` and `Defaults` with `DefaultParser`. |
| `PosixParser` | keeps the last option of one parse into the next | each `flatten` starts afresh |
| `PatternOptionBuilder` | the pattern codes listed twice: an `||` chain and a switch | one code table (a code string and a parallel type array) built from its public type constants |
| `HelpFormatter` | the left column and the padding inline in `renderOptions` | the left column is one private method. The wrap, padding and trim hooks are still called exactly where 1.4 calls them, so subclasses see no difference. |
| `Option`, `OptionGroup`, `Options` | | tidied (`toString`, `equals`, lookups); same results, same calls to overridable methods |

New package-private classes:

* `Required`: what a parse still owes the Options;
* `Defaults`: when a default property applies.

Kept on purpose: 1.4's `BufferedReader` loop for splitting help text into lines. It has its own reading of `\r`, `\r\n` and a final line break, and it ends quietly when a hook throws an `IOException` without declaring it; a replacement would have to match all of that.

## Behaviour

Behaviour is the same as 1.4 for every caller, including subclasses that override protected
methods, within the scope `architect-target.json` declares. The evidence:

* [REPORT.md](REPORT.md): the 1.4 suite run on the tree, every root case, and perturbed root
  cases on the entries that reach changed code, all compared with 1.4;
* eighteen review rounds with independent differential testing (random comparisons against
  the 1.4 jar, covering object reuse across parses, colliding keys and subclasses overriding
  every protected method).

Two 1.4 defects are fixed on purpose. `DefectFixesTest` pins both, and its tests fail on 1.4:

* `-=value` given to `DefaultParser` is an unrecognized option (an argument when stopping at non-options), even when an option is named `""`. 1.4 threw `StringIndexOutOfBoundsException`.
* A reused `PosixParser` keeps nothing from its previous parse. 1.4 kept the last option, which decided whether a non-option stopped the next parse (so `-ab` was burst after it).

Beyond those, the tree promises nothing about what `architect-target.json` lists under
`unsupported` (REPORT.md, "Not supported"): how often getters and `Options` queries are called,
the text of a `NullPointerException`, a `HelpFormatter` width below 2, and starting a second
parse on the same parser from inside a hook. The two re-entrant cases the reviews found behave
as in 1.4 (`HookEdgeBehaviourTest`).

## Tests

* `src/test`: the original 1.4 suite, unchanged.
* `src/test-new`: the new tests.
  * The `*BehaviourTest`, `LegacyParsersTest` and `ModelTest` classes state public behaviour. They also pass on 1.4 (`tools/new_tests_on_original.sh`), so they pin 1.4's behaviour rather than the refactoring's.
  * `DefaultParserTokenRulesTest`, `RequiredTest` and `DefaultsTest` test the new parts directly.
  * `DefectFixesTest` covers the two fixes above.

Licence: Apache License 2.0, as the original (`LICENSE.txt`, `NOTICE.txt`); it covers the whole tree, `tools/` included.
