/-
Root statement R115 (wave W20). Vector3D.getNorm1, getNormSq, getNormInf, getNorm and toArray: |x| + |y| + |z|; x·x + y·y + z·z (where the original loses the norm, the exact sum of the squares rounded to a double is allowed too: SqVal); the largest of |x|, |y|, |z| (as FastMath.max: NaN when one is NaN); sqrt(x·x + y·y + z·z), or only a double that is not NaN and not below 0 where the original loses the norm (Lost: finite components, not all zero, whose sum of squares overflows or falls below the smallest normal double); a fresh array {x, y, z} (E1901-E1905). The receiver is left as it was.
SKETCH: see V3.lean.
-/
import JVM
import Architect.V3

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3

def R115 : (Env → Program) → Prop := fun Q =>
  OnV3 "getNorm1" "()D" (fun P h t rest o => RetD (norm1T t) o) Q ∧
  OnV3 "getNormSq" "()D" (fun P h t rest o => RetP (SqVal t) o) Q ∧
  OnV3 "getNormInf" "()D" (fun P h t rest o => RetD (normInfT t) o) Q ∧
  OnV3 "getNorm" "()D" (fun P h t rest o => if Lost t then RetP NormLike o else RetD (JDouble.sqrt (normSqT t)) o) Q ∧
  OnV3 "toArray" "()[D" (fun P h t rest o => RetDA P h [] [t.x, t.y, t.z] o) Q

end Architect.Roots
