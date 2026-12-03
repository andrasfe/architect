/-
Root statement R56 (wave W6). mapAddToSelf(d), mapSubtractToSelf(d), mapMultiplyToSelf(d), mapDivideToSelf(d): the receiver, returned, now holding x[i] + d, x[i] - d, x[i] * d, x[i] / d (E514-E517).
SKETCH: see Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def MapSelf (m : String) (f : JDouble → JDouble → JDouble) : (Env → Program) → Prop :=
  OnV m ("(D)" ++ RVd) (fun P h args xs rest o => ∀ d, rest = [.double d] → RetSelf P h args (xs.map (fun x => f x d)) o)

def R56 : (Env → Program) → Prop := fun Q =>
  MapSelf "mapAddToSelf" (· + ·) Q ∧ MapSelf "mapSubtractToSelf" (· - ·) Q ∧
  MapSelf "mapMultiplyToSelf" (· * ·) Q ∧ MapSelf "mapDivideToSelf" (· / ·) Q

end Architect.Roots
