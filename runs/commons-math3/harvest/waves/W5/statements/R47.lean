/-
Root statement R47 (wave W5). sumDifference(x, y), meanDifference(x, y): DimensionMismatchException when the lengths differ, NoDataException when both are empty, else the left-to-right sum of x[i] - y[i] (divided by n for the mean) (E421, E422). A null array is left open (not covered by the Javadoc).
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def R47 : (Env → Program) → Prop := fun Q =>
  ∀ m, m = "sumDifference" ∨ m = "meanDifference" →
  StaticS m "([D[D)D" (fun P h args o => ∀ u v xs ys, args = [u, v] → DArr P h u xs → DArr P h v ys →
    (xs.length ≠ ys.length → o.throwsExactly DIM) ∧ (xs.length = ys.length → xs = [] → o.throwsExactly NODATA) ∧
    (xs.length = ys.length → xs ≠ [] →
      let s := (xs.zip ys).foldl (fun s p => s + (p.1 - p.2)) 0
      RetD (if m = "sumDifference" then s else s / len xs) o)) Q

end Architect.Roots
