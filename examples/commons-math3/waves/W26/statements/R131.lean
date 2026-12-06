/-
Root statement R131 (wave W26). StatUtils.percentile(values, p) and percentile(values, begin, length, p): the p-th percentile as Percentile with its defaults computes it (W23, Quant.lean `Eval`): some MathIllegalArgumentException for a null array, a bad slice or p outside (0, 100]; NaN for an empty slice; the element for a slice of one; otherwise the class Javadoc's LEGACY estimate on the slice with any NaN kept above +∞ (the Javadoc's example) or removed (the original's default), a zero result of either sign (E2501, E2502, and Percentile's E2201). The array is left as it was. Left open: a slice end beyond the int range, p NaN.
SKETCH: see harvest/waves/W23/lean/Quant.lean.
-/
import JVM
import Architect.Quant

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Quant

def R131 : (Env → Program) → Prop := fun Q =>
  StaticS "percentile" "([DD)D" (fun P h args o => ∀ u p, args = [u, .double p] →
    (u = .null → o.throws MIAE) ∧ ∀ xs, DArr P h u xs → Eval P h u 0 xs.length p o) Q ∧
  StaticS "percentile" "([DIID)D" (fun P h args o => ∀ u b l p, args = [u, .int b, .int l, .double p] →
    Eval P h u b l p o) Q

end Architect.Roots
