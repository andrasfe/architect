/-
Root statement R5 (DESIGN.md §10.2). divide(f): dividing by zero throws MathArithmeticException; otherwise the exact quotient, as R2 (E7, E8).
Evidence: E7, E8. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R5 : (Env → Program) → Prop :=
  Root ⟨F, "divide", "(Lorg/apache/commons/math3/fraction/Fraction;)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v y u' v', args = [x, y] ∧ Frac P h x u v ∧ Frac P h y u' v' ∧ (u' = 0 → o.throws MAE) ∧ (u' ≠ 0 → ValueOutcome P (u / v / (u' / v')) (Overflows u v u' v') o))

end Architect.Roots
