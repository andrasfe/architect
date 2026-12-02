/-
Root statement R7 (DESIGN.md §10.2). subtract(i): this - i exactly while n - i·d fits in an int (E10). Beyond that the value is left open (the old code wraps around: observations.json), but the outcome is still a fraction or MathArithmeticException.
Evidence: E10. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R7 : (Env → Program) → Prop :=
  Root ⟨F, "subtract", "(I)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v i, args = [x, .int i] ∧ Frac P h x u v ∧
      (IntRange (u - i * v) → ValueOutcome P (u / v - i) False o) ∧
      (¬ IntRange (u - i * v) → SomeFraction P o))

end Architect.Roots
