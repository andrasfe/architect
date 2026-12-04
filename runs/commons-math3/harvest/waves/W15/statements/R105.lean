/-
Root statement R105 (wave W15). SemiVariance.evaluate(values) and evaluate(values, start, length): the range checks of StatUtils (NullArgumentException, NotPositiveException, NumberIsTooLargeException), then the semivariance of the range against its two-pass mean, in the receiver's direction and with its bias correction (E1401, E1402, E1407). Where the Javadoc's value (the range only; values strictly below or above the mean; NaN for none, 0 for one) and the original's (the mean of the range, then the whole array; downside also taking values equal to the mean and NaN; the array's length deciding the NaN and 0 cases) differ, either is allowed; where they agree it is pinned. Arrays are left as they were. Left open: a range end past Integer.MAX_VALUE and the receiver's state.
SKETCH: see SemiV.lean.
-/
import JVM
import Architect.SemiV

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.SemiV

def meanOf (ys : List JDouble) : JDouble := if ys.isEmpty then JDouble.nan else meanL ys

def R105 : (Env → Program) → Prop := fun Q =>
  OnSemi "([D)D" (fun P h rest c u o => ∀ v xs, rest = [v] → ArrOpt P h v xs →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys =>
      Either (jsv ys (meanOf ys) u c) (osv ys (meanOf ys) u c 0 ys.length)) o) Q ∧
  OnSemi "([DII)D" (fun P h rest c u o => ∀ v xs b l, rest = [v, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys =>
      let all := xs.getD []
      Either (jsv ys (meanOf ys) u c) (osv all (meanOf ys) u c 0 all.length)) o) Q

end Architect.Roots
