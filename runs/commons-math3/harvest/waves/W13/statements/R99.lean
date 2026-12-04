/-
Root statement R99 (wave W13). Sum.evaluate(values) and evaluate(values, begin, length): the range checks of StatUtils (NullArgumentException, NotPositiveException, NumberIsTooLargeException), otherwise the sum of the range from 0, left to right, so 0 for an empty range (E1201, E1202). Arrays are left as they were. Left open: a range end past Integer.MAX_VALUE and the receiver's state.
SKETCH: see Sums.lean.
-/
import JVM
import Architect.Sums

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums

def R99 : (Env → Program) → Prop := Folds SUM sumL (fun ys => some (sumL ys))

end Architect.Roots
