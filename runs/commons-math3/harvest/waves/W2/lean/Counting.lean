/-
Shared definitions of the root statements R16–R21 (wave W2) for Commons Math's exact
counting and primes: `CombinatoricsUtils.binomialCoefficient`, `factorial` and `stirlingS2`
on `long`, and `Primes.isPrime`, `nextPrime` and `primeFactors` on `int`.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Checked

namespace Architect.Counting
open JVM Architect.Fraction Architect.Checked

def CU : String := "org.apache.commons.math3.util.CombinatoricsUtils"
def PR : String := "org.apache.commons.math3.primes.Primes"
def NPE : String := "org.apache.commons.math3.exception.NotPositiveException"
def NTL : String := "org.apache.commons.math3.exception.NumberIsTooLargeException"
def MIAE : String := "org.apache.commons.math3.exception.MathIllegalArgumentException"

/-- The Stirling numbers of the second kind: partitions of an n-set into k non-empty blocks. -/
def stirling2 : Nat → Nat → Nat
  | 0, 0 => 1
  | 0, _ + 1 => 0
  | _ + 1, 0 => 0
  | n + 1, k + 1 => (k + 1) * stirling2 n (k + 1) + stirling2 n k

/-- An `int` (or two) to a `long`-valued static entry of a class `c`, for every environment. -/
def StaticI (c m d : String) (spec : Int → Outcome → Prop) : (Env → Program) → Prop :=
  fun Q => ∀ env h n, IntRange n → ∃ o, RunsEntry (Q env) ⟨c, m, d⟩ [.int n] h o ∧ spec n o

def StaticII (c m d : String) (spec : Int → Int → Outcome → Prop) : (Env → Program) → Prop :=
  fun Q => ∀ env h n k, IntRange n → IntRange k →
    ∃ o, RunsEntry (Q env) ⟨c, m, d⟩ [.int n, .int k] h o ∧ spec n k o

/-- `LongOutcome` with the exception class pinned exactly: x when it fits in a long, and
    exactly MathArithmeticException (not a subclass) when it does not. -/
def LongOutcomeX (x : Int) (o : Outcome) : Prop :=
  (LongRange x ∧ ∃ h, o = .ret (.long x) h) ∨ (¬ LongRange x ∧ o.throwsExactly MAE)

/-- Returns the boolean `b`. -/
def RetBool (b : Bool) (o : Outcome) : Prop := ∃ h, o = .ret (.bool b) h

/-- Returns a `java.util.List` whose elements, in order, are the `Integer`s `xs`. -/
def RetIntList (xs : List Int) (o : Outcome) : Prop :=
  ∃ v h, o = .ret v h ∧ ListOf (o.program) h v (xs.map Value.int)

end Architect.Counting
