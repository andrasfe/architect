/-
Root statement R600 (wave W120). Values of polynomials by Horner's rule (E8002, E8004,
E8010): PolynomialFunction.value(x) is horner of its coefficients at x; the static
evaluate(c, x) is horner of c at x, NullArgumentException (exactly) for a null c and
NoDataException (exactly) for an empty one (E8004); Parametric.value(x, c) is evaluate(c, x)
(E8010), with the same two exceptions. Bit for bit, as Double.equals (any NaN for a NaN
value). The receiver and the array are left as they were.
SKETCH: see Poly.lean.
-/
import JVM
import Architect.Poly

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Poly

def R600 : (Env → Program) → Prop := fun Q =>
  OnP "value" "(D)D" (fun P h args cs rest o => ∀ x, rest = [.double x] → RetD (horner cs x) o) Q ∧
  StaticP "evaluate" "([DD)D" (fun P h args o => ∀ v x, args = [v, .double x] →
    CoefArr P h v (fun cs o => RetD (horner cs x) o) o) Q ∧
  OnPar "value" "(D[D)D" (fun P h rest o => ∀ x v, rest = [.double x, v] →
    CoefArr P h v (fun cs o => RetD (horner cs x) o) o) Q

end Architect.Roots
