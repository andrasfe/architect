/-
Root statement R603 (wave W120). degree() is the number of stored coefficients less one
(E8003). equals(o): true exactly when o is a PolynomialFunction whose coefficients equal the
receiver's as Arrays.equals on doubles (Double.equals element by element), false for null and
for any other class; hashCode() is 31 + Arrays.hashCode of the coefficients, in int
arithmetic (Object's contract: equal polynomials share a hash). toString() is the user
oriented text E8014 describes, as the original writes it (Poly.lean: polyText, each
coefficient by Double.toString without a trailing ".0"). The receiver and the argument are
left as they were.
SKETCH: see Poly.lean.
-/
import JVM
import Architect.Poly

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Poly

def R603 : (Env → Program) → Prop := fun Q =>
  OnP "degree" "()I" (fun P h args cs rest o => RetI (cs.length - 1) o) Q ∧
  OnP "equals" "(Ljava/lang/Object;)Z" (fun P h args cs rest o => ∀ w, rest = [w] →
    (∀ ds, Pv P h w ds → RetZ (eqC cs ds) o) ∧ ((¬ ∃ ds, Pv P h w ds) → RetZ false o)) Q ∧
  OnP "hashCode" "()I" (fun P h args cs rest o => RetI (hashC cs) o) Q ∧
  OnP "toString" "()Ljava/lang/String;" (fun P h args cs rest o => ∀ t0 ws,
    coefStr P (cs.getD 0 0) t0 → (∀ i, i < cs.length → coefStr P (absD (cs.getD i 0)) (ws.getD i "")) →
    ∃ v h', o = .ret v h' ∧ Str P h' v (polyText cs t0 ws)) Q

end Architect.Roots
