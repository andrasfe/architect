/-
Root statement R41 (wave W5). product: the same checks; the left-to-right product from 1.0 (E405, E406). An empty range is left open: the Javadoc says NaN, the code returns 1.0.
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def R41 : (Env → Program) → Prop := WholeAndRange "product" (nonEmpty prodL)

end Architect.Roots
