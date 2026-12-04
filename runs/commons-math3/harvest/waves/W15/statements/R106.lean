/-
Root statement R106 (wave W15). SemiVariance.evaluate(values, direction), evaluate(values, cutoff) and evaluate(values, cutoff, direction) on the whole array: NullArgumentException for a null array in evaluate(values, direction), then the semivariance against the array's two-pass mean or the given cutoff, in the given direction or the receiver's, with the receiver's bias correction (E1403-E1405, E1407). Where the Javadoc's value (values strictly below or above the cutoff) and the original's (downside also taking values equal to the cutoff, and NaN) differ, either is allowed. Arrays are left as they were. Left open: a null array in the forms with a cutoff (the Javadoc says MathIllegalArgumentException, the original throws NullPointerException), a null direction once the array is not null, and the receiver's state.
SKETCH: see SemiV.lean.
-/
import JVM
import Architect.SemiV

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.SemiV

def wholeSemi (ys : List JDouble) (m : JDouble) (up c : Bool) (o : Outcome) : Prop :=
  Either (jsv ys m up c) (osv ys m up c 0 ys.length) o

def R106 : (Env → Program) → Prop := fun Q =>
  OnSemi ("([D" ++ DIRD ++ ")D") (fun P h rest c _ o => ∀ v xs d, rest = [v, d] → ArrOpt P h v xs →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys o => ∀ up, DirOf P h d up → wholeSemi ys (meanOf ys) up c o) o) Q ∧
  OnSemi "([DD)D" (fun P h rest c u o => ∀ v ys m, rest = [v, .double m] → DArr P h v ys → wholeSemi ys m u c o) Q ∧
  OnSemi ("([DD" ++ DIRD ++ ")D") (fun P h rest c _ o => ∀ v ys m d up, rest = [v, .double m, d] → DArr P h v ys →
    DirOf P h d up → wholeSemi ys m up c o) Q

end Architect.Roots
