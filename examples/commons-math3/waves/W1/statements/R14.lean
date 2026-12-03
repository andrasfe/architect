/-
Root statement R14 (wave W1). gcd on int and on long: the greatest common divisor of the
absolute values (0 only for gcd(0, 0)) when it is representable as a non-negative int (or
long), MathArithmeticException exactly when it is not (2^31, or 2^63) (E107, E108).
SKETCH: see Checked.lean.
-/
import JVM
import Architect.Checked

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked

def R14 : (Env → Program) → Prop := fun Q =>
  Static2 "gcd" "(II)I" (fun a b o => IntOutcome (Int.gcd a b) o) Q ∧
  Static2L "gcd" "(JJ)J" (fun a b o => LongOutcome (Int.gcd a b) o) Q

end Architect.Roots
