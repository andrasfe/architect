/-
Root statement R604 (wave W121). Values of Newton-form polynomials (E8101-E8104): the
static evaluate(a, c, z) checks its arrays as verifyInputArray does (Newton.lean: Checked:
NullArgumentException, NoDataException, DimensionMismatchException, each exactly, in the
original's order) and returns the nested product (nested) bit for bit, as Double.equals
(any NaN for a NaN value); verifyInputArray(a, c) returns normally when the checks pass;
value(z) on a receiver is evaluate of its coefficients and centers at z. The arrays and the
receiver are left as they were.
SKETCH: see Newton.lean.
-/
import JVM
import Architect.Newton

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Newton

def R604 : (Env → Program) → Prop := fun Q =>
  StaticN "evaluate" "([D[DD)D" (fun P h args o => ∀ va vc z, args = [va, vc, .double z] →
    Checked P h va vc (fun as cs o => RetD (nested as cs z) o) o) Q ∧
  StaticN "verifyInputArray" "([D[D)V" (fun P h args o => ∀ va vc, args = [va, vc] →
    Checked P h va vc (fun _ _ o => ∃ h', o = .ret .void h') o) Q ∧
  OnN "value" "(D)D" (fun P h args as cs rest o => ∀ z, rest = [.double z] → RetD (nested as cs z) o) Q

end Architect.Roots
