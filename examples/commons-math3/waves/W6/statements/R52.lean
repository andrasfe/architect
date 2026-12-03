/-
Root statement R52 (wave W6). dotProduct(v): DimensionMismatchException when the dimensions differ, otherwise the left-to-right sum of x[i] * y[i] from 0 (E505).
SKETCH: see Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def R52 : (Env → Program) → Prop :=
  OnV "dotProduct" ("(" ++ RVd ++ ")D") (fun P h args xs rest o => ∀ v, rest = [v] →
    Binary P h v xs (fun ys o => RetD ((xs.zip ys).foldl (fun s p => s + p.1 * p.2) 0) o ∧ VKept P h args o) o)

end Architect.Roots
