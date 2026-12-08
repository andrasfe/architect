/-
Root statement R300 (wave W60). FastMath.exp(x) and FastMath.expm1(x) return, bit for bit (as Double.equals), the doubles the original computes (Expo.lean: expF, expm1F; exp's Javadoc names the method: a table of exp at the integers, a table at the multiples of 1/1024 and a polynomial for the rest, E5002), throw nothing, for every double x. FastMath calls its accuracy a rough observed behaviour, not a guarantee (E5001), so the doubles are pinned, also where they miss exp's "less than 1 ULP" (near -708). Left open: where e^x - 1 overflows but exp's table product overflows first (x in the last stretch below 710), the original's expm1 reads a high-precision part its exp never wrote and returns -1.0, against its Javadoc's exp(x) - 1 (E5003); there the result may be -1.0 (the original) or +Infinity. The bits of a NaN result are open.
SKETCH: see Expo.lean.
-/
import JVM
import Architect.Expo

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo

def R300 : (Env → Program) → Prop := fun Q =>
  OnD "exp" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (expF x) o) Q ∧
  OnD "expm1" "(D)D" (fun args o => ∀ x, args = [.double x] →
    if expm1Lost x then RetAny [-1, JDouble.posInf] o else RetD (expm1F x) o) Q

end Architect.Roots
