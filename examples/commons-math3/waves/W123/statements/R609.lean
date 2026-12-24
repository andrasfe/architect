/-
Root statement R609 (wave W123). PolynomialSplineFunction (E8303-E8309): value(v) throws
OutOfRangeException (exactly) when v < k[0] or v > k[n], else returns segment j's polynomial
(W120's horner) at v - k[j], for j the segment that holds v as the Javadoc defines it or as
the original's binary search finds it (they differ only for zeros of opposite signs; both
allowed; where the original finds no segment, v = -0.0 below a first knot 0.0, it throws
ArrayIndexOutOfBoundsException, also allowed so that a split may fix it); for a NaN v, or a spline with a NaN knot, the value is
left open. isValidPoint(v) is whether neither v < k[0]
nor v > k[n]; getN() is n; getKnots() a fresh copy of the knots; getPolynomials() a fresh
array of the segment polynomials; polynomialSplineDerivative() and derivative() a new spline
on the same knots whose polynomials are the segments' W120 derivatives. The receiver keeps
its knots and polynomials.
SKETCH: see Spl.lean.
-/
import JVM
import Architect.Spl

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Poly Architect.Spl

def R609 : (Env → Program) → Prop := fun Q =>
  OnS "value" "(D)D" (fun P h args ks pss rest o => ∀ v, rest = [.double v] → v.isNaN = false → noNaN ks = true →
    (inside ks v = false → o.throwsExactly OUTRANGE) ∧
    (inside ks v = true → RetD (segVal ks pss (segJ ks v) v) o ∨
      (match segC ks v with | some c => RetD (segVal ks pss c v) o | none => o.throwsExactly SEGOOB))) Q ∧
  OnS "isValidPoint" "(D)Z" (fun P h args ks pss rest o => ∀ v, rest = [.double v] → RetZ (inside ks v) o) Q ∧
  OnS "getN" "()I" (fun P h args ks pss rest o => RetI (pss.length) o) Q ∧
  OnS "getKnots" "()[D" (fun P h args ks pss rest o => RetDA P h args ks o) Q ∧
  OnS "getPolynomials" ("()[" ++ PFd) (fun P h args ks pss rest o =>
    ∃ a h' ps, o = .ret a h' ∧ a ∉ args ∧ Fresh h a ∧ ObjArr P h' a ps ∧ ps.length = pss.length ∧
      ∀ p ∈ ps.zip pss, Pv P h' p.1 p.2) Q ∧
  OnS "polynomialSplineDerivative" ("()" ++ PSFd) (fun P h args ks pss rest o =>
    RetS P args ks (pss.map (fun cs => trim (derivRaw cs))) o) Q ∧
  OnS "derivative" ("()" ++ UFd) (fun P h args ks pss rest o =>
    RetS P args ks (pss.map (fun cs => trim (derivRaw cs))) o) Q

end Architect.Roots
