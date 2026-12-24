/-
Root statement R149 (wave W36). add(m), subtract(m), multiply(m) and preMultiply(m) of
AbstractRealMatrix on an Array2DRowRealMatrix holding x, with a matrix m (of any class)
holding y: add and subtract throw MatrixDimensionMismatchException (exactly) unless x and y
have the same shape, multiply throws DimensionMismatchException (exactly) unless x has as
many columns as y has rows, preMultiply (y x) unless y has as many columns as x has rows;
otherwise a fresh matrix holding x + y, x - y (entry by entry), x y or y x (each entry the
sum from 0.0, in index order, of the products, W35's `mulR`), sharing no row with either
(E3501-E3504). Both matrices are left as they were. preMultiply is pinned only for an m of
class exactly Array2DRowRealMatrix: the original computes it as m.multiply(this), so m's own
class decides the arithmetic (a DiagonalMatrix or OpenMapRealMatrix skips zero entries, which
changes -0.0 and Infinity times 0). Left open: a null m (the original throws
NullPointerException) and preMultiply by another class.
SKETCH: see MatOps.lean.
-/
import JVM
import Architect.MatOps

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Mat Architect.Grid Architect.MatPow Architect.Puts Architect.MatOps

def WithMatrix (m : String) (anyClass : Bool) (ok : Rows → Rows → Bool) (fault : String) (val : Rows → Rows → Rows) : (Env → Program) → Prop :=
  OnA m ("(" ++ RMd ++ ")" ++ RMd) (fun P h args x rest o => ∀ v y, rest = [v] → Mv P h v y → (anyClass ∨ ClassIs P h v AM) → MKept P h args o ∧
    (¬ ok x y → o.throwsExactly fault) ∧ (ok x y → RetM P h args (val x y) o))

def R149 : (Env → Program) → Prop := fun Q =>
  WithMatrix "add" true sameShape MDIMX (zipR (· + ·)) Q ∧
  WithMatrix "subtract" true sameShape MDIMX (zipR (· - ·)) Q ∧
  WithMatrix "multiply" true (fun x y => ncols x == nrows y) DIMX mulR Q ∧
  WithMatrix "preMultiply" false (fun x y => ncols y == nrows x) DIMX (fun x y => mulR y x) Q

end Architect.Roots
