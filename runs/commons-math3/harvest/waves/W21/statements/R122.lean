/-
Root statement R122 (wave W21). Vector2D.dotProduct(v): the accurate linear combination x·v.x + y·v.y as the original computes it (Lin.lean: lcPairs); crossProduct(p1, p2), with this = p3: the accurate combination (p2.x - p1.x)·(p3.y - p1.y) - (p3.x - p1.x)·(p2.y - p1.y), each difference rounded first as the original computes it, or, where the points are finite, the Javadoc's formula computed exactly and rounded to a double (the two differ where a difference rounds or overflows: (MAX, 1), (-MAX, 1), (0, 1) gives NaN in the original, 0 exactly). Where every factor is finite but a combination is not, the exact value rounded to a double is allowed too (LinVal) (E2012-E2013). The vectors are left as they were. Left open: a null vector, a Vector that is not a Vector2D.
SKETCH: see V2.lean.
-/
import JVM
import Architect.V2

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3 Architect.V2

def cross2 (p3 p1 p2 : P2) : JDouble → Prop := fun r =>
  LinVal [(p2.x - p1.x, p3.y - p1.y), (-(p3.x - p1.x), p2.y - p1.y)] r ∨
  ((finite2 p1 && finite2 p2 && finite2 p3) = true ∧ sameD r (exactCross p3 p1 p2))

def R122 : (Env → Program) → Prop := fun Q =>
  OnV2 "dotProduct" ("(" ++ VECd ++ ")D") (fun P h t rest o => ∀ v u, rest = [v] → V2v P h v u →
    RetP (LinVal [(t.x, u.x), (t.y, u.y)]) o) Q ∧
  OnV2 "crossProduct" ("(" ++ V2d ++ V2d ++ ")D") (fun P h t rest o => ∀ a b s u, rest = [a, b] → V2v P h a s → V2v P h b u →
    RetP (cross2 t s u) o) Q

end Architect.Roots
