/-
Root statement R450 (wave W90). UniformRealDistribution on a receiver of exactly that class
with support bounds l and u: density, cumulativeProbability, inverseCumulativeProbability,
getNumericalMean, getNumericalVariance, isSupportLowerBoundInclusive,
isSupportUpperBoundInclusive and isSupportConnected (E6501-E6512, E6522). On a proper receiver (l, u
and u - l finite): density 0 outside [l, u] and 1 / (u - l) inside, where at x = u 0 is
allowed too (the constructor's Javadoc calls u exclusive) and at NaN x NaN or 1 / (u - l);
cdf 0 at or below l, 1 at or above u, else (x - l) / (u - l); quantile p · (u - l) + l, or l
at p = 0 and u at p = 1 (the Javadoc's infimum); mean 0.5 · (l + u), or 0.5 · l + 0.5 · u
where l + u overflows; variance (u - l)² / 12, or that value computed exactly and rounded
once where (u - l)² is not a normal finite double; both support bounds inclusive where
1 / (u - l) is finite (RealDistribution: true iff the density at the bound is finite). On every receiver: quantile of p < 0 or p > 1 throws
OutOfRangeException; of NaN p, that or NaN; the support is connected.
Values on an improper receiver are open.
SKETCH: see Unif.lean.
-/
import JVM
import Architect.Unif

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Unif

def R450 : (Env → Program) → Prop := fun Q =>
  OnUR "density" "(D)D" (fun l u rest o => ∀ x, rest = [.double x] →
    if !Proper l u then AnyD o
    else if x.isNaN then RetD2 JDouble.nan (1 / (u - l)) o
    else if dEq x u then RetD2 0 (1 / (u - l)) o
    else RetD (densR l u x) o) Q ∧
  OnUR "cumulativeProbability" "(D)D" (fun l u rest o => ∀ x, rest = [.double x] →
    if Proper l u then RetD (cdfR l u x) o else AnyD o) Q ∧
  OnUR "inverseCumulativeProbability" "(D)D" (fun l u rest o => ∀ p, rest = [.double p] →
    if dlt p 0 || dlt 1 p then o.throwsExactly OOR
    else if p.isNaN then o.throwsExactly OOR ∨ RetD JDouble.nan o
    else if !Proper l u then AnyD o
    else if dEq p 0 then RetD2 (qR l u p) l o
    else if dEq p 1 then RetD2 (qR l u p) u o
    else RetD (qR l u p) o) Q ∧
  OnUR "getNumericalMean" "()D" (fun l u rest o =>
    if !Proper l u then AnyD o
    else if fin (l + u) then RetD (half * (l + u)) o
    else RetD2 (half * (l + u)) (half * l + half * u) o) Q ∧
  OnUR "getNumericalVariance" "()D" (fun l u rest o =>
    if !Proper l u then AnyD o
    else if !fin ((u - l) * (u - l)) || dlt ((u - l) * (u - l)) MINNORMAL then
      RetD2 ((u - l) * (u - l) / twelve) (varExact l u) o
    else RetD ((u - l) * (u - l) / twelve) o) Q ∧
  OnUR "isSupportLowerBoundInclusive" "()Z" (fun l u rest o =>
    if Proper l u && fin (1 / (u - l)) then RetZ true o else AnyZ o) Q ∧
  OnUR "isSupportUpperBoundInclusive" "()Z" (fun l u rest o =>
    if Proper l u && fin (1 / (u - l)) then RetZ true o else AnyZ o) Q ∧
  OnUR "isSupportConnected" "()Z" (fun l u rest o => RetZ true o) Q

end Architect.Roots
