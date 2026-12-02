# Related work and the state of the art

*Survey for "Top-down re-architecting under frozen theorems", draft 1 (2026-12-02).
Companion to [`DESIGN.md`](DESIGN.md). Section numbers like §4.2 refer to that document.*

## 0. Summary

The design in `DESIGN.md` sits where four main lines of research meet. Two more supply
individual parts: assume-guarantee reasoning (§2.4 below) and search with backtracking
(§2.15 below).

1. **Stepwise refinement** (refinement calculus, Event-B, certified abstraction layers): build a
   system top-down, with a proof obligation per step.
2. **Relational verification** (regression verification, product programs, translation
   validation): prove that a new program behaves like an old one, instead of proving each
   against a full specification. The design borrows its techniques but not its statement
   form: old and new are each proved against the same frozen statement, not against each
   other.
3. **Java contracts** (JML, KeY): the vocabulary for heap effects, exceptions and frames.
4. **LLM agents that write code, specifications and proofs** (2023 to 2026): the part that
   makes it plausible to automate the loop at all.

Each line has mature results. What none of the work below does, as far as this survey found,
is all of the following at once. **The comparison is between published systems and a
design.** Nothing in `DESIGN.md` has been demonstrated beyond a worked paper example; each
item below is something the design is meant to do, not something it has done.

* re-architect an existing system **top-down, as a whole**, not migrate it function by
  function (designed for a whole system; not yet run on one);
* keep the **system-boundary statements frozen by digest** while internal contracts are
  invented, frozen and sometimes withdrawn;
* re-prove those statements **end to end on every hybrid program** (new structure above a
  frontier, old code behind adapters below it), not only compositionally;
* do this over **compiled Java bytecode** with a **production JVM (HotSpot) as the reference
  for observable behaviour** (this is a property of jvm2lean, which the design inherits);
* carry an **evidence grade per obligation** with a machine-enforced ratchet that forbids
  silent drops.

The nearest neighbours, and what each lacks relative to this project:

| closest work | what it shares | what it does not do |
|---|---|---|
| CertiKOS layers [Gu15, Gu18] | stacked interfaces, simulation proofs per layer | written by experts for a new system; no legacy code below a frontier; no frozen root digest |
| ENCRUST [Sim26] | a "live scaffold": the program compiles and passes tests at every step; wrappers keep old callers working | evidence is tests only; function-by-function translation, not re-architecture |
| R2C2 [Kim26] | AI agents write refinement proofs, the prover checks them; a "common abstraction" relates two data representations | proves one function translation at a time; C to Rust via LLVM IR, not Java |
| Partial Contracts Suffice [Cha26] | LLM-inferred contracts, enforced against the old version, used to prove a change preserves what callers see | regression check of one patch; C with a model checker; no hierarchy |
| Agentic verified optimization [Ye26b] | the old implementation is the specification; agent proves the new one equal, in Lean | Lean functions only (no I/O or foreign calls, no JVM-style heap objects); no change of architecture |
| Abstract execution [Ste19] | proves program transformations with the changed parts left abstract | rule-level proofs in KeY; no automated pipeline over a whole system |
| Vero [Ye26a] | repository-scale code-and-proof in Lean 4, with frozen specs and anti-cheating checks | specifications come from existing verified projects or are drafted and curated by the benchmark's authors; no legacy code; no refactoring |

So the novelty is not any single technique. It is the **combination**, and in particular three
things that this survey did not find elsewhere: (a) the hybrid program as a first-class,
end-to-end-verified state of a top-down re-architecture; (b) contracts that are invented and
frozen mid-run, with automatic withdrawal (§6.4) under an unchanged root; (c) a
machine-enforced grade ratchet that spans universal proofs, bounded exhaustive proofs and
differential testing against a production JVM. §3 below states these claims more carefully.

## 1. How this survey was done

* Every work cited here was looked up and its existence confirmed (publisher page, DBLP-style
  record, author page or arXiv) before it was cited. Links are in §5.
* For the recent arXiv preprints (2026), the claims summarised here were read from the paper
  itself, not from the abstract alone, and were then checked a second time by an independent
  reviewer, whose corrections are included. **They are preprints and have not been peer
  reviewed** unless marked otherwise. Treat their numbers as the authors' claims.
* Classic works are summarised from their well-known content. Where `DESIGN.md` §11 already
  covers a classic, this survey adds only what it changes in the design.
* The survey ties each finding to what jvm2lean supports today (at `d84481a`, per `DESIGN.md`
  §0.1 and §12; §12.3a has the current pin), because jvm2lean is still work in progress.

## 2. Themes

Each theme has three parts: what the work says, what the design already takes from it, and
what it suggests changing. The suggestions are collected in §4.

### 2.1 Stepwise refinement and correctness by construction

**The classics.** The refinement calculus [Back98] and Event-B [Abr10] build a system from an
abstract specification through a chain of refinements, each with its own proof obligations.
Event-B's split into invariant preservation, refinement (guard strengthening, simulation) and
*witness* obligations is the direct ancestor of §5.3 to §5.4. Abadi and Lamport [Aba91] showed
when a refinement mapping from a concrete to an abstract system exists, and that history and
prophecy variables are sometimes needed; Lynch and Vaandrager [Lyn95] give the matching forward
and backward simulation proof rules.

**For this design.** The design uses forward simulation only (§4.2). Abadi and Lamport's result
says when that is not enough: when the concrete side resolves a choice *later* than the abstract
side. In a deterministic, sequential JVM run with a fixed `env`, that does not arise for
outcomes. It can arise for **external effects** whose order the abstract contract leaves open
(§3.6, §9.3), and for concurrency (§9.6). Worth one sentence in §4.2.

