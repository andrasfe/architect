/-
Shared definitions of the root statements R604–R605 (wave W121) for Commons Math's
`PolynomialFunctionNewtonForm` (analysis.polynomials): a polynomial in Newton form,
a[0] + (z - c[0]) (a[1] + (z - c[1]) (... a[n])), with n = c.length centers. Bit for bit in
IEEE double, as the original computes it: the value by nested multiplication from a[n]
(`nested`), the coefficients of the ordinary form by the original's O(n²) update
(`normalC`). A receiver is read through its getters getNewtonCoefficients and getCenters
(`Nv`), which return copies of what the constructor was given.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open), `Observes` and `DArr`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr

namespace Architect.Newton
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def NF : String := "org.apache.commons.math3.analysis.polynomials.PolynomialFunctionNewtonForm"

/-- v is a PolynomialFunctionNewtonForm whose getters return arrays holding as and cs. -/
def Nv (P : Program) (h : Heap) (v : Value) (as cs : List JDouble) : Prop :=
  (∃ x h', Observes P h v ⟨NF, "getNewtonCoefficients", "()[D"⟩ x ∧ DArr P h' x as) ∧
  (∃ y h', Observes P h v ⟨NF, "getCenters", "()[D"⟩ y ∧ DArr P h' y cs)

/-- Nested multiplication: value = a[n], then a[i] + (z - c[i]) · value for i = n-1 down to 0. -/
def nested (as cs : List JDouble) (z : JDouble) : JDouble :=
  (List.range cs.length).reverse.foldl (fun v i => as.getD i 0 + (z - cs.getD i 0) * v) (as.getD cs.length 0)

/-- The ordinary coefficients, as computeCoefficients updates them: start from
    [a[n], 0, ..., 0]; for i = n-1 down to 0, first coef[j] := coef[j-1] - c[i] · coef[j] for
    j = n-i down to 1, then coef[0] := a[i] - c[i] · coef[0]. -/
def normalC (as cs : List JDouble) : List JDouble :=
  let n := cs.length
  let start : List JDouble := (as.getD n 0) :: List.replicate n 0
  (List.range n).reverse.foldl (fun coef i =>
    let ci := cs.getD i 0
    let upd := (List.range (n - i)).reverse.foldl (fun k jm =>
      let j := jm + 1
      k.set j (k.getD (j - 1) 0 - ci * k.getD j 0)) coef
    upd.set 0 (as.getD i 0 - ci * upd.getD 0 0)) start

/-- The checks of verifyInputArray, in the original's order: NullArgumentException (exactly)
    when a, then c, is null; NoDataException (exactly) when either is empty;
    DimensionMismatchException (exactly) unless a.length = c.length + 1; otherwise spec. -/
def Checked (P : Program) (h : Heap) (va vc : Value) (spec : List JDouble → List JDouble → Outcome → Prop) (o : Outcome) : Prop :=
  ((va = .null ∨ vc = .null) → o.throwsExactly NAE) ∧
  (∀ as cs, DArr P h va as → DArr P h vc cs →
    ((as = [] ∨ cs = []) → o.throwsExactly NODATA) ∧
    (as ≠ [] → cs ≠ [] → as.length ≠ cs.length + 1 → o.throwsExactly DIM) ∧
    (as.length = cs.length + 1 → cs ≠ [] → spec as cs o))

/-- An instance entry m on a receiver whose getters give as and cs; the receiver keeps them. -/
def OnN (m d : String) (spec : Program → Heap → List Value → List JDouble → List JDouble → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨NF, m, d⟩ (fun P args h o => (∀ w as cs, w ∈ args → Nv P h w as cs → Nv P o.heap w as cs) ∧
    ∀ r as cs rest, args = r :: rest → Nv P h r as cs → spec P h args as cs rest o)

/-- A static entry m; the argument arrays are left as they were. -/
def StaticN (m d : String) (spec : Program → Heap → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨NF, m, d⟩ (fun P args h o => Kept P h args o ∧ spec P h args o)

end Architect.Newton
