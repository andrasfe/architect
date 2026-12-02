/-
Root statement R7 (DESIGN.md §10.2). subtract(i): as R6, this - i (E10).
Evidence: E10. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R7 : (Env → Program) → Prop :=
  Root ⟨F, "subtract", "(I)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ x u v i, args = [x, .int i] ∧ Frac P h x u v ∧ (IntRange (i * v) ∧ IntRange (u - i * v) → ValueOutcome P (u / v - i) False o))

end Architect.Roots