**Recent.** "Refactoring-as-Propositions" [Pre26] turns refactorings of hybrid (cyber-physical)
systems into proved refinements in differential refinement logic, on top of KeYmaera X's small
kernel, and shows that a local change can be proved locally while the system-level property
transfers automatically. It is the closest recent formal statement of "a refactoring is a
refinement the kernel checks", though for a very different domain. Its notion of a *ghost
refinement* (adding a fresh auxiliary variable is safe only under freshness conditions,
including inside loops) is a useful warning for adapters that add state.

### 2.2 Data refinement and representation independence

**The classics.** Hoare's 1972 paper [Hoa72] introduced the abstraction function and the
representation invariant. Liskov and Wing [Lis94] defined behavioural subtyping: a subtype is
correct if every property provable from the supertype's specification holds for it. Banerjee
and Naumann [Ban05] proved, for a Java-like language, that if a class's internal
representation is **confined** (never leaked to clients), two implementations related by a
simulation are indistinguishable to every client. That is the theorem behind §4.

**For this design.** §4.1 defines abstract state through observer calls only. Banerjee and
Naumann's result says when that is sound: when the internal representation does not escape.
§4.3 lists the ways it can escape (identity, class, default `toString`). The design should name
confinement as the side condition of §4.1 and cite [Ban05] as the theorem that justifies it;
§9.4's leak channels are then exactly the confinement violations.

**Recent.** R2C2 [Kim26] relates C and Rust data through a *common abstraction*: a list, a
string, a record, a file state, with a representation predicate per language and library
specifications stated over the abstract value. This is the same move as §4.1, made in 2026 for
translation validation, and it worked on 486 of 519 benchmark translations. The programs are
small (13 lines on average, one public function each), so this is evidence that
abstraction-defined state works for agent-written proofs, not yet that it scales.

### 2.3 Layered verified systems

**The classics.** CertiKOS [Gu15] builds an OS kernel as a stack of *certified abstraction
layers*: each layer is an interface (an abstract machine), each implementation is proved
against the layer below by simulation, and layers compose. The concurrent version [Gu18] adds
per-layer environment contexts. seL4 [Kle09] proves an abstract specification, an executable
specification and C code related by refinement. IronFleet [Haw15] layers a distributed system
from a high-level spec down through a protocol layer to an implementation, with refinement at
each step.

**For this design.** §4.2 already cites CertiKOS for the hybrid. The difference worth stating
in the paper is direction and starting point: these systems were written top-down from new
code by verification experts, while this design starts from **existing** code and moves the
frontier down through it. The hybrid with adapters is a certified layer stack whose lowest
layer is unverified legacy code wrapped by adapters with their own grades. None of the three
has that.

### 2.4 Rely-guarantee, assume-guarantee and concurrency

**The classics.** Jones [Jon83] introduced rely and guarantee conditions: each thread's
contract states what interference it tolerates and what it promises others. Benveniste et al.
[Ben18] give the general theory of assume-guarantee contracts for system design, including
refinement and composition of contracts. Linearizability [Her90] is the standard correctness
condition for concurrent objects. The Java memory model [Man05] defines what a multi-threaded
Java program may observe. Iris [Jun18] is the modern framework for higher-order concurrent
separation logic, used for most recent concurrent refinement proofs.

**For this design.** §9.6 and gap G-9 need rely-guarantee over `JVM/Threads.lean`. Two
recent developments matter:

* **Iris in Lean** [IrisL26]: a 2026 preprint reports a port of Iris to Lean. If it matures, it is
  the natural foundation for G-9 rather than a home-grown rely-guarantee library. (It would be
  an untrusted Lean library, so it fits the trust rules.)
* For contracts of shared objects across the boundary, linearizability is the usual root
  statement. A root statement of the form "every concurrent history of boundary calls is
  linearizable with respect to the sequential root contract" keeps the sequential root
  theorems usable for concurrent clients.

### 2.5 Regression verification and relational program logics

**The classics.** Regression verification [God13] proves two versions of a program
equivalent, pairing their functions and using uninterpreted functions for already-proved pairs.
Relational Hoare logic [Ben04] and product programs [Bar11] reduce two-program properties to
one-program ones. SymDiff [Lah12] and REVE [Fel14] automate equivalence checking; Cartesian
Hoare logic [Sou16] handles k-safety. These are the basis of the `Q₀` versus `Q_k` comparison
in §5.6.

**Recent, and directly relevant.**

* **Partial Contracts Suffice** [Cha26] proves that a *one-sided, partial* contract is enough
  for a regression check: the contract need only over-approximate the **old** version
  (enforced against it by a verifier) and be precise only on what callers observe. It infers
  such contracts with an LLM from model-checker counterexamples and never trusts the LLM,
  because every contract is enforced before use. Two points map onto the design:
  * this is the formal justification for §7.3's "needed conjuncts" rule: a child contract
    should be **caller-sufficient**, and the paper's measurements (strengthening past
    caller-sufficiency barely changed tightness) suggest that is a good stopping point;
  * its depth-bounded closure (precise contracts near the change, "havoc everything"
    contracts at the boundary) is a lightweight version of the frontier.

### 2.6 Verifying refactorings and incremental migration

**Abstract execution** [Ste19] (KeY) proves refactoring rules correct by executing programs
with **abstract statements and expressions**, constrained only by their frames and contracts.
That is exactly "children left abstract" (§5.3), at the level of transformation rules rather
than a specific program. It is the most direct prior art for the composition certificate and
should be cited there.

**ENCRUST** [Sim26] translates C projects to safe Rust with a *Live Scaffold Invariant*: after
every step the whole crate compiles and passes the full test suite; each function is split
into an ABI-preserving wrapper (old callers keep working) and a new inner function; failures
roll back. That is the hybrid of §5.5 with test-level evidence instead of proofs. Its
limitations section states the gap this design closes: correctness holds only on the tested
paths.

