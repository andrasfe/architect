/-
Root statement R97 (wave W12). Variance.evaluate(values), evaluate(values, begin, length), evaluate(values, mean) and evaluate(values, mean, begin, length): the range checks of StatUtils, NaN for an empty range, 0 for one value, otherwise the corrected two-pass variance around the range's two-pass mean (or the given mean), divisor n - 1 when the receiver is bias-corrected and n otherwise (E1105-E1108). Arrays are left as they were. Left open: a range end past Integer.MAX_VALUE, a null values array in evaluate(values, mean), and the receiver's state (the Javadoc says it is unchanged; the original clears it).
SKETCH: see Mom.lean.
-/
import JVM
import Architect.Mom

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom

def R97 : (Env → Program) → Prop := fun Q =>
  OnStat VAR "([D)D" (fun P h rest c o => ∀ v xs, rest = [v] → ArrOpt P h v xs →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys => RetD (varOf ys (meanL ys) c)) o) Q ∧
  OnStat VAR "([DII)D" (fun P h rest c o => ∀ v xs b l, rest = [v, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys => RetD (varOf ys (meanL ys) c)) o) Q ∧
  OnStat VAR "([DD)D" (fun P h rest c o => ∀ v xs m, rest = [v, .double m] → ArrOpt P h v xs → xs.isSome →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys => RetD (varOf ys m c)) o) Q ∧
  OnStat VAR "([DDII)D" (fun P h rest c o => ∀ v xs m b l, rest = [v, .double m, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys => RetD (varOf ys m c)) o) Q

end Architect.Roots
