/-
N70's contract (DESIGN.md §3.8), under N69 (AbstractRealMatrix's setters on an
Array2DRowRealMatrix, wave W34). One stateless class, Writes: `putRow(m, row, a)` for a
matrix m holding y whose row arrays are distinct, 0 <= row < rows of y, and a double[] a as
long as y has columns that is not one of m's own rows, returns with m holding y with row
`row` replaced by a (W34's `withRow`) and no double[] but m's rows changed (a included); `putColumn(m, column, a)` the same for a column (`withCol`),
with a as long as y has rows. Nothing else.
SKETCH: see harvest/waves/W34/lean/Puts.lean and harvest/waves/W7/lean/Mat.lean.
-/
import JVM
import Architect.Puts

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid Architect.Sub Architect.Puts

def WRITES : String := "org.apache.commons.math3.linear.Writes"

def WritesAt : Program → Prop := fun P =>
  (∀ h m y (i : Int) v a, Mv P h m y → 0 ≤ i → i < nrows y → DArr P h v a → a.length = ncols y →
    DistinctRows h m → SharesNoRow h m [v] → ∃ o, RunsEntry P ⟨WRITES, "putRow", "(" ++ RMd ++ "I[D)V"⟩ [m, .int i, v] h o ∧
      (∃ h', o = .ret .void h') ∧ Mv P o.heap m (withRow y i.toNat a) ∧ KeptButRows P h m o) ∧
  (∀ h m y (i : Int) v a, Mv P h m y → 0 ≤ i → i < ncols y → DArr P h v a → a.length = nrows y →
    DistinctRows h m → SharesNoRow h m [v] → ∃ o, RunsEntry P ⟨WRITES, "putColumn", "(" ++ RMd ++ "I[D)V"⟩ [m, .int i, v] h o ∧
      (∃ h', o = .ret .void h') ∧ Mv P o.heap m (withCol y i.toNat a) ∧ KeptButRows P h m o)

/-- For every environment. -/
def WritesC : (Env → Program) → Prop := fun Q => ∀ env, WritesAt (Q env)

end Architect.Contracts
