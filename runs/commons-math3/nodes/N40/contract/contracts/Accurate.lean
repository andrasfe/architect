/-
N40's contract (DESIGN.md §3.8), under N39 (MathArrays.linearCombination, wave W19): for two
double[] a and b of one length n, `Accurate.dot(a, b)` is `lcArrays (a.zip b)` when n ≥ 1,
and `Accurate.terms(a, b)` is `lcPairs (a.zip b)` when n ≥ 2 (Lin.lean). Bit for bit (as
Double.equals); the arrays are left as they were. Nothing else.
SKETCH: see harvest/waves/W19/lean/Lin.lean.
-/
import JVM
import Architect.Lin

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin

def ACCURATE : String := "org.apache.commons.math3.util.Accurate"

def AccurateAt : Program → Prop := fun P =>
  (∀ h u v xs ys, DArr P h u xs → DArr P h v ys → xs.length = ys.length → 1 ≤ xs.length →
    ∃ o, RunsEntry P ⟨ACCURATE, "dot", "([D[D)D"⟩ [u, v] h o ∧ Kept P h [u, v] o ∧ RetD (lcArrays (xs.zip ys)) o) ∧
  (∀ h u v xs ys, DArr P h u xs → DArr P h v ys → xs.length = ys.length → 2 ≤ xs.length →
    ∃ o, RunsEntry P ⟨ACCURATE, "terms", "([D[D)D"⟩ [u, v] h o ∧ Kept P h [u, v] o ∧ RetD (lcPairs (xs.zip ys)) o)

/-- For every environment. -/
def AccurateC : (Env → Program) → Prop := fun Q => ∀ env, AccurateAt (Q env)

end Architect.Contracts
