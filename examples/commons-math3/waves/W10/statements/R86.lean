/-
Root statement R86 (wave W10). pow(BigInteger k, e) for an int, long or BigInteger exponent: NotPositiveException for e < 0, otherwise the BigInteger k^e (E905, E906, E907). Left open: a null k, and results past 2^28 bits (BigOpen: the original may throw ArithmeticException or run out of memory there).
SKETCH: see Powers.lean.
-/
import JVM
import Architect.Powers

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked Architect.Powers

def R86 : (Env → Program) → Prop := fun Q =>
  StaticU "pow" "(Ljava/math/BigInteger;I)Ljava/math/BigInteger;" (fun args o => ∀ k e, args = [.bigint k, .int e] →
    NonNeg e (fun o => BigOpen k e ∨ RetBigInt (k ^ e.toNat) o) o) Q ∧
  StaticU "pow" "(Ljava/math/BigInteger;J)Ljava/math/BigInteger;" (fun args o => ∀ k e, args = [.bigint k, .long e] →
    NonNeg e (fun o => BigOpen k e ∨ RetBigInt (k ^ e.toNat) o) o) Q ∧
  StaticU "pow" "(Ljava/math/BigInteger;Ljava/math/BigInteger;)Ljava/math/BigInteger;" (fun args o => ∀ k e,
    args = [.bigint k, .bigint e] → NonNeg e (fun o => BigOpen k e ∨ RetBigInt (k ^ e.toNat) o) o) Q

end Architect.Roots
