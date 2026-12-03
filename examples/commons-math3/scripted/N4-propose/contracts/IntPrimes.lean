/-
N6's contract (DESIGN.md §3.8), under N4 (CombinatoricsUtils and Primes, wave W2):
`IntPrimes.isPrime(n)` is true exactly for primes; for n ≥ 0, `IntPrimes.next(n)` is the
smallest prime ≥ n; for n ≥ 2, `IntPrimes.factors(n)` is a list of n's prime factors with
multiplicity, smallest first. None of them throws.
Shared concerns (both children): the default locale and Java serialization, reached only
through the library's exception classes (their messages and serialized form), which no
root observes.
SKETCH: see harvest/waves/W2/lean/Counting.lean.
-/
import JVM
import Architect.Counting

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Checked Architect.Counting

def IP : String := "org.apache.commons.math3.primes.IntPrimes"

def IntPrimesC : (Env → Program) → Prop := fun Q =>
  (∀ env h n, IntRange n →
    ∃ o, RunsEntry (Q env) ⟨IP, "isPrime", "(I)Z"⟩ [.int n] h o ∧ RetBool (decide (2 ≤ n ∧ Nat.Prime n.toNat)) o) ∧
  (∀ env h n, IntRange n → 0 ≤ n →
    ∃ o p, RunsEntry (Q env) ⟨IP, "next", "(I)I"⟩ [.int n] h o ∧ Nat.Prime p ∧ n ≤ p ∧
      (∀ q : Nat, Nat.Prime q → n ≤ q → p ≤ q) ∧ ∃ h', o = .ret (.int p) h') ∧
  (∀ env h n, IntRange n → 2 ≤ n →
    ∃ o, RunsEntry (Q env) ⟨IP, "factors", "(I)Ljava/util/List;"⟩ [.int n] h o ∧
      RetIntList ((Nat.primeFactorsList n.toNat).map Int.ofNat) o)

end Architect.Contracts
