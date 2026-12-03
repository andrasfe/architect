/-
N20's contract (DESIGN.md §3.8), under N19 (Precision and MathUtils scalar helpers, wave
W9): for any doubles, ints and longs (and a non-null array for `firstNonFinite`),
`Closeness.withinUlps(x, y, n)` is `withinUlps` of Cmp.lean (for every n, also n < 1),
`absWithin` and `relWithin` are those of Cmp.lean, `shift(x, d)` is x + d - x, `reduce` is
a - |p| * floor((a - c) / |p|) - c, `signed(m, s)` is |m| for s ≥ 0 and -|m| otherwise in
Java's int and long arithmetic (the minimum value stays itself), and `firstNonFinite` is the
index of the first infinite or NaN entry, or -1. Bit for bit (as Double.equals); no argument
changes. Nothing else.
SKETCH: see harvest/waves/W9/lean/Cmp.lean.
-/
import JVM
import Architect.Cmp

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp

def CL : String := "org.apache.commons.math3.util.Closeness"

/-- n reduced to `bits`-bit two's complement. -/
def wrapN (bits : Nat) (n : Int) : Int := (n + 2^(bits-1)) % 2^bits - 2^(bits-1)

def signedL (bits : Nat) (m s : Int) : Int := wrapN bits (if 0 ≤ s then (m.natAbs : Int) else -(m.natAbs : Int))

/-- Entry m of Closeness on args terminates with `spec`, leaving every argument array as it was. -/
def Calls (P : Program) (m d : String) (args : List Value) (h : Heap) (spec : Outcome → Prop) : Prop :=
  ∃ o, RunsEntry P ⟨CL, m, d⟩ args h o ∧ AKept P h args o ∧ spec o

def ClosenessAt : Program → Prop := fun P => ∀ h,
  (∀ x y n, Calls P "withinUlps" "(DDI)Z" [.double x, .double y, .int n] h (RetZ (withinUlps x y n))) ∧
  (∀ x y e, Calls P "absWithin" "(DDD)Z" [.double x, .double y, .double e] h (RetZ (absWithin x y e))) ∧
  (∀ x y e, Calls P "relWithin" "(DDD)Z" [.double x, .double y, .double e] h (RetZ (relWithin x y e))) ∧
  (∀ x d, Calls P "shift" "(DD)D" [.double x, .double d] h (RetD (x + d - x))) ∧
  (∀ a p c, Calls P "reduce" "(DDD)D" [.double a, .double p, .double c] h
    (RetD (a - absD p * JDouble.floor ((a - c) / absD p) - c))) ∧
  (∀ m s, Calls P "signed" "(II)I" [.int m, .int s] h (RetI (signedL 32 m s))) ∧
  (∀ m s, Calls P "signed" "(JJ)J" [.long m, .long s] h (fun o => ∃ h', o = .ret (.long (signedL 64 m s)) h')) ∧
  (∀ v xs, DArr P h v xs → Calls P "firstNonFinite" "([D)I" [v] h
    (RetI ((((List.range xs.length).find? (fun i => (xs.getD i 0).isInf || (xs.getD i 0).isNaN)).map (fun i => (i : Int))).getD (-1))))

/-- For every environment. -/
def ClosenessC : (Env → Program) → Prop := fun Q => ∀ env, ClosenessAt (Q env)

end Architect.Contracts
