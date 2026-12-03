/-
Root statement R48 (wave W5). varianceDifference(x, y, meanDifference): DimensionMismatchException when the lengths differ, NumberIsTooSmallException for fewer than two pairs, else the corrected two-pass variance of the differences around meanDifference (E423). A null array is left open.
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def R48 : (Env → Program) → Prop :=
  StaticS "varianceDifference" "([D[DD)D" (fun P h args o => ∀ u v xs ys md, args = [u, v, .double md] → DArr P h u xs → DArr P h v ys →
    (xs.length ≠ ys.length → o.throwsExactly DIM) ∧ (xs.length = ys.length → xs.length < 2 → o.throwsExactly TOOSMALL) ∧
    (xs.length = ys.length → 2 ≤ xs.length → RetD (varL ((xs.zip ys).map (fun p => p.1 - p.2)) md true) o))

end Architect.Roots
