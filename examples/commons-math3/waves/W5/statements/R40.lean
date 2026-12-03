/-
Root statement R40 (wave W5). sumSq: the same checks; the left-to-right sum of squares from 0.0 (E403, E404). An empty range is left open: the Javadoc says NaN, the code returns 0.0.
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def R40 : (Env → Program) → Prop := WholeAndRange "sumSq" (nonEmpty sumSqL)

end Architect.Roots
