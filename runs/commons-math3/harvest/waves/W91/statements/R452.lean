/-
Root statement R452 (wave W91). For each of the seven continuous laws Normal, Exponential,
Laplace, Logistic, Gumbel, Cauchy and Levy, on a receiver of exactly that class with location
(or mean) m and scale s as its observers report them: getNumericalMean and
getNumericalVariance (MeanOK, VarOK: m and s², m and m², m and 2s², m and the Logistic
variance as the original computes it or as the law has it, the Gumbel mean likewise and
π²/6 · s², NaN and NaN, +∞ and +∞ for Levy, or NaN where its scale is not positive and finite);
getSupportLowerBound -∞, 0 for Exponential, m for Levy (or NaN where it has no law);
getSupportUpperBound +∞; isSupportLowerBoundInclusive false, true for Exponential where its
density 1 / m at 0 is finite (else either); isSupportUpperBoundInclusive false;
isSupportConnected true (E6601-E6624).
SKETCH: see Laws.lean.
-/
import JVM
import Architect.Laws

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Laws

def R452 : (Env → Program) → Prop := fun Q =>
  ∀ k : Law,
    OnLaw k "getNumericalMean" "()D" (fun m s o => MeanOK k m s o) Q ∧
    OnLaw k "getNumericalVariance" "()D" (fun m s o => VarOK k m s o) Q ∧
    OnLaw k "getSupportLowerBound" "()D" (fun m s o => LowerOK k m s o) Q ∧
    OnLaw k "getSupportUpperBound" "()D" (fun m s o => RetD INF o) Q ∧
    OnLaw k "isSupportLowerBoundInclusive" "()Z" (fun m s o => LowerInclOK k m o) Q ∧
    OnLaw k "isSupportUpperBoundInclusive" "()Z" (fun m s o => RetZ false o) Q ∧
    OnLaw k "isSupportConnected" "()Z" (fun m s o => RetZ true o) Q

end Architect.Roots
