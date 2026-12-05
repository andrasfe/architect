/-
Root statement R127 (wave W23). Percentile.evaluate(values, begin, length, p), evaluate(values, p) (= begin 0, the whole array, after checking values) and evaluate(values, begin, length) (= p the receiver's quantile), on a Percentile with the defaults as Percentile(q) and Median() make them (class Percentile or Median, LEGACY estimation, NaNs REMOVED, the default KthSelector; Median() has quantile 50): some MathIllegalArgumentException for a null array, a bad slice or p outside (0, 100]; NaN for an empty slice; the element itself for a slice of one (whatever p); otherwise the class Javadoc's estimate (pos = p(n + 1)/100, lower + d·(upper − lower), in IEEE double as the original computes it: p/100, then times n + 1), on the slice sorted as Double.compareTo with any NaN kept above +∞ as the Javadoc's example has it, or with NaNs removed as the original's default does (a zero result of either sign); the two agree on a slice without NaN (E2201-E2204). The array and the receiver's quantile are left as they were. Left open: a slice end beyond the int range, p NaN.
SKETCH: see Quant.lean.
-/
import JVM
import Architect.Quant

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Quant

def KeepsQ (P : Program) (r : Value) (q : JDouble) (o : Outcome) : Prop :=
  ∀ x h', o = .ret x h' → ∃ a, Observes P h' r ⟨PCT, "getQuantile", "()D"⟩ (.double a) ∧ sameD a q

def R127 : (Env → Program) → Prop := fun Q =>
  OnPct "evaluate" "([DIID)D" (fun P h r q rest o => ∀ u b l p, rest = [u, .int b, .int l, .double p] →
    KeepsQ P r q o ∧ Eval P h u b l p o) Q ∧
  OnPct "evaluate" "([DD)D" (fun P h r q rest o => ∀ u p, rest = [u, .double p] →
    KeepsQ P r q o ∧ (u = .null → o.throws MIAE) ∧
    ∀ xs, DArr P h u xs → Eval P h u 0 xs.length p o) Q ∧
  OnPct "evaluate" "([DII)D" (fun P h r q rest o => ∀ u b l, rest = [u, .int b, .int l] →
    KeepsQ P r q o ∧ Eval P h u b l q o) Q

end Architect.Roots
