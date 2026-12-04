/-
Root statement R128 (wave W23). Percentile.setQuantile(p) on a Percentile with the defaults (as for R127): for p in (0, 100], returns and getQuantile() then gives p; for p outside it (not NaN), some MathIllegalArgumentException and the quantile is left as it was (E2205). Left open: p NaN (the Javadoc rejects it, the original accepts it).
SKETCH: see Quant.lean.
-/
import JVM
import Architect.Quant

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Quant

def R128 : (Env → Program) → Prop := fun Q =>
  OnPct "setQuantile" "(D)V" (fun P h r q rest o => ∀ p, rest = [.double p] → p.isNaN = false →
    (dlt 0 p ∧ !(dlt 100 p) → ∃ h' a, o = .ret .void h' ∧ Observes P h' r ⟨PCT, "getQuantile", "()D"⟩ (.double a) ∧ sameD a p) ∧
    (¬ (dlt 0 p ∧ !(dlt 100 p)) → o.throws MIAE ∧
      ∃ a, Observes P o.heap r ⟨PCT, "getQuantile", "()D"⟩ (.double a) ∧ sameD a q)) Q

end Architect.Roots
