/-
Shared definitions of the root statements R11–R15 (wave W1) for Commons Math's checked
integer arithmetic in `ArithmeticUtils`: add, subtract, multiply, gcd and lcm on `int`
and `long`, each exact or `MathArithmeticException`.

SKETCH, like Fraction.lean: not elaborated here (no Lean in this environment); its digest is
pinned (source-closure-v1). It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction

namespace Architect.Checked
open JVM Architect.Fraction

def AU : String := "org.apache.commons.math3.util.ArithmeticUtils"

def LongRange (x : Int) : Prop := -2^63 ≤ x ∧ x < 2^63

/-- The outcome of an `int` operation whose exact value is `x`: it returns `x` when `x` fits
    in an `int`, and throws `MathArithmeticException` exactly when it does not. -/
def IntOutcome (x : Int) (o : Outcome) : Prop :=
  (IntRange x ∧ ∃ h, o = .ret (.int x) h) ∨ (¬ IntRange x ∧ o.throws MAE)

/-- The same for `long`. -/
def LongOutcome (x : Int) (o : Outcome) : Prop :=
  (LongRange x ∧ ∃ h, o = .ret (.long x) h) ∨ (¬ LongRange x ∧ o.throws MAE)

/-- A static entry of `ArithmeticUtils` on two ints (or two longs) `a`, `b`: for every
    environment it terminates with an outcome that `spec a b` allows. -/
def Static2 (m d : String) (spec : Int → Int → Outcome → Prop) : (Env → Program) → Prop :=
  fun Q => ∀ env h a b, IntRange a → IntRange b →
    ∃ o, RunsEntry (Q env) ⟨AU, m, d⟩ [.int a, .int b] h o ∧ spec a b o

def Static2L (m d : String) (spec : Int → Int → Outcome → Prop) : (Env → Program) → Prop :=
  fun Q => ∀ env h a b, LongRange a → LongRange b →
    ∃ o, RunsEntry (Q env) ⟨AU, m, d⟩ [.long a, .long b] h o ∧ spec a b o

/-- The least common multiple of `|a|` and `|b|`, 0 when either is 0. -/
def lcmAbs (a b : Int) : Int := if a = 0 ∨ b = 0 then 0 else (Int.natAbs a).lcm (Int.natAbs b)

end Architect.Checked
