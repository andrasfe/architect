# Study 1: result

Run on 29 December 2026 by the [protocol](PROTOCOL.md), which was pushed (`ccc0876`) before any library was downloaded. The analysis was run once and nothing was changed after it.

**No pointer is supported.** Maintainers did not remove what the pointers point at more often than comparable code, as far as this study can see. By the
rule fixed beforehand all three are switched off.

| | libraries | for / against / tied | hits | later removed | expected from controls | difference (95% interval) | p | p, Holm | decision |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---|
| H1 `UnusedMember` | 40 | 10 / 12 / 18 | 373 | 20.1% | 8.4% | +12.2 (-0.6 to +30.2) | 0.060 | 0.18 | not supported: off |
| H2 `RepeatedText` | 54 | 18 / 25 / 11 | 1,939 | 20.9% | 24.7% | -5.1 (-9.9 to -0.6) | 0.98 | 0.98 | not supported: off |
| H3 `Forwarder` | 20 | 4 / 1 / 15 | 67 | 6.0% | 3.2% | +2.8 (+0.2 to +6.0) | 0.062 | 0.18 | not supported: off |
| positive control: deprecated | 42 | 12 / 16 / 14 | 541 | 21.8% | 3.7% | +17.4 (+7.3 to +29.2) | 0.0005 | | holds |
| exploratory: unused and private | 15 | 9 / 3 / 3 | 36 | 50.0% | 23.6% | +26.4 (+4.7 to +52.9) | 0.018 | | |

The two shares are per hit. The difference and the test let at most 20 hits of a library count, so they do not follow from the shares exactly.

Negative control: hits drawn at random were "found" in 3.9%, 5.5% and 0.9% of the draws (at most 7.5% allowed). It holds.

## How to read it

* **`UnusedMember`: not shown, not refuted.** The difference points the way the hypothesis says, but it comes from a few libraries: 10 speak for it and 12 against. The interval runs from nothing to 30 points.
  It would take a new study with new libraries to say more. Looking for a better test on this data would only find what one wants to find.
* **`RepeatedText`: the opposite, if anything.** Texts repeated across classes were cleaned up less often than texts repeated within one. This is what reviewers named 14 times in 31; people who maintain code left it alone.
* **`Forwarder`: hardly ever removed,** flagged or not. In 15 of 20 libraries nothing differs.
* **Private members that nothing uses** look promising, but that comparison was exploratory and is not corrected for looking. PMD reports most of them already.
* `LostImmutability` could not be tested this way. It stays shown and unconfirmed: its support is one hit in one trial.

## Sample

90 libraries, 68 measured. 22 were left out by the protocol's rules, before any outcome was looked at: 16 because more than 10% of the files of a version do not resolve, 5 without two releases with source
jars, 1 because `javap` failed. `results.json` names each. Those left out are not a random part: libraries with many optional dependencies are missing.

## Limits

* That maintainers leave something alone does not prove that it is good design. It may be cheap to live with.
* Few libraries had hits for `Forwarder`, just the 20 the protocol asks for. A difference of 10 points would be missed more often than not.
* What was measured is removal, by people, in libraries that were already published. Whether an agent makes a better design when it sees a pointer is another question.

## Changes after the study

* `pointers.py` differs from the file whose SHA-256 the protocol gives in one line, `STATUS`, which says which pointers are shown. The rules are the same.
* In the record of the library on which `javap` failed, the path of a local folder was replaced by `<cache>`. It is part of an error message, not of the data.

`items/` holds what was measured of every library. `python3 validation/study1/study.py analyse` repeats the analysis from it, and CI does so on every push.
