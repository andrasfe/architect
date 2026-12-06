/-
Root statement R137 (wave W31). Precision.equals(x, y, maxUlps) on floats: false if either is
NaN, otherwise true iff at most maxUlps - 1 floats lie strictly between x and y (E3005);
equals(x, y) is equals(x, y, 1) (E3001); equalsIncludingNaN(x, y[, maxUlps]) is also true
when both are NaN, and false when just one is (E3002, E3006). Left open: maxUlps = 0 for the
same float or the two zeros (as R77 for doubles: the Javadoc allows maxUlps - 1 = -1 floats
between, and 0 lie between, so false; the code compares the distance 0 with 0, so true).
SKETCH: see Flt.lean.
-/
import JVM
import Architect.Flt

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp Architect.Flt

def R137 : (Env → Program) → Prop := fun Q =>
  StaticC PR "equals" "(FFI)Z" (fun args o => ∀ x y n, args = [.float x, .float y, .int n] → ¬ UlpsOpenF x y n →
    RetZ (withinUlpsF x y n) o) Q ∧
  StaticC PR "equals" "(FF)Z" (fun args o => ∀ x y, args = [.float x, .float y] → RetZ (withinUlpsF x y 1) o) Q ∧
  StaticC PR "equalsIncludingNaN" "(FFI)Z" (fun args o => ∀ x y n, args = [.float x, .float y, .int n] → ¬ UlpsOpenF x y n →
    RetZ ((x.isNaN && y.isNaN) || withinUlpsF x y n) o) Q ∧
  StaticC PR "equalsIncludingNaN" "(FF)Z" (fun args o => ∀ x y, args = [.float x, .float y] →
    RetZ ((x.isNaN && y.isNaN) || withinUlpsF x y 1) o) Q

end Architect.Roots
