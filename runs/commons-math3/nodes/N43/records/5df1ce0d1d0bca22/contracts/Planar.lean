/-
N44's contract (DESIGN.md §3.8), under N43 (Vector2D, wave W21): on any doubles,
`Planar.norm1(x, y)` is norm12, `normSq` is normSq2, `normInf` is normInf2 (V2.lean);
`combine2(a1, b1, a2, b2)` is lcPairs [(a1, b1), (a2, b2)] (Lin.lean); `hash(x, y)` is hash2
of the components with -0.0 read as +0.0. Bit for bit (as Double.equals). Nothing else.
SKETCH: see harvest/waves/W21/lean/V2.lean.
-/
import JVM
import Architect.V2

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3 Architect.V2

def PLANAR : String := "org.apache.commons.math3.geometry.euclidean.twod.Planar"

def PlanarAt : Program → Prop := fun P =>
  (∀ h x y, ∃ o, RunsEntry P ⟨PLANAR, "norm1", "(DD)D"⟩ [.double x, .double y] h o ∧ RetD (norm12 ⟨x, y⟩) o) ∧
  (∀ h x y, ∃ o, RunsEntry P ⟨PLANAR, "normSq", "(DD)D"⟩ [.double x, .double y] h o ∧ RetD (normSq2 ⟨x, y⟩) o) ∧
  (∀ h x y, ∃ o, RunsEntry P ⟨PLANAR, "normInf", "(DD)D"⟩ [.double x, .double y] h o ∧ RetD (normInf2 ⟨x, y⟩) o) ∧
  (∀ h a1 b1 a2 b2, ∃ o, RunsEntry P ⟨PLANAR, "combine2", "(DDDD)D"⟩ [.double a1, .double b1, .double a2, .double b2] h o ∧
    RetD (lcPairs [(a1, b1), (a2, b2)]) o) ∧
  (∀ h x y, ∃ o, RunsEntry P ⟨PLANAR, "hash", "(DD)I"⟩ [.double x, .double y] h o ∧ RetI (hash2 (plusZero2 ⟨x, y⟩)) o)

/-- For every environment. -/
def PlanarC : (Env → Program) → Prop := fun Q => ∀ env, PlanarAt (Q env)

end Architect.Contracts
