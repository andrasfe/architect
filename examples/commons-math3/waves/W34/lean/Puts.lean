/-
Shared definitions of the root statements R146–R147 (wave W34) for the setters that
`AbstractRealMatrix` gives `Array2DRowRealMatrix`: setRow and setColumn from a double[],
setRowMatrix and setColumnMatrix from a one-row or one-column matrix. As in W32's Grid.lean
and W33's Sub.lean, the entries are those of `AbstractRealMatrix` on a receiver of class
exactly `Array2DRowRealMatrix` (`OnA`), read through W7's `Mv`.

The checks come in the original's order: the index (MatrixUtils.checkRowIndex or
checkColumnIndex, OutOfRangeException), then the argument's shape
(MatrixDimensionMismatchException). Nothing is written unless both pass.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open), `Observes`, `DArr` and `RowArray`
(row i of a matrix value is the array u).
-/
import JVM
import Architect.Sub

namespace Architect.Puts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid Architect.Sub

def MDM : String := "org.apache.commons.math3.linear.MatrixDimensionMismatchException"

/-- x with row r replaced by a. -/
def withRow (x : Rows) (r : Nat) (a : List JDouble) : Rows := x.set r a

/-- x with column c replaced by a (a as long as x has rows). -/
def withCol (x : Rows) (c : Nat) (a : List JDouble) : Rows :=
  (List.range x.length).map (fun i => (x.getD i []).set c (a.getD i 0))

/-- The receiver r's row arrays are pairwise distinct (Array2DRowRealMatrix built with
    copyArray = false from an array repeating a row breaks this: a write to one row shows in the
    other, so no implementation through setEntry could give `withRow` or `withCol`). -/
def DistinctRows (h : Heap) (r : Value) : Prop :=
  ∀ i j u, i ≠ j → RowArray h r i u → ¬ RowArray h r j u

/-- Every double[] that is not one of the receiver's rows holds what it held. -/
def KeptButRows (P : Program) (h : Heap) (r : Value) (o : Outcome) : Prop :=
  ∀ u zs, DArr P h u zs → SharesNoRow h r [u] → DArr P o.heap u zs

/-- The index check of a setter: OutOfRangeException exactly when i is outside `bound x`,
    whatever the argument (null included), changing nothing. -/
def IndexFirst (P : Program) (h : Heap) (x : Rows) (bound : Rows → Nat) (i : Int) (o : Outcome) : Prop :=
  outside (bound x) i → o.throwsExactly OUTX ∧ AllKept P h o

/-- A setter past its index check, on a receiver holding x with distinct row arrays, index i
    and an argument v whose new row or column (when its shape fits) is `line`:
    MatrixDimensionMismatchException exactly when `fits` fails, changing nothing; otherwise
    the receiver holds `upd x i line`, and no double[] but the receiver's rows changes (the
    argument included). The argument shares no row array with the receiver: for setColumn on
    a square receiver and setColumnMatrix with an n x 1 argument built from the receiver's own
    rows (getDataRef()), the original reads entries it has already written. -/
def Setter (P : Program) (h : Heap) (args : List Value) (x : Rows) (bound : Rows → Nat) (i : Int)
    (v : Value) (fits : Bool) (line : List JDouble) (upd : Rows → Nat → List JDouble → Rows) (o : Outcome) : Prop :=
  DistinctRows h (args.headD .null) → SharesNoRow h (args.headD .null) [v] → ¬ outside (bound x) i →
  (¬ fits → o.throwsExactly MDM ∧ AllKept P h o) ∧
  (fits → (∃ h', o = .ret .void h' ∧ Mv P h' (args.headD .null) (upd x i.toNat line)) ∧
    KeptButRows P h (args.headD .null) o ∧ MKept P h (args.drop 1) o)

end Architect.Puts
