/-
Root statement R11 (wave W1). addAndCheck on int and on long: the exact sum (E101, E102) when it is
representable, MathArithmeticException exactly when it is not.
SKETCH: see Checked.lean.
-/
import JVM
import Architect.Checked

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked

def R11 : (Env → Program) → Prop := fun Q =>
  Static2 "addAndCheck" "(II)I" (fun a b o => IntOutcome (a + b) o) Q ∧
  Static2L "addAndCheck" "(JJ)J" (fun a b o => LongOutcome (a + b) o) Q

end Architect.Roots
