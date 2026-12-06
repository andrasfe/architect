/-
Root statement R134 (wave W29). MathArrays.verifyValues on a slice [begin, begin + length)
of a double[] (E2801-E2804). Without weights, (values, begin, length) and (values, begin,
length, allowEmpty): NullArgumentException (exactly) for a null array, NotPositiveException
(exactly) for a negative begin, then for a negative length, NumberIsTooLargeException
(exactly) for a slice past the end; otherwise true, but false for an empty slice unless
allowEmpty (false for the three-argument form). With weights, (values, weights, begin,
length) and (values, weights, begin, length, allowEmpty): NullArgumentException (exactly)
when either array is null, DimensionMismatchException (exactly) for arrays of two lengths;
then, for a slice inside the arrays holding at least one weight,
MathIllegalArgumentException (exactly) when a weight of the slice is NaN, infinite or
negative or none is positive, and true otherwise. The arrays are left as they were.
Partly open: with weights, a slice outside the arrays gives some
MathIllegalArgumentException (the Javadoc) or the original's ArrayIndexOutOfBoundsException
(it reads the weights from begin), and an empty slice gives a boolean (the Javadoc: false
unless allowEmpty) or MathIllegalArgumentException exactly (the original: no positive
weight). Left open: without weights, a slice end beyond the int range (the original's sum
wraps), every message.
SKETCH: see harvest/waves/W8/lean/Arr.lean and harvest/waves/W5/lean/Stats.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def RetZ (b : Bool) (o : Outcome) : Prop := ∃ h, o = .ret (.bool b) h

/-- The checks without weights, for a values array xs (none for null). -/
def vvPlain (xs : Option (List JDouble)) (b l : Int) (allowEmpty : Bool) (o : Outcome) : Prop :=
  match xs with
  | none => o.throwsExactly NAE
  | some xs =>
    (b < 0 → o.throwsExactly NOTPOS) ∧
    (0 ≤ b → l < 0 → o.throwsExactly NOTPOS) ∧
    (0 ≤ b → 0 ≤ l → b + l ≤ 2147483647 → b + l > xs.length → o.throwsExactly TOOLARGE) ∧
    (0 ≤ b → 0 ≤ l → b + l ≤ xs.length → RetZ (l ≠ 0 || allowEmpty) o)

/-- A weight is admissible: not NaN, finite, not negative. -/
def vvBad (w : JDouble) : Bool := w.isNaN || !w.isFinite || dlt w 0

def vvWeighted (xs ws : Option (List JDouble)) (b l : Int) (o : Outcome) : Prop :=
  match xs, ws with
  | some xs, some ws =>
    (xs.length ≠ ws.length → o.throwsExactly DIMX) ∧
    (xs.length = ws.length → (b < 0 ∨ l < 0 ∨ b + l > xs.length) →
      o.throws MIAE ∨ o.throwsExactly "java.lang.ArrayIndexOutOfBoundsException") ∧
    (xs.length = ws.length → 0 ≤ b → l = 0 → b ≤ xs.length → o.throwsExactly MIAE ∨ ∃ z, RetZ z o) ∧
    (xs.length = ws.length → 0 ≤ b → 0 < l → b + l ≤ xs.length →
      let sl := slice ws b.toNat l.toNat
      if sl.any vvBad || !(sl.any (fun w => dgt w 0)) then o.throwsExactly MIAE else RetZ true o)
  | _, _ => o.throwsExactly NAE

def R134 : (Env → Program) → Prop := fun Q =>
  StaticA "verifyValues" "([DII)Z" (fun P h args o => ∀ u xs b l, args = [u, .int b, .int l] → ArrOpt P h u xs →
    vvPlain xs b l false o) Q ∧
  StaticA "verifyValues" "([DIIZ)Z" (fun P h args o => ∀ u xs b l e, args = [u, .int b, .int l, .bool e] → ArrOpt P h u xs →
    vvPlain xs b l e o) Q ∧
  StaticA "verifyValues" "([D[DII)Z" (fun P h args o => ∀ u v xs ws b l, args = [u, v, .int b, .int l] →
    ArrOpt P h u xs → ArrOpt P h v ws → vvWeighted xs ws b l o) Q ∧
  StaticA "verifyValues" "([D[DIIZ)Z" (fun P h args o => ∀ u v xs ws b l e, args = [u, v, .int b, .int l, .bool e] →
    ArrOpt P h u xs → ArrOpt P h v ws → vvWeighted xs ws b l o) Q

end Architect.Roots
