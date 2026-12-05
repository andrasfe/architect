/-
N50's contract (DESIGN.md §3.8), under N49 (Kurtosis.evaluate, wave W24): for a double[] x
and a range b, l inside it (0 ≤ b, 0 ≤ l, b + l ≤ length), `Kurts.kurtosis(x, b, l)` is
`kurtL (slice x b l)` (Kurt.lean): NaN for fewer than four values, otherwise the kurtosis
as the original computes it. Bit for bit (as Double.equals); the array is left as it was.
Nothing else.
SKETCH: see harvest/waves/W24/lean/Kurt.lean.
-/
import JVM
import Architect.Kurt

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.Kurt

def KURTS : String := "org.apache.commons.math3.stat.descriptive.moment.Kurts"

def KurtsAt : Program → Prop := fun P => ∀ h v xs (b l : Int), DArr P h v xs →
  0 ≤ b → 0 ≤ l → b + l ≤ xs.length →
  ∃ o, RunsEntry P ⟨KURTS, "kurtosis", "([DII)D"⟩ [v, .int b, .int l] h o ∧ Kept P h [v] o ∧
    RetD (kurtL (slice xs b.toNat l.toNat)) o

/-- For every environment. -/
def KurtsC : (Env → Program) → Prop := fun Q => ∀ env, KurtsAt (Q env)

end Architect.Contracts
