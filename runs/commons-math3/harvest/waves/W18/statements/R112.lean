/-
Root statement R112 (wave W18). checkNonNegative(long[] in) and checkNonNegative(long[][] in): NotPositiveException (exactly) when an entry is negative, otherwise nothing (E1707, E1708). checkRectangular(long[][] in): NullArgumentException (exactly) for a null array; DimensionMismatchException (exactly) when a row's length differs from the first row's; otherwise nothing (E1709). The arrays are left as they were. Left open: a null array (checkNonNegative), a null row.
SKETCH: see Mono.lean.
-/
import JVM
import Architect.Mono

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Mono

def R112 : (Env → Program) → Prop := fun Q =>
  StaticA "checkNonNegative" "([J)V" (fun P h args o => ∀ v ns, args = [v] → JArr P h v ns →
    (ns.any (· < 0) → o.throwsExactly NOTPOSX) ∧ (ns.any (· < 0) = false → RetV o) ∧ JArr P o.heap v ns) Q ∧
  StaticA "checkNonNegative" "([[J)V" (fun P h args o => ∀ v rs rows, args = [v] → ObjArr P h v rs →
    rs.length = rows.length → (∀ p ∈ rs.zip rows, JArr P h p.1 p.2) →
    (rows.any (·.any (· < 0)) → o.throwsExactly NOTPOSX) ∧ (rows.any (·.any (· < 0)) = false → RetV o) ∧
    LongsKept P h v rs rows o) Q ∧
  StaticA "checkRectangular" "([[J)V" (fun P h args o => ∀ v, args = [v] →
    (v = .null → o.throwsExactly NAEX) ∧
    (∀ rs rows, ObjArr P h v rs → rs.length = rows.length → (∀ p ∈ rs.zip rows, JArr P h p.1 p.2) →
      (rows.any (·.length ≠ (rows.headD []).length) → o.throwsExactly DIMX) ∧
      (rows.any (·.length ≠ (rows.headD []).length) = false → RetV o) ∧ LongsKept P h v rs rows o)) Q

end Architect.Roots
