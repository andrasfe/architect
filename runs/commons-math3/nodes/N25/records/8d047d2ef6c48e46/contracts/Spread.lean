/-
N26's contract (DESIGN.md §3.8), under N25 (Mean and Variance evaluate, wave W12): for a
double[] x (and a double[] w of the same length) and a range begin, length inside it,
`Spread.mean(x, b, l)` is the two-pass mean of the range (l ≥ 1); `weightedMean(x, w, b, l)`
the weighted two-pass mean (usable weights in the range, one positive); `variance(x, m, b,
l, c)` the corrected two-pass variance around m (l ≥ 2), divisor n - 1 when c and n
otherwise; `weightedVariance(x, w, m, b, l, c)` its weighted form (l ≥ 2, usable weights,
one positive); and `weightFault(w, b, l)` the index of the first NaN, infinite or negative
weight in the range, otherwise -2 when none is positive, otherwise -1. Bit for bit (as
Double.equals); the arrays are left as they were. Nothing else.
SKETCH: see harvest/waves/W12/lean/Mom.lean.
-/
import JVM
import Architect.Mom

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom

def SPREAD : String := "org.apache.commons.math3.stat.descriptive.moment.Spread"

def SCalls (P : Program) (m d : String) (args : List Value) (h : Heap) (spec : Outcome → Prop) : Prop :=
  ∃ o, RunsEntry P ⟨SPREAD, m, d⟩ args h o ∧ Kept P h args o ∧ spec o

/-- The range b, l lies inside a list of length n. -/
def Inside (n : Nat) (b l : Int) : Prop := 0 ≤ b ∧ 0 ≤ l ∧ b + l ≤ n

def usable (ps : List (JDouble × JDouble)) : Prop := ps.all (fun p => okW p.2) ∧ ps.any (fun p => dgt p.2 0)

def fault (ws : List JDouble) (b : Nat) : Int :=
  match (ws.enum.find? (fun p => !okW p.2)) with
  | some (i, _) => b + i
  | none => if ws.any (fun w => dgt w 0) then -1 else -2

def SpreadAt : Program → Prop := fun P => ∀ h,
  (∀ v xs b l, DArr P h v xs → Inside xs.length b l → 1 ≤ l →
    SCalls P "mean" "([DII)D" [v, .int b, .int l] h (RetD (meanL (slice xs b.toNat l.toNat)))) ∧
  (∀ v w xs ws b l, DArr P h v xs → DArr P h w ws → xs.length = ws.length → Inside xs.length b l →
    usable ((slice xs b.toNat l.toNat).zip (slice ws b.toNat l.toNat)) →
    SCalls P "weightedMean" "([D[DII)D" [v, w, .int b, .int l] h
      (RetD (wmeanL ((slice xs b.toNat l.toNat).zip (slice ws b.toNat l.toNat))))) ∧
  (∀ v xs m b l c, DArr P h v xs → Inside xs.length b l → 2 ≤ l →
    SCalls P "variance" "([DDIIZ)D" [v, .double m, .int b, .int l, .bool c] h (RetD (varL (slice xs b.toNat l.toNat) m c))) ∧
  (∀ v w xs ws m b l c, DArr P h v xs → DArr P h w ws → xs.length = ws.length → Inside xs.length b l → 2 ≤ l →
    usable ((slice xs b.toNat l.toNat).zip (slice ws b.toNat l.toNat)) →
    SCalls P "weightedVariance" "([D[DDIIZ)D" [v, w, .double m, .int b, .int l, .bool c] h
      (RetD (wvarL ((slice xs b.toNat l.toNat).zip (slice ws b.toNat l.toNat)) m c))) ∧
  (∀ w ws b l, DArr P h w ws → Inside ws.length b l →
    SCalls P "weightFault" "([DII)I" [w, .int b, .int l] h (fun o => ∃ h', o = .ret (.int (fault (slice ws b.toNat l.toNat) b.toNat)) h'))

/-- For every environment. -/
def SpreadC : (Env → Program) → Prop := fun Q => ∀ env, SpreadAt (Q env)

end Architect.Contracts
