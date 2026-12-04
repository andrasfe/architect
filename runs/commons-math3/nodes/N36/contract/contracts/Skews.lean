/-
N36's contract (DESIGN.md §3.8), under N35 (Skewness.evaluate, wave W17): for a double[] x
and a range b, l inside it (0 ≤ b, 0 ≤ l, b + l ≤ length), `Skews.skewness(x, b, l)` is
`skewL (slice x b l)` (Skew.lean): NaN for fewer than three values, otherwise the skewness
as the original computes it. Bit for bit (as Double.equals); the array is left as it was.
Nothing else.
SKETCH: see harvest/waves/W17/lean/Skew.lean.
-/
import JVM
import Architect.Skew

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.Skew

def SKEWS : String := "org.apache.commons.math3.stat.descriptive.moment.Skews"

def SkewsAt : Program → Prop := fun P => ∀ h v xs (b l : Int), DArr P h v xs →
  0 ≤ b → 0 ≤ l → b + l ≤ xs.length →
  ∃ o, RunsEntry P ⟨SKEWS, "skewness", "([DII)D"⟩ [v, .int b, .int l] h o ∧ Kept P h [v] o ∧
    RetD (skewL (slice xs b.toNat l.toNat)) o

/-- For every environment. -/
def SkewsC : (Env → Program) → Prop := fun Q => ∀ env, SkewsAt (Q env)

end Architect.Contracts
