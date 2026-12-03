/-
Root statement R62 (wave W7). operate(v): DimensionMismatchException unless v has one element per column, otherwise a fresh array of the left-to-right row sums of x[r][i] * v[i]; preMultiply(v): one element per row, a fresh array of the column sums of x[i][c] * v[i] (E604, E605). A null array is left open.
SKETCH: see Mat.lean.
-/
import JVM
import Architect.Mat

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat

def MatVec (m : String) (pre : Bool) : (Env → Program) → Prop :=
  OnM m "([D)[D" (fun P h args x rest o => ∀ a v, rest = [a] → DArr P h a v →
    (v.length ≠ (if pre then nrows x else ncols x) → o.throwsExactly DIMX) ∧
    (v.length = (if pre then nrows x else ncols x) → MKept P h args o ∧
      ∃ r h', o = .ret r h' ∧ r ≠ a ∧
        DArr P h' r (if pre then (List.range (ncols x)).map (fun c => dotL (col x c) v) else x.map (fun row => dotL row v))))

def R62 : (Env → Program) → Prop := fun Q => MatVec "operate" false Q ∧ MatVec "preMultiply" true Q

end Architect.Roots
