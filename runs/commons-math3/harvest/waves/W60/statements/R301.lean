/-
Root statement R301 (wave W60). FastMath.log(x), log1p(x) and log10(x) return, bit for bit (as Double.equals), the doubles the original computes (Expo.lean: logF, log1pF, log10F: a table of ln at the multiples of 1/1024 in [1, 2), the exponent times ln 2 in two parts, a polynomial for the rest, and a separate polynomial near 1), throw nothing, for every double x (E5001, E5004, E5005, E5006). FastMath.log(base, x) returns log(x) / log(base) as the original computes it (logBaseF), except where its Javadoc says otherwise (E5007): with base 0 and x positive it may return 0 of either sign (the Javadoc's 0) or the original's value (a zero, or NaN for an infinite x), and with base positive and x 0 it may return -Infinity (the Javadoc's) or the original's value (+Infinity for a base below 1, NaN for an infinite base). The Javadoc's NaN for a negative argument and for two zeros is what the original returns, and pinned. The bits of a NaN result are open.
SKETCH: see Expo.lean.
-/
import JVM
import Architect.Expo

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo

def R301 : (Env → Program) → Prop := fun Q =>
  OnD "log" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (logF x) o) Q ∧
  OnD "log1p" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (log1pF x) o) Q ∧
  OnD "log10" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (log10F x) o) Q ∧
  OnD "log" "(DD)D" (fun args o => ∀ b x, args = [.double b, .double x] →
    if jeq b 0 && jlt 0 x then RetAny [0, -0, logBaseF b x] o
    else if jlt 0 b && jeq x 0 then RetAny [NEGINF, logBaseF b x] o
    else RetD (logBaseF b x) o) Q

end Architect.Roots
