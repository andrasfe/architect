/-
N46's contract (DESIGN.md §3.8), under N45 (Precision.round and MathUtils.normalizeAngle,
wave W22): for a finite double x, |scale| ≤ 400 and 0 ≤ mode ≤ 7, `Decimals.round(x, scale,
mode)` is the double nearest to the decimal Double.toString prints for x (ShortestDec,
Dec.lean) rounded to scale places with that BigDecimal mode, or ArithmeticException (exactly)
for ROUND_UNNECESSARY when that decimal needs rounding. Bit for bit; a zero result may have
either sign. Nothing else.
SKETCH: see harvest/waves/W22/lean/Dec.lean.
-/
import JVM
import Architect.Dec

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Dec

def DECIMALS : String := "org.apache.commons.math3.util.Decimals"

def DecimalsAt : Program → Prop := fun P =>
  ∀ h x s m d, x.isFinite → |s| ≤ 400 → 0 ≤ m → m ≤ 7 → ShortestDec x d →
    ∃ o, RunsEntry P ⟨DECIMALS, "round", "(DII)D"⟩ [.double x, .int s, .int m] h o ∧
      match rnd m (d * (10 : Rat) ^ s) with
      | none => o.throwsExactly AE
      | some n => ∃ r h', o = .ret (.double r) h' ∧
          (JDouble.ofRat (n / (10 : Rat) ^ s)).isZero = r.isZero ∧
          (r.isZero = false → r = JDouble.ofRat (n / (10 : Rat) ^ s))

/-- For every environment. -/
def DecimalsC : (Env → Program) → Prop := fun Q => ∀ env, DecimalsAt (Q env)

end Architect.Contracts
