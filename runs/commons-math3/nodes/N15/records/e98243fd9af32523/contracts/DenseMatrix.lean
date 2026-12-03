/-
N16's contract (DESIGN.md §3.8), under N15 (Array2DRowRealMatrix arithmetic, wave W7): for
row arrays of the stated shape (x holds `rows` rows of `cols` entries, and may be null when
it has no rows; y is inner x cols for
`product`; v has one entry per column for `operate`, per row for `preMultiply`),
`DenseMatrix.sum`, `difference`, `product`, `operate`, `preMultiply` and `copy` return
fresh results, sharing no row with an argument: the element-wise sums and differences, the
left-to-right sums of products from 0 (`dotL` of Mat.lean), and the entries themselves.
Bit for bit (as Double.equals); no argument changes. Nothing else.
SKETCH: see harvest/waves/W7/lean/Mat.lean.
-/
import JVM
import Architect.Mat

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat

def DM : String := "org.apache.commons.math3.linear.DenseMatrix"

/-- `u` is a double[][] of `rows` rows of `cols` entries holding x, or null for no rows (a
    matrix with no data, as the glue passes it). -/
def Shaped (P : Program) (h : Heap) (u : Value) (x : Rows) (rows cols : Nat) : Prop :=
  ((u = .null ∧ x = [] ∧ rows = 0) ∨ DArr2 P h u x) ∧ nrows x = rows ∧ ∀ row ∈ x, row.length = cols

/-- Every double[][] and double[] argument holds the same after the call. -/
def MKept2 (P : Program) (h : Heap) (args : List Value) (o : Outcome) : Prop :=
  (∀ u ∈ args, ∀ x, DArr2 P h u x → DArr2 P o.heap u x) ∧ Kept P h args o

def Elt (m : String) (f : JDouble → JDouble → JDouble) : (Env → Program) → Prop := fun Q =>
  ∀ env h u v x y rows cols, Shaped (Q env) h u x rows cols → Shaped (Q env) h v y rows cols →
    ∃ o, RunsEntry (Q env) ⟨DM, m, "([[D[[DII)[[D"⟩ [u, v, .int rows, .int cols] h o ∧ MKept2 (Q env) h [u, v] o ∧
      ∃ r h', o = .ret r h' ∧ SharesNoRow h' r [u, v] ∧
        DArr2 (Q env) h' r ((x.zip y).map (fun p => (p.1.zip p.2).map (fun q => f q.1 q.2)))

def DenseMatrixC : (Env → Program) → Prop := fun Q =>
  Elt "sum" (· + ·) Q ∧ Elt "difference" (· - ·) Q ∧
  (∀ env h u v x y rows inner cols, Shaped (Q env) h u x rows inner → Shaped (Q env) h v y inner cols →
    ∃ o, RunsEntry (Q env) ⟨DM, "product", "([[D[[DIII)[[D"⟩ [u, v, .int rows, .int inner, .int cols] h o ∧ MKept2 (Q env) h [u, v] o ∧
      ∃ r h', o = .ret r h' ∧ SharesNoRow h' r [u, v] ∧
        DArr2 (Q env) h' r (x.map (fun row => (List.range cols).map (fun c => dotL row (col y c))))) ∧
  (∀ env h u a x v rows cols pre, Shaped (Q env) h u x rows cols → DArr (Q env) h a v →
    v.length = (if pre then rows else cols) →
    ∃ o, RunsEntry (Q env) ⟨DM, if pre then "preMultiply" else "operate", "([[D[DII)[D"⟩ [u, a, .int rows, .int cols] h o ∧
      MKept2 (Q env) h [u, a] o ∧ ∃ r h', o = .ret r h' ∧ r ≠ a ∧
        DArr (Q env) h' r (if pre then (List.range cols).map (fun c => dotL (col x c) v) else x.map (fun row => dotL row v))) ∧
  (∀ env h u x rows cols, Shaped (Q env) h u x rows cols →
    ∃ o, RunsEntry (Q env) ⟨DM, "copy", "([[DII)[[D"⟩ [u, .int rows, .int cols] h o ∧ MKept2 (Q env) h [u] o ∧
      ∃ r h', o = .ret r h' ∧ SharesNoRow h' r [u] ∧ DArr2 (Q env) h' r x)

end Architect.Contracts
