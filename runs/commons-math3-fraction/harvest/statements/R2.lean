/-
Root statement R2 (DESIGN.md §10.2). add(f): the exact sum in lowest terms (E3, E5). MathArithmeticException when it is not representable, and where the original's 32-bit branch overflows (SpuriousAddSub).
Evidence: E3, E5. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R2 : (Env → Program) → Prop :=
  Root ⟨F, "add", "(Lorg/apache/commons/math3/fraction/Fraction;)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v y u' v', args = [x, y] ∧ Frac P h x u v ∧ Frac P h y u' v' ∧
      ValueOutcome P (u / v + u' / v') (SpuriousAddSub u v u' v' (u * v' + u' * v)) o)

end Architect.Roots
