/-
N54's contract (DESIGN.md §3.8), under N53 (StatUtils.percentile, wave W26): for a double[] x
holding xs, a slice [b, b + l) inside it and p in (0, 100], `Pcts.legacy(x, b, l, p)` returns
NaN when the slice holds nothing but NaN (or nothing), and otherwise the class Javadoc's
LEGACY estimate (Quant.lean: `legacy`) on the slice with its NaNs removed and sorted as
Double.compareTo; bit for bit, but a zero result may have either sign. The array is left as
it was. Nothing else.
SKETCH: see harvest/waves/W23/lean/Quant.lean.
-/
import JVM
import Architect.Quant

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Quant

def PCTS : String := "org.apache.commons.math3.stat.Pcts"

def PctsAt : Program → Prop := fun P =>
  ∀ h v xs b l p, DArr P h v xs → 0 ≤ b → 0 ≤ l → b + l ≤ xs.length → dlt 0 p ∧ !(dlt 100 p) →
    ∃ o, RunsEntry P ⟨PCTS, "legacy", "([DIID)D"⟩ [v, .int b, .int l, .double p] h o ∧
      Kept P h [v] o ∧
      let ys := ((xs.drop b.toNat).take l.toNat).filter (fun x => !x.isNaN)
      ∃ r h', o = .ret (.double r) h' ∧
        (if ys = [] then r.isNaN else sameZ r (legacy p (sortCmp ys)))

/-- For every environment. -/
def PctsC : (Env → Program) → Prop := fun Q => ∀ env, PctsAt (Q env)

end Architect.Contracts
