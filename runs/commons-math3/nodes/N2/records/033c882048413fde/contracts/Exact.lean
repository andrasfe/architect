/-
N3's contract (DESIGN.md §3.8), under N2 (ArithmeticUtils' checked arithmetic, wave W1):
`Exact.toInt(x)` returns x when it fits in an int and throws MathArithmeticException
exactly when it does not; `Exact.gcd(p, q)` returns gcd(|p|, |q|) when it fits in a long
and throws MathArithmeticException exactly when it does not (2^63). Nothing else.
SKETCH: see harvest/waves/W1/lean/Checked.lean.
-/
import JVM
import Architect.Checked

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Checked

def E : String := "org.apache.commons.math3.util.Exact"

def ExactC : (Env → Program) → Prop := fun Q =>
  (∀ env h x, LongRange x → ∃ o, RunsEntry (Q env) ⟨E, "toInt", "(J)I"⟩ [.long x] h o ∧ IntOutcome x o) ∧
  (∀ env h p q, LongRange p → LongRange q →
    ∃ o, RunsEntry (Q env) ⟨E, "gcd", "(JJ)J"⟩ [.long p, .long q] h o ∧ LongOutcome (Int.gcd p q) o)

end Architect.Contracts
