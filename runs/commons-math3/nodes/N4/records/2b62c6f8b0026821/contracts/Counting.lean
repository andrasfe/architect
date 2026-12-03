/-
N5's contract (DESIGN.md §3.8), under N4 (CombinatoricsUtils and Primes, wave W2):
for 0 ≤ k ≤ n, `Counting.binomial(n, k)`, `Counting.stirling2(n, k)` and, for n ≥ 0,
`Counting.factorial(n)` return the exact value when it fits in a long and throw
MathArithmeticException exactly when it does not. Nothing else.
Shared concerns (both children): the default locale and Java serialization, reached only
through the library's exception classes (their messages and serialized form), which no
root observes.
SKETCH: see harvest/waves/W2/lean/Counting.lean.
-/
import JVM
import Architect.Counting

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Checked Architect.Counting

def CT : String := "org.apache.commons.math3.util.Counting"

def CountingC : (Env → Program) → Prop := fun Q =>
  (∀ env h n k, IntRange n → 0 ≤ k → k ≤ n →
    ∃ o, RunsEntry (Q env) ⟨CT, "binomial", "(II)J"⟩ [.int n, .int k] h o ∧ LongOutcome (Nat.choose n.toNat k.toNat) o) ∧
  (∀ env h n, IntRange n → 0 ≤ n →
    ∃ o, RunsEntry (Q env) ⟨CT, "factorial", "(I)J"⟩ [.int n] h o ∧ LongOutcome (Nat.factorial n.toNat) o) ∧
  (∀ env h n k, IntRange n → 0 ≤ k → k ≤ n →
    ∃ o, RunsEntry (Q env) ⟨CT, "stirling2", "(II)J"⟩ [.int n, .int k] h o ∧ LongOutcome (stirling2 n.toNat k.toNat) o)

end Architect.Contracts
