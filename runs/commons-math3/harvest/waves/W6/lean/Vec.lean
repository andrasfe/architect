/-
Shared definitions of the root statements R50–R59 (wave W6) for Commons Math's
`ArrayRealVector`: vector arithmetic in IEEE double, bit for bit, with an operand that is
any `RealVector`. Operands are read through `getDimension()` and `getEntry(i)`, results
through `toArray()`. Element-wise formulas and left-to-right folds in Java's double
arithmetic (`JDouble`, as in Cx.lean); `absD` and `maxD` are FastMath.abs (the sign bit
cleared) and FastMath.max (NaN if either is NaN, +0.0 above -0.0).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats

namespace Architect.Vec
open JVM Architect.Fraction Architect.Cx Architect.Stats

def AV : String := "org.apache.commons.math3.linear.ArrayRealVector"
def RV : String := "org.apache.commons.math3.linear.RealVector"
def DIMX : String := EX "DimensionMismatchException"
def OUTX : String := EX "OutOfRangeException"

def absD (x : JDouble) : JDouble := JDouble.ofBits (x.bits &&& 0x7FFFFFFFFFFFFFFF)
def maxD (a b : JDouble) : JDouble :=
  if dgt a b then a else if dlt a b then b else if a.isNaN || b.isNaN then JDouble.nan
  else if a.bits = 0x8000000000000000 then b else a

/-- `v` is a RealVector whose `getDimension()` and `getEntry(i)` give xs. -/
def Vv (P : Program) (h : Heap) (v : Value) (xs : List JDouble) : Prop :=
  Observes P h v ⟨RV, "getDimension", "()I"⟩ (.int xs.length) ∧
  ∀ i (hi : i < xs.length), ∃ x, Observes P h v ⟨RV, "getEntry", "(I)D"⟩ (.double x) ∧ sameD x (xs.get ⟨i, hi⟩)

/-- Every argument vector reads the same after the call. -/
def VKept (P : Program) (h : Heap) (args : List Value) (o : Outcome) : Prop :=
  ∀ x ∈ args, ∀ xs, Vv P h x xs → Vv P o.heap x xs

/-- A fresh vector holding ws (as `toArray()`), leaving every argument as it was. Fresh
    includes its elements: writing to it later changes no argument. -/
def RetFresh (P : Program) (h : Heap) (args : List Value) (ws : List JDouble) (o : Outcome) : Prop :=
  (∃ r h', o = .ret r h' ∧ r ∉ args ∧ Vv P h' r ws) ∧ VKept P h args o

/-- The receiver itself, now holding ws; the other arguments as they were (except the
    receiver passed again as its own operand). -/
def RetSelf (P : Program) (h : Heap) (args : List Value) (ws : List JDouble) (o : Outcome) : Prop :=
  (∃ r h', o = .ret r h' ∧ args.head? = some r ∧ Vv P h' r ws) ∧ VKept P h (args.tail.filter (fun x => some x ≠ args.head?)) o

/-- An instance entry of ArrayRealVector on a receiver holding xs. -/
def OnV (m d : String) (spec : Program → Heap → List Value → List JDouble → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨AV, m, d⟩ (fun P args h o => ∀ r xs rest, args = r :: rest → Vv P h r xs → spec P h args xs rest o)

/-- A binary entry: a non-null RealVector operand (null is left open) of another dimension
    gives DimensionMismatchException, otherwise `spec` on both element lists. -/
def Binary (P : Program) (h : Heap) (v : Value) (xs : List JDouble) (spec : List JDouble → Outcome → Prop) (o : Outcome) : Prop :=
  ∀ ys, Vv P h v ys → (ys.length ≠ xs.length → o.throwsExactly DIMX) ∧ (ys.length = xs.length → spec ys o)

def RVd : String := "Lorg/apache/commons/math3/linear/RealVector;"
def AVd : String := "Lorg/apache/commons/math3/linear/ArrayRealVector;"

end Architect.Vec
