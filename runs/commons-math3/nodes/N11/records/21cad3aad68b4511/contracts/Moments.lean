/-
N12's contract (DESIGN.md §3.8), under N11 (StatUtils' descriptive statistics, wave W5):
for a valid range of a non-null double array (0 ≤ begin, 0 ≤ length, begin + length ≤ its
length), `Moments.sum`, `sumSq` and `product` return the folds of Stats.lean; for a
nonempty range `mean`, `max` and `min` return `meanL` and `extremeL`; for at least two
values `variance(values, mean, begin, length, corrected)` returns `varL`; for two arrays of
the same length `sumOfDifferences` returns the sum of x[i] - y[i], and for at least two
pairs `varianceOfDifferences` the corrected variance of the differences around the given
mean. Each bit for bit (as Double.equals), leaving the arrays as they were. Nothing else.
SKETCH: see harvest/waves/W5/lean/Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats

def MO : String := "org.apache.commons.math3.stat.Moments"

/-- A valid nonempty-or-not range of xs. -/
def Valid (xs : List JDouble) (b l : Int) : Prop := 0 ≤ b ∧ 0 ≤ l ∧ b + l ≤ xs.length

def Kernel (m : String) (min : Nat) (f : List JDouble → JDouble) : (Env → Program) → Prop := fun Q =>
  ∀ env h v xs b l, DArr (Q env) h v xs → Valid xs b l → min ≤ l →
    ∃ o, RunsEntry (Q env) ⟨MO, m, "([DII)D"⟩ [v, .int b, .int l] h o ∧
      RetD (f (slice xs b.toNat l.toNat)) o ∧ Kept (Q env) h [v, .int b, .int l] o

def MomentsC : (Env → Program) → Prop := fun Q =>
  Kernel "sum" 0 sumL Q ∧ Kernel "sumSq" 0 sumSqL Q ∧ Kernel "product" 0 prodL Q ∧
  Kernel "mean" 1 meanL Q ∧
  Kernel "max" 1 (extremeL dgt) Q ∧ Kernel "min" 1 (extremeL dlt) Q ∧
  (∀ env h v xs mu b l c, DArr (Q env) h v xs → Valid xs b l → 2 ≤ l →
    ∃ o, RunsEntry (Q env) ⟨MO, "variance", "([DDIIZ)D"⟩ [v, .double mu, .int b, .int l, .int (if c then 1 else 0)] h o ∧
      RetD (varL (slice xs b.toNat l.toNat) mu c) o ∧ Kept (Q env) h [v, .double mu, .int b, .int l] o) ∧
  (∀ env h u v xs ys, DArr (Q env) h u xs → DArr (Q env) h v ys → xs.length = ys.length →
    ∃ o, RunsEntry (Q env) ⟨MO, "sumOfDifferences", "([D[D)D"⟩ [u, v] h o ∧
      RetD ((xs.zip ys).foldl (fun s p => s + (p.1 - p.2)) 0) o ∧ Kept (Q env) h [u, v] o) ∧
  (∀ env h u v xs ys md, DArr (Q env) h u xs → DArr (Q env) h v ys → xs.length = ys.length → 2 ≤ xs.length →
    ∃ o, RunsEntry (Q env) ⟨MO, "varianceOfDifferences", "([D[DD)D"⟩ [u, v, .double md] h o ∧
      RetD (varL ((xs.zip ys).map (fun p => p.1 - p.2)) md true) o ∧ Kept (Q env) h [u, v] o)

end Architect.Contracts