**Mono2Micro** [Kal21] decomposes monolithic Java applications into microservices by clustering
classes using runtime traces of business use cases. It is a useful **heuristic for the
decomposer** (§5.2): it proposes partitions from observed behaviour, and the design then
demands contracts and proofs for each proposal.

### 2.7 Java semantics and Java contracts

**JML** [Lea06] and **KeY** [Ahr16] give the contract vocabulary used in §3: `requires`,
`ensures`, `signals`, `assignable`, model fields. **Dynamic frames** [Kas06] handle frames
over abstract locations, the problem behind §9.2. The KeY team's proof that OpenJDK's
`TimSort` was broken [Gou15] is the best-known case of formal methods finding a real bug in JDK
code through contracts, and it is a fair warning for §9.1: a root harvested from the
documentation may be refuted by the code.

Mechanised JVM semantics: **Jinja** [Kle06] (a Java-like language, a JVM and a verified
compiler in Isabelle), **JinjaThreads** [Loc12] (with threads and the Java memory model), and
**K-Java** [Bog15] (a complete executable semantics of Java). jvm2lean differs from all three in
that it converts **real class files**, uses the JDK's own bytecode, checks itself against
HotSpot, and reports unsupported features instead of approximating. **JBMC** [Cor18] is
bounded model checking for Java bytecode; it is a candidate external tool for G3-style bounded
checks of single methods, though the design's own G3 uses kernel-checked concrete runs.

### 2.8 Translation validation, and checking the model against reality

**Translation validation** [Pnu98] proves each output of an untrusted translator correct,
instead of the translator. R2C2 [Kim26] and VERT (cited there) are its 2024 to 2026 form for
LLM translators. The design applies the same idea one level up: each **re-architecture step**
is untrusted, and each resulting hybrid is validated.

**Differential testing of the model.** jvm2lean's harness compares the model with HotSpot.
Classfuzz [Che16] did coverage-directed differential testing **between JVM implementations**
and found many discrepancies, which shows that the JVM specification leaves room that real
JVMs fill differently. That supports the design's choice of HotSpot (one pinned JDK) as the
reference, and the open question in §13 about multiple JDKs.

**Verification-guided development at AWS (Cedar)** [Dis24] is the closest industrial
precedent for the whole jvm2lean approach: a Lean model of the Cedar language, proofs about the
model, and **differential random testing** of the production Rust implementation against the
Lean model. Cedar's experience (proofs on the model, millions of differential tests against
the real thing) is the same split as G4 on the model plus G2 against HotSpot.

**Bounded exhaustive testing** (Korat [Boy02]) generates all structurally valid inputs up to a
size bound from a Java predicate. It is the established technique behind G3 domains and the
aliasing generators of gap G-8: Korat-style generation from a `repOk` predicate would produce
all small client heaps with aliasing, rather than hand-picked cases.

### 2.9 External effects

**Interaction trees** [Xia20] represent effectful programs as trees of questions to the
environment and answers. `DESIGN.md` §3.6 already cites them. R2C2 [Kim26] builds on an
interaction-tree semantics of LLVM IR and models file operations as events in one case study
(its authors do not claim full I/O support). That is early evidence that the representation
works for refinement between two programs with effects, the situation of §5.6.

### 2.10 Architecture that leaks: full abstraction

The question in §9.4 (reflection, stack traces and serialization reveal internal classes) is,
in the programming-languages literature, a question of **full abstraction**: whether two
programs that no client of the *source* language can tell apart are also indistinguishable to
a more powerful observer. The survey by Patrignani, Ahmed and Clarke [Pat19] gives the
vocabulary and the standard proof techniques (back-translation, trace-based reasoning). Using
it would let §9.4 say precisely what "declaring a leak channel unobservable" means: it chooses
a weaker class of observers (contexts) for the equivalence.

### 2.11 Harvesting specifications, and judging whether they are strong enough

This is where recent work most changes the design.

**Harvesting.** Jdoctor [Bla18] translates Javadoc comments into executable procedure
specifications (pre-, post- and exceptional conditions) with pattern matching and lexical
similarity, and was evaluated on real Java libraries. It is the closest prior art to §5.1's
Javadoc step and a good baseline for it. Daikon [Ern07] infers likely invariants from
executions; its output is a source of *candidate* claims for the unpinned observations of
§5.1 step 4, not of frozen statements. nl2postcond [End24] measured how well LLMs turn
natural-language intent into postconditions and introduced checking them against buggy
mutants. The test-oracle survey [Bar15] frames the general problem.

**Judging strength.** Three 2026 results argue that "the verifier accepted it" says little:

* **Verified but Vacuous** [Vem26] separates three things a verification pipeline can report:
  (A) the verifier accepted, (B) the proof obligation actually binds to the specification,
  (C) the specification captures the intent. In one reproduced pipeline, 99.1% of samples were
  accepted but only 1.9% bound their proof to a specification predicate. Even with (B)
  enforced, 11 to 15% of verified samples failed hidden tests.
* **Isomorphism Is Not Enough** [Sos26] audited the CLEVER Lean benchmark with three agent
  stacks and found arguably wrong reference specifications in 80 of 161 entries, mostly Lean
  encoding mistakes (a conjunct where an implication was meant, operator precedence). It also
  shows that an equivalence of the form `(∀x. P f x) ↔ (∀x. Q f x)` holds vacuously for two
  unsatisfiable specifications, and recommends a **witness implementation certified against
  each specification**.
* **DafnyCert** [Sil26] produces checkable certificates of specification strength: *weak* =
  a second implementation that also verifies plus an input where the two differ; *strong* = a
  verified harness showing at most one output per input. On VeriEquivBench, whose labels were
  assigned by an LLM, 70.2% (252 of 359) of single-method specifications labelled "strong"
  were certified weak; on the human-labelled Dafny-Synthesis set, 19 of 218 were.

