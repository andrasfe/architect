/-
N14's contract (DESIGN.md §3.8), under N13 (ArrayRealVector arithmetic, wave W6): for
non-null double arrays of the same length, `DenseOps.elements(v)` returns a fresh array of
any RealVector's elements (as `getEntry` reads them; the witness takes its `toArray()`,
which agrees for the library's vectors); `DenseOps.sum`, `difference`, `product`,
`quotient` and `combination` return fresh arrays of the element-wise results;
`addInPlace`, `subtractInPlace`, `multiplyInPlace`, `divideInPlace` and `combineInto`
write those results into their first array; `dot`, `norm`, `l1Norm`, `lInfNorm`,
`distance`, `l1Distance` and `lInfDistance` return the left-to-right folds of Vec.lean
(`absD`, `maxD`); `hasNaN`, `hasInfinite` and `sameValues` (Java ==) decide those
properties. Bit for bit (as Double.equals); no other array changes. Nothing else.
SKETCH: see harvest/waves/W6/lean/Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def DO : String := "org.apache.commons.math3.linear.DenseOps"

def Fresh2 (m : String) (f : JDouble → JDouble → JDouble) : (Env → Program) → Prop := fun Q =>
  ∀ env h u v xs ys, DArr (Q env) h u xs → DArr (Q env) h v ys → xs.length = ys.length →
    ∃ o, RunsEntry (Q env) ⟨DO, m, "([D[D)[D"⟩ [u, v] h o ∧ Kept (Q env) h [u, v] o ∧
      ∃ r h', o = .ret r h' ∧ r ≠ u ∧ r ≠ v ∧ DArr (Q env) h' r ((xs.zip ys).map (fun p => f p.1 p.2))

def InPlace (m : String) (f : JDouble → JDouble → JDouble) : (Env → Program) → Prop := fun Q =>
  ∀ env h u xs d, DArr (Q env) h u xs →
    ∃ o, RunsEntry (Q env) ⟨DO, m, "([DD)V"⟩ [u, .double d] h o ∧ DArr (Q env) o.heap u (xs.map (fun x => f x d))

def Fold1 (m : String) (step : JDouble → JDouble → JDouble) (fin : JDouble → JDouble) : (Env → Program) → Prop := fun Q =>
  ∀ env h u xs, DArr (Q env) h u xs →
    ∃ o, RunsEntry (Q env) ⟨DO, m, "([D)D"⟩ [u] h o ∧ Kept (Q env) h [u] o ∧ RetD (fin (xs.foldl step 0)) o

def Fold2 (m : String) (step : JDouble → JDouble → JDouble → JDouble) (fin : JDouble → JDouble) : (Env → Program) → Prop := fun Q =>
  ∀ env h u v xs ys, DArr (Q env) h u xs → DArr (Q env) h v ys → xs.length = ys.length →
    ∃ o, RunsEntry (Q env) ⟨DO, m, "([D[D)D"⟩ [u, v] h o ∧ Kept (Q env) h [u, v] o ∧
      RetD (fin ((xs.zip ys).foldl (fun s p => step s p.1 p.2) 0)) o

def Decide1 (m : String) (p : List JDouble → Bool) : (Env → Program) → Prop := fun Q =>
  ∀ env h u xs, DArr (Q env) h u xs →
    ∃ o, RunsEntry (Q env) ⟨DO, m, "([D)Z"⟩ [u] h o ∧ Kept (Q env) h [u] o ∧ ∃ h', o = .ret (.int (if p xs then 1 else 0)) h'

def DenseOpsC : (Env → Program) → Prop := fun Q =>
  (∀ env h v xs, Vv (Q env) h v xs →
    ∃ o, RunsEntry (Q env) ⟨DO, "elements", "(" ++ RVd ++ ")[D"⟩ [v] h o ∧ VKept (Q env) h [v] o ∧
      ∃ r h', o = .ret r h' ∧ DArr (Q env) h' r xs) ∧
  Fresh2 "sum" (· + ·) Q ∧ Fresh2 "difference" (· - ·) Q ∧ Fresh2 "product" (· * ·) Q ∧ Fresh2 "quotient" (· / ·) Q ∧
  InPlace "addInPlace" (· + ·) Q ∧ InPlace "subtractInPlace" (· - ·) Q ∧
  InPlace "multiplyInPlace" (· * ·) Q ∧ InPlace "divideInPlace" (· / ·) Q ∧
  Fold2 "dot" (fun s x y => s + x * y) id Q ∧ Fold1 "norm" (fun s x => s + x * x) JDouble.sqrt Q ∧
  Fold1 "l1Norm" (fun s x => s + absD x) id Q ∧ Fold1 "lInfNorm" (fun s x => maxD s (absD x)) id Q ∧
  Fold2 "distance" (fun s x y => s + (x - y) * (x - y)) JDouble.sqrt Q ∧ Fold2 "l1Distance" (fun s x y => s + absD (x - y)) id Q ∧
  Fold2 "lInfDistance" (fun s x y => maxD s (absD (x - y))) id Q ∧
  Decide1 "hasNaN" (fun xs => xs.any JDouble.isNaN) Q ∧ Decide1 "hasInfinite" (fun xs => xs.any JDouble.isInf) Q ∧
  (∀ env h u v xs ys, DArr (Q env) h u xs → DArr (Q env) h v ys → xs.length = ys.length →
    ∃ o, RunsEntry (Q env) ⟨DO, "sameValues", "([D[D)Z"⟩ [u, v] h o ∧ Kept (Q env) h [u, v] o ∧
      ∃ h', o = .ret (.int (if (xs.zip ys).all (fun p => decide (deq p.1 p.2)) then 1 else 0)) h') ∧
  (∀ env h a b u v xs ys, DArr (Q env) h u xs → DArr (Q env) h v ys → xs.length = ys.length →
    ∃ o, RunsEntry (Q env) ⟨DO, "combination", "(D[DD[D)[D"⟩ [.double a, u, .double b, v] h o ∧ Kept (Q env) h [u, v] o ∧
      ∃ r h', o = .ret r h' ∧ r ≠ u ∧ r ≠ v ∧ DArr (Q env) h' r ((xs.zip ys).map (fun p => a * p.1 + b * p.2))) ∧
  (∀ env h a b u v xs ys, DArr (Q env) h u xs → DArr (Q env) h v ys → xs.length = ys.length → u ≠ v →
    ∃ o, RunsEntry (Q env) ⟨DO, "combineInto", "(D[DD[D)V"⟩ [.double a, u, .double b, v] h o ∧ Kept (Q env) h [v] o ∧
      DArr (Q env) o.heap u ((xs.zip ys).map (fun p => a * p.1 + b * p.2)))

end Architect.Contracts
