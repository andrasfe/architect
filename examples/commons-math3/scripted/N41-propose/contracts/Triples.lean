/-
N42's contract (DESIGN.md §3.8), under N41 (Vector3D, wave W20): on any doubles,
`Triples.norm1(x, y, z)` is norm1T, `normSq` is normSqT, `normInf` is normInfT (V3.lean);
`combine2(a1, b1, a2, b2)` is lcPairs [(a1, b1), (a2, b2)] and `dot3(a1, b1, a2, b2, a3, b3)`
is lcPairs [(a1, b1), (a2, b2), (a3, b3)] (Lin.lean); `hash(x, y, z)` is hashT of the
components with -0.0 read as +0.0. Bit for bit (as Double.equals). Nothing else.
SKETCH: see harvest/waves/W20/lean/V3.lean.
-/
import JVM
import Architect.V3

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3

def TRIPLES : String := "org.apache.commons.math3.geometry.euclidean.threed.Triples"

def TriplesAt : Program → Prop := fun P =>
  (∀ h x y z, ∃ o, RunsEntry P ⟨TRIPLES, "norm1", "(DDD)D"⟩ [.double x, .double y, .double z] h o ∧ RetD (norm1T ⟨x, y, z⟩) o) ∧
  (∀ h x y z, ∃ o, RunsEntry P ⟨TRIPLES, "normSq", "(DDD)D"⟩ [.double x, .double y, .double z] h o ∧ RetD (normSqT ⟨x, y, z⟩) o) ∧
  (∀ h x y z, ∃ o, RunsEntry P ⟨TRIPLES, "normInf", "(DDD)D"⟩ [.double x, .double y, .double z] h o ∧ RetD (normInfT ⟨x, y, z⟩) o) ∧
  (∀ h a1 b1 a2 b2, ∃ o, RunsEntry P ⟨TRIPLES, "combine2", "(DDDD)D"⟩ [.double a1, .double b1, .double a2, .double b2] h o ∧
    RetD (lcPairs [(a1, b1), (a2, b2)]) o) ∧
  (∀ h a1 b1 a2 b2 a3 b3, ∃ o, RunsEntry P ⟨TRIPLES, "dot3", "(DDDDDD)D"⟩
    [.double a1, .double b1, .double a2, .double b2, .double a3, .double b3] h o ∧
    RetD (lcPairs [(a1, b1), (a2, b2), (a3, b3)]) o) ∧
  (∀ h x y z, ∃ o, RunsEntry P ⟨TRIPLES, "hash", "(DDD)I"⟩ [.double x, .double y, .double z] h o ∧ RetI (hashT (plusZero ⟨x, y, z⟩)) o)

/-- For every environment. -/
def TriplesC : (Env → Program) → Prop := fun Q => ∀ env, TriplesAt (Q env)

end Architect.Contracts
