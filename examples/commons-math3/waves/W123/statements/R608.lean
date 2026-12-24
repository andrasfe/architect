/-
Root statement R608 (wave W123). LinearInterpolator.interpolate(x, y) (E8301, E8302):
DimensionMismatchException (exactly) for two lengths, then NumberIsTooSmallException
(exactly) for fewer than two points, then NonMonotonicSequenceException (exactly) unless x
is strictly increasing (Java's comparisons, as MathArrays.checkOrder); otherwise a new
PolynomialSplineFunction with knots x and, for each segment i, the polynomial
y[i] + m·t with m = (y[i+1] - y[i]) / (x[i+1] - x[i]) as the original computes it, trimmed as
W120's constructor does (Spl.lean: lineC). The arrays are left as they were. Left open: a
null array (the original throws NullPointerException).
SKETCH: see Spl.lean.
-/
import JVM
import Architect.Spl

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Poly Architect.Spl

def R608 : (Env → Program) → Prop := fun Q =>
  Root ⟨LI, "interpolate", "([D[D)" ++ PSFd⟩ (fun P args h o => Kept P h args o ∧
    ∀ r vx vy xs ys, args = [r, vx, vy] → DArr P h vx xs → DArr P h vy ys →
      (xs.length ≠ ys.length → o.throwsExactly DIM) ∧
      (xs.length = ys.length → xs.length < 2 → o.throwsExactly TOOSMALL) ∧
      (xs.length = ys.length → 2 ≤ xs.length → strictlyUp xs = false → o.throwsExactly NONMONO) ∧
      (xs.length = ys.length → 2 ≤ xs.length → strictlyUp xs = true →
        RetS P args xs ((List.range (xs.length - 1)).map (lineC xs ys)) o)) Q

end Architect.Roots
