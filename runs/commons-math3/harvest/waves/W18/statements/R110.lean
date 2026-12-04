/-
Root statement R110 (wave W18). checkOrder(val, dir, strict, abort), isMonotonic(val, dir, strict), checkOrder(val, dir, strict) and checkOrder(val) (strictly increasing): on a nonempty array and a direction, NonMonotonicSequenceException (exactly) when the check aborts and false when it does not, where two adjacent entries before the first NaN break the order (increasing: the later is smaller, or not greater when strict; decreasing: the reverse); on an array without NaN that no entry breaks, true (or nothing) (E1701-E1704). The array is left as it was. Left open: an empty or null array, an array whose only breaks involve or follow a NaN, a null direction.
SKETCH: see Mono.lean.
-/
import JVM
import Architect.Mono

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Mono

def R110 : (Env → Program) → Prop := fun Q =>
  StaticA "checkOrder" ("([D" ++ ODIRD ++ "ZZ)Z") (fun P h args o => ∀ v d xs inc s ab, args = [v, d, .bool s, .bool ab] →
    DArr P h v xs → DirIs P h d inc → OrderedArr xs inc s (RetZ true) (if ab then (·.throwsExactly NMSE) else RetZ false) o) Q ∧
  StaticA "isMonotonic" ("([D" ++ ODIRD ++ "Z)Z") (fun P h args o => ∀ v d xs inc s, args = [v, d, .bool s] →
    DArr P h v xs → DirIs P h d inc → OrderedArr xs inc s (RetZ true) (RetZ false) o) Q ∧
  StaticA "checkOrder" ("([D" ++ ODIRD ++ "Z)V") (fun P h args o => ∀ v d xs inc s, args = [v, d, .bool s] →
    DArr P h v xs → DirIs P h d inc → OrderedArr xs inc s RetV (·.throwsExactly NMSE) o) Q ∧
  StaticA "checkOrder" "([D)V" (fun P h args o => ∀ v xs, args = [v] →
    DArr P h v xs → OrderedArr xs true true RetV (·.throwsExactly NMSE) o) Q

end Architect.Roots
