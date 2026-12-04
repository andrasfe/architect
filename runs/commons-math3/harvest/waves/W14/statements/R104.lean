/-
Root statement R104 (wave W14). Min.evaluate(values) and evaluate(values, begin, length): the range checks of StatUtils (NullArgumentException, NotPositiveException, NumberIsTooLargeException), NaN for an empty range, otherwise the smallest value of the range as Min folds it: from the first element, skipping NaN (so NaN only when every value is NaN), the running value replaced by each later value it is not strictly below, so a tie between 0.0 and -0.0 goes to the later one (E1301, E1303). In evaluate(values), whose inherited Javadoc describes clear, increment and getResult (E1301), a tie between 0.0 and -0.0 may go either way: the result is the fold's or the increment path's (from NaN, a value replaces the running one when it is strictly smaller or the running one is NaN). Arrays are left as they were. Left open: that tie in evaluate(values), a range end past Integer.MAX_VALUE and the receiver's state.
SKETCH: see Ext.lean.
-/
import JVM
import Architect.Ext

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.Ext

def R104 : (Env → Program) → Prop := Extreme MIN minL (incL (fun d r => dlt d r))

end Architect.Roots
