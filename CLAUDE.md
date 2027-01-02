# Driving architect (for Claude Code and other coding agents)

The goal is a *good* re-design, not only a safe one, and one that is much better than the original: no rule of an outside
code analyzer finds more than in the original, at most a quarter of the original's findings is left, and a panel of three
reviewers accepts the design (DESIGN.md §18, ground rules in §18.12 and §18.13). For a walk
through a whole run, read [`skills/architect/SKILL.md`](skills/architect/SKILL.md).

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

Repeat until `next` says `done` or a budget stop. The default flow is fully automatic:
architect approves the roots itself (`run` does it right after the harvest) and records who
approved what in `roots.lock` and `runlog.jsonl`; nobody signs anything. Read the exit code:

| exit | meaning | what you do |
|---|---|---|
| 0 | a step was done, or nothing is left | `next` again |
| 10 | a creative step is needed at a node, or `improve`: the target's goals are not met yet | write it in `nodes/<id>/work/` (AGENTS.md), then `submit`; for `improve`, start a round (`reopen` a leaf or `revisit --goal` a split, AGENTS.md); for `review`, run `architect review` |
| 11 | only on a run that opted into a person's sign-off (`human_gate` in `run.json`) | stop; tell the person what `next` printed. Never sign for them |
| 12 | a node's budget is spent, or `plateau`: improvement rounds stopped paying off | stop; report what the run reached and the unmet goals |
| 20 | a gate rejected your work (state unchanged) | read the reasons (`--json`, and `nodes/<id>/work/check.json`), fix, `submit` again |
| 1 | an error (tool missing, broken file, roots changed after split work began) | report it; do not work around it. A run that uses jvm2lean's model on a machine without it: run `scripts/setup-jvm2lean.sh` and `. ~/.cache/architect-jvm2lean/env.sh` |

To widen the system, write a wave and run `architect grow <wave-dir>` (AGENTS.md): it adds
boundary entries and root statements, and a new open node for them. Never edit
`boundary.json` or `harvest/` by hand.

jvm2lean's model gate (G2) is part of every step once a run uses it: `architect evidence`
(done by `run` wherever `architect capabilities` says the model gate runs) enables it and
raises grades in place; it never lowers one. Set it up with `scripts/setup-jvm2lean.sh`.

