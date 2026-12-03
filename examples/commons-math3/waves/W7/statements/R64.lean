/-
Root statement R64 (wave W7). getData(): a fresh double[][] holding the entries, sharing no row with the matrix; copy(): a fresh matrix holding them, sharing no row (E610, E611).
SKETCH: see Mat.lean.
-/
import JVM
import Architect.Mat

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat

def R64 : (Env → Program) → Prop := fun Q =>
  OnM "getData" "()[[D" (fun P h args x _ o => MKept P h args o ∧
    ∃ r h', o = .ret r h' ∧ DArr2 P h' r x ∧ SharesNoRow h' r args) Q ∧
  OnM "copy" ("()" ++ RMd) (fun P h args x _ o => RetM P h args x o) Q

end Architect.Roots
