/-
Shared definitions of the root statement R114 (wave W19) for `MathArrays.linearCombination`
on two double[] and on 2, 3 or 4 pairs of doubles, bit for bit in IEEE double, as the
original computes it (Ogita, Rump and Oishi's accurate dot product): each factor split into
a high part (its bits with the low 27 cleared) and the rest; each product a·b kept as its
rounded value and its error; the rounded products summed left to right, keeping each
addition's error; the result the rounded sum plus the sum of all errors. Where that result
is NaN (infinite or NaN factors), the plain left-to-right sum of the products instead.
Results compare as Double.equals (`RetD`), so a NaN's bits are open.

Where every factor is finite but that result is not (a product or a partial sum overflowed),
the Javadoc's value, the exact sum of the products rounded to a double (`exactL`), may
differ from it (e.g. 1e300·1e10 - 1e300·1e10 + 1·1 gives NaN, exactly 1); there either is
allowed (`LinOK`).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr

namespace Architect.Lin
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

/-- x with the low 27 bits of its representation cleared (Java: bits & (-1L << 27)). -/
def hi (x : JDouble) : JDouble := JDouble.ofBits (x.bits &&& 0xFFFFFFFFF8000000)

/-- The rounded product a·b and its error, in the original's order of operations. -/
def twoProd (a b : JDouble) : JDouble × JDouble :=
  let ah := hi a
  let al := a - ah
  let bh := hi b
  let bl := b - bh
  let ph := a * b
  (ph, al * bl - (((ph - ah * bh) - al * bh) - ah * bl))

/-- The rounded products summed left to right from the first: the rounded sum and the error
    of each addition, s' = s + h, e = (h - (s' - (s' - h))) + (s - (s' - h)). -/
def chain (hs : List JDouble) : JDouble × List JDouble :=
  match hs with
  | [] => (0, [])
  | h0 :: rest => rest.foldl (fun (st : JDouble × List JDouble) h =>
      let s' := st.1 + h
      let p := s' - h
      (s', st.2 ++ [(h - (s' - p)) + (st.1 - p)])) (h0, [])

/-- Left-to-right sum from the first element (0 for none). -/
def sum1 (xs : List JDouble) : JDouble :=
  match xs with
  | [] => 0
  | x :: rest => rest.foldl (· + ·) x

/-- The forms on 2, 3 or 4 pairs: the rounded sum plus (all product errors, then all
    addition errors, left to right from the first); NaN falls back to the plain sum of the
    products from the first. -/
def lcPairs (ps : List (JDouble × JDouble)) : JDouble :=
  let tp := ps.map (fun p => twoProd p.1 p.2)
  let c := chain (tp.map (·.1))
  let r := c.1 + sum1 (tp.map (·.2) ++ c.2)
  if r.isNaN then sum1 (ps.map (fun p => p.1 * p.2)) else r

/-- The form on two arrays of one length n ≥ 1: for n = 1 the product; otherwise the rounded
    sum plus (the product errors summed from 0, plus the addition errors summed from the
    first); NaN falls back to the plain sum of the products from 0. -/
def lcArrays (ps : List (JDouble × JDouble)) : JDouble :=
  match ps with
  | [p] => p.1 * p.2
  | _ =>
    let tp := ps.map (fun p => twoProd p.1 p.2)
    let c := chain (tp.map (·.1))
    let r := c.1 + ((tp.map (·.2)).foldl (· + ·) 0 + sum1 c.2)
    if r.isNaN then (ps.map (fun p => p.1 * p.2)).foldl (· + ·) 0 else r

/-- The exact sum of the products, rounded to the nearest double (±infinity beyond the
    finite doubles), for finite factors. -/
def exactL (ps : List (JDouble × JDouble)) : JDouble :=
  JDouble.ofRat ((ps.map (fun p => p.1.toRat * p.2.toRat)).foldl (· + ·) 0)

/-- The outcome is the original's value v of the products ps, or, where every factor is
    finite and v is not, the Javadoc's exact sum. -/
def LinOK (ps : List (JDouble × JDouble)) (v : JDouble) (o : Outcome) : Prop :=
  if (ps.all (fun p => p.1.isFinite && p.2.isFinite)) && !v.isFinite then RetD v o ∨ RetD (exactL ps) o
  else RetD v o

end Architect.Lin
