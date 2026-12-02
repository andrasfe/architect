/-
Root statement R4 (DESIGN.md §10.2). multiply(f): the exact product in lowest terms (E6). MathArithmeticException exactly when it is not representable (the original cross-cancels first).
Evidence: E6. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R4 : (Env → Program) → Prop :=
  Root ⟨F, "multiply", "(Lorg/apache/commons/math3/fraction/Fraction;)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v y u' v', args = [x, y] ∧ Frac P h x u v ∧ Frac P h y u' v' ∧
      ValueOutcome P (u / v * (u' / v')) False o)

end Architect.Roots
