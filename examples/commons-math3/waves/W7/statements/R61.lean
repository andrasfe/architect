/-
Root statement R61 (wave W7). multiply(m): DimensionMismatchException when the receiver's column count is not m's row count, otherwise a fresh matrix whose entry (r, c) is the left-to-right sum from 0 of x[r][i] * y[i][c] (E603). A null operand is left open.
SKETCH: see Mat.lean.
-/
import JVM
import Architect.Mat

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat

def R61 : (Env → Program) → Prop :=
  OnM "multiply" ("(" ++ AMd ++ ")" ++ AMd) (fun P h args x rest o => ∀ v y, rest = [v] → Mv P h v y →
    (ncols x ≠ nrows y → o.throwsExactly DIMX) ∧
    (ncols x = nrows y → RetM P h args (x.map (fun row => (List.range (ncols y)).map (fun c => dotL row (col y c)))) o))

end Architect.Roots
