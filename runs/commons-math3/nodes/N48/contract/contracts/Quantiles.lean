/-
N48's contract (DESIGN.md §3.8), under N47 (Percentile evaluate and setQuantile, wave W23):
for a double[] x holding xs, a slice [b, b + l) inside it, p in (0, 100], the LEGACY estimation
type, the REMOVED NaN strategy, a KthSelector k with the default pivoting (Quant.lean:
`DefaultSel`), any pivot cache c and stored = false, `Quantiles.estimate(x, b, l, p, LEGACY,
REMOVED, k, c, false)` returns NaN when the slice holds nothing but NaN (or nothing), and otherwise the
class Javadoc's LEGACY estimate (Quant.lean: `legacy`) on the slice with its NaNs removed and
sorted as Double.compareTo; bit for bit, but a zero result may have either sign. The array is
left as it was. Nothing for other configurations or for the stored data.
SKETCH: see harvest/waves/W23/lean/Quant.lean.
-/
import JVM
import Architect.Quant

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Quant

def QUANTILES : String := "org.apache.commons.math3.stat.descriptive.rank.Quantiles"
def QD : String := "([DIIDL" ++ ET.replace "." "/" ++ ";L" ++ NS.replace "." "/" ++ ";L" ++ KS.replace "." "/" ++ ";[IZ)D"

def QuantilesAt : Program → Prop := fun P =>
  ∀ h v xs b l p e s k c, DArr P h v xs → 0 ≤ b → 0 ≤ l → b + l ≤ xs.length →
    dlt 0 p ∧ !(dlt 100 p) → EnumIs P h e ET "LEGACY" → EnumIs P h s NS "REMOVED" → DefaultSel P h k →
    ∃ o, RunsEntry P ⟨QUANTILES, "estimate", QD⟩ [v, .int b, .int l, .double p, e, s, k, c, .bool false] h o ∧
      Kept P h [v] o ∧
      let ys := ((xs.drop b.toNat).take l.toNat).filter (fun x => !x.isNaN)
      ∃ r h', o = .ret (.double r) h' ∧
        (if ys = [] then r.isNaN else sameZ r (legacy p (sortCmp ys)))

/-- For every environment. -/
def QuantilesC : (Env → Program) → Prop := fun Q => ∀ env, QuantilesAt (Q env)

end Architect.Contracts
