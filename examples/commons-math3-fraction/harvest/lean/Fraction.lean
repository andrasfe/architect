/-
Shared definitions of the root statements R1–R10 for Commons Math's `Fraction`.

SKETCH. This file has not been elaborated: the environment that wrote it has no Lean. It
uses `RunsEntry` and `Resolves` (jvm2lean #1, #2, landed on the m12 cycle) and `Client`
(#8, still open). Its digest is pinned anyway (source-closure-v1), so nothing in it can
change silently; when it elaborates, the digest kind moves to the elaborated term
(DESIGN.md §6.1) through a signed re-approval.

A fraction is what a client reads from it through the observers `getNumerator()` and
`getDenominator()`, never its fields: two versions with different representations satisfy
the same statements.
-/
import JVM

namespace Architect.Fraction
open JVM

def F : String := "org.apache.commons.math3.fraction.Fraction"

/-- The object at `v` is a `Fraction` whose observers give `n` and `d`. -/
def Frac (P : Program) (h : Heap) (v : Value) (n d : Int) : Prop :=
  RunsEntry P ⟨F, "getNumerator", "()I"⟩ [v] h (.ret (.int n)) ∧
  RunsEntry P ⟨F, "getDenominator", "()I"⟩ [v] h (.ret (.int d))

def IntRange (x : Int) : Prop := -2^31 ≤ x ∧ x < 2^31

/-- `q` is the rational `n / d` in lowest terms with a positive denominator, and both parts
    fit in an `int`. -/
def Representable (q : Rat) : Prop := IntRange q.num ∧ IntRange q.den

def MAE : String := "org.apache.commons.math3.exception.MathArithmeticException"

/-- The intermediate values the Javadoc's overflow clause covers for `u/v ∘ u'/v'`: a product
    of the operands' parts outside int range, or a numerator at `Integer.MIN_VALUE`. -/
def Overflows (u v u' v' : Int) : Prop :=
  ¬ IntRange (u * v') ∨ ¬ IntRange (u' * v) ∨ ¬ IntRange (v * v') ∨ u = -2^31 ∨ u' = -2^31

/-- The outcome `o` of an operation whose exact value is `q`: it returns a fraction
    observed as `q` in lowest terms when `q` is representable, unless `mayThrow`; it throws
    `MathArithmeticException` only when `q` is not representable or `mayThrow`. -/
def ValueOutcome (P : Program) (q : Rat) (mayThrow : Prop) (o : Outcome) : Prop :=
  (∃ h v, o = .ret v h ∧ Representable q ∧ Frac P h v q.num q.den) ∨
  (o.throws MAE ∧ (¬ Representable q ∨ mayThrow))

/-- For every client state and every environment, entry `e` on arguments that the client
    holds as fractions or ints has an outcome satisfying `spec`. -/
def Root (e : EntrySig) (spec : Program → List Value → Heap → Outcome → Prop) : (Env → Program) → Prop :=
  fun Q => ∀ env h args o, Client (Q env) h args → RunsEntry (Q env) e args h o → spec (Q env) args h o

end Architect.Fraction
