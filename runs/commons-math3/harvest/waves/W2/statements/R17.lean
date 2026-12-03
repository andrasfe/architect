/-
Root statement R17 (wave W2). factorial(n): NotPositiveException when n < 0, otherwise n!
when it fits in a long (n ≤ 20) and MathArithmeticException exactly when it does not (E112).
SKETCH: see Counting.lean.
-/
import JVM
import Architect.Counting

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked Architect.Counting

def R17 : (Env → Program) → Prop :=
  StaticI CU "factorial" "(I)J" (fun n o =>
    (n < 0 → o.throwsExactly NPE) ∧ (0 ≤ n → LongOutcomeX (Nat.factorial n.toNat) o))

end Architect.Roots
