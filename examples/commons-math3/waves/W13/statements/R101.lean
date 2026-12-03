/-
Root statement R101 (wave W13). SumOfSquares.evaluate(values) and evaluate(values, begin, length): the range checks of StatUtils, otherwise the sum of the squares of the range from 0, left to right, so 0 for an empty whole array (E1201, E1205, E1207: the class Javadoc says 0 for no values). Arrays are left as they were. Left open: an empty range in evaluate(values, begin, length) (its Javadoc says both NaN and 0; the original returns 0), a range end past Integer.MAX_VALUE, and the receiver's state.
SKETCH: see Sums.lean.
-/
import JVM
import Architect.Sums

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums

def R101 : (Env → Program) → Prop := Folds SUMSQ sumSqL (nonEmpty sumSqL)

end Architect.Roots
