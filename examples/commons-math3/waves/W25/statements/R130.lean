/-
Root statement R130 (wave W25). StandardDeviation.evaluate(values), evaluate(values, begin, length), evaluate(values, mean) and evaluate(values, mean, begin, length): the range checks of StatUtils, NaN for an empty range, 0 for one value, otherwise the square root of the corrected two-pass variance around the range's two-pass mean (or the given mean), divisor n - 1 when the receiver is bias-corrected and n otherwise; that is, the square root of what Variance gives on the same arguments (E2401-E2405), on a receiver of class StandardDeviation (any constructor). Arrays are left as they were. Left open, as for Variance (R97): a range end past Integer.MAX_VALUE, a null values array in evaluate(values, mean), the receiver's state, the bits of a NaN result.
SKETCH: see Sd.lean.
-/
import JVM
import Architect.Sd

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sd

def R130 : (Env → Program) → Prop := fun Q =>
  OnSd "([D)D" (fun P h rest c o => ∀ v xs, rest = [v] → ArrOpt P h v xs →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys => RetD (sdOf ys (meanL ys) c)) o) Q ∧
  OnSd "([DII)D" (fun P h rest c o => ∀ v xs b l, rest = [v, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys => RetD (sdOf ys (meanL ys) c)) o) Q ∧
  OnSd "([DD)D" (fun P h rest c o => ∀ v xs m, rest = [v, .double m] → ArrOpt P h v xs → xs.isSome →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys => RetD (sdOf ys m c)) o) Q ∧
  OnSd "([DDII)D" (fun P h rest c o => ∀ v xs m b l, rest = [v, .double m, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys => RetD (sdOf ys m c)) o) Q

end Architect.Roots
