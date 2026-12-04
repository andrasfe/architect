/-
N30's contract (DESIGN.md §3.8), under N29 (Max and Min evaluate, wave W14): for a double[] x
and a nonempty range begin, length inside it, `Extremes.max(x, b, l)` and `min(x, b, l)` are
the folds of Max and Min over the range (Ext.lean: `maxL`, `minL`: from the first element,
skipping NaN, ties to the later value). Bit for bit (as Double.equals); the array is left as
it was. Nothing else.
SKETCH: see harvest/waves/W14/lean/Ext.lean.
-/
import JVM
import Architect.Ext

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.Ext

def EXTREMES : String := "org.apache.commons.math3.stat.descriptive.rank.Extremes"

def ECalls (P : Program) (m : String) (args : List Value) (h : Heap) (spec : Outcome → Prop) : Prop :=
  ∃ o, RunsEntry P ⟨EXTREMES, m, "([DII)D"⟩ args h o ∧ Kept P h args o ∧ spec o

def ExtremesAt : Program → Prop := fun P => ∀ h v xs b l, DArr P h v xs → 0 ≤ b → 1 ≤ l → b + l ≤ xs.length →
  ECalls P "max" [v, .int b, .int l] h (RetD (maxL (slice xs b.toNat l.toNat))) ∧
  ECalls P "min" [v, .int b, .int l] h (RetD (minL (slice xs b.toNat l.toNat)))

/-- For every environment. -/
def ExtremesC : (Env → Program) → Prop := fun Q => ∀ env, ExtremesAt (Q env)

end Architect.Contracts
