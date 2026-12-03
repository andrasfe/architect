/-
Root statement R76 (wave W8). normalizeArray(values, normalizedSum), for values with no infinite entry: MathIllegalArgumentException if normalizedSum is infinite or NaN (and the sum is not zero); otherwise MathArithmeticException if the left-to-right sum from 0 of the non-NaN entries is zero, else a fresh array with NaN kept and every other x as x * normalizedSum / sum (E725). Left open: a null array, an infinite entry (the Javadoc names MathArithmeticException, the code throws MathIllegalArgumentException), and an infinite or NaN target with an array that sums to zero (the Javadoc names both exceptions without an order).
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def R76 : (Env → Program) → Prop :=
  StaticA "normalizeArray" "([DD)[D" (fun P h args o => ∀ v xs t, args = [v, .double t] → DArr P h v xs →
    (∀ x ∈ xs, ¬ x.isInf) →
    let s := (xs.filter (fun x => !x.isNaN)).foldl (· + ·) 0
    (t.isInf ∨ t.isNaN → ¬ deq s 0 → o.throwsExactly MIAE) ∧
    (¬ t.isInf → ¬ t.isNaN →
      (deq s 0 → o.throwsExactly MAE) ∧
      (¬ deq s 0 → RetDA P h args (xs.map (fun x => if x.isNaN then JDouble.nan else x * t / s)) o)))

end Architect.Roots
