/-
Root statement R19 (wave W2). isPrime(n): true exactly when n is prime; every n < 2 is not
(E114).
SKETCH: see Counting.lean.
-/
import JVM
import Architect.Counting

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked Architect.Counting

def R19 : (Env → Program) → Prop :=
  StaticI PR "isPrime" "(I)Z" (fun n o => RetBool (decide (2 ≤ n ∧ Nat.Prime n.toNat)) o)

end Architect.Roots
