/-
N1's contract (DESIGN.md §3.8): `Rationals.of(n, d)` on two longs is the rational n/d in
lowest terms with a positive denominator, observed through getNumerator() and
getDenominator(); MathArithmeticException when d = 0 or that form does not fit in two ints.
No other outcome, and nothing else is allowed to throw.
SKETCH: see harvest/lean/Fraction.lean.
-/
import JVM
import Architect.Fraction

namespace Architect.Contracts
open JVM Architect.Fraction

def Of : (Env → Program) → Prop :=
  Root ⟨"org.apache.commons.math3.fraction.Rationals", "of", "(JJ)Lorg/apache/commons/math3/fraction/Fraction;"⟩
    (fun P args h o => ∃ n d, args = [.long n, .long d] ∧
      (d = 0 → o.throws MAE) ∧ (d ≠ 0 → ValueOutcome P (n / d) False o))

end Architect.Contracts
