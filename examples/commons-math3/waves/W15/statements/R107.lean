/-
Root statement R107 (wave W15). SemiVariance.evaluate(values, cutoff, direction, corrected, start, length): the range checks of StatUtils (NullArgumentException, NotPositiveException, NumberIsTooLargeException), then the semivariance of the range against the cutoff in the given direction, over length - 1 when corrected and length otherwise (E1406, E1407). Where the Javadoc's value (the range only; values strictly below or above the cutoff; NaN for none, 0 for one) and the original's (the elements start .. length - 1; downside also taking values equal to the cutoff, and NaN; the array's length deciding the NaN and 0 cases) differ, either is allowed. Arrays are left as they were. Left open: a range end past Integer.MAX_VALUE, a null direction once the array and the range have passed their checks, and the receiver's state.
SKETCH: see SemiV.lean.
-/
import JVM
import Architect.SemiV

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.SemiV

def R107 : (Env → Program) → Prop :=
  OnSemi ("([DD" ++ DIRD ++ "ZII)D") (fun P h rest _ _ o => ∀ v xs m d c b l,
    rest = [v, .double m, d, .bool c, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys o => ∀ up, DirOf P h d up → let all := xs.getD []
      Either (jsv ys m up c) (osv all m up c b.toNat l.toNat) o) o)

end Architect.Roots
