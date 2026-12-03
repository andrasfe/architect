/-
Shared definitions of the root statements R66–R76 (wave W8) for Commons Math's `MathArrays`:
static helpers on `double[]` and `int[]`, bit for bit. Element-wise formulas and
left-to-right sums from 0 in Java's double arithmetic (`JDouble`, as in Cx.lean); int
results in Java's 32-bit arithmetic only where no step overflows (the statements leave the
overflowing cases open, since the Javadoc speaks of the mathematical distance); `absD` and
`maxD` as in Vec.lean.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open), `DArr`, `IArr` and `ObjArr` (a
`double[]`, an `int[]` and a `double[][]` on the heap with the given contents, the last as
references) and `Fresh` (an array no argument reaches).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec

namespace Architect.Arr
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def MA : String := "org.apache.commons.math3.util.MathArrays"
def NODATAX : String := EX "NoDataException"
def MIAE : String := EX "MathIllegalArgumentException"

/-- The argument arrays read the same after the call (double[] and int[] alike). -/
def AKept (P : Program) (h : Heap) (args : List Value) (o : Outcome) : Prop :=
  Kept P h args o ∧ ∀ x ∈ args, ∀ ns, IArr P h x ns → IArr P o.heap x ns

/-- Every double[] other than v reads the same after the call. -/
def KeptBut (P : Program) (h : Heap) (v : Value) (o : Outcome) : Prop :=
  ∀ x xs, x ≠ v → DArr P h x xs → DArr P o.heap x xs

/-- A static entry of MathArrays whose outcome meets `spec`, leaving the argument arrays as
    they were, whether it returns or throws (`scaleInPlace`, which writes its argument, states
    its own frame with `Root`). -/
def StaticA (m d : String) (spec : Program → Heap → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨MA, m, d⟩ (fun P args h o => spec P h args o ∧ AKept P h args o)

/-- A fresh double[] holding ws, as Double.equals element by element. -/
def RetDA (P : Program) (h : Heap) (args : List Value) (ws : List JDouble) (o : Outcome) : Prop :=
  ∃ r h', o = .ret r h' ∧ r ∉ args ∧ Fresh h r ∧ ∃ zs, DArr P h' r zs ∧ zs.length = ws.length ∧
    ∀ p ∈ zs.zip ws, sameD p.1 p.2

/-- A fresh int[] holding ns. -/
def RetIA (P : Program) (h : Heap) (ns : List Int) (o : Outcome) : Prop :=
  ∃ r h', o = .ret r h' ∧ Fresh h r ∧ IArr P h' r ns

def RetI (n : Int) (o : Outcome) : Prop := ∃ h, o = .ret (.int n) h
def RetZ (b : Bool) (o : Outcome) : Prop := ∃ h, o = .ret (.bool b) h

/-- Two double[] of the same length, or DimensionMismatchException (a null array is left open). -/
def SameLen (xs ys : List JDouble) (spec : Outcome → Prop) (o : Outcome) : Prop :=
  (xs.length ≠ ys.length → o.throwsExactly DIMX) ∧ (xs.length = ys.length → spec o)

/-- A 32-bit int. -/
def I32 (n : Int) : Prop := -2^31 ≤ n ∧ n < 2^31

/-- Every difference fits in 32 bits (what `distance` needs: the double of a 32-bit int is exact). -/
def DiffsFit (ps : List (Int × Int)) : Prop := ∀ p ∈ ps, I32 (p.1 - p.2)

/-- Every difference and its absolute value fit in 32 bits (what `distanceInf` needs). -/
def AbsFit (ps : List (Int × Int)) : Prop := ∀ p ∈ ps, I32 (p.1 - p.2) ∧ I32 (p.1 - p.2).natAbs

/-- AbsFit, and every partial L1 sum fits in 32 bits too (what `distance1` needs). -/
def Fits (ps : List (Int × Int)) : Prop :=
  AbsFit ps ∧ ∀ k ≤ ps.length, I32 ((ps.take k).foldl (fun s p => s + ((p.1 - p.2).natAbs : Int)) 0)

/-- Java's 32-bit int arithmetic: n reduced to [-2^31, 2^31). -/
def wrap (n : Int) : Int := (n + 2^31) % 2^32 - 2^31
/-- FastMath.abs of the int `wrap n`: its negation for a negative one, wrapped (so
    Integer.MIN_VALUE stays itself). -/
def absW (n : Int) : Int := let m := wrap n; wrap (if m < 0 then -m else m)

/-- The first n entries of xs, with zeros past its end. -/
def padTo (xs : List JDouble) (n : Nat) : List JDouble := (xs.take n) ++ List.replicate (n - xs.length) 0

/-- start, start + stride, ..., start + (size - 1) * stride (`wrap` it for Java's int). -/
def seqL (size start stride : Int) : List Int := (List.range size.toNat).map (fun i => start + i * stride)

def NPE : String := "java.lang.NullPointerException"

/-- The order of doubles by their bit patterns, with -0.0 and +0.0 both at 0: adjacent
    doubles are 1 apart (Precision.equals(x, y, maxUlps)). -/
def ordD (x : JDouble) : Int :=
  let m : Int := (x.bits &&& 0x7FFFFFFFFFFFFFFF).toNat
  if x.bits &&& 0x8000000000000000 = 0 then m else -m

/-- Precision.equals(x, y): neither is NaN and no double lies strictly between them. -/
def near (x y : JDouble) : Bool := !x.isNaN && !y.isNaN && (ordD x - ordD y).natAbs ≤ 1
/-- Precision.equalsIncludingNaN(x, y): both NaN, or `near`. -/
def nearN (x y : JDouble) : Bool := (x.isNaN && y.isNaN) || near x y

/-- MathArrays.equals over (nullable) arrays: both null, or the same length and `eq` at
    every index. -/
def arrEq (eq : JDouble → JDouble → Bool) : Option (List JDouble) → Option (List JDouble) → Bool
  | none, none => true
  | some xs, some ys => xs.length == ys.length && (xs.zip ys).all (fun p => eq p.1 p.2)
  | _, _ => false

/-- The convolution sum at n, as the Javadoc's "straightforward computation": from 0, over
    k = max(0, n + 1 - |x|), ... while k < |h| and n - k ≥ 0, adding x[n - k] * h[k]. -/
def convAt (xs hs : List JDouble) (n : Nat) : JDouble :=
  ((List.range hs.length).filter (fun k => n + 1 ≤ xs.length + k ∧ k ≤ n)).foldl
    (fun s k => s + xs.getD (n - k) 0 * hs.getD k 0) 0

/-- Java's Double.compare as a total order: -0.0 below +0.0, every NaN equal and above
    +Infinity. -/
def dcmpLt (x y : JDouble) : Bool :=
  if x.isNaN then false else if y.isNaN then true
  else dlt x y || (x.bits = 0x8000000000000000 && y.bits = 0)

end Architect.Arr
