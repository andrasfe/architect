/-
Root statement R143 (wave W33). getSubMatrix(startRow, endRow, startColumn, endColumn) of
AbstractRealMatrix on an Array2DRowRealMatrix holding x: the first failing index check, in
the original's order, throws its exception exactly (OutOfRangeException,
NumberIsTooSmallException); otherwise a fresh matrix holding rows startRow..endRow and
columns startColumn..endColumn (inclusive) (E3201). getRowMatrix(r) and getColumnMatrix(c):
OutOfRangeException (exactly) outside, otherwise a fresh 1 x n or n x 1 matrix holding that
row or column (E3202, E3203). The receiver is left as it was.
SKETCH: see Sub.lean.
-/
import JVM
import Architect.Sub

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid Architect.Sub

def R143 : (Env → Program) → Prop := fun Q =>
  OnA "getSubMatrix" ("(IIII)" ++ RMd) (fun P h args x rest o => ∀ r0 r1 c0 c1,
    rest = [.int r0, .int r1, .int c0, .int c1] → MKept P h args o ∧
    (∀ e, rangeFault x r0 r1 c0 c1 = some e → o.throwsExactly e) ∧
    (rangeFault x r0 r1 c0 c1 = none → RetM P h args (block x r0.toNat r1.toNat c0.toNat c1.toNat) o)) Q ∧
  OnA "getRowMatrix" ("(I)" ++ RMd) (fun P h args x rest o => ∀ r, rest = [.int r] → MKept P h args o ∧
    (outside (nrows x) r → o.throwsExactly OUTX) ∧
    (¬ outside (nrows x) r → RetM P h args [x.getD r.toNat []] o)) Q ∧
  OnA "getColumnMatrix" ("(I)" ++ RMd) (fun P h args x rest o => ∀ c, rest = [.int c] → MKept P h args o ∧
    (outside (ncols x) c → o.throwsExactly OUTX) ∧
    (¬ outside (ncols x) c → RetM P h args ((col x c.toNat).map (fun e => [e])) o)) Q

end Architect.Roots
