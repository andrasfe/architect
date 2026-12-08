/-
Root statement R141 (wave W32). On an Array2DRowRealMatrix holding x, left as it was:
getNorm() returns the largest absolute column sum (the code: each column summed down from 0,
the largest kept with FastMath.max from 0) or the largest absolute row sum (the Javadoc's
"maximum absolute row sum norm", each row summed left to right) (E3104); the two agree on
many matrices, and only there is the value pinned. getFrobeniusNorm() returns the square
root of the sum of squares taken in row order from 0 (E3105), except where a square
overflows or underflows (left open: a double >= 0, not NaN). getTrace() throws
NonSquareMatrixException (exactly) when the row and column counts differ, else the sum of
the diagonal from 0 in order (E3106). isSquare() tells whether they are equal (E3107).
SKETCH: see Grid.lean.
-/
import JVM
import Architect.Grid

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid

def R141 : (Env → Program) → Prop := fun Q =>
  OnA "getNorm" "()D" (fun P h args x rest o => rest = [] → MKept P h args o ∧
    (RetD (colNorm x) o ∨ RetD (rowNorm x) o)) Q ∧
  OnA "getFrobeniusNorm" "()D" (fun P h args x rest o => rest = [] → MKept P h args o ∧
    (¬ FrobOpen x → RetD (frob x) o) ∧
    (FrobOpen x → ∃ e h', o = .ret (.double e) h' ∧ ¬ e.isNaN ∧ ¬ dlt e 0)) Q ∧
  OnA "getTrace" "()D" (fun P h args x rest o => rest = [] → MKept P h args o ∧
    (nrows x ≠ ncols x → o.throwsExactly NSQX) ∧ (nrows x = ncols x → RetD (trace x) o)) Q ∧
  OnA "isSquare" "()Z" (fun P h args x rest o => rest = [] → MKept P h args o ∧
    ∃ h', o = .ret (.bool (decide (nrows x = ncols x))) h') Q

end Architect.Roots
