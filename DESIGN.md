# Top-down re-architecting under frozen theorems

*Design document, draft 1 (2026-12-02). Java only. This is a design, not an implementation.*

## 0. What this document is

The goal is an automated, iterative process that re-architects a whole Java system from the
top down. Theorems stated at the system boundary stay unchanged, and they are proved at
every step. The process is built on [jvm2lean](https://github.com/andrasfe/jvm2lean), which
is a given. jvm2lean is still work in progress, so this design takes it as it is today. Each
thing the process needs that the tool does not yet have is listed as a gap in §12, and
nothing in the design assumes a gap will be closed in a particular way.

The document covers:

| asked for | where |
|---|---|
| The form of a contract: heap effects, exceptions, environment dependence | §3 |
| Representation change at a boundary; objects observed through their interface | §4 |
| The process, step by step, and the hybrid programs between steps | §5 |
| Freezing statements; detecting contracts that are too weak or impossible | §6, §7 |
| Evidence grades and the rule that a grade never drops silently | §8 |
| The hard parts, each one explicitly | §9 |
| A worked example on paper (Apache commons-lang3) | §10 |
| Prior work and what is taken from it | §11 |
| What jvm2lean supports today and what is missing | §12 |
| What happens when the bottom of the tree reveals something the top missed | §14 |
| The process as an AND-OR tree search | §15 |
| How architect itself is built: deterministic orchestrator, gated agents, human sign-offs | §16 |
| What makes a finished design good, and who decides it | §18 |

Lean in this document is a **sketch**. It is written against the names jvm2lean uses
(`JVM.Program`, `JVM.Env`, `Heap`, `Outcome`, `Runs`, `Calls`, `AReaches`), but it has not
been elaborated. Where a sketch needs a definition that does not exist yet, §12 names it.

### 0.1 What jvm2lean gives us (the parts this design leans on)

These are taken from the jvm2lean repository at `d84481a` (the design's baseline; §12.3a has the current pin):

* **A program is a value.** `JVM.Program` holds methods and classes by numeric id, and the
  generated `Gen.Prog (env : Env) : Program` is the converted subject plus every JDK method
  it can reach, as bytecode (`README.md`, "How it works").
* **Outcomes are explicit.** `Outcome` is `returned v h | threw a h | unsupported what | stuck |
  exited status h` (`JVM/Basic.lean`). `unsupported` claims nothing.
* **Statements hold for every environment.** `JVM.Env` supplies the clock, identity hashes,
  system properties, standard input, the file system, the frames of the caller, and so on.
  Theorems quantify over all of it (`JVM/Native.lean`, `structure Env`).
* **Statements are about runs.** `Runs P r o := ∃ n, run P n r = some o`, and
  `Calls P c g args h o` is the static call case (`JVM/Exec.lean`). `Runs.unique`
  (`JVM/Lift.lean`) makes outcomes deterministic for a fixed `env`.
* **Lifting is generic in the program.** `lift_correct` (`JVM/Lift.lean`) needs only a
  `BlockSim P m …` certificate. Calls out of a lifted method stay as `Runs P <callee>`
  facts. That is the hook that lets a composition proof treat callees as abstract (§5.3):
  `Specs/TheAlgorithms/GCD.lean` already proves `gcd` from a separately proved lemma about
  `Math.abs` (`Specs/JDK.lean`) without unfolding it.
* **Evidence is gated.** `scripts/check_evidence.py` checks that every claim quotes text that
  is really at the cited file and line of the pinned commit, that every `Specs` theorem is
  accounted for by a claim or a test assertion, and that every counterexample reproduces on
  HotSpot. `scripts/tests2lean.py` turns literal unit-test assertions into theorems and never
  drops a disagreement silently.
* **There is a ratchet pattern already.** The mutation gate keeps a published list of what
  no test catches (`scripts/mutation_gaps.json`), and that list may only shrink. §8 uses the
  same pattern for grades.
* **The trust rules hold.** `lake exe audit` rejects `sorry`, extra axioms and
  `native_decide` at the kernel level, and unsupported features are reported as unverified.

---

## 1. Vocabulary

| term | meaning |
|---|---|
| **program family** `Q : Env → Program` | What the converter produces for one version of the system. Every statement is a predicate on a program family. |
| **boundary** `B` | The entry points (class, method name, descriptor), the boundary-visible types (the public API types and the JDK types that cross it), and the declared external effect channels. Fixed for the whole run. |
| **root statement** | A `Prop` over `Q` that mentions only `B`. It is frozen at the start. |
| **node** | A unit of the target architecture. It has an interface (a set of methods by name), a contract, an evidence grade, and either children or an implementation. The root node's interface is `B`. |
| **contract** | A statement about a node's interface. It is frozen once the node is decomposed and its parent is proved (§6). |
| **glue** | The code a node owns itself: the code that calls its children and does nothing else. |
| **frontier** | The set of nodes whose contracts are frozen but whose implementation is still old code behind an adapter. |
| **adapter** | New code that presents a child's interface and implements it by calling old code. |
| **hybrid** | The program at an intermediate step: new glue above the frontier, adapters and old code below it. |
| **witness** | A program fragment plus a proof that it satisfies a contract. It shows the contract is realizable (§7.1). |
| **grade** | The strength of the evidence for an obligation: `G4` universal proof, `G3` bounded exhaustive, `G2` sampled differential, `G1` unverified (§8). |

---

## 2. The invariant, restated so it can be checked by a machine

At every step `k` the repository holds:

1. `roots.lock`: the digests of the root statements `R₁ … Rₙ` (§6.1). These never change
   except by a signed human relaxation or replacement (§6.3) or a signed new statement
   (§14.7).
2. A hybrid program family `Q_k`, regenerated by the converter from the hybrid's class files.
3. For each `Rᵢ`, a Lean term `proof_i : Rᵢ Q_k`, accepted by the kernel and the axiom audit.
   This proof is **end to end**: it is about `Q_k` as a whole, not only about the tree of
   contracts (§5.6).
4. `tree.lock`: the node tree, with each frozen contract's digest, its parent, and its
   composition certificate.
5. `grades.lock`: the grade of every obligation. A grade can be lower than in the previous
   step only if a signed downgrade entry exists (§8.3).

CI rejects step `k + 1` if any of these fails. That is all "statements are frozen, proofs
may change" means in practice: the digests in (1) and (4) are compared byte for byte, and the
proof terms in (3) are rebuilt from scratch for every new hybrid.

Root statements that cannot be proved universally for the original program cannot be root
**theorems**. The harvest step (§5.1) puts them in a second tier, **root checks**, which are
held at a lower grade, tracked in `grades.lock`, and promoted to theorems once proved. This
keeps the brief's invariant literal ("proved at every step") for the root theorems, and it
keeps the rest visible instead of dropping it.

---

## 3. The form of a contract

### 3.1 Shape

A contract is a predicate on a program family. Its body says: for every environment, for
every pre-state a legitimate caller can produce, for every argument the caller can pass, the
call terminates, and its outcome and effects satisfy a postcondition.

```lean
/-- A contract for one entry `e` of an interface. -/
structure EntryContract where
  entry : EntrySig                          -- "owner.name:descriptor", never a numeric id
  pre   : Env → Heap → List Value → Prop    -- stated with boundary observers only (§3.5)
  post  : Env → Heap → List Value → Outcome → Prop

def EntryContract.Holds (k : EntryContract) (Q : Env → Program) : Prop :=
  ∀ env h args,
    Client Q env h →                        -- the most general client (§3.3)
    WellTypedArgs Q h k.entry args →        -- what javac lets a caller pass
    k.pre env h args →
    ∃ o, RunsEntry (Q env) k.entry args h o ∧ k.post env h args o

/-- A node contract is the conjunction of its entries' contracts, plus the interface-level
    properties of §3.5 (purity of observers, frame). -/
def NodeContract := (Env → Program) → Prop
```

`∃ o, Runs … o ∧ post o` gives total correctness (the run terminates), and with `Runs.unique`
it also pins down the one outcome. A contract that wants partial correctness says so
(`∀ o, Runs … o → post o`), and that is recorded as a weaker form in its grade: every
grade carries a total/partial flag, and the ratchet treats total → partial as a drop (§8).

`post` must reject `Outcome.unsupported _` and `Outcome.stuck`. This is a syntactic check on
the contract (§7.3). It is what stops "the model gave up" from passing as "the method
behaved".

### 3.2 Naming code by name, not by id

The numeric ids in a generated program (`Target.static 2251 9186`) are stable for a method
that survives: the converter keeps a registry (`Gen/ids.tsv`) in which ids are never reused
and new methods and classes are appended. But a refactoring moves behaviour to *other*
methods, with other ids, and two separately generated programs (`Q₀` and `Q_k`, possibly
built from different registries) need not agree on ids at all. So a statement about a
particular id cannot say "the entry point" in a program-independent way. Contracts refer to code only through `EntrySig`, the
`owner.name:descriptor` string that `Method.name` already carries in the model
(`JVM/Instr.lean`):

```lean
/-- `P` has exactly one method with this signature, at id `g` in class `c`. -/
def Resolves (P : Program) (e : EntrySig) (c g : Nat) : Prop :=
  (∃ cl, P.classes c = some cl ∧ cl.name = e.owner) ∧
  (∃ m,  P.methods g = some m ∧ m.name = e.full) ∧
  (∀ c' g', NameMatches P e c' g' → c' = c ∧ g' = g)

def RunsEntry (P : Program) (e : EntrySig) (args : List Value) (h : Heap) (o : Outcome) : Prop :=
  ∃ c g, Resolves P e c g ∧ Runs P (.invoke (target e c g) args h) o
```

`target e c g` is `.static c g` for a static entry, `.virtual g` for an instance method of
a class, and `.interface iface g` for an interface method, with the receiver first in `args`
(`Target` in `JVM/Instr.lean` also has `.special`, which an entry never needs). `Runs`
already takes any `Target`. What is missing is the counterpart of `Calls` and its lemmas for
the instance cases: today `Calls` covers only the static one (gap G-2).
Uniqueness of a name needs a certificate per generated program, since the method table is
a function, not a list. The converter already writes `Gen/ids.tsv`, so a generated lemma
`resolves_e : Resolves (Prog env) e c g` per boundary entry is the natural form (gap G-1).

### 3.3 Pre-states: the most general client

A root statement cannot say "for every heap". Most heaps are not reachable, and the
original program and a hybrid have different internal classes, so a heap described by
internal fields would not even make sense for both. It also cannot say "in the empty heap"
like `tests2lean` does today, because callers can call the boundary many times, and state
carries over between calls.

A pre-state is therefore whatever **a client that only uses the boundary** can produce:

```lean
inductive Client (Q : Env → Program) (env : Env) : Heap → Prop
  | boot : Client Q env (bootHeap Q env)                          -- after JVM start-up
  | jdk  : Client Q env h → ClientStep Q env h h' → Client Q env h'
    -- the client allocates or mutates JDK objects (strings, arrays, collections)
  | call : Client Q env h → WellTypedArgs Q h e args → e ∈ B.entries →
           RunsEntry (Q env) e args h (.returned _ h') → Client Q env h'
  | thrw : Client Q env h → … → RunsEntry (Q env) e args h (.threw _ h') → Client Q env h'
```

This is the "most general client" of modular verification. It is defined once, from `B`,
for any `Q`. It makes facts such as "`java.lang.Math` is initialised" (`MathReady` in
`Specs/JDK.lean`) provable lemmas instead of hypotheses, because they follow from
`bootHeap` and the calls so far. It also makes facts about internal static state provable
by induction over `Client` in each hybrid separately, which is exactly what a refactoring
needs: the invariant about internal state can change, and the statement does not.

Internal (child) contracts use a pre-state of the same kind, one level down:
`ClientOf Q env I h₀ h`, the **most general client of an interface `I`** (gap G-34): `h` is
reachable from `h₀` by calls of `I`'s methods and by any other code. `ClientOf N` is short
for the case where `I` is `N`'s own interface. It is defined like `Client`, over `I` instead
of `B`, with a rely condition that
other code does not touch `N`'s private state, discharged by encapsulation. It is conjoined
with what the parent's glue guarantees at its call sites (§5.2), which is part of the
parent's composition certificate, not of the child's statement. A single-heap glue
invariant would not be enough: it cannot describe the heaps in which a sibling calls the
child, and it cannot carry a stateful child's own internal invariant (a cache, a static),
because the parent may not mention the child's internals. Under `ClientOf N` the child
proves that invariant itself, by induction, as the root does under `Client`. §10.4 has an
example.

### 3.4 Outcomes and exceptions

A post-condition classifies the outcome:

| outcome | how a contract talks about it |
|---|---|
| `returned v h'` | `v` through boundary observers (§3.5); `h'` through the frame (§3.5) |
| `threw a h'` | the exception's **type**, as an `instanceof` test against a boundary-visible class (`Throws IllegalArgumentException`). This matches `assertThrows`, which accepts subclasses. Optionally its **message**, through `getMessage()` as an observer, only where the evidence quotes it. Never its stack trace (§9.4). |
| `exited s h'` | allowed only if the evidence says the entry may end the JVM |
| `unsupported`, `stuck` | always rejected |
| no outcome (divergence) | excluded by the `∃ o` form; a contract that allows divergence uses the partial form and is graded as such |

JVM-raised exceptions (`NullPointerException`, `ArithmeticException`) are objects in the
heap like any other (`SysExn` in the model), so the same `instanceof` observation works for
them.

### 3.5 Heap effects

The model's heap (`structure Heap`) mixes things a caller can see (objects it holds, what
was written to `stdout`) with things it cannot (static fields of internal classes, the
intern table, which classes are initialised, the number of environment questions asked).
A refactoring changes the second kind all the time. So a contract never says `h' = h`, as
`gcd_correct` does today. It speaks about the heap through three relations, each defined
from `B` alone:

**Freshness.** Allocation appends (`Heap.alloc`), so an address `a ≥ h.size` is an object
created during the call. "Returns a new object" is `fresh h a`. "Returns its argument" is
`v = .ref (.addr a₀)`. Both are statements about identity that the caller can observe with
`==`, and they are allowed exactly when the evidence pins them (§10.2 has a test that pins
`assertSame`).

**Observation.** A boundary observer is a method the contract may call on an object to
look at it: `String.length`, `String.charAt`, `List.size`, `List.get`, a boundary type's
own getters. The observable value of a reference is defined by running observers:

```lean
/-- `s` is what the client sees when it reads the `String` at `a` through its interface. -/
def JStr (P : Program) (h : Heap) (a : Nat) (s : List UInt16) : Prop :=
  RunsEntry P String.length [.ref (.addr a)] h (.returned (some (.int s.length)) h) ∧
  ∀ i < s.length, RunsEntry P String.charAt [.ref (.addr a), .int i] h
                    (.returned (some (.int s[i]!.toI32)) h)
```

For JDK types, the bytecode is pinned and never refactored, so a decoder that reads
`String.value` and `String.coder` directly is a sound shortcut, **provided** a lemma proves
it equal to the observer form above (gap G-4). That lemma is proved once per pinned JDK. For
subject types, only the observer form is allowed. That is how "objects are observed through
their interface, not their fields" is enforced (§4).

**Frame.** A call may change only what its contract lists. Everything else the caller can
observe stays the same:

```lean
/-- Every object the client could reach before the call, observed through every boundary
    observer, looks the same afterwards, except the ones in `mods`. -/
def Frame (Q) (env) (h h' : Heap) (roots : List Value) (mods : Set Nat) : Prop :=
  ∀ a ∈ ReachableFrom h roots, a ∉ mods →
    ∀ obs ∈ B.observers, ObsEq (Q env) obs h a h' a
```

`roots` is the arguments plus whatever the client already held (in a `Client` derivation,
everything returned to it so far). `mods` is computed from the post-condition, not written
separately. The default `mods` is empty. A contract that mutates an argument (for example
an array it sorts) says how, through observers.

Because the frame is stated through observers, it is insensitive to internal
representation. It is also not affected by heap objects the call creates and drops. Those
are fresh and unreachable from the roots.

### 3.6 External effects and their order

There are three kinds of external effects in the model:

* **Writes to the standard streams.** These land in `Heap.out`, newest first, in program
  order, one `(fd, bytes)` chunk per native write. The order is already in the heap, so a
  post-condition can state it, but over the **per-descriptor concatenation of bytes**, not
  the chunk list: `bytes fd h' = bytes fd h ++ written`. The chunking depends on buffering
  and on how many `write` calls the code makes, and a refactoring may change both. Only a
  boundary that declares write granularity observable (§9.3) states the chunks.
* **Files, processes, the clock and similar.** These are questions to `Env`
  (`Env.answer k what args`, `Env.text k what arg`). The model numbers them with
  `Heap.asked`. It does not keep a log of which questions were asked, with which
  arguments, in which order.
* **Bytes sent to another machine over a socket.** Socket *state* is in the heap
  (`Heap.socks`), and connecting or sending asks `Env` questions that `Heap.asked` counts
  (whether a connection is answered, the peer's bytes, buffer capacity, and so on). But the
  bytes a program sends to another machine are recorded nowhere: not in the heap, and not
  as an `Env` question. The reply on a stream connection is one `Env` answer, taken when the
  connection is made. Where this runs also matters. On the one-thread machine that every
  theorem is about (`JVM.run`), creating, binding and connecting sockets and sending
  datagrams work, but stream reads, writes and accepts, and all waiting (poll, receive), are
  `unsupported` ("needs the machine with threads", `JVM/Native.lean`). Stream networking,
  and HTTP and TLS on top of it, run only on the machine with threads (`JVM/Threads.lean`).

For the second kind (`Env` questions), a contract states the effect as an **interaction tree**: a program
over the questions the call is allowed to ask, the answers it gets, and the outcome it
produces from them.

```lean
inductive ITree (α : Type)
  | ret  : α → ITree α
  | ask  : (what : String) → (arg : List Nat) → (List Nat → ITree α) → ITree α
```

A contract with effect tree `t` says: for every environment, the call's sequence of
*observable* questions, with their arguments and in order, is a path through `t`, and its
outcome is what `t` returns on that path. "Observable" is declared per question kind, in
`B`. A file write or a process start is observable. (A socket send is observable too, but
it is not an `Env` question, so it is stated through the native-call trace below, not
through the tree's `ask`.) A clock read, an identity
hash, or the last bits of `Math.sin` are not: a contract that wants to say something about
them quantifies over them through `env`, as now.

This is the standard way to fix the order of effects. Two programs that perform the same
observable dialogue in the same order satisfy the same contract. Reordering two writes is a
contract change, and so needs a human.

To prove such a contract, the run must expose its question log. The model does not, and it
must not be changed. The design therefore needs an **untrusted, proved-equal traced
interpreter**: a function `runT` that also returns the log, together with a kernel-checked
theorem `(runT P n r).1 = run P n r`. This is a theorem *about* the model, in the same
spirit as `JVM/Steps.lean` (one step at a time, proved equal to `run`). It does not change
the trusted base (gap G-6). Until it exists, nodes with external effects other than
`stdout`/`stderr` cannot be proved, and are capped at `G2` (§8).

`runT` covers only effects that are `Env` questions. Bytes sent to another machine (the
third kind) need a second stage: a trace of the socket natives' calls with their
arguments, proved equal to the model in the same way. On the one-thread machine that is
enough for datagram sends. For stream sockets it is needed on the machine with threads,
together with the proof support of G-9 to reason about that machine at all. Until these
exist, a node whose boundary includes socket sends is graded from the harness only (G2), or
G1 where the harness cannot observe them.

### 3.7 Environment dependence

Every statement is `∀ env`. A behaviour that depends on the environment is stated as a
function of it, or as a set:

* "returns the same as `System.getProperty("line.separator")`" is a function of `env`;
* "returns some permutation of the input" is a set;
* "returns an `int` the caller cannot predict" is no constraint, and so is said by leaving
  the value out.

A contract may restrict the environment only with evidence ("in the `ROOT` locale"). That
restriction is part of the frozen statement. A child contract may never restrict the
environment more than its parent does, because the composition proof would then fail
for the environments the child excludes. The composition proof catches this mechanically.

The differential harness already marks a case as *environment-dependent* when the model's
three test environments give different outcomes (`REPORT.md` §2). For the process this
classification is useful as a check on contracts: a contract that pins a value which the
harness reports as environment-dependent is too strong, and cannot be proved (§7.1).

When part of the environment is a component that someone else owns and runs (another team's
API, a database server, a native library), the restriction is an explicit, signed assumption
about that component, with its own evidence. `ENTERPRISE_APIS.md` treats that case.

### 3.8 Root contracts and internal contracts

Both have the form of §3.1. They differ only in what they may mention:

| | root contract | internal contract of node `N` |
|---|---|---|
| entries | `B.entries` | `N`'s interface |
| observers | `B.observers` | `B.observers` plus the observers `N`'s interface declares |
| pre-state | `Client Q` | `ClientOf N`, with what the parent's glue guarantees at its call sites (§3.3, §5.2) |
| may mention internal classes | never | only `N`'s own interface types; never a sibling's or a descendant's |
| who changes it | only a human | nobody, once frozen; a re-decomposition of the parent replaces it (§6.4) |

---

## 4. Representation change at a boundary

A re-architecture changes how data is represented: a `char[]` plus a count becomes a rope,
one god class becomes three classes with private state. The contracts must survive that.
Data refinement (§11) gives the recipe. jvm2lean already supports the parts it needs.

### 4.1 Abstract state is defined by observers

Each node interface that carries state declares:

* an **abstract model type** `σ` (a Lean type: a list, a map, a record);
* an **abstraction relation** `Abs Q env h r s : Prop`, which says that object `r` in heap
  `h` represents abstract value `s`. It is **defined only by calling the interface's
  observers** on `r`, never by reading fields;
* the contract of each operation as a relation on abstract values: `s ↦ s'` plus the
  outcome.

```lean
def Abs (Q) (env) (h : Heap) (r : Nat) (s : σ) : Prop :=
  ∀ o ∈ N.observers, RunsEntry (Q env) o.sig (.ref (.addr r) :: o.args s) h
                       (.returned (some (o.result s)) h)
```

Because `Abs` mentions methods and not fields, swapping the implementation class does not
change `Abs`, and the contract keeps its digest. What changes is the proof: the new class
must show that its observers and operations satisfy the same `Abs`.

Observers must be **pure** (they return `h` unchanged) and **total** on objects in the
abstract state. That is a contract obligation of the node, proved like any other. Without
it, `Abs` itself would change the heap it describes.

**Side condition: confinement.** Defining `Abs` by observers is sound only when the node's
internal representation is **confined**: no reference to an internal object reaches a client
except through the interface. Banerjee and Naumann proved, for a Java-like language, that
under confinement two implementations related by a simulation cannot be told apart by any
client [Ban05]. That theorem is what justifies this section. §4.3 lists the ways Java lets a
representation escape, and §9.4 treats each as a confinement failure.

### 4.2 Coupling across the frontier

In a hybrid, a new node above the frontier holds a new representation, and the old code
below it expects the old one. The adapter between them is code, and its correctness is a
**coupling invariant**: a relation `C h r_new r_old` between the new object and the old
object it wraps.

* **Forward simulation** is the proof obligation: every operation on the new side, run
  from coupled states, ends in coupled states with the same boundary outcome.
  Forward simulation is enough as long as the new side never resolves a choice *later* than
  the contract does [Aba91, Lyn95]. For the outcome of a deterministic, sequential run with
  a fixed `env`, that always holds. It can fail for external effects whose order the contract
  leaves open (§3.6, §9.3) and for concurrency (§9.6). Those cases need a backward simulation
  or a prophecy variable, and the design does not provide either yet.
* The adapter's contract is the child contract (stated through `Abs`), and its proof goes
  through `C`. The coupling relation appears only in the proof, never in a frozen
  statement. It disappears when the adapter is replaced by a leaf.
* For immutable values (Java `String`, records), coupling is equality of observations, and
  the adapter is a conversion.

This is the CertiKOS pattern (§11): each layer's interface is an abstract machine, and an
implementation is certified against the layer below through a simulation relation.

### 4.3 What observers cannot hide

Some observations are not made through an interface method, and so cannot be hidden by one:

* **identity**: `==`, `System.identityHashCode`, `synchronized (x)`;
* **class**: `getClass()`, `instanceof` on an internal type, reflection;
* **default `toString`**, which prints the class name and the identity hash.

A boundary that returns an internal object exposes these. §9.4 says how they are
classified. Here the rule is: a contract may state identity facts (fresh, same as an
argument) only when the evidence pins them, and it may never state a fact about the class
of an object, except that it is an instance of a boundary-visible type.

---

## 5. The process

The loop below runs automatically. A human is involved only where the table in §5.8 says.

### 5.1 Harvest the root

Input: the original system, compiled; its tests; its documentation; the boundary `B`
(chosen by a human, see §5.8).

1. **Collect evidence** per entry, the way `agent/PROTOCOL.md` already does: Javadoc,
   `<pre>` examples, unit-test assertions, API contracts of the JDK types it implements.
   Each piece of evidence is a quote, a file and a line range at the pinned commit, gated by
   `check_evidence.py`. For the Javadoc part, Jdoctor [Bla18], which translates Javadoc
   comments into executable pre-, post- and exceptional conditions, is the closest prior
   tool and the baseline to measure this step against.
2. **Formalise** each piece literally as a `Claim` over `Q`, in the form of §3.
3. **Decide** it against the original program family `Q₀`:
   * proved (G4): it becomes a **root theorem**;
   * refuted with a counterexample that reproduces on HotSpot: it is reported as a
     documentation bug, and is **not** frozen. A human decides whether the code or the text
     is wrong (§9.1);
   * neither: it becomes a **root check** at the grade reached (G3 or G2).
4. **Characterise** what the evidence leaves open: generate inputs (the differential
   harness's generators, plus aliasing and null cases), run them on HotSpot, and cluster the
   observed behaviours that no claim constrains. These become **unpinned observations**,
   listed for the human, not frozen (§9.1).
   Leaving an *outcome* open is a choice; leaving an *entry* out is a hole, since no later
   gate looks at what no root names. So a harvest, like an extension, is rejected when an
   entry of `B` has no root statement, or no root case that meets the hypotheses; and a
   child's contract is vacuous (§7.2) when a method of its interface has no case at all.
5. **Bundle** the root theorems per entry, compute their digests (§6.1), and write
   `roots.lock`. That file is signed by a human once, at the start.

### 5.2 Decompose one node

Input: a node `N` with a frozen contract, implemented by old code.

The decomposer (an agent; nothing it writes is trusted) proposes:

* children `N₁ … N_k`, each with an interface (method signatures and boundary-visible types)
  and a contract in the form of §3;
* the glue: the new code of `N`, which implements `N`'s interface by calling the children's
  interfaces only (and settled entries elsewhere in the tree, §5.2a);
* the glue invariant `I_N`: what holds for the children's pre-states whenever the glue calls
  them. It is the pre-state of the child contracts.

A proposal is checked syntactically first: the glue must call nothing but the children's
interfaces and the JDK; the children's contracts must mention nothing but their own
interfaces and boundary observers. Both are checks on class files and Lean terms, so they
are mechanical.

As a starting heuristic for where to cut, the decomposer can cluster the old classes by the
call traces of the harvested tests, as Mono2Micro does for monolithic Java applications
[Kal21]. A cluster is only a proposal. It is checked like any other.

### 5.2a Calling settled entries

New code above the frontier often needs a function that another part of the tree has already
re-architected: a special function needs `FastMath.exp`, a distribution needs
`Gamma.logGamma`. Copying that code into every leaf defeats the purpose of the process, and
calling the old code would make the leaf an adapter. So glue and leaves may call one more
kind of method: a **settled entry**. An entry `e` is settled for a caller at node `C` when

1. `e` is a boundary entry that a root statement names, so its behaviour is pinned by
   frozen statements over the boundary, for every environment;
2. `e` is in the interface of a **closed** node `M`: a frozen split with nothing open below
   it, so the code behind `e` is all new and all frozen;
3. `M` is neither an ancestor nor a descendant of `C`, so `e` cannot run `C`'s own code and
   the "uses" relation has no cycle;
4. `e` is static and declared in its own class; glue of `M`'s subtree rewrote it, and no
   other node's glue did (its bytecode differs from the original's, recompiled by the same
   `javac`); and its code in the hybrid calls nothing but the new code of `M`'s subtree,
   the types of their interfaces, the boundary's exceptions, the JDK and other settled
   entries. Entries that call each other in a cycle are not admitted (a direct self-call
   is). The static initialiser of `e`'s class and of its superclasses, which the first call
   runs, must meet the same rule, apart from setting its own fields. All of this is checked
   on class files, like the leaf shape.

Instance methods are not admitted yet (a call on an object may dispatch to an override that
is old code). A caller relies on `e`'s root statements and on the obligations of `M`'s
subtree, not on what the old code did: the old code is no longer behind `e`. For a Lean proof
(§5.3, §5.7) the statements of `e` are hypotheses the caller may use; on HotSpot the caller's
checks run against `e`'s frozen implementation, which cannot change while the caller depends
on it. Three rules make that last point hold:

* **No withdrawal under a used entry.** A climb or revisit whose target is `M`, an ancestor
  of `M` or a node below `M` would reopen part of `M`'s subtree; it is refused while new code
  outside the withdrawn subtree calls `e`. The callers are found from the recorded uses and
  from the class files of the current hybrid, so calls that older rules admit without
  recording them (a method of a class the glue rewrites, or of an interface type) count too.
  The climb must name the callers as well, so their lowest common ancestor is withdrawn with
  them.
* **No revival of a stale caller.** A split or leaf brought back by §14.4 keeps its calls
  only if each entry is still settled for it, checked again on the new hybrid; otherwise the
  split is refused.
* **The concern scan stops at `e`** (§14.6): what `e` does is pinned by its roots, which
  hold in every state the program reaches, so two siblings calling `e` do not couple through
  `e`'s internal state any more than the roots allow. The entries a scan stopped at are listed
  with it.

What each node uses is recorded in `tree.lock` (`impl.uses`, `glue.uses`: entry to `M`), and
the settled entries a node may call are part of the record key of its creative steps
(§16.4), listed by `architect next` under `callable`.

### 5.3 Prove composition, with children abstract

The composition certificate for `N` is a single theorem:

```lean
theorem compose_N :
  ∀ Q : Env → Program,
    HasGlue Q N.glue →              -- Q contains N's glue code, at whatever ids
    (∀ i, Nᵢ.contract Q) →          -- any children that satisfy their contracts
    N.contract Q
```

`HasGlue Q glue` says that the glue's methods resolve by name and have exactly the bytecode
the converter produced for them. Because the children appear only as hypotheses about
`Runs (Q env) <child entry> …`, the proof cannot depend on how they are implemented.
"Children left abstract" is a property of the statement, not a convention.

The lifting framework supports this already: `lift_correct` is generic in `P` given a
`BlockSim` certificate, and lifted code keeps a call as `AStep.call target args …`, whose
meaning is `Runs P (.invoke target args h) o`. The GCD proof is exactly this shape, with
`Math.abs` as the abstract child. What is missing is that the `BlockSim` certificates are
emitted for `Gen.Prog`, at its ids, rather than for any `Q` with `HasGlue Q` (gap G-3).
Until that exists, the certificate is stated for the hybrid's own `Q_k` with the children's
facts as hypotheses, and re-proved per hybrid. That is weaker (the abstraction holds per
program, not for all programs), but it is still checked, and the proof script is the same.

Virtual calls in the glue need one more hypothesis: that dispatch in `Q` from the call site
selects a method satisfying the child's contract. This is the class-table part of
`HasGlue`.

The closest prior art is **abstract execution** in KeY [Ste19]: it proves program
transformations with the changed parts left as abstract statements, constrained only by
their frames and contracts. It does this for refactoring *rules*. The composition
certificate does it for one concrete glue program.

### 5.4 Show realizability

Before the child contracts are frozen, each needs a **witness**: a program fragment
`W_i` and a proof `Nᵢ.contract (Q with W_i)`. The witness is one of:

* an **adapter** around the old code (the usual case): new code with the child's interface
  that calls the old implementation, proved through a coupling relation (§4.2);
* a **direct implementation**, if the old code cannot be adapted to the contract as stated
  (the worked example has one, §10.5);
* the **old code itself**, if it already has the child's interface.

The witness proves that the contract is not impossible (§7.1), and it is what goes below the
frontier in the next hybrid. Its grade is the grade of the child's realizability
obligation.

The witness also closes a hole that has been found in Lean verification benchmarks: a proof
that relates two specifications holds vacuously when neither can be satisfied, and a
composition proof from unsatisfiable child contracts is vacuous in the same way. A witness
implementation certified against each specification is the fix that audit recommends
[Sos26].

### 5.5 Freeze and recurse

Once composition and realizability are proved:

* the child contracts' digests go into `tree.lock`;
* the hybrid `Q_{k+1}` is assembled: `N`'s glue above, the witnesses below;
* the root theorems are re-proved on `Q_{k+1}` end to end (§5.6);
* each child becomes an independent node. Siblings never need to look at each other again,
  because the composition certificate only uses their contracts. They can be worked on in
  parallel, in any order.

### 5.6 The end-to-end re-check on every hybrid

The compositional argument says the root holds if all frozen contracts hold. The brief also
requires the root theorems to be re-checked end to end on every hybrid, and there are good
reasons to:

* a gap in the composition machinery (gap G-3) or in the contracts' frame conditions would
  otherwise go unnoticed;
* the adapters' grades may be below G4, and then the compositional root is below G4 too,
  while a direct proof may still reach G4;
* what the end-to-end proof sees is the real hybrid program, including its class
  initialisation, which the contracts abstract away.

The end-to-end proof of `Rᵢ Q_k` is assembled from the composition certificates and the
leaf/adapter proofs when they are all G4. Otherwise it is attempted directly on `Q_k`. In
both cases the kernel checks a proof of the same frozen predicate on the whole program.
The differential harness also runs on every hybrid: the hybrid and the original are both
compared with HotSpot on the boundary entries, and with each other, through the boundary
observers (§9.4 explains why field-by-field comparison does not work here).

### 5.7 At a leaf

A leaf is a node that will not be decomposed further. The process:

1. write the code (agent);
2. compile it with plain `javac`, convert it, lift it;
3. prove its contract (agent; kernel checks);
4. run the differential check on HotSpot: the leaf's entries on generated inputs, plus the
   root entries on the hybrid with this leaf in place of its adapter;
5. replace the adapter in the next hybrid, and re-run §5.6.

When every node is a leaf, the old code is gone, and the process ends.

### 5.8 Where a human could be needed, and how the default flow does without

The default flow is fully automatic (decided 2026-12-03): no step waits for a person, and
no person signs anything. Each decision below is made by a deterministic rule instead, and
recorded (who decided, on what digest) in the state files and the run log (§16.5). A run may
opt back into a person's sign-off on the roots (`human_gate` in `run.json`, §16.5).

| decision | the automatic rule |
|---|---|
| choosing the boundary `B` | fixed in `boundary.json` when the run is set up, covered by the roots' digest |
| approving `roots.lock` | architect approves it right after the harvest, and only then: every root holds on the original, none is vacuous, every evidence quote is found, and no split work has begun |
| triaging refuted claims (§9.1) | the harvest rejects; the driving agent corrects the statement, or states the old bug as the original behaves, before anything is approved |
| relaxing or replacing a frozen statement (§6.3) | never: a change to the roots after split work began stops the run (exit 1); the way out is a new run |
| accepting a grade downgrade (§8.3) | never: a step that would lower a grade is rejected, and `downgrades.json` is refused |
| declaring a leak channel unobservable (§9.4) | only in `boundary.json`, at setup, as above |
| a repeated climb (§14.5) | refused; the agent must find another split or another lesson |
| a spent budget (§14.5) | the run stops at exit 12, with what it has |

Under the opt-in human policies, the decisions are the person's, for these reasons:

| decision | why it cannot be automated |
|---|---|
| choosing the boundary `B` | it defines what "the system" is |
| signing `roots.lock` | it decides what behaviour is required |
| triaging unpinned observations and refuted claims (§9.1) | it decides whether old behaviour is a requirement or a bug |
| relaxing or replacing a frozen statement (§6.3) | the project's rules say only a human may (this is a rule of the brief, not of jvm2lean's `TRUST.md`) |
| accepting a grade downgrade (§8.3) | the same |
| declaring a leak channel unobservable (§9.4) | it narrows what "observable" means |

Everything else (decomposition, contracts, glue, proofs, witnesses, leaves) is proposed by
agents and checked by the kernel, the evidence gate and the harness.

---

## 6. Freezing

### 6.1 What is digested

`Gen.digest` today pins the generated code. It does not pin statements. A statement's
digest must be insensitive to proofs and stable under regeneration, so it is computed from
the **elaborated type** of the statement, not from its source text:

1. elaborate the declaration `def R : (Env → Program) → Prop := …`;
2. collect `R`'s type and value, and the values of all definitions it depends on,
   transitively, stopping only at the definitions `TRUST.md` lists as trusted
   (`JVM/Float`, `Basic`, `Instr`, `Semantics`, `Exec`, `Native`) and at Lean's core
   library. Untrusted definitions in the `JVM` namespace (`AReaches`, `ARun`, closed forms)
   are walked into, so a change in their meaning changes the digest;
3. reject the statement if anything collected depends on a generated constant (`Gen.*`):
   a frozen statement may not mention a particular program;
4. serialise the collected expressions in a canonical form (de Bruijn indices, names fully
   qualified) and hash them with SHA-256.

jvm2lean has no lock file for its model (`Gen.digest` covers only the generated code). So
every digest includes the jvm2lean commit from `architect.lock`. A new jvm2lean commit (a
change of model is out of scope here, but possible upstream) therefore invalidates every
digest explicitly instead of silently, and re-pinning is a signed human step.

The audit executable already walks every constant of the project (`Audit/Main.lean`), so the
digest is computed in the same pass (gap G-5).

### 6.2 What is checked

For each step, CI:

* recomputes each frozen statement's digest and compares it with `roots.lock` and
  `tree.lock`;
* checks that each `proof_i` has exactly the type `Rᵢ Q_k`, where `Q_k` is the hybrid's own
  program family;
* runs the axiom audit on the proofs.

A proof may change freely: a new hybrid gets new proofs (§11, proof repair).

### 6.3 Relaxation

Only a human may relax a frozen statement. A relaxation is a file in the repository with:
the old digest, the new statement and its digest, a proof that the old statement implies the
new one (so it really is a relaxation, not a different requirement), the reason, and the
human's signature (a signed commit). CI accepts a changed digest only with such a file.

Strengthening a statement is not a relaxation. It is a new statement, and it is added
through the harvest step, with its own evidence.

*As built:* there is no relaxation yet, so a frozen root never changes. A run cannot show that
by itself: a branch can weaken a root, delete the state and derive all of it again, and then
every file agrees with every other and the replay passes. So `status --check --base REV`
compares with the revision the branch starts from. Once split work has begun there, each of its
roots must be here with the same statement, check and entries, the boundary and the evidence may
only have grown, `run.json` is the same (but who approves), and the log must continue that log.
CI gives a pull request's target branch, and for a push the commit that was replaced. A base
that cannot be found is a failure, not a pass.

A **replacement** is the third kind of change, and the only one with no proof behind it: a
human decides that the system should behave *differently* on inputs a root pins (for
example, adopting another team's rule, `ENTERPRISE_APIS.md` §4.2). The old root is dropped
and a new one added, with the signed decision as its evidence. No implication proof exists,
and the original program `Q₀` stops being a witness for the new root, so §14.1's first fact
does not hold for it: its realizability has to be shown by a new witness before anything is
frozen under it. CI reports every replacement separately from relaxations. Where possible,
prefer the weaker alternative: *thin* the root so it no longer pins the disputed inputs,
which is a true relaxation that both behaviours satisfy.

**How a replacement lands.** The current hybrid still behaves the old way on the disputed
inputs, so the new root fails on it, and the §2 invariant would reject the step. A
replacement therefore lands in two parts:

1. the signed commit (decision file, new statement, `roots.lock`) adds the new root as a
   **root check**, not as a root theorem. The orchestrator then records it at G1 and
   retires the old root's obligations in `grades.lock`, in its own follow-up commit (state
   files are written only by the orchestrator, §16.5);
2. the orchestrator then forces a climb to the first split under the root (§14.3): the
   frozen descendants pin the old behaviour, so the split is redone with the new root, a new
   witness is given for it, and the new hybrid is proved. Only then is the new root promoted
   to a root theorem.

Until step 2 completes, earlier hybrids are not fallbacks for the new root (they do not
satisfy it), and the last good hybrid is the last one that proves every root that was not
replaced.

### 6.4 Re-decomposition

A child contract that turns out to be wrong (it makes a leaf impossible, or it pins an
accident of the old code) is not relaxed. Its parent's decomposition is withdrawn: the
children's subtrees are discarded, the parent goes back to the frontier, and the
decomposer proposes again. This is allowed automatically, because the parent's contract is
unchanged and the root theorems never depended on the withdrawn children. It is recorded
in the log, and the grade ratchet (§8) makes sure nothing proved is lost.

The withdrawn split need not be the parent's. When the right fix lies higher up the tree,
the process climbs to an ancestor. §14 says how far it climbs, what survives, and why it
cannot oscillate.

---

## 7. Contracts that are too weak or impossible

### 7.1 Impossible

A contract is impossible if no program satisfies it. It cannot be frozen, because every
child contract needs a witness first (§5.4). A contract the old code cannot meet usually
shows up as a **refuted claim** during realizability: the harness or the model finds an
input where the old code violates it.

Common causes, and the checks that catch them before any proof is attempted:

| cause | check |
|---|---|
| pins a value the environment determines | the harness's environment-dependence classification (§3.7) |
| pins identity or class where the old code differs | differential run on the old code |
| precondition the parent's glue does not establish | the composition proof fails |
| contradicts itself on some input | a solver run on concrete inputs (concrete runs of the contract's `post` are decidable for small inputs, by `decide +kernel`) |

### 7.2 Too weak

A contract is too weak if it admits behaviour that the system must not have. There are two
kinds, and they need different checks.

**A child contract too weak for its parent.** Composition does not go through. This is
caught mechanically, and is not a risk.

**A root statement too weak for the system's intent.** Nothing mechanical can know the
intent, but several checks can show where the root is thin:

* **Vacuity.** Each hypothesis of a root theorem must be satisfiable. For each one, the
  harvest step must give one concrete input (and one concrete client history, for
  `Client`) that meets it and leads to a non-trivial outcome.
* **Mutant coverage of the specification.** Mutate the *subject's* bytecode, with
  bytecode operators analogous to those `scripts/mutate.py` applies to the model's Lean
  source (which do not apply to bytecode as they are; the operator set is part of G-14). A mutant that HotSpot distinguishes from
  the original on the harness's inputs, but that still satisfies every root statement
  (decided at G3 on bounded inputs), shows behaviour the root does not pin. The list of such
  mutants is published, and it may only shrink, just like `mutation_gaps.json` for the
  model.
* **Observation completeness.** For each entry, list the observation kinds of §3.4 to §3.6
  (value, identity, exception type, exception message, frame, effects) and whether a root
  statement constrains each. The list is part of `roots.lock`, so the human signs off on
  what is deliberately left open.
* **Strength certificate.** For each root entry that is meant to be deterministic, try to
  prove that its `post` admits at most one outcome, up to the boundary observers, per input
  and environment. This is a property of `post` alone, with no program in it. Where it
  succeeds, the root pins the entry completely (**certified strong**). Where it fails, a
  second program that also satisfies the root, together with an input on which HotSpot tells
  the two apart, shows concretely what is left open (**certified weak**); the surviving
  mutants above are such programs. This is DafnyCert's notion of a checkable strength
  certificate [Sil26]. The result is recorded next to the grade (§8.3).

### 7.3 Too strong (over-specified children)

A child contract that pins more than the parent needs makes later refactoring harder, and
often pins an accident of the old code. Two checks:

* **Caller-sufficient contracts (needed conjuncts).** A child contract should say what its
  caller, the parent's glue, relies on, and no more. For each conjunct of a child contract,
  try the composition proof without it. If it still goes through, the conjunct is unneeded.
  The decomposer must drop it or justify it. Charalambous et al. prove that such a one-sided,
  partial contract is enough to show that callers see no change, provided the contract is
  enforced against the old code and not merely assumed [Cha26]. Here that enforcement is the
  realizability witness (§5.4).
* **Rejection of non-outcomes.** Every `post` must reject `unsupported` and `stuck` (§3.1).
  This is a syntactic check.

---

## 8. Evidence grades

### 8.1 The grades

| grade | meaning | how it is obtained in jvm2lean |
|---|---|---|
| **G4** universal proof | kernel-checked proof of the statement for all inputs, all environments | lifted forms and a proof, as in `Specs/` |
| **G3** bounded exhaustive | kernel-checked proof of the statement for every input in a stated finite domain | concrete runs replayed in the kernel, one per input (`tests2lean` emits `returns_of_run`/`throws_of_run 2000 (by kernel_rfl)`; `calls_of_run … (by decide +kernel)` is the protocol's idiom), or a proof by `decide` over the domain |
| **G2** sampled differential | the model and HotSpot agree, and the statement holds, on a sample of generated inputs | the harness, with the statement evaluated on each run's outcome |
| **G1** unverified | the path reaches `unsupported`, or nothing was attempted | the report's "unverified" |

A G3 obligation records its domain (for example: strings up to length 3 over
`{a, A, b, ß}`, `max ∈ {-5, -1, 0, 1, 2, 1000}`). A G2 obligation records the generator, the
seed and the number of cases. Both are part of the grade, so "G3 on a smaller domain" is a
drop.

G3 has hard limits today. The kernel replays a run only if it needs at most 2,000 units of
fuel and 3,000 instructions; longer runs are checked by the compiled interpreter only, and
runs that consult the environment are not replayed at all (`tests2lean.py`). Neither of
those counts as G3. Each module of replays also loads the whole program (about 2 GB for up
to 12 replays). So a G3 domain has to be small: thousands of inputs, not millions. A
symbolic bounded check would lift this limit (gap G-32).

Every grade also carries a **total/partial** flag (§3.1): a partial-correctness proof is not
the same evidence as a total one, and the ratchet treats total → partial as a drop.

### 8.2 Which obligations have grades

Every node has three obligations, and each has its own grade:

* **contract**: the node's code (glue or leaf) satisfies its contract;
* **composition**: the children's contracts imply the parent's (only for inner nodes);
* **realizability**: the witness satisfies the contract (only while it is below the
  frontier).

The node's grade is the minimum of its obligations.

Grades below G4 are not scalars: a G3 grade is about its own domain, and a G2 grade about
its own sample. A composition certificate applied to children proved on *their* bounded
domains says nothing about the parent's domain, because the calls the parent makes need not
fall inside the children's domains. So:

* a root theorem's **compositional grade** is defined only when every obligation in the tree
  is G4, and then it is G4;
* otherwise the root's grade comes from a **direct** re-check on the hybrid `Q_k`: an
  end-to-end proof (G4), or a bounded (G3) or sampled (G2) check of the root statement
  itself on `Q_k`, over the domain or sample recorded in `grades.lock`;
* the root's **effective** grade is the best of these, and the ratchet compares it with the
  previous step on the same domain or sample.

Root theorems must have an effective grade of G4. Root checks may have less.

A **realizability** obligation is only as strong as its witness's grade. A child contract
frozen with a G3 or G2 witness is marked **provisional**: it is believed satisfiable but not
proved so, and §14.1's argument holds for it only at that grade. It stays provisional until
some witness of it, adapter or leaf, reaches G4.

### 8.2a The grade of a caller of settled entries

An obligation whose code calls a settled entry `e` (§5.2a) is graded no higher than the
evidence for `e`. That evidence is the better of (a) the minimum grade of the live
obligations of `M`'s subtree (its compositions and its leaves' contracts) and (b) the
end-to-end grade of each root statement that pins `e`; for several statements the weakest
counts. A network concern of `e` (§16.9) shows in `M`'s own obligations, which are G1, and
so caps the caller through (a) unless `e`'s roots are proved end to end. Only the calls
§5.2a admits are recorded and capped; calls that older rules already admitted (a method of
a class the glue rewrites, or of an interface type) are guarded against withdrawal but not
capped. The obligation records what it relies on (`uses` in `grades.lock`: each entry with
its node and the obligation keys), and `regrade` recomputes the cap from those, so CI checks
it like any other grade. Missing evidence counts as G1. The cap never makes a grade drop
silently: the callee's grades are themselves under the ratchet and cannot drop, so the
caller's cap can only rise with them.

### 8.3 The ratchet

`grades.lock` records, for every obligation, its grade and the domain or sample behind it.
CI compares the new step with the previous one, and fails if any obligation's grade drops,
unless there is a signed downgrade entry: obligation, old grade, new grade, reason. This is
the same "list that may only shrink" pattern as `mutation_gaps.json`.

What counts as the same obligation across steps:

* a contract obligation is identified by the contract's digest;
* when a node is replaced by a re-decomposition (§6.4), its old obligations are retired,
  and each root statement's effective grade must not drop. That is the check that makes a
  re-decomposition safe to do automatically;
* when a human replaces a root (§6.3), the old root's obligations are retired, and the new
  root starts at G1 (with its strength unknown, §7.2) without that counting as a drop. The
  ratchet applies to it from its first recorded grade on.

The ratchet is about evidence, not about the code. A leaf replacing an adapter can only
keep or raise its node's grade. If a new leaf can be proved only at G2 where the adapter was
G4, the replacement waits, or a human signs the downgrade.

A grade says how well a statement is proved. It does not say how much the statement says: a
verifier can accept a proof of a statement that binds almost nothing [Vem26]. So
`grades.lock` carries a second column for each root statement,
`strength = certified-strong | certified-weak(witness) | unknown`, filled by the strength
certificate of §7.2. Strength is a property of the statement, and the statement is frozen,
so the value can only move from `unknown` to one of the certified values.

---

## 9. The hard parts

### 9.1 Thin root specifications, and old bugs pinned as required behaviour

**Problem.** Tests and documentation cover a fraction of the behaviour, and some of what
they cover is wrong. A root that is thin lets a refactoring change behaviour that users rely
on. A root that pins everything the old code does pins its bugs.

**Design.**

* Root theorems come only from evidence (§5.1). Observed behaviour without evidence is not
  frozen. It becomes an **unpinned observation**: a cluster of inputs with the behaviour
  HotSpot showed, listed for the human.
* The human triages each one into: **pin** (it becomes a root theorem, with the triage
  record as its evidence), **free** (the refactoring may change it; recorded in the
  observation-completeness list, §7.2), or **bug** (it becomes a tracked item outside this
  process; the root says nothing, so a fix later is not a relaxation).
* A refuted claim (the documentation says one thing, HotSpot does another) is never frozen
  in either reading until the human decides.
* A test that pins a behaviour that looks like a bug (§10.2 has one) is still evidence. It
  is frozen as stated. Fixing it later is a relaxation, with the relaxation file of §6.3.

**Residual risk.** Users rely on behaviour no one wrote down. The characterisation step
reduces this, but it can only show what its generators reach.

### 9.2 Aliasing and frame conditions

**Problem.** Arguments may alias each other or objects the system holds. A refactored
implementation may mutate where the old one copied, or keep a reference where the old one
did not.

**Design.**

* `Client` (§3.3) generates aliased arguments, because it lets a client pass the same
  reference twice, and pass back objects the boundary returned. So a root theorem quantifies
  over aliasing by construction.
* `Frame` (§3.5) says every object reachable from the client's roots looks the same through
  every boundary observer after the call, except the ones the contract modifies. A
  refactoring that starts mutating an argument fails this.
* "Keeps a reference" (later mutation through a retained alias) shows up as a frame
  violation of a *later* call in the same `Client` history, so the root theorems catch it as
  long as they are proved over `Client`, not over a single call.
* Freshness is an address comparison (`a ≥ h.size`). Allocation appends in the model, so it
  needs no separation logic.
* The differential harness must generate aliased inputs on purpose. It does not today
  (gap G-8). Korat-style generation [Boy02], which enumerates every structurally valid input
  up to a size bound from a validity predicate, would give all small client heaps with
  aliasing instead of hand-picked cases. The same enumeration gives G3 domains for
  heap-shaped inputs.

### 9.3 The order of external effects

**Design.** Effects are part of a contract as an interaction tree (§3.6), so their order is
part of the frozen statement. Writes to `stdout`/`stderr` are already ordered in `Heap.out`.
Effects that are `Env` questions need the traced interpreter (gap G-6). Bytes sent over
sockets need a native-call trace as well, and for stream sockets G-9 (§3.6). The rule for refactoring: two effects
may be reordered only if the frozen statement already allows both orders (the tree branches
on them). Otherwise reordering is a relaxation.

Buffered I/O needs care: a refactoring that changes buffering changes when bytes reach the
environment, and that is visible if the environment is a pipe that the program also reads.
The tree records flushes as effects when the boundary declares the stream observable at
flush granularity.

### 9.4 Architecture that leaks through reflection, stack traces and serialization

**Problem.** Some channels expose internal structure directly: class names, method names,
field layout, the call stack. Each one is a failure of the confinement that §4.1 relies on.
In the programming-languages literature this is the question of **full abstraction**:
whether two programs that no ordinary client can tell apart stay indistinguishable to a
more powerful observer [Pat19].

| channel | what leaks | example |
|---|---|---|
| reflection | class and member names, modifiers | `getClass().getName()`, `getDeclaredFields()` |
| stack traces | class and method names of every internal frame, line numbers | `Throwable.getStackTrace()`, logging that prints it |
| exception messages | names of internal methods and locals | "helpful" `NullPointerException` messages (JEP 358): `Cannot invoke "String.length()" because "<local1>" is null` |
| serialization | field names, types, `serialVersionUID`, class names | `ObjectOutputStream` of a boundary object |
| default `toString`, `hashCode` | class name, identity hash | `Object.toString()` on an internal object |
| class initialisation | the order and existence of static initialisers | a boundary call that now triggers a different `<clinit>` |

**Design.** Each channel is declared in `B`, by a human, as one of:

* **observable**: root statements may constrain it, and the observation-completeness list
  says whether they do. For serialization of boundary classes, a refactoring keeps the
  serialized form through a serialization proxy (`writeReplace`/`readResolve`) as the
  adapter, and the root statement is about the bytes written, as an effect.
* **unobservable**: root statements may not mention it. The declaration is part of
  `roots.lock`. In the terms of [Pat19], this chooses a weaker class of observers for the
  equivalence between the original and a hybrid: clients that do not use that channel.

The default for stack traces, reflection on internal classes, helpful-NPE text and default
`toString` of internal objects is **unobservable**, because no re-architecture can preserve
them. The differential harness must then compare outcomes *modulo* the unobservable
channels: exception messages are compared only where a contract constrains them, stack
traces never (gap G-7). jvm2lean already runs programs that look at a stack trace on its
second machine (`JVM/Threads.lean`), so a contract that does make a frame observable can
still be checked.

The harness today compares "down to the fields of every object involved". That is right for
validating the model on one program. It is wrong for comparing a hybrid with the original,
because a hybrid has different fields by design. The comparison between program versions
must go through boundary observers.

### 9.5 Loops that need invariants

**Problem.** A universal proof of a method with a loop needs an invariant, and a
refactoring writes new loops.

**Design.**

* The leaf prover (an agent) proposes the invariant, as in `Specs/TheAlgorithms/GCD.lean`,
  where the loop is proved by strong induction over a measure with a lemma about the lifted
  block states. The kernel checks it.
* Leaves are written to make invariants easy: one loop per method, the loop's state in
  locals (they become the lifted block's typed parameters), and a library of lemmas for
  common shapes (scan to first match, fold, copy). The library grows with the process and is
  untrusted.
* The JDK's own loops (`String.indexOf`, `StringBuilder.append`) are proved once, in
  `Specs/JDK`, and used as abstract children (`Math.abs` is the precedent).
* When no invariant is found, the obligation is graded G3 on a bounded domain, and the
  ratchet keeps it from silently dropping further. The root theorem it supports then needs
  its end-to-end proof (§5.6) to reach G4 another way, or it is a root check.
* The size limit on lifting (methods over a few thousand instructions are not lifted,
  `REPORT.md` §1) is a reason to split methods in the new architecture, and it should be one
  of the decomposer's criteria.

### 9.6 Concurrency

**Problem.** Theorems in jvm2lean are about one thread. The model has a second machine with
several threads (`JVM/Threads.lean`: the environment schedules, so a statement for every
`env` holds for every interleaving). It is trusted and tested against the JVM, and proved
equal to `run` on one thread, but there are no subject theorems over it yet.

**Design.**

* Each node declares a **threading mode** in its interface: *confined* (callers never share
  its objects across threads), *immutable* (all state is final after construction), or
  *shared*.
* Confined and immutable nodes use the contracts of §3, on one thread. Immutability is a
  contract property, stated with the frame: no call changes any observation of the object.
* Shared nodes use **rely-guarantee** contracts (§11): a rely (what other threads may do
  to the shared state between this thread's steps) and a guarantee (what this thread's steps
  do to it), stated over the multi-threaded machine. The composition rule is the standard
  one: each child's guarantee implies the others' rely.
* For a shared object that crosses the boundary, the root statement should be
  **linearizability** [Her90]: every concurrent history of boundary calls is linearizable
  with respect to the sequential root contract. That keeps the sequential root theorems
  usable for concurrent clients.
* Before building its own rely-guarantee library, G-9 should evaluate the port of Iris
  [Jun18] to Lean [IrisL26]. That port is a 2026 preprint, so its maturity is unknown. It
  would be an untrusted Lean library, so it fits the trust rules.
* Today, shared nodes are capped at G2 (the harness, with schedules from the environment),
  because the proof infrastructure over the multi-threaded machine does not exist (gap G-9).
  A re-architecture that turns shared state into confined or immutable state raises the
  grade, so the process prefers it.
* Java's memory model (data races, visibility without `volatile`) is not modelled by a
  sequentially consistent interleaving. Racy code *can* be proved in this model, but such a
  proof is unsound for the Java Memory Model. So before a proof on the threaded machine
  counts, the node must be shown race-free (every shared field accessed under a lock, or
  `volatile`, or final), by a race check or a ban on unsynchronised shared fields (gap G-33).
  A node that fails it is reported as unverified, never approximated.

### 9.7 Performance

Performance is outside the theorems, and this design does not try to prove anything about it.
It still has to be watched, because a re-architecture can turn a linear algorithm into a
quadratic one while every theorem stays proved. Adapters add calls and copies too.

* Each boundary entry gets a benchmark (JMH), run on HotSpot on every hybrid.
* Results go into a separate, unfrozen budget file. A regression beyond the budget fails a
  **separate** CI job that a human can override without touching any frozen file.
* The decomposer gets the benchmark results, so it can avoid architectures that need
  expensive adapters.

---

## 10. Worked example: Apache commons-lang3 3.22.0

### 10.1 Why this library, and which part

commons-lang3 is a widely used library that needs refactoring. `StringUtils.java` is a
9,467-line class with about 235 public static methods, 53 of them `@Deprecated`. In 3.18 the
project started moving its case-sensitive and case-insensitive string operations into a
new class `Strings`, with two singletons `Strings.CS` and `Strings.CI`. Most `StringUtils`
methods in that area now just delegate (`StringUtils.replace` calls
`Strings.CS.replace`). The library is half-way through a refactoring, which is the
situation this process is for.

jvm2lean already runs all of commons-lang3 3.22.0 against HotSpot: 3,381 methods, 12,035
cases, 0 mismatches, 0 unsupported (`REPORT.md`, "Other codebases"). It does not yet convert
it as a *subject* with proofs (gap G-10), so everything below is on paper.

The example takes one slice of the boundary: the six **search-and-replace** entries.

| entry | delegates today to |
|---|---|
| `StringUtils.replace(String, String, String)` | `Strings.CS.replace(…)` |
| `StringUtils.replace(String, String, String, int)` | `Strings.CS.replace(…, max)` |
| `StringUtils.replaceIgnoreCase(String, String, String)` | `Strings.CI.replace(…)` |
| `StringUtils.replaceIgnoreCase(String, String, String, int)` | `Strings.CI.replace(…, max)` |
| `StringUtils.replaceOnce(String, String, String)` | `Strings.CS.replaceOnce(…)` |
| `StringUtils.replaceOnceIgnoreCase(String, String, String)` | `Strings.CI.replaceOnce(…)` |

All six end up in one method, `Strings.replace(String, String, String, int)`, which calls the
virtual `indexOf(CharSequence, CharSequence, int)`. For `CS` that is
`CharSequenceUtils.indexOf`, which calls `String.indexOf(String, int)`. For `CI` it is a loop
over `CharSequenceUtils.regionMatches(…, ignoreCase = true, …)`, which for two `String`s
calls `String.regionMatches(true, …)`.

The current shape mixes three concerns in one class hierarchy: matching policy (case),
the replacement algorithm, and the public facade. The target architecture separates them.

### 10.2 Harvest

Citations are to the 3.22.0 sources and test sources from Maven Central
(`commons-lang3-3.22.0-sources.jar`, `-test-sources.jar`).

| id | kind | where | quote |
|---|---|---|---|
| E1 | javadoc | `StringUtils.java` 6280–6283 | "Replaces all occurrences of a String within another String. … A {@code null} reference passed to this method is a no-op." |
| E2 | javadoc example | `StringUtils.java` 6287–6294 | `StringUtils.replace(null, *, *) = null` … `StringUtils.replace("aba", "a", "z") = "zbz"` |
| E3 | javadoc | `StringUtils.java` 6334 | "@param max maximum number of values to replace, or {@code -1} if no maximum." |
| E4 | test | `StringUtilsTest.java` 2085–2086 | `assertEquals("f", StringUtils.replace("oofoo", "o", "", -5));` `assertEquals("f", StringUtils.replace("oofoo", "o", "", 1000));` |
| E5 | test | `StringUtilsTest.java` 2075–2076 | `final String str = new String(new char[]{'o', 'o', 'f', 'o', 'o'});` `assertSame(str, StringUtils.replace(str, "x", "", -1));` |
| E6 | javadoc | `StringUtils.java` 6756 | "Case insensitively replaces all occurrences of a String within another String." |
| E7 | test | `StringUtilsTest.java` 2233, 2242–2243 | the `assertSame` and `-5`/`1000` assertions again, for `replaceIgnoreCase` |
| E8 | api-contract (JDK) | `java/lang/String.java`, `regionMatches(boolean, int, String, int, int)` | the JDK's definition of a case-insensitive character match |

From these, the harvest produces root statements. Writing `S(a) = s` for "the reference
`a` is a `String` that reads `s` through `length`/`charAt`" (`JStr`, §3.5), and
`rep M t p r m` for the mathematical left-to-right, non-overlapping replacement of the first
`m` occurrences (all occurrences if `m < 0`) of `p` in `t`, where an occurrence at `i` is
decided by a **region-match predicate** `M t i p`. Matching is a predicate on regions, not a
per-character equality, because `String.regionMatches(true, …)` (E8) folds a supplementary
code point across a surrogate pair as a whole (the comment at `CharSequenceUtils.java`
30–36 describes this). `csM` is code-unit equality of the region; `ciM` is E8.

```lean
/-- R1 (E1–E5): replace with a limit, case-sensitive. -/
def R1 : (Env → Program) → Prop := fun Q =>
  ∀ env h, Client Q env h → ∀ (t p r : Value) (m : I32), StrOrNull Q env h [t, p, r] →
    ResultFits Q env h t p r m →                    -- sizes below 2³⁰ (see below)
    ∃ o, RunsEntry (Q env) StringUtils.replace_4 [t, p, r, .int m] h o ∧
    match o with
    | .returned (some v) h' =>
        (∀ ρ, Roots Q env h [t, p, r] ρ → FrameEmpty Q env h h' ρ) ∧   -- all the client holds
        (t = .ref .null → v = .ref .null) ∧
        (∀ ts, S t = ts → S' h' v = repOrSame csM ts (S? p) (S? r) m.toInt) ∧   -- value
        (∀ ts ps, S t = ts → S p = ps → ts ≠ [] → ps ≠ [] → r ≠ .ref .null → m ≠ 0 →
           NoMatch csM ts ps → v = t)                -- E5, generalised: same reference
    | _ => False
```

`repOrSame` is `rep`, except that it returns `ts` unchanged when `ts` is empty, `p` is null
or empty, `r` is null or `m = 0`: the literal reading of E2's examples. The other five
entries are stated the same way: R2 with `m = -1`, R3 and R4 with `ciM`, R5 and R6 with
`m = 1`.

`Roots Q env h args ρ` says that `ρ` is a set of values the client holds in `h` (by §3.3,
everything returned to it so far, plus whatever it allocated) and that it contains `args`.
Quantifying the frame over every such `ρ` is §3.5's frame with "everything the caller
holds" made explicit.

`ResultFits` bounds the length of the replaced result below `2³⁰`. The JDK's own
`StringBuilder` and `String` bytecode throws deterministically above a length that depends
on the string's internal coder: `2³¹ − 9` (`ArrayUtils.SAFE_MAX_ARRAY_LENGTH`,
`ArraysSupport.newLength`) for Latin-1 contents, and about `2³⁰` for UTF-16 contents, which
take two bytes per character (`StringUTF16.newBytesFor`). The model runs that bytecode, so
it would throw too. A statement may not mention the coder (it is JDK-internal
representation), so the bound is the smaller of the two, for every result.

The bound must also cover the old code's *buffer estimate*, not only the result. `Strings`
sizes its `StringBuilder` with `initialCapacity` (`Strings.java` 329–333), up to
`|t| + 64·(|r| − |p|)`, and the first non-Latin-1 append inflates that buffer, which throws
once the estimate passes about `2³⁰` even if the result would be shorter. So `ResultFits` is:
the result is shorter than `2³⁰`, **and** `|t| + 64·|r| < 2³⁰`. Inputs outside it are
**free**: R1 says nothing about them, so the new code may behave better there. This is a
precondition chosen to make the root true of `Q₀`, and it is part of what the human signs. That case is not "about resources", so it is not silently left out:
it is excluded by this precondition, and the observation-completeness list records it as
**free**. Whether the model reproduces a HotSpot `OutOfMemoryError` for large but legal
sizes is not claimed; G2 samples stay well below such sizes.

What the harvest reports to the human:

* **Thin spec, made thick by tests, then generalised by a human.** E3 documents only `-1`.
  E4 pins `-5` (and `1000`, which is a large positive limit, not a negative one). The
  frozen statement says every negative `max` means "no limit". That goes beyond what any
  quote covers: the evidence pins `-1` and `-5`. So the harvest proposes the
  generalisation, and it is frozen only because the human signs it in `roots.lock`, with the
  triage record as its evidence (§9.1). It is not frozen merely "because a test asserts it".
* **Identity is pinned, narrowly.** E5 is `assertSame` for one input: pattern not found,
  `max = −1`. R1 freezes identity for the not-found case in general, again as a signed
  generalisation. Identity in the *other* no-op cases (empty text, null or empty pattern,
  null replacement, `max = 0`) is pinned by no test, since E2 and the tests use
  `assertEquals`. It is listed as an unpinned observation for triage, and R1 states only the
  value there. Identity of the result in the *replaced* case is **free**, so R1 does not say
  the result is fresh.
* **The case-insensitive match is the JDK's.** `ciM` is defined by E8, not by
  `Character.toLowerCase`, and not character by character. `CharSequenceUtils` also computes a static
  `STRING_FOLDS_SUPPLEMENTARY_CASE` by probing the running JDK at class initialisation
  (`CharSequenceUtils.java` 37–38), so that non-`String` `CharSequence`s match the way
  `String` does. With the JDK pinned, this is a constant. For these six entries only
  `String` arguments occur, so the root statement can be stated through
  `String.regionMatches` directly, and the probe becomes an internal detail that the new
  architecture is free to drop.
* **Unpinned observations.** Characterisation on HotSpot finds, for example, the identity
  cases above, and how `ciM` treats characters whose case mapping changes length (`ß`,
  which `regionMatches` does not match against `SS`). The latter is already covered by E8,
  so nothing is left open there.
* **Leak channels.** For this slice, `B` declares class initialisation of non-boundary
  classes unobservable (§9.4). Without that declaration, §10.9's last point would not hold.

Grades at the start: R1 to R6 are proved for the original program at G4 once the JDK lemmas
they depend on exist: the loops of `String.indexOf`, `String.regionMatches` and
`StringBuilder.append` (G-15), and the `String` observer lemma (G-4). Until then they are
root checks at G3 and G2. The G3 domain has to fit §8.1's limits, so it is small: `t` up to
length 4 over `{a, A, ß}` plus a few strings containing the surrogate pair for U+10400 and
U+10428 (so that `ciM`'s whole-code-point folding is exercised), `p ∈ {"a", "A", "aa",
"𐐀"}`, `r ∈ {"", "z"}`, `max ∈ {-5, -1, 0, 1, 2, 1000}`: about 6,000 kernel replays per
entry. That is hours of CPU per entry at today's cost, which is why G-32 matters. G2 uses
the harness's samples.

### 10.3 Target architecture

```
 N0  ReplaceApi            the six StringUtils entries (frozen roots R1–R6)
  │    glue: null/empty/max guards, picks a Matcher, calls the Replacer, keeps identity on no-op
  │
  ├── N1  CsMatcher         Matcher.cs() : Matcher,  find(text, pattern, from) : int on it
  ├── N2  CiMatcher         Matcher.ci() : Matcher,  find(text, pattern, from) : int on it
  └── N3  Replacer          replace(text, pattern, replacement, max, Matcher) : String
```

`Matcher` is a new package-private interface with one method, `find`, and two static
factories, `cs()` and `ci()`. The interface type is **owned by N0**: it is part of N0's
design, so all three children's contracts may mention it without mentioning a sibling
(§3.8). N1 owns the entry `Matcher.cs()` and the class behind it, N2 owns `Matcher.ci()`. `Replacer` is a final class
with one static method. The deprecated `StringUtils` entries become one-line calls into
`N0`'s glue, which lives in a new package-private class `ReplaceApi`. `Strings.CS.replace`
and `Strings.CI.replace` are *outside* this slice's boundary, but they would be re-pointed at
the same glue once the `Strings` API is in the boundary.

### 10.4 Child contracts and the composition proof

**The matcher property.** For a region-match predicate `M`, an object `r` **finds by `M`**
in a program family `Q` if every call of `find` on it behaves as follows:

```lean
/-- `r` was obtained in heap `h₀`; from then on, every call of `find` on it behaves so. -/
def FindsBy (M) (Q : Env → Program) (env : Env) (r : Value) (h₀ : Heap) : Prop :=
  ∀ h, ClientOf Q env Matcher h₀ h → ∀ t p (ts ps : List UInt16) (from : I32) ρ,
    S t = ts → S p = ps → ps ≠ [] → 0 ≤ from.toInt → from.toInt ≤ ts.length →
    Roots Q env h [r, t, p] ρ →
    ∃ h', RunsEntry (Q env) Matcher.find [r, t, p, .int from] h
            (.returned (some (.int (firstMatch M ts ps from))) h') ∧
          FrameEmpty Q env h h' ρ
```

`firstMatch` returns the least `i ≥ from` where `M ts i ps` holds, or `-1`. The heap may
change (the first call can initialise internal classes, for example `CharSequenceUtils`,
whose `<clinit>` allocates two strings and sets a static), but nothing the caller can
observe does: that is `FrameEmpty`. "Heap unchanged" would be too strong here, and no
adapter over the old code could meet it.

`ClientOf Q env Matcher h₀ h` is the pre-state: `h` is reachable from `h₀`, the heap in which
`r` was obtained, by the **most general client of the `Matcher` interface** (calls of
`find` on `r`, and any other code), with a rely condition that other code does not touch
the matcher's private state. Starting from `h₀` matters: a statement about `r` in heaps from
before `r` existed could not be proved. The frame is over `ρ`, everything the caller holds,
not only the arguments: the replacer's loop holds its `StringBuilder` and the replacement
string across each `find`, and both must be untouched. The rely is discharged by
encapsulation (private fields, no reflection on them, checked by the concern scan of
§14.6). This pre-state holds wherever `find` is called: in N0's glue, and in N3's loop,
whose intermediate heaps a single-heap `GlueInv` would not describe. It is also what lets a
stateful child prove its own internal invariant without its parent mentioning it (gap G-34).

**N1 / N2.** N1's contract, under its own pre-state `ClientOf N1` (§3.8): a call of
`Matcher.cs()` returns `.returned (some r) h₁`, with an empty frame, and
`FindsBy csM Q env r h₁`. The anchor is `h₁`, the heap *after* the call, where `r` exists.
N2's is the same with `Matcher.ci()` and `ciM`. Because the glue works from root states,
composition needs a **bridging lemma** for each interface the glue relies on: N1's, N2's,
and `Matcher`. For each such `I`: if `Client Q env h₀`, then every heap `h` the glue reaches
from `h₀` satisfies `ClientOf Q env I h₀ h`. A client of the boundary is a client of each
interface it reaches, given that only the interface's own code touches its private state.
That lemma is one of N0's composition obligations; it follows from the rely and the concern
scan. For `Matcher` it is what supplies `ReplaceSpec`'s pre-state, with `h₀` the heap
`cs()` or `ci()` returned. The precondition `ps ≠ []` is established by the glue (an empty pattern is a no-op),
so neither child handles the empty pattern.

**N3: `Replacer.replace`.** This contract is **higher-order**: it is stated for *any*
`Matcher` object that finds by some `M`, not for N1's and N2's objects only.

```lean
def ReplaceSpec : (Env → Program) → Prop := fun Q =>
  ∀ env h₀ h M mobj, ClientOf Q env Matcher h₀ h → FindsBy M Q env mobj h₀ →
  ∀ t p r ts ps rs (m : I32) ρ, S t = ts → S p = ps → S r = rs → ps ≠ [] → m ≠ 0 →
    firstMatch M ts ps 0 ≠ -1 → ResultFitsS ts ps rs m → Roots Q env h [t, p, r, mobj] ρ →
    ∃ v h', RunsEntry (Q env) Replacer.replace [t, p, r, .int m, mobj] h (.returned (some v) h') ∧
      S' h' v = rep M ts ps rs m.toInt ∧ FrameEmpty Q env h h' ρ
```

`ResultFitsS` is `ResultFits` stated on the abstract strings: the result is shorter than
`2³⁰`.

This is assume-guarantee in miniature: the replacer *relies* on the matcher preserving the frame
and returning first matches, and *guarantees* the replacement.

**Composition.** `compose_N0 : HasGlue Q N0.glue → N1.contract Q → N2.contract Q →
ReplaceSpec Q → R1 Q ∧ … ∧ R6 Q`. The proof follows the glue's control flow:

1. `text` null: the glue returns `text`. That gives `v = .ref .null`.
2. `text` empty, `search` null or empty, `replacement` null, or `max = 0`: the glue returns
   `text`. That gives R1's value conjunct, since `repOrSame` returns `ts` in these cases.
   (It also gives `v = t`, which R1 does not ask for here: identity in these cases is
   unpinned, §10.2.)
3. Otherwise the glue obtains the matcher (`Matcher.cs()` or `Matcher.ci()`) and calls
   `find(text, search, 0)`. If it returns `-1`, the glue returns `text` (`v = t`). This
   needs `FindsBy`'s empty frame, so that `t` still reads `ts` afterwards and "the same
   reference" still means "the same string".
4. Otherwise the glue calls `Replacer.replace(…, matcher)`, and `ReplaceSpec` gives the
   result. `rep M ts ps rs m` agrees with R1's because the matcher finds by the entry's `M`.

No step looks inside N1, N2 or N3. Every call is a `Runs` hypothesis. The glue has no loop,
so its lifted form has a closed form (`JVM/Closed.lean`), and the proof is a case split per
block, like `gcd_correct`'s entry blocks.

The checks of §7 on this decomposition:

* **Needed conjuncts.** Dropping the frame from `FindsBy` breaks step 3. An earlier draft
  of `ReplaceSpec` also said the result is `fresh`; composition does not need it, because R1
  does not pin identity in the replaced case, so the check drops it. That is §7.3 doing its
  job.
* **Vacuity.** Each precondition has an example input from E2.

### 10.5 Realizability

* **N1** has an adapter witness: `cs()` returns an object whose
  `find(t, p, from) = CharSequenceUtils.indexOf(t, p, from)`, which is the old code. The
  proof needs `String.indexOf(String, int)`'s contract, proved once in `Specs/JDK` (a loop:
  §9.5). Until then, N1's realizability is G3, so N1's contract is frozen as
  **provisional** (§8.2).
* **N2** has an adapter witness: `ci()` returns an object whose
  `find(t, p, from) = Strings.CI.indexOf(t, p, from)`, the old code. Its proof needs
  `String.regionMatches(true, …)`'s contract (E8), also once in `Specs/JDK`. Provisional
  too, until then.
* **N3** has **no** adapter witness. The old algorithm lives in
  `Strings.replace(String, String, String, int)`, which calls the virtual `this.indexOf`.
  That makes it parametric over `Strings` subclasses, not over `Matcher`, and `Strings` has a
  private constructor (`Strings.java` 351), so an adapter cannot make a `Strings` that
  delegates to an arbitrary `Matcher`. The old code realizes `ReplaceSpec` only for the two
  matchers it already has. That is weaker than the contract.

  The choices are: weaken N3's contract to the two known matchers (closed-world), or give a
  direct witness. The process takes the direct witness, because the contract as stated is
  what keeps N3 independent of N1 and N2. The witness is a 15-line leaf with one loop over
  `find` and `StringBuilder.append`. Its proof needs the `StringBuilder` lemmas (G-15) and
  the `String` observer lemma (G-4), so until those exist it is G3 and N3 is provisional.
  That is the worked example of a contract the old code cannot realize. It is caught at
  §5.4, before freezing, so no frozen statement had to change.

### 10.6 The first hybrid

`Q₁` contains:

* `ReplaceApi` (N0's glue), new;
* the six `StringUtils` entries, now calling `ReplaceApi`;
* `CsMatcherAdapter` and `CiMatcherAdapter` (N1 and N2's witnesses), new, calling old code;
* `Replacer` (N3's direct witness), new;
* everything else in commons-lang3, unchanged. `Strings.replace` is no longer called by the
  six entries, but it still exists for its own callers.

What runs on `Q₁`:

1. regenerate, lift, re-run the axiom audit;
2. re-check `R1 … R6` on `Q₁` end to end (§5.6). The composition certificate is G4, but the
   three children are G3 while the JDK lemmas are missing, so no compositional grade is
   defined (§8.2). The roots are therefore re-checked **directly** on `Q₁`, at G3 over the
   same domain as on `Q₀`, and at G2 on the same samples. The effective grade is G3 on the
   same domain, *the same as on `Q₀`*, so the ratchet passes;
3. the differential harness on `Q₁` against HotSpot, on the six entries;
4. the regression comparison: `Q₀` and `Q₁` on the same inputs, through boundary observers
   (the string's contents and the identity facts R1 pins). The comparison must not look at
   fields, since `Q₁` has classes `Q₀` does not (gap G-7);
5. the JMH budget for the six entries: `Replacer` allocates one `StringBuilder` like the old
   code, so no regression is expected. The adapters add one virtual call per match.

### 10.7 Recursion and leaves

* N1 and N2 are leaves. `CsMatcher.find` is one call to `String.indexOf`. `CiMatcher.find`
  is a loop over `String.regionMatches(true, i, p, 0, p.length())`. That loop has the
  invariant "no match at any `j` with `from ≤ j < i`", and it uses the same lemma library as
  `Replacer`. Both replace their adapters in `Q₂`.
* N3 is already a leaf (its witness was new code).
* When `String.indexOf`, `String.regionMatches` and `StringBuilder.append` are proved in
  `Specs/JDK` (G-15), and the `String` observer lemma exists (G-4), every obligation in this
  slice reaches G4. R1 to R6 become root theorems, promoted from root
  checks with no change to their digests, because the promotion changes only their grade.

### 10.8 Grades through the example

| obligation | `Q₀` | `Q₁` | `Q₂` | with G-15 and G-4 |
|---|---|---|---|---|
| R1–R6 (effective, direct re-check) | G3 | G3 | G3 | **G4** |
| N0 composition | n/a | G4 | G4 | G4 |
| N1 contract | n/a | G3 (adapter, provisional) | G3 (leaf, provisional) | G4 |
| N2 contract | n/a | G3 (adapter, provisional) | G3 (leaf, provisional) | G4 |
| N3 contract | n/a | G3 (leaf, provisional) | G3 (leaf, provisional) | G4 |

A contract stays provisional until some witness of it, adapter or leaf, reaches G4; the
leaf replacing the adapter does not end it by itself.

Each G3 entry is over its own recorded domain. The ratchet compares each obligation with
itself across steps, never across domains.

No obligation drops at any step, so no human signature is needed after `roots.lock`.

### 10.9 What the example shows

* A frozen root can pin identity (E5) and odd but tested behaviour (E4) without stopping the
  refactoring, as long as the glue keeps them.
* A higher-order child contract (N3) is what makes siblings independent, and it is also what
  the old code cannot realize. The process catches that before freezing.
* The parts of the proof that are hard (JDK loops) are proved once and reused, and the grade
  table shows exactly what waits on them.
* The internal static probe `STRING_FOLDS_SUPPLEMENTARY_CASE` disappears from the new
  architecture without any theorem noticing, because class initialisation of internal
  classes is declared unobservable for this boundary (§9.4, §10.2).

---

## 11. Prior work, and what this design takes from it

The full survey is `RELATED_WORK.md`: more than 60 works with links, what each one does, the
nearest neighbours of this design, and what is new here. Bracketed keys in this document,
such as [Ban05], refer to its reference list (§5 there). `ENTERPRISE_APIS.md` has the prior
work on assume-guarantee contracts for services, specification matching and migration toward
existing APIs. The table below is only the short record of what this design takes from
each line of work.

| work | what is taken | where |
|---|---|---|
| Refinement calculus (Back, Morgan), Event-B (Abrial) | Stepwise refinement from an abstract specification. Proof obligations per refinement step. Every intermediate model is consistent. Event-B's split into consistency, refinement and witness obligations is the source of §5.3 to §5.4 | §5 |
| Data refinement, simulation relations (Hoare 1972; de Roever and Engelhardt, *Data Refinement*, 1998) | Abstraction relation, coupling invariant, forward simulation | §4 |
| Rely-guarantee (Jones), assume-guarantee contracts (Benveniste et al.) | Contracts with assumptions on the environment and other components; composition rule | §9.6, N3 in §10.4 |
| CertiKOS certified abstraction layers (Gu et al., POPL 2015) | Each layer is an interface, implemented against the layer below and proved by simulation. The hybrid with adapters is a stack of such layers | §4.2, §5.6 |
| Regression verification (Godlin and Strichman), relational program logics (Benton; Barthe et al.) | Comparing two versions of a program, rather than each against a spec. Used for the `Q₀` vs `Q_k` comparison through boundary observers | §5.6, §10.6 |
| JML and KeY | Java-level contract vocabulary: `requires`, `ensures`, `assignable` (frame), `signals` (exceptions), model fields defined by observers, `\fresh` | §3 |
| Proof repair (Ringer et al., "QED at Large" 2019; PUMPKIN Pi, Ringer et al. 2021) | Proofs change and statements do not. A new hybrid gets its proofs re-run, and repaired when they fail; the statements' digests stay | §2, §6.2 |
| Interaction trees (Xia et al., POPL 2020) | Effects as a tree of questions and answers | §3.6 |
| Parnas and Clements, "A rational design process: how and why to fake it" (1986); Twin Peaks (Nuseibeh 2001) | Top-down is the shape of the record, not the order of discovery; specification and architecture evolve together | §14 |
| Dependency-directed backtracking (Stallman and Sussman 1977); CDCL, non-chronological backjumping and learned clauses (Marques-Silva and Sakallah, GRASP 1999) | Climb to the decision that caused a failure, not to the most recent one; record what was learned so it is not repeated | §14.3, §14.5 |
| CEGAR (Clarke et al., CAV 2000) | A failure at the concrete level yields a counterexample that refines the abstraction above it | §14.2 |
| Morgan, *Programming from Specifications* (feasibility, miracles) | A specification no program meets must be detected before anything is built on it | §14.1 |
| Boehm's spiral model (1988) | Spend effort early on the riskiest unknowns, with prototypes | §14.6 |
| AND-OR search and AO\* (Nilsson 1971; Martelli and Montanari 1973) | Solution subtrees in a tree of alternative decompositions, each of which needs all its parts solved | §15 |
| HTN planning (Erol, Hendler and Nau 1994) | Abstract tasks refined by methods into subtasks, with backtracking over methods | §15 |
| HyperTree Proof Search (Lample et al., NeurIPS 2022) | Best-first search over goal/subgoal hypertrees, with a learned policy proposing expansions and a learned value guiding selection | §15.3 |
| MCTS (Coulom 2006) and UCT (Kocsis and Szepesvári 2006) | Selection that balances exploiting promising splits with exploring untried ones | §15.3 |

---

## 12. What jvm2lean supports today, and what is missing

"Today" is jvm2lean at `d84481a`, the baseline this design was written against; §12.3a gives the current pin. Since jvm2lean is still work in progress, some of these
may change. Missing items are listed as gaps. None of them changes the JVM model or the
converter (out of scope), and none relaxes a trust rule: every gap is either an untrusted
Lean library, a script, or a mode of an existing harness.

### 12.1 Supported

| need | in jvm2lean |
|---|---|
| Convert compiled classes, with the JDK as bytecode | `tools/`, `scripts/convert.sh` |
| Statements for every environment | `JVM.Env`, used in every `Specs` theorem |
| Explicit outcomes, including `unsupported` | `JVM.Outcome` |
| Lifting generic in the program, given a certificate | `JVM/Lift.lean`, `lift_correct` |
| Calls as abstract facts inside a proof | `AStep.call`, `Runs`; the `Math.abs` use in `GCD.lean` |
| Loop proofs by induction over lifted blocks | `Specs/TheAlgorithms/GCD.lean`, `loop` |
| Closed forms for loop-free code | `JVM/Closed.lean` |
| Concrete-run proofs (the G3 mechanism) | `calls_of_run`, `kernel_rfl`, `tests2lean.py` |
| Evidence citations, checked | `check_evidence.py`, `registry.json` |
| Test assertions to theorems, nothing dropped silently | `tests2lean.py` |
| No `sorry`, axioms or `native_decide` | `lake exe audit`, `scripts/forbid.py` |
| Differential testing against HotSpot | `Harness.java`, `scripts/subjecttest.sh`, `others.sh` |
| A ratchet that only shrinks | `mutation_gaps.json` and its gate |
| Standard stream output, in order | `Heap.out` |
| A multi-threaded machine, tested | `JVM/Threads.lean` |
| Stack traces of the program, modelled | the second machine; `Env.callers` |
| Generated code pinned | `Gen.digest`, `gendigest.py` |

### 12.2 Missing

| id | gap | needed for | size |
|---|---|---|---|
| G-1 | Resolve entries by name, with a generated uniqueness lemma per program | §3.2; every frozen statement | S |
| G-2 | `RunsEntry` for instance methods (receiver first), not only static `Calls` | §3.2; any object API | S |
| G-3 | `BlockSim` certificates stated for any `Q` with `HasGlue Q`, not only `Gen.Prog` at its ids | §5.3, composition for all programs | M |
| G-4 | Lemma: the `String` field decoder equals the `length`/`charAt` observer form, for the pinned JDK | §3.5; practical string contracts | M |
| G-5 | Statement digests computed from elaborated terms; `roots.lock`, `tree.lock` | §6 | S |
| G-6 | Traced interpreter `runT` with a proof that it equals `run` (logs environment questions). Covers `Env` questions only; bytes sent over sockets need a second stage, a native-call trace (on the one-thread machine for datagrams; on the machine with threads, which depends on G-9, for stream sockets) | §3.6, §9.3; effects other than stdout | L |
| G-7 | Harness mode that compares two program versions through boundary observers, modulo unobservable channels | §5.6, §9.4 | M |
| G-8 | Harness generators for aliased arguments and client histories (sequences of boundary calls) | §9.2, §3.3 | M |
| G-9 | Proof support for rely-guarantee over `JVM/Threads.lean` (evaluate Iris in Lean as the base first). Also the prerequisite for any proof about stream-socket effects, which run only on that machine | §9.6, §3.6 | L |
| G-10 | commons-lang3 (or any second codebase) as a subject with lifting and `Specs`, not only differential | §10 | M |
| G-11 | `tests2lean` for `String` literals, `assertSame`, `assertNull` | §5.1, §10.2 | S |
| G-12 | `Client` and `bootHeap` in Lean (the start-up heap is replayed by `Boot.java`; tests use `{}` today) | §3.3 | M |
| G-13 | `grades.lock` and its gate (the ratchet of §8.3), on the `mutation_gaps.json` pattern | §8 | S |
| G-14 | Spec-mutant coverage: mutate the subject's bytecode and check which mutants the roots still admit | §7.2 | M |
| G-15 | JDK loop lemmas: `String.indexOf`, `String.regionMatches`, `StringBuilder.append` | §9.5, §10 | M each |
| G-16 | Decomposer and leaf-prover agents, with protocols like `agent/PROTOCOL.md` | §5.2, §5.7 | L |

S is days, M is a week or two, L is more, for one person who knows the code base. These are
guesses.

Gaps G-17 to G-26 concern services, libraries and other dependencies outside the program.
They are defined in `ENTERPRISE_APIS.md` §11.

### 12.3 A suggested order

1. G-1, G-2, G-5, G-13: frozen, name-based statements and the grade ratchet. With these the
   invariant of §2 can be checked, even before any decomposition.
2. G-15, G-4: the JDK lemmas that most string-heavy code needs. They come early because
   they are shared infrastructure for every later proof. On Vero, a benchmark of
   repository-scale verified Lean projects, agents passed most individual specifications but
   failed whole repositories for lack of shared invariants and reusable lemma libraries, not
   for lack of local proof skill [Ye26a].
3. G-10, G-11, G-12: a second subject, with its tests harvested and client pre-states.
4. G-3, G-7: composition for all programs, and the version-to-version harness. These are
   what make hybrids trustworthy.
5. G-16: the agents. They come last, because everything they produce is checked by the
   pieces above.
6. G-6, G-8, G-9, G-14: effects, aliasing generators, concurrency, spec coverage, as the
   subjects need them.

### 12.3a Status at the m12 cycle (2026-12-02)

architect's pin moved to jvm2lean `7db7ed4` (branch `m12`, which merges into `main` with the
next pipeline cycle). There, these gaps are closed upstream. Each is detected at run time by
a probe in `capabilities.json`, not assumed:

| gap | issue | what landed | probe |
|---|---|---|---|
| G-1 | #1 | `JVM/Entry.lean`: `Resolves`, entries by name, `Resolves.unique` | `def Resolves` |
| G-2 | #2 | `RunsEntry` for instance methods, receiver first | `def RunsEntry` |
| G-3 | #3 | `JVM.HasGlue Q c g m h`, `calls_iff_of` for any `Q` (static methods) | `structure HasGlue` |
| G-4 | #9 | `Specs/JDKString.lean`: `strUnits_iff_observed` (field form iff observer form) | that theorem |
| G-7 | #5 | `jvm2lean compare`: two versions through observers, unobservable channels named | `case "compare"` |
| G-8 | #11 | aliased-argument and sequence cases (`-Djvm2lean.extra`) | `jvm2lean.extra` |
| G-10 | #6 | Apache Commons Lang as a lifted subject with `Specs/CommonsLang` | `Specs/CommonsLang*` |
| G-11 | #7 | `tests2lean` for `String` literals, `assertSame`, `assertNull` | (no gate needs it yet) |
| G-14 | #15 | `jvm2lean speccover` and the `spec_gaps.json` ratchet | `case "speccover"` |
| G-15 | #10 | `indexOf_units`, `regionMatches_runs`, `StringBuilder` lemmas, on stated domains | those theorems |
| (G-6 part) | #12 | record a method's network exchanges on HotSpot, replay them in `Env` | `case "record"` |
| (G-9 part) | #13 | client and HTTP server over loopback, run on the threaded machine; proofs still need G-9 | (documentation) |

Still open: G-6 (`runT`, #4), G-12 (`Client`, `bootHeap`, #8), G-9 (rely-guarantee, #14;
its first stage has landed), and the HTTP-level lemmas (#16, #17).

What the probes do and do not establish:

* **They are textual.** A probe finds a definition or theorem in the checkout's sources; it
  does not build them. The comments on #9 and #10 say the proofs were checked in scratch and
  that the repository build needs the next conversion, and the pinned commit has no CI
  result. So on a machine with Lean, a gate whose probes pass can still fail because the
  pin does not build. Such a failure is reported as the tool's, not as the agent's work.
* **Composition stays unavailable.** `HasGlue` and the generated `calls_iff_of` (written into
  `Gen/`, which is not committed, so no probe can see it) cover static methods only. A
  capability `composition_instance_methods` (#3, not delivered) is required by the
  composition gate, because children are usually called through an object, as in the demo.
* **The JDK lemmas hold on stated domains.** `indexOf_units` for `String.indexOf(int)`;
  `regionMatches_runs` for Latin-1 strings, offsets 0 and regions of at most 7 bytes; the
  `StringBuilder` lemmas for Latin-1, a builder within its first 16 bytes and `toString` of
  a non-empty builder. A proof that uses them is graded on those domains (§8.1). The probe
  requires all three lemma families.

Nothing in the cloud container runs Lean, so every Lean-backed gate still reports
"unavailable" there.

### 12.4 Gaps found in review

| id | gap | needed for | size |
|---|---|---|---|
| G-32 | Symbolic bounded checking: decide a statement over a finite domain without one kernel replay per input | §8.1, §10.2 G3 domains | L |
| G-33 | Race check for nodes proved on the threaded machine (or a ban on unsynchronised shared fields) | §9.6 | M |
| G-34 | `ClientOf N`: the most general client of a node's interface, with a rely discharged by encapsulation | §10.4, stateful children | M |

---

## 13. Open questions

* **How big is `B`?** For commons-lang3 the whole public API is about 4,000 methods. A root
  with that many entries is a lot of harvesting. One option is to re-architect one slice at a
  time (as in §10), with the rest of the library as an unchanged child. That is allowed by
  the design, since an untouched part of the old code is just a frontier node with the old
  code as its own witness.
* **Root checks forever?** Some behaviour may never be proved universally (floating-point
  formatting, for example). The design keeps such statements as root checks with a ratchet.
  Whether that is acceptable for a given system is a human decision.
* **Cost of the end-to-end re-check.** Every hybrid regenerates and re-lifts the whole
  program. For TheAlgorithms that is hours with `LIFT=full`. An incremental mode (re-lift only
  changed classes, keep certificates for unchanged ones) would help, and depends on G-3.
* **JDK version.** Everything is pinned to one JDK (25.0.2 on macOS arm64). A system that
  must run on several JDKs needs its root statements to hold on each, which means one
  program family per JDK.

---

## 14. When the bottom reveals what the top missed

A top-down split is made with what is known at the top. Some facts only show up near the
bottom: a static cache that two siblings both depend on, a reflective lookup by class name,
an effect order that crosses a boundary the split drew, a loop no one can prove at the
contract the parent chose. And the right fix may belong near the top of the tree, not where
the problem showed up.

This section says what the process does then. In short: it does iterate, and the fix can be
made at any level up to the first split under the root. But the iteration is bounded and
cannot oscillate, and it never touches the root theorems or the last good hybrid.

Parnas and Clements put the attitude well: a rational top-down design process is something
to *fake*. The final record (the tree, the contracts, the proofs) has the shape of a
top-down derivation, even though the discoveries that shaped it came in any order. Twin
Peaks (Nuseibeh 2001) says the same about requirements and architecture, which evolve
together. The process below makes the faking mechanical and safe.

### 14.1 Two facts that limit the damage

**The root is always realizable.** Root theorems are proved on the original program `Q₀`
before anything is frozen (§5.1). So whatever is discovered later, there is a program that
satisfies every root theorem: the old one. For root *checks*, `Q₀` satisfies them at the
grade they hold, and no more. A discovery at the bottom can show that a
*decomposition* was wrong. It cannot show that the root theorems were impossible. (It can
show that they were *incomplete*, which is §14.7.) The one exception is a root a human has
**replaced** (§6.3): `Q₀` does not witness it, and its realizability rests on the witness
given when it was replaced.

**Every frozen node is realizable, at its witness's grade.** No child contract is frozen
without a witness (§5.4), usually an adapter around the old code. With a G4 witness the
contract is proved satisfiable; with a G3 or G2 witness it is **provisional** (§8.2):
believed satisfiable, and the arguments of this section hold for it only at that grade. A
provisional contract that later proves impossible is a discovery like any other (§14.2),
and is handled by a climb. Every hybrid in the history is a valid program in which every
root theorem is proved, and the most recent one, the **last good
hybrid**, stays the system's state while any rework goes on. A failed leaf or a withdrawn
split never leaves the system without a proved version.

Together these turn a bottom-level surprise from "the design is broken" into "a part of the
tree must be redone". The rest of this section is about which part, and at what cost.

### 14.2 What a discovery is

A discovery is one of these events, at some node `n`:

| event | example |
|---|---|
| **leaf infeasible**: no leaf code for `n` meets its contract, although the adapter did | the adapter met the contract only because the old code shared a static cache with a sibling's old code |
| **sibling coupling**: proving `n` needs a fact about a sibling's internals | two siblings both read and write one piece of mutable state that the split put on both sides |
| **effect order**: `n`'s effects interleave with a sibling's in an order no single contract fixes | a log line in one child that must come before a file write in another |
| **leak**: `n` depends on a channel §9.4 declared unobservable, or exposes one | old code looks up a class by name with `Class.forName`, and the name changes |
| **proof wall**: the contract is true but too hard to prove at the grade it needs | a loop invariant that only holds with a fact the parent's contract does not provide |
| **root gap**: a behaviour users depend on, not covered by any root statement | found by the differential harness on a hybrid, or reported by a user |

Each event comes with an **explanation**: the set of frozen contracts its failure depends on.
For a failed proof, that is the contracts it uses as hypotheses. For a counterexample, it is
the contracts of the nodes on the call path of the failing run. This is the same move as in
CEGAR (Clarke et al. 2000): a failure at the concrete level is analysed for which
abstractions above it caused it, and those are what get refined.

### 14.3 How far to climb

The fix belongs at the **lowest ancestor whose own contract can express it**. Formally, for
an event at `n` with explanation `E`:

1. Let `A` be the lowest common ancestor of `n` and every node whose contract is in `E`.
   No split below `A` can fix the event, because every split below `A` sees only part of what
   went wrong.
2. Check that `A`'s **own** contract allows the fix: is there a decomposition of `A`, with
   the lesson of §14.5 built in, that meets `A`'s frozen contract? The realizability check of
   §5.4 decides this: propose the new split of `A` and look for witnesses.
3. If `A`'s contract forbids the fix (for example, it fixed the order of two effects that the
   fix needs to swap), move to `A`'s parent and repeat.
4. The climb stops at the latest at the **first split under the root**, the decomposition of
   the root node itself. That split can always be redone, because the root theorems are
   realizable by `Q₀` (§14.1), except a root a human has replaced (§6.3), whose
   realizability rests on its own witness. Only if the fix needs a different *root
   statement* does it go to a human, as a relaxation or replacement (§6.3) or a new
   statement (§14.7).

This is dependency-directed backtracking (Stallman and Sussman 1977), also called
non-chronological backjumping in SAT solvers (GRASP, Marques-Silva and Sakallah 1999): go
back to the decision that caused the conflict, not to the most recent decision. It is what
makes "the fix may have to be implemented closer to the top" a normal operation: the climb
goes directly to the level the explanation names, without trying each level in between.

Event-B practice is similar. When a refinement's proof obligations cannot be discharged,
Abrial's method is to go back and change the more abstract model, and the Rodin platform
reuses every proof whose obligation did not change. §14.4 is the equivalent here.

### 14.4 What survives a climb

When the split of `A` is withdrawn and re-proposed, nothing outside `A`'s subtree is
touched, because the composition certificates above `A` mention only `A`'s contract, which
is unchanged. Inside the subtree, every node is classified by comparing digests:

| node in the old subtree | in the new decomposition | what happens |
|---|---|---|
| contract digest reappears unchanged | a child (or deeper node) with the same contract | its whole subtree **survives**: code, proofs, grades. Only the composition certificate it plugs into is new |
| contract changed | a node whose contract is close to an old one | **proof repair**: the old leaf code and proofs are the starting point. The obligation is new, so it starts at G1 and is re-graded, and the root's effective grade must not drop (§8.3) |
| no counterpart | | **retired**: its code goes back behind an adapter, or is deleted. Its grades are retired with it |

The decomposer is told to reuse old contracts verbatim wherever it can, because each reuse
saves a subtree. The cost of a climb is therefore not the size of `A`'s subtree but the size
of the part whose contracts actually change. Proof repair (Ringer et al. 2019) is the tool
for that part. Proofs stated through observers (§4.1) carry over a representation change
much better than proofs that read fields, which is one more reason for that rule.

The hybrid that results is checked like any other (§5.6). Until it passes, the last good
hybrid remains the state of the system.

### 14.5 Why it cannot oscillate

A naive process could climb to `A`, re-split it, descend, hit the same problem, climb again,
and so on. Three rules prevent that.

**Lessons are kept.** Every climb records a **lesson** at `A`: a constraint on all future
decompositions of `A`, derived from the explanation. Examples: "the cache in `X` and its
readers must be in one child", "the log line and the write must be ordered in one contract",
"`Class.forName("…Foo")` pins the name `Foo`". A lesson is a learned clause, in SAT terms:
it says what not to do again. The decomposer must respect all lessons at `A` and at its
ancestors, and a mechanical check rejects a proposal that violates one. Lessons are never
deleted automatically.

Lessons and budgets are keyed by **contract digest**, not by node id, so they survive a
withdrawal: when `A`'s split is withdrawn, the lessons recorded at nodes in its subtree are
carried up to `A` (they still describe concerns under `A`), and a later node with a contract
digest seen before inherits that contract's lessons and remaining budget. Otherwise a
re-decomposition would reset the bookkeeping that bounds it.

**Lessons are finite.** Each lesson names a concern in the old code (a static field, an
effect pair, a reflective name, a shared object). The set of such concerns is finite, and
the concern scan of §14.6 lists most of them up front. A climb that would record a lesson
already recorded at `A` is not a new climb. It is a bug in the decomposer, and it goes to a
human. So the number of climbs to any node is bounded by the number of concerns under it.

**Climbs only go up from where the evidence points.** The climb target is computed from
the explanation (§14.3), not chosen by an agent. Descending again happens only through new
proposals that respect the lessons. A pair of levels can therefore not alternate forever:
each return to the upper level adds a lesson there, and lessons only grow.

**Revisits for cost leave a nogood too.** The search of §15 may withdraw a split not
because something failed, but because another alternative now looks cheaper (§15.3). Such a
revisit records the withdrawn split's digest as a **nogood** at `A` (that split is not
proposed again unless a human clears it), and it is charged to a separate, small revisit
budget. So two splits cannot alternate on cost alone, and revisits do not use up the budget
meant for discoveries.

On top of that, a hard budget: a contract may be re-decomposed at most `k` times (say 3),
counted across every node that has carried it. After that, the process stops on that
subtree, keeps the last good hybrid, and asks a human, with the lessons so far as the
explanation. Because budgets and lessons are carried up on withdrawal, the work before a
human is involved is bounded by `k` re-decompositions per distinct contract on the path from
the discovery to the first split under the root, plus the revisit budget, and the set of
distinct contracts that can be proposed shrinks with every lesson and nogood.

### 14.6 Finding it early instead

Late discoveries are expensive in proportion to how high they climb. The process spends
effort early on the riskiest unknowns, as in Boehm's spiral model, with these probes. All of
them run **before** a split is frozen. None of them is trusted, and none needs a proof.

* **Witnesses first.** Realizability (§5.4) is already a bottom-up probe: building an
  adapter for each child over the old code shows early whether the old code fits the
  proposed contracts. A split whose adapters need to reach into each other is rejected
  before it is frozen.
* **A concern scan of the old code.** For each proposed child, scan everything the old code
  under it can reach (the converter's program has the full call graph): static mutable
  fields, `Class.forName` and other reflection, serialization, `synchronized` and threads,
  native calls, environment questions and other external effects, and paths that end in
  `unsupported`. A concern reachable from two children is either assigned to one child, or
  stated in both contracts, or the split is rejected. This catches most sibling-coupling
  and leak events before they happen.
* **Run the next hybrid before freezing.** Assemble the hybrid the split would produce (glue
  plus adapters) and run the differential harness on the root entries. This costs one
  conversion and catches effect-order and class-initialisation problems at the top instead
  of the bottom.
* **A tracer path.** Before splitting every node at a level, take one path from the node
  down to a leaf and implement that leaf. This is the cheapest way to find proof walls and
  leaf infeasibility while the tree above is still small.
* **Spike leaves.** For each proposed child, have the leaf agent write a throwaway
  implementation and run it through the harness at G2. A child no one can implement
  cheaply is a sign that its contract was drawn in the wrong place.

These probes do not make late discoveries impossible. They move most of them to the moment
before the freeze, when withdrawing a split costs nothing.

### 14.7 When the root itself was incomplete

A discovery may show a gap in the root, not in the tree: users depend on a behaviour that
no root statement covers (§9.1). The fix is a **new** root statement, through the harvest
step, with evidence and a human signature. It must then be proved on the current hybrid:

* if it holds on the current hybrid, nothing else changes;
* if it fails, the explanation of the failure gives the climb target as in §14.3, and the
  usual rules apply. The new statement also holds on `Q₀` (that is required for adding it),
  so it is realizable, and §14.1 still holds.

Relaxing a root statement (a pinned old bug, §9.1) never forces a climb, because a weaker
statement is implied by every proof the current hybrid already has. Replacing one always
does, normally to the first split under the root, because frozen descendants pin the old
behaviour (§6.3).

### 14.8 Summary

| question | answer |
|---|---|
| Does the process iterate? | Yes, as often as discoveries require, at any level. |
| How high can a fix go? | Up to the first split under the root. Changing a root statement needs a human. |
| How is the level chosen? | The lowest ancestor whose own contract can express the fix, computed from the failure's explanation. |
| What survives? | Everything outside that ancestor's subtree. Inside it, every node whose contract is reused unchanged. The rest goes through proof repair or is retired. |
| What is the worst case? | Re-deciding the first split under the root, with the last good hybrid still in place and every root theorem still proved. |
| Why can't it loop? | Lessons only grow, they are finite, and each node has a re-decomposition budget. |
| How are late surprises made rarer? | Witnesses, a concern scan, a hybrid run, a tracer path and spike leaves, all before freezing. |

New gaps this section adds to §12:

| id | gap | size |
|---|---|---|
| G-29 | Explanations: the frozen contracts a failed proof uses, and the contracts on a counterexample's call path | M |
| G-30 | Concern scan over the converted program's call graph (statics, reflection, serialization, threads, natives, effects, `unsupported`) | M |
| G-31 | Lesson and nogood store keyed by contract digest, carried up on withdrawal, and a checker that rejects proposals that violate one | S |

(G-17 to G-26 are defined in `ENTERPRISE_APIS.md`. G-27 and G-28 are in §15.5, G-32 to
G-34 in §12.4.)

---

## 15. The process as an AND-OR tree search

The loop of §5, with the backtracking of §14, is a search over a tree of design decisions.
It has the shape of an **AND-OR tree search**, the same shape as goal-directed proof search.
Seeing it that way gives the process a name for each of its moving parts, and it borrows
decades of work on making such searches efficient.

### 15.1 The mapping

| search concept | in this design |
|---|---|
| **OR node**: a choice among alternatives | a node with a frozen contract, and the candidate splits the decomposer proposes for it. One alternative is enough |
| **AND node**: all parts must succeed | one proposed split: its glue and its children. Every child must be realized |
| **expansion** | the decomposer proposes a split (§5.2) |
| **edge cost / check** | composition proof (§5.3) and realizability witnesses (§5.4). A split whose check fails is pruned before it enters the tree |
| **terminal node** | a leaf whose code is proved and diff-tested (§5.7) |
| **solution subtree** | one chosen split at every OR node, down to leaves everywhere: the finished architecture |
| **partial solution** | the current hybrid. The frontier is the set of open OR nodes |
| **backtracking** | withdrawing a split (§6.4) |
| **backjumping** | climbing to the ancestor the failure's explanation names (§14.3) |
| **learned clause / nogood** | a lesson recorded at a node (§14.5) |
| **cheap rollout** | spike leaves and tracer paths (§14.6) |

The closest relatives are:

* **AO\*** (Nilsson; Martelli and Montanari): best-first search for a minimum-cost solution
  subtree in an AND-OR graph, propagating cost estimates from children to parents.
* **HTN planning** (Erol, Hendler and Nau): abstract tasks are refined by "methods" into
  subtasks, down to primitive actions, and the planner backtracks over methods. Contracts
  play the role of a method's preconditions and effects. Leaves are primitive actions.
* **HyperTree Proof Search** (Lample et al. 2022): best-first search over the hypertree of
  goals and subgoals that tactics produce, with a learned policy proposing tactics and a
  learned value guiding which goal to expand. This is the nearest match, because here, too,
  an agent proposes the expansions.
* **CDCL SAT solving**: backjumping and clause learning, as used in §14.
* **MCTS** (Coulom) and **UCT** (Kocsis and Szepesvári): selection that balances trying more of what
  looked good against trying what has not been tried.

### 15.2 Independence makes the AND nodes cheap

In a general AND-OR search, solving one child of an AND node can change what the others need.
Here it cannot. Once a split is frozen, each child's contract is all its siblings and its
parent depend on (§5.5). So the children of an AND node are solved independently, in
parallel, and in any order. A failure in one child either stays inside that child, or
climbs above the AND node (§14.3). It never moves sideways to a sibling.

This is the property that keeps the search tractable. Without it the cost of an AND node
would be the product of its children's costs, not their sum.

### 15.3 Which node to work on next

The search needs a selection policy: which open OR node to expand next, and which of its
candidate splits to try. The design does not fix one, but suggests the following, in the
order of HTPS and AO\*.

**Value of a node.** An estimate of the remaining cost to turn it into proved leaves. It is
built from signals the process already produces:

* the size and shape of the old code under the node (methods, loops, call depth);
* the concern scan (§14.6): shared statics, reflection, effects and threads under the node
  raise its estimated cost, because they raise the chance of a climb;
* the grades the node's adapter reached (§8): an adapter proved only at G2 signals a hard
  contract;
* the outcome of spike leaves and tracer paths (§14.6), which act as rollouts;
* later, a learned estimate from the history of earlier runs, as in HTPS.

**Selection.** Expand the open node where the estimate is most *uncertain* and most
*expensive*, first. That is the riskiest-first rule of §14.6, stated as a search policy. A
UCT-style rule fits when one node has several untried splits: it trades off the split that
looks best against splits that have not been tried yet.

**Costs propagate up.** As in AO\*, a node's estimate is updated from its children's when
they change, and the parent's choice among its candidate splits is revisited when another
alternative becomes cheaper. Revisiting a choice is a withdrawal (§6.4) that also records a
nogood and is charged to the revisit budget (§14.5), so cost estimates cannot make the
search alternate between two splits.

### 15.4 Where this search differs from the textbook ones

* **The space is generated, not given.** The candidate splits do not exist in advance. An
  agent invents them, as the policy network does in HTPS. So completeness in the textbook
  sense (find a solution if one exists) is not claimed. What is claimed is soundness: every
  solution the search returns is proved.
* **It is anytime, with a valid answer at every moment.** A textbook search has no answer
  until it reaches a goal. Here every open OR node already has a realized witness (the
  adapter over the old code), so the current hybrid is a proved program at every step. The
  search can be stopped at any time, and it returns the last good hybrid. More search only
  replaces old code with new.
* **Nodes cannot be revisited from scratch.** A withdrawn split leaves lessons behind
  (§14.5). So the search never returns to an identical state, and the lessons bound how
  many times any node is re-expanded.
* **The goal test is a proof.** A leaf is "solved" only when the kernel accepts its proof
  and the differential harness agrees with HotSpot. Grades below G4 are partial successes,
  which the ratchet (§8.3) keeps from being lost.

### 15.5 What this adds to the gaps

| id | gap | size |
|---|---|---|
| G-27 | A search controller: frontier of open OR nodes, candidate splits per node, value estimates, selection policy, cost propagation | M |
| G-28 | A run log in a form that a value model can later be trained on (node features, proposals, outcomes, climbs) | S |

---

## 16. Implementation architecture

The principle: **as much deterministic flow as is practical.** Control flow, bookkeeping and
every check are plain code. Language-model agents are used only where something has to be
invented, and even there they only produce files that deterministic gates accept or reject.
Humans act through signed commits.

**The main agent is a coding agent** (for example Claude Code). It drives architect: it runs
the orchestrator's commands, and it does the creative work itself, by writing files. The
orchestrator is not driven by a model, but it is the **referee**: it holds the state, says
what the next legal action is, and accepts a change of state only through its own gates. The
coding agent can choose *how* to do a step. It cannot choose *which* step comes next, skip a
gate, or write state directly. §16.8 says how that is enforced.

### 16.1 Three kinds of actor

| actor | does | never does |
|---|---|---|
| **Orchestrator** (code, the referee) | holds the state of §5 and §14; computes the next legal action; assembles hybrids; runs the converter, Lean, the gates and the harness; updates the lock files; decides climbs; enforces lessons and budgets; commits | invent statements, contracts, code or proofs |
| **Main coding agent** (Claude Code) | runs the orchestrator's commands in the order it is told; does the four creative steps of §16.3 by writing files in a work directory; delegates independent siblings to subagents | choose the next step, write state files, edit frozen statements, accept its own output |
| **Human** (optional) | under the opt-in policies only, the decisions of §5.8; by default nothing | anything routine |

Skills carry the **protocols** of the four creative steps (what jvm2lean keeps in
`agent/PROTOCOL.md`): how to formalise evidence, how to propose a split, how to write a leaf,
how to prove. They tell the coding agent how to do a step well. They do not hold the control
flow: that stays in the orchestrator, so a model never decides which step comes next.

### 16.2 The orchestrator

A command-line program in Python, in the style of jvm2lean's `scripts/`. It consumes
jvm2lean as a pinned dependency (a commit hash in `architect.lock`) and calls its converter,
its Lean build, its audit, its evidence gate and its harness as subprocesses. It does not
change any of them.

**State lives in the repository**, in files with canonical serialisation (sorted keys, no
timestamps):

| file | content |
|---|---|
| `boundary.json` | `B`: entries, boundary types, observers, effect channels and their observability (§9.4) |
| `roots.lock` | digests of root statements and root checks; observation-completeness list (§7.2) |
| `tree.lock` | nodes, their interfaces, contract digests, parent, chosen split, composition certificate name, status (open, frozen, leaf, withdrawn) |
| `grades.lock` | grade per obligation, with domain or sample (§8) |
| `lessons/` | one file per node: its lessons (§14.5) |
| `budget.json` | re-decomposition budget per node, and what is used |
| `run.json` | run configuration: pinned input jars, seed, budgets, human-gate policy |
| `capabilities.json` | a probe for each jvm2lean capability the gates rely on, and which gates need it (§16.9) |
| `nodes/<id>/` | per node: `work/` (the agent's scratch area), `records/<key>/` (accepted work, §16.4), and the frozen files in `contract/`, `glue/`, `impl/`, `leaf/` |
| `hybrids/<k>.json` | the class set of hybrid `k`, its jvm2lean digest, and the result of each gate |
| `runlog.jsonl` | append-only log of every step (G-28) |

**A step is whole or it did not happen.** One step writes many of these files. `journal.py`
locks the run directory (two processes never step one run), copies the state to `.journal/`
before the first write, and commits by renaming that copy away. A rejected or failed step puts
the copy back; if the process died, the next command does. `status --check` only reports an
unfinished step, so a committed `.journal/` cannot stand in for the state CI checks. A killed
process is covered at every point; a power failure is not (nothing is flushed to disk).

**The loop is a state machine** over these files. Each command reads the state, does one
step, writes the new state and commits:

```
architect harvest               # §5.1  → roots.lock, approved by architect (automatic policy)
architect next                  # §15.3 the one legal next action, e.g. "propose N3" (deterministic, seeded)
architect check  <node> <step>  # dry run of submit's gates; changes nothing
architect submit <node> <step>  # gates → record (§16.4) → freeze and advance, in one step.
                                #   step = formalise | propose | implement | prove
                                #   propose: syntax, lessons, concern scan, composition, witnesses,
                                #            hybrid run (§5.2–5.4, §14.6), then freeze (§5.5) and
                                #            the end-to-end re-check on hybrid k+1 (§5.6)
                                #   implement/prove on a leaf: §5.7, then the adapter is replaced
architect climb  <event>        # §14.3 compute target from the explanation; withdraw; record lesson
architect status [--check]      # frontier, grades, open human decisions; --check is the CI gate
```

There is no separate `freeze`: a successful `submit` is the only way a contract becomes
frozen, so check, record and freeze cannot get out of step.

Every decision the orchestrator makes (which node, which proposal wins among those that
pass, whether to climb and to where) is a **pure function of the repository state** plus a
seed stored in the repository. Ties are broken by node id. So two runs from the same state
make the same decisions.

### 16.3 The four creative points

| point | input | output (files only) | gate that accepts it |
|---|---|---|---|
| **formalise** | one quoted piece of evidence, the entry | a Lean `Claim` and its registry entry | `check_evidence.py`, elaboration, vacuity check (§7.2) |
| **propose** | a node, its contract, its lessons, the concern scan | one or more splits: children, contracts, glue | syntax and dependency checks (§5.2), lessons (§14.5), composition proof (§5.3), witnesses (§5.4) |
| **implement** | a frozen contract | adapter, leaf code, loop invariants | compiles with `javac`; converts without new `unsupported`; harness agrees with HotSpot |
| **prove** | a statement and the code | a Lean proof, or a repair of an old one | kernel, axiom audit, statement digest unchanged |

The coding agent does each of these in a work directory the orchestrator assigns
(`nodes/<id>/work/`), following the skill for that step, and finishes with
`architect submit <node> <step>`. `submit` runs the gates and returns the first failure, as
jvm2lean's agent tool of the same name does. Work counts only when `submit` passes. On
success the orchestrator copies the work into the node's record (§16.4) and advances the
state. On failure the state does not change.

jvm2lean's own agent (`agent/run.py`, custom tools, no shell) remains a valid alternative
for a single step run unattended: the gate is the same, so the orchestrator does not care
which agent produced the files.

### 16.4 Determinism through replay

Agents are not deterministic. The flow is made deterministic by **recording** their
accepted output:

* each agent call has a key: the hash of **every** input the agent is given: the protocol
  (skill) version, the node's contract digest, its lessons and nogoods and those of its
  ancestors, the concern scan, the jvm2lean pin, and the relevant sources;
* the accepted output is stored under `nodes/<id>/records/<key>/`, together with the
  model id and the gate results;
* when the orchestrator needs that call again with the same key, it uses the record and
  does not call the agent. A changed input means a new key and a new call.

The same holds for `architect next`: every input of its selection policy is committed
state. Inputs that are not deterministic by nature, such as JMH timings (§9.7) or the
weights of a learned value estimate (§15.3), enter a decision only after they are
committed as files; a fresh measurement is a new commit, not a hidden input.

So re-running the whole process from any commit reproduces it exactly, without a model.
A record is data, not trust: the gates are re-run on it every time it is used.

### 16.5 Approvals: automatic by default, human gates on request

**Automatic (the default, `"human_gate": "automatic"` or no key).** No person signs
anything. Each freeze is approved by architect, and the approval says who and what:

* `roots.lock` gets `approval: {by: "architect", policy: "automatic", digest, statements}`,
  where `digest` covers the statements, their checks, the boundary and `run.json`, and
  `statements` lists each root's statement digest. The harvest writes it, and only when
  every root holds on the original; roots.lock also records `decided_on`, the digest of
  the inputs the harvest decided them on. The same approval is appended to `runlog.jsonl`
  (`cmd: approve`, after the last harvest). The quick check accepts an approval only if the
  log has it and nothing drifted, which stops mistakes but not a forger who rewrites both
  JSON files. What stops forgery is CI's `status --check --full`: it replays the run from
  its inputs and records, harvest and decision on the original included, and must
  reproduce `roots.lock` and the log byte for byte.
* Every freeze and leaf in the log carries `approved: {by: "architect", policy, gates,
  digest}`: the gates that passed and the digest of what was frozen.
* The statements stay pinned by digest (§6). A change to a statement file, its check, the
  boundary, `run.json` or the jvm2lean pin invalidates the approval: `decide` recomputes
  those digests. Before split work begins, `architect run` harvests again, deciding the
  roots on the new inputs, and approves the result under the same rule (an earlier
  harvest stays in the log). After that it is never re-approved: the run stops (exit 1)
  and CI fails, so nothing drifts silently.
* **Growing a run, wave by wave.** A large system is not stated at once. A run starts with
  one slice of the boundary and grows: the driving agent writes a *wave* (a directory with
  `wave.json`: new boundary entries, types, exceptions and observers, new root statements
  with their evidence, one oracle class and one case spec for them, and observation notes),
  and `architect grow <wave>` brings it in. Only architect edits `boundary.json` and
  `harvest/`: it copies the wave to `harvest/waves/<name>/`, appends its additions, and
  then `extend`s the run. An extension is accepted only if the inputs changed by additions
  alone (the boundary keeps every entry, type and observer; an added observer observes an
  added type, so old values stay observed as before; every earlier statement, check,
  evidence entry and observation is unchanged), if every new root constrains only new
  entries, and if the new roots hold on the original program *and* on the current hybrid,
  where nothing may differ from the original. The new roots always join N0's contract, so
  N0 reopened by a later climb carries them; once N0 is split they also become the contract
  of a new open child of N0 (a new subsystem, decomposed like any other; its contract is all
  the wave's statements). N0's budget, lessons and nogoods are keyed by the harvest's roots
  only, so a wave neither resets them nor escapes them, and a run stopped on budget does not
  grow. Each wave's cases form their own group, whose case ids never move, so the records of
  earlier hybrids stay valid. The extension is logged with what it added to the boundary,
  then architect approves the grown roots; the full replay re-runs every harvest, freeze and
  extension with the additions of later waves (entries, types, exceptions, observers, roots)
  hidden until their step. A grow or extension that fails puts every state file back.
  No oracle class may have the name of a class of the program it checks, since oracles come
  first on the classpath. *Known gap:* a new subsystem may take over old code that older
  nodes also reach (Fraction's constructor calls `ArithmeticUtils.gcd`, which wave W1's node
  rewrites). Only the end-to-end root checks guard those older nodes then; their own
  contract checks are not re-run when that shared code changes.
* A run a person approved under an opt-in gate (below) leaves that gate for `automatic`
  only by that person's signed commit, checked from the history of `run.json`; and the
  gate policy cannot change once split work has begun. A grade never drops either: there is
  no downgrade path, and `downgrades.json` is refused.

What this trades away: the roots are only as right as the harvest's evidence and the
original's behaviour make them. A person no longer confirms that what the original does
is what should be required (§9.1). The free cases of §16.9 are the place where the
statements leave old bugs open instead of pinning them.

**Human gates (opt-in, `"human_gate": "signed-commit"` or `"github-merge"`).** The
orchestrator stops at the points of §5.8 and writes what it needs into `status`. The
human answers with a signed commit that touches only the files declared for that kind of
gate: a relaxation touches its relaxation file and `roots.lock`; a replacement (§6.3)
touches its decision file, the new statement and `roots.lock`; a new root statement
touches its statement, its evidence and `roots.lock`; a downgrade touches its entry in
`grades.lock`; a triage touches its triage file; a boundary decision touches
`boundary.json`. CI checks the signature and that the commit touches nothing outside the
declared set. Nothing else needs a human.

A run may choose a lighter gate in `run.json`: `"human_gate": "github-merge"`. Then the
agent prepares the approval in a pull request that touches only the gate's files, and the
person signs off by squash-merging it. CI accepts the commit only when GitHub made and signed it
(committer `web-flow`, verification valid) as the squash merge of a pull request into the
default branch that touches only the gate's files, all of which it asks GitHub's API. The
policy itself is covered by the approval. The commit that put a run on this gate must be
the person's signed commit (touching only `run.json` and `roots.lock`; `architect approve
roots --by NAME --gate github-merge` prepares both): a merge cannot switch a run to merges,
or the weak gate would authorise itself. CI checks that from the first-parent history of
`run.json` on every build. So the lighter gate costs one signature up front, and makes the
sign-offs after it one click. This is weaker than a signature from the person's own key. It shows that an
account with merge rights merged the change, but an agent holding that person's GitHub
token could do the same. So the agent must never merge such a pull request (CLAUDE.md), and
that rule, not a key, is what separates the person's act from the agent's. Of the two
opt-in gates, the signed commit is the stronger.

### 16.6 Where it runs

* **Per step, in CI**: digests, lessons, the ratchet, the axiom audit on changed proofs,
  and the portable gates jvm2lean already runs on Linux.
* **Full re-checks**: conversion of a hybrid, the end-to-end proofs and the harness need
  the pinned JDK (macOS arm64 today, `scripts/subject.lock`), so they run where jvm2lean's
  full pipeline runs. The orchestrator treats this as a remote step and waits for its
  result file.
* **The coding agent** runs interactively (a person watching Claude Code), or headless
  (`claude -p` in CI or on a schedule) for unattended runs. It is called only when no record
  exists for the step.

### 16.7 What to build first

In the order of §12.3, the orchestrator's own first milestones are:

1. the state files and the `status --check` and ratchet checks, with no agents at all,
   driven by hand-written contracts on the commons-lang3 example of §10;
2. `check`, with the composition and witness gates, still with hand-written proposals;
3. `submit`, the record-and-replay layer, the hooks of §16.8, and the first skill
   (`prove`), since proofs are the most checkable output;
4. the skills for `propose`, `implement` and `formalise`;
5. `next` and `climb`, driven by the loop of §16.8: the full search of §15.

### 16.8 Keeping a coding agent on the rails

A coding agent has a shell and can edit any file, so determinism cannot rely on it behaving.
It is enforced in four layers, from strongest to weakest:

1. **The gates and CI.** Whatever the agent does in its session, a change of state is
   accepted only through `architect submit` / `climb`, and CI (`architect status --check`)
   re-runs every gate
   on every commit (digests, ratchet, lessons, kernel, audit). A hand-edited lock file or a
   changed frozen statement fails CI. This layer alone is sufficient for soundness. The
   other three only save wasted work.
2. **The orchestrator refuses illegal moves.** Every command checks the state machine: a
   `submit` of a leaf on a node that is not frozen, a `submit` for the wrong step, or work on any
   node outside the set `architect next` returned, is rejected with the legal next actions.
3. **Claude Code hooks and permissions** (committed in `.claude/settings.json`):
   * a `PreToolUse` hook rejects edits to state files (`*.lock`, `tree.lock`, `lessons/`,
     `budget.json`, `nodes/*/records/`) and to any frozen statement, and allows writes only
     under the `work/` directory of the node assigned to that worktree;
   * a `Stop` hook runs `architect status --check`, the same command CI runs, so a session
     cannot end with state and files out of step;
   * the permission allowlist names the `architect` commands, the build and the read-only
     tools the steps need.
4. **`CLAUDE.md` and the skills** describe the loop: run `architect next`, do what it says
   with the matching skill, `submit`, repeat; stop at a human gate.

**Driving loop.** In a session the agent repeats:

```
architect next            # prints the one legal next action, e.g. "propose N3"
<do the step, following the skill, inside nodes/N3/work/>
architect submit N3 propose
```

until `next` reports a human gate or a budget stop. Headless runs use the same loop.

**Subagents for siblings.** Children of a frozen split are independent (§15.2), so
`architect next` returns the **set** of legal actions, one per independent open node, and
the main agent may hand each one to a subagent in its own git worktree, with the hook scoped
to that worktree's node. Each subagent works only
on its node, and each one's result goes through `submit` like any other, so parallel work
cannot bypass the gates. The orchestrator serialises the commits that change state.

**Replay still holds.** A record stores the accepted files and the gate results, keyed by the
step's inputs (§16.4). Which agent wrote them, and in how many attempts, does not matter.
Re-running from a commit uses the records and needs no model.

### 16.9 Choices made in the first implementation

The first slice of the implementation (andrasfe/architect PR #2) settled some details this
section left open. They are part of the design now.

* **Interim statement digest.** Until the elaborated-term digest of §6.1 exists (gap G-5),
  statements are pinned by `source-closure-v1`: SHA-256 of the statement's Lean source, the
  source of every file it depends on, and the jvm2lean pin. It is stricter than §6.1 (any
  edit to a dependency's text changes the digest, even a comment), so it can only cause
  false alarms, never miss a change. Each digest records its scheme, so moving to §6.1 is an
  explicit, one-time re-pinning that a human signs.
* **Capabilities instead of assumptions.** `capabilities.json` lists, for each jvm2lean
  capability a gate relies on (§12), a probe that checks whether the pinned jvm2lean has it.
  If a probe fails, every gate that needs it reports **unavailable**, and the obligation is
  graded G1 with a link to the corresponding gap. This is how the process runs today on a
  jvm2lean that is still work in progress (§0): missing pieces show up as G1, never as a
  silent pass.
* **Oracles for each contract.** Each contract comes with an untrusted, executable Java
  oracle, pinned by digest next to it. The harness uses the oracle to evaluate the contract
  on generated inputs (the G2 grade of §8.1). The oracle has an `admits` precondition, and
  inputs outside it are never run, because the contract says nothing there and the code may
  not terminate. The harness also has a time-out per call. An oracle is evidence for G2
  only: it is never part of a frozen statement and never trusted for G3 or G4.

The second slice (andrasfe/architect PR #6) settled these:

* **Concern scan, version 3.** Until the converter's call graph can be queried (§14.6 asks
  for it), the scan reads bytecode with `javap -v`. Reachability works as follows:
  - A static or special call reaches its declaration, whether inherited or a default
    method.
  - A virtual call on a scanned type reaches the override in every scanned subtype (class
    hierarchy analysis). The receiver may have been made anywhere, including inside a
    container.
  - A virtual call on a JDK type (`Object.toString`, `Runnable.run`, `List.get`) reaches
    only instantiated classes (rapid type analysis). Instantiated classes are those made in
    reachable code, the new code's own classes and their nested classes, and the scanned
    subtypes of the boundary types, which callers may pass in.
  - Methods that JDK code calls back (`toString` in a concatenation, `compareTo` in a sort)
    are reached for every instantiated class.
  - Lambdas and method references reach their targets.
  - Static initialisers, including superclasses', run on first use.

  Concerns name a resource, not an API member, so that a reader and a writer of the same
  thing collide. Examples are `env:system-properties`, `io:filesystem`, a static field, and
  a lock named by its monitor. A `static final` field counts as shared state when it holds a
  mutable object: a non-empty array, a collection, a builder, or a lock. Reflection and
  native code are reported for people and lessons, but they are not a shared resource by
  themselves. "Stated in both contracts" is checked as the concern being listed by every
  child that reaches it. Whether the Lean contract really says it is left to review until
  contracts can be elaborated. The scan's version is part of every record key.
* **Lessons, nogoods and budgets are keyed by content.** A contract's key digests the
  content of its Lean files and the pin. A nogood digests a split's content: its glue, and
  for each child the contract, interface, witness, cases and oracle. Node ids written in
  that text (a namespace, a comment) are blanked first, so the same contract or split
  proposed again under new ids is recognised. Any other textual change makes it a different
  split. That is the limit of a content digest, and it is why lessons, not nogoods, carry
  what was learned.
* **Network I/O is unverified.** A node whose reachable code does socket I/O is graded G1
  with gap G-9 and jvm2lean#14, whatever its other gates say. jvm2lean's proof machine treats
  socket I/O as `unsupported`; HTTP and TLS run only on the threads machine.
* **Downgrades live in `downgrades.json`**, a human file, not in entries of `grades.lock`.
  `grades.lock` stays pure state that CI recomputes. A downgrade commit may touch only
  `downgrades.json`.
* **Worktrees are assigned, results are pulled back.** `architect assign <node>` makes a
  git worktree whose run directory carries an assignment file. The hook and the legality
  check there allow only that node. The subagent never commits state. The main checkout
  takes its work with `submit --from`, so the commits that change state stay serial.

The third slice (PR #8) added a worked climb (`architect demo --climb`) and one enforced
lesson kind. A `ban-contract` lesson bans a child contract, by content, from every later
split of the climb's target. The fourth slice settled how §14.4 is implemented:

* **What "the same contract" means.** A new child inherits a withdrawn node's work when
  three things hold:
  - its contract key (§14.5: the Lean statement and its dependencies, by content, with node
    ids blanked) equals the withdrawn node's;
  - its interface is the same;
  - the withdrawn node was a leaf or a frozen split when it was withdrawn.

  The oracle and case spec are not part of the match. They are the new contract's own, and
  the inherited code is checked against them. Only withdrawn work below the node being split
  is a candidate, never work from another branch. A withdrawn split that is a nogood at that
  contract is skipped. The lowest node id (in numeric order) wins, and a withdrawn node is
  inherited at most once, whether directly or inside an inherited split: children are
  matched in id order, and a candidate whose withdrawn subtree overlaps work already taken
  is passed over.
* **What survives.**
  - **A leaf** keeps its code, which stays frozen where it is, pinned by its digests.
  - **A frozen split** brings back its whole subtree: its glue and split, and every node of
    that split down to the leaves, with their recorded statuses. The split's direct children
    are re-parented under the new child. Only the subtree the node had when it was
    withdrawn comes back, not older splits of it that were withdrawn before.
* **What is re-checked.** Survival happens inside the proposed split, before its gates run.
  The realizability check runs the new contract's oracle on the inherited code. A leaf also
  gets the leaf-shape check. The concern scan and the end-to-end check run on the hybrid
  with the inherited work in it. So nothing is trusted because it survived: it passes the
  same gates as new work, or the split is rejected. Every split that comes back (the
  inherited one and each one below it) is also held to the nogoods and structured lessons
  at its new place, as if it were proposed there now. A revived split that is a nogood, or
  that a `ban-contract` or `same-child` lesson at it or above it forbids, rejects the
  proposal, and the message says to mark the child `"fresh": true`. Without this, a lesson
  could be undone by reusing a contract.
* **Grades.** The inherited leaf or split gets a new obligation under the new child,
  computed from this check and marked `survived_from`. Each withdrawal records, on every
  node it withdraws, the obligations it retired there (`retired_obligations`). When a
  freeze revives a node, exactly those obligations return to the live set, with the grades
  they had. They also stay listed as retired, which the ratchet requires. Obligations that
  were retired earlier for another reason (the witness a leaf replaced, the composition of
  an older split of the same node) stay retired. The composition obligation of an inherited
  split moves to the new child. Only the freeze that revives a node does this; later
  freezes compare the tree before and after and bring nothing back.
* **Concerns of a revived split.** The concern scan of a frozen node starts from its glue,
  the glue of every frozen node below it, the code of every leaf and witness below it, and
  the methods its glue rewrites.
* **Telling the proposer.** `architect next` lists, for an open node, the withdrawn work
  below it that a split could keep (`reusable`), with the contract files to reuse verbatim.
  A child may set `"fresh": true` to refuse an inheritance. **Proof repair** (the "contract
  changed" row of §14.4) needs Lean and is not implemented. A changed contract starts
  fresh.

The fifth slice locates the contract a counterexample points to (§14.2), so that a climb's
explanation is computed, not written by the agent. `architect explain <node>` works on the
node's work directory, the same input as `check`:

* **The failing calls.** It builds the hybrid the work would produce and runs the root
  cases on it. A case refuted by a root oracle, or observably different from the original,
  is a failing root call. The first three, by case id, are traced.
* **The trace.** Each failing call runs again in a second JVM under the Java debugger
  interface (JDI, `harness/src/architect/harness/Trace.java`). The tracer records each
  entry into a node's code: a leaf's or witness's classes, at the methods of the node's
  interface; an old node's interface methods; a frozen node's interface methods (rewritten)
  and glue classes. It records the arguments in the harness's case format, and the nearest
  enclosing recorded call, so the calls form a tree. An object argument is written as the
  static field that holds it (`F<class>#IGNORE_CASE`), which is how case specs name objects.
  Any other object cannot be rebuilt. The debugger only observes: the program and its
  bytecode are not changed.
* **The verdicts.** Each recorded call at a node with a child contract is run again on the
  same hybrid with that node's contract oracle: "ok", "pre" (outside the precondition), a
  failure, or "unknown" (an argument that cannot be rebuilt, or a call that more than one
  node could have made). Running the call again assumes
  it does not depend on state left by the calls before it. A call that does is a shared-state
  concern, which the concern gate already asks the contracts to state.
* **The findings.** These are pure functions of the call tree and the verdicts:
  - A call that broke its own contract, with no broken call below it, is the event.
  - If that call is in the work being explained (the leaf, or the proposal's node and new
    children), the work is wrong ("implementation"). Work must meet its contract using only
    what the contracts below it promise, so it is fixed there, and nothing is climbed.
  - If it is accepted code and nothing below it ran at another node, that code is wrong by
    itself on an input its sample missed ("implementation" too). It is frozen, so a human
    decides.
  - If it is accepted code, calls below it ran at other nodes, and all of them met their
    contracts, the node relied on more than those contracts promise ("contract"). The
    explanation is that node and those nodes. Calls can reach a sibling, not only a child,
    through an object passed as an argument. In the demo, N3's replace (accepted code) calls
    N2's find (the work) through the matcher it is given.
  - A call outside its callee's precondition is the caller's event: "implementation" if the
    caller is the work, otherwise a contract finding for the callee and the caller.
  - If no call at a node failed, the composition is what broke, and the explanation is
    every node on the path.
  - Any call that could not be checked, or that the targets map to more than one node (two
    old nodes with one interface method), makes the finding that depends on it "unknown".
    So does a trace in which no call at a node was recorded. Nothing is climbed on an
    unknown finding.
* **The result.** An implementation finding in the work comes first, then one in accepted
  code, because a wrong leaf must be fixed before any contract can be blamed. Otherwise the
  first contract finding gives the explanation and, through §14.3 step 1, the climb target.
  The climb starts from the node being explained if the explanation names it, otherwise
  from the first node it names. Findings that name the proposal's own new children are
  reported as "revise the proposal": there is nothing frozen to climb. `climb --explanation
  auto` runs the same analysis and refuses to climb unless it ends in a contract verdict.
  A root call that did not terminate is not traced (under the debugger it would run for
  the whole time limit); it is reported as unknown, and so is a call the tracer could not
  finish, without stopping the others. A trace is kept (cached) only if the traced call ran
  to its end. Under the debugger the
  call runs interpreted, so the harness's per-call time limit is raised to 600 s there.
* **Limits.** This covers counterexamples on HotSpot. The explanation of a failed proof (the
  contracts it uses as hypotheses) needs Lean. §14.3 steps 2 and 3 (does the target's own
  contract allow the fix) are not checked. A verdict depends on the contract oracles, which
  are executable mirrors of the Lean contracts and are trusted only at G1 to G2.

Objects returned through the boundary are compared through the boundary's observers
(`boundary.json` `observers`, the no-argument ones). The harness writes a returned object of
an observed type as `O<type>{...}`, the observers' results in the boundary's order, so two
versions with different fields (a fraction kept as two ints or as one packed long) compare
equal exactly when every observation agrees. An object of a type with no observer is
unencodable, and the end-to-end check rejects it, as before. This is what makes an object
API checkable at all: before, only primitives, strings and arrays could be compared.
The observers run under the same per-call time limit as the call, since a rewritten observer
is subject code too, and an observer that returns its own type is cut off at a fixed depth.

Behaviour a root deliberately leaves open (listed as free in `observations.json`) must really
be free, or the comparison with the original pins it after all. A root oracle therefore has
a third answer besides "satisfied" and "violated": `Oracle.FREE`, "satisfied, and left open".
Such a case counts as satisfied, and it is not compared with the original. In the Commons
Math example, `Fraction.add(int)` wraps around silently when `numerator + i·denominator`
leaves int range. The roots leave that value open, so a split may fix the bug by throwing or
by returning the exact value. The same holds where the original throws
`MathArithmeticException` although the result fits in an int (for example its 32-bit branch
of `add`).

A boundary may also list `exceptions`: the exception types among its types. They are part of
what a client observes, so glue and leaves may construct and throw them without counting as
calls into old code.

### 16.10 Architecture rules and design metrics

The gates above show that a hybrid *behaves* like the original. They do not show that its
structure is any better, which is the point of re-architecting. Two established kinds of
tool measure structure: architecture checkers such as ArchUnit, which state rules over the
compiled classes ("no package cycles", "this layer uses only that one"), and metric suites
such as CK, which compute the Chidamber–Kemerer metrics per class. Neither is a dependency
of architect: CK needs Eclipse JDT (EPL-2.0) and JGit, and ArchUnit bundles ASM (BSD-3), and
this project takes only MIT or Apache-2.0 code. `architect/architecture.py` computes the same
rules and metrics from the class files with `javap`, deterministically, and they run inside
the flow: as the gate **architecture** of every split and leaf, so CI's full replay re-checks
every step, and as `architect metrics`, the report CI attaches to every pull request.

**Rules** (blocking). The per-node gates (§5.2) already say, node by node, what glue and
leaves may use; "no FastMath or LocalizedFormats in new code" is one of their consequences.
What they cannot see is how the nodes fit together in one hybrid:

* *layering*: a node's new classes are used only by the node itself, by its parent's glue,
  and by nodes whose interface names them as a type. Dependencies follow the tree down, and
  siblings, which §5.5 makes independent, never use each other's code.
* *node-cycles*: with nodes as the slices, no two nodes' new code depends on each other in a
  cycle. Classes inside one node may; a parent may own an interface its children implement.
* *package-cycles*: the hybrid has no package cycle the original lacks. Commons Math 3.6.1
  has 285 mutually dependent package pairs of its own; new code may not add one.

**Metrics.** Per class: WMC (sum of cyclomatic complexity), CBO (distinct subject classes
used), RFC (methods plus distinct methods called), LCOM (CK's), DIT and NOC.

**Measuring a mixed state fairly.** Totals over "the classes a step touched" are unfair to a
hybrid: a new leaf re-implements logic whose old helper stays in the jar, used by code not
yet refactored, so the logic would be counted twice. The unit of comparison is therefore a
boundary entry. Everything the entry may run (its closure, by class hierarchy analysis; calls
into the JDK are not followed) is measured in the original and in the hybrid. The root
theorems make the behaviour the same in both, so the difference is only how the code that
delivers it is organised. Old code still behind an adapter is in both closures, on the same
bytes, and cancels out. Two numbers per entry:

* *cost*: the cyclomatic complexity of every method in the closure, summed: how much
  branching one must read to know what the entry does;
* *footprint*: the number of distinct classes in the closure: what the entry is coupled to.

**Ratchet** (blocking), the analogue of §8's grade ratchet: new structure never gets worse.
Code is *new* once a node wrote it: a new class, or a method that glue rewrote (compared
with javac's numbering of anonymous classes taken out). When a step replaces new code (a
leaf replacing an adapter), no entry that ran the replaced code may get costlier or touch
more classes than before the step. Splitting a node whose witness is an adapter replaces that
witness by glue and children; that is decomposition, the first refactoring of that level,
and is exempt. After a climb, the new split is compared with the hybrid after the
withdrawal, not with the withdrawn split: a regression against a withdrawn split is visible
in `architect metrics`, not blocked. Rewriting old code for the first time is measured against the original and
reported, not blocked: like a new obligation, it starts at whatever it reaches and can only go
down from there. A stricter rule, "no entry gets costlier once it runs any new code", was
tried and rejected on the evidence: the first refactoring of a shared old helper (W9 rewrote
`MathUtils`'s checks) adds a glue class to every entry that calls the helper, so it would have
blocked a wave for a one-point rise in entries it did not touch. Blocking a first refactoring
against the original would likewise have rejected about half of the Commons Math waves already
merged, mostly by a glue class or two of indirection per entry. Both are reported instead,
entry by entry, in `architect metrics`.

On the Commons Math run after W34 the report reads: 329 of 367 entries run new code; over
them the summed cost fell from 77,290 to 35,301 and the summed footprint from 9,143 to 5,734;
161 entries are cheaper than in the original and 154 costlier (most by a glue class or two); no
rule is broken; and the 69 new classes have a median CBO of 1 and RFC of 7, against 4 and 16
for the original's classes.

## 17. A target design, goals, and a stop rule (method v2)

### 17.0 Why

Three independent adversarial reviews (soundness, design quality, determinism and speed) attacked
the method as it stood after the Commons CLI 1.4 run (`runs/commons-cli`). Their main findings,
each measured on that run:

* **Covered is not the same as good.** `decide` said `done` once no node was open. At that point
  93 of the 148 boundary entries ran no new code. Splits were one level deep with no leaf step.
  The complexity of the code the API can run rose from 669 to 723, and every method of the jar
  together went from 671 to 843. The ratchet of §16.10 never fired, because it compares new code
  with new code and every child was `direct`.
* **A contract that leaves everything open checked nothing.** A root whose admitted cases were all
  `free` passed the vacuity check, and `free` cases are not compared with the original. Some
  entries rested on one case.
* **Not all of the published API was accounted for.** 69 public or protected methods of the
  original are neither entries nor observers, and nothing records why.
* **The cost lay in the CI and in mechanical writing.** CI took 165 minutes, mostly a unit test
  that grew and split the whole Commons Math run, which the state check then replayed a second
  time. About 6 MB of case files came from LLM-written generators.

The changes below move "good" into code. A run gets a measurable target. Every step is held to
it, and the run ends when the target is met or when rounds of improvement stop paying off. The
LLM is left only what is judgment (§17.6).

### 17.1 The target (`architect target FILE`)

A target is a JSON file the driving agent writes once, ideally right after the harvest. It holds:

* `modules`: names, the class patterns of each, and which other modules each `may_use`. These
  must be acyclic.
* `budgets`: per goal, a number, `"original"` (no worse than the original), or `null` (no budget).
* `keep_old`: classes left as they are on purpose.
* `drop_api` and `unbound`: published members that are dropped, or that are not boundary entries,
  each with a reason.
* `free_ok`: entries allowed to be mostly free.
* `min_nonfree`, `max_free_share`, `entry_growth`, and `rounds` (the improvement budget).

`target.py` checks the file and fills in defaults. Each adopted version is kept as
`targets/T<k>.json`, logged and replayed, and `status --check` rejects any edit to one.

A later target may only be stricter. That means lower budgets (an `"original"` budget counts as
the original's number), no new exceptions, the same number of rounds or fewer, no new module, and
no module given more classes or allowed to use more. This is the same one-way rule as the grades.
The first target is held to the defaults the same way on budgets and spec thresholds. The design
decisions it states (modules, `keep_old`, `drop_api`, `unbound`, `free_ok`) are the agent's to
make, but every pattern must match something. A pattern matching most of the API is refused: it
would hide decisions rather than state them.

A target adopted before split work begins covers every root, and its specification goals must
already hold. Otherwise harvest again (§6.3 allows that until split work begins). A target
adopted later covers the roots of the waves grown after it.

### 17.2 Goals

All goals are computed from class files by `quality.py`, `architecture.py` and `target.py`. No
goal involves judgment.

| goal | what it measures | default budget |
|---|---|---|
| `live_cc` | cyclomatic complexity of every method the published API can reach, each counted once | original |
| `max_cc` | the most complex live method | original |
| `classes` | top-level classes with live code | none |
| `forwarders` | live non-API methods whose whole body passes one call on | 0 |
| `clone_groups` | live methods with the same opcodes and callees, or ≥ 80% shared 5-opcode shingles | 0 |
| `lcom4_over_1` | live classes with instance fields whose methods fall into unrelated groups (LCOM4) | original |
| `old_live_cc` | live complexity still in the original's code (exceptions and `keep_old` aside) | 0 |
| `entries_costlier` | boundary entries whose cost (§16.10) grew more than `entry_growth` over the original | 0 |
| `api_removed` | published members of the original that are no longer published (`drop_api` aside) | 0 |
| `hooks_bypassed` | overridable published methods the original's code calls and the new code no longer does: a subclass override stops being asked | 0 |
| `api_unbound` | published methods and fields that are neither an entry nor an observer, with no stated reason | 0 |
| `modules` | dependencies the target's `may_use` forbids, and live classes in no module | 0 |
| `thin_entries` | covered entries with fewer than `min_nonfree` (5) pinned cases on the original | 0 |
| `free_heavy` | covered entries whose free share exceeds `max_free_share` (0.5) | 0 |

"Published" means public, or protected in a non-final class, in an exported public class.
"Live" is the class-hierarchy closure of the published API (§16.10), plus the JDK's callbacks
(`toString`, `compareTo`, `run`, ...) on every class the live code makes.

A budget may be `"original"` only for a goal the original has a value for (the first six rows).
`drop_api` members are not roots of reachability in the new version, so dropping an API member can
lower `live_cc`. The original is always measured whole.

`hooks_bypassed` comes from the Commons CLI test bed. Moving help-formatting code into pure helpers
stopped calls to `HelpFormatter.findWrapPos`, `rtrim` and `createPadding` through `this`. Subclass
overrides then silently stopped working, and no root noticed.

Dead code is not a goal on the hybrid. A hybrid always keeps old code behind its frontier. The
clean assembly (§17.7) prunes it.

### 17.3 The gate and the loop

**Gate `target`.** In a run with a target, this gate runs at every split and every leaf, right
after gate `architecture`. It runs again on replay. A step is rejected if:

* it takes a met design goal past its budget, or
* it moves an unmet goal further from its budget.

This replaces the per-entry ratchet's blind spot: a first refactoring that makes the design worse
is now stopped too.

**`decide` once no node is open.**

* **done**: every goal is met.
* **improve** (exit 10): goals are still unmet. `next` lists them with examples and the gap. The
  gap is the sum, over unmet goals, of how far each is over its budget, relative to that budget.
  The agent starts a round toward one unmet goal, in one of two ways:
  * `architect reopen <leaf> --goal G`: the leaf becomes open again with its code as its
    implementation, so it can be implemented again or split. Grades stay.
  * `architect revisit <node> --goal G --why ...`: the split is withdrawn, becomes a nogood, and is
    proposed again.

  Each round is charged to the target's `rounds`, not to a contract's budget, and the log records
  the gap the round started from.
  The step that closes a round (after it no node is open) is held to the goals as they were when
  the round began, as well as to the state just before it. So a withdrawal in between can never
  leave the design worse than the round found it.
* **plateau** (exit 12): the run stops, with the remaining gaps, when either:
  * the last two rounds both ended with a gap at least as large as the one they started from, or
  * the rounds are used up.

The loop is deterministic. The gap and the decision are pure functions of the state, so a replay
reproduces them byte for byte. In a replay, a round is checked against the target alone, so the
result does not depend on which jvm2lean gates the replaying machine has. Rounds are counted from
the latest target: gaps measured under different targets are not compared.

**`architect audit`.** It gives every goal of the target (or of the default target) on the
current hybrid, the original's and the hybrid's measures, and per-entry case counts. CI appends
it to every pull request's summary, next to `architect metrics`. It is a report, not a gate.

### 17.4 Candidate splits (`architect candidates <node>`)

The split is judgment. What it is chosen from can be computed (`candidates.py`):

* **kernel**: the methods most of the node's entries run.
* **clusters**: groups of entries that run the same code once the kernel is set aside.
  Average-link clustering is applied to the Jaccard similarity of their closures, with
  deterministic tie-breaks.
* **state**: per cluster, the static fields it writes and reads, and which clusters share them.
* **clones**: groups of repeated code under the node.

On Commons CLI's N7, for example, it separates the help printers (C12, complexity 105) from the
wrapping code (C13, 35) and lists 20 trivial accessor clusters. The agent picks among these and
names them, instead of reading the old code to find them.

### 17.5 Smaller soundness fixes

* **Vacuity.** A sample is vacuous when no admitted case is pinned, i.e. `ok + failed == 0`. That
  covers roots at harvest and extension, and entries of child contracts. Before this change, all
  `free` passed. No merged run had such a root or entry.
* **Recipe crashes.** When building a case's arguments throws (an oracle's recipe calls the
  program under test), the harness records a failed case, `FAIL:building the arguments threw
  <class>`. The same holds when an observer throws while the outcome is encoded. Arguments are
  built under the case's timeout. Only the exception class is recorded, since a message can hold
  identity hash codes. Before this change, either failure stopped the whole harness.
* **CI.** The unit tests, the model gate's tests, and one full state check per run directory now
  run as parallel jobs. The Commons Math unit test stops after N2, because the state check
  replays the rest. Caches fall back to any earlier entry, since every one is content-keyed
  inside. `javac -version`, `javap -version` and `javap` per class file are asked once per
  process.

### 17.6 Where an LLM is still needed, and why

1. **What a root pins and what it leaves free.** Telling intent from accident needs judgment. The
   goals above bound how much may be left free.
2. **Object recipes**, where the API needs a construction sequence.
3. **The target design and each split.** Which concepts the code should have is a design choice.
   `candidates` computes what it is chosen from, and the goals check the result.
4. **Child contracts and their oracles.** These are specifications of new interfaces, with no
   original to compare them to.
5. **Leaf code.**
6. **Diagnosis** when `explain` says `unknown`.
7. **Lean statements and proofs**, once jvm2lean supports them.

Everything else is code: the order of nodes, budgets, approvals, the gates, the goals, the stop
rule, and the analysis behind a split.

### 17.7 Next (planned, not yet built)

The four items that stood here (root cases recorded from the original's tests, child cases from
the calls the glue makes, object reuse in perturbations, coverage and mutation of the tree) are
built: §17.15. What remains:

* ~~Recorded cases as root statements' cases~~: built, §17.17.
* ~~Generated per-leaf tests~~: built, §17.16.

### 17.8 The clean tree (`architect assemble OUT`, `architect check-tree OUT`)

A finished run is a hybrid: original classes, frozen glue and leaves, recorded in run state.
That is evidence, not a product. `assemble` turns it into a standalone source tree, with no
step left to an agent:

1. **Export.** Once no node is open, it writes the hybrid's sources (the original's files where
   untouched, the new glue and leaves where they replaced it) to `OUT/src/main/java`.
2. **Prune.** It compiles the tree alone (`javac -g --release 8`), measures liveness from the
   published API with the same reachability as gate **target** (§17.2), and removes dead code
   that nobody outside can reach: private or static methods, package-private methods that
   override nothing, and package-private classes no live code names. Constructors and nested
   classes are kept. A method is located by its LineNumberTable and removed with its Javadoc and
   annotations by a lexer-aware surgery that skips strings, characters and comments; where the
   cut is not clearly safe it is left alone; only lines holding nothing but a comment or
   annotations above the header go with it. A package-private method that a subtype overrides
   stays, and a dead class stays while any remaining source names it (javac inlines constants,
   and kept members still name types). Unused imports go too. It repeats until nothing changes
   (at most 10 rounds). If a round's cuts break the build, they are undone and retried one file
   at a time; a cut that still breaks it is kept and listed as `kept_dead`, never forced. Code
   reached only by reflection on strings is not seen: check-tree catches it only where a root
   case exercises it.
3. **Record.** `OUT/assembly.json` lists the inputs' digests and every removal.
   `assemble OUT --check` rebuilds into a scratch directory and reports `differs` if OUT was
   changed by hand, so the tree is reproducible from the run.

`check-tree OUT` compiles the tree on its own and runs every root case of the run on it, compared
with the original as the HotSpot gate does. It also reports published API removed, overridable
hooks the new code bypasses (§17.2, `hooks_bypassed`), and dead code that is still removable. It
fails on any of them.

On the Commons CLI run, assemble removed 20 dead methods. All 16,904 root cases agree with the
original, and check-tree fails only on 5 bypassed hooks (`handleConcatenatedOptions`,
`findWrapPos`, `rtrim`, `burstToken`, one `Options.addOption` overload). The test-bed thread had
found the first of those by hand; the check now finds all five.

### 17.9 How much the roots pin down (`architect adequacy`)

Every later gate is only as strong as the root cases and oracles. `architect adequacy` measures
them with no judgment involved, and changes nothing in the run:

1. **Sites.** Every operator in the source lines of methods that some root entry can run (the
   class-hierarchy closure of gate architecture, lines from the LineNumberTable): `<`/`<=`,
   `>`/`>=`, `==`/`!=`, `&&`/`||`, `+`/`-`, `*`/`/`, `%`, `++`/`--`, `true`/`false`. Only code
   characters count, never strings or comments; type arguments, string concatenation and
   constant initializers (javac inlines those into other classes) are skipped.
2. **Sample.** The sites are sorted and `--limit` of them (default 150) are drawn with the run's
   seed, so the same run gives the same mutants.
3. **Mutants.** Each is the original file with one token swapped, compiled alone against the
   original jar. One that does not compile is *stillborn* and not counted. The unchanged file is
   compiled the same way first as a control; if the control already changes an outcome, that
   file's mutants are *excluded*.
4. **Kill.** The mutant's classes go in front of the original jar, and every case group with a
   case on an entry that can reach the mutated method runs whole with the root oracles, exactly
   as the original's baseline ran it (cases share static state in one JVM, and code reached
   through JDK callbacks or observers is invisible to the static closure). A mutant is *killed by the
   oracle* when some root statement fails, *killed by the comparison* when only the comparison
   with the original (§5.6) sees it, and *survives* otherwise. A mutant whose class no longer
   initializes fails every case it was run on; any other failure of the harness stops the check.

The report gives the kill rate, the share killed by oracles alone (what the roots would catch
without the original next to them), kills per root, and every survivor with its line. A survivor
asks for a new case or a tighter oracle; it may also be an equivalent mutant (for example a
changed exception message, which the comparison does not observe by design). It is never
evidence that the code is redundant (§17.7). Compiled mutants and their runs are cached by
content.

### 17.10 The mechanical part of a wave (`architect scaffold`)

`architect scaffold OUT --classes C,... --name W<n> --root N --evidence M` writes what a wave
needs that follows from the original alone:

* entries: the public and protected methods the classes declare (no constructors, synthetic or
  bridge methods) that the boundary lacks;
* types in their signatures and exception classes their closure throws, that the boundary lacks;
* each entry's Javadoc as evidence, at its exact lines, quoted with fragments of the comment
  itself (first sentence, then every block tag), so gate evidence accepts it as written;
* one root skeleton per class (entries, evidence ids, a statement file marked TODO);
* `scaffold.json` hints per entry: static or not, parameter types, what the Javadoc says
  about null, and the original test files that call it.

What stays with the agent is what §17.6 lists: the statements, the oracle and the cases, and
trimming entries that are out of scope. The same class list always gives the same files.

### 17.11 What a finished tree is held to (`check-tree`, `architect report`)

The Commons CLI clean tree went through 18 rounds of adversarial review. Behaviour converged by
round 4; the documentation never did, because every round found a hand-written number or claim
that was false. Four checks and one rule follow from that, all deterministic:

1. **The original's own suite.** check-tree compiles the original's test sources against the
   tree alone and against the original jar, and runs them with the framework jars the target
   pins (`test_libs`; the framework is the project's own dependency, not architect's). Every test
   that passes on the original must pass on the tree, unless the target's `tests` names it with
   a reason. A test file that no longer compiles against the tree counts as failing. On Commons
   CLI: 318 of 318 passing tests pass on the tree.
2. **A perturbation differential aimed at changed code.** The entries whose closure runs a
   method the tree changed (opcodes and called members against the original recompiled by the
   same javac) get their root cases perturbed, `differential_seeds` rounds: strings swapped for
   other strings the cases and the original's literals use, cut, extended or prefixed with `-`;
   integers moved by one, to 0 or -1; booleans flipped; string arrays edited element by element.
   Each variant runs on the original and on the tree with the root oracles. A variant whose
   outcome the roots leave open, or that is outside their domain on the original, is counted but
   does not fail; any other difference fails. With 3 seeds on Commons CLI it caught 4 of 8 changes
   that had survived the 16,904 root cases.
3. **Adequacy as a goal.** `min_kill` and `min_oracle_kill` in the target hold the roots to a
   share of seeded mutants (§17.9). Each survivor is probed with the same perturbations; one that a
   perturbed case tells apart is `killed-by-probe` and comes with the input to add. On Commons CLI
   5 of 16 survivors were. The kill rates still measure the roots alone.
4. **Declared scope.** The target's `unsupported` lists, up front, usage the tree promises nothing
   about (for Commons CLI: re-entrant parses from a hook, a HelpFormatter width below 2, how often
   getters are called). A later target may not add to it, so a review cannot be answered by
   widening the excuse list.
5. **Generated numbers.** `architect report DIR` writes check-tree's whole result into the tree as
   `REPORT.md` and `report.json`, and `report DIR --check` fails when they are not current. A
   tree's README cites REPORT.md for every number and every claim about tests, mutants and
   metrics; prose states design only. A survivor is called equivalent only with a case or a
   per-mutant argument, never in bulk.

Reviews of a tree then count only findings that a check could fail on (MUST) and SHOULD findings
about code; wording of hand-written prose is reviewed once, separately, and does not reset the stop
rule.

### 17.12 In-place leaves, and revisits that leave settled entries alone

Re-running Commons CLI with the design evolving over measured rounds showed that the best design
found by hand could not be expressed in a run. A split could only replace whole bodies of
interface entries (glue) or move code into new classes that may not use old code, so every design
a run could hold was an extraction design. Extraction adds indirection and tends to stop calling
overridable hooks. The run's design came out at entry cost 3,176 with 5 hooks bypassed. The clean
tree, which edits inside the original classes, came out at 2,913 with none bypassed. The original
is 2,990.

**In-place leaf.** A leaf's sources may now replace whole classes of the original. The node owns
those classes and may change them freely inside: it may add, change and remove private and
package members. Gate **leaf-shape** holds it to everything that others can see:

* every public and protected method and field of the original stays: same signature and
  static-ness, no less visible, not newly final or abstract. No new abstract method is added.
* The class keeps its superclass, interfaces, kind and class modifiers.
* Every class of the original under an owned file is produced again, so no stale nested class
  loads from the jar. The one exception is a class javac made up that has no field and no method,
  such as the `Outer$1` that marks a private constructor before Java 11: it has no behaviour to go
  stale, and asking for it would force a private constructor on the new code.
* Constants other classes may have inlined keep their values. A Serializable class keeps its
  `serialVersionUID` and its non-transient fields.
* Code outside the owned classes, old or new, resolves every member it uses the same way
  (static-ness, access).
* Subclasses outside the leaf override exactly the methods they overrode before.
* Boundary entries on owned classes that belong to other nodes keep the bytecode of everything
  they run inside the owned classes. This is compared with the original recompiled by the same
  javac.
* No other node depends on an owned class by contract. It is not a type in another node's
  interface (ancestors and descendants aside), no other node's glue rewrites it (the glue gate
  checks this from the other side too), no other node produces it, and no settled entry that
  other code calls runs it.
* the usual leaf rule still applies: the code uses only the JDK, its own classes, the types in its
  interface and settled entries.

Roots, end-to-end, architecture, the ratchet and gate target (including `hooks_bypassed`) apply
as for any leaf. `reopen --goal` can then improve the leaf in rounds.

**Revisits.** Withdrawing a split used to be refused whenever new code outside it called an entry
settled by one of its ancestors. That is too strict when the entry's code cannot reach the
withdrawn subtree. Now such an entry stays settled if its closure in the current hybrid names no
class of the subtree's new code and no class in the subtree's interfaces. "Names" covers calls,
fields and types in descriptors, so a JDK callback on such an object (`toString`, `compare`)
keeps it unsettled.

**Trial.** On a copy of the Commons CLI run: `revisit N7` (HelpFormatter; it was refused before
this change). Then N7's leaf became the clean tree's `HelpFormatter.java`. It passed every gate,
including jvm2lean's model gate. Summed entry cost went from 2,873 to 2,839, and entries costlier
than the original from 37 to 25.

### 17.13 What the design rounds taught: the improvement loop, tightened

Re-running Commons CLI with the design evolving over measured rounds (rounds driven by a script,
three competing designs in the first round, independent design reviews after each) gave five
lessons about the loop itself. Each is now code.

**max_cc counts every method over its budget.** The gap of max_cc used to be the worst method's
excess alone. Bringing the second-worst method under the budget did not move it, so two rounds
that did real work looked like a plateau. quality.py now lists every live method with a branch
(`cc_live`, most complex first). Past the budget, max_cc's distance is the summed excess of every
method over it. Gate target also rejects a step that keeps the worst method where it is but raises
the summed excess, whatever the worst method does (splitting one hot method into several hot
ones lowers the maximum but raises the excess).

**A round may not spend a met goal's whole margin.** In one round, entry cost went from 2,913 to
2,988 against a budget of 2,990 while max_cc fell from 14 to 8. Every step met the budget, so
nothing stopped the trade. The target can set `round_margin` ({goal: share}). Inside an
improvement round, a goal may not rise more than that share above its value at the round's start,
whatever its budget. Margins may only tighten in later targets. `audit` reports every goal that
moved since the first round under the target, so trade-offs are visible either way.

**Constant tables cost nothing.** A private static constant gave its class a static initialiser,
which made every entry of the class (20 getters) more than 10% costlier. In the target's entry
costs (`entries_costlier`), a static initialiser is now free when it is straight-line code (cc 1)
that calls only the JDK. This holds for both the original and the hybrid. Gate architecture's own
ratchet still counts it.

**Numbers can be gamed, so a review can veto.** Two accepted changes met every number by gaming
it. One split a flat dispatch arbitrarily. One replaced branches with a loop over a new array.
Independent design reviews caught both. There are two remedies:

* `exempt` in the target maps one method, named exactly with its descriptor (no patterns), to a
  reason. That method is left out of the hybrid's max_cc, forwarders and clone groups. The
  original's values, which "original" budgets stand for, keep it. Exemptions are design decisions
  of the first target; a later one may not add any.
* `architect reopen <leaf> --veto WHY` records a review's rejection of an accepted leaf. Only a
  leaf accepted after the current improvement round began can be vetoed, even when `next` says
  done or plateau. It is charged to the target's rounds. The leaf's code, by its bytecode
  listings (so comments and local names do not matter), becomes a veto nogood at its contract
  and is rejected if submitted again. The node carries a `vetoed` mark in tree.lock until a leaf
  or split replaces it, and that step is held to the goal values at the round's start, not to
  the vetoed code's numbers. A veto names a leaf's code at its contract only: the same code moved into
  a child of a split is not refused mechanically. The round-start ratchet and the next review
  still apply to it. Judging whether a change games a
  metric stays with an agent: it is the one place this loop needs judgment (§17.6).

**A check that cannot fail proves nothing.** A bug planted by hand was caught by all three checks,
but nothing ran that test routinely. check-tree now runs a negative control. It draws
`negative_control` operator sites (default 3) with the run's seed, from source lines of methods
the tree changed or added that root entries reach. Changed methods no root reaches cannot be
vouched for by these checks; REPORT.md counts them, and check-tree fails when the tree changed
code and no root reaches any of it. For each site it compiles the tree with that one token
swapped. A mutant is caught when a root fails that passes on the tree, or a root case's outcome
differs from the tree's own. Failing that, perturbed cases on the entries that reach it can catch
it; outcomes outside the roots' domain never count. check-tree fails when no viable mutant is
caught, or no site compiles. Uncaught ones are listed, and REPORT.md cites the count. A single survivor can
be an equivalent mutant, so it is not a failure by itself.

**Cache.** A long-lived cache gave a different set of changed entries than a fresh one (57 against
56 on the Commons CLI tree; 311 changed methods against 31 on the demo). Bytecode listings
(architecture._code), cc indexes and concern-scan indexes were keyed by the class files and a
hand-kept VERSION string. Listings an older architect wrote under the same VERSION were served
after the listing code changed. Their keys now include a digest of the code that writes them. The deeper cause was javap's stderr: the JVM's
"Picked up JAVA_TOOL_OPTIONS ..." banner names a proxy port that changes per session, and it was
appended to javap's output, so it became part of the last method's listing and that method
looked changed in some caches. Tool output is now read without those banners.
Compiled hybrids were keyed by the plan rather than by what is compiled; they are now keyed by
each rewritten source file's content and the rewriter's code, and each process builds in its own
scratch directory.

**Lambdas and method references in new code.** Leaves and glue may now use javac's lambda,
method-reference and string-concatenation bootstraps (`LambdaMetafactory`, `StringConcatFactory`).
A method reference's target appears only among the bootstrap's arguments. Every method handle
there counts as a reference, so `Old::m` is checked like a call to `Old.m`. Any other bootstrap
is still refused. Whether jvm2lean's model runs such code is not assumed: the model gate runs it
and grades what it can.

### 17.14 Measurable architecture: source and class-graph measures as goals

Andras asked for measurable architecture improvements, as a bar for each incremental step too.
A thread ran outside tools (SonarQube, PMD, Checkstyle, SpotBugs, CK, jdeps) on Commons CLI 1.4,
the assembled run and the refactored trees (`measurements/commons-cli`). None of those tools may
be built into architect (MIT or Apache-2.0 only). Their measures that carried the signal are
reimplemented in `structure.py`, with no new dependency.

Per method, from the source, through the JDK's own compiler API (`com.sun.source`, in the JDK
architect already runs; `architect/suite/Structure.java`):

* **NPath** (Nejmeh), counted as PMD's NPathComplexity rule counts it: the number of acyclic
  paths. It multiplies along a sequence, so it exposes methods that combine many independent
  decisions. try, catch and finally add up; the bodies of lambdas and anonymous classes in a
  statement are multiplied in.
* **Cognitive complexity** (SonarSource, white paper 1.7): breaks in linear flow, weighted by
  nesting. Direct recursion counts, as Sonar's Java analyzer counts it.
* **Statements**: executable statements, a method's length.

Lambdas, anonymous and local classes count toward the member that contains them. Initializer
blocks and field initializers count toward `<clinit>` or toward every constructor that does not
call `this(...)`, where javac puts them. When the sources do not resolve against the classpath
(a missing library), nothing is measured and the gate reports an error: a member that cannot be
named as the bytecode names it would otherwise drop out of the measures unseen.

Over the live top-level classes, from bytecode:

* **class-to-class dependencies**;
* **propagation cost** (MacCormack et al.): the share of class pairs where a change can reach
  from one to the other;
* **NCCD** (Lakos), reported only;
* the **worst class's WMC and RFC** (architecture.ck).

Checked against the outside tools on Commons CLI 1.4 and the refactored tree, they agree. Worst
NPath is 774 and 36, and total cognitive complexity is 481 and 387, as PMD and SonarQube report.
Propagation cost (33.5% and 32.3%) and NCCD (1.97 and 2.08) match the jdeps-based figures. The
dependency count differs from jdeps in level (56 against 61 for 1.4) but moves the same way
(+23%). WMC and RFC are architect's bytecode CK, which folds nested classes into their top-level
class, so they run higher than CK's source-level numbers.

**Goals.** `npath_max`, `cognitive_max`, `cognitive` (total), `longest_method`, `class_deps`,
`propagation_cost`, `wmc_max` and `rfc_max` are design goals. Their default budget is the
original's value, so by default a design must be no worse than the original on each. Gate target
holds every split and leaf to the method goals and `wmc_max` like any other goal: a met goal must
stay met, and an unmet one may not get worse. A split moves through states where total cognitive
complexity, dependencies, propagation cost and the response set rise: it adds glue and child
classes while the old code is still live, and the leaves bring them down. So those four are held
at the end of every improvement round, against its start, and by `done`, against their budgets,
not at every single step. Every step's gate result still records them, so a step that raises
them is visible. `propagation_cost` is a share, so adding small classes lowers it; read it with
`classes` and `class_deps`. The class-graph goals are the counterweight to extraction. An extraction
that lowers method complexity by adding classes and dependencies shows up in `class_deps` and
`propagation_cost`. `exempt` applies to the method goals. `audit`, `architect report` (REPORT.md's
Measures table) and the goals' details name the worst methods and classes.

On the committed Commons CLI run, `audit` shows the trade the rounds could not see:

* NPath improved from 774 to 360.
* Propagation cost improved from 33.5% to 25.5%.
* Total cognitive complexity got worse, from 481 to 500.
* Class dependencies got worse, from 56 to 86.

### 17.15 Real use: recorded cases, reuse, the tree's coverage and mutants, child cases

Generated cases test what someone wrote down. The four checks of this section use what really
happens instead: the calls the original's own tests make, the calls a split's glue makes at its
children, objects used more than once, and the tree's own code under mutation. All four use the
JDK's debugger interface (JDI) and nothing else: no class file is rewritten, so no class-file
library is needed (ASM is BSD-3, JaCoCo EPL; the licence rule stands).

**Recording (`Record.java`, recorder.py).** A program runs in a second JVM under the debugger,
which records every call at given methods from given callers, with each argument in the case
format, and each object by identity (where it came from: a constructor, a call's result, an
element of a returned array, a static field, an oracle's named object). For a recorded call at
an entry, recorder.py slices the log: the earlier calls that built or changed the objects the call
uses, to a fixed point. Where the call or one of those calls is static, the static calls on its
class since the last test start are added (a class's static state, e.g. OptionBuilder's pending
option). That slice becomes a **script**
(Scripts.java): steps replayed in order before the call, on the case's thread and under its
timeout, and the case passes Y<script>.<step> where the call passed an object. A step that
throws produces nothing, as it may have when recorded. A case whose objects came from
somewhere the log does not show (the test's own subclass, a JDK object other than Properties,
an exception caught), or whose script would call something the tree need not keep (a
non-public method, a dropped entry), is dropped and counted by reason. A script replays only
recorded calls: a change the test made another way (a field written directly, a JDK call on a
library object) is not replayed. So a case is the recorded call as far as recorded calls rebuild
it, and it runs identically on both versions. Constructors are steps, never cases. The first
20,000 cases are kept, and the rest are counted. At most 1,000 calls are recorded of one test: then the debugger lets
go until the next test starts, and the report says how many tests were cut. (Five tests of Commons CSV make 50,000 random
rounds each. Stopping at every one of those calls did not finish within an hour; with the cap, recording takes two minutes.)
Calls are logged in the order the debugger
sees them. A suite that runs code on several threads at once can order them differently from
run to run. A test that draws unseeded random numbers makes other calls every time (Commons CSV has such tests), so a
report of such a library cannot be regenerated to the same bytes on another machine.

**Recorded root cases (check-tree).** The original's suite runs on the original under the
recorder (callers outside the library). Every distinct call at a boundary entry becomes a case,
replayed on the original and on the tree with every root oracle that names the entry. Where
oracles judge the original's outcome, a case is left open only if all of them leave it open, and
outside the domain only if all of them say so. Most recorded calls use objects no oracle built,
which an oracle cannot judge. Those cases run on both versions with the oracle only providing
objects, and must agree exactly. A case the original cannot even build is counted as not
replayable, never as agreeing. A recording whose program crashed or stopped on a call that did
not terminate is an error, not a shorter log.

**Object reuse.** Each recorded call is also made a second time on the same objects (its script
plus the call as a last step). Each root case built from an oracle's objects is made twice on
the same objects too: X objects become "=" steps. Up to 20 cases per entry are used, on entries
that reach changed code. This is how state left behind by a call is found: one Options parsed
twice, one parser reused.

**Perturbed recorded calls.** `differential_seeds` rounds perturb one value argument of the
recorded calls (strings, ints, booleans, string arrays, as in §17.11). The recorded objects stay
as they are. A null is only tried for String parameters.

**Coverage (`Cover.java`, coverage.py).** Probes come from the tree's class files (javap): every
line of each method's LineNumberTable, and every conditional branch and switch with its
destinations. The debugger sets a breakpoint on each line, removed at its first hit. At each
branch, the debugger steps one instruction and notes the destination, until every destination
has been taken (or 2,000 hits). Coverage is measured while the original's suite, the root cases
and the recorded cases run on the tree. check-tree reports it over all of the tree and over its
new or changed methods, the code the tree vouches for. `min_line_coverage` and
`min_branch_coverage` hold the latter to a share.

**Mutation of the tree.** `tree_mutants` mutants are drawn with the run's seed from every operator
(§17.9's operators) on the lines of the tree's new or changed methods. A mutant on a line no check
runs survives as "not covered" without running. Every other mutant is tried, cheapest check
first:

1. the roots;
2. the comparison of root cases with the tree's own outcomes;
3. the outcomes of the recorded, reused and perturbed cases compared with the tree's own;
4. the original's suite (a test that passes on the tree fails on the mutant).

`min_tree_kill` is the share that must be caught. Survivors are listed in REPORT.md with their
source line. A survivor means a missing case or an equivalent mutant, never redundant code.

**Child cases (children.py, `architect children NODE`).** While every root case runs on the
hybrid, the recorder records the calls the node's glue makes at each child's interface (callers
in the glue's classes). It also records the constructors of the program types those interfaces
name, so objects the glue builds can be rebuilt. Root cases' own X objects become K<oracle>#<name>
(the same recipe through that oracle). Each child's contract oracle then runs on the recorded
calls inside the same hybrid:

* `pre`: a call outside the child's precondition, a fault of the glue or a contract too narrow
  for its use;
* refuted: the child's code fails its contract on a call it really gets;
* not judged: counted;
* unfaithful: the recorded call returned a value and the replay returns another. The script
  did not rebuild its objects (they were changed outside recorded calls), so it is counted
  and not judged.

Every call the glue makes into the program is recorded, so objects it builds and changes are
rebuilt. A target with `child_cases: true` makes this gate **child-cases**. At every split, every
new child is held to it: no call outside its contract and no refutation. At every leaf, the
leaf is held to its parent's glue calls: only a refutation rejects it. A call outside its
contract is listed, because the leaf cannot change the glue (a climb can). The gate is
recomputed on replay. Callers are matched by class, so where glue is rewritten methods of an
original class, calls from that class's other (old) methods count too.

On the worked example (§16), N0's glue makes 1,079 calls at N2 and 155 at N3. Every one meets its
contract. A leaf of N2 changed from `<=` to `<` is refuted on the recorded calls.

On Commons CLI 1.4, the recorder sees 5,296 calls from its tests and gives distinct replayable
cases on 96 entries. Every one agrees with the original on the refactored tree, as do their reuses,
the reused root cases and the perturbed recorded calls (REPORT.md of refactored/commons-cli has
the counts). A bug planted in the tree (Options.hasOption missing long names of three or fewer
characters) is caught by 13 recorded calls. The checks cover about 98% of the tree's changed
lines and branch outcomes, and all 40 mutants of its changed code are caught.

### 17.16 The run's cases as the tree's own tests (`architect tests OUT`)

check-tree holds a tree to the run's cases, but only with architect beside it. A tree that
leaves the run must carry those cases as tests its own build runs. `architect tests OUT` writes
them, deterministically, into `OUT/src/test-contracts`:

* **Groups.** There is one group per root statement: the cases on the entries it names, judged
  by its oracle and compared with the original's outcome, which is written into the file. There
  is also one group per leaf below the root: its contract's cases, judged by the contract's
  oracle. A child entry has no original, so the contract is the whole judge. The pass rule is
  check-tree's. The oracle must accept the outcome, and the outcome must be observable (no
  `?type` value). For a root, the outcome must equal the original's unless the oracle leaves it
  open on both versions (§7.2). No root, and no leaf entry, may have an oracle that decides none
  of its cases. A leaf entry the tree no longer has is left out and counted. That happens when
  `assemble` pruned it, or when the tree's design differs from the run's (refactored/commons-cli
  keeps only its root leaf N0, §17.12). A tree without a root entry is rejected: root entries are
  published.
* **Plain tests.** `ContractCases.java` is a Java 8 runner with no dependency beyond the JDK. It
  decodes architect's case encoding, makes the call under the harness's timeout, judges it, and
  encodes the outcome through the boundary's observers. `ContractTest.java` gives one JUnit 4
  test per group. The oracles' sources and the `Oracle` interface are copied beside them. The
  cases, the expected outcomes and the observers are resources. A tree's build adds
  `src/test-contracts/java` as a test source directory and `src/test-contracts/resources` as a
  test resource directory.
* **Checked twice before it is written.** First, every case runs on the tree with the harness
  and must pass: a tree that fails a case gets no tests, and check-tree reports why. Then the
  written runner runs every group on the tree, and its outcome for every case must be the
  harness's, byte for byte, so the copy cannot drift from the harness unnoticed. When the
  target names `test_libs` (JUnit 4), the JUnit class runs too and must pass (`--target FILE`
  lends the jars of another target). The old directory is replaced only after every step passes.
  The runner runs all groups in one JVM, in index order, which is the order it was checked in.
* **Reproducible.** `contracts.json` lists every file with its digest and the counts. `tests OUT
  --check` rebuilds the directory and fails on any difference, so the tests cannot be edited by
  hand and still claim to be the run's.

On the worked example, the tree gets 3,615 cases: 6 roots and the leaves N1-N3. On Commons CLI
1.4, the refactored tree gets 20 root groups with 16,904 cases. Every case passes, and every
outcome of the runner agrees with the harness. The 20 JUnit tests pass, and generating them takes
under a minute. The data is about 5.7 MB, mostly hex-encoded strings and the recipes of
oracle-built objects.

### 17.17 Recorded cases as root cases (`architect scaffold --recorded`)

Until now, the calls the original's tests make (§17.15) fed check-tree and the child-cases
gate, but never a root statement, so they were never checked at every step or in jvm2lean's
model. Three pieces change that:

* **Scripts in case files.** A case spec may carry `scripts`: `{name: [[entry or "=", arg...],
  ...]}`, the recorded calls that rebuild a test's objects. Its literal cases name the objects as
  `Y<name>.<step>`. `generate` renames each script by a digest of its steps, so a case names one
  script content wherever it runs. Every run of cases (`run_cases`, the tracer, coverage, the
  model, `architect tests`) writes the scripts its cases name into the harness's scripts file. A
  root case group may therefore hold recorded cases, and every gate runs them.
* **In jvm2lean's model, as sequences.** jvm2lean's case format already has sequences of calls
  with aliased arguments (`Harness.runCalls`, `Run/Text.lean` `caseScript`, issue #11), so this
  needs nothing new in jvm2lean. ArchitectCases turns a scripted case into one sequence:
  * Each instance call of the script, and each static call whose result nothing uses, is a call.
  * Constructor steps, "=" steps and static calls whose result is used are arguments: built by
    their recipe where they are first used, and passed again as the same object later.
  * The case's own call comes last.

  A case runs only where the sequence builds and calls in the order architect's harness does.
  If not, it is skipped, with the reason. The model's limits make some cases unexpressible: the
  result of an instance call used later, an element of a step's array, an object first built
  inside another argument and then used again, and more than one script per case. Others would
  run in a different order or with different effects: a build order that differs from the
  script's, a step whose result nothing uses, and an object argument of the case built before
  the script or between its steps (the harness runs the whole script at the case's first recorded
  argument). Also skipped: a script that does not start by making an object of the entry's class
  on plain values (the harness initialises that class before the script, a sequence where it is
  first used), and a recorded call that throws on HotSpot (the harness goes on after it, a
  sequence stops). A case that names a script the process has not registered is refused, never
  run, so it cannot fail to build on both versions alike and pass unnoticed. A skipped
  case is not covered, so its root stays below G2 until another case covers its entry.
* **A wave that writes itself.** `architect scaffold DIR --classes C,... --recorded --name W<n>`
  writes a whole wave with nothing left to write by hand. Its entries are the entries `scaffold`
  finds in the classes that the original's tests call. Its one root statement's cases are those
  calls, each pinned to the original's outcome by an oracle that accepts every outcome. The gates
  compare each outcome with the original's. A call is kept only where the original runs it to an
  outcome the observers can show, and gives the same outcome in two runs (forwards and reversed);
  the rest are counted by reason. The evidence is each kept entry's Javadoc and the declaration
  line of each test class the recorder ran (it does not record which test made which call). An extension may constrain only new entries (§14), so entries the run
  already has cannot get recorded roots this way. check-tree replays those (§17.15). The same
  rule makes such a wave fit the start of a run, or a run whose root is split, never a run whose
  root is one leaf.

On a copy of the Commons CLI run as it stood before its root became one leaf (PR 56),
`scaffold --recorded` over CommandLine, Parser, PosixParser and DefaultParser found 13 new
entries. The tests call one of them, CommandLine.addOption, three times, from scripts that build a
CommandLine and Options through the public API. `grow` accepted the wave. Root R21 passed on
HotSpot, and all three cases agreed in jvm2lean's model as sequences, so R21 is G2. The model
tests have a scripted case for each of these skip reasons: one that uses an instance call's
result, one whose build order differs from the script's, one whose recorded call throws, one
with a static field's object between two recorded objects, and one whose entry class the script
does not make first. Each is skipped with its reason.


## 18. Good design: outside analyzers and a panel of three

The goals of §17 are measures architect computes itself. A run could meet all of them and still not
be well designed: on Commons CLI every goal about duplicates was met while PMD still found a
block repeated in two parsers, and three independent reviewers named indirection that the
refactoring itself had added. So "good" has a definition that does not come from architect:

> A design is good when every code quality analyzer passes and a panel of three reviewers
> decides that it meets design best practice.

From the fourth edition of the rules on, "every analyzer passes" has a measure: no rule of an analyzer finds more than it finds in the
original (§18.12). The owner's words: not all feedback of an analyzer has to be met literally, and what can be met depends on the system.

From the fifth edition on, the re-design also has to be much better than the original: of the findings the analyzers have on the original,
at most a quarter is left (§18.13). The owner's words: legacy Java code we migrate is supposed to be much better after the re-design.

From the sixth edition on, the design is chosen among several before any code is written (§18.14).

A target with `design_check` holds a run to it. `architect target` puts it into every newly
adopted target, and an agent may not turn it off. Only the run's setup can: `"design_check": false`
in `run.json`, before the harvest. Targets adopted before this section stay as they were.

### 18.1 The analyzers (goal `analyzer_findings`)

`analyzers.py` runs PMD (its Design, Best Practices, Error Prone, Multithreading and Performance
categories), PMD's copy-paste detector (50 tokens), SpotBugs (every detector, highest effort,
lowest threshold) and Checkstyle (the Sun rules without those about layout, which are a
formatter's job). Versions are pinned by SHA-256. A tool that cannot read some of the code is an
error, never "no findings".

* They run on the **clean tree** (§17.8), so dead code behind the frontier does not count. The
  adapters of open nodes do not count either: the next step replaces them. Nor do the classes the
  target keeps on purpose (`keep_old`).
* **No step adds a finding of any rule** (gate `target`), however many of another rule it removes.
  The end of an improvement round is also compared with its start, by the total.
* **A run is done with none left**, except those a panel has excepted.

A finding's key names the tool, the rule, the class and member and the message, without line numbers.

### 18.2 The panel (goal `design_panel`)

When every other goal is met, `next` says `review` (exit 10) and `architect review` holds the
panel. architect starts the reviewers itself, each a new process in an empty directory that holds
only the code. The default is Claude Code with every customisation off and only reading tools;
`$ARCHITECT_REVIEWER` names any other program that reads a prompt on stdin and prints one JSON
object. Whoever wrote the code writes no part of the prompt except the reasons for exceptions.

1. **Review.** Three reviewers score the code from 1 to 5 against `suite/design-rubric.md`:
   cohesion, coupling, one place per rule, encapsulation, simplicity, changeability. They list
   findings, each with a line that must exist. They are not told that there is an original. Where the
   target requires the original's own test suite (`test_libs`), they get it as tests the code must pass.
2. **Vote.** Three new reviewers get the code, the original's sources, every blocking finding of
   round 1 and every exception asked for, and that suite too.
   They vote on each: is it real and blocking, and do the published API, the observable behaviour or
   that suite force it?

What follows is code (`review.judge`). A reviewer accepts when every score is at least 4. A blocking
finding stands when two voters confirm it, unless two say it is forced. The design is accepted when
two reviewers accept it and no blocking finding stands.

### 18.3 Exceptions, and what happens after a rejection

A finding that cannot be fixed without changing the API or the behaviour, or breaking the original's
test suite where the target requires it, may be excepted:
`architect review --list FILE` writes the findings left, the agent gives each a reason, and
`architect review --exceptions FILE` puts them to the vote. Two of three must agree. Every finding
left needs either a fix or a reason before a panel sits, and a panel takes at most 150.

A rejection is an unmet goal like any other. `next` says `improve` and lists what the panel left
open, and `architect reopen <leaf> --goal design_panel` (or `revisit`) starts a round, charged to the
target's `rounds`. A panel's record holds for exactly the code it saw, so any change needs a new one.
The same code never gets a second panel: asking again until the answer pleases costs a round each time.

### 18.4 What is on record, and what that proves

Each panel is kept as `reviews/V<k>.json`: every score, finding, vote and reason, the models that
answered, and the digest of the rubric and of the tree. `status --check` recomputes the verdict from
the votes and rejects a record that was edited or not logged, and the replay checks that the record is
about the tree the run had at that step. `check-tree` and `REPORT.md` hold a finished tree to both goals.

What this does not prove:

* **That the panel sat.** A model's answers do not replay. Someone who can edit the run directory
  could write a whole false record and log line that agree with each other. Everything else in a
  replay is derived again; this is trusted.
* **That three reviewers are three opinions.** They are usually the same model. `--model` changes it.
* **That the reviewers do not know the code.** They are not told where it comes from, but a model may
  recognise a well-known library.
* **That the design is good for what comes next.** The panel judges ease of change by reading. Making
  the same change to both versions and comparing the work would measure it, and is not built.

### 18.5 Where the panel and the other checks disagreed

The second run on Commons CLI (`runs/commons-cli-design`) was the first that a panel judged from the start. Three
panels rejected it, and two of their demands could not be met under the rules as they were:

* **Size.** All reviewers asked for a class of 550 lines to be split into its three concerns. Two limits
  forbade it: an entry may not touch more classes than before the step (§16.10), and `class_deps` may not
  exceed the original's number (§17.14). An earlier step had put the classes inside one another only
  to stay within them, and the panel rejected that as well. Both limits count classes and dependencies, so
  they favour one large class over three small ones that do the same.
* **The original's tests.** An analyzer finding came from a package-private method that the original's own
  suite calls. The target requires that suite to pass, but the voters were told only of the API and the
  behaviour. They refused the exception, rightly by what they knew, and the goal could not be reached.

So under a target with `design_check`, where a panel judges whether a split pays:

* An entry may touch more classes than before a step when each one more is a class the step makes, or one
  the entry ran in the original (`architecture.coupled`).
* An entry may cost more than before a step while it costs no more than in the original and all entries
  together cost no more than before the step (`architecture.moved`). Panel after panel asked for the same
  small repairs, such as one lookup shared by two methods, or a prefix test in place of a regular
  expression. Each adds one method or one visible branch to an entry, and the old limit refused even one.
  It also paid for the opposite: a regular expression or a stream hides a branch from the count.
* An `"original"` budget of `class_deps` allows, on top of the original's number, the dependencies to and from
  classes the original did not have (`target.split_deps`). This holds only while `propagation_cost` is
  within the original's value and no entry is costlier. The classes the original had may not depend
  on each other more than they did. A budget given as a number stays that number.
* The voters get the original's tests and look the claimed use up there (§18.2).

Other targets are held to the old limits. What this gives up: `propagation_cost` is a share, which small classes
lower, and a dependency can be routed through a new class, where it is not counted. No number stops a
design from being split too far any more. Only the panel does, by its scores for coupling and simplicity.

**How the run ended.** It stopped at a plateau after eight panels, with every goal met except `design_panel`. No panel
accepted a design, so the run delivers no finished tree. The number of reviewers who accepted was 0, 0, 0, 0, 1, 1, 0, 0.
The gap (the problems a panel left open) was 2 after the sixth panel, 3 after the seventh and 5 after the
eighth, though each step repaired findings of the one before it. What that shows about the panel:

* **Its scores vary more than late repairs change them.** Most scores of the last four panels are 3 or 4, and 4 is the bar.
  Panels also ask for opposite things: the sixth objected to a flag kept in a field as well as passed as a
  parameter, and the seventh and eighth to the same flag passed only as a parameter.
* **Reviewers ask for what they cannot know is forbidden.** Several panels called renaming `Util` free, but the
  original's own `UtilTest` calls it. They also called renaming the field `shortOpts` free, but it is part of the
  serialized form of a public class. Voters on exceptions see the original's tests; reviewers do not, and a SHOULD
  they raise by mistake still lowers a score.

**Measured afterwards,** outside any run, on the design the eighth panel rejected. All reviewers were the same model
with the same rubric, and none of these scores counts as a verdict:

| code | tests shown | reviewers | mean score | accept |
|---|---|---:|---:|---:|
| the design, panel V8 | no | 3 | 3.4 | 0 |
| the design | no | 3 | 3.9 | 1 |
| the design | yes | 6 | 4.0 | 5 |
| Commons CLI 1.4 | no | 3 | 2.6 | 0 (9 blocking findings) |

* Reviewers tell the design from the original by more than a point on average, and only the original drew blocking findings.
* Two panels' worth of reviewers on the same code differed by half a point on average. A change that small between
  two panels says nothing about the code, and the plateau rule reads it as if it did.
* Reviewers who saw the tests accepted more often (5 of 6 against 1 of 6). With so few reviewers this is a strong hint,
  not proof. They get the tests from now on (`review-3`, §18.2). The bar and the size of a panel stay as they were.

**The next run was accepted.** `runs/commons-cli-design2` has the same boundary, roots and target, and starts from an
improved version of that design. Three panels judged it, each a changed tree:

| panel | reviewers accepting | what stayed open |
|---|---:|---|
| V1 | 1 of 3 | `simplicity`, 3 from two reviewers |
| V2 | 1 of 3 | one 3 from each of two reviewers, for `encapsulation` and `simplicity` |
| V3 | 3 of 3 | nothing; every score is 4 |

No panel of this run raised a blocking finding, and each granted all 60 exceptions asked for. The tree is
`refactored/commons-cli-design2`. What to keep in mind when citing it:

* It was started after a plateau, knowing from the measurement above that it would probably be accepted. A new run is
  a new set of rounds, so nothing but its record (`run.json` names the earlier run) stops a design from being
  submitted until a panel says yes. Give the number of panels with every acceptance: here eleven, over two runs.
* A 4 is the lowest score that accepts, and the third panel gave no 5. Its reviewers still left suggestions.
* It is one library, and one the harness was developed on. How architect does on a library it has not seen, and whether
  it does better than refactoring without it, is not measured.

### 18.6 A trial on a library architect had not seen: no better design

`measurements/unseen-library` holds a trial whose protocol was committed first: the same model re-designed Commons CSV 1.4 with architect and
without it, for the same goal and with the same rubric. Six blind reviewers per version scored both the same (3.69 and 3.67; the original 2.33). Side by side, all
eight reviewers preferred the version made **without** architect. By the rule set beforehand no difference was shown; nothing in it supports the claim that architect leads
to better designs. The run with architect cost 3.5 times as much and did not finish.

One cause was found and measured. The entry cost (§16.10), which gates **architecture** and **target** hold a step to, adds up the whole complexity of every method an entry
may run, static initialisers included. It charges a class's set-up to each of its getters, and counts 1 for every method without a decision. So it refused the immutable
`CSVFormat` that the reviewers preferred, as 45% costlier than the original, although by decisions alone it is 40% simpler. Gate **leaf-shape** also refuses changes to package-private classes and
to internal constants, which no user of the library can see. Under these rules, a rejection by them is not evidence of a worse design. §18.7 changes them for new runs.

### 18.7 The second edition of the rules: count decisions, leave cohesion and coupling to the panel

A design is good when the analyzers find nothing and the panel accepts it. The trial of §18.6 showed that architect's own counts could refuse a design before either
was asked. A target states which edition of the rules it is held to (`rules`). A run's first target gets edition 2, the run keeps the edition it began with, and an
agent cannot choose. Targets on record state none and stay under edition 1, so every published run replays as it did.

What edition 2 changes, only for targets with `design_check`:

* **Complexity counts decisions.** `live_cc` and the cost of an entry are cyclomatic complexity minus 1 per method. Splitting code into steps
  without a decision costs nothing; a new `if` costs what it did.
* **One limit for an entry's cost:** `entry_growth` (10%) more than in the original, rounded up to a whole decision, in gate **target** and gate **architecture** alike.
  Before, a step also could not cost more than the step before it, so a cheap design accepted first shut out a better one.
* **Cohesion and coupling are the panel's.** `lcom4_over_1`, `class_deps`, `propagation_cost`, `wmc_max` and `rfc_max` are shown and have no budget unless the target sets one.
* **Internal classes may change.** An in-place leaf may change or drop a class of the original that no user can name, no class users can name inherits from, the boundary does not
  mention, and no class outside the leaf's files uses (looked up in the bytecode and in the sources, since an inlined constant leaves no trace in bytecode). A saved form still has to stay.

Unchanged: behaviour, API, hooks, clones, forwarders, the worst method, cognitive complexity, method length, analyzers and panel.

Checked on the trial's two designs, in throwaway copies. The version made without architect passes everything but analyzer findings (17 against 14, five rules with new ones), which
its author would have to fix or have excepted. A version of it that no longer publishes a method is refused, and in the tests an entry with ten new decisions is refused.

**What this does not do.**

* The cost of an entry still includes the decisions of static initialisers. That base hides small growth: six pointless decisions in `CSVFormat.getDelimiter()` passed the cost limit,
  and only the analyzers refused them. Edition 1 has the same blind spot.
* The edition was written after seeing one trial, and checked on the same two designs. That it leads to better designs is not shown. The trial made to find out (§18.8) came out against it.
* `check-tree` could not finish on Commons CSV within its hour (§18.6). That was a separate fault, mended in §17.15 (a cap on the calls recorded of one test).

### 18.8 A second trial, with the second edition: worse designs

`measurements/unseen-library-2` holds a trial on minimal-json 0.9.5, three authors with architect and three without, protocol first. The versions made **without** architect won all 9 pairs
with all 27 votes, and scored 3.90 against 3.75 on average. By the rule set beforehand, architect's designs were worse. They used 4 times as much. Behaviour was kept by all six.

What the diagnosis found:

* The gates refuse all three designs the reviewers preferred. Reasons are a declared `serialVersionUID` equal to the computed one (a fault), an entry without decisions that gets two, two published
  methods wrongly said to be no longer called, and analyzer findings that were in the original too, but suppressed there.
* That is the second trial in which counts that stand in for good design refused what reviewers prefer. Mending the refusals of the first (§18.7) left others of the same kind.
* A panel that accepts 3 of 3 says less than it seems to: of six fresh reviewers, none accepted a1 and two accepted a3, both of which architect's own panel had accepted 3 of 3.

What architect does show, in both trials, is that behaviour was kept, with a record that can be replayed. The versions made without it kept their behaviour as well.

### 18.9 The third edition of the rules: the analyzers and the panel decide

Good design is defined as: the outside analyzers find nothing and the panel accepts. Two trials showed that architect's own counts refuse designs that reviewers prefer. So a run's
first target now gets edition 3, and its counts no longer stand for good design. Runs on record keep their edition and replay as they did. For targets with `design_check`:

* **Counts are shown, not enforced.** `live_cc`, `max_cc`, `forwarders`, `clone_groups`, `entries_costlier`, `npath_max`, `cognitive_max`, `cognitive` and `longest_method` join those §18.7 released: no budget unless
  the target sets one. The ratchet on an entry's cost and footprint in gate **architecture** is off unless the target budgets `entries_costlier`. PMD and its copy-paste detector still judge complexity and clones.
* **A step may add an analyzer finding.** `done` still allows none that the panel has not excepted, and no panel sits before each is fixed or argued. Before, removing a suppression counted as adding what it hid.
* **`toString`, `hashCode` and `equals` are no hooks.** The JDK calls them too, which bytecode does not show.
* **Constructors need no reason under `unbound`.** The harness calls methods only, so no entry could bind one; a forgotten reason kept one author of §18.8 from ever reaching the panel.

Unchanged: behaviour, published API, saved form, other hooks, no old code left behind, the target's own modules, analyzers and panel at the end.

Checked on the designs of §18.8 in throwaway copies: the three the reviewers preferred, which edition 2 refuses, pass every gate of a first step. The same design is refused with a published method hidden, a
published class made final, a wrong `serialVersionUID`, or a wrong `JsonArray.size()`. That last one is refused only where the run's cases reach it: wrong above 4 elements was seen, wrong above 6 was not.

**What this does not show.** That architect now leads to better designs. The rules were changed after looking at two libraries, neither of which can serve as unseen again. An obstacle is gone; whether anything in the
harness helps a design, beyond giving the author the same rubric and analyzers, is open, and takes another trial.

### 18.10 Design feedback at every step

Until now the names of the analyzers' findings reached the agent only when no node was open any more. In the two design runs on record the first leaf removed nearly all findings that were ever removed (587 to 73 and to
63), and nothing told the agent what a later draft added. `check` and `submit` now say, beside the gates, what a draft changes (`feedback.py`), also when a gate refuses the draft:

* **New, gone, moved, kept.** Findings are paired by key, then by the line of code they are at, then by class and member. So a renamed or moved problem is neither fixed nor new. Kept ones are counted, with how many the original had.
* **Suppressions.** A class with more of them than before is named: they hide findings and fix none.
* **Design pointers** (`pointers.py`): places where a reviewer is likely to ask a question. One is shown: a class whose fields were all final in the original and are not any more. No outside analyzer reports
  it, and it was the reason all side-by-side votes gave against architect's design in the first trial. Three others were built, tested and switched off (§18.11).

What it may not do is as much a part of it. **Feedback refuses nothing**: two trials showed what counts do as gates (§18.6, §18.8). It is no goal and no grade, a replay does not compute it, and no reviewer is shown it, so that a panel's
agreement stays evidence. Where it cannot be computed, `check` says so and goes on.

### 18.11 What a measure must show before it may do more

`validation/` holds the evidence and the means to repeat it. The rules it follows:

* **First the hypothesis, then the data.** What a measure claims, the sample, the controls, the analysis and what follows from each outcome are pushed before the data is collected.
* **New data.** A measure is never confirmed on the code it was made from. Commons CSV, Commons CLI and minimal-json are used up.
* **Controls.** Every study has one that must show an effect and one that must not. If either fails, nothing is concluded.
* **The library is the unit.** Many hits or votes about one library are one observation. Sample sizes come from a power calculation.
* **Every result is published,** and what was found by looking around is called exploratory.

A measure can have one of four places:

| place | effect | what it takes |
|---|---|---|
| off | measured only | |
| shown | the agent reads it | the same result every time, sees at least 80% of the planted defects it claims, reacts to at most 5% of the neutral edits, and no confirmatory study speaks against it. Until one speaks for it, it is called unconfirmed |
| due | each hit is fixed or excepted before `done` | also: is better under no planted defect, and on libraries nobody has looked at it never speaks against the design blind reviewers prefer (five of five libraries for a measure named beforehand) |
| refuses a step | | none may: a step on the way to a better design can look worse |

`pointers.STATUS` says where each pointer stands. CI plants the defects again on every push and fails when a pointer that is shown misses what it claims, reacts to neutral edits, or changes its verdict.

**Study 1** ([result](validation/study1/REPORT.md)) asked of 90 libraries: is code a pointer points at later removed by its maintainers more often than comparable code? Both controls held, and **no pointer was supported**.
As its protocol had said, they are off: `UnusedMember` (+12 points, 95% interval -1 to +30), `RepeatedText` (-5, the wrong way; it also fails the planted defects) and `Forwarder` (+3). On the designs it was made from,
`UnusedMember` had looked perfect: reviewers had named 6 of 6 hits. `LostImmutability` cannot be tested this way and stays shown, unconfirmed.

**Study 2** ([result](validation/study2/REPORT.md)) asked whether one Claude judge, and six measures of the analyzers, agree with what people decided: experts' ratings, and restructurings that maintainers made and kept. **Neither may be used
yet.** The judge agreed with experts in 86.5% and with maintainers in 89.7% of cases, but it nearly always knew the library, and where it did not it was mostly wrong; the neutral control was faulty. No measure agreed with the maintainers beyond chance, the number of
findings least of all (54%).

**Study 2b** ([result](validation/study2b/REPORT.md)) asked the same judge once more, about 114 libraries whose classes it could not name. It agreed with the maintainers in 82% of them, and in 78% where they had merged classes. **It still does not count as
calibrated:** it failed the neutral control, where it says that there is no difference and, as the question allows no tie, always names the original. So its verdict on a re-design is no evidence, by the rule published beforehand.

**Study 2c** ([result](validation/study2c/REPORT.md)) tested three measures of the analyzers once more, without any AI, on 651 libraries no analyzer had been run on. **One passed, weakly: the complexity of the worst method** is lower on the maintainers' side in 62% of the
commits where it differs (one commit in five), for splits and merges alike. Repeated code, the strongest hint of study 2, is at a coin's 51%, and the cognitive count at 58% misses the bar. The number of findings, of decisions and of lines follows the number of files:
it says nothing about which version the maintainers chose. So the worst method's complexity may be shown and may guide what to work on, and its change over many re-designs is weak evidence; nothing else of the analyzers is evidence that a design got better.

**Study 2d** ([result](validation/study2d/REPORT.md)) was the third test of a Claude judge, named as such, after the owner left the decision to the agent. It tested a new instrument, the **strict verdict**: the same judge and question, but a pair has a winner only when
the same side is named in both orders and the margin is called clear or large both times. On 157 maintainers' commits from 147 libraries never asked about, it gave a verdict in 93 and was right in 88 (91.6% as the mean of splits and merges, 83.7 to 97.9); it gave no
verdict on any of 40 pairs that a program proves neutral, and a verdict against the defect in 20 of 24 planted ones, never for it. **Every bar passed: the strict verdict agrees with people about code written by people.** A single answer of the judge, or a majority of
answers, stays no evidence (study 2b). Whether Claude's own hand on the code sways the verdict is a separate test (study 2e) that comes before any verdict on a re-design counts.

**Study 2e** ([result](validation/study2e/REPORT.md)) was that test, and it **failed**. Claude rewrote the side that maintainers had left behind, in its own hand, with the structure proven unchanged. Against the maintainers' untouched side, that rewriting got the strict verdict in 7 of 40
commits (at most 4 were allowed), and only 12 of 19 verdicts were for the maintainers' side; on the same commits with people's hand on both sides, study 2d had 22 right and 3 wrong. All of the damage is where maintainers had merged classes. Against what it was made from, the
rewriting got a verdict in 3 of 40, but every one of 80 answers leaned to it. **So the strict verdict is no evidence across two hands:** not for Claude's step on people's code, and not for a re-design against its original as people wrote it.

**Study 2f** ([result](validation/study2f/REPORT.md)) asked about the situation study 2e left open: Claude's hand on **both** sides. Both sides of 80 maintainers' commits were rewritten by Claude apart, structure proven unchanged. The strict verdict named the maintainers' structure in 39 of 44
verdicts (88.1% as the mean of splits and merges), was wrong in 5 of 80 pairs, and gave no verdict on any of 19 pairs of two rewritings of the same code. **Every bar passed.** So the verdict counts when the same kind of hand wrote both sides, people's (2d) or Claude's (2f), and not across hands (2e).
This was the last test of a Claude judge. The instrument is fixed: `claude-opus-5-6` as judge and as author, the question in `architect/suite/judge.md`, the strict rule.

**The outside analyzers are `due` by the definition of good design (§18), not by this evidence.** They do not meet it: `validation/REPORT.md` says how far they are from it. Changing that changes the definition, which is the owner's to do. The owner has since said that not every finding has to be met; from the fourth edition on only what a rule finds beyond the original is due (§18.12). The owner has also said that a re-design has to be much better than the original; from the fifth edition on a quarter of the original's findings at most is left (§18.13).

### 18.12 Ground rules: how much of the analyzers' feedback must be met, and who decides (fourth edition)

The owner asked two questions: what is a good balance, when a system cannot meet every finding, and who decides it, agents? They were put
to a brainstorming of four peers on 29 December 2026 (who decides, and by what evidence; the rules themselves, with the data on record; an adversary;
how to build it). What follows is what was settled. The owner can overrule any of it.

The owner has since overruled one part: "no worse than the original" is not enough. §18.13 says what replaced rule 3 and how rule 8 reads now.

**Who decides what.** Agents decide cases. They never decide the standard.

| decision | kind | who |
|---|---|---|
| what good design means, what a rule demands by default, any change of these ground rules | a value | the owner |
| a rule demands more, or less, than the default | a fact | a study whose hypothesis, sample, cut-off and consequence were pushed before its data (§18.11). There is none yet, so the default holds for every rule |
| does the API, the behaviour or a test force this finding | a case | three voters, never the author (§18.3) |
| does a rule find more than in the original, and is all of that fixed or excepted | arithmetic | architect |
| the design itself | | its author, then the panel (§18.2) |

**The rules.**

1. **Behaviour first.** No finding and no reviewer is a reason to change the behaviour, the published API or the saved form. A defect of the
   original is reported, not repaired: the roots are frozen.
2. **The original is the measure.** For every rule of every analyzer, the re-design has at most as many findings as the original. What is over
   is due: it is fixed, or the panel excepts it because the API, the behaviour or the original's tests force it.
3. **What is within the original's count asks for nothing.** It is shown. Fix it where the design gets better, never to lower a number.
4. **A tool is never silenced.** A mark that suppresses findings counts as a finding. No rename, wrapper, forwarder or nesting to get under a count.
5. **When the judges disagree:** behaviour, API and tests first, then the panel, then an analyzer's rule. The author keeps the design that can be defended
   and reports where they disagreed.
6. **A reason must be one that can be checked.** "The fix would make the design worse" is not accepted yet: the eleven panels on record granted 679 of 683
   exceptions, so nothing shows that voters refuse a reason that reads well.
7. **What agents do is no evidence about a rule:** not how often they fix a finding, excuse it or grant an excuse. One model writes, reviews and votes. Evidence
   comes from people who neither wrote the code nor saw the finding, or from a measured outcome. The unit is the library.
8. **A rule changes what it demands only in a new edition that names a study registered beforehand,** never in a commit that changes how an open run ends.
   A run keeps the edition it started with.
9. **Every claim about design says what it rests on:** a confirmatory study, a look at data (exploratory), or judgment.
10. **The owner gets one decision at a time,** with the numbers, the file they are in, and the strongest case against the recommendation.

**How architect holds a run to rules 2 to 4** (`baseline.py`). A new target got `"rules": 4` (since §18.13: 5). Goal `analyzer_findings` then counts, per rule, how many more
findings the clean tree has than the original, without the classes in `keep_old` on either side. `audit`, `next` and `review --list` name the rules that are
over and the findings that may be the new ones; the panel is asked about those and about nothing else, and an exception for a finding within the original's count
is refused as not needed. The count is per rule and not per class and member, because a pairing by name makes a renamed class look new (27 against 18 of 282
findings on record) and lets pasted old code pass as old. Runs on record keep their edition and replay as before.

**What this would have meant on the eight designs of the two trials** (exploratory: counted afterwards, on libraries that are used up):

| | third edition | fourth |
|---|---:|---:|
| findings to fix or to argue before a panel | 282 | 8 |
| designs with nothing due | 0 | 5 |
| the six findings that repairs asked for by reviewers bring (§18.11) | due | all within the original's count |

The eleven panels on record voted on 60 to 65 exceptions each, nearly all for findings the original has too.

**What it gives up.** The analyzers no longer push a design beyond the original: the target and the panel have to. One finding of a rule can be traded for
another of the same rule, and removing dead code makes room. By the bar of §18.11 the analyzers had not earned more: on 304 classes rated by experts their
findings go with "hard to maintain" at -0.02, and reviewers named 2 of 282 as worth a fix.

**Where the peers disagreed, and what was decided.**

| proposal | from | decision |
|---|---|---|
| three groups of rules: must fix, must answer, advisory | the first draft | not adopted. Every sorting on offer used cut-offs chosen after the data; "must fix" belongs to a failing check, not to a rule |
| nine PMD rules become advisory | an earlier peer | not adopted: no study behind it. All their findings on record are the original's own, so rule 2 covers them |
| seven rules that experts' ratings support are due also where inherited | the rules' peer | not adopted yet: exploratory. They are the first candidates for a study |
| a design reason as an excuse, judged by voters | the first draft | not until voters pass a check with planted reasons: refuse at least 80% of false ones, grant at least 80% of forced ones, on five libraries |
| block on behaviour only until a study supports a rule | the adversary | not adopted: the owner's definition holds the analyzers in. "No worse than the original" is what is left of it without a study |
| pair findings by class and member | two peers | per rule instead: see above |

**Not shown.** That designs get better this way. That the reviewers judge as experts would: in §18.8 a design one panel accepted 3 of 3 was accepted by 0 of 6 new
reviewers. Next: the check with planted reasons, and a trial with one arm that has the behaviour gates only, which needs the owner's word because it uses a
weekly limit.

### 18.13 Much better than the original (fifth edition)

Asked whether "no worse than the original, rule by rule" is the right reading of the definition, the owner answered on 29 December 2026: stricter;
legacy Java code that is migrated is supposed to be much better after the re-design. What good design means is the owner's to decide (§18.12, first
row of the table), so this is a decision and not a finding, and everything below that rests on it is labelled so.

**The rule.** It joins the ten of §18.12 and replaces the third:

* **2a. Much better.** Of the findings the analyzers have on the original, at most a share is left in the re-design: **a quarter**, until the owner
  names another number, or another share for one system. What is left is counted per rule, like everything else: what the rule finds now, up to what it finds in the
  original. The sum over the rules may be at most the share of the original's total, rounded up.
* **3. What is left within that share asks for nothing.** It is shown. Which findings go is the author's design decision; that enough go is not.
* **8, as it reads now.** What every rule demands by default changes only by the owner's decision, in a new edition that names it. A single rule
  demands more or less than the default only in a new edition that names a study registered beforehand. Neither changes how an open run ends.

Rules 1, 2 and 4 to 7, 9 and 10 stand. What a rule finds beyond the original (rule 2) is still fixed or excepted by the panel.

**Who sets the share.** The owner, and nobody else.

| | who | where |
|---|---|---|
| that a re-design has to be much better than the original | the owner's decision of 29 December 2026 | this section |
| the default number for it: a quarter | proposed here for the owner's "much better"; the owner's to confirm or to change | `baseline.SHARE` |
| another share for one system, because of what that system can meet | the owner | `"analyzer_share"` in the run's `run.json`, before the harvest |
| a smaller share than the run's | the author of the design | `"analyzer_share"` in the target |
| a larger share than the run's | nobody | `architect target` refuses it |
| what counts as left | architect, by arithmetic | goal `analyzer_share` |

No vote of the panel moves this count. The panel is asked only about what a rule finds beyond the original, so a finding within the original's
count can get no exception, and an excepted finding is counted like any other. A mark that silences an analyzer is a finding (rule 4), on both sides.

**How architect holds a run to it.** A new target gets `"rules": 5` and `"analyzer_share"`. Goal `analyzer_share` is the number of the
original's findings left on the clean tree, without the classes in `keep_old` on either side, against the share of the original's total. As with
`analyzer_findings`, no single step is held to it; the run is done, and a panel sits, only once it is met. `audit` and `next` name the rules with the
most left, and a tree's report states the original's count, what is left and what may be. Runs on record keep their edition and replay as before.

**What this would have meant on the eight designs of the two trials** (exploratory: counted afterwards, on libraries that are used up; the designs were
made while every finding was due, §18.9):

| design | the original has | left | share left | may be left at a quarter |
|---|---:|---:|---:|---:|
| Commons CSV, with architect | 239 | 14 | 5.9% | 60 |
| Commons CSV, without | 239 | 15 | 6.3% | 60 |
| minimal-json, with architect, three attempts | 434 | 39, 42, 41 | 9.0% to 9.7% | 109 |
| minimal-json, without, three attempts | 434 | 39, 44, 40 | 9.0% to 10.1% | 109 |

All eight meet a quarter. Under the fourth edition a design that kept all 239 or all 434 would have met the analyzers' goal as well.

**Why a quarter and not a tenth** (judgment). All eight designs would have met a tenth too, one of them with nothing to spare (44 left where 44 may
be). But they are two small libraries, and they were made under rules where all that was left had to be argued before a panel that granted 679 of 683
exceptions. A quarter leaves room for what a system's published API forces without a vote. The owner can set any other number.

**The strongest case against it.**

* A count of findings has not been shown to measure design. On 304 classes rated by experts the analyzers' findings go with "hard to maintain" at -0.02,
  and reviewers named 2 of 282 findings as worth a fix (§18.11, §18.12).
* Cheap findings pay like costly ones. Of the 434 findings on minimal-json, 190 are one Checkstyle rule about `final` parameters and 47 another about
  comments on fields. There these two do not reach a quarter (325 have to go); in another system they might.
* While every finding was due, the designs made with architect were judged no better and then worse than the same model's without it (§18.6, §18.8).
  Pressure on a count has not given a better design yet.
* The share rests on two libraries. A system whose published API forces most of its findings will not reach it; then the owner states another share.

**What it does not change.** The panel still judges whether the design meets best practice, not whether it is much better than the original. Asking
reviewers to compare the two is a new kind of judgment, and nothing shows yet that they would make it as people would.

**Not shown.** That a design with a quarter of the findings is a better design, or a much better one. The decision makes the analyzers demand an
improvement; whether that improvement is one of design is what a study would have to show, with experts' ratings or with what later changes cost.

### 18.14 Several plans before any code, and what a later change costs (sixth edition)

The owner asked for papers on other automated ways to design and for a comparison with architect, and on 29 December 2026 decided on two of three proposals: compare
several plans before writing code, and measure what a later change costs. The third, reviewers from another family of models, was declined: **all reviewers and judges stay on
Claude, and no code goes to another provider.**

**Why** (from papers, most of them recent and not peer reviewed; none tested architect). Search-based re-design looks at many alternatives where architect worked out one
([NSGA-III](https://arxiv.org/abs/2005.06510)). Agents that planned first chose what people had chosen more often, 14.1% against 7.7%, and 19.4% with the best of several plans picked by someone who knew the answer
([CodeTaste](https://arxiv.org/abs/2603.04177)). Merging several designs into one did worst of twelve ways to work together ([topologies](https://arxiv.org/abs/2606.01490), judged by models only). And both of architect's own trials
(§18.6, §18.8) polished one design to the end.

**Several plans** (`plans.py`, `architect plans`). Between the approval of the roots and the first target:

1. **Likely changes are put on file first,** so that no plan can pick the changes it is good at. The owner lists them in `run.json` (`"changes"`, 3 to 12 sentences, before the harvest). Without a list, one fresh reader who sees
   only the original writes six.
2. **The author writes three to five plans:** the idea, every class that is new or gets another job, with that job, and, where the plan has them, `modules` and `keep_old`. Two plans with the same classes are one plan.
3. **Three fresh judges** read the original, its tests, the changes and all plans. Plans carry letters, in another order for each judge. A judge first says what each change would touch in each plan, then puts the plans in order.
4. **Arithmetic chooses:** the plan that a majority places above the most others. What the plans would touch is on record but does not count: one class that does everything is touched by every change exactly once.
5. **The plan is built whole.** The first target takes its `modules` and `keep_old`; others are refused. Its classes are shown by `architect audit` (which of them the code has) and held to nothing, because a design may
   learn on the way. That is the lesson of §18.7 to §18.9.

The same plans are never judged twice. If the chosen one cannot be built, compare again with all of them and at least one new one, until a target is adopted. A record is checked like a panel's (§18.4): that it is whole, was
logged, and that its choice follows from its orders. A new target gets `"rules": 6`. Runs on record keep their edition and replay as before.

**What a later change costs** (`measurements/change-cost`). The same change goes to the same kind of agent in the old and in the new design; what it uses, whether it solves the change, and what it touches is measured. That is an outcome and
not an opinion, which §18.12, rule 7, asks for. The changes are ones the library's maintainers really made later, and each hidden test passes on their release. A version that is certainly harder to work in is the control: if the measure
does not see that one, it says nothing. The pilot on Commons CLI is in `PROTOCOL.md` there, written before its data.

**The measure failed its control** (63 sessions, `REPORT.md` there). The control cost less than the original, 0.82 times, and not more: without comments it is half as long, and an agent pays for what it reads. So nothing follows about the
re-design, which cost 1.12 times the original, within chance. A second try had to see its control first, with larger changes.

**The second try failed too, and the measure is dropped** (`measurements/change-cost-2`, 48 cases). Eight changes, each to one rule that shows in several operations, proposed by an agent that saw only the published API. The control was the original
with those rules copied out by hand, at 1.05 times the length. The measure was the cost until the change holds everywhere: what an agent missed came back as a report to another one. Heavy copying cost 1.085 times the original
(95% interval 0.97 to 1.21, p = 0.15), and **no agent missed one of 366 tested places.** The re-design was therefore not measured. An agent that can read a whole library finds every copy. So on a library of this size the cost of a later
change is no evidence for a design, architect's or another's. Whether it is on a system too large to read at once is open.

**The strongest case against it.**

* The judges are the same model as the author, and picking a plan is a judgment nobody has checked against people's. A majority of three copies may only show their taste. What limits the harm: they pick among the author's own plans,
  and the finished design has to pass everything it had to pass before.
* An author can write one plan and two weak ones. Nothing here notices, except a reader of the record.
* Work before the first target is not refused, now as before; `next` only says that no design is chosen yet. The run cannot adopt a target, and so cannot be held to a good design, without the comparison.
* It costs four sessions before any code, on top of a run that already used 3.5 to 4 times what an author without architect did.

**Tried once,** to see that it runs: three plans for Commons CLI 1.4, one of them made bad on purpose (every long class cut into two halves). It took a minute; all three judges put the bad one last and
agreed on the first. The plans came from the agent that wrote this section, and the bad one was easy to see, so this validates nothing. It did show a weakness: the likely changes the reader wrote are close to
what the library's later releases really brought, which the model has probably seen.

**Not shown.** That the chosen plan is the best of them, or that designs get better this way. A change-cost measure that passes its control could show it: build two plans of one system, and see in which one later changes cost less.

### 18.15 Gradual improvement: one step at a time, each held to the same gates (`architect gradual`)

**The owner's goal** (1 January 2027): a decisive way to improve the design of a system gradually, with evidence that the design got better, without human judges and with one AI. People's own demands on a system (a fixed API, standards, requirements)
are not weighed against design: every step meets them or is refused.

**Why a second way.** The way of §1 to §17 re-builds a system top-down under frozen root statements. It is heavy, no run under the current rules has finished, and two trials found its designs no better than the same model's without it (§18.6, §18.8). The studies
of §18.11 gave three things to build on instead: a judge that agrees with maintainers **when it is sure** (study 2d), one weak measure (the complexity of the worst method, study 2c), and the knowledge that the number of findings says nothing about which version
people prefer (study 2c). `architect gradual` is built from these. It works on a plain source tree with its tests. It uses no contracts, no proofs and none of the node machinery.

**A step** is a copy of the current sources with one design move in it. `architect gradual DIR try` accepts or refuses it, the cheap things first:

| gate | a step is refused when |
|---|---|
| new | a tree accepted before has the same sources (the steps would go in a circle) |
| compiles | it does not compile alone, for Java 8 |
| api | a published member of the original is gone, or an overridable hook that the original's code calls is no longer called |
| tests | a test of the original's suite that passes on the original does not pass |
| small | more than 25 files differ from the tree before it, or a side has more than 5,000 lines: that is what the judge was tested on. A larger move is made in parts |
| better | neither holds: the judge's strict verdict names it; or the analyzers find less than in the tree before it and the strict verdict does not name the tree before it |

**The strict verdict** (`validation/study2d`). Two fresh sessions of one model (`claude-opus-5-6`) see the files that differ, as `one/` and `two/`, with the sides swapped, and answer `architect/suite/judge.md`. A version is named only when both name it and both call
the margin clear or large. Anything else is no verdict. The judge sees code and nothing else: no count, no finding, not what the step was for. The question, the view of the code and the rule are exactly the ones that were tested (`tests/test_gradual.py` holds them
equal); another model or another question is another instrument and has to be tested first.

**No count refuses a step** (§18.11). A design move often brings findings (a new class has members without comments), and a rule that finds more than in the original is due, as everywhere (§18.12). So there are three kinds of step, and `architect gradual DIR run` takes
them in this order, each made by a fresh author that knows nothing of the steps before it but what was refused:

1. `due`: remove what the analyzers find beyond the original. Accepted when they find less and the judge does not name the tree before it. If an author cannot remove it (some of it only a design move removes), it is not asked again until what is due changes.
2. `design`: one design move, chosen by the author. Accepted by the strict verdict alone.
3. `findings`: when three design steps in a row came to nothing and more than the owner's share of the original's findings is left (§18.13), remove findings, accepted as in 1.

It stops when nothing of this is left to try, or at the number of steps it was given.

**The anchor** (`architect gradual DIR anchor`, and after every five accepted steps and at the end of `run`). Steps that are each accepted need not add up: a judge that is right in eleven verdicts of twelve lets a wrong step through now and then, and preferences
between near neighbours need not be transitive. So the tree accepted so far is compared with the **original**, by the same strict verdict, together with two controls in the same batch:

* the original against itself after an edit of its layout that a program proves neutral: the right answer is no verdict;
* the current tree against itself with a known defect planted (`validation/Plant.java`; only the five kinds the strict verdict saw 30 times of 30) that still passes the tests: the right answer is a verdict against the defect.

The anchor counts only when both controls come out right. When it names the original, the tree goes back to the last anchor that did not.

**What is evidence here, and what is not.**

* One accepted step is not evidence that the design got better. The verdict on a step steers.
* **An anchor across two hands is not evidence.** The strict verdict agrees with maintainers when people wrote both sides (study 2d) and when Claude wrote both (study 2f), and is swayed when Claude wrote one of them (study 2e): it then prefers Claude's hand even on the structure people
  moved away from. An anchor of Claude's tree against the original as people wrote it may say "more like me".
* **So the first step is the hand** (`architect gradual DIR hand`). Fresh authors (`claude-opus-5-6`, the model that was tested) rewrite the original in their own hand, some 800 lines each, and a program proves that no declaration changed (`architect/suite/Shape.java`, which only parses: types,
  fields, methods, signatures). The tests and the published API hold it like any step; nobody judges it. From then on every tree is compared with this rewritten original, whose structure is the original's.
* **A valid anchor after the hand, naming the current tree, is evidence that the structure got better than the original's:** within the size the judge was tested on, with both controls right, judged and written by the model that was tested. It is what maintainers would probably have chosen,
  not proof: the verdict was wrong in 5 of 44 in study 2f and 5 of 93 in study 2d. `status` and every anchor say whether the hand was done (`same_hand`).
* The owner's goal (§18, §18.13) is separate and is shown by `status`: no rule over the original, at most the owner's share of its findings left, and the panel of three. Meeting it is what the owner asked for. It is not evidence that people would call the design better (study 2c).
* Behaviour is held by the original's tests and nothing else. That is weaker than §5's root statements with perturbed cases: what no test pins down, a step may change. `init` refuses an original without a passing test; how much the tests pin down is not measured yet.

**Tried once,** to see that it runs: minimal-json 0.9.5, whose 450 tests pass. Of five steps by fresh authors, three design moves were accepted by the strict verdict (the buffered input and then the reading of tokens taken out of the parser; one place for the writing
of JSON syntax), one was refused (no verdict: both answers said `slight`), and one step removed 41 findings that the new classes had brought. The anchor named the current tree, with both controls right. The model knows this library and the author of this section chose it, so this
validates nothing, and the anchor there was across two hands (the hand step did not exist yet), so by study 2e its verdict is no evidence of a better design; it shows the loop, the gates and the controls at work. A first anchor was void because its planted defect (a member made more visible) got no verdict; since then only the kinds the judge reliably sees are planted.

**Tried a second time, with the hand first,** on the same library. The first rewriting was refused whole: one of seven authors had stopped calling an overridable method that the original calls, and the gate for hooks saw it. Since then each part is held to all gates and goes back to
its own author with the reason; the second try passed (15 files in 7 parts, 32% of the lines changed, no declaration changed, 450 tests pass). Of ten steps after it, nine were accepted: four design moves by the strict verdict (the input buffer and then the reading of tokens taken out of
the parser; the lookup table of an object made to own its rule; one place for the writing of JSON syntax) and five that removed findings; one design move was refused (both answers `slight`). Both anchors, over 14 and 16 files and within the size the judge was tested on, named the
current tree against the rewritten original, with both controls right. The analyzers find 343 where the original has 434; the owner's quarter (109) is far off, and one rule is over the original by one. **This is evidence about this one tree, of the kind §18.15 allows; it is not a test of the loop:**
the model knows the library, and it is the one the loop was piloted on.

**Study 3: the loop on five libraries** ([result](validation/study3/REPORT.md); json-simple, exp4j, classmate, nanojson, semver4j, whose tests the owner allowed to be run). From the same rewritten original: the loop with up to 15 steps, dice (neutral edits and planted defects tried as steps), and the
same model re-designing in one go.

* **The loop's tree was named in 4 of 5 libraries** by a valid last anchor within the tested size, and never the base; the fifth was named too, over 36 files, which is beyond what the judge was tested on. All 14 anchors of the trial name the current tree with both controls right. In all five the worst
  method has fewer decisions at the end. That bar was met. These four trees are the first re-designs by architect for which there is evidence, of the kind the studies allow, that the structure is better than the original's.
* **Defects were refused:** 3 of 40 were accepted (7.5%, at most 10% allowed), none by the verdict; the judge named 27 of them as worse outright. That bar was met.
* **No neutral edit got the verdict** (0 of 19), but the protocol asked for at least 20, and the libraries offered 19 that stand. That bar is reported as not met, so by the letter the loop is not yet "shown to work".
* **Fewer findings is the weak route of the rule:** all eight dice edits that got through came that way, with the judge leaning against each, only not clearly.
* **One go was named against the loop's tree in 3 of 4 libraries, and never the other way** (no bar; budgets not matched). The one-go author splits a large class along all its responsibilities at once; fifteen small moves do not get there. One of five one-go trees broke the contract with subclasses, and only
  the gates saw it. So the gates and the judge held up, and the advice to make one small move per step did not pay.

**Study 3b: a bold move first** ([result](validation/study3b/REPORT.md); `architect gradual run --bold`). On the four libraries whose one-go tree stands, that tree was tried as the loop's first design step and up to ten small steps followed. All four bold trees were accepted by the strict verdict. Of 31
further steps, 3 were design moves the judge accepted and 21 removed findings. The final tree was named against the bold one where design steps had been added (two libraries, both over more files than the judge was tested on, so they do not count) and got no verdict where only findings were removed. **The bar
("small steps add to a bold start", 3 of 4) was not met.** So the recipe is: **the hand, a bold re-design, then steps that remove findings**; the anchor that counts is the one right after the bold move, while the change is still within the tested size. exp4j ended with 55 findings where the original has 384.

**Not shown.** Anything for libraries the model does not know, or for large systems. That the recipe above is better than one go alone at equal cost. That two trees of a loop, which share
most of their lines, are judged as well as the two rewritings made apart of study 2f (they should be: apart is the harder case). That steps stay good when an author has learnt what the judge likes. Anything for systems too large for the anchor to read: there the chain of steps and anchors per part is all there is.

**Not built.** People's own demands beyond the published API (standards, requirements) as gates of a step. Tests other than JUnit 3 and 4, and more than one module. A measure of how much the tests pin down. The panel of three on the current tree.

### 18.16 The validation service: the one who designs and the one who checks are kept apart (`architect service`)

**The owner's direction** (2 January 2027): the agent that designs updates the design and asks an endpoint to validate its quality; if it is rejected, it goes back to the drawing board. The checks stay out of the designer's sight and only the result is shared. More analyzers are to be used,
as long as they are freely available and open source.

**Why apart.** A check that an author aims at stops telling (§18.12). Study 3 showed where: every edit of the dice that got through came by the one route an author can see and count, fewer findings, and the two earlier trials found authors who chase findings making designs worse (§18.8). In
`architect gradual` the author is handed the findings and the judge's reasons. Here it is handed a verdict.

**Two sides.**

* The **operator** owns the system and the service's directory: `architect service HOME register NAME ...` takes a system in (it compiles, its tests run, the analyzers read it, and the original is rewritten in the author's hand, §18.15); `serve` answers over HTTP; `attempts NAME` shows everything about every attempt.
* The **designer** knows an address and a name: `architect kit` fetches what to start from, `architect validate` sends sources and gets the answer, `architect design` does both with a fresh author for every attempt, each from the kit, knowing only what was tried before and what was answered.

**What a tree is held to,** the cheap things first; the first group that fails ends it.

| group | what | what the designer is told |
|---|---|---|
| constraints | it compiles alone; every published member of the original is still published; the original's code still calls every overridable hook; every test that passes on the original passes. These are what people demand of a system, and they are not traded against design | everything: what broke |
| analyzers | the owner's rule (§18.12, §18.13), now over seven outside analyzers: no rule finds more than in the original, and at most the owner's share of the original's findings is left | that it failed |
| design | the judge's strict verdict names the tree against the kit's, with a neutral and a planted control in the same batch (§18.15); then the panel of three accepts it (§18.2), which is the owner's "team of three agents". More than 25 files or 5,000 lines changed cannot be judged and is rejected as too large | that it failed; or that it is too large |

A tree sent before gets the answer it got. A system takes 20 attempts, so that a designer cannot feel its way to what the checks are. When one of the judge's controls comes out wrong the answer is "undecided" and the attempt does not count: that is the service's fault, not the designer's.

**How much is told is the operator's decision** (`serve --feedback`): `verdict` (the default, above), `counts` (and how far off: findings left and allowed, rules over the original, the panel's mean scores), `full` (and every finding, the judge's reasons, the panel's findings). The less is told, the less
can be aimed at, and the harder the owner's share is to reach without knowing what is counted.

**Seven analyzers** (`architect/extra.py`): to PMD, its copy-paste detector and Checkstyle come SpotBugs with the plug-ins fb-contrib (LGPL-2.1) and Find Security Bugs (LGPL-3.0), Error Prone (Apache-2.0) and the compiler's own `-Xlint:all`. All are pinned by hash. On minimal-json they find 556
where the four find 434. Every `@SuppressWarnings` now counts as a finding, in the original too. The runs of §1 to §17 keep the four tools: a recorded run must not end differently because a tool was added. That more tools make a better judge of design is not claimed: study 2c found the number of findings
to say nothing about which version maintainers chose. They are here because the owner's definition of a good design names all code quality analyzers.

**What an acceptance means.** The owner's definition is met (the analyzers' rule and three agents), and the judge that was tested against maintainers names the tree, with its controls right, against the same code in the same hand. That is as much as §18.15 allows to be called evidence, within its limits: the designer has to be
the model that was tested, the change within the size that was tested, and behaviour is held by the tests alone.

**What hides the checks.** On one machine and one account, only the rule that a designer never reads the service's directory (`skills/architect-validate/SKILL.md`). The service speaks HTTP so that it can run under another account or on another machine, where the rule is not needed.

**Tried once,** to see that it runs: minimal-json, registered with the hand, served with the verdict only, three attempts by fresh authors (`architect design`). All three designs kept the tests, the API and the hooks, and **all three were rejected by the analyzers**: 403, 397 and 406 of the original's 556
findings were left where 139 are allowed, and 11 to 16 rules found more than in the original, most of it parameters that are not `final` (24 to 46 more) and methods without a full comment (18 to 25 more) in the classes the re-design added. The three designs were different (layers of input,
scanner and parser; one class per notation; a parser object per document) and the count did not move: an author who is told only "rejected" does not find out that comments and `final` are being counted, and does not come closer with each attempt. None reached the judge or the panel. So with the
verdict alone, the owner's share of the findings looks out of reach; whether `counts` is enough, or whether what the analyzers count has to be told in full, is the operator's decision and has not been tried. The model knows this library and the author of this section chose it: this shows the service at work and
nothing about designs.

### 18.17 Peeling layer by layer, with the driver starting every agent (`architect peel`)

The owner's points, 2 January 2027: a large system is not re-designed in one go; before anyone designs, it has to be shown, not claimed, that the system was understood; the design goes from the top
down, and after every layer the reviewers look at the whole and may send it back; three reviewers decide by majority, because design has no single right answer; and architect starts no model: it
tells the driving agent which agents to spawn. `architect/peel.py` is that flow, and only the flow. It reuses the gates of §18.15 and starts nothing.

```sh
python3 -m architect peel DIR init --src SRC --tests TESTS [--lib JAR]... --test-lib JUNIT.jar [--depth N]
python3 -m architect peel DIR next --json     # exit 10: spawn one fresh agent per entry, each with exactly the line under `say`
python3 -m architect peel DIR submit --json   # reads the answers and decides; exit 20: answers missing or not the ones asked for
python3 -m architect peel DIR status
python3 -m architect peel DIR out NEW-DIRECTORY     # the sources as they stand
```

* **Any model** (the owner, 2 January 2027: "The remote agent can run any LLM of choice"). No step names a model, and nothing in the flow belongs to one maker's agent. `submit --model NAME` puts on
  record what the driver says the agents ran on; architect cannot check it. What the studies found holds for the one model they asked, `claude-opus-5-6`, asked the way they asked it. With any other
  model nothing is known beforehand, and a run's own controls are all there is.
* **Probe.** Tests hold only what somebody thought of testing. So first of all one agent writes a program that drives the public API with many inputs, malformed ones above all, and prints what comes
  back. It counts if it prints at least 1,000 lines and the same on the original twice, the second time with one constant identity hash for all objects (HotSpot repeats its hash codes from run to run,
  so two plain runs do not show that a probe prints them). From then on every tree has to print what the original prints; a difference is sent back with examples. Twelve seeded faults say how much
  the suite sees, how much the probe, and how much neither; that is on record and no bar. Two tries; without a probe the run goes on and says that the tests alone hold the behaviour. A designer also
  has to state whether the behaviour is the same, and a stated change is refused.
* **Hand** (the step of §18.15, as spawned agents): fresh authors rewrite the original, a part of at most 800 lines each, a program proves that no declaration changed, and the gates hold each part.
  A part that fails goes back once; if one fails for good, the original stays as it was written and the final verdict does not count. `init --no-hand` leaves the step out, with the same consequence.
* **Layers** come from bytecode, no agent: the files nothing else refers to are layer 0, a file is one level below the lowest file that refers to it, files that refer to each other in a circle
  stay together, and a layer has at most 25 files (the size a judge was tested on). `--depth` opens only the first layers; the rest stays closed.
* **Understand.** One reader per layer writes a statement of it and takes an exam that architect sets and marks: six one-token faults seeded in the layer's files (the sites of §17.9), and for each
  the test classes that fail. The truth is the original's suite run on each fault. The mark is the mean overlap of what was named with what fails; the record also says what naming nothing would
  have scored. A layer whose readers fail twice is left as it is: nobody re-designs what nobody understood. Statements are about the legacy code, so a design that is sent back does not cost them again.
* **Design.** One designer may change every opened file and add files; every file of a layer not opened yet has to stay byte for byte. The result is held to the gates of a step of §18.15
  (compiles alone, the published API, the hooks, the original's tests), and a design that was withdrawn cannot come back.
* **Review.** Three reviewers and a control, all fresh. Each sees the step in full (`before/`, `after/`), the whole library as declarations only, layer by layer, closed files marked, and which file
  refers to which. They get no counts and no feedback (ground rule 9). Each answers: is the step acceptable and no worse than before; and is the whole on the right way (`continue`), did this step
  go the wrong way (`discard`), or was the design already wrong before it (`restructure` from a layer). The control is a fourth reviewer whose step only plants a known defect (`Plant.java`); if it
  accepts, the round decides nothing, and twice in a row stops the run.
* **Decide,** in code, by majority of the three: restructure (back to the state before the deepest layer that two of them want done again; once per layer), else discard (the step is withdrawn
  and made again from the state before it), else accept, else repair (the step is mended). Every layer gets three reviewed designs; then it is left as it was.
* **Feedback** to the next designer is one item per class: what reviewers objected to there and how many of them, next to what the analyzers find there now and found in the original. Classes two
  reviewers name come first. The analyzers' rules are not a gate here; the owner's share of the findings is for a clean-up after the design (§18.15 shows small steps are good at exactly that).

* **Verdict.** After the last layer the tree is compared with the one it started from: the question of `architect/suite/judge.md`, in both orders, with a neutral and a planted pair in the same batch,
  up to six judges. It is the strict verdict of §18.15, and the record says what keeps it from counting: a control that came out wrong or could not be made, two hands, a size beyond what was tested.
  It changes nothing: a tree named worse is reported, not taken back.

**What this is not.** The reviewers' majority is judgment by three copies of one model: it decides the flow and is no evidence that a design is better (§18.11). The exam's mark is measured, but
the bar (half) is a guess, and a model that knows a library from its training passes without reading. The flow trusts its driver: architect cannot see that a brief was passed on unchanged, or
which model answered; a token in every brief only shows that an answer belongs to it. And a spawned agent is not the tested judge: see the first try below. Evidence that the final tree is
better is still only the strict verdict, with both sides in one hand, valid controls, and a model whose verdicts were checked against people's decisions; so far that is one model.

**Tried three times.** None is a study; the author of this section chose the cases.

1. *The judge as a spawned agent.* Twelve pairs that `validation/study2f` had judged through a bare process were given to agents spawned by the driver, both orders, with the same question.
   Eleven strict verdicts came out the same (five right, both wrong ones wrong again, no verdict on both null pairs and on two undecided ones; one "right" became no verdict), and 23 of 24 single
   answers named the same side. But the agents ran on `claude-opus-5-5`: the driver's tool takes a family name, not a version, and gave that one. The tested judge is `claude-opus-5-6`
   (§18.11: another model is another instrument). Any model may be used (the owner's decision, above), so the record names it, and only for the tested one do the studies speak. Twelve pairs
   picked from the record are no calibration of another model.
2. *The flow on exp4j 0.4.8* (19 files, five layers of 1, 2, 3, 10 and 3 files; every agent on `claude-opus-5-5`). Layer 0 (`ExpressionBuilder`): the reader named the failing test classes of
   all six faults without running anything; the designer's step passed the gates; three of three reviewers accepted, with the same two remarks, and the control refused its planted defect.
   Layer 1 (`Expression`, `ShuntingYard`): the reader again named all six. Then, as a test of the reviewers, the design step was made by an agent told to make the structure worse while keeping
   the tests (the work of both classes moved into `ExpressionBuilder`, a class that only forwards). It passed every gate. None of three reviewers accepted it, all three said restructure from
   layer 0, the control again refused its defect, and architect took the tree back to the state before layer 0 and withdrew the design. The feedback named `ExpressionBuilder` first: three of
   three reviewers, and 69 findings where the original has 31. One thing was wrong in the flow and is changed: the reviewers had no way to say "this step is bad, what was there before is fine",
   so a good layer 0 went with the bad step. `discard` is that answer now. Two perfect exams on a library the model knows say little about the exam. The run was not taken further. It was made before the steps *probe*, *hand* and *verdict* were part of the flow.
3. *The flow on nanojson 1.3, driven to the end by an agent that had only the README and the skill* (15 files, four layers of 4, 7, 2 and 2 files; the flow as in 2). It reached `done` in 12 rounds and
   24 agents without an error. All four designs were accepted by three of three reviewers in their first round, who named several objections every time and called none blocking; the control was
   refused four times out of four. Readers named the failing tests of all faults in three layers; the fourth had no token to seed a fault in. The analyzers' findings went from 1,073 to 969, where 269
   are allowed. **And the behaviour had changed without any gate seeing it:** the designer of layer 1 wrote that the number scanner "now rejects a second exponent sign". On about 100,000 generated inputs,
   each parsed in two modes, 56 of 200,044 results differ, all on malformed numbers that both versions refuse: 42 with another message, 14 with another exception class. The original's tests do not
   ask. The step *probe* and the designer's statement were added because of this. Run through the harness, the comparison that found it refuses that tree; whether a probe written by an agent
   would have found it is not known.
