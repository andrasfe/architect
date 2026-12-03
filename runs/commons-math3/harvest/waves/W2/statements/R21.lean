/-
Root statement R21 (wave W2). primeFactors(n): MathIllegalArgumentException when n < 2,
otherwise a list of the prime factors of n with multiplicity, smallest first (E116).
SKETCH: see Counting.lean.
-/
import JVM
import Architect.Counting

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked Architect.Counting

def R21 : (Env → Program) → Prop :=
  StaticI PR "primeFactors" "(I)Ljava/util/List;" (fun n o =>
    (n < 2 → o.throwsExactly MIAE) ∧
    (2 ≤ n → RetIntList ((Nat.primeFactorsList n.toNat).map Int.ofNat) o))

end Architect.Roots
