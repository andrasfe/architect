/-
Root statement R148 (wave W35). power(p) of AbstractRealMatrix on an Array2DRowRealMatrix
holding x: NotPositiveException (exactly) for p < 0, then NonSquareMatrixException (exactly)
when x is not square; otherwise a fresh matrix holding `powO x p` (the identity for p = 0, a
copy for p = 1, else the original's order of squarings and products, bit for bit) sharing no
row with the receiver (E3401). The receiver is left as it was.
SKETCH: see MatPow.lean.
-/
import JVM
import Architect.MatPow

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid Architect.MatPow

def R148 : (Env → Program) → Prop := fun Q =>
  OnA "power" ("(I)" ++ RMd) (fun P h args x rest o => ∀ p, rest = [.int p] → MKept P h args o ∧
    (p < 0 → o.throwsExactly NPX) ∧
    (0 ≤ p → nrows x ≠ ncols x → o.throwsExactly NSQX) ∧
    (0 ≤ p → nrows x = ncols x → RetM P h args (powO x p.toNat) o)) Q

end Architect.Roots
