/-
  What a statement of architect is about (DESIGN.md §3, §17.18).

  A root statement or a node's contract is a Lean definition
      `Stmt.body : Architect.World → JVM.Heap → Prop`
  that says what calls of the node's entries do when a caller is in a heap. It names entries
  by their signature (`owner.name:descriptor`, JVM/Entry.lean) and sees outcomes only through
  the world it is given, never through a program's numeric ids. It means two things:

  * **On a program** (a hybrid, the original): `Architect.HoldsOn refl P client body`, the body
    for every heap a client can be in, with `runs` the program's own calls (`JVM.RunsEntry`).
    That is the statement the differential gates check on samples (G2).
  * **On a leaf's bytecode**: `Architect.HoldsOnCode body table entries`, the body in every heap
    and for every world that runs the node's entries as the leaf's methods do, whatever program
    they are in (`codeRuns`). That is what a leaf proof proves (G4). `holds_of_code` turns it
    into the first meaning for a program whose entries resolve to those methods in classes
    whose initialisation does nothing (no static state: checked on the class files).
-/
import JVM

open JVM

namespace Architect

/-- What a call of an entry can be observed to do: entry, arguments (the receiver first for an
    instance method), heap before, outcome. -/
abbrev EntryRuns := String → List Value → Heap → Outcome → Prop

/-- What a statement sees of a program: how its entries run, and which classes (by name) the
    object at an address belongs to. -/
structure World where
  runs : EntryRuns
  /-- `isA h a n`: the object at address `a` of heap `h` is an instance of the class named `n`
      (internal form, `java/lang/IllegalArgumentException`) or of a subclass. -/
  isA : Heap → Nat → String → Prop

/-- The world of a program `P`, whose reflection tables are `refl`. -/
def World.ofProgram (refl : Meta) (P : Program) : World where
  runs := fun e args h o => RunsEntry refl P e args h o
  isA := fun h a n => ∃ c fs d, h.get? a = some (.obj c fs) ∧ refl.classNamed n = some d ∧ P.isSub c d = true

/-- A statement holds on a program: in every heap a client of the program can be in. -/
def HoldsOn (refl : Meta) (P : Program) (client : Heap → Prop) (body : World → Heap → Prop) : Prop :=
  ∀ h, client h → body (World.ofProgram refl P) h

/-- The heaps a caller of program `P` can be in: the one its start-up `boot` leaves, and the heap
    of the outcome of any request of the model issued in one of them (as `Specs.Client` of
    jvm2lean, for any program and start-up). -/
inductive Client (P : Program) (boot : Req) : Heap → Prop
  | boot {v : Option Value} {h : Heap} : Runs P boot (.returned v h) → Client P boot h
  | returned {r : Req} {v : Option Value} {h : Heap} :
      Client P boot r.heap → Runs P r (.returned v h) → Client P boot h
  | threw {r : Req} {a : Nat} {h : Heap} :
      Client P boot r.heap → Runs P r (.threw a h) → Client P boot h

/-! ### A leaf's bytecode -/

/-- How the methods of a table run, in program `Q`: entry `e` is method `table e`, entered with
    the arguments as its locals. -/
def codeRuns (Q : Program) (table : String → Option Method) : EntryRuns :=
  fun e args h o => ∃ m, table e = some m ∧ Terminates Q m (entryFrame m args) h o

/-- A world runs the `entries` as the methods of `table` do in `Q`. -/
def Agrees (w : World) (Q : Program) (table : String → Option Method) (entries : List String) : Prop :=
  ∀ e ∈ entries, ∀ args h o, w.runs e args h o ↔ codeRuns Q table e args h o

/-- What a leaf proof proves: the body holds in every heap, in every world that runs the node's
    entries as the leaf's bytecode does, in any program. -/
def HoldsOnCode (body : World → Heap → Prop) (table : String → Option Method) (entries : List String) : Prop :=
  ∀ (Q : Program) (w : World), Agrees w Q table entries → ∀ h, body w h

/-- A static entry whose class needs no initialisation runs its method's bytecode. -/
theorem runsEntry_iff_code {refl : Meta} {P : Program} {e : String} {c g : Nat} {m : Method}
    (hr : Resolves refl P e c g .static) (hm : P.methods g = some m) (hn : m.native = false)
    (hi : ∀ h, Runs P (.init c h) (.returned none h)) (args : List Value) (h : Heap) (o : Outcome) :
    RunsEntry refl P e args h o ↔ Terminates P m (entryFrame m args) h o :=
  (runsEntry_static hr).trans (calls_iff_terminates hm hn args (hi h) o)

/-- **A leaf proof is a proof on the program.** If every entry of the table is, in `P`, a static
    method with the table's bytecode, in a class whose initialisation does nothing, then a body
    that holds on the bytecode holds on `P`, for any clients. -/
theorem holds_of_code {refl : Meta} {P : Program} {client : Heap → Prop} {body : World → Heap → Prop}
    {table : String → Option Method} {entries : List String}
    (hcode : HoldsOnCode body table entries)
    (hres : ∀ e ∈ entries, ∃ c g m, Resolves refl P e c g .static ∧ P.methods g = some m ∧
      table e = some m ∧ m.native = false ∧ ∀ h, Runs P (.init c h) (.returned none h)) :
    HoldsOn refl P client body := by
  intro h _
  apply hcode P
  intro e he args h' o
  obtain ⟨c, g, m, hr, hm, ht, hn, hi⟩ := hres e he
  rw [show (World.ofProgram refl P).runs e args h' o = RunsEntry refl P e args h' o from rfl,
    runsEntry_iff_code hr hm hn hi]
  constructor
  · intro hx; exact ⟨m, ht, hx⟩
  · rintro ⟨m', ht', hx⟩
    rw [ht] at ht'
    cases ht'
    exact hx

end Architect
