# Apache Commons CLI 1.4, refactored

Commons CLI 1.4 with the same public and protected API, re-architected inside. This is a
standalone Maven project: it contains no harness, oracles, adapters or wave scaffolding.

```sh
mvn test                                     # the original 1.4 suite (src/test) and the new tests (src/test-new)
python3 tools/check_roots.py                 # every root case of runs/commons-cli on this tree, against 1.4
python3 tools/measure.py [--all]             # cost, CK metrics and cycles against 1.4 (TARGET.md goals 1-6)
python3 tools/quality.py --survivors         # branch coverage (OpenClover) and mutation score (PIT)
tools/new_tests_on_original.sh 1.4.jar       # the new public-behaviour tests must pass on 1.4 too
```

The design, its goals and the measured results are in [TARGET.md](TARGET.md).

## What changed against 1.4

| area | 1.4 | now |
|---|---|---|
| `DefaultParser` | 700 lines: every token rule as a private method, required-option bookkeeping and default properties inline | a state machine with one dispatch per token. What a token is lives in `Tokens`. The required-option bookkeeping lives in `Required`, and the rule for default properties in `Defaults`; both are shared with `Parser`. |
| `Parser` (Basic, Gnu, Posix) | a parse loop with flags; values added until `Option` throws "list full"; its own copy of the bookkeeping and the defaults rule | one decision per token and no control flow by exception. It shares `Required` and `Defaults` with `DefaultParser`. |
| `PosixParser` | keeps the last option of one parse into the next | each `flatten` starts afresh |
| `PatternOptionBuilder` | two parallel switches over the pattern codes | one table built from its public type constants |
| `HelpFormatter` | the left column and the padding inline in `renderOptions` | the left column is one private method. The wrap, padding and trim hooks are still called exactly where 1.4 calls them, so subclasses see no difference. |
| `Option` | `equals`, `hashCode` and `toString` hand-written field by field | `Objects.equals` / `Objects.hash`; `getId` uses `getKey` |

New package-private classes:

* `Tokens`: what a token is;
* `Required`: what a parse still owes the Options;
* `Defaults`: when a default property applies.

Removed: a `BufferedReader` round trip for splitting help text into lines, and conditions that
mutation testing and the differential reviews showed to be redundant.

## Behaviour

Behaviour is the same as 1.4 for every caller, including subclasses that override protected
methods. These sources confirm it:

* the 1.4 suite;
* 16,904 root cases with 0 differences from 1.4;
* two independent differential reviews, about 860,000 and 2.1 million random comparisons against the 1.4 jar. They covered object reuse across parses, colliding keys and overriding subclasses.

Two 1.4 defects are fixed on purpose. `FixedBehaviourTest` pins both, and its tests fail on 1.4:

* `-=value` given to `DefaultParser` is an unrecognized option. 1.4 threw `StringIndexOutOfBoundsException`.
* A reused `PosixParser` keeps nothing from its previous parse. 1.4 kept the last option, which changed how `-ab` was burst in the next parse.

Other differences are visible only by inspection:

* `Option.hashCode` values differ. Equal options still have equal hashes.
* `DefaultParser.parse(null, …)` throws the same `NullPointerException` with the JVM's message.

## Tests

* `src/test`: the original 1.4 suite, unchanged.
* `src/test-new`: about 90 tests.
  * The `*BehaviourTest`, `LegacyParsersTest` and `ModelTest` classes state public behaviour. They also pass on 1.4 (`tools/new_tests_on_original.sh`), so they pin 1.4's behaviour rather than the refactoring's.
  * `TokensTest`, `RequiredTest` and `DefaultsTest` test the new parts directly.
  * `FixedBehaviourTest` covers the two fixes above.

Licence: Apache License 2.0, as the original (`LICENSE.txt`, `NOTICE.txt`).
