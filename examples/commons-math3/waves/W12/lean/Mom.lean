/-
Shared definitions of the root statements R95–R98 (wave W12) for the evaluate methods of
Commons Math's `Mean` and `Variance` (stat.descriptive.moment): bit for bit in IEEE double,
on a whole array or a range, unweighted or weighted, and (Variance) around a given mean.
The unweighted formulas and range checks are those of StatUtils (Stats.lean: `meanL`,
`varOf`, `Ranged`); here the weighted ones and the receivers.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats

namespace Architect.Mom
open JVM Architect.Fraction Architect.Cx Architect.Stats

def MEAN : String := "org.apache.commons.math3.stat.descriptive.moment.Mean"
def VAR : String := "org.apache.commons.math3.stat.descriptive.moment.Variance"
def MIAE : String := EX "MathIllegalArgumentException"

/-- The weighted two-pass mean of the pairs (x, w): Σ x·w / Σ w, corrected by
    Σ w·(x - that) / Σ w; each sum from 0, left to right. -/
def wmeanL (ps : List (JDouble × JDouble)) : JDouble :=
  let sw := ps.foldl (fun s p => s + p.2) 0
  let xbar := ps.foldl (fun s p => s + p.1 * p.2) 0 / sw
  xbar + ps.foldl (fun c p => c + p.2 * (p.1 - xbar)) 0 / sw

/-- The weighted corrected two-pass variance around m (two or more pairs): the sums
    Σ w·(x - m)², Σ w·(x - m) and Σ w, divisor Σ w - 1 or Σ w. -/
def wvarL (ps : List (JDouble × JDouble)) (m : JDouble) (corrected : Bool) : JDouble :=
  let acc := ps.foldl (fun s p => s + p.2 * ((p.1 - m) * (p.1 - m))) 0
  let acc2 := ps.foldl (fun s p => s + p.2 * (p.1 - m)) 0
  let sw := ps.foldl (fun s p => s + p.2) 0
  (acc - (acc2 * acc2 / sw)) / (if corrected then sw - 1 else sw)

/-- 0 for one pair, otherwise wvarL. -/
def wvarOf (ps : List (JDouble × JDouble)) (m : JDouble) (corrected : Bool) : JDouble :=
  match ps with
  | [_] => 0
  | _ => wvarL ps m corrected

/-- A usable weight: not NaN, not infinite, not negative. -/
def okW (w : JDouble) : Bool := !w.isNaN && !w.isInf && !(dlt w 0)

/-- The checks of the weighted forms, in the original's order: a null array
    (NullArgumentException), arrays of two lengths (DimensionMismatchException); then on a
    valid range, a weight that is NaN, infinite or negative, or no positive weight (an empty
    range has none): MathIllegalArgumentException; then `spec` on the pairs of the range.
    An invalid range is left open (the original reads the weights before checking it). -/
def WRanged (xs ws : Option (List JDouble)) (b l : Int) (spec : List (JDouble × JDouble) → Outcome → Prop) (o : Outcome) : Prop :=
  match xs, ws with
  | some xs, some ws =>
    (xs.length ≠ ws.length → o.throwsExactly DIM) ∧
    (xs.length = ws.length → 0 ≤ b → 0 ≤ l → b + l ≤ xs.length →
      let ps := (slice xs b.toNat l.toNat).zip (slice ws b.toNat l.toNat)
      (¬ (ps.all (fun p => okW p.2) ∧ ps.any (fun p => dgt p.2 0)) → o.throwsExactly MIAE) ∧
      (ps.all (fun p => okW p.2) → ps.any (fun p => dgt p.2 0) → spec ps o))
  | _, _ => o.throwsExactly NAE

/-- An evaluate method of Mean (`cls = MEAN`) or Variance on a receiver; `corrected` is the
    receiver's isBiasCorrected (false for Mean). The argument arrays are left as they were;
    the receiver's state after the call is left open. -/
def OnStat (cls d : String) (spec : Program → Heap → List Value → Bool → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨cls, "evaluate", d⟩ (fun P args h o => ∀ r rest c, args = r :: rest →
    (cls = MEAN ∧ c = false ∨ cls = VAR ∧ Observes P h r ⟨VAR, "isBiasCorrected", "()Z"⟩ (.bool c)) →
    spec P h rest c o ∧ Kept P h rest o)

end Architect.Mom
