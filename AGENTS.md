# The creative steps: what to write, and what the gates check

New to architect? [`skills/architect/SKILL.md`](skills/architect/SKILL.md) walks through a whole run.
This file is the reference for each step.

Each step is done in `nodes/<id>/work/` of a node `architect next` names, and finished with
`architect submit <id> <step>`. `next` lists every open node that may be worked on now
(`actions`), each with its contract, lessons, nogoods and concern scan. On success the work becomes a record under
`nodes/<id>/records/<key>/` (the key hashes everything the step was given), and the state
advances. A record is replayed on later runs instead of asking again; the gates are re-run
on it every time. The examples in `examples/commons-lang3-replace/scripted/` are complete
instances of each step.

## propose: split an open node (`proposal.json` with `"kind": "split"`)

```json
{
  "kind": "split",
  "rationale": "why this cut",
  "glue": {
    "sources": ["glue/ReplaceApi.java", "glue/Matcher.java"],
    "classes": ["org.apache.commons.lang3.ReplaceApi", "org.apache.commons.lang3.Matcher"],
    "rewrites": {"org.apache.commons.lang3.StringUtils": {"<exact method header>": "<new body>"}}
  },
  "children": {
    "N1": {
      "interface": ["owner.method(descriptor)ret"],
      "owns": ["concerns this child owns (checked against lessons)"],
      "fresh": false,
      "concerns": ["concerns this child shares with a sibling and states in its contract (see `architect scan`)"],
      "contract": {"lean": "contracts/FindCS.lean", "depends": ["contracts/Find.lean", "harvest/lean/Replace.lean"],
                   "cases": "contracts/find_cs.cases.json"},
      "witness": {"kind": "adapter | direct | old", "sources": ["witness/CsMatcher.java"],
                  "classes": ["org.apache.commons.lang3.CsMatcher"]}
    }
  },
  "oracle": {"sources": ["contracts/ChildOracle.java"], "class": "org.apache.commons.lang3.ChildOracle"}
}
```

Gates, in order (the first failure is reported):

1. **lessons**: no split already withdrawn at this contract (a nogood, from a climb or a
   revisit, recognised by content even under new child ids); `same-child` lessons of this contract and its ancestors respected.
2. **syntax**: child ids are new; each child contract mentions no old internal class
   (only boundary types and the types of its own interface, DESIGN.md §3.8).
3. **forbid**: no `sorry`, `axiom`, `native_decide` or relatives in any Lean file.
4. **build**: the hybrid this split produces (glue + witnesses + the rest of the old code)
   compiles with `javac`.
5. **glue**: the glue's bytecode refers only to the JDK, its own classes, its children's
   interface types and classes, and the boundary's exception types (`boundary.json`
   `exceptions`, which any node may throw). No old code (DESIGN.md §5.2).
