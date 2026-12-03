/-
Root statement R31 (wave W4). add(Complex), add(double): NaN when either operand has a NaN part, else (a + c, b + d) by Double arithmetic; NullArgumentException for null (E301, E302).
SKETCH: see Cx.lean.
-/
import JVM
import Architect.Cx

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx

def R31 : (Env → Program) → Prop := fun Q =>
  OnC "add" ("(" ++ CXd ++ ")" ++ CXd) (fun P h args z rest o => ∀ v, rest = [v] →
    (v = .null → o.throwsExactly NAE) ∧ (∀ w, Cv P h v w → RetC P h args (if z.nan || w.nan then NaNC else ⟨z.re + w.re, z.im + w.im⟩) o)) Q ∧
  OnC "add" ("(D)" ++ CXd) (fun P h args z rest o => ∀ c, rest = [.double c] →
    RetC P h args (if z.nan || c.isNaN then NaNC else ⟨z.re + c, z.im⟩) o) Q

end Architect.Roots
