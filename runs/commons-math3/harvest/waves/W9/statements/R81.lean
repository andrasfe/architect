/-
Root statement R81 (wave W9). Precision.representableDelta(x, delta) returns x + delta - x, evaluated left to right (E810); MathUtils.reduce(a, period, offset) returns a - |period| * floor((a - offset) / |period|) - offset (E812). The formula of representableDelta is the code's (E810 states only its purpose); E812's claim that the result lies in [0, |period|) is deliberately not stated, since its own formula breaks it in doubles (reduce(-1e-20, 1, 0) is 1.0).
SKETCH: see Cmp.lean.
-/
import JVM
import Architect.Cmp

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Cmp

def R81 : (Env → Program) → Prop := fun Q =>
  StaticC PR "representableDelta" "(DD)D" (fun args o => ∀ x d, args = [.double x, .double d] → RetD (x + d - x) o) Q ∧
  StaticC MU "reduce" "(DDD)D" (fun args o => ∀ a p c, args = [.double a, .double p, .double c] →
    RetD (a - absD p * JDouble.floor ((a - c) / absD p) - c) o) Q

end Architect.Roots
