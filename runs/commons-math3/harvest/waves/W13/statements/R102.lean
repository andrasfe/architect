/-
Root statement R102 (wave W13). Product.evaluate(values) and evaluate(values, begin, length): the range checks of StatUtils, otherwise the product of the range from 1, left to right, so 1 for an empty whole array (E1201, E1206, E1208: the class Javadoc says 1 for no values). Arrays are left as they were. Left open: an empty range in evaluate(values, begin, length) (its Javadoc says both NaN and 1; the original returns 1), a range end past Integer.MAX_VALUE, and the receiver's state.
SKETCH: see Sums.lean.
-/
import JVM
import Architect.Sums

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums

def R102 : (Env → Program) → Prop := Folds PROD prodL (nonEmpty prodL)

end Architect.Roots
