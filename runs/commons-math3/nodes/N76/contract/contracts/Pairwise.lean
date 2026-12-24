/-
N76's contract (DESIGN.md §3.8), under N75 (AbstractRealMatrix with another matrix or a
vector, on an Array2DRowRealMatrix, wave W36). One stateless class, Pairwise:
* `read(m)` for a non-null matrix m reads its entries with getEntry; when m holds y (any
  class) it returns a fresh array of fresh rows holding y; `readVector(v)` likewise for a
  vector holding a returns a fresh array holding a; both leave every double[] and every
  matrix and vector as it was.
* `plus(x, y)`, `minus(x, y)` for rectangular arrays of one shape return fresh rows holding
  W36's `zipR (+)` / `zipR (-)`; `times(x, y)` for rectangular x, y with x's width y's height
  (y at least one row) returns W35's `mulR x y`; `same(x, y)` for one shape returns whether
  every entry is equal by Java's ==; `hash(n, k, x)` for an n x k rectangular x (k = 0 when its
  rows are empty or it has none) returns W36's `hashR`. None changes any array.
* `fill(out, w)` calls out.setEntry(r, c, w[r][c]) for every entry in row-major order,
  stopping at the first that throws, else returns out; for an out of class exactly
  Array2DRowRealMatrix of w's shape sharing no row with w, that leaves out holding w and no
  other double[] changed.
* `putRow(m, i, a)` / `putColumn(m, i, a)` for a non-null m, i >= 0 and a double[] a call
  m.setEntry for each entry of a in index order (`PSetsAll`); for an m of class exactly
  Array2DRowRealMatrix holding y with distinct row arrays, i inside, a of the matching length
  and not one of m's rows, m then holds W34's `withRow`/`withCol` y i a and no other double[]
  changed.
Nothing else.
SKETCH: see harvest/waves/W36/lean/MatOps.lean, W35's MatPow.lean and W34's Puts.lean.
-/
import JVM
import Architect.MatOps

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Mat Architect.Grid Architect.MatPow Architect.Puts Architect.MatOps

def PAIRWISE : String := "org.apache.commons.math3.linear.Pairwise"
def PRMI : String := "org.apache.commons.math3.linear.RealMatrix"

/-- A rectangular double[][] holding x (possibly empty). -/
def PRect (P : Program) (h : Heap) (v : Value) (x : Rows) : Prop :=
  (∀ row ∈ x, row.length = ncols x) ∧ DDArr P h v x

def PCells (w : Rows) : List (Nat × Nat × JDouble) :=
  (List.range (nrows w)).flatMap (fun r => (List.range (ncols w)).map (fun c => (r, c, at w r c)))

/-- o: m.setEntry for each cell in turn, ending at the first that throws, else returning m. -/
def PSetsAll (P : Program) : Heap → Value → List (Nat × Nat × JDouble) → Outcome → Prop
  | h, m, [], o => o = .ret m h
  | h, m, (r, c, d) :: rest, o => ∃ o1, RunsEntry P ⟨PRMI, "setEntry", "(IID)V"⟩ [m, .int r, .int c, .double d] h o1 ∧
      (o1.threw → o = o1) ∧ (∀ h1, o1 = .ret .void h1 → PSetsAll P h1 m rest o)

def PFresh (P : Program) (h : Heap) (w : Rows) (o : Outcome) : Prop :=
  ∃ r h', o = .ret r h' ∧ Fresh h r ∧ DDArrFresh P h h' r w ∧ AllKept P h o

