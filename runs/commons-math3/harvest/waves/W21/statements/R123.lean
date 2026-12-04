/-
Root statement R123 (wave W21). With d = v - this (component by component): Vector2D.distance1(v): |d.x| + |d.y|; distance(v): sqrt(d.x² + d.y²), or only a double that is not NaN and not below 0 where the original loses that norm (Lost2 d); distanceInf(v): the larger of |d.x| and |d.y| (as FastMath.max); distanceSq(v): d.x² + d.y² (or, where the original loses that norm, the exact sum of the squares rounded: SqVal2); the static distance, distanceInf and distanceSq on (p1, p2) the same with this = p1 and v = p2 (E2014-E2020). The vectors are left as they were. Left open: a null vector, a Vector that is not a Vector2D.
SKETCH: see V2.lean.
-/
import JVM
import Architect.V2

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3 Architect.V2

def Dist2 (m : String) (stat : Bool) (f : P2 → JDouble → Prop) : (Env → Program) → Prop := fun Q =>
  OnV2 m ("(" ++ VECd ++ ")D") (fun P h t rest o => ∀ v u, rest = [v] → V2v P h v u → RetP (f (sub2 u t)) o) Q ∧
  (stat = true → StaticV2 m ("(" ++ V2d ++ V2d ++ ")D") (fun P h s t o => RetP (f (sub2 t s)) o) Q)

def R123 : (Env → Program) → Prop := fun Q =>
  Dist2 "distance1" false (fun d => is (norm12 d)) Q ∧
  Dist2 "distance" true (fun d => if Lost2 d then NormLike else is (JDouble.sqrt (normSq2 d))) Q ∧
  Dist2 "distanceInf" true (fun d => is (normInf2 d)) Q ∧
  Dist2 "distanceSq" true (fun d => SqVal2 d) Q

end Architect.Roots
