/-
Root statement R38 (wave W4). equals(Object): true exactly for a Complex with Double-equal parts, or when both have a NaN part; false for null or another type (E314). isNaN and isInfinite classify the parts (E315, E316).
SKETCH: see Cx.lean.
-/
import JVM
import Architect.Cx

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx

def R38 : (Env → Program) → Prop := fun Q =>
  OnC "equals" "(Ljava/lang/Object;)Z" (fun P h args z rest o => ∀ v, rest = [v] →
    ∃ h' b, o = .ret (.bool b) h' ∧ (b = true ↔ ∃ w, Cv P h v w ∧ (if w.nan then z.nan else z.re.bits = w.re.bits ∧ z.im.bits = w.im.bits))) Q ∧
  OnC "isNaN" "()Z" (fun P h args z _ o => ∃ h', o = .ret (.bool z.nan) h') Q ∧
  OnC "isInfinite" "()Z" (fun P h args z _ o => ∃ h', o = .ret (.bool z.inf) h') Q

end Architect.Roots
