/-
Root statement R69 (wave W8). distance1, distance, distanceInf of two int[]: DimensionMismatchException when the lengths differ, otherwise the L1 distance, the square root of the left-to-right double sum from 0 of the squared differences, and the largest |p1[i] - p2[i]| (0 for empty arrays) (E708, E710, E712). Left open: a null array, and arrays where a step is not a 32-bit int (the Java code wraps around): a difference (all three), its absolute value (distance1, distanceInf) or a partial L1 sum (distance1).
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def DistI (m d : String) (fits : List (Int × Int) → Prop) (spec : List (Int × Int) → Outcome → Prop) : (Env → Program) → Prop :=
  StaticA m d (fun P h args o => ∀ u v ms ns, args = [u, v] → IArr P h u ms → IArr P h v ns →
    (ms.length ≠ ns.length → o.throwsExactly DIMX) ∧ (ms.length = ns.length → fits (ms.zip ns) → spec (ms.zip ns) o))

def R69 : (Env → Program) → Prop := fun Q =>
  DistI "distance1" "([I[I)I" Fits (fun ps => RetI (ps.foldl (fun s p => s + ((p.1 - p.2).natAbs : Int)) 0)) Q ∧
  DistI "distance" "([I[I)D" DiffsFit (fun ps => RetD (JDouble.sqrt (ps.foldl (fun s p =>
      s + JDouble.ofInt (p.1 - p.2) * JDouble.ofInt (p.1 - p.2)) 0))) Q ∧
  DistI "distanceInf" "([I[I)I" AbsFit (fun ps => RetI (ps.foldl (fun m p => max m ((p.1 - p.2).natAbs : Int)) 0)) Q

end Architect.Roots
