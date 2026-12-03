/-
Root statement R66 (wave W8). scale(val, arr) returns a fresh array of arr[i] * val; scaleInPlace(val, arr) multiplies each entry of arr by val in place and changes nothing else (E701, E702). A null array is left open.
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def R66 : (Env → Program) → Prop := fun Q =>
  StaticA "scale" "(D[D)[D" (fun P h args o => ∀ c v xs, args = [.double c, v] → DArr P h v xs →
    RetDA P h args (xs.map (· * c)) o) Q ∧
  Root ⟨MA, "scaleInPlace", "(D[D)V"⟩ (fun P args h o => ∀ c v xs, args = [.double c, v] → DArr P h v xs →
    (∃ h', o = .ret .void h') ∧ (∃ zs, DArr P o.heap v zs ∧ zs.length = xs.length ∧ ∀ p ∈ zs.zip xs, sameD p.1 (p.2 * c)) ∧
    KeptBut P h v o) Q

end Architect.Roots
