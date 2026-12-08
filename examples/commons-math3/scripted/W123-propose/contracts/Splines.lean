/-
Contract of the child Splines of the split of LinearInterpolator and PolynomialSplineFunction
(wave W123, DESIGN.md §3.8), with no state: `slope(x0, y0, x1, y1)` returns
(y1 - y0) / (x1 - x0) (Double.equals; any NaN for a NaN value); `line(c0, c1)` a new
PolynomialFunction with coefficients trim [c0, c1]; `spline(k, ps)` a new
PolynomialSplineFunction with knots k and the polynomials ps, for k strictly increasing with
at least two knots and one polynomial per segment; `firstUnordered(x)` the first i ≥ 1 with
x[i] ≤ x[i-1], or -1; `inside(k, v)` whether neither v < k[0] nor v > k[n]; `at(k, ps, v)`,
for k with one polynomial per segment, segment segJ's polynomial at v - k[segJ] (Spl.lean,
the Javadoc's segment) when v is not NaN. Each method leaves its arrays, and the polynomials
in them, as they were, for every v. Nothing else.
SKETCH: see harvest/waves/W123/lean/Spl.lean.
-/
import JVM
import Architect.Spl

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Poly Architect.Spl

def SPLINES : String := "org.apache.commons.math3.analysis.polynomials.Splines"

/-- The knots array, the polynomial array and each polynomial are left as they were. -/
def Frame (P : Program) (h : Heap) (vk vp : Value) (ps : List Value) (pss : List (List JDouble)) (o : Outcome) : Prop :=
  Kept P h [vk] o ∧ ObjArr P o.heap vp ps ∧ ∀ p ∈ ps.zip pss, Pv P o.heap p.1 p.2

def SplinesAt : Program → Prop := fun P =>
  (∀ h x0 y0 x1 y1, ∃ o, RunsEntry P ⟨SPLINES, "slope", "(DDDD)D"⟩ [.double x0, .double y0, .double x1, .double y1] h o ∧
    RetD ((y1 - y0) / (x1 - x0)) o) ∧
  (∀ h c0 c1, ∃ o, RunsEntry P ⟨SPLINES, "line", "(DD)" ++ PFd⟩ [.double c0, .double c1] h o ∧ RetP P [] (trim [c0, c1]) o) ∧
  (∀ h vk vp ks ps pss, DArr P h vk ks → ObjArr P h vp ps → 2 ≤ ks.length → strictlyUp ks = true →
    ps.length + 1 = ks.length → (∀ p ∈ ps.zip pss, Pv P h p.1 p.2) → ps.length = pss.length →
    ∃ o, RunsEntry P ⟨SPLINES, "spline", "([D[" ++ PFd ++ ")" ++ PSFd⟩ [vk, vp] h o ∧ Frame P h vk vp ps pss o ∧
      RetS P [vk, vp] ks pss o) ∧
  (∀ h vx xs, DArr P h vx xs → ∃ o, RunsEntry P ⟨SPLINES, "firstUnordered", "([D)I"⟩ [vx] h o ∧ Kept P h [vx] o ∧
    RetI ((((List.range xs.length).filter (fun i => 1 ≤ i ∧ sle (xs.getD i 0) (xs.getD (i - 1) 0))).head?).map Int.ofNat |>.getD (-1)) o) ∧
  (∀ h vk ks v, DArr P h vk ks → ks ≠ [] → ∃ o, RunsEntry P ⟨SPLINES, "inside", "([DD)Z"⟩ [vk, .double v] h o ∧ Kept P h [vk] o ∧ RetZ (inside ks v) o) ∧
  (∀ h vk vp ks ps pss v, DArr P h vk ks → ObjArr P h vp ps → 2 ≤ ks.length → ps.length + 1 = ks.length →
    (∀ p ∈ ps.zip pss, Pv P h p.1 p.2) → ps.length = pss.length →
    ∃ o, RunsEntry P ⟨SPLINES, "at", "([D[" ++ PFd ++ "D)D"⟩ [vk, vp, .double v] h o ∧ Frame P h vk vp ps pss o ∧
      (v.isNaN = false → RetD (segVal ks pss (segJ ks v) v) o))

/-- For every environment. -/
def SplinesC : (Env → Program) → Prop := fun Q => ∀ env, SplinesAt (Q env)

end Architect.Contracts
