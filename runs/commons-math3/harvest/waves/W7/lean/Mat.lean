/-
Shared definitions of the root statements R60–R65 (wave W7) for Commons Math's dense matrix
`Array2DRowRealMatrix`: arithmetic in IEEE double, bit for bit. A matrix is read through
`getRowDimension()`, `getColumnDimension()` and `getEntry(r, c)` as a list of rows; arrays
through `DArr` (Stats.lean). Element-wise formulas and left-to-right sums from 0 in Java's
double arithmetic (`JDouble`, as in Cx.lean).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats

namespace Architect.Mat
open JVM Architect.Fraction Architect.Cx Architect.Stats

def AM : String := "org.apache.commons.math3.linear.Array2DRowRealMatrix"
def AMd : String := "Lorg/apache/commons/math3/linear/Array2DRowRealMatrix;"
def RMd : String := "Lorg/apache/commons/math3/linear/RealMatrix;"
def MDIMX : String := "org.apache.commons.math3.linear.MatrixDimensionMismatchException"
def DIMX : String := EX "DimensionMismatchException"
def OUTX : String := EX "OutOfRangeException"

abbrev Rows := List (List JDouble)
def nrows (x : Rows) : Nat := x.length
def ncols (x : Rows) : Nat := (x.headD []).length
def at (x : Rows) (r c : Nat) : JDouble := ((x.getD r []).getD c 0)
def col (x : Rows) (c : Nat) : List JDouble := x.map (fun row => row.getD c 0)
def dotL (u v : List JDouble) : JDouble := (u.zip v).foldl (fun s p => s + p.1 * p.2) 0

/-- `v` is a matrix of at least one row and one column whose observers give the rows x. -/
def Mv (P : Program) (h : Heap) (v : Value) (x : Rows) : Prop :=
  0 < nrows x ∧ 0 < ncols x ∧ (∀ row ∈ x, row.length = ncols x) ∧
  Observes P h v ⟨AM, "getRowDimension", "()I"⟩ (.int (nrows x)) ∧
  Observes P h v ⟨AM, "getColumnDimension", "()I"⟩ (.int (ncols x)) ∧
  ∀ r c, r < nrows x → c < ncols x →
    ∃ e, Observes P h v ⟨AM, "getEntry", "(II)D"⟩ (.double e) ∧ sameD e (at x r c)

/-- Every matrix and array argument reads the same after the call. -/
def MKept (P : Program) (h : Heap) (args : List Value) (o : Outcome) : Prop :=
  (∀ x ∈ args, ∀ m, Mv P h x m → Mv P o.heap x m) ∧ Kept P h args o

/-- A fresh matrix holding w, sharing no row array with any argument. -/
def RetM (P : Program) (h : Heap) (args : List Value) (w : Rows) (o : Outcome) : Prop :=
  (∃ r h', o = .ret r h' ∧ r ∉ args ∧ Mv P h' r w ∧ SharesNoRow h' r args) ∧ MKept P h args o

/-- An instance entry of Array2DRowRealMatrix on a receiver holding x. -/
def OnM (m d : String) (spec : Program → Heap → List Value → Rows → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨AM, m, d⟩ (fun P args h o => ∀ r x rest, args = r :: rest → Mv P h r x → spec P h args x rest o)

/-- Row r and column c inside the matrix; otherwise OutOfRangeException (its message, like
    every exception message, is free). -/
def Indexed (x : Rows) (r c : Int) (spec : Nat → Nat → Outcome → Prop) (o : Outcome) : Prop :=
  (r < 0 ∨ r ≥ nrows x ∨ c < 0 ∨ c ≥ ncols x → o.throwsExactly OUTX) ∧
  (0 ≤ r → r < nrows x → 0 ≤ c → c < ncols x → spec r.toNat c.toNat o)

end Architect.Mat
