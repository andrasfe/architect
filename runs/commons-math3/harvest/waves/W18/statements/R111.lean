/-
Root statement R111 (wave W18). checkPositive(in): NotStrictlyPositiveException (exactly) when an entry is 0, -0.0 or negative, otherwise nothing, except that where an entry is NaN and none is 0 or negative, nothing or NotStrictlyPositiveException (the Javadoc asks every entry to be strictly positive, which NaN is not; the original lets it pass) (E1705). checkNotNaN(in): NotANumberException (exactly) when an entry is NaN, otherwise nothing (E1706). The array is left as it was. Left open: a null array.
SKETCH: see Mono.lean.
-/
import JVM
import Architect.Mono

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Mono

def R111 : (Env → Program) → Prop := fun Q =>
  StaticA "checkPositive" "([D)V" (fun P h args o => ∀ v xs, args = [v] → DArr P h v xs →
    ((xs.any (fun x => dle x 0)) → o.throwsExactly NSPE) ∧
    (¬ (xs.any (fun x => dle x 0)) → (xs.any (·.isNaN) = false → RetV o) ∧ (xs.any (·.isNaN) → RetV o ∨ o.throwsExactly NSPE))) Q ∧
  StaticA "checkNotNaN" "([D)V" (fun P h args o => ∀ v xs, args = [v] → DArr P h v xs →
    (xs.any (·.isNaN) → o.throwsExactly NANX) ∧ (xs.any (·.isNaN) = false → RetV o)) Q

end Architect.Roots
