/-
N32's contract (DESIGN.md §3.8), under N31 (SemiVariance evaluate, wave W15): for a double[] x
and a range begin, length inside it, `Semis.mean(x, b, l)` is the two-pass mean of the range
(l ≥ 1), and `semi(x, c, d, corrected, b, l)` the Javadoc's semivariance of the range against
the cutoff c (SemiV.lean: `jsv`; upside when d is Direction.UPSIDE, downside when it is
DOWNSIDE). Bit for bit (as Double.equals); the array is left as it was. Nothing else.
SKETCH: see harvest/waves/W15/lean/SemiV.lean.
-/
import JVM
import Architect.SemiV

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.SemiV

def SEMIS : String := "org.apache.commons.math3.stat.descriptive.moment.Semis"

def SmCalls (P : Program) (m d : String) (args : List Value) (h : Heap) (spec : Outcome → Prop) : Prop :=
  ∃ o, RunsEntry P ⟨SEMIS, m, d⟩ args h o ∧ Kept P h args o ∧ spec o

def SemisAt : Program → Prop := fun P => ∀ h v xs b l, DArr P h v xs → 0 ≤ b → 0 ≤ l → b + l ≤ xs.length →
  (1 ≤ l → SmCalls P "mean" "([DII)D" [v, .int b, .int l] h (RetD (meanL (slice xs b.toNat l.toNat)))) ∧
  (∀ c d up corr, DirOf P h d up →
    SmCalls P "semi" ("([DD" ++ DIRD ++ "ZII)D") [v, .double c, d, .bool corr, .int b, .int l] h
      (RetD (jsv (slice xs b.toNat l.toNat) c up corr)))

/-- For every environment. -/
def SemisC : (Env → Program) → Prop := fun Q => ∀ env, SemisAt (Q env)

end Architect.Contracts
