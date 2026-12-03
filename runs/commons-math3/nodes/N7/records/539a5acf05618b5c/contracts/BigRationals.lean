/-
N8's contract (DESIGN.md §3.8), under N7 (BigFraction, wave W3): for BigIntegers n and d,
`BigRationals.of(n, d)` returns a BigFraction of value n/d (its observers give the
lowest-terms parts, sign on the numerator) when d ≠ 0, and throws ZeroException exactly
when d = 0. Nothing else.
SKETCH: see harvest/waves/W3/lean/BigFrac.lean.
-/
import JVM
import Architect.BigFrac

namespace Architect.Contracts
open JVM Architect.Fraction Architect.BigFrac

def BR : String := "org.apache.commons.math3.fraction.BigRationals"

def OfC : (Env → Program) → Prop := fun Q =>
  ∀ env h (n d : Int), ∃ o, RunsEntry (Q env) ⟨BR, "of", "(" ++ BIr ++ BIr ++ ")" ++ BFd⟩ [.bigint n, .bigint d] h o ∧
    (d ≠ 0 → ∃ v h', o = .ret v h' ∧ Big (Q env) h' v ((n : Rat) / d)) ∧ (d = 0 → o.throwsExactly ZE) ∧
    FrameKept (Q env) h [.bigint n, .bigint d] o

end Architect.Contracts
