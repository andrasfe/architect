/-
Shared definitions of the root statements R39–R49 (wave W5) for Commons Math's `StatUtils`:
descriptive statistics of a `double[]` (or a range of one), bit for bit. Each statement
gives the argument checks and the fold the Javadoc describes (with the algorithms the
Javadoc points to in `Mean` and `Variance`), in Java's double arithmetic (`JDouble`, as in
Cx.lean), left to right over the range.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `DArr`, a `double[]` on the heap
with the given contents.
-/
import JVM
import Architect.Fraction
import Architect.Cx

namespace Architect.Stats
open JVM Architect.Fraction Architect.Cx

def SU : String := "org.apache.commons.math3.stat.StatUtils"
def EX (n : String) : String := "org.apache.commons.math3.exception." ++ n
def NAE : String := EX "NullArgumentException"
def NOTPOS : String := EX "NotPositiveException"
def TOOLARGE : String := EX "NumberIsTooLargeException"
def DIM : String := EX "DimensionMismatchException"
def NODATA : String := EX "NoDataException"
def TOOSMALL : String := EX "NumberIsTooSmallException"

/-- The elements begin, ..., begin + length - 1. -/
def slice (xs : List JDouble) (b l : Nat) : List JDouble := (xs.drop b).take l

def sumL (xs : List JDouble) : JDouble := xs.foldl (· + ·) 0
def sumSqL (xs : List JDouble) : JDouble := xs.foldl (fun s x => s + x * x) 0
def prodL (xs : List JDouble) : JDouble := xs.foldl (· * ·) 1
def len (xs : List JDouble) : JDouble := JDouble.ofNat xs.length

/-- The two-pass mean: sum / n, corrected by the mean deviation from it (nonempty xs). -/
def meanL (xs : List JDouble) : JDouble :=
  let xbar := sumL xs / len xs
  xbar + (xs.foldl (fun c x => c + (x - xbar)) 0) / len xs

/-- The corrected two-pass variance around m (length > 1); divisor n - 1 or n. -/
def varL (xs : List JDouble) (m : JDouble) (corrected : Bool) : JDouble :=
  let acc := xs.foldl (fun s x => s + (x - m) * (x - m)) 0
  let acc2 := xs.foldl (fun s x => s + (x - m)) 0
  (acc - (acc2 * acc2 / len xs)) / (if corrected then len xs - 1 else len xs)

/-- Variance's evaluate: NaN for none, 0 for one value. -/
def varOf (xs : List JDouble) (m : JDouble) (corrected : Bool) : JDouble :=
  match xs with
  | [] => JDouble.nan
  | [_] => 0
  | _ => varL xs m corrected

/-- max/min as Max and Min fold: start from the first element, skip NaN, keep the running
    value when `keep r x` (so NaN only when every element is NaN). -/
def extremeL (keep : JDouble → JDouble → Bool) : List JDouble → JDouble
  | [] => JDouble.nan
  | x :: xs => (x :: xs).foldl (fun r y => if y.isNaN then r else if keep r y then r else y) x

/-- A `double` result equal to w as `Double.equals` (every NaN alike). -/
def RetD (w : JDouble) (o : Outcome) : Prop := ∃ x h, o = .ret (.double x) h ∧ sameD x w

/-- The argument arrays are left as they were: each double[] argument holds the same
    contents after the call, whether it returned or threw. -/
def Kept (P : Program) (h : Heap) (args : List Value) (o : Outcome) : Prop :=
  ∀ x ∈ args, ∀ xs, DArr P h x xs → DArr P o.heap x xs

/-- Java's `<` and `>` on doubles (IEEE 754 compareQuietLess): false when either is NaN,
    0.0 and -0.0 equal, otherwise the order of the extended reals. -/
def dlt (x y : JDouble) : Bool := !x.isNaN && !y.isNaN && JDouble.ieeeLt x y
def dgt (x y : JDouble) : Bool := dlt y x

/-- The range checks of MathArrays.verifyValues, in its order, then `spec` on the range.
    A range end past Integer.MAX_VALUE is left open. -/
def Ranged (xs : Option (List JDouble)) (b l : Int) (spec : List JDouble → Outcome → Prop) (o : Outcome) : Prop :=
  match xs with
  | none => o.throwsExactly NAE
  | some xs =>
    (b < 0 ∨ l < 0 → o.throwsExactly NOTPOS) ∧
    (0 ≤ b → 0 ≤ l → b + l ≤ 2147483647 → b + l > xs.length → o.throwsExactly TOOLARGE) ∧
    (0 ≤ b → 0 ≤ l → b + l ≤ xs.length → spec (slice xs b.toNat l.toNat) o)

/-- A static entry of StatUtils whose arguments `args` decode to `xs` (none for null) and
    whose outcome meets `spec`, leaving the arrays as they were. -/
def StaticS (m d : String) (spec : Program → Heap → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨SU, m, d⟩ (fun P args h o => spec P h args o ∧ Kept P h args o)

/-- `v` is null (none) or a double[] holding xs. -/
def ArrOpt (P : Program) (h : Heap) (v : Value) : Option (List JDouble) → Prop
  | none => v = .null
  | some xs => DArr P h v xs

/-- A statistic of the whole array (d = "([D)D") and of a range (d = "([DII)D"); `f` gives
    none where the statement leaves the result open. -/
def WholeAndRange (m : String) (f : List JDouble → Option JDouble) : (Env → Program) → Prop := fun Q =>
  StaticS m "([D)D" (fun P h args o => ∀ v xs, args = [v] → ArrOpt P h v xs →
      Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys o => ∀ w, f ys = some w → RetD w o) o) Q ∧
  StaticS m "([DII)D" (fun P h args o => ∀ v xs b l, args = [v, .int b, .int l] → ArrOpt P h v xs →
      Ranged xs b l (fun ys o => ∀ w, f ys = some w → RetD w o) o) Q

/-- A fold that is left open on an empty range. -/
def nonEmpty (g : List JDouble → JDouble) (ys : List JDouble) : Option JDouble := if ys.isEmpty then none else some (g ys)

end Architect.Stats
