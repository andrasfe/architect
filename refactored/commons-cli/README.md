# Apache Commons CLI 1.4, refactored

A standalone, buildable Commons CLI. It was produced by architect's run `runs/commons-cli`
(`architect export`) and then cleaned of members the new code no longer uses. Nothing of the
run is in it: no harness, oracles, adapters or wave scaffolding.

```sh
mvn test                                   # the original 1.4 test suite (372 tests, 54 skipped as in 1.4)
python3 tools/check_roots.py               # every root case of the run on this tree, against the original
```

**Status: first pass.** Behaviour is identical to 1.4:

* the original suite passes;
* all 16,904 root cases hold, with 0 differences from the original.

The design is not finished. The first pass pulled helpers out of the old structure. That made
the complexity callers pay slightly higher (architect metrics: 2,687 → 2,873). The design this
tree is being taken to, with measured goals, is in [TARGET.md](TARGET.md).

## What changed against 1.4 (first pass)

| area | 1.4 | now |
|---|---|---|
| naming rules | `OptionValidator`, `Util`, `Options` each have a part | `Names` (valid, strip, matching); the others delegate |
| pattern codes | two parallel switches in `PatternOptionBuilder` | `Patterns` |
| default parser | 700-line state machine in protected fields | `TokenParse`, one object per parse, over `Tokens` (what a token is) and `Required` (what the Options still require) |
| legacy flattening | `GnuParser`, `PosixParser` (state in fields, leaking across calls) | `LegacyTokens`, functions |
| command-line lookups | the name test repeated in four methods | `Lookup` |
| help layout | protected methods calling each other | `Wrap`, `Usage`, `Table`: pure functions |

**Removed:** hooks the new code no longer calls:

* `DefaultParser`'s protected fields and `handleConcatenatedOptions`;
* `PosixParser.burstToken` and its fields.

Licence: Apache License 2.0, as the original (`LICENSE.txt`, `NOTICE.txt`).
