/-
Root statement R12 (wave W1). subAndCheck on int and on long: the exact difference (E103, E104) when it is
representable, MathArithmeticException exactly when it is not.
SKETCH: see Checked.lean.
-/
import JVM
import Architect.Checked

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked

def R12 : (Env → Program) → Prop := fun Q =>
  Static2 "subAndCheck" "(II)I" (fun a b o => IntOutcome (a - b) o) Q ∧
  Static2L "subAndCheck" "(JJ)J" (fun a b o => LongOutcome (a - b) o) Q

end Architect.Roots
