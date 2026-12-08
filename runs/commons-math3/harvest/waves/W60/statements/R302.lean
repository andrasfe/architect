/-
Root statement R302 (wave W60). FastMath.pow(x, y) on two doubles, pow(d, e) on a double and an int, and pow(d, e) on a double and a long return, bit for bit (as Double.equals), the doubles the original computes (Expo.lean: powD, powL), throw nothing, for all arguments (E5001, E5008, E5009, E5010): the special values in the original's order (y zero, y of magnitude at least 2^63 or not a number, x of magnitude 1, a zero, infinite or negative x with a non-integral y), an integral y below 2^63 as the long power, and otherwise exp(y·ln x) with ln x and the product in two parts; the long power by square and multiply on doubles split in two halves (the reciprocal first for a negative exponent, Long.MIN_VALUE read as 2^63), with the original's repair where an intermediate overflowed. The bits of a NaN result are open.
SKETCH: see Expo.lean.
-/
import JVM
import Architect.Expo

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo

def R302 : (Env → Program) → Prop := fun Q =>
  OnD "pow" "(DD)D" (fun args o => ∀ x y, args = [.double x, .double y] → RetD (powD x y) o) Q ∧
  OnD "pow" "(DI)D" (fun args o => ∀ d e, args = [.double d, .int e] → RetD (powL d e) o) Q ∧
  OnD "pow" "(DJ)D" (fun args o => ∀ d e, args = [.double d, .long e] → RetD (powL d e) o) Q

end Architect.Roots