def PairwiseAt : Program → Prop := fun P =>
  (∀ h m, m ≠ .null → ∃ o, RunsEntry P ⟨PAIRWISE, "read", "(" ++ RMd ++ ")[[D"⟩ [m] h o ∧
    ∀ y, Mv P h m y → PFresh P h y o ∧ MKept P h [m] o) ∧
  (∀ h v, v ≠ .null → ∃ o, RunsEntry P ⟨PAIRWISE, "readVector", "(Lorg/apache/commons/math3/linear/RealVector;)[D"⟩ [v] h o ∧
    ∀ a, Vv P h v a → (∃ r h', o = .ret r h' ∧ Fresh h r ∧ DArr P h' r a) ∧ AllKept P h o ∧ VKept P h [v] o) ∧
  (∀ h u x v y, PRect P h u x → PRect P h v y → sameShape x y →
    (∃ o, RunsEntry P ⟨PAIRWISE, "plus", "([[D[[D)[[D"⟩ [u, v] h o ∧ PFresh P h (zipR (· + ·) x y) o) ∧
    (∃ o, RunsEntry P ⟨PAIRWISE, "minus", "([[D[[D)[[D"⟩ [u, v] h o ∧ PFresh P h (zipR (· - ·) x y) o) ∧
    (∃ o, RunsEntry P ⟨PAIRWISE, "same", "([[D[[D)Z"⟩ [u, v] h o ∧ AllKept P h o ∧
      ∃ b, RetZ b o ∧ (b = true ↔ ∀ r c, r < nrows x → c < ncols x → deq (at x r c) (at y r c)))) ∧
  (∀ h u x v y, PRect P h u x → PRect P h v y → 0 < nrows y → ncols x = nrows y →
    ∃ o, RunsEntry P ⟨PAIRWISE, "times", "([[D[[D)[[D"⟩ [u, v] h o ∧ PFresh P h (mulR x y) o) ∧
  (∀ h u x (n k : Int), PRect P h u x → n = nrows x → k = ncols x →
    ∃ o, RunsEntry P ⟨PAIRWISE, "hash", "(II[[D)I"⟩ [.int n, .int k, u] h o ∧ AllKept P h o ∧
      RetI32 (asInt (hashR x)) o) ∧
  (∀ h m y v w, Mv P h m y → PRect P h v w → nrows y = nrows w → ncols y = ncols w → ∃ o,
    RunsEntry P ⟨PAIRWISE, "fill", "(" ++ RMd ++ "[[D)" ++ RMd⟩ [m, v] h o ∧ PSetsAll P h m (PCells w) o ∧
    (ClassIs P h m AM → SharesNoRow h m [v] → (∃ h', o = .ret m h') ∧ Mv P o.heap m w ∧ KeptButRows P h m o)) ∧
  (∀ h m (i : Int) v a, m ≠ .null → 0 ≤ i → DArr P h v a → ∃ o,
    RunsEntry P ⟨PAIRWISE, "putRow", "(" ++ RMd ++ "I[D)V"⟩ [m, .int i, v] h o ∧
    PSetsAll P h m ((List.range a.length).map (fun c => (i.toNat, c, a.getD c 0))) o ∧
    ∀ y, Mv P h m y → ClassIs P h m AM → i < nrows y → a.length = ncols y → DistinctRows h m → SharesNoRow h m [v] →
      (∃ h', o = .ret .void h') ∧ Mv P o.heap m (withRow y i.toNat a) ∧ KeptButRows P h m o) ∧
  (∀ h m (i : Int) v a, m ≠ .null → 0 ≤ i → DArr P h v a → ∃ o,
    RunsEntry P ⟨PAIRWISE, "putColumn", "(" ++ RMd ++ "I[D)V"⟩ [m, .int i, v] h o ∧
    PSetsAll P h m ((List.range a.length).map (fun r => (r, i.toNat, a.getD r 0))) o ∧
    ∀ y, Mv P h m y → ClassIs P h m AM → i < ncols y → a.length = nrows y → DistinctRows h m → SharesNoRow h m [v] →
      (∃ h', o = .ret .void h') ∧ Mv P o.heap m (withCol y i.toNat a) ∧ KeptButRows P h m o)

/-- For every environment. -/
def PairwiseC : (Env → Program) → Prop := fun Q => ∀ env, PairwiseAt (Q env)

end Architect.Contracts
