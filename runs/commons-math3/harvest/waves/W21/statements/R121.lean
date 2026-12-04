/-
Root statement R121 (wave W21). Vector2D.add(v), subtract(v): (x ± v.x, y ± v.y); add(factor, v), subtract(factor, v): (x ± factor·v.x, y ± factor·v.y), each product rounded and then the sum (the Javadoc names no algorithm, the original computes it plainly); negate(): (-x, -y); scalarMultiply(a): (a·x, a·y) (E2006-E2011). The vectors are left as they were (Vector2D is immutable). Left open: a null v, a Vector that is not a Vector2D.
SKETCH: see V2.lean.
-/
import JVM
import Architect.V2

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3 Architect.V2

def R121 : (Env → Program) → Prop := fun Q =>
  OnV2 "add" ("(" ++ VECd ++ ")" ++ V2d) (fun P h t rest o => ∀ v u, rest = [v] → V2v P h v u →
    RetV2 P (is (t.x + u.x)) (is (t.y + u.y)) o) Q ∧
  OnV2 "subtract" ("(" ++ VECd ++ ")" ++ V2d) (fun P h t rest o => ∀ v u, rest = [v] → V2v P h v u →
    RetV2 P (is (t.x - u.x)) (is (t.y - u.y)) o) Q ∧
  OnV2 "add" ("(D" ++ VECd ++ ")" ++ V2d) (fun P h t rest o => ∀ f v u, rest = [.double f, v] → V2v P h v u →
    RetV2 P (is (t.x + f * u.x)) (is (t.y + f * u.y)) o) Q ∧
  OnV2 "subtract" ("(D" ++ VECd ++ ")" ++ V2d) (fun P h t rest o => ∀ f v u, rest = [.double f, v] → V2v P h v u →
    RetV2 P (is (t.x - f * u.x)) (is (t.y - f * u.y)) o) Q ∧
  OnV2 "negate" ("()" ++ V2d) (fun P h t rest o => RetV2 P (is (-t.x)) (is (-t.y)) o) Q ∧
  OnV2 "scalarMultiply" ("(D)" ++ V2d) (fun P h t rest o => ∀ a, rest = [.double a] →
    RetV2 P (is (a * t.x)) (is (a * t.y)) o) Q

end Architect.Roots
