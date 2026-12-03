/-
Shared definitions of the root statements R1–R10 for Commons Math's `Fraction`.

SKETCH. This file has not been elaborated: the environment that wrote it has no Lean. It
uses `RunsEntry` and `Resolves` (jvm2lean #1, #2, landed on the m12 cycle), `Client`
(#8, still open), and the sketch names `Outcome.heap`, `Value.double` and `JStr`. Its digest is pinned anyway (source-closure-v1), so nothing in it can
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

/-- R2, R3: the original computes `u·v' ± u'·v` in 32 bits when `gcd(v, v') = 1`, so it also
    throws there when a product of the parts, or the numerator `t`, leaves int range. -/
def SpuriousAddSub (u v u' v' t : Int) : Prop :=
  Int.gcd v v' = 1 ∧ (¬ IntRange (u * v') ∨ ¬ IntRange (u' * v) ∨ ¬ IntRange (v * v') ∨ ¬ IntRange t)

/-- The outcome `o` of an operation whose exact value is `q`: it returns a fraction
    observed as `q` in lowest terms when `q` is representable, unless `spurious`; it throws
    `MathArithmeticException` only when `q` is not representable or `spurious`. -/
def ValueOutcome (P : Program) (q : Rat) (spurious : Prop) (o : Outcome) : Prop :=
  (∃ h v, o = .ret v h ∧ Representable q ∧ Frac P h v q.num q.den) ∨
  (o.throws MAE ∧ (¬ Representable q ∨ spurious))

/-- Some fraction, or `MathArithmeticException`: what a statement allows where it leaves the
    value open. Still an outcome: never `unsupported` or `stuck` (§7.3). -/
def SomeFraction (P : Program) (o : Outcome) : Prop :=
  (∃ h v n d, o = .ret v h ∧ Frac P h v n d) ∨ o.throws MAE

/-- `v` is a `String` whose UTF-16 units are those of `s`. -/
def Str (P : Program) (h : Heap) (v : Value) (s : String) : Prop :=
  ∃ a, v = .ref (.addr a) ∧ JStr P h a (s.toList.bind fun c => c.toUTF16)

/-- The arguments read the same through the observers after the call (`o.heap`) as before:
    Fraction is immutable, and a call must not change its receiver or its arguments. -/
def FrameKept (P : Program) (h : Heap) (args : List Value) (o : Outcome) : Prop :=
  ∀ x ∈ args, ∀ n d, Frac P h x n d → Frac P o.heap x n d

/-- For every client state and every environment, entry `e` on arguments that the client
    holds as fractions or ints terminates with an outcome that satisfies `spec` and keeps
    the arguments unchanged. -/
def Root (e : EntrySig) (spec : Program → List Value → Heap → Outcome → Prop) : (Env → Program) → Prop :=
  fun Q => ∀ env h args, Client (Q env) h args →
    ∃ o, RunsEntry (Q env) e args h o ∧ FrameKept (Q env) h args o ∧ spec (Q env) args h o

end Architect.Fraction
