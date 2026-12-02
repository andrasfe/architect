# architect

Top-down re-architecting of Java systems under frozen theorems, built on
[jvm2lean](https://github.com/andrasfe/jvm2lean). The design is in [`DESIGN.md`](DESIGN.md);
§16 is the implementation architecture this code follows.

## What is here (first slice)

The deterministic orchestrator of DESIGN.md §16, milestones 1 and 2 of §16.7, plus the
submit gate and record/replay of milestone 3:

* **State in files** (`roots.lock`, `tree.lock`, `grades.lock`, `lessons/`, `budget.json`,
  `nodes/<id>/`, `hybrids/<k>.json`, `runlog.jsonl`), canonical JSON, no timestamps.
  `architect next` is a pure function of them.
* **Frozen statements**: digests of every root statement and child contract, and of the
  executable check that goes with it. `architect status --check` (the CI gate) recomputes
  them, checks the human gate on `roots.lock` (a signed commit touching only that file), the
  grade ratchet against the base branch, and the forbidden Lean constructs.
* **Evidence grades and the ratchet** (DESIGN.md §8): a grade is computed from gate results,
  and a drop, a weaker sample, a vanished obligation or a removed downgrade entry fails.
* **Gates**: evidence quotes against the pinned sources; statement mentions (§3.8); glue
  calls only its children and the JDK, and leaves call no old code (checked on bytecode);
  witnesses and leaves against their contracts on HotSpot, with vacuity; the end-to-end
  re-check of every hybrid against the root checks and against the original program,
  through observers only (§5.6).
* **The coding agent drives** ([`CLAUDE.md`](CLAUDE.md), [`AGENTS.md`](AGENTS.md)): it does
  the creative steps as files in `nodes/<id>/work/`; `architect submit` gates them; accepted
  work is recorded and replayed. JSON output and stable exit codes; Claude Code hooks in
  `.claude/settings.json`.
* **jvm2lean as a pinned, probed dependency** (`architect.lock`, `capabilities.json`):
  architect never changes jvm2lean. It probes the pinned checkout for each capability it
  needs; a gate whose capability is missing reports its obligation as unverified (G1) with
  the jvm2lean issue that would supply it. When an issue lands, move the pin.

## The worked example

`examples/commons-lang3-replace/` is DESIGN.md §10: the six `StringUtils` search-and-replace
entries of Apache commons-lang3 3.22.0. It holds the run's inputs (boundary, evidence, root
statements R1 to R6 and their oracle) and, under `scripted/`, the creative steps written by
hand: a split of N0 into N1 to N3 with a direct witness for N3, a variant with a closed-world
adapter for N3 that the realizability gate rejects (§10.5), and the leaves for N1 and N2.

```sh
python3 -m architect demo            # the example end to end in a scratch directory (~20 s)
python3 -m architect capabilities    # what the pinned jvm2lean provides here
python3 -m unittest discover -s tests
```

Requirements: Python 3.11+, a JDK (javac, javap; 21 or later), and network access to Maven
Central once (the pinned jars are cached in `.cache/`, checked by SHA-256).

## What it does not do yet

* **Lean.** Nothing is elaborated or proved: statements are sketches whose digests are
  pinned over their source (an interim for DESIGN.md §6.1's elaborated-term digest). The
  composition, contract and end-to-end proofs, and the model-vs-HotSpot comparison, report
  "unavailable" with the jvm2lean issues they wait for (#1, #2, #3, #5, #6, #8, #9, #10).
  So every grade in the example is G1: HotSpot agreeing is recorded, but it is not G2
  without the model.
* **HotSpot here is not the pinned JDK.** jvm2lean's model is of JDK 25.0.2 on macOS arm64;
  the checks run on whatever JDK is installed. JDK evidence (E8) is only checked on the
  pinned JDK.
* `climb` and lessons are implemented and unit-tested on trees, but no example exercises a
  climb yet. No concern scan (§14.6), unpinned-observation characterisation (§5.1 step 4),
  or performance budget (§9.7) yet. Selection is top-down by depth then node id; the value
  estimates of §15.3 come later.
