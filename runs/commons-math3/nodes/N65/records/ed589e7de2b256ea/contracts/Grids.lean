/-
N66's contract (DESIGN.md §3.8), under N65 (AbstractRealMatrix's generic operations on an
Array2DRowRealMatrix, wave W32). One stateless class, Grids, on rectangular double[][] row
arrays holding x (at least one row and one column; `Rect`), each left as it was:
`shifted(x, d)` and `scaled(x, d)` return a fresh array of fresh rows holding x[r][c] + d and
x[r][c] * d; `transposed(x)` holds x[c][r]; `maxColumnSum(x)` returns W32's `colNorm x`;
`frobenius(x)` returns `frob x`; `trace(x)` for a square x returns `trace x`; `column(x, c)`
for 0 <= c < the row length returns a fresh array holding column c. `fill(out, w)` for a
matrix out whose shape is w's sets every entry of out to w's, returns out, and changes no
array. Nothing else.
SKETCH: see harvest/waves/W32/lean/Grid.lean and harvest/waves/W7/lean/Mat.lean.
-/
import JVM
import Architect.Grid

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid

def GRIDS : String := "org.apache.commons.math3.linear.Grids"

/-- v is a double[][] of fresh-or-not row arrays holding x, rectangular, at least 1x1. -/
def Rect (P : Program) (h : Heap) (v : Value) (x : Rows) : Prop :=
  0 < nrows x ∧ 0 < ncols x ∧ (∀ row ∈ x, row.length = ncols x) ∧ DDArr P h v x

/-- A fresh double[][] whose rows are fresh, holding w; the arguments read the same. -/
def RetRows (P : Program) (h : Heap) (args : List Value) (w : Rows) (o : Outcome) : Prop :=
  ∃ r h', o = .ret r h' ∧ Fresh h r ∧ DDArrFresh P h h' r w ∧ Kept P h args o

def GridsAt : Program → Prop := fun P =>
  (∀ h v x d, Rect P h v x → ∃ o, RunsEntry P ⟨GRIDS, "shifted", "([[DD)[[D"⟩ [v, .double d] h o ∧
    RetRows P h [v] (x.map (·.map (· + d))) o) ∧
  (∀ h v x d, Rect P h v x → ∃ o, RunsEntry P ⟨GRIDS, "scaled", "([[DD)[[D"⟩ [v, .double d] h o ∧
    RetRows P h [v] (x.map (·.map (· * d))) o) ∧
  (∀ h v x, Rect P h v x → ∃ o, RunsEntry P ⟨GRIDS, "transposed", "([[D)[[D"⟩ [v] h o ∧
    RetRows P h [v] (transposeR x) o) ∧
  (∀ h v x, Rect P h v x → ∃ o, RunsEntry P ⟨GRIDS, "maxColumnSum", "([[D)D"⟩ [v] h o ∧
    RetD (colNorm x) o ∧ Kept P h [v] o) ∧
  (∀ h v x, Rect P h v x → ∃ o, RunsEntry P ⟨GRIDS, "frobenius", "([[D)D"⟩ [v] h o ∧
    RetD (frob x) o ∧ Kept P h [v] o) ∧
  (∀ h v x, Rect P h v x → nrows x = ncols x → ∃ o, RunsEntry P ⟨GRIDS, "trace", "([[D)D"⟩ [v] h o ∧
    RetD (trace x) o ∧ Kept P h [v] o) ∧
  (∀ h v x (c : Int), Rect P h v x → 0 ≤ c → c < ncols x → ∃ o,
    RunsEntry P ⟨GRIDS, "column", "([[DI)[D"⟩ [v, .int c] h o ∧
    ∃ a h', o = .ret a h' ∧ Fresh h a ∧ DArr P h' a (col x c.toNat) ∧ Kept P h [v] o) ∧
  (∀ h m y v w, Mv P h m y → Rect P h v w → nrows y = nrows w → ncols y = ncols w → ∃ o,
    RunsEntry P ⟨GRIDS, "fill", "(" ++ RMd ++ "[[D)" ++ RMd⟩ [m, v] h o ∧
    (∃ h', o = .ret m h') ∧ Mv P o.heap m w ∧ Kept P h [v] o)

/-- For every environment. -/
def GridsC : (Env → Program) → Prop := fun Q => ∀ env, GridsAt (Q env)

end Architect.Contracts
