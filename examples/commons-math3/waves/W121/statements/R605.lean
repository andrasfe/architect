/-
Root statement R605 (wave W121). The parts of a Newton-form polynomial (E8105-E8108):
degree() is the number of centers; getNewtonCoefficients() and getCenters() return fresh
copies of the arrays the polynomial was built with; getCoefficients() returns a fresh array
of the ordinary coefficients, constant term first, as the original computes them
(Newton.lean: normalC), bit for bit as Double.equals, on every call. The receiver keeps its
coefficients and centers.
SKETCH: see Newton.lean.
-/
import JVM
import Architect.Newton

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Newton

def R605 : (Env → Program) → Prop := fun Q =>
  OnN "degree" "()I" (fun P h args as cs rest o => RetI cs.length o) Q ∧
  OnN "getNewtonCoefficients" "()[D" (fun P h args as cs rest o => RetDA P h args as o) Q ∧
  OnN "getCenters" "()[D" (fun P h args as cs rest o => RetDA P h args cs o) Q ∧
  OnN "getCoefficients" "()[D" (fun P h args as cs rest o => RetDA P h args (normalC as cs) o) Q

end Architect.Roots
