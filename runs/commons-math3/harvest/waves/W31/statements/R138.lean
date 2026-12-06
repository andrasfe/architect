/-
Root statement R138 (wave W31). Precision.equals(x, y, eps) on floats: true iff no float lies
strictly between x and y or |y - x| <= eps in float arithmetic, false if either is NaN
(E3003); equalsIncludingNaN(x, y, eps) is also true when both are NaN (E3004).
SKETCH: see Flt.lean.
-/
import JVM
import Architect.Flt

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp Architect.Flt

def R138 : (Env → Program) → Prop := fun Q =>
  StaticC PR "equals" "(FFF)Z" (fun args o => ∀ x y e, args = [.float x, .float y, .float e] →
    RetZ (withinUlpsF x y 1 || absWithinF x y e) o) Q ∧
  StaticC PR "equalsIncludingNaN" "(FFF)Z" (fun args o => ∀ x y e, args = [.float x, .float y, .float e] →
    RetZ ((x.isNaN && y.isNaN) || withinUlpsF x y 1 || absWithinF x y e) o) Q

end Architect.Roots
