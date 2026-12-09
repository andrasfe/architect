# Did the architecture of Commons CLI measurably improve? An outside second opinion

architect grades its own work with its own measures. This report measures the same code with
established tools that are not part of architect, on four designs:

| design | what it is | top-level classes | physical lines |
|---|---|---:|---:|
| **v14** | Apache Commons CLI 1.4 as released (sources jar from Maven Central, checksum verified) | 22 | 6,268 |
| **A** | the architect run, assembled (`architect --run runs/commons-cli assemble`) | 32 | 5,985 |
| **B** | the clean tree before the design rounds (`refactored/commons-cli` at a4221ac, PR 58) | 25 | 5,875 |
| **final** | `refactored/commons-cli` now, after the design rounds (PR 61) | 25 | 5,955 |

Only main sources are measured, tests are not. Every number below is in [TABLES.md](TABLES.md)
(generated) and [results.json](results.json); `run.sh` reproduces them from scratch in about two
minutes. Two complete runs gave identical results. `results.json` records the commit, the JDK and
every tool version that produced it.

## Bottom line

**Yes, but the improvement is mostly inside methods, not in how the classes are divided.** On
every tool, the code is simpler to read method by method and carries fewer quality findings. At
the level of classes and their dependencies, the final design is about the same as 1.4: the typical
class got a little smaller, the largest one did not, and the classes depend on each other a little
more.

| | measure (tool) | 1.4 | final | change |
|---|---|---:|---:|---|
| better | worst method, cyclomatic complexity (Checkstyle) | 15 | 10 | -33% |
| better | methods with cyclomatic complexity above 10 (Checkstyle) | 9 | 0 | all gone |
| better | worst method, NPath (number of paths; Checkstyle) | 774 | 36 | -95% |
| better | longest method, statements (Checkstyle NCSS) | 47 | 26 | -45% |
| better | cognitive complexity, total (SonarQube) | 481 | 387 | -20% |
| better | issues found by SonarQube (broadest built-in rule set) | 55 | 36 | -35% |
| better | SonarQube technical debt (estimated minutes to fix) | 603 | 408 | -32% |
| better | PMD design-rule findings | 65 | 34 | -48% |
| better | copy-pasted tokens (PMD CPD) | 232 | 83 | -64% |
| better | worst class fan-out (Checkstyle) | 12 | 8 | -33% |
| better | median class size, WMC (CK) | 13 | 11 | -15% |
| better | classes PMD calls a `GodClass` | 4 | 2 | -50% |
| same | median class coupling, CBO (CK) | 3 | 3 | |
| same | worst class size, WMC (CK): `HelpFormatter` | 104 | 105 | |
| same | propagation cost (MacCormack, jdeps graph) and NCCD (Lakos) | 33.5% / 1.97 | 32.3% / 2.08 | small moves in opposite directions |
| same | cohesion, mean TCC (CK; higher is better) | 0.33 | 0.31 | -5% |
| same | dependency cycles (jdeps): `OptionGroup` and `AlreadySelectedException` | 1 | 1 | |
| same | SonarQube maintainability rating | A | A | already the best grade |
| same | SpotBugs findings | 35 | 32 | -9%, mostly API-bound |
| worse | class-to-class dependencies (jdeps) | 61 | 75 | +23% |
| worse | coupling of the most coupled class, CBO (CK): `DefaultParser` | 11 | 12 | +9% |
| worse | response set of `HelpFormatter`, RFC (CK; now the highest of any class) | 65 | 73 | +12% |
| worse | methods, constructors and initializers (Checkstyle) | 256 | 279 | +9% |

## What the numbers say

**Where it improved.** The tangled methods of 1.4 are gone. 1.4 had nine methods above
cyclomatic complexity 10 and three with more than 200 paths; final has none of either. The worst
method went from 774 paths to 36. SonarQube's cognitive-complexity findings (S3776) fell from 7
to 0, PMD's from 7 to 0, and deeply nested ifs from 7 to 0. Duplicated code fell by two thirds.
These are the changes the design rounds aimed at, and outside tools confirm them.

**Where it did not move.** Two of the big classes of 1.4 are still big. `HelpFormatter` (WMC 104
to 105) and `Option` (83 to 81) are unchanged in size. PMD's `GodClass` finding is gone from
`DefaultParser` and `PatternOptionBuilder` (4 classes to 2) but stays on the other two, and
`TooManyMethods` stays on eight classes, as in 1.4. The one dependency cycle is still there.
Most of this is forced: the public and protected API of 1.4 is frozen (every public method,
public field and overridable hook must stay, and stay on the same class), so a class with 40
public methods keeps 40 methods. Almost all remaining SonarQube, PMD and SpotBugs findings are of
that kind (public mutable fields, deprecated `OptionBuilder`, exceptions in signatures).

