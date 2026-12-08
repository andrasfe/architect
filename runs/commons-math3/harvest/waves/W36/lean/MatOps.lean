/-
Shared definitions of the root statements R149–R151 (wave W36) for the operations
`AbstractRealMatrix` gives `Array2DRowRealMatrix` with another matrix or a vector:
add, subtract, multiply and preMultiply by a RealMatrix, equals and hashCode, and
setRowVector and setColumnVector. As in W32's Grid.lean, the entries are those of
`AbstractRealMatrix` on a receiver of class exactly `Array2DRowRealMatrix` (`OnA`), read
through W7's `Mv`; an argument matrix of any class is read through its observers (`Mv`), an
argument vector through getDimension and getEntry (W6's `Vv`).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open), `Observes`, `Vv`, `ClassOf` and
`Implements` (the class of an object, and whether a class implements an interface).
-/
import JVM
import Architect.Vec
import Architect.MatPow
import Architect.Puts

namespace Architect.MatOps
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Mat Architect.Grid Architect.MatPow Architect.Puts

/-- Entry by entry: x[r][c] op y[r][c]. -/
def zipR (op : JDouble → JDouble → JDouble) (x y : Rows) : Rows :=
  (x.zip y).map (fun p => (p.1.zip p.2).map (fun q => op q.1 q.2))

/-- Same shape. -/
def sameShape (x y : Rows) : Bool := nrows x == nrows y && ncols x == ncols y

/-- equals by Java's == on every entry (NaN never equal, 0.0 == -0.0), after the shapes. -/
def eqR (x y : Rows) : Prop := sameShape x y ∧ ∀ r c, r < nrows x → c < ncols x → deq (at x r c) (at y r c)

/-- Double.hashCode: the canonical bits (one NaN) folded to 32 bits. -/
def hashD (d : JDouble) : UInt32 :=
  let b := if d.isNaN then (0x7ff8000000000000 : UInt64) else d.bits
  (b ^^^ (b >>> 32)).toUInt32

/-- AbstractRealMatrix.hashCode in 32-bit wraparound arithmetic. -/
def hashR (x : Rows) : UInt32 :=
  let h0 : UInt32 := (7 * 31 + (nrows x).toUInt32) * 31 + (ncols x).toUInt32
  (List.range (nrows x)).foldl (fun h r => (List.range (ncols x)).foldl (fun h c =>
    h * 31 + (11 * (r + 1).toUInt32 + 17 * (c + 1).toUInt32) * hashD (at x r c)) h) h0

/-- A UInt32 read as Java's signed int. -/
def asInt (u : UInt32) : Int := if u.toNat < 2 ^ 31 then u.toNat else u.toNat - 2 ^ 32

/-- v is an object whose class implements RealMatrix (whatever its entries read as). -/
def IsMatrix (P : Program) (h : Heap) (v : Value) : Prop :=
  ∃ c, ClassOf h v = some c ∧ Implements P c "org.apache.commons.math3.linear.RealMatrix"

def RetZ (b : Bool) (o : Outcome) : Prop := ∃ h, o = .ret (.bool b) h
def RetI32 (n : Int) (o : Outcome) : Prop := ∃ h, o = .ret (.int n) h

end Architect.MatOps
