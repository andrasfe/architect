/-
Root statement R8 (DESIGN.md §10.2). multiply(i) and divide(i): this * i, this / i, as R4 and R5 with i/1 (E11, E12).
Evidence: E11, E12. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R8 : (Env → Program) → Prop := fun Q =>
  Root ⟨F, "multiply", "(I)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v i, args = [x, .int i] ∧ Frac P h x u v ∧ ValueOutcome P (u / v * i) (Overflows u v i 1) o) Q ∧
  Root ⟨F, "divide", "(I)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v i, args = [x, .int i] ∧ Frac P h x u v ∧ (i = 0 → o.throws MAE) ∧ (i ≠ 0 → ValueOutcome P (u / v / i) (Overflows u v 1 i) o)) Q

end Architect.Roots
