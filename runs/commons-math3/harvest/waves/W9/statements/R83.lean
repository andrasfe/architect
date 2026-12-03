/-
Root statement R83 (wave W9). MathUtils.checkFinite(x) throws NotFiniteNumberException if x is infinite or NaN and returns otherwise (E815); checkFinite(val) throws it if any entry is, and returns otherwise, leaving the array as it was (E816). Left open: a null array.
SKETCH: see Cmp.lean.
-/
import JVM
import Architect.Cmp

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp

def R83 : (Env → Program) → Prop := fun Q =>
  StaticC MU "checkFinite" "(D)V" (fun args o => ∀ x, args = [.double x] →
    ((x.isInf ∨ x.isNaN) → o.throwsExactly NFX) ∧ (¬ x.isInf → ¬ x.isNaN → ∃ h, o = .ret .void h)) Q ∧
  Root ⟨MU, "checkFinite", "([D)V"⟩ (fun P args h o => ∀ v xs, args = [v] → DArr P h v xs →
    ((∃ x ∈ xs, x.isInf ∨ x.isNaN) → o.throwsExactly NFX) ∧ ((∀ x ∈ xs, ¬ x.isInf ∧ ¬ x.isNaN) → ∃ h', o = .ret .void h') ∧
    Kept P h args o) Q

end Architect.Roots
