/-
Shared definitions of the root statements R110–R113 (wave W18) for the argument checks of
Commons Math's `MathArrays`: the order of a double[] (checkOrder, isMonotonic), the sign of
its entries (checkPositive, checkNotNaN, checkNonNegative on long[] and long[][]), the shape
of a long[][] (checkRectangular) and the lengths of two int[] or double[]
(checkEqualLength). Comparisons are Java's on doubles (Stats.lean: `dlt`, `dgt`; false when
either side is NaN, 0.0 and -0.0 equal).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open), `DArr` and `IArr` (Arr.lean), `JArr`
(a long[] on the heap with the given contents), `ObjArr` (an array of references, as in Arr.lean, here of long[] rows) and
`StaticField` (the value of a static field), all assumed from the JVM model.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr

namespace Architect.Mono
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def ODIR : String := "org.apache.commons.math3.util.MathArrays$OrderDirection"
/-- The OrderDirection type in a method descriptor. -/
def ODIRD : String := "Lorg/apache/commons/math3/util/MathArrays$OrderDirection;"

def NMSE : String := EX "NonMonotonicSequenceException"
def NSPE : String := EX "NotStrictlyPositiveException"
def NANX : String := EX "NotANumberException"
def NOTPOSX : String := EX "NotPositiveException"
def NAEX : String := EX "NullArgumentException"

/-- d is the constant INCREASING (inc) or DECREASING (not inc) of OrderDirection. -/
def DirIs (P : Program) (h : Heap) (d : Value) (inc : Bool) : Prop :=
  StaticField P h ⟨ODIR, if inc then "INCREASING" else "DECREASING"⟩ = d

/-- Java's `<=` and `>=` on doubles: false when either is NaN. -/
def dle (x y : JDouble) : Bool := !x.isNaN && !y.isNaN && !dlt y x
def dge (x y : JDouble) : Bool := dle y x

/-- x breaks the order after prev: for increasing, x ≤ prev (strict) or x < prev; for
    decreasing, x ≥ prev (strict) or x > prev. -/
def breaks (inc strict : Bool) (prev x : JDouble) : Bool :=
  if inc then (if strict then dle x prev else dlt x prev) else (if strict then dge x prev else dgt x prev)

/-- Whether some entry breaks the order after the one before it. -/
def unordered (inc strict : Bool) (xs : List JDouble) : Bool :=
  (xs.zip xs.tail).any (fun p => breaks inc strict p.1 p.2)

/-- The order checks on a nonempty array and a non-null direction: `bad` when two adjacent
    entries before the first NaN break the order (the Javadoc and the original agree there);
    otherwise, on an array without NaN, `ok`. Left open: an empty or null array (the
    original reads val[0]), an array whose only breaks, if any, involve or follow a NaN (no
    order is defined for NaN; the original's comparisons with it are all false), a null
    direction. -/
def OrderedArr (xs : List JDouble) (inc strict : Bool) (ok bad : Outcome → Prop) (o : Outcome) : Prop :=
  xs ≠ [] →
    (unordered inc strict (xs.takeWhile (fun x => !x.isNaN)) = true → bad o) ∧
    ((∀ x ∈ xs, ¬ x.isNaN) → unordered inc strict xs = false → ok o)

/-- A long[][] v of rows rs (references) holding `rows`, read the same after the call. -/
def LongsKept (P : Program) (h : Heap) (v : Value) (rs : List Value) (rows : List (List Int)) (o : Outcome) : Prop :=
  ObjArr P o.heap v rs ∧ ∀ p ∈ rs.zip rows, JArr P o.heap p.1 p.2

def RetV (o : Outcome) : Prop := ∃ h, o = .ret .void h

end Architect.Mono
