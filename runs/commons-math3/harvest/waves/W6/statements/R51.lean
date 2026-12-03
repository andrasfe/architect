/-
Root statement R51 (wave W6). ebeMultiply(v), ebeDivide(v): as R50 with x[i] * y[i] and x[i] / y[i] (E503, E504).
SKETCH: see Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def R51 : (Env → Program) → Prop := fun Q => EltWise "ebeMultiply" (· * ·) Q ∧ EltWise "ebeDivide" (· / ·) Q

end Architect.Roots
