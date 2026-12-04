/-
N38's contract (DESIGN.md §3.8), under N37 (MathArrays' argument checks, wave W18): for
non-null arrays, `Scans.orderBreak(val, inc, strict)` is the first index i ≥ 1 with
`breaks inc strict val[i-1] val[i]` (Mono.lean), or -1; `firstNonPositive(in)` the first
index whose entry is ≤ 0 by Java's comparison (`dle x 0`; NaN is not), or -1;
`firstNaN(in)` the first index whose entry is NaN, or -1; `firstNegative(long[] in)` the
first index whose entry is negative, or -1. The arrays are left as they were. Nothing else.
SKETCH: see harvest/waves/W18/lean/Mono.lean.
-/
import JVM
import Architect.Mono

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Mono

def SCANS : String := "org.apache.commons.math3.util.Scans"

/-- The first index whose entry meets p, or -1. -/
def firstIdx {α} (p : α → Bool) (xs : List α) : Int :=
  match xs.findIdx? p with
  | some i => i
  | none => -1

/-- The first index i ≥ 1 where entry i breaks the order after entry i - 1, or -1. -/
def breakIdx (inc strict : Bool) (xs : List JDouble) : Int :=
  match (xs.zip xs.tail).findIdx? (fun p => breaks inc strict p.1 p.2) with
  | some i => i + 1
  | none => -1

def ScansAt : Program → Prop := fun P =>
  (∀ h v xs inc s, DArr P h v xs → ∃ o, RunsEntry P ⟨SCANS, "orderBreak", "([DZZ)I"⟩ [v, .bool inc, .bool s] h o ∧
    Kept P h [v] o ∧ RetI (breakIdx inc s xs) o) ∧
  (∀ h v xs, DArr P h v xs → ∃ o, RunsEntry P ⟨SCANS, "firstNonPositive", "([D)I"⟩ [v] h o ∧
    Kept P h [v] o ∧ RetI (firstIdx (fun x => dle x 0) xs) o) ∧
  (∀ h v xs, DArr P h v xs → ∃ o, RunsEntry P ⟨SCANS, "firstNaN", "([D)I"⟩ [v] h o ∧
    Kept P h [v] o ∧ RetI (firstIdx (·.isNaN) xs) o) ∧
  (∀ h v ns, JArr P h v ns → ∃ o, RunsEntry P ⟨SCANS, "firstNegative", "([J)I"⟩ [v] h o ∧
    (∀ ms, JArr P h v ms → JArr P o.heap v ms) ∧ RetI (firstIdx (· < 0) ns) o)

/-- For every environment. -/
def ScansC : (Env → Program) → Prop := fun Q => ∀ env, ScansAt (Q env)

end Architect.Contracts
