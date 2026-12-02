/-
Root statement R5 (DESIGN.md §10.2). divide(f): dividing by zero throws; otherwise the exact quotient (E7, E8). MathArithmeticException also allowed when the divisor's numerator is Integer.MIN_VALUE (the original takes its reciprocal, which is not representable).
Evidence: E7, E8. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R5 : (Env → Program) → Prop :=
  Root ⟨F, "divide", "(Lorg/apache/commons/math3/fraction/Fraction;)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v y u' v', args = [x, y] ∧ Frac P h x u v ∧ Frac P h y u' v' ∧
      (u' = 0 → o.throws MAE) ∧ (u' ≠ 0 → ValueOutcome P (u / v / (u' / v')) (u' = -2^31) o))

end Architect.Roots
