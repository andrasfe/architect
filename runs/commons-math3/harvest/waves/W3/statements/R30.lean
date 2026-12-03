/-
Root statement R30 (wave W3). toString: "n" when the lowest-terms denominator is 1, else "n / d" (E220).
SKETCH: see BigFrac.lean.
-/
import JVM
import Architect.BigFrac

namespace Architect.Roots
open JVM Architect.Fraction Architect.BigFrac

def R30 : (Env → Program) → Prop :=
  Root ⟨BF, "toString", "()Ljava/lang/String;"⟩ (fun P args h o => ∀ r q, args = [r] → Big P h r q →
    ∃ v h', o = .ret v h' ∧ Str P h' v (if q.den = 1 then toString q.num else toString q.num ++ " / " ++ toString q.den))

end Architect.Roots
