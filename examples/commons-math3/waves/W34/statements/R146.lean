/-
Root statement R146 (wave W34). setRow(row, array) and setColumn(column, array) of
AbstractRealMatrix on an Array2DRowRealMatrix holding x: OutOfRangeException (exactly) for an
index outside the matrix, then MatrixDimensionMismatchException (exactly) when the array's
length is not the number of columns (setRow) or rows (setColumn); otherwise that row or
column holds the array's entries and nothing else changes (E3303, E3304). The array is left
as it was, and on a throw everything is. The index check holds whatever the array. Left open:
a null array once the index check passes (the original throws NullPointerException), an
array that is one of the receiver's own rows, and a receiver two of whose rows are the same
array.
SKETCH: see Puts.lean.
-/
import JVM
import Architect.Puts

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid Architect.Sub Architect.Puts

def R146 : (Env → Program) → Prop := fun Q =>
  OnA "setRow" "(I[D)V" (fun P h args x rest o => ∀ i v, rest = [.int i, v] → IndexFirst P h x nrows i o ∧
    ∀ a, DArr P h v a → Setter P h args x nrows i v (a.length == ncols x) a withRow o) Q ∧
  OnA "setColumn" "(I[D)V" (fun P h args x rest o => ∀ i v, rest = [.int i, v] → IndexFirst P h x ncols i o ∧
    ∀ a, DArr P h v a → Setter P h args x ncols i v (a.length == nrows x) a withCol o) Q

end Architect.Roots
