/-
N52's contract (DESIGN.md §3.8), under N51 (StandardDeviation.evaluate, wave W25): for a
double[] x holding xs and a range b, l inside it (0 ≤ b, 0 ≤ l, b + l ≤ length) and any
boolean c, `Deviations.sd(x, b, l, c)` is `sdOf (slice xs b l) (meanL (slice xs b l)) c`
and `Deviations.around(x, m, b, l, c)` is `sdOf (slice xs b l) m c` (Sd.lean: NaN for no
values, 0 for one, else Math.sqrt of the corrected two-pass variance, divisor n - 1 when c,
n otherwise). Bit for bit (as Double.equals); the array is left as it was. Nothing else.
SKETCH: see harvest/waves/W25/lean/Sd.lean.
-/
import JVM
import Architect.Sd

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sd

def DEVS : String := "org.apache.commons.math3.stat.descriptive.moment.Deviations"

def DeviationsAt : Program → Prop := fun P => ∀ h v xs (b l : Int) c, DArr P h v xs →
  0 ≤ b → 0 ≤ l → b + l ≤ xs.length →
  let ys := slice xs b.toNat l.toNat
  (∃ o, RunsEntry P ⟨DEVS, "sd", "([DIIZ)D"⟩ [v, .int b, .int l, .bool c] h o ∧ Kept P h [v] o ∧
    RetD (sdOf ys (meanL ys) c) o) ∧
  (∀ m, ∃ o, RunsEntry P ⟨DEVS, "around", "([DDIIZ)D"⟩ [v, .double m, .int b, .int l, .bool c] h o ∧ Kept P h [v] o ∧
    RetD (sdOf ys m c) o)

/-- For every environment. -/
def DeviationsC : (Env → Program) → Prop := fun Q => ∀ env, DeviationsAt (Q env)

end Architect.Contracts
