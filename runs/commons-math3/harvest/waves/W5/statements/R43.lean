/-
Root statement R43 (wave W5). variance(values), variance(values, begin, length), variance(values, mean, begin, length), variance(values, mean): the same checks; NaN for an empty range, 0 for one value, else Variance'\''s corrected two-pass formula with divisor n - 1, around the given mean or the two-pass mean (E409-E412). variance(null, mean) is left open: the Javadoc says MathIllegalArgumentException, the code throws a NullPointerException.
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def VarFamily (m : String) (corrected : Bool) : (Env → Program) → Prop := fun Q =>
  WholeAndRange m (fun ys => some (varOf ys (meanL ys) corrected)) Q ∧
  StaticS m "([DDII)D" (fun P h args o => ∀ v xs mu b l, args = [v, .double mu, .int b, .int l] → ArrOpt P h v xs →
      Ranged xs b l (fun ys o => RetD (varOf ys mu corrected) o) o) Q ∧
  StaticS m "([DD)D" (fun P h args o => ∀ v xs mu, args = [v, .double mu] → ArrOpt P h v (some xs) →
      RetD (varOf xs mu corrected) o) Q

def R43 : (Env → Program) → Prop := VarFamily "variance" true

end Architect.Roots
