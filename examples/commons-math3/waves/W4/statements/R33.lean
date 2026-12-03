/-
Root statement R33 (wave W4). multiply(Complex), multiply(int), multiply(double): NaN when an operand has a NaN part; else INF when a part is infinite (whatever the signs); else the definitional formula (ac - bd, ad + bc) by Double arithmetic (E305–E307).
SKETCH: see Cx.lean.
-/
import JVM
import Architect.Cx

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx

def mulC (z w : C) : C :=
  if z.nan || w.nan then NaNC
  else if z.re.isInf || z.im.isInf || w.re.isInf || w.im.isInf then INFC
  else ⟨z.re * w.re - z.im * w.im, z.re * w.im + z.im * w.re⟩

def R33 : (Env → Program) → Prop := fun Q =>
  OnC "multiply" ("(" ++ CXd ++ ")" ++ CXd) (fun P h args z rest o => ∀ v, rest = [v] →
    (v = .null → o.throwsExactly NAE) ∧ (∀ w, Cv P h v w → RetC P h args (mulC z w) o)) Q ∧
  OnC "multiply" ("(I)" ++ CXd) (fun P h args z rest o => ∀ k, rest = [.int k] →
    RetC P h args (if z.nan then NaNC else if z.re.isInf || z.im.isInf then INFC else ⟨z.re * JDouble.ofInt k, z.im * JDouble.ofInt k⟩) o) Q ∧
  OnC "multiply" ("(D)" ++ CXd) (fun P h args z rest o => ∀ c, rest = [.double c] →
    RetC P h args (if z.nan || c.isNaN then NaNC else if z.re.isInf || z.im.isInf || c.isInf then INFC else ⟨z.re * c, z.im * c⟩) o) Q

end Architect.Roots
