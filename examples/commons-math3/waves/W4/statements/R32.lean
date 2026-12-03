/-
Root statement R32 (wave W4). subtract(Complex), subtract(double): as add, with a - c and b - d (E303, E304).
SKETCH: see Cx.lean.
-/
import JVM
import Architect.Cx

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx

def R32 : (Env → Program) → Prop := fun Q =>
  OnC "subtract" ("(" ++ CXd ++ ")" ++ CXd) (fun P h args z rest o => ∀ v, rest = [v] →
    (v = .null → o.throwsExactly NAE) ∧ (∀ w, Cv P h v w → RetC P h args (if z.nan || w.nan then NaNC else ⟨z.re - w.re, z.im - w.im⟩) o)) Q ∧
  OnC "subtract" ("(D)" ++ CXd) (fun P h args z rest o => ∀ c, rest = [.double c] →
    RetC P h args (if z.nan || c.isNaN then NaNC else ⟨z.re - c, z.im⟩) o) Q

end Architect.Roots
