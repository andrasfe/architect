/-
Root statement R120 (wave W21). Vector2D.getNorm1, getNormSq, getNormInf, getNorm and toArray: |x| + |y|; x·x + y·y (where the original loses the norm, the exact sum of the squares rounded to a double is allowed too: SqVal2); the larger of |x| and |y| (as FastMath.max: NaN when one is NaN); sqrt(x·x + y·y), or only a double that is not NaN and not below 0 where the original loses the norm (Lost2: finite components, not both zero, whose sum of squares overflows or falls below the smallest normal double); a fresh array {x, y} (E2001-E2005). The receiver is left as it was.
SKETCH: see V2.lean.
-/
import JVM
import Architect.V2

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3 Architect.V2

def R120 : (Env → Program) → Prop := fun Q =>
  OnV2 "getNorm1" "()D" (fun P h t rest o => RetD (norm12 t) o) Q ∧
  OnV2 "getNormSq" "()D" (fun P h t rest o => RetP (SqVal2 t) o) Q ∧
  OnV2 "getNormInf" "()D" (fun P h t rest o => RetD (normInf2 t) o) Q ∧
  OnV2 "getNorm" "()D" (fun P h t rest o => if Lost2 t then RetP NormLike o else RetD (JDouble.sqrt (normSq2 t)) o) Q ∧
  OnV2 "toArray" "()[D" (fun P h t rest o => RetDA P h [] [t.x, t.y] o) Q

end Architect.Roots