**For this design.** The design already has most of the defences, which is worth saying in the
paper: realizability witnesses (§5.4) are [Sos26]'s recommended fix; `post` must reject
`unsupported` and `stuck` (§3.1) is a surface-(B) check; spec-mutant coverage (§7.2, G-14) is a
weakness certificate in DafnyCert's sense, with HotSpot as the distinguisher. Two things are
missing:

* a **strength certificate** for root statements on deterministic entries: a proof that `post`
  admits at most one outcome, up to the boundary observers (§3.5), per input and environment
  (DafnyCert's harness, in Lean). It is a property of `post` alone; no program appears in
  it. Where it holds, the root fully pins the entry; where it fails, the human
  signs off on what is left open (§7.2's "observation completeness");
* reporting **surface (B) and (C)** next to the grade. The grade (G1 to G4) measures how well a
  statement is proved, not how much it says. `grades.lock` could carry a second column:
  `strength = certified-strong | certified-weak(witness) | unknown`.

**Intent.** Lahiri [Lah26] frames "intent formalization" as a grand challenge for coding
agents. The design's answer to it is deliberately conservative: intent is fixed by a human
signing `roots.lock` once, from cited evidence, and everything after that is mechanical.

### 2.12 LLM agents writing verified code, and their limits at scale

**Proof generation.** Baldur [Fir23] generates whole proofs and repairs them from error
messages (Isabelle). Lean Copilot [Son24] puts LLM suggestions inside Lean. AutoVerus [Yan24]
generates proofs for Rust code in Verus. Benchmarks moved from single functions (VERINA
[Ye25], DafnyBench [Lou24]) to repositories.

**Repository scale.** **Vero** [Ye26a] describes itself as the first benchmark for joint code-and-proof
synthesis across multi-module Lean 4 repositories (43 instances, 2,705 specifications).
Findings that matter here:

* the best agent fully solved 27 of 43 repositories while passing about 87% of individual
  specifications; the gap was **shared invariants and reusable lemma libraries**, not local
  proof skill;
* agents with freedom to change the implementation sometimes chose simpler, more provable code
  that met the same specifications;
* Vero's grader **re-renders all frozen content** from the pristine copy (only marked slots
  are taken from the agent), enforces an **axiom allowlist**, and rejected 368 specification
  outcomes at that gate, most of them for `native_decide`. That is independent evidence for jvm2lean's trust rules and for
  checking frozen statements by digest rather than trusting the agent's files.

**Using the old code as the specification.** *Agentic verified optimization* [Ye26b] asks an
agent for a faster function plus a Lean proof that it equals the old one; agents produced
proved rewrites for 156 of 189 reference functions and 92 on migrated real applications. The
authors port C, C++, Go and Rust programs into Lean and validate each port by differential
testing against the original, which is the same split as converter plus harness here. They
exclude I/O and opaque effects, and their equivalence is plain function equality, so heap
objects and representation change across a boundary are out of their scope.

**Certificates instead of trust.** **Whiel** [Com26] verifies imperative programs over
relational databases: Hoare triples whose states are database instances, with many tasks
encoding query equivalence. ("Relational" here means relational data, not the two-program
logics of §2.5.) Its answers are **Lean-checked certificates** of validity or invalidity; an
LLM only proposes invariant clauses or candidate counterexamples. Its architecture (untrusted
proposer, symbolic checker, LLM-free Lean certifier) is the same trust split the design uses,
and its baseline comparison (direct Lean proofs by the same LLM solved 23% of 86 tasks; the
harnessed loop solved 85%) argues for giving agents structured obligations rather than raw
Lean goals.

**Spec-first engineering.** Hickey [Hic26] argues that once agents write code and proofs, the
specification becomes the primary artifact humans write and review, and proposes CI gates (no axioms,
vacuity witness, mutation of the implementation must break the proof, litmus vectors). The
proposal is architectural (several parts are marked as not yet built), but its gate list is
close to `DESIGN.md` §6 to §8, which is useful for positioning.

**For this design.** Vero's main finding argues for building the **JDK lemma library** (G-15,
G-4) early and treating it as shared infrastructure the agents reuse, rather than letting each
leaf proof rediscover string facts.

### 2.13 Proof repair

QED at Large [Rin19] surveys proof engineering, including repair after change. PUMPKIN Pi
[Rin21] repairs proofs across **type equivalences**: when a data type changes to an
equivalent one, proofs are transported automatically. That is the proof-side analogue of a
representation change at a boundary (§4): if the old and new representations are related by
an equivalence on the observer level, proofs stated through observers should transport, and
proofs that read fields should not. Baldur [Fir23] adds learned repair. In the design, proof
repair runs on every hybrid (§6.2); these works suggest keeping proofs stated through
observers precisely so they survive.

### 2.14 Program verification in Lean

Aeneas [Ho22] translates safe Rust into pure functional code in Lean (and other provers);
a 2026 technical report describes scaling it to production cryptographic Rust (Microsoft's
SymCrypt), with agents writing proofs that the Lean kernel checks [Ho26]. Cedar [Dis24] keeps its
model and proofs in Lean. Iris in Lean [IrisL26] and Whiel [Com26] are 2026 additions. The
2026 Lean ecosystem also includes agentic provers built for real code [Easy26]. jvm2lean's
position is distinct: it does not translate source into idiomatic Lean functions; it converts
**bytecode into terms over a small JVM model** and proves facts about runs. That keeps the
trusted base to the model plus the kernel, at the price of harder proofs (lifting, §0.1).

### 2.15 Backtracking and search over decompositions

`DESIGN.md` §14 (what to do when a lower level reveals a problem with a higher one) and §15
(the process as a search) draw on older work that the sections above do not cover. It is
listed here so that every source the design names has a checked reference. `DESIGN.md` §11
says what is taken from each.

