/-
Root statement R35 (wave W4). negate: NaN for a NaN part, else (-a, -b); conjugate: NaN for a NaN part, else (a, -b) (E310, E311).
SKETCH: see Cx.lean.
-/
import JVM
import Architect.Cx

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx

def R35 : (Env → Program) → Prop := fun Q =>
  OnC "negate" ("()" ++ CXd) (fun P h args z _ o => RetC P h args (if z.nan then NaNC else ⟨-z.re, -z.im⟩) o) Q ∧
  OnC "conjugate" ("()" ++ CXd) (fun P h args z _ o => RetC P h args (if z.nan then NaNC else ⟨z.re, -z.im⟩) o) Q

end Architect.Roots
