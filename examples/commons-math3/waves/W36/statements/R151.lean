/-
Root statement R151 (wave W36). setRowVector(row, v) and setColumnVector(column, v) of
AbstractRealMatrix on an Array2DRowRealMatrix holding x, with a vector v (of any class)
holding a: OutOfRangeException (exactly) for an index outside the matrix, whatever v, then
MatrixDimensionMismatchException (exactly) when v's dimension is not the number of columns
(setRowVector) or rows (setColumnVector); otherwise that row or column holds a and no other
array changes (E3507, E3508). The vector is left as it was (unless it shares its array with a row of the receiver, which
is open), and on a throw everything is.
Left open, as in W34's R146: a null vector once the index check passes, a vector sharing its
array with a row of the receiver, and a receiver two of whose rows are the same array.
SKETCH: see MatOps.lean and W34's Puts.lean.
-/
import JVM
import Architect.MatOps

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Mat Architect.Grid Architect.MatPow Architect.Puts Architect.MatOps

def R151 : (Env → Program) → Prop := fun Q =>
  OnA "setRowVector" "(ILorg/apache/commons/math3/linear/RealVector;)V" (fun P h args x rest o => ∀ i v, rest = [.int i, v] →
    IndexFirst P h x nrows i o ∧ ∀ a, Vv P h v a → (SharesNoRow h (args.headD .null) [v] → VKept P h [v] o) ∧ Setter P h args x nrows i v (a.length == ncols x) a withRow o) Q ∧
  OnA "setColumnVector" "(ILorg/apache/commons/math3/linear/RealVector;)V" (fun P h args x rest o => ∀ i v, rest = [.int i, v] →
    IndexFirst P h x ncols i o ∧ ∀ a, Vv P h v a → (SharesNoRow h (args.headD .null) [v] → VKept P h [v] o) ∧ Setter P h args x ncols i v (a.length == nrows x) a withCol o) Q

end Architect.Roots
