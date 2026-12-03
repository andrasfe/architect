/-
Root statement R45 (wave W5). max: the same checks; NaN for an empty range or when every value is NaN; NaN values are skipped, starting from the first element and keeping the running maximum when it is greater (so +Infinity wins) (E417, E418).
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def R45 : (Env → Program) → Prop := WholeAndRange "max" (fun ys => some (extremeL dgt ys))

end Architect.Roots
