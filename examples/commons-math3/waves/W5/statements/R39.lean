/-
Root statement R39 (wave W5). sum(values), sum(values, begin, length): NullArgumentException for null, NotPositiveException for a negative begin or length, NumberIsTooLargeException for a range past the end; otherwise the left-to-right sum from 0.0 (E401, E402). An empty range is left open: the Javadoc says NaN, the code returns 0.0.
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def R39 : (Env → Program) → Prop := WholeAndRange "sum" (nonEmpty sumL)

end Architect.Roots
