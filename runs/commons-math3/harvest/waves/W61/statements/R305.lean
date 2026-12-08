/-
Root statement R305 (wave W61). Erf.erf(x), erfc(x), erf(x1, x2), erfInv(x) and erfcInv(x) behave as the original computes them (Special.lean: erfF, erfcF, erf2F, erfInvF, erfcInvF): erf and erfc through the regularized gamma functions with epsilon 1.0e-15 and 10000 iterations, ±1 (erf) and 0 or 2 (erfc) beyond |x| > 40, erf(x1, x2) through erf or erfc around X_CRIT, erfInv by Giles's three polynomials (+Infinity times x where the logarithm is infinite), erfcInv(x) as erfInv(1 - x), bit for bit (as Double.equals) (E5021-E5026). The bounds the Javadoc states (erf in [-1, 1], erfc in [0, 2]) hold for these doubles. The bits of a NaN result are open.
SKETCH: see Special.lean.
-/
import JVM
import Architect.Special

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Special

def R305 : (Env → Program) → Prop := fun Q =>
  OnG ERFCLS "erf" "(D)D" (fun args o => ∀ x, args = [.double x] → ResOut (erfF x) o) Q ∧
  OnG ERFCLS "erfc" "(D)D" (fun args o => ∀ x, args = [.double x] → ResOut (erfcF x) o) Q ∧
  OnG ERFCLS "erf" "(DD)D" (fun args o => ∀ x1 x2, args = [.double x1, .double x2] → ResOut (erf2F x1 x2) o) Q ∧
  OnG ERFCLS "erfInv" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (erfInvF x) o) Q ∧
  OnG ERFCLS "erfcInv" "(D)D" (fun args o => ∀ x, args = [.double x] → RetD (erfcInvF x) o) Q

end Architect.Roots
