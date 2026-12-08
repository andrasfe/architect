/-
Root statement R304 (wave W61). Gamma.regularizedGammaP(a, x[, epsilon, maxIterations]) and regularizedGammaQ(a, x[, epsilon, maxIterations]) behave as the original computes them (Special.lean: gammaPF, gammaQF; the two-argument forms with epsilon 10e-15 and Integer.MAX_VALUE iterations): NaN for a NaN argument, a ≤ 0 or x < 0; P = 0 and Q = 1 at x = 0; P by its series for x < a + 1 and as 1 - Q otherwise, Q by ContinuedFraction's modified Lentz loop for x ≥ a + 1 and as 1 - P otherwise, bit for bit (as Double.equals), with W60's exp and log; exactly MaxCountExceededException where the series or the fraction reaches maxIterations, as the Javadoc says (E5017-E5020). Left open: where the continued fraction becomes infinite or NaN (x = +Infinity, or a and x both huge), the original throws ConvergenceException, which the Javadoc does not mention; there the result may be that exception or any double in [0, 1] (the true P(a, +Infinity) = 1, Q = 0). The bits of a NaN result and the exception messages are open.
SKETCH: see Special.lean.
-/
import JVM
import Architect.Special

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Special

def R304 : (Env → Program) → Prop := fun Q =>
  OnG GAMMACLS "regularizedGammaP" "(DD)D" (fun args o => ∀ a x, args = [.double a, .double x] →
    ResOrUnit (gammaPF a x DEFAULT_EPS MAXINT) o) Q ∧
  OnG GAMMACLS "regularizedGammaQ" "(DD)D" (fun args o => ∀ a x, args = [.double a, .double x] →
    ResOrUnit (gammaQF a x DEFAULT_EPS MAXINT) o) Q ∧
  OnG GAMMACLS "regularizedGammaP" "(DDDI)D" (fun args o => ∀ a x e m, args = [.double a, .double x, .double e, .int m] →
    ResOrUnit (gammaPF a x e m) o) Q ∧
  OnG GAMMACLS "regularizedGammaQ" "(DDDI)D" (fun args o => ∀ a x e m, args = [.double a, .double x, .double e, .int m] →
    ResOrUnit (gammaQF a x e m) o) Q

end Architect.Roots
