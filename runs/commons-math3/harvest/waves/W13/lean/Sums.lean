/-
Shared definitions of the root statements R99–R102 (wave W13) for the evaluate methods of
Commons Math's `Sum`, `SumOfSquares` and `Product` (stat.descriptive.summary): bit for bit
in IEEE double, on a whole array or a range, and (Sum) weighted. The folds and range checks
are those of StatUtils (Stats.lean: `sumL`, `sumSqL`, `prodL`, `Ranged`); the usable weight
is Mean's (Mom.lean: `okW`).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Mom

namespace Architect.Sums
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom

def SUM : String := "org.apache.commons.math3.stat.descriptive.summary.Sum"
def SUMSQ : String := "org.apache.commons.math3.stat.descriptive.summary.SumOfSquares"
def PROD : String := "org.apache.commons.math3.stat.descriptive.summary.Product"

/-- The weighted sum Σ x·w, from 0, left to right. -/
def wsumL (ps : List (JDouble × JDouble)) : JDouble := ps.foldl (fun s p => s + p.1 * p.2) 0

/-- Java's int addition: x + y wrapped to 32 bits. -/
def wrap32 (x : Int) : Int := (x + 2147483648) % 4294967296 - 2147483648

/-- The original's scan of the weights (indices b, b + 1, ... below the int end b + l,
    wrapped as Java adds ints) reads only inside an array of length n up to its first
    unusable weight, so it never throws ArrayIndexOutOfBoundsException. -/
def ScanStays (ws : List JDouble) (b l : Int) : Prop :=
  ∀ i : Int, b ≤ i → i < wrap32 (b + l) →
    (∀ j : Int, b ≤ j → j < i → ∃ w, ws.get? j.toNat = some w ∧ 0 ≤ j ∧ okW w) → 0 ≤ i ∧ i < ws.length

/-- One of the MathIllegalArgumentExceptions the Javadoc names for invalid parameters: the
    class itself or the range's NotPositiveException and NumberIsTooLargeException. -/
def ThrowsMIAE (o : Outcome) : Prop := o.throwsExactly MIAE ∨ o.throwsExactly NOTPOS ∨ o.throwsExactly TOOLARGE

/-- The checks of the weighted Sum, in the original's order: a null array
    (NullArgumentException), arrays of two lengths (DimensionMismatchException); then on a
    valid nonempty range, a weight that is NaN, infinite or negative, or no positive weight:
    MathIllegalArgumentException; then `spec` on the pairs of the range. An invalid range
    (a negative begin or length, an end past the array or past Integer.MAX_VALUE) throws a
    MathIllegalArgumentException (ThrowsMIAE) where the original's scan of the weights stays
    inside the array, as the Javadoc says. Left open: an invalid range where that scan reads
    past the array (ArrayIndexOutOfBoundsException in the original) and an empty range (the
    range form's Javadoc says 0, the whole-array form's NaN; the original throws, finding no
    positive weight). -/
def WRanged0 (xs ws : Option (List JDouble)) (b l : Int) (spec : List (JDouble × JDouble) → Outcome → Prop) (o : Outcome) : Prop :=
  match xs, ws with
  | some xs, some ws =>
    (xs.length ≠ ws.length → o.throwsExactly DIM) ∧
    (xs.length = ws.length → (b < 0 ∨ l < 0 ∨ b + l > xs.length) → ScanStays ws b l → ThrowsMIAE o) ∧
    (xs.length = ws.length → 0 ≤ b → 1 ≤ l → b + l ≤ xs.length →
      let ps := (slice xs b.toNat l.toNat).zip (slice ws b.toNat l.toNat)
      (¬ (ps.all (fun p => okW p.2) ∧ ps.any (fun p => dgt p.2 0)) → o.throwsExactly MIAE) ∧
      (ps.all (fun p => okW p.2) → ps.any (fun p => dgt p.2 0) → spec ps o))
  | _, _ => o.throwsExactly NAE

/-- An evaluate method of `cls` on a receiver of it; the argument arrays are left as they
    were; the receiver's state after the call is left open. -/
def OnSum (cls d : String) (spec : Program → Heap → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨cls, "evaluate", d⟩ (fun P args h o => ∀ r rest, args = r :: rest → spec P h rest o ∧ Kept P h rest o)

/-- A fold on a whole array (`whole`) and on a range (`f`), through the range checks; `f`
    gives none where the statement leaves the result open. -/
def Folds (cls : String) (whole : List JDouble → JDouble) (f : List JDouble → Option JDouble) : (Env → Program) → Prop := fun Q =>
  OnSum cls "([D)D" (fun P h rest o => ∀ v xs, rest = [v] → ArrOpt P h v xs →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys => RetD (whole ys)) o) Q ∧
  OnSum cls "([DII)D" (fun P h rest o => ∀ v xs b l, rest = [v, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys o => ∀ w, f ys = some w → RetD w o) o) Q

end Architect.Sums
