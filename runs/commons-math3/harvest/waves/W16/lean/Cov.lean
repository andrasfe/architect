/-
Shared definitions of the root statement R108 (wave W16) for `Covariance.covariance` on two
double arrays (stat.correlation), bit for bit in IEEE double: the two-pass means of the
arrays (Stats.lean: `meanL`), then the running mean of the products of the deviations,
r ← r + (dx·dy - r) / (i + 1) from 0, then, bias-corrected, r · (n / (n - 1)). Where that
running mean leaves the finite doubles although every product is finite, the class
Javadoc's formula Σ (x - E(X))(y - E(Y)) / (n - 1) would stay finite, so there either value
is allowed. Results compare as Double.equals (`RetD`), so a NaN's bits are open.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Mom
import Architect.Sums

namespace Architect.Cov
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums

def COV : String := "org.apache.commons.math3.stat.correlation.Covariance"

/-- The running mean of the products of the deviations from mx and my, over the pairs in
    order: the pair at index i (from 0) divides by i + 1. The state is (r, i). -/
def runL (ps : List (JDouble × JDouble)) (mx my : JDouble) : JDouble :=
  (ps.foldl (fun (s : JDouble × Nat) p => (s.1 + ((p.1 - mx) * (p.2 - my) - s.1) / JDouble.ofNat (s.2 + 1), s.2 + 1)) (0, 0)).1

/-- covariance(x, y, corrected) on arrays of one length n ≥ 2. -/
def covL (xs ys : List JDouble) (corrected : Bool) : JDouble :=
  let r := runL (xs.zip ys) (meanL xs) (meanL ys)
  if corrected then r * (len xs / (len xs - 1)) else r

/-- The products of the deviations, each finite. -/
def productsFinite (xs ys : List JDouble) : Bool :=
  (xs.zip ys).all (fun p => ((p.1 - meanL xs) * (p.2 - meanL ys)).isFinite)

/-- The class Javadoc's formula evaluated literally: Σ (x - E(X))(y - E(Y)) from 0, left to
    right, over n - 1 (corrected) or n. -/
def covSumL (xs ys : List JDouble) (corrected : Bool) : JDouble :=
  let s := (xs.zip ys).foldl (fun s p => s + (p.1 - meanL xs) * (p.2 - meanL ys)) 0
  s / (if corrected then len xs - 1 else len xs)

end Architect.Cov
