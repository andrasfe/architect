/-
Root statement R46 (wave W5). min: as R45, keeping the running minimum when it is smaller (E419, E420).
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def R46 : (Env → Program) → Prop := WholeAndRange "min" (fun ys => some (extremeL dlt ys))

end Architect.Roots
