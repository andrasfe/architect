/-
Root statement R144 (wave W33). getSubMatrix(selectedRows, selectedColumns) of
AbstractRealMatrix on an Array2DRowRealMatrix holding x: NullArgumentException for a null
row or column array, NoDataException for an empty one, OutOfRangeException for a row or
column index outside the matrix (each exactly, the first failing check in the original's
order); otherwise a fresh matrix whose entry (i, j) is x[rows[i]][columns[j]] (indices may
repeat) (E3204). The receiver and both index arrays are left as they were.
SKETCH: see Sub.lean.
-/
import JVM
import Architect.Sub

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid Architect.Sub

def R144 : (Env → Program) → Prop := fun Q =>
  OnA "getSubMatrix" ("([I[I)" ++ RMd) (fun P h args x rest o => ∀ vr vc rs cs,
    rest = [vr, vc] → IntsOpt P h vr rs → IntsOpt P h vc cs → MKept P h args o ∧ IKept P h args o ∧
    (∀ e, pickFault x rs cs = some e → o.throwsExactly e) ∧
    (∀ rs' cs', rs = some rs' → cs = some cs' → pickFault x rs cs = none → RetM P h args (pick x rs' cs') o)) Q

end Architect.Roots
