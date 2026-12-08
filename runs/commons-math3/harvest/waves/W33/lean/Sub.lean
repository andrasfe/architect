/-
Shared definitions of the root statements R143–R145 (wave W33) for the sub-matrix operations
`AbstractRealMatrix` gives `Array2DRowRealMatrix`: a block by index ranges or by selected
rows and columns, as a new matrix or copied into a given double[][], and a single row or
column as a matrix. As in W32's Grid.lean, the entries are those of `AbstractRealMatrix` on a
receiver of class exactly `Array2DRowRealMatrix` (`OnA`), read through W7's `Mv`.

The index checks come in the original's order (MatrixUtils.checkSubMatrixIndex): for ranges
the start row, the end row (OutOfRangeException), end row before start row
(NumberIsTooSmallException), then the same for columns; for selections a null row array,
a null column array (NullArgumentException), an empty one (NoDataException), then each row
index and each column index in order (OutOfRangeException).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open), `Observes` and `IArr`.
-/
import JVM
import Architect.Grid

namespace Architect.Sub
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid

def NTSX : String := EX "NumberIsTooSmallException"
def NOX : String := EX "NoDataException"
def NAX : String := EX "NullArgumentException"

def outside (n : Nat) (i : Int) : Bool := i < 0 || i ≥ n

/-- The first failing check for the ranges [r0, r1] x [c0, c1], as an exception class. -/
def rangeFault (x : Rows) (r0 r1 c0 c1 : Int) : Option String :=
  if outside (nrows x) r0 || outside (nrows x) r1 then some OUTX
  else if r1 < r0 then some NTSX
  else if outside (ncols x) c0 || outside (ncols x) c1 then some OUTX
  else if c1 < c0 then some NTSX else none

def block (x : Rows) (r0 r1 c0 c1 : Nat) : Rows :=
  ((List.range (r1 + 1 - r0)).map (· + r0)).map (fun r => ((List.range (c1 + 1 - c0)).map (· + c0)).map (fun c => at x r c))

/-- The first failing check for selections of rows rs and columns cs (none for null). -/
def pickFault (x : Rows) (rs cs : Option (List Int)) : Option String :=
  match rs, cs with
  | none, _ => some NAX
  | _, none => some NAX
  | some rs, some cs =>
    if rs = [] ∨ cs = [] then some NOX
    else if rs.any (outside (nrows x)) || cs.any (outside (ncols x)) then some OUTX else none

def pick (x : Rows) (rs cs : List Int) : Rows := rs.map (fun r => cs.map (fun c => at x r.toNat c.toNat))

/-- An int[] argument: null, or an array holding is. -/
def IntsOpt (P : Program) (h : Heap) (v : Value) : Option (List Int) → Prop
  | none => v = .null
  | some is => IArr P h v is

/-- Every int[] argument holds what it held. -/
def IKept (P : Program) (h : Heap) (args : List Value) (o : Outcome) : Prop :=
  ∀ v ∈ args, ∀ is, IArr P h v is → IArr P o.heap v is

/-- Every double[] on the heap holds what it held (the receiver's rows, a destination's rows,
    any argument), whether the call returns or throws. -/
def AllKept (P : Program) (h : Heap) (o : Outcome) : Prop :=
  ∀ u zs, DArr P h u zs → DArr P o.heap u zs

end Architect.Sub
