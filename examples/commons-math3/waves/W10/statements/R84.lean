/-
Root statement R84 (wave W10). pow(int k, int e) and pow(long k, int e): NotPositiveException for e < 0, otherwise k^e when it fits in an int (a long), MathArithmeticException when it does not (E901, E903). 0^0 is 1.
SKETCH: see Powers.lean.
-/
import JVM
import Architect.Powers

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked Architect.Powers

def R84 : (Env → Program) → Prop := fun Q =>
  StaticU "pow" "(II)I" (fun args o => ∀ k e, args = [.int k, .int e] → NonNeg e (IntOutcome (k ^ e.toNat)) o) Q ∧
  StaticU "pow" "(JI)J" (fun args o => ∀ k e, args = [.long k, .int e] → NonNeg e (LongOutcome (k ^ e.toNat)) o) Q

end Architect.Roots
