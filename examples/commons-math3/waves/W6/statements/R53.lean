/-
Root statement R53 (wave W6). getDistance(v), getL1Distance(v), getLInfDistance(v): DimensionMismatchException when the dimensions differ, otherwise, with delta = x[i] - y[i] left to right: the square root of the sum of delta², the sum of |delta|, and the running FastMath.max of |delta| from 0 (E506, E507, E508).
SKETCH: see Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def Dist (m : String) (step : JDouble → JDouble → JDouble) (fin : JDouble → JDouble) : (Env → Program) → Prop :=
  OnV m ("(" ++ RVd ++ ")D") (fun P h args xs rest o => ∀ v, rest = [v] →
    Binary P h v xs (fun ys o => RetD (fin ((xs.zip ys).foldl (fun s p => step s (p.1 - p.2)) 0)) o ∧ VKept P h args o) o)

def R53 : (Env → Program) → Prop := fun Q =>
  Dist "getDistance" (fun s d => s + d * d) JDouble.sqrt Q ∧ Dist "getL1Distance" (fun s d => s + absD d) id Q ∧
  Dist "getLInfDistance" (fun s d => maxD s (absD d)) id Q

end Architect.Roots
