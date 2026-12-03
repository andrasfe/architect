/-
Root statement R42 (wave W5). mean: the same checks; NaN for an empty range, else the two-pass mean of Mean (sum / n plus the mean deviation from it) (E407, E408).
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def R42 : (Env → Program) → Prop :=
  WholeAndRange "mean" (fun ys => some (if ys.isEmpty then JDouble.nan else meanL ys))

end Architect.Roots
