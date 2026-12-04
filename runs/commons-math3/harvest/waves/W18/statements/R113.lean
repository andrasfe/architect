/-
Root statement R113 (wave W18). checkEqualLength(int[] a, int[] b, abort): true for equal lengths, otherwise DimensionMismatchException (exactly) when abort and false when not; checkEqualLength(int[] a, int[] b) and checkEqualLength(double[] a, double[] b): nothing for equal lengths, otherwise DimensionMismatchException (exactly) (E1710-E1712). The arrays are left as they were. Left open: a null array.
SKETCH: see Mono.lean.
-/
import JVM
import Architect.Mono

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Mono

def R113 : (Env → Program) → Prop := fun Q =>
  StaticA "checkEqualLength" "([I[IZ)Z" (fun P h args o => ∀ u v ms ns ab, args = [u, v, .bool ab] → IArr P h u ms → IArr P h v ns →
    (ms.length = ns.length → RetZ true o) ∧ (ms.length ≠ ns.length → if ab then o.throwsExactly DIMX else RetZ false o)) Q ∧
  StaticA "checkEqualLength" "([I[I)V" (fun P h args o => ∀ u v ms ns, args = [u, v] → IArr P h u ms → IArr P h v ns →
    (ms.length = ns.length → RetV o) ∧ (ms.length ≠ ns.length → o.throwsExactly DIMX)) Q ∧
  StaticA "checkEqualLength" "([D[D)V" (fun P h args o => ∀ u v xs ys, args = [u, v] → DArr P h u xs → DArr P h v ys →
    SameLen xs ys RetV o) Q

end Architect.Roots
