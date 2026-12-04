/-
Root statement R125 (wave W22). Precision.round(x, scale, roundingMethod) and round(x, scale) (= roundingMethod BigDecimal.ROUND_HALF_UP): for an infinite x, x; for NaN, NaN (whatever the other arguments); for a finite x, IllegalArgumentException (exactly) when roundingMethod is not one of BigDecimal's eight modes, otherwise x rounded to scale decimal places with that mode, a zero carrying the sign of x (MATH-1089), and ArithmeticException (exactly) for ROUND_UNNECESSARY when rounding is needed. "x" is read as its exact value or as the decimal Double.toString prints for it (the original's choice); both are allowed, so the roots pin the result wherever they agree (E2101, E2102). Left open: |scale| > 400 (the original builds a decimal of that many digits).
SKETCH: see Dec.lean.
-/
import JVM
import Architect.Dec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Dec

def R125 : (Env → Program) → Prop := fun Q =>
  Root ⟨PRECISION, "round", "(DII)D"⟩ (fun P args h o => ∀ x s m, args = [.double x, .int s, .int m] →
    |s| ≤ 400 → RoundSpec x s m o) Q ∧
  Root ⟨PRECISION, "round", "(DI)D"⟩ (fun P args h o => ∀ x s, args = [.double x, .int s] →
    |s| ≤ 400 → RoundSpec x s 4 o) Q

end Architect.Roots
