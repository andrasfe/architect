/-
Root statement R29 (wave W3). compareTo: -1, 0 or +1 by value (E218); equals: true exactly for a BigFraction of equal value, false for null or another type (E219). compareTo(null) is left open.
SKETCH: see BigFrac.lean.
-/
import JVM
import Architect.BigFrac

namespace Architect.Roots
open JVM Architect.Fraction Architect.BigFrac

def R29 : (Env → Program) → Prop := fun Q =>
  Root ⟨BF, "compareTo", "(" ++ BFd ++ ")I"⟩ (fun P args h o => ∀ r v q x, args = [r, v] → Big P h r q → Big P h v x →
    ∃ h', o = .ret (.int (if q < x then -1 else if q = x then 0 else 1)) h') Q ∧
  Root ⟨BF, "equals", "(Ljava/lang/Object;)Z"⟩ (fun P args h o => ∀ r v q, args = [r, v] → Big P h r q →
    ∃ h' b, o = .ret (.bool b) h' ∧ (b = true ↔ ∃ x, Big P h v x ∧ x = q)) Q

end Architect.Roots
