/-
Root statement R132 (wave W27). StatUtils.mode(x) and mode(x, begin, length) (E2601-E2602):
NullArgumentException (exactly) for a null array; NotPositiveException (exactly) for a
negative begin, then for a negative length; for a slice inside the array, a new double[]
holding, in increasing order, every value that occurs most often in the slice, NaN ignored
(empty when the slice is empty or all NaN). Values are told apart as the original's
Frequency tells them apart (Double.compareTo, so 0.0 and -0.0 are two values); where the
slice holds zeros of both signs, the zeros may also be counted as one value, reported as
0.0 or as -0.0 (the Javadoc does not say). A slice past the end of the array gives a
MathIllegalArgumentException (the Javadoc) or the original's ArrayIndexOutOfBoundsException,
or for an empty slice the original's empty array.
The array is left as it was. Left open: a slice end beyond the int range, every message.
SKETCH: see harvest/waves/W23/lean/Quant.lean (sortCmp).
-/
import JVM
import Architect.Quant

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Quant

/-- Adjacent equal (Double.equals) values of a sorted list taken once. -/
def mdDedup : List JDouble → List JDouble
  | x :: y :: r => if x.bits = y.bits then mdDedup (y :: r) else x :: mdDedup (y :: r)
  | r => r

/-- The values of ys (NaN ignored) occurring most often, each once, in Double.compareTo order. -/
def mdModes (ys : List JDouble) : List JDouble :=
  let zs := sortCmp (ys.filter (fun x => !x.isNaN))
  let c := fun x => (zs.filter (fun z => z.bits = x.bits)).length
  let m := (zs.map c).foldl max 0
  mdDedup (zs.filter (fun x => c x = m))

def mdBothZeros (ys : List JDouble) : Bool := ys.any (fun x => x.isZero && x.bits = 0) && ys.any (fun x => x.isZero && x.bits ≠ 0)

/-- ys with every zero replaced by z. -/
def mdZeros (z : JDouble) (ys : List JDouble) : List JDouble := ys.map (fun x => if x.isZero then z else x)

/-- The outcome for the slice ys: a new double[] holding mdModes ys, or, where ys holds both
    zeros, the modes with the zeros counted as one value, reported as 0.0 or as -0.0. -/
def mdRet (P : Program) (h : Heap) (v : Value) (ys : List JDouble) (o : Outcome) : Prop :=
  ∃ r h' ws, o = .ret r h' ∧ r ≠ v ∧ DArr P h' r ws ∧
    (ws = mdModes ys ∨
     (mdBothZeros ys ∧ (ws = mdModes (mdZeros 0 ys) ∨ ws = mdModes (mdZeros (-0) ys))))

/-- The checks and the result for the slice [b, b + lf xs) of the array v. -/
def mdSpec (P : Program) (h : Heap) (v : Value) (b : Int) (lf : List JDouble → Int) (o : Outcome) : Prop :=
  (v = .null → o.throwsExactly NAE) ∧
  ∀ xs, DArr P h v xs → let l := lf xs
    (b < 0 → o.throwsExactly NOTPOS) ∧
    (0 ≤ b → l < 0 → o.throwsExactly NOTPOS) ∧
    (0 ≤ b → 0 ≤ l → b + l ≤ 2147483647 → b + l > xs.length →
       o.throws MIAE ∨ o.throwsExactly "java.lang.ArrayIndexOutOfBoundsException" ∨
       (l = 0 ∧ ∃ r h', o = .ret r h' ∧ DArr P h' r [])) ∧
    (0 ≤ b → 0 ≤ l → b + l ≤ xs.length → mdRet P h v (slice xs b.toNat l.toNat) o)

def R132 : (Env → Program) → Prop := fun Q =>
  StaticS "mode" "([D)[D" (fun P h args o => ∀ v, args = [v] → mdSpec P h v 0 (fun xs => xs.length) o) Q ∧
  StaticS "mode" "([DII)[D" (fun P h args o => ∀ v b l, args = [v, .int b, .int l] → mdSpec P h v b (fun _ => l) o) Q

end Architect.Roots