* **Top-down as the record, not the order of discovery.** Parnas and Clements [Par86] argue
  that a design is never derived top-down in practice, but should be documented as if it
  had been. Nuseibeh's Twin Peaks [Nus01] develops requirements and architecture together.
  Boehm's spiral model [Boe88] spends effort first on the riskiest unknowns.
* **Feasibility.** Morgan [Mor90] treats a specification that no program can meet (a
  "miracle") as something to detect before building on it, which is what the realizability
  witness does.
* **Climbing to the cause.** Dependency-directed backtracking [Sta77] returns to the
  decision that caused a failure, not the most recent one. GRASP [Mar99] made this standard
  in SAT solving, with non-chronological backjumping and learned clauses. CEGAR [Cla00]
  uses a failure at the concrete level to refine the abstraction above it.
* **Search over alternative decompositions.** AND/OR graph search goes back to Nilsson
  [Nil71] and to Martelli and Montanari [Mar73]. HTN planning [Ero94] refines abstract tasks
  into subtasks by alternative methods. HyperTree Proof Search [Lam22] runs a learned
  best-first search over goal and subgoal hypertrees. UCT [Koc06] is the standard rule for
  balancing promising choices against untried ones.

## 3. Novelty, stated carefully

These are claims to test against reviewers, not established facts. Each says "we did not find"
rather than "nobody has".

1. **Hybrid programs as verified states of a top-down re-architecture.** Incremental migration
   with a working program at every step exists (ENCRUST, test-based; the strangler pattern in
   practice), and layered verification exists (CertiKOS, seL4, IronFleet, from new code). We
   did not find a process that keeps legacy code below a moving frontier and re-proves fixed
   boundary theorems **end to end** on each intermediate program.
2. **Frozen roots, invented internal contracts.** Refinement methods fix the abstract model and
   refine it, and the nearest of them is Event-B with Rodin [Abr10], where a person
   introduces intermediate models and the tool tracks which proofs each change invalidates.
   Regression verification compares two given programs. Here the internal contracts are
   **proposed by an agent, proved realizable, frozen, and withdrawable** (§6.4), while a
   root changes only through a signed relaxation (§6.3). What we did not find is this
   lifecycle in its agent-driven, digest-checked form. The underlying idea, intermediate
   specifications under a fixed top one, is classical refinement.
3. **One grade scale across proof, bounded proof and differential testing against a
   production runtime, with a machine-enforced ratchet.** Cedar combines proofs and
   differential testing; Vero and Hickey gate on axioms and vacuity; assurance cases and
   safety standards grade evidence by hand. We did not find a per-obligation grade that
   mixes these kinds of evidence with a "never drops silently" rule checked in CI.
4. **Bytecode-level, JDK-included, HotSpot-referenced.** This is jvm2lean's property, not a
   contribution of the design, which inherits it. Prior agent-driven verification in Lean
   works on source translated to Lean functions. Here statements are about runs of the real
   class files and the JDK's own bytecode, and HotSpot arbitrates observable behaviour.

