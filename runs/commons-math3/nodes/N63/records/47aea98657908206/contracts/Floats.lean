/-
N64's contract (DESIGN.md §3.8), under N63 (Precision's comparisons of floats and
MathUtils.copySign on byte and short, wave W31). Two stateless classes.
`FloatCloseness.withinUlps(x, y, n)` returns W31's `withinUlpsF x y n` for every n (also
n = 0, which the roots leave open: the distance 0 is within 0). `FloatCloseness.absWithin(x,
y, eps)` returns `absWithinF x y eps`. `NarrowSigns.signed(m, s)` for m > Integer.MIN_VALUE
returns |m| for s >= 0 and -|m| otherwise. Nothing else.
SKETCH: see harvest/waves/W31/lean/Flt.lean.
-/
import JVM
import Architect.Flt

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp Architect.Flt

def FCL : String := "org.apache.commons.math3.util.FloatCloseness"
def NSG : String := "org.apache.commons.math3.util.NarrowSigns"

def FloatsAt : Program → Prop := fun P =>
  (∀ h x y n, ∃ o, RunsEntry P ⟨FCL, "withinUlps", "(FFI)Z"⟩ [.float x, .float y, .int n] h o ∧
    ∃ h', o = .ret (.bool (withinUlpsF x y n)) h') ∧
  (∀ h x y e, ∃ o, RunsEntry P ⟨FCL, "absWithin", "(FFF)Z"⟩ [.float x, .float y, .float e] h o ∧
    ∃ h', o = .ret (.bool (absWithinF x y e)) h') ∧
  (∀ h m s, -2^31 < m → ∃ o, RunsEntry P ⟨NSG, "signed", "(II)I"⟩ [.int m, .int s] h o ∧
    ∃ h', o = .ret (.int (if 0 ≤ s then m.natAbs else -(m.natAbs : Int))) h')

/-- For every environment. -/
def FloatsC : (Env → Program) → Prop := fun Q => ∀ env, FloatsAt (Q env)

end Architect.Contracts
