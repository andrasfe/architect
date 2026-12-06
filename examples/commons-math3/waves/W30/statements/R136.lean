/-
Root statement R136 (wave W30). MathUtils.hash(value) on a double and on a double[]
(E2903-E2904): the hash of a double is Double.hashCode, (int) (b ^ (b >>> 32)) for
b = Double.doubleToLongBits(value) (every NaN alike, 0.0 and -0.0 apart); the hash of a
double[] is Arrays.hashCode: 0 for null, otherwise 31 * h + hash(e) over the entries from
h = 1, in int arithmetic. The array is left as it was.
SKETCH: see harvest/waves/W9/lean/Cmp.lean.
-/
import JVM
import Architect.Cmp

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Cmp

/-- Double.doubleToLongBits: the raw bits, every NaN as 0x7ff8000000000000. -/
def hsBits (x : JDouble) : UInt64 := if x.isNaN then 0x7FF8000000000000 else x.bits

/-- Double.hashCode as a 32-bit two's complement int. -/
def hsD (x : JDouble) : Int32 := (hsBits x ^^^ (hsBits x >>> 32)).toUInt32.toInt32

def hsArr (xs : List JDouble) : Int32 := xs.foldl (fun h x => 31 * h + hsD x) 1

def R136 : (Env → Program) → Prop := fun Q =>
  Root ⟨MU, "hash", "(D)I"⟩ (fun P args h o => ∀ x, args = [.double x] → ∃ h', o = .ret (.int (hsD x).toInt) h') Q ∧
  Root ⟨MU, "hash", "([D)I"⟩ (fun P args h o => ∀ v, args = [v] →
    (v = .null → ∃ h', o = .ret (.int 0) h') ∧
    (∀ xs, DArr P h v xs → (∃ h', o = .ret (.int (hsArr xs).toInt) h') ∧ DArr P o.heap v xs)) Q

end Architect.Roots
