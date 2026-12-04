/-
Root statement R118 (wave W20). With d = v - this (component by component): Vector3D.distance1(v): |d.x| + |d.y| + |d.z|; distance(v): sqrt(d.x² + d.y² + d.z²), or only a double that is not NaN and not below 0 where the original loses that norm (Lost d); distanceInf(v): the largest of |d.x|, |d.y|, |d.z| (as FastMath.max); distanceSq(v): d.x² + d.y² + d.z² (or, where the original loses that norm, the exact sum of the squares rounded: SqVal); the static forms on (v1, v2) the same with this = v1 and v = v2 (E1916-E1919). The vectors are left as they were. Left open: a null vector, a Vector that is not a Vector3D.
SKETCH: see V3.lean.
-/
import JVM
import Architect.V3

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3

def Dist (m : String) (f : T → Option (JDouble → Prop)) : (Env → Program) → Prop := fun Q =>
  OnV3 m ("(" ++ VECd ++ ")D") (fun P h t rest o => ∀ v u, rest = [v] → V3v P h v u → ∀ p, f (sub u t) = some p → RetP p o) Q ∧
  StaticV3 m ("(" ++ V3d ++ V3d ++ ")D") (fun P h s t o => ∀ p, f (sub t s) = some p → RetP p o) Q

def R118 : (Env → Program) → Prop := fun Q =>
  Dist "distance1" (fun d => some (is (norm1T d))) Q ∧
  Dist "distance" (fun d => some (if Lost d then NormLike else is (JDouble.sqrt (normSqT d)))) Q ∧
  Dist "distanceInf" (fun d => some (is (normInfT d))) Q ∧
  Dist "distanceSq" (fun d => some (SqVal d)) Q

end Architect.Roots
