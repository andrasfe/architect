/-
Root statement R139 (wave W31). MathUtils.copySign(magnitude, sign) on byte and short returns
|magnitude| for sign >= 0 and -|magnitude| otherwise, and throws MathArithmeticException
(exactly) for the minimum value with sign >= 0 (E3007, E3008); the minimum value with a
negative sign is returned as it is. As R82's `CopySign` for int and long.
SKETCH: see Flt.lean and harvest/waves/W9/statements/R82.lean.
-/
import JVM
import Architect.Flt

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp Architect.Flt

/-- copySign on `w`-bit integers (`mk` is .byte for 8, .short for 16). -/
def CopySignN (d : String) (w : Nat) (mk : Int → Value) : (Env → Program) → Prop :=
  StaticC MU "copySign" d (fun args o => ∀ m s, args = [mk m, mk s] →
    (m = -2^(w-1) → 0 ≤ s → o.throwsExactly MAE) ∧
    (¬ (m = -2^(w-1) ∧ 0 ≤ s) → ∃ h, o = .ret (mk (if 0 ≤ s then m.natAbs else -(m.natAbs : Int))) h))

def R139 : (Env → Program) → Prop := fun Q =>
  CopySignN "(BB)B" 8 .byte Q ∧ CopySignN "(SS)S" 16 .short Q

end Architect.Roots
