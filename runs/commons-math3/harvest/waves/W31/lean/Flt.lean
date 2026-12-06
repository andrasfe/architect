/-
Shared definitions of the root statements R137–R139 (wave W31) for the float comparisons of
Commons Math's `Precision` (within a number of ulps, within an absolute tolerance) and
`MathUtils.copySign` on byte and short. Floats in Java's arithmetic (`JFloat`, as `JDouble`
for doubles: `bits : UInt32`, `isNaN`, subtraction rounded to float); argument values
`.float`, `.byte` and `.short` as `.double` and `.int`. The distance in ulps through `ordF`,
which puts adjacent floats 1 apart and -0.0f with +0.0f, as `ordD` of Arr.lean for doubles.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open) through `Root`.
-/
import JVM
import Architect.Cmp

namespace Architect.Flt
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp

/-- The position of a float on the line of floats: its magnitude bits, negated for a set sign
    bit (so -0.0f and +0.0f are both 0). -/
def ordF (x : JFloat) : Int :=
  let m : Int := (x.bits &&& 0x7FFFFFFF).toNat
  if x.bits &&& 0x80000000 = 0 then m else -m

/-- Precision.equals(x, y, n) on floats: neither NaN, and at most n - 1 floats strictly
    between them. -/
def withinUlpsF (x y : JFloat) (n : Int) : Bool := !x.isNaN && !y.isNaN && ((ordF x - ordF y).natAbs : Int) ≤ n

/-- As `UlpsOpen` of Cmp.lean: maxUlps = 0 and x, y the same float or the two zeros, where the
    Javadoc (maxUlps - 1 = -1 floats allowed between, 0 lie between, so false) and the code (distance 0 ≤ 0, so true) disagree. -/
def UlpsOpenF (x y : JFloat) (n : Int) : Prop := n = 0 ∧ ¬ x.isNaN ∧ ¬ y.isNaN ∧ ordF x = ordF y

def absF (x : JFloat) : JFloat := JFloat.ofBits (x.bits &&& 0x7FFFFFFF)

/-- |y - x| ≤ eps in Java's floats (false when anything is NaN). -/
def absWithinF (x y eps : JFloat) : Bool := !(eps < absF (y - x)) && !(absF (y - x)).isNaN && !eps.isNaN

end Architect.Flt
