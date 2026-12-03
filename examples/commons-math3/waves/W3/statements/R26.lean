/-
Root statement R26 (wave W3). divide(BigFraction | BigInteger | int | long): the exact quotient; MathArithmeticException when the divisor is zero; NullArgumentException for a null argument (E209, E210).
SKETCH: see BigFrac.lean.
-/
import JVM
import Architect.BigFrac

namespace Architect.Roots
open JVM Architect.Fraction Architect.BigFrac

def R26 : (Env → Program) → Prop := Binary "divide" (fun q x => if x = 0 then none else some (q / x))

end Architect.Roots
