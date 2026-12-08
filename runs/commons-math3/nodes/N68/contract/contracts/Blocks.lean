/-
N68's contract (DESIGN.md §3.8), under N67 (AbstractRealMatrix's sub-matrix operations on an
Array2DRowRealMatrix, wave W33). One stateless class, Blocks, on rectangular double[][]
holding x (W32's `Rect`), left as it was: `range(x, r0, r1, c0, c1)` for
0 <= r0 <= r1 < rows and 0 <= c0 <= c1 < columns returns a fresh array of fresh rows holding
W33's `block x r0 r1 c0 c1`; `pick(x, rows, cols)` for nonempty index arrays inside x returns
`pick x rows cols`, leaving the index arrays as they were. `copyInto(b, dest)` for a
rectangular b and a destination whose first b.length rows are non-null and at least as long
as b's rows, sharing no row with b, writes b row by row into their upper-left part (W33
R145's `Written`) and changes nothing else. range and pick change no array. `fill(out, b)` as W32's Grids.fill. Nothing else.
SKETCH: see harvest/waves/W33/lean/Sub.lean, harvest/waves/W33/statements/R145.lean and
harvest/waves/W32/lean/Grid.lean.
-/
import JVM
import Architect.Sub

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid Architect.Sub

def BLOCKS : String := "org.apache.commons.math3.linear.Blocks"

def BRect (P : Program) (h : Heap) (v : Value) (x : Rows) : Prop :=
  0 < nrows x ∧ 0 < ncols x ∧ (∀ row ∈ x, row.length = ncols x) ∧ DDArr P h v x

/-- A fresh array of fresh rows holding w; every double[] and int[] on the heap (the source's
    rows and the index arrays included) holds what it held. -/
def BRetRows (P : Program) (h : Heap) (args : List Value) (w : Rows) (o : Outcome) : Prop :=
  ∃ r h', o = .ret r h' ∧ Fresh h r ∧ DDArrFresh P h h' r w ∧ AllKept P h o ∧ IKept P h args o

/-- After the row-major writes of b into the row arrays dr, as R145's `Written`. -/
def BWritten (P : Program) (h : Heap) (dr : List Value) (b : Rows) (o : Outcome) : Prop :=
  ∀ u zs, DArr P h u zs → DArr P o.heap u
    ((List.range b.length).foldl (fun acc i => if dr.getD i .null = u then
      (List.range (b.getD i []).length).foldl (fun a j => a.set j ((b.getD i []).getD j 0)) acc else acc) zs)

def BlocksAt : Program → Prop := fun P =>
  (∀ h v x (r0 r1 c0 c1 : Int), BRect P h v x → 0 ≤ r0 → r0 ≤ r1 → r1 < nrows x → 0 ≤ c0 → c0 ≤ c1 → c1 < ncols x →
    ∃ o, RunsEntry P ⟨BLOCKS, "range", "([[DIIII)[[D"⟩ [v, .int r0, .int r1, .int c0, .int c1] h o ∧
      BRetRows P h [v] (block x r0.toNat r1.toNat c0.toNat c1.toNat) o) ∧
  (∀ h v x vr vc rs cs, BRect P h v x → IArr P h vr rs → IArr P h vc cs → rs ≠ [] → cs ≠ [] →
    (∀ r ∈ rs, ¬ outside (nrows x) r) → (∀ c ∈ cs, ¬ outside (ncols x) c) →
    ∃ o, RunsEntry P ⟨BLOCKS, "pick", "([[D[I[I)[[D"⟩ [v, vr, vc] h o ∧ BRetRows P h [v, vr, vc] (pick x rs cs) o) ∧
  (∀ h vb b vd dr, BRect P h vb b → SharesNoRow h vb [vd] → ObjArr P h vd dr → b.length ≤ dr.length →
    (∀ i < b.length, ∃ zs, DArr P h (dr.getD i .null) zs ∧ ncols b ≤ zs.length) →
    ∃ o, RunsEntry P ⟨BLOCKS, "copyInto", "([[D[[D)V"⟩ [vb, vd] h o ∧ (∃ h', o = .ret .void h') ∧
      ObjArr P o.heap vd dr ∧ BWritten P h dr b o) ∧
  (∀ h m y v w, Mv P h m y → BRect P h v w → nrows y = nrows w → ncols y = ncols w → ∃ o,
    RunsEntry P ⟨BLOCKS, "fill", "(" ++ RMd ++ "[[D)" ++ RMd⟩ [m, v] h o ∧
    (∃ h', o = .ret m h') ∧ Mv P o.heap m w ∧ BRect P o.heap v w)

/-- For every environment. -/
def BlocksC : (Env → Program) → Prop := fun Q => ∀ env, BlocksAt (Q env)

end Architect.Contracts
