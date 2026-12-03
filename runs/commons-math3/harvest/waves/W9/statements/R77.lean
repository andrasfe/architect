/-
Root statement R77 (wave W9). Precision.equals(x, y, maxUlps): false if either is NaN, otherwise true iff at most maxUlps - 1 doubles lie strictly between x and y (E808); equals(x, y) is equals(x, y, 1) (E804); equalsIncludingNaN(x, y[, maxUlps]) is also true when both are NaN (E805, E809). Left open: maxUlps = 0 for the same double or the two zeros (the Javadoc counts -1 doubles between, so false; the code compares the distance 0 with 0, so true); a negative maxUlps gives false in both.
SKETCH: see Cmp.lean.
-/
import JVM
import Architect.Cmp

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp

def R77 : (Env → Program) → Prop := fun Q =>
  StaticC PR "equals" "(DDI)Z" (fun args o => ∀ x y n, args = [.double x, .double y, .int n] → ¬ UlpsOpen x y n →
    RetZ (withinUlps x y n) o) Q ∧
  StaticC PR "equals" "(DD)Z" (fun args o => ∀ x y, args = [.double x, .double y] → RetZ (withinUlps x y 1) o) Q ∧
  StaticC PR "equalsIncludingNaN" "(DDI)Z" (fun args o => ∀ x y n, args = [.double x, .double y, .int n] → ¬ UlpsOpen x y n →
    RetZ ((x.isNaN && y.isNaN) || withinUlps x y n) o) Q ∧
  StaticC PR "equalsIncludingNaN" "(DD)Z" (fun args o => ∀ x y, args = [.double x, .double y] →
    RetZ ((x.isNaN && y.isNaN) || withinUlps x y 1) o) Q

end Architect.Roots
