/-
Shared definitions of the root statements R125–R126 (wave W22): Commons Math's
`Precision.round` on doubles (decimal rounding with the eight rounding modes of
java.math.BigDecimal) and `MathUtils.normalizeAngle`.

Precision.round's Javadoc says it "rounds the given value to the specified number of decimal
places". The original rounds the decimal that Double.toString gives for x (the shortest
decimal that reads back as x, closest to x among those: `ShortestDec`), not the exact binary
value of x; the two differ where x is a decimal tie in print but not in binary (2.675 is
2.67499999999999982236431605997495353221893310546875). Both readings are allowed (`DecRound`),
so the roots pin the result wherever they agree.

`JDouble.ofRat` (round to nearest, ties to even, ±infinity beyond the finite doubles),
`JDouble.floor` and `JDouble.isZero` are assumed from the JVM model, as in Lin.lean.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr

namespace Architect.Dec
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def PRECISION : String := "org.apache.commons.math3.util.Precision"
def MATHUTILS : String := "org.apache.commons.math3.util.MathUtils"
def AE : String := "java.lang.ArithmeticException"
def IAE : String := "java.lang.IllegalArgumentException"

/-- d is m · 10^e for an integer m of at most p decimal digits. -/
def HasDigits (d : Rat) (p : Nat) : Prop := ∃ (m : Int) (e : Int), m.natAbs < 10 ^ p ∧ d = m * (10 : Rat) ^ e

/-- d is the decimal Double.toString gives for the finite double x (its specification since
    JDK 19): among the decimals that read back as x, let n be the fewest significant digits
    any of them has, and p = max n 2; d has at most p digits, reads back as x, and is the
    closest to x among those, a tie going to the one whose last digit is even (written with
    exactly p digits). For a zero x it is 0 ("0.0" or "-0.0"). -/
def ShortestDec (x : JDouble) (d : Rat) : Prop :=
  (x.isZero ∧ d = 0) ∨
  ∃ n : Nat, x.isZero = false ∧ (∃ e, JDouble.ofRat e = x ∧ HasDigits e n) ∧
    (∀ e q, JDouble.ofRat e = x → HasDigits e q → n ≤ q) ∧
    let p := max n 2
    JDouble.ofRat d = x ∧ HasDigits d p ∧
    ∀ e, JDouble.ofRat e = x → HasDigits e p →
      |d - x.toRat| < |e - x.toRat| ∨ e = d ∨
      (|d - x.toRat| = |e - x.toRat| ∧ ∃ (m : Int) (k : Int), 10 ^ (p - 1) ≤ m.natAbs ∧ m.natAbs < 10 ^ p ∧ d = m * (10 : Rat) ^ k ∧ m % 2 = 0)

/-- Rounds q to an integer with BigDecimal's rounding mode m (0 UP, 1 DOWN, 2 CEILING,
    3 FLOOR, 4 HALF_UP, 5 HALF_DOWN, 6 HALF_EVEN); none for 7 (UNNECESSARY) when q is not
    an integer. -/
def rnd (m : Int) (q : Rat) : Option Int :=
  let f := q.floor
  let c := q.ceil
  let away := if 0 ≤ q then c else f
  let toward := if 0 ≤ q then f else c
  let frac := q - f
  match m with
  | 0 => some away
  | 1 => some toward
  | 2 => some c
  | 3 => some f
  | 4 => some (if frac = 1/2 then away else if frac < 1/2 then f else c)
  | 5 => some (if frac = 1/2 then toward else if frac < 1/2 then f else c)
  | 6 => some (if frac = 1/2 then (if f % 2 = 0 then f else c) else if frac < 1/2 then f else c)
  | _ => if q.den = 1 then some f else none

/-- The outcome of rounding the decimal d at scale s with mode m (0 ≤ m ≤ 7) for the finite
    double x: the double nearest to the rounded decimal, a zero carrying the sign of x;
    ArithmeticException (exactly) when m is UNNECESSARY and d needs rounding. -/
def RoundOut (x : JDouble) (d : Rat) (s m : Int) (o : Outcome) : Prop :=
  match rnd m (d * (10 : Rat) ^ s) with
  | none => o.throwsExactly AE
  | some n =>
    let v := JDouble.ofRat (n / (10 : Rat) ^ s)
    RetD (if v.isZero then 0 * x else v) o

/-- Rounding the finite double x: its shortest decimal or its exact value, rounded. -/
def DecRound (x : JDouble) (s m : Int) (o : Outcome) : Prop :=
  ∃ d, (d = x.toRat ∨ ShortestDec x d) ∧ RoundOut x d s m o

/-- Precision.round(x, s, m) for |s| ≤ 400: NaN for NaN, x for an infinite x (whatever s and
    m), IllegalArgumentException (exactly) for a mode outside 0..7, else DecRound. -/
def RoundSpec (x : JDouble) (s m : Int) (o : Outcome) : Prop :=
  (x.isNaN → RetP (fun r => r.isNaN) o) ∧
  (x.isInfinite → RetD x o) ∧
  (x.isFinite → (m < 0 ∨ 7 < m) → o.throwsExactly IAE) ∧
  (x.isFinite → 0 ≤ m → m ≤ 7 → DecRound x s m o)
  where RetP (p : JDouble → Prop) (o : Outcome) : Prop := ∃ r h, o = .ret (.double r) h ∧ p r

def TWOPI : JDouble := 2 * JDouble.ofBits 0x400921FB54442D18

/-- MathUtils.normalizeAngle(a, center) as the original computes it:
    a - 2π · floor((a + π - center) / 2π), π and 2π the doubles nearest to them. -/
def normAngle (a c : JDouble) : JDouble :=
  a - TWOPI * JDouble.floor ((a + JDouble.ofBits 0x400921FB54442D18 - c) / TWOPI)

end Architect.Dec
