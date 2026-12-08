/-
Shared definitions of the root statement R148 (wave W35) for `power(p)`, which
`AbstractRealMatrix` gives `Array2DRowRealMatrix`. As in W32's Grid.lean, the entry is that
of `AbstractRealMatrix` on a receiver of class exactly `Array2DRowRealMatrix` (`OnA`), read
through W7's `Mv`.

The result is pinned bit for bit in the original's order of operations: for p >= 2, with
q = p - 1, the squares A, A^2, A^4, ... up to the highest set bit of q (each the product of
the previous one with itself), then A times the squares for the set bits of q, from the
highest bit down. Each product is the plain one of Commons Math (entry (r, c) is the sum,
from 0.0 and in index order, of x[r][i] * y[i][c]). The Javadoc ("multiplying this with
itself p times") names no order, and floating-point products are not associative, so the
order is part of the value.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Grid

namespace Architect.MatPow
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat Architect.Grid

def NPX : String := EX "NotPositiveException"

/-- The product x y of Commons Math: entry (r, c) is `dotL` of row r of x and column c of y. -/
def mulR (x y : Rows) : Rows := x.map (fun row => (List.range (ncols y)).map (fun c => dotL row (col y c)))

/-- The n x n identity, 1.0 on the diagonal and 0.0 elsewhere. -/
def ident (n : Nat) : Rows := (List.range n).map (fun i => (List.range n).map (fun j => if i = j then 1 else 0))

/-- results[i] = x^(2^i), by squaring i times. -/
def sq (x : Rows) (i : Nat) : Rows := (fun y => mulR y y)^[i] x

/-- The set bits of q, from the highest down. -/
def bitsDown (q : Nat) : List Nat := ((List.range (Nat.log2 q + 1)).reverse).filter (fun i => q.testBit i)

/-- power(p) in the original's order. -/
def powO (x : Rows) (p : Nat) : Rows :=
  if p = 0 then ident (nrows x) else if p = 1 then x else
  (bitsDown (p - 1)).foldl (fun r i => mulR r (sq x i)) x

end Architect.MatPow
