/-
Root statement R147 (wave W34). setRowMatrix(row, matrix) and setColumnMatrix(column, matrix)
of AbstractRealMatrix on an Array2DRowRealMatrix holding x, with a matrix holding y:
OutOfRangeException (exactly) for an index outside the receiver, then
MatrixDimensionMismatchException (exactly) unless y has one row and as many columns as x
(setRowMatrix) or one column and as many rows as x (setColumnMatrix); otherwise that row or
column of the receiver holds y's entries and nothing else changes (E3301, E3302). The
argument matrix may be of any class; it is read only through its observers (getRowDimension,
getColumnDimension, getEntry) and left as it was; on a throw everything is. The index check
holds whatever the argument. Left open: a null matrix once the index check passes (the
original throws NullPointerException), a matrix sharing row arrays with the receiver, and a
receiver two of whose rows are the same array.
SKETCH: see Puts.lean.
-/
import JVM
import Architect.Puts

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid Architect.Sub Architect.Puts

def R147 : (Env → Program) → Prop := fun Q =>
  OnA "setRowMatrix" ("(I" ++ RMd ++ ")V") (fun P h args x rest o => ∀ i v, rest = [.int i, v] → IndexFirst P h x nrows i o ∧
    ∀ y, Mv P h v y → Setter P h args x nrows i v (nrows y == 1 && ncols y == ncols x) (y.headD []) withRow o) Q ∧
  OnA "setColumnMatrix" ("(I" ++ RMd ++ ")V") (fun P h args x rest o => ∀ i v, rest = [.int i, v] → IndexFirst P h x ncols i o ∧
    ∀ y, Mv P h v y → Setter P h args x ncols i v (ncols y == 1 && nrows y == nrows x) (col y 0) withCol o) Q

end Architect.Roots
