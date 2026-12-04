/-
Root statement R114 (wave W19). MathArrays.linearCombination(a, b) on two double arrays: DimensionMismatchException (exactly) for two lengths; for one length n ≥ 1, the accurate sum of the products a[i]·b[i] as the original computes it (Lin.lean: lcArrays); for two empty arrays, 0 (the Javadoc's empty sum) or the original's ArrayIndexOutOfBoundsException. linearCombination(a1, b1, a2, b2), with three and with four pairs: the accurate sum as the original computes it (lcPairs) (E1801-E1804). Where every factor is finite but the original's result is not (a product or a partial sum overflowed), the Javadoc's value, the exact sum rounded to a double, is allowed too. The arrays are left as they were. Left open: a null array, the bits of a NaN result.
SKETCH: see Lin.lean.
-/
import JVM
import Architect.Lin

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin

def AIOOBE : String := "java.lang.ArrayIndexOutOfBoundsException"

/-- The pairs of a flat argument list a1, b1, a2, b2, ... of doubles. -/
def pairsOf : List Value → List (JDouble × JDouble)
  | .double a :: .double b :: rest => (a, b) :: pairsOf rest
  | _ => []

def R114 : (Env → Program) → Prop := fun Q =>
  StaticA "linearCombination" "([D[D)D" (fun P h args o => ∀ u v xs ys, args = [u, v] → DArr P h u xs → DArr P h v ys →
    SameLen xs ys (fun o => (xs = [] → RetD 0 o ∨ o.throwsExactly AIOOBE) ∧ (xs ≠ [] → LinOK (xs.zip ys) (lcArrays (xs.zip ys)) o)) o) Q ∧
  StaticA "linearCombination" "(DDDD)D" (fun P h args o => args.length = 4 → LinOK (pairsOf args) (lcPairs (pairsOf args)) o) Q ∧
  StaticA "linearCombination" "(DDDDDD)D" (fun P h args o => args.length = 6 → LinOK (pairsOf args) (lcPairs (pairsOf args)) o) Q ∧
  StaticA "linearCombination" "(DDDDDDDD)D" (fun P h args o => args.length = 8 → LinOK (pairsOf args) (lcPairs (pairsOf args)) o) Q

end Architect.Roots
