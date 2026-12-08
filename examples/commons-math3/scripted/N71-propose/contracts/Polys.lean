/-
Contract of the child Polys of PolynomialFunction's split (wave W120, DESIGN.md §3.8): on
double[] arguments that are not null and not empty, with no state, each method returns the
value or a fresh array that R600-R603's definitions give (Poly.lean), before the
constructor's trimming: `horner(c, x)` is horner; `sum(a, b)`, `difference(a, b)`,
`negated(a)`, `product(a, b)` and `derivative(c)` are the untrimmed term lists of addC,
subC, negC, mulC and derivRaw; `text(c)` is polyText of c. Doubles as Double.equals (any NaN
for a NaN value). The arguments are left as they were. Nothing else.
SKETCH: see harvest/waves/W120/lean/Poly.lean.
-/
import JVM
import Architect.Poly

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Poly

def POLYS : String := "org.apache.commons.math3.analysis.polynomials.Polys"

/-- A static method m of the child on non-empty double[] arguments vs whose contents are xss. -/
def On (P : Program) (m d : String) (spec : Heap → List Value → List (List JDouble) → Outcome → Prop) : Prop :=
  ∀ h vs xss, vs.length = xss.length → (∀ p ∈ vs.zip xss, DArr P h p.1 p.2 ∧ p.2 ≠ []) →
    ∃ o, RunsEntry P ⟨POLYS, m, d⟩ vs h o ∧ Kept P h vs o ∧ spec h vs xss o

def PolysAt : Program → Prop := fun P =>
  (∀ h v cs x, DArr P h v cs → cs ≠ [] →
    ∃ o, RunsEntry P ⟨POLYS, "horner", "([DD)D"⟩ [v, .double x] h o ∧ Kept P h [v] o ∧ RetD (horner cs x) o) ∧
  On P "sum" "([D[D)[D" (fun h vs xss o => ∀ a b, xss = [a, b] → RetDA P h vs (zipLong (· + ·) id a b) o) ∧
  On P "difference" "([D[D)[D" (fun h vs xss o => ∀ a b, xss = [a, b] → RetDA P h vs (zipLong (· - ·) (fun y => -y) a b) o) ∧
  On P "negated" "([D)[D" (fun h vs xss o => ∀ a, xss = [a] → RetDA P h vs (a.map (fun x => -x)) o) ∧
  On P "product" "([D[D)[D" (fun h vs xss o => ∀ a b, xss = [a, b] →
    RetDA P h vs ((List.range (a.length + b.length - 1)).map (mulAt a b)) o) ∧
  On P "derivative" "([D)[D" (fun h vs xss o => ∀ c, xss = [c] → RetDA P h vs (derivRaw c) o) ∧
  On P "text" "([D)Ljava/lang/String;" (fun h vs xss o => ∀ c, xss = [c] → ∀ t0 ws,
    coefStr P (c.getD 0 0) t0 → (∀ i, i < c.length → coefStr P (absD (c.getD i 0)) (ws.getD i "")) →
    ∃ v h', o = .ret v h' ∧ Str P h' v (polyText c t0 ws))

/-- For every environment. -/
def PolysC : (Env → Program) → Prop := fun Q => ∀ env, PolysAt (Q env)

end Architect.Contracts
