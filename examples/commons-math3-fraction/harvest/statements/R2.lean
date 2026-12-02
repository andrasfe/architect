/-
Root statement R2 (DESIGN.md §10.2). add(f): the exact sum in lowest terms (E3, E5). MathArithmeticException when it is not representable, or when a product of the operands' parts (u·v', u'·v, v·v') leaves int range, or an operand's numerator is Integer.MIN_VALUE.
Evidence: E3, E5. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R2 : (Env → Program) → Prop :=
  Root ⟨F, "add", "(Lorg/apache/commons/math3/fraction/Fraction;)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v y u' v', args = [x, y] ∧ Frac P h x u v ∧ Frac P h y u' v' ∧ ValueOutcome P (u / v + u' / v') (Overflows u v u' v') o)

end Architect.Roots
