/-
Root statement R126 (wave W22). MathUtils.normalizeAngle(a, center): a - 2π·floor((a + π - center)/2π) in IEEE double, π the double nearest to π and 2π twice it, as the original computes it (the Javadoc's a - 2kπ with center - π ≤ a - 2kπ ≤ center + π, whose interval it calls closed "due to numerical accuracy"; it names no other algorithm) (E2103).
SKETCH: see Dec.lean.
-/
import JVM
import Architect.Dec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Dec

def R126 : (Env → Program) → Prop := fun Q =>
  Root ⟨MATHUTILS, "normalizeAngle", "(DD)D"⟩ (fun P args h o => ∀ a c, args = [.double a, .double c] →
    RetD (normAngle a c) o) Q

end Architect.Roots
