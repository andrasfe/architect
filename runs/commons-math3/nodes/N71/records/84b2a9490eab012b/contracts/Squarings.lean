/-
N72's contract (DESIGN.md §3.8), under N71 (AbstractRealMatrix.power on an
Array2DRowRealMatrix, wave W35). One stateless class, Squarings: `power(x, p)` for a square,
rectangular double[][] holding x (at least one row) and p >= 0 returns a fresh array of
fresh rows holding W35's `powO x p` and changes no array. `fill(out, w)` for a matrix out of
w's shape calls out.setEntry(r, c, w[r][c]) for every entry in row-major order, stopping at
the first that throws and throwing it, and otherwise returns out (`SetsAll`); for an out of
class exactly Array2DRowRealMatrix sharing no row with w, that leaves out holding w and no
double[] but out's rows changed (the array w included). Nothing else.
SKETCH: see harvest/waves/W35/lean/MatPow.lean, harvest/waves/W34/lean/Puts.lean and
harvest/waves/W7/lean/Mat.lean.
-/
import JVM
import Architect.MatPow
import Architect.Sub
import Architect.Puts

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid Architect.Sub Architect.MatPow Architect.Puts

def SQUARINGS : String := "org.apache.commons.math3.linear.Squarings"

def SqRect (P : Program) (h : Heap) (v : Value) (x : Rows) : Prop :=
  0 < nrows x ∧ 0 < ncols x ∧ (∀ row ∈ x, row.length = ncols x) ∧ DDArr P h v x

def RMI : String := "org.apache.commons.math3.linear.RealMatrix"

/-- The row-major cells of w. -/
def cells (w : Rows) : List (Nat × Nat × JDouble) :=
  (List.range (nrows w)).flatMap (fun r => (List.range (ncols w)).map (fun c => (r, c, at w r c)))

/-- o is the outcome of calling m.setEntry(r, c, d) (dispatched on m's class) for each cell in
    turn, ending with the first that throws, or else returning m. -/
def SetsAll (P : Program) : Heap → Value → List (Nat × Nat × JDouble) → Outcome → Prop
  | h, m, [], o => o = .ret m h
  | h, m, (r, c, d) :: rest, o => ∃ o1, RunsEntry P ⟨RMI, "setEntry", "(IID)V"⟩ [m, .int r, .int c, .double d] h o1 ∧
      (o1.threw → o = o1) ∧ (∀ h1, o1 = .ret .void h1 → SetsAll P h1 m rest o)

def SquaringsAt : Program → Prop := fun P =>
  (∀ h v x (p : Int), SqRect P h v x → nrows x = ncols x → 0 ≤ p →
    ∃ o, RunsEntry P ⟨SQUARINGS, "power", "([[DI)[[D"⟩ [v, .int p] h o ∧
      ∃ r h', o = .ret r h' ∧ Fresh h r ∧ DDArrFresh P h h' r (powO x p.toNat) ∧ AllKept P h o) ∧
  (∀ h m y v w, Mv P h m y → SqRect P h v w → nrows y = nrows w → ncols y = ncols w → ∃ o,
    RunsEntry P ⟨SQUARINGS, "fill", "(" ++ RMd ++ "[[D)" ++ RMd⟩ [m, v] h o ∧ SetsAll P h m (cells w) o ∧
    (ClassIs P h m AM → SharesNoRow h m [v] → (∃ h', o = .ret m h') ∧ Mv P o.heap m w ∧ KeptButRows P h m o))

/-- For every environment. -/
def SquaringsC : (Env → Program) → Prop := fun Q => ∀ env, SquaringsAt (Q env)

end Architect.Contracts
