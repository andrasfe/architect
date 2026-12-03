/-
Root statement R67 (wave W8). ebeAdd, ebeSubtract, ebeMultiply, ebeDivide(a, b): DimensionMismatchException when the lengths differ, otherwise a fresh array of a[i] + b[i], a[i] - b[i], a[i] * b[i], a[i] / b[i] (E703-E706); checkEqualLength(a, b, abort): true for equal lengths, otherwise DimensionMismatchException when abort and false when not (E713). A null array is left open.
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def Ebe (m : String) (f : JDouble → JDouble → JDouble) : (Env → Program) → Prop :=
  StaticA m "([D[D)[D" (fun P h args o => ∀ u v xs ys, args = [u, v] → DArr P h u xs → DArr P h v ys →
    SameLen xs ys (RetDA P h args ((xs.zip ys).map (fun p => f p.1 p.2))) o)

def R67 : (Env → Program) → Prop := fun Q =>
  Ebe "ebeAdd" (· + ·) Q ∧ Ebe "ebeSubtract" (· - ·) Q ∧ Ebe "ebeMultiply" (· * ·) Q ∧ Ebe "ebeDivide" (· / ·) Q ∧
  StaticA "checkEqualLength" "([D[DZ)Z" (fun P h args o => ∀ u v xs ys ab, args = [u, v, .bool ab] →
    DArr P h u xs → DArr P h v ys →
    (xs.length = ys.length → RetZ true o) ∧ (xs.length ≠ ys.length → if ab then o.throwsExactly DIMX else RetZ false o)) Q

end Architect.Roots
