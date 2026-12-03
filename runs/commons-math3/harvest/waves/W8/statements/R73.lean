/-
Root statement R73 (wave W8). convolve(x, h): NullArgumentException if either is null, NoDataException if either is empty, otherwise a fresh array of length x.length + h.length - 1 whose entry n is the convolution sum, computed straightforwardly from 0 (E722).
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def R73 : (Env → Program) → Prop :=
  StaticA "convolve" "([D[D)[D" (fun P h args o => ∀ u v xs hs, args = [u, v] → ArrOpt P h u xs → ArrOpt P h v hs →
    match xs, hs with
    | some xs, some hs =>
      (xs = [] ∨ hs = [] → o.throwsExactly NODATAX) ∧
      (xs ≠ [] → hs ≠ [] → RetDA P h args ((List.range (xs.length + hs.length - 1)).map (convAt xs hs)) o)
    | _, _ => o.throwsExactly NAE)

end Architect.Roots
