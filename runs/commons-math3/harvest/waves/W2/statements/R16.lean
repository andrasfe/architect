/-
Root statement R16 (wave W2). binomialCoefficient(n, k): NumberIsTooLargeException when
k > n, NotPositiveException when n < 0 (and k ≤ n), otherwise n choose k when it fits in a
long and MathArithmeticException exactly when it does not (E111). A negative k with n ≥ 0
is outside the Javadoc's precondition 0 ≤ k ≤ n, and left open.
SKETCH: see Counting.lean.
-/
import JVM
import Architect.Counting

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked Architect.Counting

def R16 : (Env → Program) → Prop :=
  StaticII CU "binomialCoefficient" "(II)J" (fun n k o =>
    (k > n → o.throwsExactly NTL) ∧ (k ≤ n → n < 0 → o.throwsExactly NPE) ∧
    (0 ≤ k → k ≤ n → LongOutcomeX (Nat.choose n.toNat k.toNat) o))

end Architect.Roots
