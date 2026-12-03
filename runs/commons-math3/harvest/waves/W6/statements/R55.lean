/-
Root statement R55 (wave W6). combine(a, b, y): DimensionMismatchException when the dimensions differ, otherwise a fresh vector of a * x[i] + b * y[i]; combineToSelf(a, b, y): the same values written into the receiver, which it returns (E512, E513).
SKETCH: see Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def R55 : (Env → Program) → Prop := fun Q =>
  OnV "combine" ("(DD" ++ RVd ++ ")" ++ AVd) (fun P h args xs rest o => ∀ a b v, rest = [.double a, .double b, v] →
    Binary P h v xs (fun ys o => RetFresh P h args ((xs.zip ys).map (fun p => a * p.1 + b * p.2)) o) o) Q ∧
  OnV "combineToSelf" ("(DD" ++ RVd ++ ")" ++ AVd) (fun P h args xs rest o => ∀ a b v, rest = [.double a, .double b, v] →
    Binary P h v xs (fun ys o => RetSelf P h args ((xs.zip ys).map (fun p => a * p.1 + b * p.2)) o) o) Q

end Architect.Roots
