/-
Root statement R3 (DESIGN.md §10.2). subtract(f): the exact difference, as R2 (E4).
Evidence: E4. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R3 : (Env → Program) → Prop :=
  Root ⟨F, "subtract", "(Lorg/apache/commons/math3/fraction/Fraction;)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v y u' v', args = [x, y] ∧ Frac P h x u v ∧ Frac P h y u' v' ∧ ValueOutcome P (u / v - u' / v') (Overflows u v u' v') o)

end Architect.Roots
