# Re-architecting toward an enterprise API strategy

A companion to `DESIGN.md` (the top-down process under frozen theorems) and
`RELATED_WORK.md` (the survey). Section numbers like §3.6 refer to `DESIGN.md`. Reference
keys like [Ben18] that are not listed at the end of this file are in `RELATED_WORK.md` §5.

---

## 0. The question, and the short answer

**The question.** An enterprise is organised in domain verticals (customer, pricing, tax,
payments, inventory, ...). Each vertical already has an API owned by another team. The legacy
monolith predates those APIs and does not use them: it carries its own copy of the logic,
and often its own copy of the data. The re-architecture should move the monolith toward
those APIs. How does the frozen-contract process of `DESIGN.md` handle that, and on what
scientific footing?

**How this note reads the question.** "Enterprise API" means a networked service (REST over
HTTP, or similar) that another team owns, runs and changes on its own schedule. "Use the
API" means replacing a part of the monolith's own logic or data with calls to that service.
If you meant something narrower, for example only read-only reference-data APIs, most of §5
(data ownership) does not apply and the rest gets simpler.

**The short answer.**

1. The process still works, but a theorem about a system that calls someone else's API can
   only ever be **conditional**: "if the tax API behaves as its contract says, the root
   theorem holds". This is assume-guarantee reasoning [Ben18, Aba95]. The design needs a
   new kind of node in the decomposition tree, a **foreign node**, whose contract is assumed
   and evidenced, never proved by us (§3).
2. Replacing a monolith node by an API call is one ordinary top-down step: the node's frozen
   contract does not change; the API's contract plus an adapter must be shown to **refine**
   it. That check is specification matching [ZW97] and is machine-checkable in Lean (§4).
3. Three things change observable behaviour and therefore need a human signature, because
   the frozen roots would otherwise forbid them: (a) adding the API assumption itself,
   (b) new failure outcomes (the API can be down), and (c) any change of **who owns the
   data** (§5). Everything else can run without a human, as in `DESIGN.md`.
4. The evidence that an API meets its contract is graded and ratcheted like everything
   else, with its own scale (contract tests, stateful fuzzing, differential checks against a
   sandbox, or a proof supplied by the owning team) (§6).
5. Libraries and the JDK are bytecode and stay inside the proofs; native code, processes,
   system packages and database servers are foreign nodes, like APIs (§8). When the
   endpoint a function needs does not exist yet, the frozen contract becomes the
   specification handed to the domain team (§9).
6. When the system is spread over several repositories and services, only the outer edge of
   the whole system is frozen. The contracts between our own services stay internal, so
   functionality can be moved between services as an ordinary re-decomposition (§10).
7. jvm2lean already runs the JDK's HTTP client and TLS on the model, and models every remote
   peer as part of the environment. That is exactly the right shape for this design. What is
   missing is listed as new gaps G-17 to G-26 (§11).

---

## 1. A running example

The example is made up, to keep the ideas concrete. It is not the `DESIGN.md` §10 example
(commons-lang3 has no enterprise APIs).

A monolith `OrderSystem` has a boundary entry `placeOrder(customerId, lines)`. Inside, it

* looks up the customer in its own `CUSTOMER` table (name, address, tax status),
* computes tax with its own `TaxCalculator` (a few hundred lines of rate tables),
* writes the order and an audit line.

The enterprise has, unused by the monolith:

* a **Tax API** (`POST /tax/quote`): pure computation, owned by the finance vertical;
* a **Customer API** (`GET/PUT /customers/{id}`): the enterprise system of record for
  customers, owned by the customer vertical, written to by many other systems.

