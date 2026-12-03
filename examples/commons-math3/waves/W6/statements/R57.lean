/-
Root statement R57 (wave W6). isNaN(): whether any element is NaN; isInfinite(): whether none is NaN and some element is infinite (E518, E519).
SKETCH: see Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def R57 : (Env → Program) → Prop := fun Q =>
  OnV "isNaN" "()Z" (fun P h args xs _ o => VKept P h args o ∧ ∃ h', o = .ret (.int (if xs.any JDouble.isNaN then 1 else 0)) h') Q ∧
  OnV "isInfinite" "()Z" (fun P h args xs _ o => VKept P h args o ∧
    ∃ h', o = .ret (.int (if !xs.any JDouble.isNaN && xs.any JDouble.isInf then 1 else 0)) h') Q

end Architect.Roots
