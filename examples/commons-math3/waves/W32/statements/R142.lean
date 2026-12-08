/-
Root statement R142 (wave W32). getRow(r) and getColumn(c) of AbstractRealMatrix on an
Array2DRowRealMatrix holding x: OutOfRangeException (exactly) for an index outside the rows
or columns, otherwise a fresh array holding row r or column c; the receiver is left as it
was (E3108, E3109).
SKETCH: see Grid.lean.
-/
import JVM
import Architect.Grid

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid

def PickL (m : String) (n : Rows → Nat) (pick : Rows → Nat → List JDouble) : (Env → Program) → Prop :=
  OnA m "(I)[D" (fun P h args x rest o => ∀ i, rest = [.int i] → MKept P h args o ∧
    (i < 0 ∨ i ≥ n x → o.throwsExactly OUTX) ∧
    (0 ≤ i → i < n x → ∃ v h', o = .ret v h' ∧ Fresh h v ∧ DArr P h' v (pick x i.toNat)))

def R142 : (Env → Program) → Prop := fun Q =>
  PickL "getRow" nrows (fun x r => x.getD r []) Q ∧ PickL "getColumn" ncols col Q

end Architect.Roots