The frozen root `R_place` says, among other things, that the order's total equals the sum of
the lines plus tax computed by a stated rule, and that the audit line is written after the
order. The two APIs pose two very different problems: the Tax API is a **functional
substitution** (same function, computed elsewhere); the Customer API is an **ownership
transfer** (someone else's data, which other writers change).

---

## 2. Why `DESIGN.md` does not cover this yet

Four facts about the current design, each of which an enterprise API breaks.

**2.1 Every statement is for all environments (§3.7).** In jvm2lean, a socket to anything
other than the program's own loopback listener is answered by the environment: whether the
connection is made is an `Env.answer`, and the bytes that come back are an `Env.text`
(see `JVM/Native.lean`, the "Sockets" block). The JDK's own `HttpURLConnection` and
`java.net.http.HttpClient`, and TLS 1.2 and 1.3, run on the model. So a hybrid that calls the
Tax API *can* be run and reasoned about. But a statement quantified over all environments
then quantifies over every possible reply from the Tax API, including wrong ones. The old
monolith computed tax internally, so `R_place` was provable; the hybrid cannot satisfy it
for an adversarial environment. Something must be assumed.

**2.2 External effects are part of the frozen statement (§3.6, §9.3).** A socket send is an
observable question. The hybrid asks questions the monolith never asked. If the boundary
declares all socket traffic observable, the hybrid violates every root's effect tree.

**2.3 Pre-states come from the most general client (§3.3).** That assumes the boundary is
the *only* way to change the system's state. Once the customer data lives in the Customer
API, other systems change it between our calls. The monolith's world had one writer; the new
world has many.

**2.4 Outcomes are total (§3.1).** Root contracts are total correctness statements. A call
over the network can fail or time out. The monolith had no such outcome.

None of these is a flaw in `DESIGN.md`. They are exactly the places where "behaviour
preserving" stops being the whole goal, and the enterprise strategy deliberately changes
behaviour. The design's job is to make those changes explicit, small and signed.

---

## 3. Foreign nodes and conditional roots

### 3.1 A foreign node

A **foreign node** is a node in the decomposition tree (`tree.lock`) whose contract we state
in the same form as any other node (§3.1, with abstract state as in §4.1), but whose
implementation is another team's service. We never prove it. We assume it, and we grade
the evidence for the assumption (§6).

```lean
/-- Sketch. The API's behaviour as its owners describe it, stated as an abstract machine. -/
structure ForeignContract where
  iface    : InterfaceSig        -- our gateway interface, e.g. `TaxGateway`, by name (§3.2)
  σ        : Type                -- the API's abstract state, e.g. a map id ↦ customer record
  init     : σ → Prop
  step     : OpName → List Value → σ → Set (Outcome × σ)  -- what one call may do
  rely     : σ → σ → Prop        -- what other clients may do between our calls (§5.2)
  failures : Set Outcome         -- the declared failure outcomes (§3.5)
  provider : ProviderPin         -- owning team, API version, digest of its published spec
```

This is the standard assume-guarantee contract of Benveniste et al. [Ben18]: an assumption
about the environment (the API, and the other clients behind `rely`) and a guarantee about
the component. Stating it as an abstract machine with a `rely` relation is Jones's
rely-guarantee [Jon83] applied to a remote party. Stating its interaction with us as a
protocol of requests and responses is the view of interface automata [dAH01] and of
interaction trees [Xia20], which `DESIGN.md` §3.6 already uses for effects.

For the Tax API, `σ` is `Unit`, `rely` is equality, and `step quote` is a function: the tax
for given lines and jurisdiction. For the Customer API, `σ` is a finite map from ids to
records, and `rely` allows any change by other writers that keeps the record well formed
(§5).

### 3.2 Conditional root theorems

A root that depends on a foreign node is stated with the assumption as a hypothesis:

```lean
-- Before: R_place holds for every environment.
theorem R_place_holds : ∀ env, RootBody R_place Q env
-- After: R_place holds for every environment in which the Tax API keeps its contract.
theorem R_place_holds' : ∀ env, Behaves F_tax Q env → RootBody R_place' Q env
```

Two consequences, both mechanical.

* **It is a relaxation in the sense of §6.3.** `∀ env, P env` implies
  `∀ env, A env → P env`, so the required proof that the old statement implies the new one
  is one line. The relaxation file must still be signed by a human, because the system now
  trusts another team. Each API is signed for once, not once per root.
* **Grades become "G4 modulo A".** §8.2 requires root theorems at G4. A conditional root can
  reach G4 for its *proof*, and separately carries the list of assumptions it depends on,
  each with its own evidence grade (§6). A new file, `assumptions.lock`, records every
  foreign contract's digest, its provider pin, and its evidence. CI rejects a root that uses
  an assumption not in that file. This is the same honesty seL4-style projects practise when
  they list their hardware and compiler assumptions; here the assumptions are about
  services.

### 3.3 Where the assumption sits: thick or thin

The Tax API is reached through our own gateway code: build JSON, send it over HTTPS with
`HttpClient`, parse the reply. Where exactly does the assumption begin?

* **Thick assumption (usable now).** The assumption is stated on our gateway interface
  (`TaxGateway.quote`): "every call returns a quote per `F_tax`, or a declared failure". The
  gateway code, the JDK's HTTP and TLS code, the network and the service are all inside the
  assumption. The root proof uses the gateway's contract abstractly, exactly as §5.3 uses a
  child's contract. The gateway code itself is tested (§6), not proved.
* **Thin assumption (later).** The assumption is stated on the HTTP exchange: "a request with
  this body gets a response whose body satisfies ...". Our gateway code is then a normal node
  with a normal proof obligation: it must turn the HTTP-level assumption into the
  interface-level contract. This needs the traced interpreter (G-6), because the proof has
  to talk about the order and content of socket questions, and it needs lemmas about the
  JDK's HTTP client (new gap G-21). With TLS, the bytes on the socket are ciphertext, so the
  natural level is the plaintext HTTP message inside the JDK's `SSLEngine`, not the socket.

The recommendation is thick now, thin later. The thick form keeps the trusted part larger
but is honest about it, and the ratchet (§8.3) records the step when an assumption is
thinned, because the gateway node then gains a proof.

### 3.4 Declaring the API channel internal

To fix §2.2, the boundary declaration `B` gains a list of **sanctioned channels**: endpoints
(host, port, path prefix, API version) whose traffic is an internal implementation choice,
not an observable effect. A root's effect tree then constrains the program's dialogue with
sanctioned traffic hidden, which is the hiding operator of process algebra and the internal
actions of interface automata [dAH01].

Adding a channel changes `B`'s digest, so it is signed once, together with the assumption of
§3.2. After that, refactorings may add, remove or reorder calls on that channel freely,
subject only to the foreign contract. Calls on channels that are *not* sanctioned stay
observable, so the frozen roots still catch a gateway that quietly calls something else.

### 3.5 Failure outcomes

`R_place` promised that `placeOrder` returns an order. The hybrid can fail when the Tax API
is unreachable. There are three honest choices, and the choice is the human's:

1. **Admit the failure.** The root gains a branch: "or it throws `DependencyUnavailable`
   and has no other effect". This is a relaxation (old implies new). It is the usual choice.
2. **Assume availability.** Put availability into the foreign contract (`failures = ∅`).
   The root keeps its shape, but now depends on an assumption that is false in practice.
   Allowed, but the assumption's grade can never exceed what monitoring shows.
3. **Keep a fallback.** Keep the monolith's `TaxCalculator` as the fallback path. The root is
   then provable without the availability assumption, *if* the fallback agrees with the API
   (which is exactly what §4 checks). This is the classic strangler-fig configuration
   [Fow04], and it is the one that keeps the most proofs.

---

## 4. The substitution step

### 4.1 One top-down step, with an API on the other side

Suppose decomposition (§5.2) has produced a node `N = TaxService` with frozen contract `K_N`.
The enterprise strategy says: serve `N` with the Tax API. The step is:

1. **Write an adapter** `G` that implements `N`'s interface by calling the gateway (§3.3).
2. **Prove that `G` meets `K_N`, with the foreign contract `F_tax` abstract.** This is a
   composition proof of exactly the kind in §5.3, with `F_tax` in the role of a child.
3. **Swap.** `N`'s subtree is replaced by `G` plus the foreign node. `K_N` is unchanged, so
   no root changes, apart from the one-time assumption of §3.2.

Step 2 is **specification matching** in the sense of Zaremski and Wing [ZW97]. Their
"plug-in match" between a required specification `(pre_N, post_N)` and an offered one
`(pre_A, post_A)` is `pre_N ⇒ pre_A` and `post_A ⇒ post_N`; their "guarded plug-in match"
weakens the second part to `pre_A ∧ post_A ⇒ post_N`. The check used here is the slightly
weaker refinement condition [Back98]: `pre_N ⇒ pre_A` (we only call it where it is defined)
and `pre_N ∧ post_A ⇒ post_N` (what it promises is enough for us). That is the composition
obligation of `DESIGN.md` §5.3. What is new here is only
that the offered specification is someone else's, and that representation changes in
between (§4.3).

### 4.2 Three outcomes of the match

* **Exact.** The match goes through. The monolith's subtree for `N` is retired.
* **Residual.** It goes through only on part of `pre_N`, for example the API does not handle
  a legacy jurisdiction code. The adapter keeps a local path for the rest
  (`if legacyCode then local else api`), and the match is proved per branch. The residual
  is listed in `assumptions.lock` as a known divergence; the enterprise team may later
  close it.
* **Mismatch.** The API computes something different on inputs the frozen contract pins,
  for example a different rounding rule. Then either the API is not used for `N`, or a human
  decides that the enterprise rule wins, which is a relaxation of `K_N`'s ancestors with a
  written reason. This is the case that matters most in practice: **behaviour preservation
  and the enterprise strategy are in tension, and the frozen roots make the tension
  visible**, input by input, instead of letting it hide inside a migration.

When the API's specification is too thin to decide the match (a schema but no semantics),
the match is decided on evidence instead of proof, and graded (§6). The differential
harness (G-7) already does most of this: run the node's harvested inputs through both the
monolith's code and the API sandbox, and compare through `K_N`'s observers.

### 4.3 The adapter is an anti-corruption layer, and its laws can be proved

The monolith's representation of a customer (one `name` string, a two-letter tax status)
differs from the enterprise canonical model (given and family name, an ISO-coded tax
category). Domain-driven design calls the translating component an **anticorruption layer**
[Eva03]; integration practice calls the shared model a **canonical data model** [HW03]. In
this design the adapter is exactly the coupling of §4.2: a relation between the node's
abstract state and the foreign contract's abstract state.

Two properties make it trustworthy, and both have precise names.

* **Reads and writes round-trip.** If the adapter writes a monolith customer to the API and
  reads it back, the monolith must see what it wrote, and writing back an unchanged record
  must not change fields the monolith does not know about. These are the
  **PutGet** and **GetPut** laws of lenses [Fos07]. A root that says "after `updateAddress`,
  `getCustomer` returns the new address" survives the move to the Customer API only if
  PutGet holds for the adapter. When the mapping loses information (two enterprise
  categories collapse to one monolith code), a law fails, and the failure is reported as a
  precise input, not as a vague risk.
* **The mapping has a defined meaning on the data.** When whole data sets move (a one-off
  migration of the `CUSTOMER` table into the API), the mapping is a schema mapping, and
  data-exchange theory [Fag05] says which target instances are correct answers.

The adapter's mapping code is plain Java over strings and records. That is the kind of code
jvm2lean lifts and proves today, so the lens laws are realistic G4 obligations, unlike the
network part.

### 4.4 Finding the candidates: decomposition steered by verticals

`DESIGN.md` §5.2 lets the decomposer propose any split. With an API strategy, the split
should line up with the verticals, so that each vertical's logic ends up behind one
interface that can then be matched against that vertical's API. Inputs to the decomposer:

* the enterprise **capability map**: verticals, their bounded contexts, their APIs and
  published specifications (DDD's bounded contexts [Eva03]; Context Mapper gives a formal
  language for them and generates service contracts from them [KZ20]);
* the monolith's structure and runtime traces, as in Mono2Micro [Kal21] and the
  identification approaches surveyed by Fritzsch et al. [Fri19] and Abdellatif et al.
  [Abd21];
* the **harvested contracts** of candidate nodes, which allow a *semantic* comparison with
  the APIs: run the node's harvested tests against the API sandbox and see which fail. This
  is a stronger signal than the structural and lexical similarity that most identification
  tools use, and it is close in spirit to mining API mappings from paired implementations
  [Zho10].

The decomposer may propose a split; it is still checked like any other (§5.3), and a split
that turns out to be wrong is withdrawn (§6.4). Industrial LLM work points the same way:
LegacyTranslate, from a European financial institution migrating about 2.5 million lines of
PL/SQL to Java onto shared internal APIs, reports on 68 sampled snippets that a plain LLM
produced no code that compiled in the target framework. Retrieved in-house examples raised
that to 45.6% compiling and 30.9% passing the tests, and an API-grounding and a refinement
agent raised it to 52.9% and 33.8% [Mot26]. A frozen contract tree adds what that
pipeline lacks: an acceptance criterion stronger than "compiles and passes the tests we
had" [Zha26].

---

## 5. Data ownership

### 5.1 Three positions

For each kind of data the monolith keeps, the strategy has to say who owns it.

| position | what it means | effect on the frozen roots |
|---|---|---|
| **Kept** | the monolith keeps its own data; the API is not used for it | none |
| **Delegated** | the API is the system of record; the monolith keeps no copy | the monolith now shares state with other writers (§5.2) |
| **Mirrored** | both keep a copy, synchronised by events or batch | the copies can disagree for a while (§5.3) |

Which position each kind of data takes is a business decision. It is recorded as a signed
**ownership decision** next to the relaxation files of §6.3, with the roots it touches
listed, because most of the time it is not behaviour preserving.

### 5.2 Other writers: from "most general client" to rely conditions

`DESIGN.md` §3.3 builds pre-states from the most general client: everything reachable by
calls through the boundary. For delegated data, the state can also change by other systems'
writes. The foreign contract's `rely` relation (§3.1) states what those writes may do, and
the root proofs must hold under any interleaving of our calls with `rely` steps. This is
Jones's rely-guarantee [Jon83], which `DESIGN.md` §9.6 already plans to use for threads
(G-9); here the interference comes from outside the process instead of from another thread.

Some roots survive this, and some cannot. "`getCustomer` returns what the last
`updateCustomer` wrote" is true in the monolith and false once anyone else can write.
That root must be relaxed to "returns what the last write *by anyone* wrote", or the data
must stay **kept**. The design's contribution is to find these roots mechanically: the
composition proof of §5.3 fails exactly at the roots that relied on being the only writer,
and the failing obligation names them.

### 5.3 Split transactions

When one monolith transaction touches data that moves to two different owners, it becomes
two transactions, and atomicity and isolation are lost. Romão et al. show how to find, at
design time, which interleavings of the split transactions are not serializable, by an SMT
encoding over the monolith's JDBC code [Rom25]. The standard repair is a saga: a sequence of
local transactions with compensating actions [GS87]. Laigner et al.'s study of practice
documents how real microservice systems handle (and often fail to handle) consistency
across services [Lai21].

For the frozen roots this means:

* a root that states atomicity ("both the order and the stock change, or neither") cannot be
  kept by a hybrid that splits the transaction, unless a saga is proved to restore it in the
  sense the root states (for example: eventually, once no failure happens);
* the anomaly list from an analysis like [Rom25] is exactly the list of root theorems that
  will fail; computing it *before* choosing a decomposition saves withdrawn decompositions
  later (§6.4);
* concurrency is still a gap in jvm2lean's proof support (G-9), so today these roots can be
  checked by bounded analysis and testing, not proved.

---

## 6. Evidence for a foreign contract

A foreign contract is never proved by us, so its evidence needs its own grades. They do not
replace G1 to G4 (§8.1); they grade the *assumptions* a G4-modulo-A root depends on.

| grade | evidence | where it comes from |
|---|---|---|
| **A0** | none: the contract is written from documentation | |
| **A1** | the published schema (for example OpenAPI) agrees with the contract's types | schema check |
| **A2** | the contract holds on sampled requests against a sandbox or a recording, including stateful sequences | differential harness (G-7, G-22); stateful REST fuzzing such as RESTler [Atl19] and EvoMaster [Arc19] |
| **A3** | the provider runs our expectations in its own CI, so a breaking change fails on their side before release | consumer-driven contract tests [Sch25] |
| **A4** | the provider supplies a machine-checked proof of the contract | rare; then the assumption is discharged by composition across teams |

The ratchet (§8.3) applies unchanged: an assumption's grade may not drop without a signed
entry. Two practical points.

* **Versions.** The foreign contract pins the API version and the digest of its published
  specification. A new API version is a new assumption, and re-running the A2 and A3
  evidence for it is part of accepting it.
* **Runtime monitors.** The gateway can check each response against the foreign contract
  and fail with a declared failure (§3.5) when it does not hold. That turns a violated
  assumption into a declared outcome, at the cost of making the failure branch reachable.
  This is the standard way runtime verification complements an unprovable assumption.

Why this ordering: A3 ranks above A2 because it is continuous and it is enforced where the
change happens. But consumer-driven contract testing is aimed at interface compatibility;
the study we cite frames it explicitly as ensuring *syntactic* interoperability [Sch25].
That is why A2's semantic sampling still matters, and why none of these reach the strength
of a proof.

---

## 7. How it fits the iterative top-down loop

The earlier answer in this thread was that the design can move top-down in steps, with the
contracts frozen at each step. The API strategy adds steps of two kinds to that loop.

**Steps that need a human, once per API or per decision:**

1. sign the foreign contract into `assumptions.lock` (§3.2) and sanction its channel
   (§3.4);
2. choose the failure policy (§3.5);
3. sign each ownership decision (§5.1), and any relaxation it forces (§5.2, §5.3);
4. decide each mismatch (§4.2): keep the monolith's behaviour or adopt the enterprise rule.

**Steps that run without a human, exactly as in `DESIGN.md`:**

1. decompose along verticals (§4.4) and freeze the child contracts;
2. write the adapter, prove the match with the foreign contract abstract (§4.1), and prove
   the adapter's lens laws (§4.3);
3. collect the A-grade evidence (§6);
4. swap the subtree for the adapter, check every root end to end (§5.6), and run the ratchet;
5. if a match fails, withdraw the decomposition (§6.4) or record a residual (§4.2).

The invariant of `DESIGN.md` §2 becomes: **every frozen root theorem holds, conditional only
on the assumptions in `assumptions.lock`, each of which a human signed, and none of whose
evidence grades dropped.**

---

## 8. Dependencies that are not other teams' APIs

The same question arises for everything else the monolith depends on: libraries, the JDK,
native code, system packages and tools. The rule is one line: **if it is Java bytecode, it
runs inside the model and is covered by the proofs; if it is not, it is a foreign node.**

### 8.1 Java libraries and the JDK: inside the proof

* **Third-party jars** (Guava, Jackson, a JDBC driver, ...) are more bytecode. jvm2lean
  converts them with the program (`convert ... --lib dep.jar`) and runs them exactly like the
  program's own classes; it already runs Apache Commons, Gson, Guava and Joda-Time method by
  method against HotSpot (`scripts/other.lock`). Nothing about them is assumed.
* **The JDK** is not modelled but executed: the model runs the bytecode of the pinned JDK
  (Oracle JDK 25.0.2), and only its native methods, about 130, are written by hand from
  their specifications.
* **In the tree**, libraries are **fixed leaves**: proofs go through them, but the
  decomposer never splits or rewrites them. Their behaviour can still be summarised as
  lemmas (as `DESIGN.md` G-15 plans for `String.indexOf`), so proofs need not re-run their
  code every time.
* **Upgrades.** Each jar, and the JDK, is pinned by version and digest in a new
  `deps.lock`. Upgrading a library produces a new program: every frozen root is re-checked
  end to end (§5.6 of `DESIGN.md`) and the ratchet applies. A library upgrade that breaks a
  root is caught as a failing obligation that names the root, which is a stronger check than
  the usual "the build passes". A JDK upgrade also changes the model's hand-written natives,
  so it is a larger, separate step, and the model's own differential and mutation tests must
  pass for the new JDK first.

### 8.2 Native code, processes, system packages: foreign nodes

* **Native code** (JNI libraries, calls through `Linker` other than to the C library
  functions the model has) is outside the model. A run that reaches it ends in an explicit
  `unsupported` outcome, never an approximation, so such paths are G1 today.
* **Processes** (a system package's command-line tool started with `ProcessBuilder`),
  **database servers** reached through a JDBC driver, and **OS services** are questions to
  the environment, whose answers are unconstrained.
* All of these are handled exactly as an enterprise API (§3): hide the dependency behind one
  interface in our code, state its contract as a foreign contract, sign it into
  `assumptions.lock`, and grade the evidence (§6). For a JDBC database the boundary is
  natural: the driver is bytecode and stays inside the model; the server behind its socket
  is the foreign node, with the database's state as `σ` and other database users as `rely`
  (§5.2).
* Pinning applies here too: the foreign contract's provider pin names the package version
  or the server version.

---

## 9. When the endpoint does not exist yet

Often the vertical exists, but the particular function the monolith needs has no endpoint
yet. Then the direction of §4 reverses: instead of checking an existing API against the
monolith's needs, the process **produces the specification** the domain team builds to.

### 9.1 The node's frozen contract is the endpoint's specification

Decomposition (§4.4) isolates the function behind an interface `N` with a frozen contract
`K_N`. That contract was harvested from the monolith's real behaviour and tests, and it is
machine-checkable. Three refinements turn it into a good request:

* **Ask for no more than the roots need.** `K_N` should be the weakest contract with which
  the parent's composition proof still goes through, not everything the old code does. This
  is the caller-sufficient contract of `RELATED_WORK.md` §2.5, and Charalambous et al. show
  that a one-sided, partial contract is enough to establish that callers see no change
  [Cha26]. It keeps the old code's accidents out of the new API.
* **A human reviews it.** Which pinned behaviours are business rules, and which are
  accidents of the old code, is the judgment of `DESIGN.md` §9.1, made once, here, before
  another team builds on it.
* **Translate it into the domain's model.** The contract is restated over the vertical's
  canonical data model through the coupling of §4.3, so the request speaks the domain's
  language, not the monolith's.

### 9.2 Hand it over as a consumer-driven contract

Consumer-driven contract testing is exactly this arrangement in industrial practice: the
consumer states its expectations, and the provider runs them in its own build [Sch25].
Here the expectations are **generated from the frozen contract** (its harvested cases plus
generated ones, in the canonical model) rather than written by hand (new gap G-25). The
foreign contract is then at grade A3 from the endpoint's first release.

### 9.3 Keep going while it is being built

* **The monolith's own code is the stand-in.** It stays behind `N` and already satisfies
  `K_N`: it is `N`'s realizability witness in the sense of `DESIGN.md` §5.4. Everything
  above `N` can be re-architected and proved now.
* **A stub of the planned endpoint** can be written in Java and served on loopback inside
  the model (G-23), so the gateway and adapter can be built and tested before the real
  endpoint exists.
* **When the endpoint ships**, it goes through the ordinary match of §4.2: exact, residual
  or mismatch. If the domain team designed it differently, the differences appear per input,
  and a human decides which rule wins.

### 9.4 A stronger option: extract instead of wait

The monolith's code for `N`, once proved against `K_N`, can itself be moved out to become
the vertical's new endpoint. The endpoint then arrives with a proof, which is grade A4
(§6), not only tests. Whether that is acceptable is an organisational decision: the domain
team inherits code it did not write, and has to keep the proof up to date as it changes it.

---

## 10. Several repositories, and moving code between services

Real systems are rarely one repository. Two cases need to be kept apart, because the design
treats them differently.

### 10.1 Two cases

**Several repositories that build into one program** (shared modules, all running in one
JVM). The repositories are a storage detail.

* A lock file pins each repository at a commit, like `deps.lock` for jars (§8.1).
* jvm2lean converts the built classes together into one program, as it already does for
  extra jars (`--lib`). Proofs are about the assembled program, so a contract may span
  repositories.
* Each node in `tree.lock` records which repository owns its code. A change to that node's
  code goes through that repository's team. The contract stays frozen centrally.
* A new commit in any repository is a new program, so the frozen roots are re-checked end
  to end.

**Repositories that are separate services**, talking over the network. Each is its own
program, and from each side the others are part of the environment.

* A call from service A to service B is a foreign node in A's tree (§3), so A's theorems
  are conditional on B's contract.
* Unlike another team's API, we own both sides. B's repository can *prove* the contract
  that A assumes, which is evidence grade A4 (§6) instead of tests.
* If A and B depend on each other, each assuming the other is sound only under conditions
  (§13, question 1).

### 10.2 Do not freeze today's service boundaries

The current split into services is an accident of history, and the best design may
distribute the functionality differently. If each service's API were frozen as a root, the
current split would be locked in. So:

* **Roots are stated only at the outer edge of the whole system:** what users and outside
  systems observe from the set of services together. This is the boundary `B` of
  `DESIGN.md` §1, drawn around all the services.
* **Contracts between our own services are internal contracts.** `DESIGN.md` §6.4 already
  lets an internal contract be withdrawn and its parent re-decomposed automatically, as long
  as every root still holds.
* **What the pieces are is separate from where they run.** There is one logical tree over
  all the repositories, with a contract per function or domain piece. Which service and
  which repository a piece lives in is a label on the node: its **placement**. A contract
  names code by name (`DESIGN.md` §3.2), not by repository, so a piece's contract and its
  proof travel with it when the label changes.

### 10.3 What a move changes

Moving a piece changes the *calls* that cross a service boundary, not the piece.

| the call was | and becomes | consequence |
|---|---|---|
| local | remote | new failure outcomes (§3.5); a transaction may be split (§5.3); the callee's data may get other writers (§5.2). These are relaxations, so a human signs them |
| remote | local | the failure outcomes and the split disappear. The new statement is stronger, so no signature is needed |
| remote | remote, to a different service | the channel changes (§3.4); nothing else |

### 10.4 Choosing the split

Because the tree is logical, a candidate split is just a different placement labelling,
and its cost can be listed before anything is moved:

* the roots that would need a relaxation (new failure outcomes, lost atomicity);
* the transactions that would be split, and the anomalies that follow, found at design
  time by an analysis such as Romão et al.'s [Rom25];
* the data that would get a second owner (§5.1);
* how well each service lines up with one domain vertical (§4.4).

"Optimal" then has a meaning that can be measured: the placement that follows the verticals
with the fewest signed relaxations. The search over placements can use the same machinery
as the search over decompositions (`DESIGN.md` §15).

### 10.5 Moving in small steps

To move a function `f` from service A to service B, every root holding after each step:

1. **Add.** B gains `f`, with its contract and its proof (the same leaf proof, if the code
   moves unchanged).
2. **Forward.** A's `f` becomes an adapter that calls B's. This is the substitution step of
   §4.1 with B as the provider.
3. **Switch.** Callers of A's `f` call B's directly.
4. **Remove.** A drops its copy.

This is the strangler pattern [Fow04] applied between two services we own. The hybrids of
`DESIGN.md` §5.6 are the intermediate states.

### 10.6 Where the contracts live

A shared **contracts repository** holds the frozen roots, the logical tree with its
placement labels, and `assumptions.lock`. Each code repository pins the versions of the
contracts it implements and the ones it relies on. Each repository's CI checks its own
side: the provider proves or tests the contracts it offers; the consumer checks that the
contract it assumes is the version the provider publishes. A signature comes from the team
that owns the repository concerned.

### 10.7 What jvm2lean can do for this today

* It proves one program per run, on one pinned JDK. Each service can be proved against its
  contract, and the step that combines contracts is ordinary Lean reasoning over them. What
  is not formal is the link between "A's request goes out" and "B receives it" across two
  programs. Closing it needs a theorem about the model, outside the trusted base, and it
  needs the traced interpreter first (new gap G-26, after G-6). The model itself does not
  have to change.
* Until then the two sides meet at the contract: A is proved assuming B's contract at its
  gateway (the thick assumption of §3.3), and B is proved to meet it at its handler. The
  layer in between (serialisation and transport) is generic and is covered by tests.
* For small cases, two services can be started in one program and talk over loopback, which
  the model keeps inside itself (G-23). This has not been tried with real services.
* Each run loads the whole converted program, so assembling many repositories into one
  program (the first case of §10.1) makes runs heavier.

---

## 11. What jvm2lean supports today, and what is missing

**Supported now** (jvm2lean at `d84481a`):

* the JDK's `HttpURLConnection`, `HttpServer` and `java.net.http.HttpClient` run on the
  model, and so do TLS 1.2 and 1.3; a gateway written against the JDK can be executed and
  differential-tested on the model;
* remote peers are part of `Env`: connection success via `env.answer`, reply bytes via
  `env.text`. This is precisely the "assume the environment" structure that assume-guarantee
  reasoning needs;
* connections to the program's own loopback listener stay inside the model. So an
  executable model of an API, written in Java and served from a loopback `HttpServer` in the
  same program, runs *inside* the model. That gives a route to proofs about a hybrid against
  a stub (G-23).

**Limits to keep in mind:** the portable poll selector or kqueue is needed (epoll is not
supported); environment questions are not logged (G-6), so the order of API calls cannot be
proved today, only tested.

**New gaps**, continuing `DESIGN.md` §12.2:

| id | gap | needed for | size |
|---|---|---|---|
| G-17 | Conditional root statements and `assumptions.lock`, with its CI gate; grades reported as "G4 modulo A" | §3.2 | S |
| G-18 | Foreign nodes in `tree.lock`: contract and provider pin, no code obligation | §3.1 | S |
| G-19 | Sanctioned channels in the boundary declaration, and hiding of their questions in effect trees | §3.4 | M (after G-6) |
| G-20 | A lens-law kit: statement templates and tactics for PutGet and GetPut over lifted mapping code | §4.3 | M |
| G-21 | Lemmas for the JDK HTTP client at the plaintext message level, to allow thin assumptions | §3.3 | L |
| G-22 | Harness mode that feeds `Env` from recorded API exchanges, so hybrids replay against real responses | §6, A2 | M |
| G-23 | Executable API stubs served on loopback inside the model, and a check that the stub meets the foreign contract | §11, §4.1 | M |
| G-24 | `deps.lock`: version and digest of every jar and of the JDK, with the end-to-end re-check on any change | §8.1 | S |
| G-25 | Generate consumer-driven contract tests, in the domain's model, from a frozen node contract | §9.2 | M |
| G-26 | Connect two programs: a proved link between one program's outgoing request and another's incoming one, under a stated transport assumption | §10.7 | L (after G-6) |

S is days, M is a week or two, L is more. These are guesses, as in `DESIGN.md`. A sensible
order: G-17 and G-18 first (they make conditional roots checkable with no new proof
machinery), then G-20 and G-22 (adapters and evidence), then G-23,
G-24 and G-25, then G-19, G-21 and G-26 once G-6 exists.

The gaps that need a change in jvm2lean itself have issues there: G-21 is jvm2lean#16, G-22
is #12, G-23 is #13 and G-26 is #17. The others (G-17 to G-20, G-24, G-25) are process
tooling and belong to the orchestrator.

---

## 12. Related work, and what is new

| area | key work | what this design takes | what it adds |
|---|---|---|---|
| Assume-guarantee contracts | [Ben18], [Aba95], [Jon83] | conditional statements; rely conditions for other writers | assumptions as signed, digested, graded entries in a lock file |
| Interface theories | [dAH01], [Xia20] | API dialogue as a protocol; hiding of internal actions | sanctioned channels tied to frozen effect trees |
| Component retrieval | [ZW97], [Zho10] | plug-in-style match (refinement) as the substitution test | the match is against harvested, frozen contracts and checked in Lean |
| Bidirectional transformations, data exchange | [Fos07], [Fag05] | lens laws for adapters; meaning of schema mappings | lens laws as proof obligations on lifted JVM bytecode |
| DDD and integration patterns | [Eva03], [HW03], [KZ20] | bounded contexts, anticorruption layer, canonical model | these become checkable objects: interfaces with contracts and couplings |
| Legacy-to-service migration | [Kha13], [RL15], [Fri19], [Abd21], [Kal21], [Fow04] | process knowledge, identification techniques, strangler fig | correctness criterion stronger than tests at each step |
| Data in microservices | [Lai21], [Rom25], [GS87] | anomaly detection, sagas | anomalies mapped to the specific frozen roots they break |
| API testing | [Atl19], [Arc19], [Sch25] | sources of evidence | graded and ratcheted as A0 to A4 |
| LLM-driven migration | [Mot26], [Zha26], [Zif25] | API grounding matters; tests are weak acceptance | frozen contracts as the acceptance criterion |

**Claims this design can make carefully:**

1. Treating another team's API as a *foreign node* in a frozen contract tree, so that a
   migration toward an enterprise API strategy keeps machine-checked root theorems that are
   explicit about exactly what they assume.
2. Deciding "can this API replace this part of the monolith" by specification matching
   against contracts *harvested from the legacy code itself*, with mismatches reported per
   input, rather than by structural similarity.
3. Turning the business decisions of an API strategy (which rule wins, who owns which data,
   what happens when a dependency is down) into a short list of signed relaxations, each
   with a proof that it really is a relaxation.

**Claims not to make:** that assume-guarantee reasoning, specification matching, lenses,
bounded contexts or sagas are new; that conditional theorems say anything about a service
that breaks its contract; that the API's own correctness is established.

The literature surveys on legacy-to-SOA migration [Kha13, RL15] and on monolith-to-
microservice refactoring [Fri19, Abd21] describe process and identification techniques, and
treat correctness as testing. The formal work on contracts and interface theories [Ben18,
dAH01] gives the reasoning principles, but is not applied to legacy migration toward
existing services. A recent survey of LLM-assisted migration [Zha26] finds that most
acceptance evidence is build success, the supplied tests, or proxies for them. We found no work that
combines the three; that is the gap this note addresses. This is a statement about what we
found, not a proof of absence.

---

## 13. Open questions

1. **Circular assumptions.** If the Customer API in turn calls the monolith (for example
   through events), each side assumes the other. Assume-guarantee reasoning with circular
   dependencies is sound only under conditions [Aba95]; which of those our setting meets is
   open.
2. **How much semantics will owning teams write down?** Most published API specifications
   are schemas (A1). The design works with that, but the matches then rest on sampling
   (A2). Whether teams can be asked for richer contracts, perhaps generated from their own
   tests, is an organisational question as much as a technical one.
3. **Eventual guarantees.** A saga restores consistency eventually. `DESIGN.md`'s contracts
   are about single calls that terminate. Stating "eventually consistent" needs a temporal
   form of contract that the design does not have yet.
4. **Performance and cost.** A call over the network is slower than a local computation, and
   some APIs cost money per call. `DESIGN.md` §9.7 already leaves performance outside the
   frozen statements; the API strategy makes that gap more visible.
5. **Which vertical first?** A pure computation like tax is the cheapest first step (no
   ownership change, no rely condition). Whether that order is also the most valuable is a
   business call.

---

## References

Peer-reviewed unless marked *preprint*. Keys not listed here ([Ben18], [Jon83], [Xia20],
[Kal21], [Back98], [Cha26]) are in `RELATED_WORK.md` §5.

**Contracts and interface theories**

* [Aba95] M. Abadi, L. Lamport. Conjoining specifications. *ACM TOPLAS* 17(3), 1995.
  [link](https://www.microsoft.com/en-us/research/publication/conjoining-specifications/)
* [dAH01] L. de Alfaro, T. A. Henzinger. Interface automata. *ESEC/FSE 2001*, pp. 109–120.
  [doi](https://dx.doi.org/10.1145/503209.503226)
* [ZW97] A. Moormann Zaremski, J. M. Wing. Specification matching of software components.
  *ACM TOSEM* 6(4), 1997.
  [pdf](https://www.cs.columbia.edu/~wing/publications/ZaremskiWing97.pdf)

**Mappings between representations**

* [Fos07] J. N. Foster, M. B. Greenwald, J. T. Moore, B. C. Pierce, A. Schmitt. Combinators
  for bidirectional tree transformations: a linguistic approach to the view-update problem.
  *ACM TOPLAS* 29(3), 2007.
  [pdf](https://www.cis.upenn.edu/~bcpierce/papers/lenses-toplas-final.pdf)
* [Fag05] R. Fagin, P. G. Kolaitis, R. J. Miller, L. Popa. Data exchange: semantics and query
  answering. *Theoretical Computer Science* 336(1), 2005.
  [dblp](https://dblp.uni-trier.de/rec/journals/tcs/FaginKMP05.html)
* [Zho10] H. Zhong, S. Thummalapenta, T. Xie, L. Zhang, Q. Wang. Mining API mapping for
  language migration. *ICSE 2010*.
  [link](https://www.microsoft.com/en-us/research/?p=167480)

**Domain-driven design and integration**

* [Eva03] E. Evans. *Domain-Driven Design: Tackling Complexity in the Heart of Software.*
  Addison-Wesley, 2003. (Book.)
  [link](https://www.oreilly.com/library/view/domain-driven-design-tackling/0321125215/)
* [HW03] G. Hohpe, B. Woolf. *Enterprise Integration Patterns.* Addison-Wesley, 2003.
  (Book.) [canonical data model](https://enterpriseintegrationpatterns.com/CanonicalDataModel.html)
* [KZ20] S. Kapferer, O. Zimmermann. Domain-specific language and tools for strategic
  domain-driven design, context mapping and bounded context modeling. *MODELSWARD 2020*.
  [link](https://www.scitepress.org/Papers/2020/89105)
* [Fow04] M. Fowler. Strangler fig application. Web article, 2004, revised since. (Not
  peer-reviewed; the standard reference for the pattern.)
  [link](https://www.martinfowler.com/bliki/StranglerFigApplication.html)

**Legacy migration toward services**

* [Kha13] R. Khadka, A. Saeidi, A. Idu, J. Hage, S. Jansen. Legacy to SOA evolution: a
  systematic literature review. In *Migrating Legacy Applications: Challenges in Service
  Oriented Architecture and Cloud Computing Environments*, IGI Global, 2013.
  [link](https://www.igi-global.com/chapter/content/72212)
* [RL15] M. Razavian, P. Lago. A systematic literature review on SOA migration. *Journal of
  Software: Evolution and Process* 27(5), 2015.
  [doi](https://doi.org/10.1002/smr.1712)
* [Fri19] J. Fritzsch, J. Bogner, A. Zimmermann, S. Wagner. From monolith to microservices:
  a classification of refactoring approaches. *DEVOPS 2018*, LNCS 11350, pp. 128–141, 2019.
  [doi](https://doi.org/10.1007/978-3-030-06019-0_10), [arXiv](https://arxiv.org/abs/1807.10059)
* [Abd21] M. Abdellatif, A. Shatnawi, H. Mili, N. Moha, G. El Boussaidi, G. Hecht, J. Privat,
  Y.-G. Guéhéneuc. A taxonomy of service identification approaches for legacy software
  systems modernization. *Journal of Systems and Software* 173, 2021.
  [link](https://publications.polymtl.ca/46976/)

**Data across services**

* [GS87] H. Garcia-Molina, K. Salem. Sagas. *SIGMOD 1987*.
  [doi](https://doi.org/10.1145/38713.38742)
* [Lai21] R. Laigner, Y. Zhou, M. A. V. Salles, Y. Liu, M. Kalinowski. Data management in
  microservices: state of the practice, challenges, and research directions. *PVLDB* 14(13),
  2021. [arXiv](https://arxiv.org/abs/2103.00170)
* [Rom25] V. Romão, R. Soares, L. Rodrigues, V. Manquinho. Automatic design-time detection of
  anomalies in migrating monolithic applications to microservices. *Preprint*, 2025.
  [arXiv](https://arxiv.org/abs/2505.17927)

**API testing and contract testing**

* [Atl19] V. Atlidakis, P. Godefroid, M. Polishchuk. RESTler: stateful REST API fuzzing.
  *ICSE 2019*.
  [link](https://www.microsoft.com/en-us/research/publication/restler-stateful-rest-api-fuzzing/)
* [Arc19] A. Arcuri. RESTful API automated test case generation with EvoMaster. *ACM TOSEM*
  28(1), 2019. [arXiv](https://arxiv.org/abs/1901.01538)
* [Sch25] G.-D. Schwarz, F. Quast, D. Riehle. Ensuring syntactic interoperability using
  consumer-driven contract testing. *Software Testing, Verification and Reliability* 35(5),
  2025, e70006.
  [link](https://cris.fau.de/publications/347187489)

**LLM-driven migration**

* [Mot26] Z. Moti, H. Soudani, J. van der Kogel. LegacyTranslate: LLM-based multi-agent
  method for legacy code translation. *Preprint*, 2026.
  [arXiv](https://arxiv.org/abs/2603.14054)
* [Zha26] Y. Zhang, S. Liu, T. Zhang, Y. Liu, A. Tang, H. Chen, Y. Jia. LLM-assisted software
  migration: from module-level transformation to repository-level integration. *Preprint*,
  2026. [arXiv](https://arxiv.org/abs/2611.29942)
* [Zif25] C. Ziftci, S. Nikolov, A. Sjövall, B. Kim, D. Codecasa, M. Kim. Migrating code at
  scale with LLMs at Google. *FSE Companion 2025*.
  [doi](https://doi.org/10.1145/3696630.3728542)
