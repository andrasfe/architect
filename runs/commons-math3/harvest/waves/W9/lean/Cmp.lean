/-
Shared definitions of the root statements R77–R83 (wave W9) for Commons Math's `Precision`
(comparison of doubles within a number of ulps, an absolute or a relative tolerance) and
the scalar helpers of `MathUtils` (Double.equals, reduce, copySign on int and long,
checkFinite). Doubles in Java's arithmetic (`JDouble`, as in Cx.lean); the distance in ulps
through `ordD` of Arr.lean, which puts adjacent doubles 1 apart and -0.0 with +0.0.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open) through `Root`, `DArr`, and
`JDouble.floor`, IEEE 754 roundToIntegralTowardNegative (FastMath.floor and Math.floor agree
with it on every double but a signaling NaN, which no statement reaches).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr

namespace Architect.Cmp
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def PR : String := "org.apache.commons.math3.util.Precision"
def MU : String := "org.apache.commons.math3.util.MathUtils"
def NFX : String := EX "NotFiniteNumberException"

/-- Precision.equals(x, y, n): neither NaN, and at most n - 1 doubles strictly between them
    (adjacent doubles are 1 apart, -0.0 and +0.0 are 0 apart; `withinUlps x y 1` is
    `near` of Arr.lean). -/
def withinUlps (x y : JDouble) (n : Int) : Bool := !x.isNaN && !y.isNaN && ((ordD x - ordD y).natAbs : Int) ≤ n

/-- |y - x| ≤ eps in Java's doubles (false when anything is NaN). -/
def absWithin (x y eps : JDouble) : Bool := !(dgt (absD (y - x)) eps) && !(absD (y - x)).isNaN && !eps.isNaN

/-- |(x - y) / max(|x|, |y|)| ≤ eps in Java's doubles. -/
def relWithin (x y eps : JDouble) : Bool :=
  let r := absD ((x - y) / maxD (absD x) (absD y))
  !(dgt r eps) && !r.isNaN && !eps.isNaN

/-- The one case where the Javadoc and the code of equals(x, y, maxUlps) disagree: maxUlps = 0
    and x, y the same double or the two zeros (the Javadoc counts -1 doubles between, so false;
    the code compares the distance 0 with 0, so true). Left open. -/
def UlpsOpen (x y : JDouble) (n : Int) : Prop := n = 0 ∧ ¬ x.isNaN ∧ ¬ y.isNaN ∧ ordD x = ordD y

/-- A static entry of class c with the given result. -/
def StaticC (c m d : String) (spec : List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨c, m, d⟩ (fun _ args _ o => spec args o)

/-- An int result with the sign of s: < 0, 0 or > 0. -/
def RetSign (s : Int) (o : Outcome) : Prop := ∃ n h, o = .ret (.int n) h ∧ Int.sign n = Int.sign s

end Architect.Cmp
