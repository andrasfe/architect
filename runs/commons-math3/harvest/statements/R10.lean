/-
Root statement R10 (DESIGN.md §10.2). compareTo(f), doubleValue(), toString(): the sign of the exact difference (E17, E18); (double) n / (double) d (E19); "n", "0" or "n / d" (E20, E21). None throws.
Evidence: E17, E18, E19, E20, E21. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R10 : (Env → Program) → Prop := fun Q =>
  Root ⟨F, "compareTo", "(Lorg/apache/commons/math3/fraction/Fraction;)I"⟩
    (fun P args h o => ∃ x u v y u' v', args = [x, y] ∧ Frac P h x u v ∧ Frac P h y u' v' ∧
      ∃ h', o = .ret (.int (if u * v' < u' * v then -1 else if u * v' = u' * v then 0 else 1)) h') Q ∧
  Root ⟨F, "doubleValue", "()D"⟩
    (fun P args h o => ∃ x u v, args = [x] ∧ Frac P h x u v ∧
      ∃ h', o = .ret (.double (Float.ofInt u / Float.ofInt v)) h') Q ∧
  Root ⟨F, "toString", "()Ljava/lang/String;"⟩
    (fun P args h o => ∃ x u v, args = [x] ∧ Frac P h x u v ∧
      ∃ s h', o = .ret s h' ∧ Str P h' s (if v = 1 then toString u else if u = 0 then "0" else toString u ++ " / " ++ toString v)) Q

end Architect.Roots
