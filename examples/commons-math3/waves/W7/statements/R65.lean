/-
Root statement R65 (wave W7). getRowDimension(), getColumnDimension(): the number of rows and of columns (E612, E613).
SKETCH: see Mat.lean.
-/
import JVM
import Architect.Mat

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat

def R65 : (Env → Program) → Prop := fun Q =>
  OnM "getRowDimension" "()I" (fun P h args x _ o => ∃ h', o = .ret (.int (nrows x)) h') Q ∧
  OnM "getColumnDimension" "()I" (fun P h args x _ o => ∃ h', o = .ret (.int (ncols x)) h') Q

end Architect.Roots
