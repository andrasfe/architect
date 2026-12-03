/-
Root statement R50 (wave W6). add(v), subtract(v): DimensionMismatchException when the dimensions differ, otherwise a fresh vector of x[i] + y[i] (x[i] - y[i]) (E501, E502).
SKETCH: see Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def EltWise (m : String) (f : JDouble → JDouble → JDouble) : (Env → Program) → Prop :=
  OnV m ("(" ++ RVd ++ ")" ++ AVd) (fun P h args xs rest o => ∀ v, rest = [v] →
    Binary P h v xs (fun ys o => RetFresh P h args ((xs.zip ys).map (fun p => f p.1 p.2)) o) o)

def R50 : (Env → Program) → Prop := fun Q => EltWise "add" (· + ·) Q ∧ EltWise "subtract" (· - ·) Q

end Architect.Roots