Claims that should **not** be made: that composition with abstract children is new (abstract
execution, CertiKOS), that observer-defined abstraction is new (JML model fields, data
refinement, R2C2's common abstractions), or that LLM-proposed, kernel-checked proofs are new
(Baldur onward).

## 4. Changes made to `DESIGN.md` as a result

All eleven have been applied to `DESIGN.md`, with one difference: for #11 the prior-work
table was kept, because it also records sources for §14 to §16 that this survey covers only
briefly (§2.15), and a pointer to this file was added above it. Ordered by how much they
change. None touches the JVM model or the converter.

| # | section | change | source |
|---|---|---|---|
| 1 | §4.1, §9.4 | Name **confinement** as the side condition under which observer-defined `Abs` is sound; present §9.4's leak channels as confinement (full-abstraction) failures | [Ban05], [Pat19] |
| 2 | §7.2, §8.3 | Add a **strength certificate** per deterministic root entry (at most one outcome, up to the boundary observers, per input and env; a property of `post` alone) and a `strength` column in `grades.lock` next to the grade | [Sil26], [Vem26] |
| 3 | §7.3 | Restate "needed conjuncts" as **caller-sufficient** child contracts, and note that a one-sided contract enforced against the old code is sound for the regression check | [Cha26] |
| 4 | §5.3 | Cite **abstract execution** as prior art for composition with abstract children | [Ste19] |
| 5 | §5.4 | Note that realizability witnesses also rule out the vacuous-equivalence failure seen in Lean benchmarks | [Sos26] |
| 6 | §12.3 | Move the **JDK lemma library** (G-15, G-4) earlier, as shared infrastructure for agents | [Ye26a] |
| 7 | §9.6, G-9 | Evaluate **Iris in Lean** as the base for rely-guarantee over `JVM/Threads.lean`; consider linearizability as the root form for concurrent clients | [IrisL26], [Jun18], [Her90] |
| 8 | §4.2 | One sentence on when forward simulation is not enough (effects whose order the abstract side leaves open) | [Aba91], [Lyn95] |
| 9 | §5.2 | Mention trace-based clustering as a decomposer heuristic | [Kal21] |
| 10 | §5.1, G-8 | Use Jdoctor as the baseline for Javadoc harvesting; use Korat-style generation for aliased client heaps | [Bla18], [Boy02] |
| 11 | §11 | Replace the prior-work table with a pointer to this file, keeping the one-line "what is taken" column | this file |

## 5. References

Peer-reviewed unless marked *preprint*. Links go to the publisher, an author or project page,
or arXiv.

**Refinement and data refinement**

* [Aba91] M. Abadi, L. Lamport. The existence of refinement mappings. *Theoretical Computer
  Science* 82(2), 1991. [link](https://www.microsoft.com/en-us/research/publication/the-existence-of-refinement-mappings/)
* [Abr10] J.-R. Abrial. *Modeling in Event-B: System and Software Engineering.* Cambridge
  University Press, 2010. [link](https://www.cambridge.org/core/books/modeling-in-eventb/35DE12E3B2E217067A8A3C316666B102)
* [Back98] R.-J. Back, J. von Wright. *Refinement Calculus: A Systematic Introduction.*
  Springer, 1998. [link](https://link.springer.com/book/10.1007/978-1-4612-1674-2)
* [Ban05] A. Banerjee, D. A. Naumann. Ownership confinement ensures representation independence
  for object-oriented programs. *JACM* 52(6), 2005. [arXiv](https://arxiv.org/abs/cs/0212003)
* [Hoa72] C. A. R. Hoare. Proof of correctness of data representations. *Acta Informatica* 1,
  1972. [link](https://www.cs.ox.ac.uk/publications/publication8221-abstract.html)
* [Lis94] B. Liskov, J. Wing. A behavioral notion of subtyping. *TOPLAS* 16(6), 1994.
  [pdf](https://www.cs.columbia.edu/~wing/publications/LiskovWing94.pdf)
* [Lyn95] N. Lynch, F. Vaandrager. Forward and backward simulations, Part I: untimed systems.
  *Information and Computation* 121(2), 1995. [link](https://groups.csail.mit.edu/tds/papers/Lynch/IC95.html)
* [Pre26] E. Prebet, A. Platzer. Refactoring-as-Propositions: proved refactoring of hybrid
  systems via proved refinements. 2026, *preprint*. [arXiv](https://arxiv.org/abs/2605.15001)

**Layered systems, contracts, concurrency**

* [Ben18] A. Benveniste et al. Contracts for system design. *Foundations and Trends in
  Electronic Design Automation* 12(2-3), 2018. [link](https://nowpublishers.com/article/Details/EDA-053)
* [Gu15] R. Gu et al. Deep specifications and certified abstraction layers. *POPL* 2015.
  [link](https://flint.cs.yale.edu/certikos/publications/dscal.html)
* [Gu18] R. Gu et al. Certified concurrent abstraction layers. *PLDI* 2018.
  [link](https://flint.cs.yale.edu/flint/publications/ccal.html)
* [Haw15] C. Hawblitzel et al. IronFleet: proving practical distributed systems correct. *SOSP*
  2015. [link](https://www.microsoft.com/en-us/research/publication/ironfleet-proving-practical-distributed-systems-correct/)
* [Her90] M. Herlihy, J. Wing. Linearizability: a correctness condition for concurrent objects.
  *TOPLAS* 12(3), 1990. [pdf](https://www.cs.columbia.edu/~wing/publications/HerlihyWing90.pdf)
* [Jon83] C. B. Jones. Tentative steps toward a development method for interfering programs.
  *TOPLAS* 5(4), 1983. [pdf](https://ilyasergey.net/CS6213/_static/05-owicki/rg.pdf)
* [Jun18] R. Jung et al. Iris from the ground up. *Journal of Functional Programming* 28, 2018.
  [link](https://cambridge.org/core/journals/journal-of-functional-programming/article/iris-from-the-ground-up-a-modular-foundation-for-higherorder-concurrent-separation-logic/26301B518CE2C52796BFA12B8BAB5B5F)
* [Kle09] G. Klein et al. seL4: formal verification of an OS kernel. *SOSP* 2009.
  [link](https://cgi.cse.unsw.edu.au/~kleing/papers/sosp09.html)
* [Man05] J. Manson, W. Pugh, S. Adve. The Java memory model. *POPL* 2005.
  [doi](https://www.doi.org/10.1145/1040305.1040336)
* [IrisL26] M. de Medeiros, S. Stepanenko, Z. Liu, O. Soeser, F. Leal, A. Tang, M. Vistrup,
  R. Jung, M. Carneiro, J. Tassarotti, M. Sammler, L. Birkedal. Iris in Lean. 2026,
  *preprint*. [arXiv](https://arxiv.org/abs/2609.24252)

**Regression verification, relational logics, translation validation**

* [Bar11] G. Barthe, J. M. Crespo, C. Kunz. Relational verification using product programs.
  *FM* 2011. [doi](https://www.doi.org/10.1007/978-3-642-21437-0_17)
* [Ben04] N. Benton. Simple relational correctness proofs for static analyses and program
  transformations. *POPL* 2004. [link](https://www.microsoft.com/en-us/research/publication/simple-relational-correctness-proofs-for-static-analyses-and-program-transformations/)
* [Cha26] Y. Charalambous, R. Menezes, Y. Sun, L. C. Cordeiro. Partial contracts suffice:
  sound, LLM-inferred regression verification. 2026, *preprint*. [arXiv](https://arxiv.org/abs/2607.10291)
* [Com26] J. Comer et al. Whiel: a neurosymbolic platform for certified relational program
  verification. 2026, *preprint*. [arXiv](https://arxiv.org/abs/2611.05612)
* [Fel14] D. Felsing et al. Automating regression verification. *ASE* 2014.
  [pdf](https://formal.iti.kit.edu/improve/pubs/ase2014.pdf)
* [God13] B. Godlin, O. Strichman. Regression verification: proving the equivalence of similar
  programs. *Software Testing, Verification and Reliability* 23(3), 2013 (first presented in
  2009). [doi](https://doi.org/10.1002/stvr.1472)
* [Kim26] E. Kim, S. Ryu, J. Hong. C-to-Rust translation validation at the LLVM IR level via
  AI-assisted refinement proof (R2C2). 2026, *preprint*. [arXiv](https://arxiv.org/abs/2611.18036)
* [Lah12] S. Lahiri et al. SymDiff: a language-agnostic semantic diff tool for imperative
  programs. *CAV* 2012. [link](https://www.microsoft.com/en-us/research/publication/symdiff-a-language-agnostic-semantic-diff-tool-for-imperative-programs/)
* [Pnu98] A. Pnueli, M. Siegel, E. Singerman. Translation validation. *TACAS* 1998.
  [doi](https://doi.org/10.1007/BFb0054170)
* [Sou16] M. Sousa, I. Dillig. Cartesian Hoare logic for verifying k-safety properties. *PLDI*
  2016. [pdf](https://www.cs.utexas.edu/~isil/pldi16-chl.pdf)

**Refactoring, migration, decomposition**

* [Kal21] A. Kalia et al. Mono2Micro: a practical and effective tool for decomposing monolithic
  Java applications to microservices. *ESEC/FSE* 2021. [arXiv](https://arxiv.org/abs/2107.09698)
* [Sim26] H. Sim et al. ENCRUST: encapsulated substitution and agentic refinement on a live
  scaffold for safe C-to-Rust translation. 2026, *preprint*. [arXiv](https://arxiv.org/abs/2604.04527)
* [Ste19] D. Steinhöfel, R. Hähnle. Abstract execution. *FM* 2019.
  [doi](https://link.springer.com/10.1007/978-3-030-30942-8_20)

**Java semantics and contracts**

* [Ahr16] W. Ahrendt et al. (eds.). *Deductive Software Verification: The KeY Book.* LNCS
  10001, Springer, 2016. [link](https://www.springer.com/gp/book/9783319498119)
* [Bog15] D. Bogdanas, G. Roşu. K-Java: a complete semantics of Java. *POPL* 2015.
  [link](https://fsl.cs.illinois.edu/publications/bogdanas-rosu-2015-popl.html)
* [Cor18] L. Cordeiro et al. JBMC: a bounded model checking tool for verifying Java bytecode.
  *CAV* 2018. [doi](https://link.springer.com/chapter/10.1007/978-3-319-96145-3_10)
* [Gou15] S. de Gouw et al. OpenJDK's java.utils.Collection.sort() is broken: the good, the bad
  and the worst case. *CAV* 2015. [doi](https://rd.springer.com/chapter/10.1007/978-3-319-21690-4_16)
* [Kas06] I. Kassios. Dynamic frames: support for framing, dependencies and sharing without
  restrictions. *FM* 2006. [doi](https://www.doi.org/10.1007/11813040_19)
* [Kle06] G. Klein, T. Nipkow. A machine-checked model for a Java-like language, virtual
  machine and compiler. *TOPLAS* 28(4), 2006. [link](https://isabelle.in.tum.de/~nipkow/pubs/Jinja)
* [Lea06] G. Leavens, A. Baker, C. Ruby. Preliminary design of JML. *ACM SIGSOFT SEN* 31(3),
  2006. [pdf](https://www.cs.ucf.edu/~leavens/JML/prelimdesign.pdf)
* [Loc12] A. Lochbihler. *A Machine-Checked, Type-Safe Model of Java Concurrency* (JinjaThreads),
  2012; journal version *TOPLAS* 2014. [AFP](https://isa-afp.org/entries/JinjaThreads.html)

**Testing the model, effects, leaks**

* [Boy02] C. Boyapati, S. Khurshid, D. Marinov. Korat: automated testing based on Java
  predicates. *ISSTA* 2002. [pdf](https://web.cs.ucla.edu/~harryxu/research/papers/korat.pdf)
* [Che16] Y. Chen et al. Coverage-directed differential testing of JVM implementations. *PLDI*
  2016. [pdf](https://www.cs.ucdavis.edu/~su/publications/pldi16.pdf)
* [Dis24] C. Disselkoen et al. How we built Cedar: a verification-guided approach. *FSE
  Companion* 2024. [arXiv](https://arxiv.org/abs/2407.01688)
* [Pat19] M. Patrignani, A. Ahmed, D. Clarke. Formal approaches to secure compilation: a survey
  of fully abstract compilation and related work. *ACM Computing Surveys* 51(6), 2019.
  [pdf](https://people.mpi-sws.org/~marcopat/marcopat/Publications_files/main-full.pdf)
* [Xia20] L. Xia et al. Interaction trees: representing recursive and impure programs in Coq.
  *POPL* 2020. [arXiv](https://arxiv.org/abs/1906.00046)

**Specifications: harvesting and strength**

* [Bar15] E. Barr et al. The oracle problem in software testing: a survey. *IEEE TSE* 41(5),
  2015. [dblp](https://dblp.org/rec/journals/tse/BarrHMSY15.html)
* [Bla18] A. Blasi et al. Translating code comments to procedure specifications (Jdoctor).
  *ISSTA* 2018. [link](https://homes.cs.washington.edu/~mernst/pubs/comments-specs-issta2018-abstract.html)
* [End24] M. Endres et al. Can large language models transform natural language intent into
  formal method postconditions? *FSE* 2024. [arXiv](https://arxiv.org/abs/2310.01831)
* [Ern07] M. Ernst et al. The Daikon system for dynamic detection of likely invariants.
  *Science of Computer Programming* 69, 2007. [link](https://homes.cs.washington.edu/~mernst/pubs/daikon-tool-scp2007-abstract.html)
* [Lah26] S. Lahiri. Intent formalization: a grand challenge for reliable coding in the age of
  AI agents. 2026, *preprint*. [arXiv](https://arxiv.org/abs/2603.17150)
* [Sil26] Á. Silva, I. Amaral, R. Martins, A. Mendes. DafnyCert: certifying specification
  strength in Dafny. 2026, *preprint*. [arXiv](https://arxiv.org/abs/2611.15548)
* [Sos26] A. Sosso, A. Arora, B. Spitters. Isomorphism is not enough: an agentic audit of
  verified code generation in Lean. 2026, *preprint*. [arXiv](https://arxiv.org/abs/2605.23772)
* [Vem26] A. Vempaty et al. Verified but vacuous: three failure surfaces of LLM-driven
  verified code generation. 2026, *preprint*. [arXiv](https://arxiv.org/abs/2611.05590)

**LLM-assisted proof and verified code generation**

* [Easy26] D. Ganguly, D. Raghunathan, D. Jovanović, V. Singh, S. Kong, A. Tomb, A. Goel,
  F. Erata, S. Bayless. Scaling Lean theorem proving for real-world code verification
  (EasyProver). 2026, *preprint*. [arXiv](https://arxiv.org/abs/2610.38174)
* [Fir23] E. First, M. Rabe, T. Ringer, Y. Brun. Baldur: whole-proof generation and repair with
  large language models. *ESEC/FSE* 2023. [arXiv](https://arxiv.org/abs/2303.04910)
* [Hic26] J. Hickey. Modern software engineering with verification agents: a spec-first
  architecture for autonomous synthesis, verification IRs, and organizational scale. 2026,
  *preprint*. [arXiv](https://arxiv.org/abs/2611.02285)
* [Lou24] C. Loughridge et al. DafnyBench: a benchmark for formal software verification. 2024,
  *preprint*.
  [arXiv](https://arxiv.org/abs/2406.08467)
* [Son24] P. Song, K. Yang, A. Anandkumar. Lean Copilot: large language models as copilots for
  theorem proving in Lean. 2024, *preprint*. [arXiv](https://arxiv.org/abs/2404.12534)
* [Yan24] C. Yang et al. AutoVerus: automated proof generation for Rust code. *OOPSLA* 2025.
  [arXiv](https://arxiv.org/abs/2409.13082)
* [Ye25] Z. Ye et al. VERINA: benchmarking verifiable code generation. *ICLR* 2026.
  [arXiv](https://arxiv.org/abs/2505.23135)
* [Ye26a] Z. Ye et al. Vero: can AI agents build formally verified software repositories?
  2026, *preprint*. [arXiv](https://arxiv.org/abs/2608.13522)
* [Ye26b] Z. Ye, U. Ghai, Z. Qin, D. Song, S. Kong. Agentic verified optimization of real-world
  software. 2026, *preprint*. [arXiv](https://arxiv.org/abs/2610.30188)

**Proof engineering and repair**

* [Rin19] T. Ringer et al. QED at large: a survey of engineering of formally verified software.
  *Foundations and Trends in Programming Languages* 5(2-3), 2019. [arXiv](https://arxiv.org/abs/2003.06458)
* [Rin21] T. Ringer et al. Proof repair across type equivalences (PUMPKIN Pi). *PLDI* 2021.
  [arXiv](https://arxiv.org/abs/2010.00774)

**Backtracking and search**

* [Boe88] B. W. Boehm. A spiral model of software development and enhancement. *IEEE
  Computer* 21(5), 1988. [doi](https://doi.org/10.1109/2.59)
* [Cla00] E. Clarke, O. Grumberg, S. Jha, Y. Lu, H. Veith. Counterexample-guided abstraction
  refinement. *CAV* 2000. [doi](https://doi.org/10.1007/10722167_15)
* [Ero94] K. Erol, J. Hendler, D. S. Nau. HTN planning: complexity and expressivity. *AAAI*
  1994. [pdf](https://cdn.aaai.org/AAAI/1994/AAAI94-173.pdf)
* [Koc06] L. Kocsis, C. Szepesvári. Bandit based Monte-Carlo planning. *ECML* 2006.
  [doi](https://doi.org/10.1007/11871842_29)
* [Lam22] G. Lample, T. Lacroix, M.-A. Lachaux, A. Rodriguez, A. Hayat, T. Lavril, G. Ebner,
  X. Martinet. HyperTree proof search for neural theorem proving. *NeurIPS* 2022.
  [arXiv](https://arxiv.org/abs/2205.11491)
* [Mar73] A. Martelli, U. Montanari. Additive AND/OR graphs. *IJCAI* 1973.
  [link](https://ijcai.org/proceedings/1973/1)
* [Mar99] J. P. Marques-Silva, K. A. Sakallah. GRASP: a search algorithm for propositional
  satisfiability. *IEEE Transactions on Computers* 48(5), 1999.
  [dblp](https://dblp1.uni-trier.de/rec/journals/tc/Marques-SilvaS99.html)
* [Mor90] C. Morgan. *Programming from Specifications.* Prentice Hall, 1990. (Book.)
  [link](https://www.cs.ox.ac.uk/publications/books/PfS/)
* [Nil71] N. J. Nilsson. *Problem-Solving Methods in Artificial Intelligence.* McGraw-Hill,
  1971. (Book; no link.)
* [Nus01] B. Nuseibeh. Weaving together requirements and architectures. *IEEE Computer*
  34(3), 2001. [doi](https://doi.org/10.1109/2.910904)
* [Par86] D. L. Parnas, P. C. Clements. A rational design process: how and why to fake it.
  *IEEE Transactions on Software Engineering* SE-12(2), 1986.
  [doi](https://doi.org/10.1109/TSE.1986.6312940)
* [Sta77] R. M. Stallman, G. J. Sussman. Forward reasoning and dependency-directed
  backtracking in a system for computer-aided circuit analysis. *Artificial Intelligence*
  9(2), 1977. [MIT memo](https://dspace.mit.edu/handle/1721.1/6255)

**Lean program verification**

* [Ho22] S. Ho, J. Protzenko. Aeneas: Rust verification by functional translation. *ICFP* 2022.
  [arXiv](https://arxiv.org/abs/2206.07185)
* [Ho26] S. Ho, C. Fournet, J. Protzenko, M. Naehrig, J. Clune, P. Longa, G. Boisseau,
  F. Leal Sánchez, A. Fromherz, A. Delignat-Lavaud. Scaling verification of cryptographic
  software with Aeneas, Rust, and Lean. 2026, *preprint* (draft technical report).
  [arXiv](https://arxiv.org/abs/2609.15648)
