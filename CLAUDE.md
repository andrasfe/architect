# Driving architect (for Claude Code and other coding agents)

architect re-architects a Java system top-down while root theorems stay frozen
(`DESIGN.md`). **You are the driving agent, but you do not decide the flow.** The
`architect` command line holds all state and says what the one legal next step is. You do
the creative steps (write contracts, glue, adapters, leaves, proofs) as files, and the
command line accepts or rejects them through deterministic gates.

## The loop

```sh
python3 -m architect --run <run-dir> next --json        # what to do now
#   ... do that step (below) ...
python3 -m architect --run <run-dir> submit <node> <step> --json
python3 -m architect --run <run-dir> run --json         # let it do what it can alone (harvest, replay)
```

Repeat until `next` says `done`, a human gate, or a budget stop. Read the exit code:

| exit | meaning | what you do |
|---|---|---|
| 0 | a step was done, or nothing is left | `next` again |
| 10 | a creative step is needed at a node | write it in `nodes/<id>/work/` (AGENTS.md), then `submit` |
| 11 | a human must sign something | stop; tell the person what `next` printed. Never sign for them |
| 12 | a node's budget is spent | stop; tell the person |
| 20 | a gate rejected your work (state unchanged) | read the reasons (`--json`, and `nodes/<id>/work/check.json`), fix, `submit` again |
| 1 | an error (tool missing, broken file) | report it; do not work around it |

`architect check <node>` runs the same gates as `submit` without changing anything: use it
while you iterate. `architect scan <node>` lists the concerns in the old code under a node
(shared state, reflection, effects, network) that a split has to account for. `architect status` shows the tree and grades; `architect capabilities`
shows which jvm2lean features this machine and pin have.

## Rules

* Write only under `nodes/<id>/work/` of the node you are working on. Everything else in a
  run directory is state (`*.lock`, `budget.json`, `lessons/`, `hybrids/`, `runlog.jsonl`,
  `nodes/*/records/`, frozen `nodes/*/{contract,glue,impl,leaf}/`) or a human's file
  (`run.json`, `boundary.json`, `downgrades.json`, `harvest/` once `roots.lock` exists). A hook blocks edits to
  them, and CI (`architect status --check`) rejects any change that did not come through
  `architect`.
* Never weaken a check to get a pass: no editing oracles, case specs or statements of
  frozen nodes, no `sorry`/`axiom`/`native_decide`. A grade is computed, never written.
* Unsupported is unverified. If a step needs a jvm2lean feature that is missing (`submit`
  says `unavailable` with issue links), report that; do not approximate it.
* Human gates (approving `roots.lock`, relaxing a statement, a grade downgrade, triage) are
  a person's signed commit touching only that file. `architect approve roots --by NAME`
  only prepares the file; the person commits it with `git commit -S`. A grade may only drop
  through an entry in `downgrades.json`, which is itself a human file. The unsigned test
  policy (`ARCHITECT_ALLOW_TEST_POLICY=1`) is for the demo and tests only; CI refuses it.
* Siblings of a frozen split are independent, and `next` lists all of them under `actions`.
  To hand one to a subagent: `architect assign <node> --worktree DIR` (the state must be
  committed). In DIR the subagent may write only under `nodes/<node>/work/` and iterates with
  `architect check <node>`. Back here, `architect submit <node> <step> --from DIR` takes the
  work and submits it. Submissions stay serial, in this checkout.
* When your leaf meets its own contract but `submit` rejects it at **end-to-end**, the
  contract above you was wrong (too weak, or a concern was split across siblings). Do not
  bend the leaf to pass. Climb instead: `architect climb <node> --explanation <nodes whose
  contracts the failure depends on> --lesson '{"kind": ..., "members": [...]}'`. architect
  computes how far up to go and withdraws that split. The lesson is kept, the split becomes a
  nogood, and one unit of budget is charged. A repeated lesson goes to a human.
  `architect demo --climb` shows the whole path.
* `architect revisit <node> --why TEXT` withdraws a frozen split because another one looks
  cheaper. It records no lesson, but the split becomes a nogood and the contract's small
  revisit budget is charged. Use it only when you have a concrete cheaper alternative.

## Developing architect itself

`python3 -m unittest discover -s tests` runs the unit tests and the worked example end to end
on HotSpot (about 30 s with a warm cache; it downloads the pinned commons-lang3 jars once).
`python3 -m architect demo` shows the example step by step.
