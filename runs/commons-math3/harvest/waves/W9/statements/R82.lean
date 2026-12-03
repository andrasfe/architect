/-
Root statement R82 (wave W9). MathUtils.equals(x, y) is Double.equals (E811); copySign(magnitude, sign) on int and long returns |magnitude| for sign >= 0 and -|magnitude| otherwise, and throws MathArithmeticException for the minimum value with sign >= 0 (E813, E814).
SKETCH: see Cmp.lean.
-/
import JVM
import Architect.Cmp

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp

/-- copySign on `w`-bit integers (`mk` is .int for 32, .long for 64); the minimum value with a
    negative sign is returned as it is (-|m| = m). -/
def CopySign (d : String) (w : Nat) (mk : Int → Value) : (Env → Program) → Prop :=
  StaticC MU "copySign" d (fun args o => ∀ m s, args = [mk m, mk s] →
    (m = -2^(w-1) → 0 ≤ s → o.throwsExactly MAE) ∧
    (¬ (m = -2^(w-1) ∧ 0 ≤ s) → ∃ h, o = .ret (mk (if 0 ≤ s then m.natAbs else -(m.natAbs : Int))) h))

def R82 : (Env → Program) → Prop := fun Q =>
  StaticC MU "equals" "(DD)Z" (fun args o => ∀ x y, args = [.double x, .double y] →
    RetZ (decide (sameD x y)) o) Q ∧
  CopySign "(II)I" 32 .int Q ∧ CopySign "(JJ)J" 64 .long Q

end Architect.Roots
