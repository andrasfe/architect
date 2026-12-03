/-
Root statement R54 (wave W6). getNorm(), getL1Norm(), getLInfNorm(): the square root of the sum of squares, the sum of |x[i]|, and the running FastMath.max of |x[i]| from 0 (E509, E510, E511).
SKETCH: see Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def Norm (m : String) (step : JDouble → JDouble → JDouble) (fin : JDouble → JDouble) : (Env → Program) → Prop :=
  OnV m "()D" (fun P h args xs _ o => RetD (fin (xs.foldl step 0)) o ∧ VKept P h args o)

def R54 : (Env → Program) → Prop := fun Q =>
  Norm "getNorm" (fun s x => s + x * x) JDouble.sqrt Q ∧ Norm "getL1Norm" (fun s x => s + absD x) id Q ∧
  Norm "getLInfNorm" (fun s x => maxD s (absD x)) id Q

end Architect.Roots
