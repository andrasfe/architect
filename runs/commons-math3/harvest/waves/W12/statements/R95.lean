/-
Root statement R95 (wave W12). Mean.evaluate(values) and evaluate(values, begin, length): the range checks of StatUtils (NullArgumentException, NotPositiveException, NumberIsTooLargeException), NaN for an empty range, otherwise the two-pass mean of the range (E1101, E1102). Arrays are left as they were. Left open: a range end past Integer.MAX_VALUE and the receiver's state.
SKETCH: see Mom.lean.
-/
import JVM
import Architect.Mom

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom

def meanOr (ys : List JDouble) : JDouble := if ys.isEmpty then JDouble.nan else meanL ys

def R95 : (Env → Program) → Prop := fun Q =>
  OnStat MEAN "([D)D" (fun P h rest _ o => ∀ v xs, rest = [v] → ArrOpt P h v xs →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys => RetD (meanOr ys)) o) Q ∧
  OnStat MEAN "([DII)D" (fun P h rest _ o => ∀ v xs b l, rest = [v, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys => RetD (meanOr ys)) o) Q

end Architect.Roots
