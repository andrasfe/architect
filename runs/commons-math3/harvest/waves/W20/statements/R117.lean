/-
Root statement R117 (wave W20). Vector3D.dotProduct(v) and the static dotProduct(v1, v2): the accurate linear combination x·v.x + y·v.y + z·v.z as the original computes it (Lin.lean: lcPairs, the Javadoc's "specific multiplication and addition algorithms"); crossProduct(v) and the static crossProduct(v1, v2): (y·v.z - z·v.y, z·v.x - x·v.z, x·v.y - y·v.x), each component the accurate combination of its two products. Where every factor is finite but a combination is not, the exact value rounded to a double is allowed too (LinVal) (E1912-E1915). The vectors are left as they were. Left open: a null vector, a Vector that is not a Vector3D.
SKETCH: see V3.lean.
-/
import JVM
import Architect.V3

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3

def dotV (t u : T) : JDouble → Prop := LinVal [(t.x, u.x), (t.y, u.y), (t.z, u.z)]

def crossV (P : Program) (t u : T) : Outcome → Prop :=
  RetV3 P (LinVal [(t.y, u.z), (-t.z, u.y)]) (LinVal [(t.z, u.x), (-t.x, u.z)]) (LinVal [(t.x, u.y), (-t.y, u.x)])

def R117 : (Env → Program) → Prop := fun Q =>
  OnV3 "dotProduct" ("(" ++ VECd ++ ")D") (fun P h t rest o => ∀ v u, rest = [v] → V3v P h v u → RetP (dotV t u) o) Q ∧
  OnV3 "crossProduct" ("(" ++ VECd ++ ")" ++ V3d) (fun P h t rest o => ∀ v u, rest = [v] → V3v P h v u → crossV P t u o) Q ∧
  StaticV3 "dotProduct" ("(" ++ V3d ++ V3d ++ ")D") (fun P h s t o => RetP (dotV s t) o) Q ∧
  StaticV3 "crossProduct" ("(" ++ V3d ++ V3d ++ ")" ++ V3d) (fun P h s t o => crossV P s t o) Q

end Architect.Roots
