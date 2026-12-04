/-
Shared definitions of the root statements R105–R107 (wave W15) for the evaluate methods of
Commons Math's `SemiVariance` (stat.descriptive.moment): the downside or upside semivariance
of a range against a cutoff (by default the range's mean), with or without bias correction.

The original disagrees with its own Javadoc in several places: on a range it reads the
elements start..length-1 (not start..start+length-1), evaluate(values, start, length) takes
the mean of the range and then the semivariance of the whole array, its "empty" and "one
value" cases look at the array's length rather than the range's, and the downside sum also
takes values equal to the cutoff (so an infinite value against an equal cutoff gives NaN) and
NaN values. Where the two disagree, either answer is allowed (`Either`), so a refactoring may
follow the Javadoc; where they agree, the result is pinned as Double.equals (`RetD`: every NaN
alike, so a NaN result's bits are open).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Mom
import Architect.Sums

namespace Architect.SemiV
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums

def SEMI : String := "org.apache.commons.math3.stat.descriptive.moment.SemiVariance"
def DIRN : String := SEMI ++ "$Direction"
/-- The Direction type in a method descriptor. -/
def DIRD : String := "Lorg/apache/commons/math3/stat/descriptive/moment/SemiVariance$Direction;"

/-- The Javadoc's semivariance of the values ys against cutoff c: NaN for none, 0 for one,
    reading the Javadoc's "if the array is empty" and "if the array has length 1" as the
    designated values (the range), since the methods compute over the designated values; the
    original's reading by the array's length is `osv`, and either is allowed where they differ;
    otherwise Σ (y - c)² over the y strictly below c (downside, up = false) or strictly above
    it (upside), from 0 left to right, over n - 1 (corrected) or n. -/
def jsv (ys : List JDouble) (c : JDouble) (up corrected : Bool) : JDouble :=
  match ys with
  | [] => JDouble.nan
  | [_] => 0
  | _ =>
    let s := ys.foldl (fun s y => if (if up then dgt y c else dlt y c) then s + (y - c) * (y - c) else s) 0
    s / (if corrected then len ys - 1 else len ys)

/-- The original's six-argument evaluate on the array xs: NaN when the array is empty, 0 when
    it holds one value, otherwise the sum over the elements start .. length - 1 whose
    `y > c` equals `up` (so downside also takes y = c and NaN), over length - 1 or length. -/
def osv (xs : List JDouble) (c : JDouble) (up corrected : Bool) (st l : Nat) : JDouble :=
  match xs with
  | [] => JDouble.nan
  | [_] => 0
  | _ =>
    let s := ((xs.drop st).take (l - st)).foldl (fun s y => if dgt y c == up then s + (y - c) * (y - c) else s) 0
    s / (if corrected then JDouble.ofNat l - 1 else JDouble.ofNat l)

/-- The result is w or w' (pinned when they are the same double). -/
def Either (w w' : JDouble) (o : Outcome) : Prop := RetD w o ∨ RetD w' o

/-- `d` is a Direction, upside when up. -/
def DirOf (P : Program) (h : Heap) (d : Value) (up : Bool) : Prop := Observes P h d ⟨DIRN, "getDirection", "()Z"⟩ (.bool up)

/-- An evaluate method of SemiVariance on a receiver whose isBiasCorrected is `c` and whose
    getVarianceDirection is upside when `u`; the argument arrays are left as they were; the
    receiver's state after the call is left open. -/
def OnSemi (d : String) (spec : Program → Heap → List Value → Bool → Bool → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨SEMI, "evaluate", d⟩ (fun P args h o => ∀ r rest c u dv, args = r :: rest →
    Observes P h r ⟨SEMI, "isBiasCorrected", "()Z"⟩ (.bool c) →
    Observes P h r ⟨SEMI, "getVarianceDirection", "()" ++ DIRD⟩ dv → DirOf P h dv u →
    spec P h rest c u o ∧ Kept P h rest o)

end Architect.SemiV
