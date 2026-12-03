/-
Root statement R70 (wave W8). equals(x, y) and equalsIncludingNaN(x, y) on double[]: true iff both are null, or both have the same length and every pair of entries is equal as Precision.equals(x, y, 1) defines it (neither NaN and no double strictly between them), or for equalsIncludingNaN also both NaN (E714, E715, E716).
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def EqA (m : String) (eq : JDouble → JDouble → Bool) : (Env → Program) → Prop :=
  StaticA m "([D[D)Z" (fun P h args o => ∀ u v xs ys, args = [u, v] → ArrOpt P h u xs → ArrOpt P h v ys →
    RetZ (arrEq eq xs ys) o)

def R70 : (Env → Program) → Prop := fun Q => EqA "equals" near Q ∧ EqA "equalsIncludingNaN" nearN Q

end Architect.Roots
