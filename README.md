# architect

Top-down re-architecting of Java systems under frozen theorems, built on
[jvm2lean](https://github.com/andrasfe/jvm2lean). The design is in [`DESIGN.md`](DESIGN.md);
§16 is the implementation architecture this code follows.

## What is here

The deterministic orchestrator of DESIGN.md §16: milestones 1 and 2 of §16.7, the submit
gate, record/replay and hooks of milestone 3, and the bookkeeping of milestone 5 (lessons,
nogoods, budgets, climb, revisit, the set of legal actions):

* **State in files** (`roots.lock`, `tree.lock`, `grades.lock`, `lessons/`, `budget.json`,
  `nodes/<id>/`, `hybrids/<k>.json`, `runlog.jsonl`), canonical JSON, no timestamps.
  `architect next` is a pure function of them.
* **Frozen statements**: digests of every root statement and child contract, and of the
  executable check that goes with it. `architect status --check` (the CI gate) recomputes
  them, checks that `roots.lock` was approved by architect itself (in the run log; no person signs), the
  grade ratchet against the base branch, and the forbidden Lean constructs.
* **Evidence grades and the ratchet** (DESIGN.md §8): a grade is computed from gate results,
  and a drop, a weaker sample, a vanished obligation or a removed downgrade entry fails.
* **Gates**: evidence quotes against the pinned sources; statement mentions (§3.8); glue
  calls only its children and the JDK, and leaves call no old code (checked on bytecode);
  witnesses and leaves against their contracts on HotSpot, with vacuity; the end-to-end
  re-check of every hybrid against the root checks and against the original program,
  through observers only (§5.6).
* **Good design is checked, not assumed** (§18): no rule of PMD, its copy-paste detector, SpotBugs or
  Checkstyle may find more on the finished tree than in the original, at most a quarter of the original's findings may be
  left (the owner's number, §18.13), and a panel of three isolated reviewers must accept the design. Exceptions need two of
  three votes; a rejection starts another round. Who decides what a rule demands, and by what evidence, is in the ground rules (§18.12).
  A design is chosen among three to five plans before any code is written (§18.14).
  **It has not been shown to lead to better designs.** In a [first trial](measurements/unseen-library/REPORT.md) on a library it had not seen, no difference was shown against the same model without
  architect. In a [second](measurements/unseen-library-2/REPORT.md), with three attempts each, the designs made with architect were worse: they lost all 9 side-by-side comparisons and took four times the usage. Behaviour was kept in every version.
  Whether later changes cost less in a re-design is open: that measure was tried [twice](measurements/change-cost-2/REPORT.md), did not see its own control, and is dropped.
  What each design measure has been shown to see, and what not, is in [`validation/REPORT.md`](validation/REPORT.md).
* **Or improve a design step by step** (`architect gradual`, §18.15, [`skills/architect-gradual/SKILL.md`](skills/architect-gradual/SKILL.md)): on a plain source tree with its tests, without contracts or proofs. Each small design move is
  held to the original's tests and published API and is accepted only when a judge that was tested against maintainers' decisions names it in both orders with a clear margin ([study 2d](validation/study2d/REPORT.md): right in 88 of 93 such verdicts, none on 40 neutral pairs),
  or when the analyzers find less and that judge does not object. The tree is compared with the original under a neutral and a planted control. The judge is swayed towards code in Claude's own hand ([study 2e](validation/study2e/REPORT.md)) and agrees with maintainers again when Claude wrote both versions ([study 2f](validation/study2f/REPORT.md): 39 of 44 verdicts), so the loop first rewrites the original in Claude's hand, with no
  declaration changed, and compares every later tree with that. In a [trial on five libraries](validation/study3/REPORT.md) the loop's tree was named against the original in four (the fifth is too large to count), planted defects were refused (3 of 40 got through, on fewer findings), and no neutral edit was taken for design (0 of 19; the protocol
  wanted 20, so by its letter the trial is one edit short of passed). **The same model re-designing in one go was preferred to the loop's small steps in 3 of 4 libraries**, so the loop can begin with such a bold re-design, held to the same gates and judged like any step (`run --bold`). After it, small steps mostly remove findings ([study 3b](validation/study3b/REPORT.md)).
* **Or peel it from the top, layer by layer** (`architect peel`, §18.17, [`skills/architect-peel/SKILL.md`](skills/architect-peel/SKILL.md)): architect computes the layers and decides every step; the driving agent only spawns the agents each step names (a reader who takes an exam on the layer, a designer, three reviewers and a control), and the majority decides: accept, repair, discard the step, or restructure from an earlier layer. architect starts no model. Tried once; the reviewers' majority is no evidence of a better design.
* **The coding agent drives** ([`skills/architect/SKILL.md`](skills/architect/SKILL.md), [`CLAUDE.md`](CLAUDE.md), [`AGENTS.md`](AGENTS.md)): it does
  the creative steps as files in `nodes/<id>/work/`; `architect submit` gates them; accepted
  work is recorded and replayed. JSON output and stable exit codes; Claude Code hooks in
  `.claude/settings.json`.
* **The concern scan** (§14.6): a conservative call graph over the old jar from each child's
  witness lists shared mutable state, reflection, synchronisation, threads, native code,
  environment, files, network and serialization. A concern two children reach must be
  stated by both, or the split is rejected before it is frozen. Network I/O caps a node at
  G1, because jvm2lean cannot prove socket code today (jvm2lean#14).
* **Lessons, nogoods and budgets by contract digest** (§14.5): they survive a withdrawal and
  are carried up to the node whose split was withdrawn. `revisit` withdraws a split for cost
  and leaves a nogood, on its own small budget. Record keys hash every input of a step,
  including the lessons and nogoods of every ancestor and the concern scan (§16.4).
* **Parallel siblings** (§16.8): `next` lists every independent open node; `assign` makes a
  git worktree per node, where the hook allows writes to that node's work only, and
  `submit --from` brings the result back so state changes stay serial.
* **Automatic approvals** (§16.5): by default architect approves the roots itself after the
  harvest and records who approved what (digests) in `roots.lock` and the run log; after
  split work begins the roots never change and grades never drop. A run may opt into a
  person's sign-off (a signed commit, or the merge of a pull request on GitHub).
* **jvm2lean as a pinned, probed dependency** (`architect.lock`, `capabilities.json`):
  architect never changes jvm2lean. It probes the pinned checkout for each capability it
  needs; a gate whose capability is missing reports its obligation as unverified (G1) with
  the jvm2lean issue that would supply it. When an issue lands, move the pin.
* **jvm2lean's model, for G2** (`architect/model.py`, `harness/jvm2lean/`): once a run
  enables it (`architect evidence`, which `architect run` does where it can), every step
  converts the hybrid with jvm2lean's converter and runs the same cases architect checks a
  contract on twice: on HotSpot (JDK 25.0.2, the JDK the model is of, the way jvm2lean's
  harness runs a case) and in jvm2lean's model of the JVM (`jvmrun`). Outcomes are compared
  with jvm2lean's own rule (returned values, exceptions, the arguments afterwards, the
  standard streams), and the contract's oracle judges each case on the same JVM and class
  files, as architect's harness does (in a fresh class loader). The model costs about half a
  second a case, so it runs a fixed slice of each sample: up to `model_slice` admitted cases
  of each entry (default 10, chosen by the digest of the case id, recorded with every result;
  `architect evidence --model-slice N` raises it, never lowers it; 0 runs every case). A case
  the model has not finished in 300 s (a few cases spend all their work inside a handful of
  steps, such as a BigInteger power, which the fuel does not bound) is stopped and counts as
  inconclusive; this wall-clock bound is the one part of the gate that depends on the
  machine's speed, with a margin of about 600 times the typical case. An
  obligation whose
  every admitted case agrees is G2 on that sample; a case the model does not support, that
  depends on the environment, or that runs out of fuel leaves it G1, with the reason
  recorded. `scripts/setup-jvm2lean.sh` sets jvm2lean up at the pin (Linux x86_64; CI does).

## Re-designing your own repository: start here

This is the route for a legacy Java code base you want re-designed from the top down (`architect peel`, DESIGN.md §18.17). It has run to the end once, on one small
library, before its first and last steps were added: expect rough edges, and read "What this is not" in §18.17 before you rely on a result.

**You need:** Python 3.11+, a JDK 21 or later (`javac`, `javap`, `java`), network access to Maven Central (the analyzers are fetched on first use), and a coding agent
that can start sub-agents. Nothing is installed: run `python3 -m architect` from a checkout of this repository.

**Your repository has to offer,** for the module you want re-designed (one module per run):

* its sources in one directory, which compile alone at Java 8 language level (`javac --release 8`); newer language features are refused;
* its tests in one directory, JUnit 3 or 4 (not 5), of which at least one passes (`init` prints how many do; the others are not held against a re-design). Together with a probe the run writes first, a program that compares many inputs with the original, they hold the behaviour;
* the jars both need (any JUnit 4 version will do). architect does not read Maven or Gradle files; for Maven, `mvn dependency:copy-dependencies -DoutputDirectory=JARS` collects them.

**Steps** (the agent's side is [`skills/architect-peel/SKILL.md`](skills/architect-peel/SKILL.md); tell it to read that file first):

```sh
python3 -m architect peel RUN init --src MODULE/src/main/java --tests MODULE/src/test/java \
        --lib JARS/needed-by-the-code.jar ... --test-lib JARS/junit-4.13.2.jar --test-lib JARS/hamcrest-core-1.3.jar [--depth N]
python3 -m architect peel RUN next --json      # names the agents to spawn and the exact line for each
python3 -m architect peel RUN submit --model NAME --json    # reads their answers and decides; then `next` again, until `done`
python3 -m architect peel RUN status           # where it is
python3 -m architect peel RUN out NEW-DIR      # the re-designed sources
```

Set `ARCHITECT_CACHE` to a directory to share the downloaded analyzers and results between runs; otherwise they go under `RUN`. `RUN` is a new directory outside your repository; architect never writes into your repository. When `next` says `done`, `out` writes the
re-designed sources to a new directory: put them in place of your module's and run your own build. The run starts by rewriting the original in the agents' own hand and ends by comparing
the result with that, under two controls; `status` shows the verdict and whatever keeps it from counting. What is left after that is a clean-up of the analyzers' findings
(the goal is at most a quarter of the original's; `status` shows both numbers), for now with `architect gradual` ([`skills/architect-gradual/SKILL.md`](skills/architect-gradual/SKILL.md)), which starts Claude Code itself unless `ARCHITECT_AUTHOR` and `ARCHITECT_REVIEWER` name other programs.

**Limits today:** one module at a time; a layer of more than 25 files that refer to each other in a circle is opened as one piece, larger than anything tested; the reviewers'
majority decides the flow and is no evidence of a better design; the probe cannot see what it does not ask, so review the result before you rely on it; any model can be spawned, but what the studies here found about judging holds for the one they asked (`claude-opus-5-6`).

## The worked example

`examples/commons-lang3-replace/` is DESIGN.md §10: the six `StringUtils` search-and-replace
entries of Apache commons-lang3 3.22.0. It holds the run's inputs (boundary, evidence, root
statements R1 to R6 and their oracle) and, under `scripted/`, the creative steps written by
hand: a split of N0 into N1 to N3 with a direct witness for N3, a variant with a closed-world
adapter for N3 that the realizability gate rejects (§10.5), and the leaves for N1 and N2.

A second path shows the bottom correcting the top (§14). In `N0-propose-weak-ci`, N2 only
promises *some* match, not the first. Nothing can check that this contract is too weak for
N0, because composition needs Lean. So the split is frozen. The leaf `N2-implement-last-match`
meets that contract but breaks R3 and R4, and the end-to-end check rejects it. `architect
explain N2` traces the failing root calls and checks every call made at a node against
that node's own contract: N3's replace breaks its contract while every find call meets N2's,
so N3 relied on more than N2 promised, and the explanation is N2 and N3. The driving agent
climbs with that explanation (`--explanation auto`) and a `ban-contract` lesson for N2's
contract. The split is withdrawn and the lesson is kept at N0. The same split under new ids
is refused as a nogood. With one comment changed, it escapes the nogood, but it is refused
by the lesson, because N2's contract is banned by content. `N0-repropose` (first-match
contracts, new child ids N4 to N6) finishes the run. N4 and N6 reuse N1's and N3's contracts
verbatim, so they keep that work (§14.4), and only N5 needs a new leaf.

```sh
python3 -m architect demo            # the example end to end in a scratch directory (~20 s)
python3 -m architect demo --climb    # the variant with a too-weak contract and a climb (~60 s)
python3 -m architect capabilities    # what the pinned jvm2lean provides here
python3 -m unittest discover -s tests
scripts/setup-jvm2lean.sh && . ~/.cache/architect-jvm2lean/env.sh   # jvm2lean at the pin, for G2
python3 -m unittest tests.test_model -v                               # ... and the model gate's test
```

Requirements: Python 3.11+, a JDK (javac, javap; 21 or later), and network access to Maven
Central once (the pinned jars are cached in `.cache/`, checked by SHA-256).

## What it does not do yet

* **Lean.** Nothing is elaborated or proved: statements are sketches whose digests are
  pinned over their source (an interim for DESIGN.md §6.1's elaborated-term digest), and
  the sketches of the existing runs do not elaborate against jvm2lean's `JVM` library. The
  composition, contract and end-to-end proofs report "unavailable" with the jvm2lean issues
  they wait for (#1, #2, #3, #6, #8, #9, #10). So no grade is above G2.
* **The model gate's platform.** jvm2lean's own pipeline runs on macOS arm64; architect runs
  its model gate on Linux x86_64 with JDK 25.0.2: the converted program holds this JDK's own
  classes and HotSpot is this JDK, so both machines run the same class files, and the system
  is recorded with every result. The gate counts as available only on Linux x86_64, the
  system CI replays a run on, so every recorded result can be reproduced there. A case that reaches a native method the model has only for
  macOS is reported unsupported (G1), never approximated. architect's own HotSpot checks run
  on whatever JDK is installed; JDK evidence (E8) is only checked on the pinned JDK.
* The explanation of a counterexample is derived automatically (`architect explain`, §14.2),
  on HotSpot. The explanation of a failed proof needs Lean and is not. Nothing checks that
  the climb target's own contract allows the fix (§14.3 steps 2 and 3).
* §14.4 survival keeps work only when a contract is reused verbatim (N4 keeps N1's leaf in
  the climb demo). Proof repair for a contract that changed needs Lean and is not there.
* Lessons are enforced only for the kinds `ban-contract` and `same-child`. A contract banned
  by content escapes the ban if its Lean text is changed. The nogood has the same limit.
  Both kinds of repeat are bounded by the budget. The concern scan works on bytecode with
  javap, not on jvm2lean's converted program, so it sees what the JDK compiles, not what the
  model can run. No unpinned-observation characterisation (§5.1 step 4) or performance
  budget (§9.7) yet. Selection is top-down by depth then node id; the value
  estimates of §15.3 come later.
