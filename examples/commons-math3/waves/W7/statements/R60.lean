/-
Root statement R60 (wave W7). add(m), subtract(m): MatrixDimensionMismatchException when the shapes differ, otherwise a fresh matrix of x[r][c] + y[r][c] (x[r][c] - y[r][c]) (E601, E602). A null operand is left open.
SKETCH: see Mat.lean.
-/
import JVM
import Architect.Mat

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat

def EltM (m : String) (f : JDouble → JDouble → JDouble) : (Env → Program) → Prop :=
  OnM m ("(" ++ AMd ++ ")" ++ AMd) (fun P h args x rest o => ∀ v y, rest = [v] → Mv P h v y →
    ((nrows y ≠ nrows x ∨ ncols y ≠ ncols x) → o.throwsExactly MDIMX) ∧
    (nrows y = nrows x → ncols y = ncols x → RetM P h args ((x.zip y).map (fun p => (p.1.zip p.2).map (fun q => f q.1 q.2))) o))

def R60 : (Env → Program) → Prop := fun Q => EltM "add" (· + ·) Q ∧ EltM "subtract" (· - ·) Q

end Architect.Roots
