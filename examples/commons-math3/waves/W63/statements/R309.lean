/-
Root statement R309 (wave W63). FastMath.atan(x) and atan2(y, x) return, for every double
argument, bit for bit (as Double.equals), the doubles the original computes (Trig.lean: atanF,
atan2F): atan by the table of tan at the eighths and a polynomial, ±π/2 beyond 1.633e16;
atan2 with the special cases of zeros, infinities and NaN as the original orders them, else
atan of y / x split as a double-double, reflected into the left half-plane for x < 0
(E5034, E5038, E5039). The Javadoc's range [-π, π] held on all 5 million fuzzed calls. Nothing is thrown.
The bits of a NaN result are open.
SKETCH: see Trig.lean.
-/
import JVM
import Architect.Trig

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Trig

def R309 : (Env → Program) → Prop := fun Q =>
  OnD "atan" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (atanF x) o) Q ∧
  OnD "atan2" "(DD)D" (fun args o => ∀ y x, args = [.double y, .double x] → RetD (atan2F y x) o) Q

end Architect.Roots
