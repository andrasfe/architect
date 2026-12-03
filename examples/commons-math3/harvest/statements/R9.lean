/-
Root statement R9 (DESIGN.md §10.2). negate(), abs(), reciprocal(): exact; MathArithmeticException exactly when the result is not representable, and for the reciprocal of zero (E13–E16).
Evidence: E13, E14, E15, E16. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R9 : (Env → Program) → Prop := fun Q =>
  Root ⟨F, "negate", "()Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v, args = [x] ∧ Frac P h x u v ∧ ValueOutcome P (-(u / v)) False o) Q ∧
  Root ⟨F, "abs", "()Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v, args = [x] ∧ Frac P h x u v ∧ ValueOutcome P |u / v| False o) Q ∧
  Root ⟨F, "reciprocal", "()Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v, args = [x] ∧ Frac P h x u v ∧ (u = 0 → o.throws MAE) ∧ (u ≠ 0 → ValueOutcome P (v / u) False o)) Q

end Architect.Roots
