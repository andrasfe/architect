/-
Root statement R1 (DESIGN.md §10.2). getReducedFraction(n, d): d = 0 throws; otherwise n/d in lowest terms, sign on the numerator (E1, E2). MathArithmeticException also allowed for n = Integer.MIN_VALUE with d < 0, d ≠ Integer.MIN_VALUE, where the original throws although the result is representable.
Evidence: E1, E2. SKETCH: see Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Roots
open JVM Architect.Fraction

def R1 : (Env → Program) → Prop :=
  Root ⟨F, "getReducedFraction", "(II)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ n d, args = [.int n, .int d] ∧ (d = 0 → o.throws MAE) ∧
      (d ≠ 0 → ValueOutcome P (n / d) (n = -2^31 ∧ d < 0 ∧ d ≠ -2^31) o))

end Architect.Roots
