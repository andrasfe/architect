# Study 1: do maintainers later remove what a pointer points at?

Written and pushed before the code of any library in the sample was downloaded (only the list of Gson's versions had been seen). What was known then: the pointers' hits on Commons CSV, Commons CLI
and minimal-json (`../REPORT.md`), from which the pointers were made. None of the three is in the sample. The programs were tried on them only, which led to four changes before this was
pushed: the rule for files that do not resolve, controls for H3 taken from bytecode, deprecated members as the positive control (unused private members are too rare), and a test that
uses libraries with few hits.

## Question

The pointers were made by someone who had read the reviewers' complaints, and tested on the same designs. That is no test. The history of
open-source libraries holds an independent judgment, by people: what their maintainers changed later.

**If a pointer finds real design problems, then code it points at is later removed more often than comparable code it does not point at.**
If it is not, the pointer has no support here.

## Hypotheses

One-sided, one per pointer. The unit is the library.

| | points at (exposed) | compared with (control), in the same library and stratum | outcome in the later version |
|---|---|---|---|
| H1 `UnusedMember` | a hit | members no user can name, not private, not overriding, not hits; strata: field or method, static or not | no member of that name in the class |
| H2 `RepeatedText` | a text in two or more top-level classes | a text written two or more times in one class only; strata: written 2, 3, 4 or more times | written in fewer places |
| H3 `Forwarder` | a hit | live methods that no user can name and that are as short (at most 12 bytecode instructions, one call, no branch) but do more than pass it on, neither overriding nor overridden; strata: private or not, static or not | no method of that name in the class |

An item counts only if every class it is in still exists in the later version. `LostImmutability` compares two versions itself and is rare; it cannot be tested this way and stays unconfirmed.

**Positive control** (can this method see anything?): members marked `@Deprecated`, against members that are not; not private, not overriding;
strata: field or method, static or not, published or not. Their maintainers have said that they want them gone. If they are not removed more
often, the outcome is not sensitive, and a failed hypothesis says nothing.

**Negative control** (does it see things that are not there?): in each stratum as many items as there are hits are drawn at random and called hits,
1,000 times. The test may reject at 0.05 in at most 7.5% of the draws. If it rejects more often for any hypothesis, no result counts.

**Exploratory,** without a decision: private members that nothing uses, against private members that something uses.

## Sample

`libraries.json`, all of them, chosen by name before anything was known of their hits: Java libraries published at Maven Central, known to the author by
name, one module each where a project has several. Nothing is added or dropped afterwards. For each library, of its releases with a plain numeric version (first number below 1000) in order:

* later: the last one with a source jar;
* earlier: the first one with a source jar at or after one third of the list, if it is before the later one.

A library is left out, and listed with the reason, when it has no such pair, when more than 10% of the source files
of a version do not resolve against its published dependencies, when it has more than 1,500 source files, or when a tool fails or needs more than ten minutes. In a file that does not resolve
some uses are not seen: every name in such a file counts as used, and nothing declared in it is measured. The tests' source jar, where one is published, counts as a user too.

## Analysis

Per library and hypothesis: the share of hits with the outcome, minus the share expected from the controls of the same strata, weighted by the hits.
Hits in a stratum with no control are left out. A library takes part when at least one hit is left.

* **Test:** each library adds its difference times its number of hits, of which at most 20 count, so that no large library decides alone. The sum,
  over its root sum of squares, is compared with 10,000 random assignments of signs to the libraries (all of them up to 13 libraries), one-sided. The library is the unit: members removed
  together in one clean-up are not many observations. Holm's correction over H1 to H3, at 0.05.
* **Size:** the difference in percentage points, weighted the same way, with a 95% interval from 10,000 bootstrap samples of libraries.
* All random draws have fixed seeds. The program is `study.py`; its statistics are tested on made-up data with a known answer (`tests/test_study.py`).

Simulated before any data, with items that are removed in groups and few hits per library: with no effect the test rejected in 3 to 4% of cases at 0.05.
Its power for a real difference of 10, 15 and 20 percentage points, at 0.05 and at the strictest step of Holm (0.0167):

| libraries with a hit | 10 points | 15 points | 20 points |
|---:|---:|---:|---:|
| 20 | 33%, 15% | 53%, 32% | 72%, 50% |
| 30 | 45%, 24% | 65%, 49% | 88%, 74% |
| 45 | 63%, 33% | 87%, 64% | 98%, 91% |

So a difference of 10 points or less will probably be missed, and "not supported" means that no large effect was seen.

## Decision, fixed now

| result | what follows |
|---|---|
| both controls hold, Holm-corrected p < 0.05 | supported: the pointer is, or becomes, `shown` |
| both controls hold, Holm-corrected p of 0.05 or more, 20 or more libraries take part | not supported: the pointer goes `off` |
| anything else | undecided: it stays as it is and is called unconfirmed |

Every result is reported, also those that go against the pointers. A further look at the data is called exploratory and changes nothing above.

## What even a clear result does not show

* Removal by maintainers is a sign that code was not wanted. It is not a judgment of the whole design.
* Maintainers use linters too. Some removals may follow from a tool that finds the same thing.
* It is an observation, not an experiment: hits may differ from controls in ways the strata do not cover.
* Nothing here says that an agent shown the pointers makes better designs.

## The code that decides what a hit is

SHA-256 of the files as they were when this was written. They follow in the repository with the commit that adds the pointers.

* `architect/pointers.py` `0fd99ed03d90f0ecb8470ca8fe2a33eef9665e360cdc5a1cc6120d41c135e37e`
* `architect/suite/Facts.java` `1d84a99f2a5e4453fa096ff6e84b3ec99459a8b7e6c4b79b768605705b5de53d`
* `validation/study1/study.py` `c6562ef83c2083944e1afe16b8afd4bd4c2249c6f48fe99f82c6128a818129dd`
