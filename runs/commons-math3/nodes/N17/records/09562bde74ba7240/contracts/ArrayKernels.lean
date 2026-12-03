/-
N18's contract (DESIGN.md §3.8), under N17 (MathArrays helpers, wave W8): on non-null
arrays of equal length where two are given (and, for `range`, 0 ≤ from ≤ x.length and
from ≤ to; for `copy` and `sequence`, a length or size ≥ 0; for `convolution`, two non-empty
arrays; for `concat`, non-null rows), `ArrayKernels` returns fresh arrays holding the
element-wise results, the left-to-right sums from 0 (the int distances and `sequence` in
Java's 32-bit arithmetic, `wrap` and `absW`), the one-ulp comparison (`near`, `nearN` of Arr.lean), the copies
with zeros past the end, the convolution sums (`convAt`), the concatenation, the distinct
values in descending Double.compare order, the index of the first infinite entry (or -1),
the sum of the entries that are not NaN, and the normalized entries. Bit for bit (as
Double.equals); no argument changes, except that `scaleInto` multiplies its own array.
Nothing else.
SKETCH: see harvest/waves/W8/lean/Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def AK : String := "org.apache.commons.math3.util.ArrayKernels"

/-- Entry m of ArrayKernels on args terminates with an outcome meeting `spec`, leaving every
    argument array as it was. -/
def Runs (P : Program) (m d : String) (args : List Value) (h : Heap) (spec : Program → Outcome → Prop) : Prop :=
  ∃ o, RunsEntry P ⟨AK, m, d⟩ args h o ∧ AKept P h args o ∧ spec P o

def Paired (m : String) (f : JDouble → JDouble → JDouble) : Program → Prop := fun P =>
  ∀ h u v xs ys, DArr P h u xs → DArr P h v ys → xs.length = ys.length →
    Runs P m "([D[D)[D" [u, v] h (fun P o => RetDA P h [u, v] ((xs.zip ys).map (fun p => f p.1 p.2)) o)

def Fold (m : String) (f : List (JDouble × JDouble) → JDouble) : Program → Prop := fun P =>
  ∀ h u v xs ys, DArr P h u xs → DArr P h v ys → xs.length = ys.length →
    Runs P m "([D[D)D" [u, v] h (fun _ o => RetD (f (xs.zip ys)) o)

def FoldI (m d : String) (spec : List (Int × Int) → Outcome → Prop) : Program → Prop := fun P =>
  ∀ h u v ms ns, IArr P h u ms → IArr P h v ns → ms.length = ns.length →
    Runs P m d [u, v] h (fun _ o => spec (ms.zip ns) o)

def ArrayKernelsAt : Program → Prop := fun P =>
  (∀ h c v xs, DArr P h v xs →
    Runs P "scaled" "(D[D)[D" [.double c, v] h (fun P o => RetDA P h [v] (xs.map (· * c)) o)) ∧
  (∀ h c v xs, DArr P h v xs → ∃ o, RunsEntry P ⟨AK, "scaleInto", "(D[D)V"⟩ [.double c, v] h o ∧
    (∃ h', o = .ret .void h') ∧ (∃ zs, DArr P o.heap v zs ∧ zs.length = xs.length ∧ ∀ p ∈ zs.zip xs, sameD p.1 (p.2 * c)) ∧
    KeptBut P h v o) ∧
  Paired "sum" (· + ·) P ∧ Paired "difference" (· - ·) P ∧ Paired "product" (· * ·) P ∧ Paired "quotient" (· / ·) P ∧
  Fold "l1" (fun ps => ps.foldl (fun s p => s + absD (p.1 - p.2)) 0) P ∧
  Fold "l2" (fun ps => JDouble.sqrt (ps.foldl (fun s p => s + (p.1 - p.2) * (p.1 - p.2)) 0)) P ∧
  Fold "lInf" (fun ps => ps.foldl (fun m p => maxD m (absD (p.1 - p.2))) 0) P ∧
  FoldI "l1" "([I[I)I" (fun ps => RetI (ps.foldl (fun s p => wrap (s + absW (p.1 - p.2))) 0)) P ∧
  FoldI "l2" "([I[I)D" (fun ps => RetD (JDouble.sqrt (ps.foldl (fun s p =>
      s + JDouble.ofInt (wrap (p.1 - p.2)) * JDouble.ofInt (wrap (p.1 - p.2))) 0))) P ∧
  FoldI "lInf" "([I[I)I" (fun ps => RetI (ps.foldl (fun m p => max m (absW (p.1 - p.2))) 0)) P ∧
  (∀ h u v xs ys b, DArr P h u xs → DArr P h v ys → xs.length = ys.length →
    Runs P "allNear" "([D[DZ)Z" [u, v, .bool b] h (fun _ o => RetZ (arrEq (if b then nearN else near) (some xs) (some ys)) o)) ∧
  (∀ h v xs n, DArr P h v xs → 0 ≤ n →
    Runs P "copy" "([DI)[D" [v, .int n] h (fun P o => RetDA P h [v] (padTo xs n.toNat) o)) ∧
  (∀ h v xs a b, DArr P h v xs → 0 ≤ a → a ≤ xs.length → a ≤ b →
    Runs P "range" "([DII)[D" [v, .int a, .int b] h (fun P o => RetDA P h [v] (padTo (xs.drop a.toNat) (b - a).toNat) o)) ∧
  (∀ h n a d, 0 ≤ n →
    Runs P "sequence" "(III)[I" [.int n, .int a, .int d] h (fun P o => RetIA P h ((seqL n a d).map wrap) o)) ∧
  (∀ h u v xs hs, DArr P h u xs → DArr P h v hs → xs ≠ [] → hs ≠ [] →
    Runs P "convolution" "([D[D)[D" [u, v] h (fun P o =>
      RetDA P h [u, v] ((List.range (xs.length + hs.length - 1)).map (convAt xs hs)) o)) ∧
  (∀ h v vs xss, ObjArr P h v vs → vs.length = xss.length → (∀ p ∈ vs.zip xss, DArr P h p.1 p.2) →
    Runs P "concat" "([[D)[D" [v] h (fun P o => RetDA P h (v :: vs) xss.join o ∧ Kept P h vs o ∧ ObjArr P o.heap v vs)) ∧
  (∀ h v xs, DArr P h v xs →
    Runs P "distinctDescending" "([D)[D" [v] h (fun P o => ∃ r h', o = .ret r h' ∧ r ≠ v ∧ Fresh h r ∧ ∃ ws, DArr P h' r ws ∧
      (∀ x ∈ xs, ∃ w ∈ ws, sameD w x) ∧ (∀ w ∈ ws, ∃ x ∈ xs, sameD w x) ∧ ws.Chain' (fun a b => dcmpLt b a))) ∧
  (∀ h v xs, DArr P h v xs →
    Runs P "firstInfinite" "([D)I" [v] h (fun _ o =>
      RetI (((List.range xs.length).find? (fun i => (xs.getD i 0).isInf)).map (fun i => (i : Int)) |>.getD (-1)) o)) ∧
  (∀ h v xs, DArr P h v xs →
    Runs P "sumOfNumbers" "([D)D" [v] h (fun _ o => RetD ((xs.filter (fun x => !x.isNaN)).foldl (· + ·) 0) o)) ∧
  (∀ h v xs t s, DArr P h v xs →
    Runs P "normalized" "([DDD)[D" [v, .double t, .double s] h (fun P o =>
      RetDA P h [v] (xs.map (fun x => if x.isNaN then JDouble.nan else x * t / s)) o))

/-- For every environment. -/
def ArrayKernelsC : (Env → Program) → Prop := fun Q => ∀ env, ArrayKernelsAt (Q env)

end Architect.Contracts
