/-
Root statement R310 (wave W63). FastMath.asin(x) and acos(x) return, for every double x, bit
for bit (as Double.equals), the doubles the original computes (Trig.lean: asinF, acosF): NaN
for NaN and |x| > 1, ±π/2 and the signed zero at ±1 and 0 as the original writes them, else
atan of x / sqrt(1 - x²) (asin) or sqrt(1 - x²) / x (acos) with the double-double corrections
(E5034, E5040, E5041). Nothing is thrown. The bits of a NaN result are open.
SKETCH: see Trig.lean.
-/
import JVM
import Architect.Trig

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Trig

def R310 : (Env → Program) → Prop := fun Q =>
  OnD "asin" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (asinF x) o) Q ∧
  OnD "acos" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (acosF x) o) Q

end Architect.Roots
