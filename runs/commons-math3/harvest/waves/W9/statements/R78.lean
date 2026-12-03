/-
Root statement R78 (wave W9). Precision.equals(x, y, eps): true iff no double lies strictly between x and y or |y - x| <= eps, false if either is NaN (E803); equalsIncludingNaN(x, y, eps) is also true when both are NaN (E807).
SKETCH: see Cmp.lean.
-/
import JVM
import Architect.Cmp

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp

def R78 : (Env → Program) → Prop := fun Q =>
  StaticC PR "equals" "(DDD)Z" (fun args o => ∀ x y e, args = [.double x, .double y, .double e] →
    RetZ (withinUlps x y 1 || absWithin x y e) o) Q ∧
  StaticC PR "equalsIncludingNaN" "(DDD)Z" (fun args o => ∀ x y e, args = [.double x, .double y, .double e] →
    RetZ ((x.isNaN && y.isNaN) || withinUlps x y 1 || absWithin x y e) o) Q

end Architect.Roots
