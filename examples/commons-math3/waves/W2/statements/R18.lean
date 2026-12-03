/-
Root statement R18 (wave W2). stirlingS2(n, k): NotPositiveException when k < 0,
NumberIsTooLargeException when k > n; otherwise S(n, k) when it fits in a long, and
MathArithmeticException when it does not. For n ≥ 26 the Javadoc allows an overflow
exception for some values that do fit ("some overflow happens, typically for n exceeding
25"), so there either the exact value or MathArithmeticException is allowed (E113).
The original returns 2^(n-1) - 1 wrapped to 64 bits for k = 2 and n ≥ 65 (S(65, 2) gives
0), which the Javadoc does not describe: those inputs are left open.
SKETCH: see Counting.lean.
-/
import JVM
import Architect.Counting

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked Architect.Counting

def R18 : (Env → Program) → Prop :=
  StaticII CU "stirlingS2" "(II)J" (fun n k o =>
    (k < 0 → o.throws NPE) ∧ (0 ≤ k → k > n → o.throws NTL) ∧
    (0 ≤ k → k ≤ n → ¬ (k = 2 ∧ n ≥ 65) →
      let s : Int := stirling2 n.toNat k.toNat
      LongOutcome s o ∨ (n ≥ 26 ∧ o.throws MAE)))

end Architect.Roots
