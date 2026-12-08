/-
Root statement R601 (wave W120). Arithmetic of polynomials (E8005-E8008): add(p) and
subtract(p) term by term (the longer polynomial's extra terms copied, negated for subtract),
negate() each coefficient negated, multiply(p) each coefficient of the product as the
original sums it (Poly.lean: mulAt, from 0.0 in increasing index of the receiver's factor);
each result is a new PolynomialFunction normalised as the constructor does it (trim). The
receiver and p are left as they were. Left open: a null p (the original throws
NullPointerException).
SKETCH: see Poly.lean.
-/
import JVM
import Architect.Poly

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Poly

def R601 : (Env → Program) → Prop := fun Q =>
  OnP "add" ("(" ++ PFd ++ ")" ++ PFd) (fun P h args cs rest o => ∀ p ds, rest = [p] → Pv P h p ds → RetP P args (addC cs ds) o) Q ∧
  OnP "subtract" ("(" ++ PFd ++ ")" ++ PFd) (fun P h args cs rest o => ∀ p ds, rest = [p] → Pv P h p ds → RetP P args (subC cs ds) o) Q ∧
  OnP "negate" ("()" ++ PFd) (fun P h args cs rest o => RetP P args (negC cs) o) Q ∧
  OnP "multiply" ("(" ++ PFd ++ ")" ++ PFd) (fun P h args cs rest o => ∀ p ds, rest = [p] → Pv P h p ds → RetP P args (polyMulC cs ds) o) Q

end Architect.Roots
