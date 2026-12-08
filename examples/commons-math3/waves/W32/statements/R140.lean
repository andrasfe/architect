/-
Root statement R140 (wave W32). scalarAdd(d), scalarMultiply(d) and transpose() of
AbstractRealMatrix on an Array2DRowRealMatrix holding x: a fresh matrix holding x[r][c] + d,
x[r][c] * d, and x[c][r], sharing no row with the receiver, which is left as it was
(E3101-E3103).
SKETCH: see Grid.lean.
-/
import JVM
import Architect.Grid

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid

def Scalar (m : String) (f : JDouble → JDouble → JDouble) : (Env → Program) → Prop :=
  OnA m ("(D)" ++ RMd) (fun P h args x rest o => ∀ d, rest = [.double d] →
    RetM P h args (x.map (·.map (fun e => f e d))) o)

def R140 : (Env → Program) → Prop := fun Q =>
  Scalar "scalarAdd" (· + ·) Q ∧ Scalar "scalarMultiply" (· * ·) Q ∧
  OnA "transpose" ("()" ++ RMd) (fun P h args x rest o => rest = [] → RetM P h args (transposeR x) o) Q

end Architect.Roots
