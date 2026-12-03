/-
Root statement R49 (wave W5). normalize(sample): a fresh array of (x - mean) / sd for each value, with the two-pass mean and sd = sqrt(corrected variance) for more than one value, 0 for one (E424). A null sample is left open.
SKETCH: see Stats.lean.
-/
import JVM
import Architect.Stats

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats

def R49 : (Env → Program) → Prop :=
  StaticS "normalize" "([D)[D" (fun P h args o => ∀ v xs, args = [v] → DArr P h v xs →
    let mu := meanL xs
    let sd := if xs.length > 1 then JDouble.sqrt (varL xs mu true) else 0
    ∃ r h', o = .ret r h' ∧ r ≠ v ∧ ∃ ws, DArr P h' r ws ∧ ws.length = xs.length ∧
      ∀ p ∈ ws.zip xs, sameD p.1 ((p.2 - mu) / sd))

end Architect.Roots
