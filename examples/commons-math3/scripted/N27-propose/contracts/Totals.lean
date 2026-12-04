/-
N28's contract (DESIGN.md §3.8), under N27 (Sum, SumOfSquares and Product evaluate, wave
W13): for a double[] x (and a double[] w of the same length) and a range begin, length inside
it, `Totals.sum(x, b, l)` is the sum of the range from 0, left to right; `sumSq(x, b, l)` the
sum of its squares from 0; `product(x, b, l)` its product from 1; `weightedSum(x, w, b, l)`
the sum of x[i]·w[i] from 0 (any weights); and `weightFault(w, b, l)` the index of the first
NaN, infinite or negative weight in the range, otherwise -2 when none is positive, otherwise
-1. Empty ranges included. Bit for bit (as Double.equals); the arrays are left as they were.
Nothing else.
SKETCH: see harvest/waves/W13/lean/Sums.lean.
-/
import JVM
import Architect.Sums

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums

def TOTALS : String := "org.apache.commons.math3.stat.descriptive.summary.Totals"

def TCalls (P : Program) (m d : String) (args : List Value) (h : Heap) (spec : Outcome → Prop) : Prop :=
  ∃ o, RunsEntry P ⟨TOTALS, m, d⟩ args h o ∧ Kept P h args o ∧ spec o

/-- The range b, l lies inside a list of length n. -/
def InRange (n : Nat) (b l : Int) : Prop := 0 ≤ b ∧ 0 ≤ l ∧ b + l ≤ n

def firstFault (ws : List JDouble) (b : Nat) : Int :=
  match (ws.enum.find? (fun p => !okW p.2)) with
  | some (i, _) => b + i
  | none => if ws.any (fun w => dgt w 0) then -1 else -2

def TotalsAt : Program → Prop := fun P => ∀ h,
  (∀ v xs b l, DArr P h v xs → InRange xs.length b l →
    TCalls P "sum" "([DII)D" [v, .int b, .int l] h (RetD (sumL (slice xs b.toNat l.toNat))) ∧
    TCalls P "sumSq" "([DII)D" [v, .int b, .int l] h (RetD (sumSqL (slice xs b.toNat l.toNat))) ∧
    TCalls P "product" "([DII)D" [v, .int b, .int l] h (RetD (prodL (slice xs b.toNat l.toNat)))) ∧
  (∀ v w xs ws b l, DArr P h v xs → DArr P h w ws → xs.length = ws.length → InRange xs.length b l →
    TCalls P "weightedSum" "([D[DII)D" [v, w, .int b, .int l] h
      (RetD (wsumL ((slice xs b.toNat l.toNat).zip (slice ws b.toNat l.toNat))))) ∧
  (∀ w ws b l, DArr P h w ws → InRange ws.length b l →
    TCalls P "weightFault" "([DII)I" [w, .int b, .int l] h (fun o => ∃ h', o = .ret (.int (firstFault (slice ws b.toNat l.toNat) b.toNat)) h'))

/-- For every environment. -/
def TotalsC : (Env → Program) → Prop := fun Q => ∀ env, TotalsAt (Q env)

end Architect.Contracts
