/-
Root statement R80 (wave W9). Precision.compareTo(x, y, eps) and compareTo(x, y, maxUlps): 0 when equals(x, y, eps) (or equals(x, y, maxUlps)), otherwise negative when x < y, otherwise (x > y, or either is NaN) positive (E801, E802). Left open: maxUlps = 0 for the same double or the two zeros, as in R77. The Javadoc of compareTo(x, y, maxUlps) also says "Returns false if either of the arguments is NaN", which cannot hold for an int result; its @return list (positive for NaN) is what is stated, and the quote leaves that sentence out.
SKETCH: see Cmp.lean.
-/
import JVM
import Architect.Cmp

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp

def R80 : (Env → Program) → Prop := fun Q =>
  StaticC PR "compareTo" "(DDD)I" (fun args o => ∀ x y e, args = [.double x, .double y, .double e] →
    RetSign (if withinUlps x y 1 || absWithin x y e then 0 else if dlt x y then -1 else 1) o) Q ∧
  StaticC PR "compareTo" "(DDI)I" (fun args o => ∀ x y n, args = [.double x, .double y, .int n] → ¬ UlpsOpen x y n →
    RetSign (if withinUlps x y n then 0 else if dlt x y then -1 else 1) o) Q

end Architect.Roots
