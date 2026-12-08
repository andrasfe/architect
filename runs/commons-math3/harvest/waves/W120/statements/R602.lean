/-
Root statement R602 (wave W120). Derivatives (E8009, E8011, E8012, E8013):
polynomialDerivative() and derivative() return a new PolynomialFunction whose coefficients
are i · c[i] (i as a double) for i = 1..n-1, normalised (trim), or [0.0] for a constant;
the static differentiate(c) returns a fresh double[] of i · c[i] for i = 1..n-1 when c has
two or more coefficients, NullArgumentException (exactly) for null and NoDataException
(exactly) for an empty c. For one coefficient, the code returns {0.0} and the Javadoc says
null: both are allowed. Parametric.gradient(x, c) returns a fresh double[] of as many
entries as c: 1.0, x, x·x, ... each the previous one times x (E8011: the gradient with
respect to the parameters). The receiver and the array are left as they were. Left open:
a null c for gradient (the original throws NullPointerException).
SKETCH: see Poly.lean.
-/
import JVM
import Architect.Poly

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Poly

def R602 : (Env → Program) → Prop := fun Q =>
  OnP "polynomialDerivative" ("()" ++ PFd) (fun P h args cs rest o => RetP P args (trim (derivRaw cs)) o) Q ∧
  OnP "derivative" ("()" ++ UFd) (fun P h args cs rest o => RetP P args (trim (derivRaw cs)) o) Q ∧
  StaticP "differentiate" "([D)[D" (fun P h args o => ∀ v, args = [v] →
    CoefArr P h v (fun cs o => if cs.length = 1 then (RetDA P h args [0] o ∨ ∃ h', o = .ret .null h')
                               else RetDA P h args (derivRaw cs) o) o) Q ∧
  OnPar "gradient" "(D[D)[D" (fun P h rest o => ∀ x v cs, rest = [.double x, v] → DArr P h v cs →
    RetDA P h rest (gradC x cs.length) o) Q

end Architect.Roots
