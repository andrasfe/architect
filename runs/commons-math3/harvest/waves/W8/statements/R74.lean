/-
Root statement R74 (wave W8). concatenate(x...) returns a fresh array of the entries of the argument arrays in order (empty ones contribute nothing); a null array among them gives a NullPointerException (E723). Left open: a null argument list.
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def R74 : (Env → Program) → Prop :=
  StaticA "concatenate" "([[D)[D" (fun P h args o => ∀ v vs, args = [v] → ObjArr P h v vs →
    ((∃ w ∈ vs, w = .null) → o.throwsExactly NPE) ∧
    (∀ xss : List (List JDouble), vs.length = xss.length → (∀ p ∈ vs.zip xss, DArr P h p.1 p.2) →
      RetDA P h (args ++ vs) xss.join o) ∧ Kept P h vs o ∧ ObjArr P o.heap v vs)

end Architect.Roots
