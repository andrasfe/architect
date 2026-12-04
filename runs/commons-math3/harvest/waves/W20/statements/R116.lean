/-
Root statement R116 (wave W20). Vector3D.add(v), subtract(v): (x ± v.x, y ± v.y, z ± v.z); add(factor, v), subtract(factor, v): each component the accurate linear combination 1·x ± factor·v.x as the original computes it (Lin.lean: lcPairs, with LinOK: where every factor is finite but that combination is not, the exact value rounded to a double is allowed too); negate(): (-x, -y, -z); scalarMultiply(a): (a·x, a·y, a·z) (E1906-E1911). The receiver and v are left as they were (Vector3D is immutable). Left open: a null v, a Vector that is not a Vector3D.
SKETCH: see V3.lean.
-/
import JVM
import Architect.V3

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3

def R116 : (Env → Program) → Prop := fun Q =>
  OnV3 "add" ("(" ++ VECd ++ ")" ++ V3d) (fun P h t rest o => ∀ v u, rest = [v] → V3v P h v u →
    RetV3 P (is (t.x + u.x)) (is (t.y + u.y)) (is (t.z + u.z)) o) Q ∧
  OnV3 "subtract" ("(" ++ VECd ++ ")" ++ V3d) (fun P h t rest o => ∀ v u, rest = [v] → V3v P h v u →
    RetV3 P (is (t.x - u.x)) (is (t.y - u.y)) (is (t.z - u.z)) o) Q ∧
  OnV3 "add" ("(D" ++ VECd ++ ")" ++ V3d) (fun P h t rest o => ∀ f v u, rest = [.double f, v] → V3v P h v u →
    RetV3 P (LinVal [(1, t.x), (f, u.x)]) (LinVal [(1, t.y), (f, u.y)]) (LinVal [(1, t.z), (f, u.z)]) o) Q ∧
  OnV3 "subtract" ("(D" ++ VECd ++ ")" ++ V3d) (fun P h t rest o => ∀ f v u, rest = [.double f, v] → V3v P h v u →
    RetV3 P (LinVal [(1, t.x), (-f, u.x)]) (LinVal [(1, t.y), (-f, u.y)]) (LinVal [(1, t.z), (-f, u.z)]) o) Q ∧
  OnV3 "negate" ("()" ++ V3d) (fun P h t rest o => RetV3 P (is (-t.x)) (is (-t.y)) (is (-t.z)) o) Q ∧
  OnV3 "scalarMultiply" ("(D)" ++ V3d) (fun P h t rest o => ∀ a, rest = [.double a] →
    RetV3 P (is (a * t.x)) (is (a * t.y)) (is (a * t.z)) o) Q

end Architect.Roots
