/-
Root statement R79 (wave W9). Precision.equalsWithRelativeTolerance(x, y, eps): true iff no double lies strictly between x and y or the relative difference |(x - y) / max(|x|, |y|)| is at most eps; false if either is NaN (E806). The Javadoc does not spell out the relative difference; the statement takes the code's |(x - y) / max(|x|, |y|)| in Java doubles.
SKETCH: see Cmp.lean.
-/
import JVM
import Architect.Cmp

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp

def R79 : (Env → Program) → Prop :=
  StaticC PR "equalsWithRelativeTolerance" "(DDD)Z" (fun args o => ∀ x y e, args = [.double x, .double y, .double e] →
    RetZ (withinUlps x y 1 || relWithin x y e) o)

end Architect.Roots
