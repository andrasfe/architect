/-
N56's contract (DESIGN.md §3.8), under N55 (StatUtils.mode, wave W27): for a double[] x
holding xs and a slice [b, b + l) inside it, `Modes.of(x, b, l)` returns a new double[]
holding the values of the slice (NaN ignored, values told apart by their bits, so 0.0 and
-0.0 are two values) that occur most often, each once, in Double.compareTo order
(R132's `mdModes`, here for every slice, zeros of both signs included). The array is left
as it was. Nothing else.
SKETCH: see harvest/waves/W27/statements/R132.lean and harvest/waves/W23/lean/Quant.lean.
-/
import JVM
import Architect.Quant

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Quant

def MODES : String := "org.apache.commons.math3.stat.Modes"

def mDedup : List JDouble → List JDouble
  | x :: y :: r => if x.bits = y.bits then mDedup (y :: r) else x :: mDedup (y :: r)
  | r => r

def mModes (ys : List JDouble) : List JDouble :=
  let zs := sortCmp (ys.filter (fun x => !x.isNaN))
  let c := fun x => (zs.filter (fun z => z.bits = x.bits)).length
  let m := (zs.map c).foldl max 0
  mDedup (zs.filter (fun x => c x = m))

def ModesAt : Program → Prop := fun P =>
  ∀ h v xs b l, DArr P h v xs → 0 ≤ b → 0 ≤ l → b + l ≤ xs.length →
    ∃ o, RunsEntry P ⟨MODES, "of", "([DII)[D"⟩ [v, .int b, .int l] h o ∧
      Kept P h [v] o ∧
      ∃ r h', o = .ret r h' ∧ r ≠ v ∧ DArr P h' r (mModes ((xs.drop b.toNat).take l.toNat))

/-- For every environment. -/
def ModesC : (Env → Program) → Prop := fun Q => ∀ env, ModesAt (Q env)

end Architect.Contracts
