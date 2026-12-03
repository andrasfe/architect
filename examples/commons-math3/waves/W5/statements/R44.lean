/-
Root statement R44 (wave W5). populationVariance, in the same four forms: as R43 with divisor n (E413-E416).
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def R44 : (Env → Program) → Prop := VarFamily "populationVariance" false

end Architect.Roots
