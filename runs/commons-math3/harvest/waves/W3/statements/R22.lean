/-
Root statement R22 (wave W3). getReducedFraction(n, d): the BigFraction n/d in lowest
terms with the sign on the numerator (E200). A zero denominator is left open: the Javadoc
says ArithmeticException (E201), the code throws ZeroException (an IllegalArgumentException)
for n ≠ 0 and returns 0 for n = 0, so a refactoring may follow the Javadoc.
SKETCH: see BigFrac.lean.
-/
import JVM
import Architect.BigFrac

namespace Architect.Roots
open JVM Architect.Fraction Architect.BigFrac

def R22 : (Env → Program) → Prop :=
  Root ⟨BF, "getReducedFraction", "(II)Lorg/apache/commons/math3/fraction/BigFraction;"⟩ fun P args h o =>
    ∀ n d, args = [.int n, .int d] →
      d ≠ 0 → RetBig P h args ((n : Rat) / d) o

end Architect.Roots
