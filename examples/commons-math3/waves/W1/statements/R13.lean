/-
Root statement R13 (wave W1). mulAndCheck on int and on long: the exact product (E105, E106) when it is
representable, MathArithmeticException exactly when it is not.
SKETCH: see Checked.lean.
-/
import JVM
import Architect.Checked

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked

def R13 : (Env → Program) → Prop := fun Q =>
  Static2 "mulAndCheck" "(II)I" (fun a b o => IntOutcome (a * b) o) Q ∧
  Static2L "mulAndCheck" "(JJ)J" (fun a b o => LongOutcome (a * b) o) Q

end Architect.Roots
