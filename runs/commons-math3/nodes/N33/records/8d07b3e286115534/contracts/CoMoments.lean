/-
N34's contract (DESIGN.md §3.8), under N33 (Covariance of two arrays, wave W16): for double[]
x and y of one length n ≥ 2, `CoMoments.covariance(x, y, c)` is `covL x y c` (Cov.lean): the
two-pass means, the running mean of the products of the deviations, and, when c, that times
n / (n - 1). Bit for bit (as Double.equals); the arrays are left as they were. Nothing else.
SKETCH: see harvest/waves/W16/lean/Cov.lean.
-/
import JVM
import Architect.Cov

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.Cov

def COMOMENTS : String := "org.apache.commons.math3.stat.correlation.CoMoments"

def CoMomentsAt : Program → Prop := fun P => ∀ h v w xs ys c, DArr P h v xs → DArr P h w ys →
  xs.length = ys.length → 2 ≤ xs.length →
  ∃ o, RunsEntry P ⟨COMOMENTS, "covariance", "([D[DZ)D"⟩ [v, w, .bool c] h o ∧ Kept P h [v, w] o ∧ RetD (covL xs ys c) o

/-- For every environment. -/
def CoMomentsC : (Env → Program) → Prop := fun Q => ∀ env, CoMomentsAt (Q env)

end Architect.Contracts