6. **concerns**: the concern scan (§14.6) of the old code each child's witness reaches:
   shared static state (non-final fields, and final ones holding a mutable object), locks,
   reflection, threads, native code, environment (system properties, clock, default locale
   and time zone, randomness), files and standard streams, processes, network, serialization.
   Concerns name the resource, so a reader and a writer of the same one collide. A concern two or more children reach
   must be listed under `"concerns"` by every one of them (and said in their contracts), or
   the split is rejected. A child that reaches network code is graded G1 (unverified):
   jvm2lean cannot prove socket I/O today (gap G-9, jvm2lean#14).
7. **composition**: a Lean proof that the child contracts imply this node's contract,
   children abstract (§5.3). Unavailable until jvm2lean has the capabilities; then G1.
8. **realizability**: each witness meets its child contract on HotSpot, on the cases its
   case spec generates, through the oracle (§5.4). Every entry needs at least one case that
   meets the precondition (vacuity, §7.2). A `direct` witness must also pass the leaf shape
   check (no old code).
9. **end-to-end**: on the new hybrid, every root check holds on HotSpot and every boundary
   call behaves as in the original, compared through observers only (§5.6).
10. **architecture** (DESIGN.md §16.10; checked right after **glue**), on the new hybrid read from its bytecode:
   *layering* (a node's new classes are used only by itself, its parent's glue, and nodes
   whose interface names them as a type: siblings never use each other's code);
   *node-cycles* (no two nodes' new code depends on each other both ways); *package-cycles*
   (no package cycle the original lacks); and the *ratchet*: when this step replaces new code
   (a leaf replacing an adapter), no boundary entry that ran it may get costlier (cyclomatic
   complexity of everything it may run) or touch more classes than before this step. To fix a rejection, move the shared
   code into the node that owns it, put a type both need into the parent's interface, or
   simplify the code the entry now runs. `architect metrics` shows where the run stands.

**Keep finished work (DESIGN.md §14.4).** After a climb, `architect next` lists under
`reusable` the withdrawn leaves and splits below the node, with their contract files. A child
whose contract reuses one of them verbatim (node ids in the text do not matter) and has the
same interface inherits that work: its leaf, or its whole subtree. The inherited code still
passes this split's gates, and every split that comes back is checked against the nogoods
and lessons at its new place; if one fails, the rejection says so. Set `"fresh": true` on a child to refuse the inheritance.

## implement: a leaf for an open node (`proposal.json` with `"kind": "leaf"`)

```json
{"kind": "leaf", "rationale": "...", "sources": ["CsMatcher.java"], "classes": ["org.apache.commons.lang3.CsMatcher"]}
```

The classes replace the node's witness under the same names. Gates: **build**,
**leaf-shape** (only the JDK, its own classes, its interface types and the boundary's
exception types: calling old code makes it an adapter, not a leaf), **architecture** (as
above: a leaf that replaces an adapter may not make an entry costlier than the adapter and the
old code behind it were), **contract** (the node's frozen oracle on HotSpot),
**end-to-end** (as above), and the **ratchet** (the node's grade may not drop).

**In-place leaf (DESIGN.md §17.12).** A leaf's sources may be whole classes of the original
(same file names and packages, for example `DefaultParser.java`). The node then owns those classes
and may change them freely inside. It must keep every public and protected member, the class's
supertypes, what other code of the program uses, and the bytecode of boundary entries that belong
to other nodes. Prefer this to extraction when the design you want edits the original classes:
it adds no indirection and keeps hooks where they were. List every class the files produce under
`classes`; `check` shows the owned ones under `leaf_shape.owns`.

**Calling refactored code: settled entries (DESIGN.md §5.2a).** A leaf, a `direct` witness and
glue may call a static boundary entry that another part of the tree has finished, such as
`FastMath.exp` once FastMath's split and its leaves are frozen, instead of copying its code.
`architect next` lists them under `callable` (entry and the node that settles it). Call them
like any static method; do not copy their tables or algorithms. The gate checks on the class
files that the entry's code in the hybrid is all new (otherwise: `calls X, which a leaf may
not use (...)` with the reason), and records the use. Your node's grade is then capped by the
entry's grade, and the entry's subtree cannot be withdrawn while you use it. Instance methods
of other boundary types are not callable this way yet.

## grow: add a wave to the run (`wave.json`, then `architect grow <dir>`)

A wave widens the system's boundary by a group of entries and states what they must do. Write
it in any directory (in this repository, `examples/<run>/waves/W<n>/`) and run
`architect --run <run> grow <dir>`. Paths in `wave.json` are relative to the wave directory,
except `depends` entries that start with `harvest/` (shared Lean definitions of the run).

```json
{
  "name": "W1",
  "boundary": {"entries": ["owner.method(desc)ret"], "types": ["fully.qualified.Type"],
               "observers": [], "exceptions": []},
  "group": {"oracle_class": "examples.math3.w1.CheckedOracle", "cases": "cases.json"},
  "roots": {"R11": {"lean": "statements/R11.lean", "depends": ["harvest/lean/Fraction.lean", "lean/Checked.lean"],
                    "entries": ["..."], "evidence": ["E101"], "oracle_sources": ["oracle/.../CheckedOracle.java"]}},
  "evidence": [{"id": "E101", "kind": "javadoc", "source": "main", "file": "...", "lines": [39, 48], "quote": "..."}],
  "observations": {"what this wave pins and leaves free": {"value": "pinned: ..."}}
}
```

Rules, checked by `grow` (nothing changes if one fails):

* Additions only: new entries, types, exceptions; an observer only for a type this wave adds;
  new root ids, evidence ids and observation keys.
* Each new root constrains only this wave's entries, and every new entry has a root.
* The new roots hold on the original program (decided on HotSpot, as in the harvest), and
  on the current hybrid, where every root still holds and nothing differs from the original.
  A root that the original refutes is a wrong statement: fix it in the wave and grow again.

The new roots become the contract of a new open child of N0, which `next` then lists.

Start a wave with `architect scaffold DIR --classes C1,C2 --name W<n> --root <next R> --evidence
<next E>`. It writes the entries, types, exceptions, Javadoc evidence and root skeletons; you
write the statements, oracle and cases (hints per entry in `scaffold.json`).

## plans: choose the design before you build it (`architect plans`, DESIGN.md §18.14)

A run's first target needs a design that was chosen among several. Right after the harvest:

1. `architect plans` puts likely later changes on file (the owner's from `run.json`, or six that a fresh reader of the original writes).
2. Write three to five plans, one JSON file each, outside the run directory:

```json
{
  "idea": "what is wrong with the original's design and how this one cures it (20 words or more)",
  "classes": {"org.x.Token": "reads one token against the options", "org.x.Help": "lays out help text"},
  "modules": {"parse": {"classes": ["org.x.*Parser", "org.x.Token"]}},
  "keep_old": ["org.x.OptionBuilder"]
}
```

   `classes` names every class that is new or gets another job, with that job. `modules` and `keep_old` are optional and read as in the target. Make the plans really different: another place for the knowledge that is
   written twice, another cut of the class with too many jobs, or no new layer at all. If you can start subagents, let each write one from the original alone, without seeing the others.
3. `architect plans A.json B.json C.json` starts three fresh judges, who see letters instead of names, and chooses one by majority.
4. Build that one whole. The target takes its `modules` and `keep_old` (leave them out and they are filled in). Do not merge in parts of the others. Read what the judges name as its weakest point.

The same plans are never judged twice. If the chosen one cannot be built, add a new plan and compare all of them again, before you adopt a target. `architect audit` shows which of the plan's classes the code has; no goal counts it.

## target: the design the run must reach (`architect target FILE`, DESIGN.md §17)

Write it once, after the plans, before the first split. It states the chosen design. Everything in it is then checked by code.

```json
{
  "_doc": "why this design",
  "modules": {"model": {"classes": ["org.x.Option*", "org.x.Names"]},
              "parse": {"classes": ["org.x.*Parser", "org.x.Tokens"], "may_use": ["model"]}},
  "budgets": {"live_cc": 600, "classes": 24, "max_cc": 15},
  "keep_old": ["org.x.OptionBuilder"],
  "drop_api": {"org.x.Parser.processOption(Ljava/lang/String;Ljava/util/ListIterator;)V": "protected hook of a deprecated parser"},
  "unbound": {"org.x.*Exception.<init>*": "made by the parsers; observed through getMessage"},
  "rounds": 6
}
```

Unlisted budgets take their defaults: no worse than the original for `live_cc`, `max_cc` and
`lcom4_over_1`, and 0 for forwarders, clone groups, old live code, costlier entries, removed or
unbound API, module violations, thin entries and free-heavy entries. `architect audit` shows each
goal now. A later target may only be stricter.

A new target is held to the sixth edition of the rules (`"rules": 6` and `"analyzer_share"`, written for you; DESIGN.md §18.9, §18.12 to §18.14).
There the analyzers and the panel decide what good design is, the original is the measure of the analyzers, and the re-design has to be much better
than it. architect's own counts (complexity, method length, forwarders, clones, entry costs, cohesion,
coupling) are shown but hold you to nothing unless you set a budget: do not bend a design to lower one. Behaviour, the published API,
the saved form, your `modules` and leftover old code are held as before. Give a `live_cc` budget in decisions, if you set one. A run
started under older rules keeps them; notes below on what gate target refuses apply to a count only if it has a budget.

* **Right after the harvest,** run `architect adequacy`. Each survivor is a mutant of the original
  that no root case notices: add a case that tells it apart (in a wave) unless the change is
  unobservable on purpose, such as a different exception message.
* **Before a split,** run `architect candidates <node>`. It lists the kernel (code most entries
  run), clusters of entries that run the same code, the static state each cluster shares, and
  clone groups. Pick among these and name the children. Give each clone group, and each piece of
  shared state, one home.
* **Gate target** rejects a split or leaf that makes a goal worse: a met goal that is no longer
  met, or an unmet goal that moves further from its budget. Read the goal and the examples it
  names.
* **The bar includes source and class-graph measures** (DESIGN.md §17.14): worst NPath, worst
  and total cognitive complexity, longest method, class-to-class dependencies, propagation cost,
  and the worst class's WMC and RFC, none worse than the original by default. An extraction that
  splits methods but adds dependencies shows up here; prefer in-place leaves when it does.
* **When `next` says `improve`,** start one round toward one unmet goal, then propose again.
  * `architect reopen <leaf> --goal G` lets you implement the leaf again, or split it.
  * `architect revisit <node> --goal G --why TEXT` withdraws a split, so you can propose a deeper
    or different one.
  * A goal about the API or about thin specifications needs a wave instead (`grow`).
  * Have an independent reviewer read each accepted round. If it judges the change to game the
    numbers (an arbitrary split of a flat dispatch, a loop over a new array that only hides
    branches), run `architect reopen <leaf> --veto WHY`: that code may not come back at this
    contract, and the next step is measured against the round's start (DESIGN.md §17.13).
  * A method whose complexity is inherent can be exempted in the FIRST target, by its exact name
    and with a reason (`exempt`); later targets may not add exemptions.
* **When `next` says `plateau`,** two rounds in a row gained nothing, or the rounds ran out.
  Report the unmet goals and stop.
* **Good design is a goal** (DESIGN.md §18). Every new target gets `design_check`: no rule of an outside analyzer
  (PMD with its copy-paste detector, SpotBugs, Checkstyle) may find more on the clean tree than it finds in the original, at most a
  quarter of the original's findings may be left, and a panel of three reviewers must accept the design. You may not turn it off.
  * **The ground rules** (DESIGN.md §18.12, §18.13). Behaviour, API and saved form come before any finding. What a rule finds beyond the
    original is due (goal `analyzer_findings`): fix it, or have the panel except it for a reason that can be checked. Of the findings
    the original has, at most a quarter is left (goal `analyzer_share`): fix the others in the code. Which ones go is your design
    decision; no exception lowers the count. Never silence a tool: a suppression counts as a finding, and a rename, wrapper or forwarder
    that only gets under a count is what the panel rejects. `architect audit` names the rules that are over and those with the most left.
  * **The share is the owner's number.** `"analyzer_share"` in your target may be smaller than the run's, never larger. If the system
    cannot reach it, stop and report what is left and why: only the owner states another share, in `run.json` before the harvest.
  * A step may add a finding (under editions 1 and 2 gate target rejects that), but the run is not done, and no panel sits, until
    nothing is over. Write new code clean from the start:
    `final` parameters, complete Javadoc, no magic numbers, no reassigned parameters, private fields.
  * Classes you leave alone on purpose belong in `keep_old` of the FIRST target; they are not judged.
* **Read the design feedback of every `check`** (DESIGN.md §18.10). `check` and `submit` print, also when a gate refuses the draft, which
  analyzer findings are new, gone or moved since the step before, and where. A new finding does not refuse the step; `architect audit` says what has to be gone before the run ends. Below that come **design pointers**: so far one, a class that
  was immutable in the original and is not any more. A pointer is a question. Answer it for yourself; if the code is right as it is, leave it. No goal
  counts pointers. A suppression hides a finding and fixes nothing.
* **When `next` says `review`,** run `architect review`. It starts the reviewers itself: never write a
  review, score or vote yourself, and never address reviewers in comments.
  * An in-place leaf may change or drop classes that neither users nor code outside its files can see (§18.7). The original's
    own tests may still use them: run those tests on your draft before you submit, `check-tree` only does so at the end.
  * In a run under the second edition an entry may cost up to `entry_growth` (10%) more decisions than in the original, rounded up. A design that keeps an invariant
    in one constructor is worth a few more calls: do not give up `final` fields or validation to save methods.
  * In a run under the first edition, splitting a class up is not held against you either (§18.5): an entry may touch more classes if the step makes
    them or the original's entry ran them, and `class_deps` allows for classes the original did not have, while
    `propagation_cost` is within the original's value and no entry is costlier. An entry's cost may rise
    only up to the original's, and only if all entries together cost no more than before the step.
  * A rule that finds more than in the original, where the API, the behaviour or the original's test suite rules a fix out:
    `architect review --list FILE` writes the findings that may be the new ones. Give as many of them as are due a reason that names the
    member, the behaviour or the test, delete the other keys, then `architect review --exceptions FILE`.
    Three voters check each reason against the code and the original. "Too much work", "the tool is wrong" and "the design is better
    this way" are refused. A finding within the original's count gets no exception, because it needs none.
  * Rejected? `next` says `improve` and lists what is open. Fix the design in a round
    (`reopen <leaf> --goal design_panel`). The same code never gets a second panel.
* **When `next` says `done`,** run `architect assemble OUT` to write the clean standalone tree
  (dead code pruned, reproducible with `assemble OUT --check`), then `architect check-tree OUT`.
  It runs every root case on the tree against the original and fails on removed API, bypassed
  overridable hooks, or leftover dead code. A failure there means another improvement round.
* **The target holds the tree to more** (DESIGN.md §17.11): the original's own suite (pin its
  framework jars under `test_libs`), perturbed root cases on entries that reach changed code
  (`differential_seeds`), and `min_kill` / `min_oracle_kill` for the roots. Write `unsupported`
  (usage the tree promises nothing about, with reasons) in the FIRST target: later ones may not
  add to it. `check-tree OUT --target FILE` tries a stricter target without adopting it.
* **check-tree also plants bugs** in the tree's own changed code (`negative_control`, default 3)
  and fails if none is caught: a check that cannot fail proves nothing.
* **check-tree replays real use** (DESIGN.md §17.15): the calls the original's tests make at the
  boundary, recorded under the debugger and replayed on both versions; each again on the same
  objects; and perturbed. It reports which lines and branch outcomes of the tree the checks run.
  Set `tree_mutants` (and `min_tree_kill`, `min_line_coverage`, `min_branch_coverage`) to mutate
  the tree's own changed code and hold it to a score. A survivor or an uncovered line is a case to
  add in a wave, never evidence of dead code.
* **Child cases.** `architect children <node>` records the calls a split's glue makes at its
  children while the root cases run and checks each against the child's contract. A target with
  `child_cases: true` makes it a gate at every split and leaf. A rejection names the calls: fix
  the glue, or write a child contract that covers how it is used.
* **Recorded roots.** For classes whose behaviour the original's tests describe best, write the
  wave with `architect scaffold DIR --classes C,... --recorded --name W<n>` (DESIGN.md §17.17):
  the new entries the tests call, with those calls as the root's cases, pinned to the original.
  It needs nothing written by hand. `grow` it like any wave; it extends only new entries.
* **Give the tree its tests.** `architect tests OUT` writes the run's root cases and every
  leaf's contract cases into `OUT/src/test-contracts` as plain JUnit 4 tests with a Java 8 runner
  (DESIGN.md §17.16). It refuses a tree that fails a case. `tests OUT --check` fails when they are
  stale, so regenerate them; never edit them.
* **Then `architect report OUT`.** It writes `REPORT.md` and `report.json` into the tree. Cite them
  for every number and every claim about tests, mutants and metrics; never type a number by hand.
  `report OUT --check` fails when they are stale. Never call a surviving mutant equivalent without
  a case or a per-mutant argument; `architect adequacy --probe 3` tells many of them apart.

## prove, formalise

Both need Lean and jvm2lean features that are not there yet (`architect capabilities`).
`submit` reports them as unavailable with the jvm2lean issues that would supply them. The
root statements of the example were formalised by hand (`harvest/`), with evidence that the
harvest gate checks quote by quote.

## Writing contracts and oracles

* A contract is a Lean statement (DESIGN.md §3) and an executable mirror of it: a Java
  `architect.harness.Oracle`. The oracle's `admits` is the precondition: a case it does not
  admit is not run, because a contract promises nothing outside it, not even termination.
  `check` returns null when the observed outcome satisfies the postcondition.
* The case spec (`*.cases.json`) gives the domain: an alphabet and maximum length for
  strings (`str` may be null, `str!` may not), a list of ints (`int`) and of longs
  (`long`, domain `longs`), receivers for instance
  entries (`F<class>#<static field>`), and `{"one_of": [...]}` for a choice such as
  `X<name>`, an object the oracle provides (for a higher-order contract, a matcher the old
  code never saw).
* Both the Lean statement and the oracle are digest-pinned when the split is frozen.
