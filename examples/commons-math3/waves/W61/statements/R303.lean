/-
Root statement R303 (wave W61). Gamma.logGamma(x), digamma(x), trigamma(x) and lanczos(x) return, bit for bit (as Double.equals), the doubles the original computes (Special.lean: logGammaF, digammaF, trigammaF, lanczosF; NaN for logGamma of NaN or x ≤ 0), throw nothing; invGamma1pm1(x) and logGamma1p(x) throw exactly NumberIsTooSmallException for x < -0.5 and NumberIsTooLargeException for x > 1.5, and otherwise return invGamma1pm1F's and logGamma1pF's doubles (E5011-E5016). FastMath's exp, log and log1p inside are W60's (Expo.lean). digamma and trigamma are covered for NaN, the infinities and x ≥ -5000: below, the original's recursion (one call per unit up to 49) may run out of stack, depending on the stack size and the JIT, which the statement does not cover. The bits of a NaN result and the exception messages are open.
SKETCH: see Special.lean.
-/
import JVM
import Architect.Special

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Special

def R303 : (Env → Program) → Prop := fun Q =>
  OnG GAMMACLS "logGamma" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (logGammaF x) o) Q ∧
  OnG GAMMACLS "lanczos" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (lanczosF x) o) Q ∧
  OnG GAMMACLS "digamma" "(D)D" (fun args o => ∀ x, args = [.double x] → DigammaDomain x → RetD (digammaF x) o) Q ∧
  OnG GAMMACLS "trigamma" "(D)D" (fun args o => ∀ x, args = [.double x] → DigammaDomain x → RetD (trigammaF x) o) Q ∧
  OnG GAMMACLS "invGamma1pm1" "(D)D" (fun args o => ∀ x, args = [.double x] → ResOut (invGamma1pm1F x) o) Q ∧
  OnG GAMMACLS "logGamma1p" "(D)D" (fun args o => ∀ x, args = [.double x] → ResOut (logGamma1pF x) o) Q

end Architect.Roots
