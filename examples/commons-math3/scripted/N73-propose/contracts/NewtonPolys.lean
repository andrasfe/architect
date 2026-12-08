/-
Contract of the child NewtonPolys of PolynomialFunctionNewtonForm's split (wave W121,
DESIGN.md §3.8): for double[] a and c with c.length = n ≥ 1 and a.length = n + 1, with no
state, `nested(a, c, z)` returns R604's nested product (Newton.lean: nested) and
`ordinary(a, c)` a fresh array holding R605's normalC, bit for bit as Double.equals (any NaN
for a NaN value). The arrays are left as they were. Nothing else.
SKETCH: see harvest/waves/W121/lean/Newton.lean.
-/
import JVM
import Architect.Newton

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Newton

def NEWTONPOLYS : String := "org.apache.commons.math3.analysis.polynomials.NewtonPolys"

def NewtonPolysAt : Program → Prop := fun P =>
  ∀ h va vc as cs, DArr P h va as → DArr P h vc cs → cs ≠ [] → as.length = cs.length + 1 →
    (∀ z, ∃ o, RunsEntry P ⟨NEWTONPOLYS, "nested", "([D[DD)D"⟩ [va, vc, .double z] h o ∧ Kept P h [va, vc] o ∧
      RetD (nested as cs z) o) ∧
    (∃ o, RunsEntry P ⟨NEWTONPOLYS, "ordinary", "([D[D)[D"⟩ [va, vc] h o ∧ Kept P h [va, vc] o ∧
      RetDA P h [va, vc] (normalC as cs) o)

/-- For every environment. -/
def NewtonPolysC : (Env → Program) → Prop := fun Q => ∀ env, NewtonPolysAt (Q env)

end Architect.Contracts
