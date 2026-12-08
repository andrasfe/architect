/-
Root statement R306 (wave W62). Beta.logBeta(p, q) and the deprecated logBeta(a, b, epsilon,
maxIterations), which ignores its last two arguments, return, bit for bit (as Double.equals),
the double the original computes (BetaFn.lean: logBetaF): NaN for a NaN argument or one ≤ 0,
otherwise NSWC's DBETLN as the Javadoc names it, with the original's own variant
log(Γ(a)·Γ(b) / Γ(a + b)) for a < 1 and b < 10, and W61's logGamma and W60's log and log1p
inside (E5027-E5029). Nothing is thrown. The bits of a NaN result are open.
SKETCH: see BetaFn.lean.
-/
import JVM
import Architect.BetaFn

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Special Architect.BetaFn

def R306 : (Env → Program) → Prop := fun Q =>
  OnB "logBeta" "(DD)D" (fun args o => ∀ p q, args = [.double p, .double q] → RetD (logBetaF p q) o) Q ∧
  OnB "logBeta" "(DDDI)D" (fun args o => ∀ p q e m, args = [.double p, .double q, .double e, .int m] →
    RetD (logBetaF p q) o) Q

end Architect.Roots
