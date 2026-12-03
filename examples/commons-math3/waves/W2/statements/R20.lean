/-
Root statement R20 (wave W2). nextPrime(n): MathIllegalArgumentException when n < 0,
otherwise the smallest prime p ≥ n (which fits in an int: 2^31 - 1 is prime) (E115).
SKETCH: see Counting.lean.
-/
import JVM
import Architect.Counting

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked Architect.Counting

def R20 : (Env → Program) → Prop :=
  StaticI PR "nextPrime" "(I)I" (fun n o =>
    (n < 0 → o.throwsExactly MIAE) ∧
    (0 ≤ n → ∃ p : Nat, Nat.Prime p ∧ n ≤ p ∧ (∀ q : Nat, Nat.Prime q → n ≤ q → p ≤ q) ∧
                        ∃ h, o = .ret (.int p) h))

end Architect.Roots