**Where it got worse.** `DefaultParser` shrank by a third (WMC 99 to 67, RFC 67 to 56), but it did
so by handing work to three new helper classes: `Tokens`, used by `DefaultParser` alone, and
`Required` and `Defaults`, shared with the old `Parser`. That adds class-to-class dependencies
(61 to 75) and leaves `DefaultParser`, already the most coupled class in 1.4, one dependency more
(CBO 11 to 12). `HelpFormatter` gained private helper methods, so its response set grew (RFC 65
to 73) and it is now the class with the most methods reachable from it. Splitting methods also adds methods (256 to 279). This is the usual
trade: lower complexity inside, more connections outside. The rounds measured the first and not
the second.

**A surprise on the run's own design (A).** The design round 1 rejected, A, is the best of the
four at the class level: its biggest class has WMC 79 against 105 in final, and only 25.5% of
classes are reachable from a typical class (propagation cost) against 32.3%. It paid for that with
more total complexity (CC 665 against 581), 90 dependencies, and 14 SpotBugs findings about
fields that are kept for the API but no longer written or read (one of them a possible null
dereference). architect's numbers in round 1 did not see that
class-level advantage, because none of them measures how evenly the work is spread over classes.

**Limits of this comparison.** Commons CLI is a single package, so package-level architecture
measures (JDepend's instability, abstractness and distance from the main sequence; layering
between packages) have nothing to measure. Class-level CK figures (medians, means) are over
top-level classes; nested classes and interfaces are folded out. Small counts (one cycle, two clones) differ by one or two items;
treat those as equal in practice. Tool rule sets change between versions, so findings counts are
comparable only at the pinned versions in `run.sh`.

## Tools and licences

| tool | version | licence | what it measured | added to architect? |
|---|---|---|---|---|
| SonarQube Community Build | 26.12 (Java analyzer 9.0) | server LGPL-3.0; Java analyzer Sonar Source-Available License v1 (not open source) | issues, technical debt, cognitive complexity, duplication | no: run once, in docker |
| SonarScanner CLI | 8.5 | LGPL-3.0 | sends the code to the server | no |
| PMD (with CPD) | 7.30.0 | BSD-style | design rules, clones | no |
| Checkstyle | 14.5.0 | LGPL-2.1-or-later | cyclomatic, NPath, NCSS, fan-out, data abstraction coupling | no |
| SpotBugs | 4.10.5 | LGPL-2.1 | bug patterns on the bytecode | no |
| CK (Aniche) | 0.7.0 | Apache-2.0, but needs Eclipse JDT (EPL-2.0) | CBO, RFC, WMC, LCOM per class | no |
| jdeps | JDK 21 | GPL-2.0 with Classpath Exception (part of the JDK, like the `javap` architect already uses) | class dependency graph | no |

None of these passes the MIT/Apache-2.0 rule for something added to architect, so all of them
were run once, from `run.sh`, outside architect. Tried and not usable here: DesigniteJava (design
and architecture smells) because this environment's network blocks its download; JDepend because
there is only one package; Error Prone was left out because it finds bugs, not design problems.

## Which of these could be a bar for every refactoring step

Requirements for a per-step bar: deterministic (same code, same number), fast (seconds), hard to
game, and inside the licence rule. The outside tools are deterministic (two runs, identical) and
take about 10 seconds per design without SonarQube, but they fail the licence rule and their rule
sets drift between versions. So the proposal is to reimplement the few measures that carried the
signal, as architect code with no new dependency, and keep the outside tools as a periodic
second opinion.

What architect already measures: cyclomatic complexity from the bytecode (it counts each
`switch` case, so 1.4's worst method scores 31 there and 15 in Checkstyle), live complexity,
per-entry cost and footprint, median WMC, CBO, RFC, LCOM, LCOM4, clones, class cycles and bypassed
hooks. Proposed additions:

1. **NPath per method** (worst value, and count above 200). It moved the most (774 to 36) and
   catches nested branching that cyclomatic complexity undercounts.
2. **Cognitive complexity per method** (SonarSource publishes the definition). It weighs nesting,
   which is what made 1.4's parser methods hard to read.
3. **Longest method in statements.**
4. **Dependency totals on the class graph architect already builds**: number of class-to-class
   dependencies, propagation cost and NCCD. These are the counterweight the rounds lacked: a step
   that lowers method complexity by adding coupling should show the cost, so it can be weighed.
5. **Worst-class WMC and RFC** as budgets, not only the median. Today a god class can grow (final's
   `HelpFormatter` RFC went 65 to 73) without any goal noticing.

Items 1 to 3 need the source structure; the JDK's own compiler tree API (`com.sun.source`) gives
it with no new dependency. Items 4 and 5 reuse what `architect/architecture.py` already computes.
The outside tools stay useful as a CI report on finished trees, not as a gate: `run.sh` once per
tree, with TABLES.md attached.

## How much work is left

The measurement itself is done for all four designs. Not measured: the 20 intermediate states of
the design rounds (between B and final); adding them is cheap if wanted. The per-step bar above is
a proposal for architect's method, not yet code.
