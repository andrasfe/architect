/-
Root statement R28 (wave W3). pow(int | long | BigInteger) for |e| ≤ 1000: q^e exactly (q^0 = 1, also for q = 0). A zero base with a negative exponent is left open (the code returns 0), and so are larger exponents (E215–E217).
SKETCH: see BigFrac.lean.
-/
import JVM
import Architect.BigFrac

namespace Architect.Roots
open JVM Architect.Fraction Architect.BigFrac

def R28 : (Env → Program) → Prop := fun Q =>
  ∀ d ∈ ["I", "J", BIr], Root ⟨BF, "pow", "(" ++ d ++ ")" ++ BFd⟩ (fun P args h o =>
    ∀ r v q (e : Int), args = [r, v] → Big P h r q → Arg P h d v e → e.natAbs ≤ 1000 → ¬ (q = 0 ∧ e < 0) →
      RetBig P h args (q ^ e) o) Q

end Architect.Roots
