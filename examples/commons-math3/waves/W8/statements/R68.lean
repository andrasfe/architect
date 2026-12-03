/-
Root statement R68 (wave W8). distance1, distance, distanceInf of two double[]: DimensionMismatchException when the lengths differ, otherwise the left-to-right sum from 0 of |p1[i] - p2[i]|, the square root of the left-to-right sum from 0 of (p1[i] - p2[i])^2, and the running FastMath.max from 0 of |p1[i] - p2[i]| (E707, E709, E711). A null array is left open.
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def Dist (m : String) (f : List (JDouble × JDouble) → JDouble) : (Env → Program) → Prop :=
  StaticA m "([D[D)D" (fun P h args o => ∀ u v xs ys, args = [u, v] → DArr P h u xs → DArr P h v ys →
    SameLen xs ys (RetD (f (xs.zip ys))) o)

def R68 : (Env → Program) → Prop := fun Q =>
  Dist "distance1" (fun ps => ps.foldl (fun s p => s + absD (p.1 - p.2)) 0) Q ∧
  Dist "distance" (fun ps => JDouble.sqrt (ps.foldl (fun s p => s + (p.1 - p.2) * (p.1 - p.2)) 0)) Q ∧
  Dist "distanceInf" (fun ps => ps.foldl (fun m p => maxD m (absD (p.1 - p.2))) 0) Q

end Architect.Roots
