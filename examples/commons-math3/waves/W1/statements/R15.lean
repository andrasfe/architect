/-
Root statement R15 (wave W1). lcm on int and on long: the least common multiple of the
absolute values, 0 when either argument is 0, when it is representable as a non-negative
int (or long), MathArithmeticException exactly when it is not (E109, E110).
SKETCH: see Checked.lean.
-/
import JVM
import Architect.Checked

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked

def R15 : (Env → Program) → Prop := fun Q =>
  Static2 "lcm" "(II)I" (fun a b o => IntOutcome (lcmAbs a b) o) Q ∧
  Static2L "lcm" "(JJ)J" (fun a b o => LongOutcome (lcmAbs a b) o) Q

end Architect.Roots
