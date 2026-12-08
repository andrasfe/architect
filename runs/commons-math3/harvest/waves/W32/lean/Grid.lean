/-
Shared definitions of the root statements R140–R142 (wave W32) for the generic matrix
operations that `AbstractRealMatrix` gives `Array2DRowRealMatrix`: adding or multiplying every
entry by a scalar, the transpose, the two norms, the trace, isSquare, and a row or a column
as an array. Matrices are read as in W7's Mat.lean (`Mv`, rows of `JDouble`); sums are
left to right from 0 in Java's double arithmetic. The entries are those of
`AbstractRealMatrix`, called on a receiver whose class is exactly `Array2DRowRealMatrix`
(`ClassIs`, as in W25's Sd.lean): the statements say nothing about other subclasses.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Mat

namespace Architect.Grid
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat

def ARM : String := "org.apache.commons.math3.linear.AbstractRealMatrix"
def NSQX : String := "org.apache.commons.math3.linear.NonSquareMatrixException"

def ClassIs (P : Program) (h : Heap) (v : Value) (cls : String) : Prop :=
  ∃ c, Observes P h v ⟨"java.lang.Object", "getClass", "()Ljava/lang/Class;"⟩ c ∧
    ∃ s, Observes P h c ⟨"java.lang.Class", "getName", "()Ljava/lang/String;"⟩ s ∧ StrOf P h s cls

/-- An entry of AbstractRealMatrix on a receiver of class Array2DRowRealMatrix holding x. -/
def OnA (m d : String) (spec : Program → Heap → List Value → Rows → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨ARM, m, d⟩ (fun P args h o => ∀ r x rest, args = r :: rest → ClassIs P h r AM → Mv P h r x →
    spec P h args x rest o)

def absD' (x : JDouble) : JDouble := JDouble.ofBits (x.bits &&& 0x7FFFFFFFFFFFFFFF)

/-- FastMath.max: NaN if either is NaN, +0.0 over -0.0. -/
def fmax (a b : JDouble) : JDouble :=
  if dlt b a then a else if dlt a b then b else if a.isNaN || b.isNaN then JDouble.nan
  else if a.bits = 0x8000000000000000 then b else a

/-- The sum of |x| down each column (rows in order, from 0) and the largest of those sums,
    starting from 0 (the code). -/
def colNorm (x : Rows) : JDouble :=
  (List.range (ncols x)).foldl (fun m c => fmax m ((col x c).foldl (fun s e => s + absD' e) 0)) 0
/-- The same along each row (columns in order), the "maximum absolute row sum" the Javadoc
    names. -/
def rowNorm (x : Rows) : JDouble :=
  x.foldl (fun m row => fmax m (row.foldl (fun s e => s + absD' e) 0)) 0

/-- The sum of squares in row order, from 0, and its square root (the code). -/
def sumSq (x : Rows) : JDouble := x.foldl (fun s row => row.foldl (fun t e => t + e * e) s) 0
def frob (x : Rows) : JDouble := JDouble.sqrt (sumSq x)
/-- A square overflows or underflows: entries all finite, and the sum is infinite or a
    nonzero entry squares to zero. There the Javadoc's Frobenius norm and the code's formula
    part (left open: any double >= 0 that is not NaN). -/
def FrobOpen (x : Rows) : Prop :=
  (∀ row ∈ x, ∀ e ∈ row, e.isFinite) ∧ (¬ (sumSq x).isFinite ∨ ∃ row ∈ x, ∃ e ∈ row, ¬ deq e 0 ∧ deq (e * e) 0)

def trace (x : Rows) : JDouble := (List.range (nrows x)).foldl (fun s i => s + at x i i) 0
def transposeR (x : Rows) : Rows := (List.range (ncols x)).map (col x)

end Architect.Grid
