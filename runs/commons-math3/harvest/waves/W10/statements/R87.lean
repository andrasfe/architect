/-
Root statement R87 (wave W10). isPowerOfTwo(n): true iff n is 2^j for some j >= 0 (E908).
SKETCH: see Powers.lean.
-/
import JVM
import Architect.Powers

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked Architect.Powers

def R87 : (Env → Program) → Prop :=
  StaticU "isPowerOfTwo" "(J)Z" (fun args o => ∀ n, args = [.long n] →
    ∃ h, o = .ret (.bool (decide (∃ j : Nat, n = 2 ^ j))) h)

end Architect.Roots
