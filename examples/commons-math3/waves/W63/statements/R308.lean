/-
Root statement R308 (wave W63). FastMath.sin(x), cos(x) and tan(x) return, for every double
x, bit for bit (as Double.equals), the doubles the original computes (Trig.lean: sinF, cosF,
tanF): NaN for NaN and the infinities, a signed zero kept by sin and tan, Cody and Waite's
reduction up to 3294198 and Payne and Hanek's above, the first-quadrant tables and polynomials
(E5034-E5037). The Javadoc promises only sin(x), cos(x), tan(x) and, for the class, a rough
0.5 ulp that is "not a guarantee", so the doubles are pinned. Nothing is thrown. The bits of
a NaN result are open.
SKETCH: see Trig.lean.
-/
import JVM
import Architect.Trig

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Trig

def R308 : (Env → Program) → Prop := fun Q =>
  OnD "sin" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (sinF x) o) Q ∧
  OnD "cos" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (cosF x) o) Q ∧
  OnD "tan" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (tanF x) o) Q

end Architect.Roots
