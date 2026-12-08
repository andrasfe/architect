/-
Root statement R451 (wave W90). UniformIntegerDistribution on a receiver of exactly that
class with support bounds l and u, n = u - l + 1 values counted exactly: probability 0
outside [l, u] and 1 / n inside; cumulativeProbability 0 below l, 1 above u, else
(x - l + 1) / n; getNumericalMean (l + u) / 2; getNumericalVariance (n² - 1) / 12, with the
counts n, x - l and l + u taken exactly before the double arithmetic, or, where the original's int arithmetic wraps, the
original's value; isSupportConnected true (E6513-E6521).
SKETCH: see Unif.lean.
-/
import JVM
import Architect.Unif

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Unif

def R451 : (Env → Program) → Prop := fun Q =>
  OnUI "probability" "(I)D" (fun l u rest o => ∀ x, rest = [.int x] → RetD2 (probI l u x) (origProbI l u x) o) Q ∧
  OnUI "cumulativeProbability" "(I)D" (fun l u rest o => ∀ x, rest = [.int x] → RetD2 (cdfI l u x) (origCdfI l u x) o) Q ∧
  OnUI "getNumericalMean" "()D" (fun l u rest o => RetD2 (meanI l u) (origMeanI l u) o) Q ∧
  OnUI "getNumericalVariance" "()D" (fun l u rest o =>
    RetD2 (varI (JDouble.ofInt (nU l u))) (varI (JDouble.ofInt (wrapI (nU l u)))) o) Q ∧
  OnUI "isSupportConnected" "()Z" (fun l u rest o => RetZ true o) Q

end Architect.Roots
