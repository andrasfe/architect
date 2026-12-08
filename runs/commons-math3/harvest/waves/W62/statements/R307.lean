/-
Root statement R307 (wave W62). Beta.regularizedBeta(x, a, b[, epsilon][, maxIterations])
behaves as the original computes it (BetaFn.lean: regBetaF; the shorter forms with epsilon
1E-14 and Integer.MAX_VALUE iterations): NaN for a NaN argument, x outside [0, 1], a ≤ 0 or
b ≤ 0; 1 - I(1 - x, b, a) where x > (a + 1) / (2 + b + a) and 1 - x ≤ (b + 1) / (2 + b + a);
otherwise exp(a log x + b log1p(-x) - log a - logBeta(a, b)) / F, with F ContinuedFraction's
modified Lentz loop on Beta's terms, bit for bit (as Double.equals); exactly
MaxCountExceededException where the loop reaches maxIterations, as the Javadoc says
(E5030-E5033). Left open: where the fraction becomes infinite or NaN (a or b above about
1.3e154, where (a + m)(a + b + m)x overflows, or infinite), the original throws ConvergenceException, which the Javadoc does not
mention; there the result may be that exception or any double in [0, 1]. The symmetry step chains
at most twice (Settles holds for every input). The bits of a NaN result
and the exception messages are open.
SKETCH: see BetaFn.lean.
-/
import JVM
import Architect.BetaFn

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Special Architect.BetaFn

def R307 : (Env → Program) → Prop := fun Q =>
  OnB "regularizedBeta" "(DDD)D" (fun args o => ∀ x a b, args = [.double x, .double a, .double b] →
    Settles x a b DEFAULT_EPS MAXINT → ResOrUnit (regBetaF x a b DEFAULT_EPS MAXINT) o) Q ∧
  OnB "regularizedBeta" "(DDDD)D" (fun args o => ∀ x a b e, args = [.double x, .double a, .double b, .double e] →
    Settles x a b e MAXINT → ResOrUnit (regBetaF x a b e MAXINT) o) Q ∧
  OnB "regularizedBeta" "(DDDI)D" (fun args o => ∀ x a b m, args = [.double x, .double a, .double b, .int m] →
    Settles x a b DEFAULT_EPS m → ResOrUnit (regBetaF x a b DEFAULT_EPS m) o) Q ∧
  OnB "regularizedBeta" "(DDDDI)D" (fun args o => ∀ x a b e m, args = [.double x, .double a, .double b, .double e, .int m] →
    Settles x a b e m → ResOrUnit (regBetaF x a b e m) o) Q

end Architect.Roots
