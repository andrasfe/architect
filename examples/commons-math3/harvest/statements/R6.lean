/-
Root statement R6 (DESIGN.md §10.2). add(i): this + i exactly while n + i·d fits in an int (E9). Beyond that the value is left open (the old code wraps around: observations.json), but the outcome is still a fraction or MathArithmeticException.
Evidence: E9. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R6 : (Env → Program) → Prop :=
  Root ⟨F, "add", "(I)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v i, args = [x, .int i] ∧ Frac P h x u v ∧
      (IntRange (u + i * v) → ValueOutcome P (u / v + i) False o) ∧
      (¬ IntRange (u + i * v) → SomeFraction P o))

end Architect.Roots