`architect check <node>` runs the same gates as `submit` without changing anything: use it
while you iterate. `architect scan <node>` lists the concerns in the old code under a node
(shared state, reflection, effects, network) that a split has to account for.
`architect explain <node>` locates the contract an end-to-end failure points to.
`architect plans` compares three to five designs on paper right after the harvest and chooses one (DESIGN.md §18.14, AGENTS.md).
`architect target FILE` adopts the run's target design (modules, budgets; DESIGN.md §17): write
one for the chosen plan. From then on gate **target** holds every step to it, and the run is
done only when its goals are met. `architect audit` shows every goal; `architect candidates <node>`
computes what a split of a node is chosen from (entry clusters, shared code and state, clones).
Once `done`, `architect assemble OUT` writes the clean standalone tree and `architect check-tree OUT`
checks it against the original (the original's suite, perturbed cases, root adequacy);
`architect report OUT` writes the numbers a tree's docs may cite. check-tree also replays the calls
the original's tests make, measures the tree's coverage and, with `tree_mutants`, mutates it;
`architect children <node>` checks the calls a split's glue really makes at its children
(DESIGN.md §17.15). `architect tests OUT` writes the run's root and leaf-contract cases into the
tree as its own JUnit tests (§17.16).
`architect adequacy` runs seeded mutants of the original against the root cases and reports
which ones the roots miss (read-only): add cases or tighten oracles where they survive.
`architect scaffold DIR --classes ...` writes the mechanical part of a new wave; with `--recorded`
it writes a whole wave whose root's cases are the calls the original's tests make (§17.17).
`architect status` shows the tree and grades; `architect capabilities` shows which jvm2lean
features this machine and pin have. `architect metrics` reports the architecture rules and the
CK metrics of the current hybrid against the original (CI attaches it to every pull request);
the same rules (and, in runs begun before the third edition of the rules, DESIGN.md §18.9, a ratchet that new structure never gets costlier) are a gate of every
`submit` (AGENTS.md, gate **architecture**).

## Rules

* Write only under `nodes/<id>/work/` of the node you are working on. Everything else in a
  run directory is state (`*.lock`, `budget.json`, `lessons/`, `hybrids/`, `plans/`, `reviews/`, `runlog.jsonl`,
  `nodes/*/records/`, frozen `nodes/*/{contract,glue,impl,leaf}/`) or a setup file
  (`run.json`, `boundary.json`, `downgrades.json`, `harvest/` once `roots.lock` exists). A hook blocks edits to
  them, and CI (`architect status --check`) rejects any change that did not come through
  `architect`.
* Never weaken a check to get a pass: no editing oracles, case specs or statements of
  frozen nodes, no `sorry`/`axiom`/`native_decide`. A grade is computed, never written.
* Never review your own design. `architect review` starts the reviewers and writes `reviews/`; do not
  write or edit a review, do not steer reviewers through comments in the code, and ask for an
  exception only for a finding the API, the behaviour or the original's test suite really forces.
* Unsupported is unverified. If a step needs a jvm2lean feature that is missing (`submit`
  says `unavailable` with issue links), report that; do not approximate it.
* Approvals are automatic by default. Never hand-write an approval: CI's full replay
  re-derives every approval from the inputs and rejects one it cannot reproduce. Once split work has begun, the roots never change (no relaxation,
  no re-approval) and a grade never drops (a step that would lower one is rejected); if the
  roots must change, that is a new run. A repeated climb is refused: find another split or
  another lesson. Only a run that opted into a person's sign-off (`"human_gate":
  "signed-commit"` or `"github-merge"`, set by the person's own signed commit) waits for a
  person; there `architect approve roots --by NAME` only prepares the file, you never sign
  for them, and **you never merge a pull request that touches a human-gate file**.
* Siblings of a frozen split are independent, and `next` lists all of them under `actions`.
  To hand one to a subagent: `architect assign <node> --worktree DIR` (the state must be
  committed). In DIR the subagent may write only under `nodes/<node>/work/` and iterates with
  `architect check <node>`. Back here, `architect submit <node> <step> --from DIR` takes the
  work and submits it. Submissions stay serial, in this checkout.
* A climb cannot be undone: it withdraws a split, makes it a permanent nogood, and
  uses budget. Climb only when you have shown that the contract, not your leaf,
  is wrong. If `submit` rejects your work at **end-to-end**, run `architect explain <node>`.
  It traces the failing root calls and checks every call made at a node against that
  node's own contract. Verdict `implementation`: the code it names breaks its own contract,
  so fix it there (an input the sample missed). Verdict `contract`: the code it names relied
  on more than the contracts below it promise, so climb with
  `architect climb <node> --explanation auto --lesson ...` (or the nodes it lists). In the
  demo, N3's replace breaks its contract while every N2 find call meets N2's, so the
  explanation is `N2,N3`. Verdict `unknown`: some calls could not be checked; then work it
  out by hand: take the failing root call, the call your node received in it, and run your
  contract's oracle on that call (a case in your work directory, then `architect check`),
  and name every node whose contract the failing call passed through. architect then
  withdraws the split of their lowest common decomposed ancestor. It does not yet check §14.3's step "the ancestor's own contract
  allows the fix"; if that fails, the repeated climb is refused.
* New code may call **settled entries** (static boundary entries of finished, frozen parts of
  the tree, listed by `next` under `callable`), e.g. `FastMath.exp` once FastMath is done:
  call them, never copy their code. A climb that would put old code back under such a call
  is refused until it names the callers too (DESIGN.md §5.2a).
* Lessons: `{"kind": "ban-contract", "nodes": ["N2"], "why": "..."}` bans that contract, by
  content, from every later split of the target. `{"kind": "same-child", "members": [...]}`
  keeps the named concerns (as listed under `owns`) in one child. Both are checked
  mechanically. Any other kind is recorded for people but not enforced, so prefer these.
  `architect demo --climb` shows the whole path.
* `architect revisit <node> --why TEXT` withdraws a frozen split because another one looks
  cheaper. It records no lesson, but the split becomes a nogood and the contract's small
  revisit budget is charged. Use it only when you have a concrete cheaper alternative.

## Improving a design step by step instead

For working code whose design should get better gradually, without a full re-design: `python3 -m architect gradual DIR ...` (DESIGN.md §18.15,
[`skills/architect-gradual/SKILL.md`](skills/architect-gradual/SKILL.md)). `hand` comes first: it rewrites the original in the author's hand without changing a declaration, so that the judge
later compares like with like. Then you make one small design move in a scratch copy of `DIR/current`; `try` holds it to
the original's tests, its published API and the judge's strict verdict, and accepts or refuses it; `anchor` compares the tree with the original under two
controls; `run` does the whole loop with a fresh author for each step. Never write under `DIR`, never judge your own step, and never change the judge's model,
question or rule: they are the ones that were tested.

## Re-designing top-down, layer by layer, with you spawning the agents

`python3 -m architect peel DIR ...` (DESIGN.md §18.17, [`skills/architect-peel/SKILL.md`](skills/architect-peel/SKILL.md)). architect computes the layers, and for every step
writes the briefs and names the agents to spawn: first authors who rewrite the original in your hand, then per layer a reader who has to pass an exam, a designer, three reviewers and a control, and judges at the end. You spawn one fresh agent per brief with
exactly the line `next` gives, then `submit`; architect decides by majority (accept, repair, discard the step, or restructure from an earlier layer). Never write a brief or an answer,
and tell the agents nothing else.

## Developing architect itself

Before you change what architect checks, enforces or claims about design, read
[`skills/architect-method/SKILL.md`](skills/architect-method/SKILL.md): who decides what, and what counts as evidence.

`python3 -m unittest discover -s tests` runs the unit tests and the worked example end to end
on HotSpot (about 30 s with a warm cache; it downloads the pinned commons-lang3 jars once).
`python3 -m architect demo` shows the example step by step.
