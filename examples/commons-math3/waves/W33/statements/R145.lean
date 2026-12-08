/-
Root statement R145 (wave W33). copySubMatrix of AbstractRealMatrix on an
Array2DRowRealMatrix holding x, with ranges (E3205) or selections (E3206) as in R143 and
R144, and a destination double[][] holding rows ds: the index checks first, as there; then
MatrixDimensionMismatchException (exactly) when ds has fewer rows than the block, or one of
its first rows (as many as the block has) is shorter than the block's width; otherwise the
block is written into the upper-left part of ds, row by row (rows of ds that are the same
array get each write in turn), and nothing else changes. With ranges, nothing changes when it
throws (no double[] anywhere, the destination's rows included); with selections, the index
arrays are left as they were. The statement assumes no row of the destination is a row
array of the receiver itself (rows taken from getDataRef()): there the original reads rows
it has already overwritten, which the receiver frame below could not state. Left open: a null destination, an empty one (the Javadoc's "too small"; the original
reads its first row and throws ArrayIndexOutOfBoundsException), a null row among the first
rows (the original may have written the rows before it), and, with selections, what the destination holds after a MatrixDimensionMismatchException
(the original has written the rows before the short one).
SKETCH: see Sub.lean.
-/
import JVM
import Architect.Sub

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid Architect.Sub

def MDX : String := "org.apache.commons.math3.linear.MatrixDimensionMismatchException"

/-- ds can take a block of n rows and m columns: enough rows, each of the first n long enough. -/
def Fits (ds : Rows) (n m : Nat) : Bool := n ≤ ds.length && (ds.take n).all (fun row => m ≤ row.length)

/-- The destination value d holds the row arrays dr (references) with contents ds; none of the
    first n is null, and it has at least one row. -/
def Dest (P : Program) (h : Heap) (d : Value) (n : Nat) (dr : List Value) (ds : Rows) : Prop :=
  ObjArr P h d dr ∧ dr ≠ [] ∧ dr.length = ds.length ∧ (∀ i < min n dr.length, DArr P h (dr.getD i .null) (ds.getD i [])) ∧
  (∀ i < dr.length, dr.getD i .null ≠ .null → DArr P h (dr.getD i .null) (ds.getD i []))

/-- After the row-major writes of b into the row arrays dr, every double[] holds what those
    writes leave in it (later writes to the same array win). -/
def Written (P : Program) (h : Heap) (dr : List Value) (b : Rows) (o : Outcome) : Prop :=
  ∀ u zs, DArr P h u zs → DArr P o.heap u
    ((List.range b.length).foldl (fun acc i => if dr.getD i .null = u then
      (List.range (b.getD i []).length).foldl (fun a j => a.set j ((b.getD i []).getD j 0)) acc else acc) zs)

def CopySpec (P : Program) (h : Heap) (args : List Value) (x : Rows) (fault : Option String) (b : Rows)
    (d : Value) (keepOnThrow : Bool) (o : Outcome) : Prop :=
  SharesNoRow h (args.headD .null) [d] →
  MKept P h (args.take 1) o ∧ IKept P h args o ∧
  (∀ e, fault = some e → o.throwsExactly e ∧ AllKept P h o) ∧
  (fault = none → ∀ dr ds, Dest P h d b.length dr ds →
    (¬ Fits ds b.length (ncols b) → o.throwsExactly MDX ∧ (keepOnThrow → AllKept P h o)) ∧
    (Fits ds b.length (ncols b) → (∃ h', o = .ret .void h') ∧ Written P h dr b o))

def R145 : (Env → Program) → Prop := fun Q =>
  OnA "copySubMatrix" "(IIII[[D)V" (fun P h args x rest o => ∀ r0 r1 c0 c1 d,
    rest = [.int r0, .int r1, .int c0, .int c1, d] →
    CopySpec P h args x (rangeFault x r0 r1 c0 c1) (block x r0.toNat r1.toNat c0.toNat c1.toNat) d true o) Q ∧
  OnA "copySubMatrix" "([I[I[[D)V" (fun P h args x rest o => ∀ vr vc d rs cs,
    rest = [vr, vc, d] → IntsOpt P h vr rs → IntsOpt P h vc cs →
    CopySpec P h args x (pickFault x rs cs) (pick x ((rs.getD [])) ((cs.getD []))) d false o) Q

end Architect.Roots
