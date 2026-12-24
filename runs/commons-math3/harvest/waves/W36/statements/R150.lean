/-
Root statement R150 (wave W36). equals(o) and hashCode() of AbstractRealMatrix on an
Array2DRowRealMatrix holding x. equals: true for the receiver itself; false for null and for
an object whose class does not implement RealMatrix; for a matrix holding y, true exactly when the shapes agree
and every entry is equal by Java's == (so a NaN entry is never equal, and 0.0 equals -0.0)
(E3505). hashCode: 7, then 31 h + rows, 31 h + columns, then for every entry in row-major
order 31 h + (11 (r + 1) + 17 (c + 1)) Double.hashCode(x[r][c]), in 32-bit wraparound
arithmetic (E3506). Both leave every object as it was. Left open: a RealMatrix whose
entries do not read as a rectangular matrix (a ragged Array2DRowRealMatrix made through
getDataRef(): the original throws ArrayIndexOutOfBoundsException).
SKETCH: see MatOps.lean.
-/
import JVM
import Architect.MatOps

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Mat Architect.Grid Architect.MatPow Architect.Puts Architect.MatOps

def R150 : (Env → Program) → Prop := fun Q =>
  OnA "equals" "(Ljava/lang/Object;)Z" (fun P h args x rest o => ∀ v, rest = [v] → AllKept P h o ∧ MKept P h args o ∧
    (v = args.headD .null → RetZ true o) ∧
    (v ≠ args.headD .null → (v = .null ∨ ¬ IsMatrix P h v) → RetZ false o) ∧
    (v ≠ args.headD .null → ∀ y, Mv P h v y → ∃ b, RetZ b o ∧ (b = true ↔ eqR x y))) Q ∧
  OnA "hashCode" "()I" (fun P h args x rest o => rest = [] → MKept P h args o ∧ RetI32 (asInt (hashR x)) o) Q

end Architect.Roots
