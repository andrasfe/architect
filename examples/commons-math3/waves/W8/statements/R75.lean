/-
Root statement R75 (wave W8). unique(data) returns a fresh array of the distinct values of data (distinct as Double.equals: -0.0 and 0.0 are two values, every NaN one) in descending order with NaN first, as Double.compare orders them; NullPointerException for null (E724). Left open: data holding both 0.0 and -0.0 (the Javadoc does not say whether they are one value; the code keeps both).
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def R75 : (Env → Program) → Prop :=
  StaticA "unique" "([D)[D" (fun P h args o => ∀ v xs, args = [v] → ArrOpt P h v xs →
    match xs with
    | none => o.throwsExactly NPE
    | some xs => ¬ (xs.any (fun x => x.bits = 0) ∧ xs.any (fun x => x.bits = 0x8000000000000000)) → ∃ r h', o = .ret r h' ∧ r ≠ v ∧ Fresh h r ∧ ∃ ws, DArr P h' r ws ∧
        (∀ x ∈ xs, ∃ w ∈ ws, sameD w x) ∧ (∀ w ∈ ws, ∃ x ∈ xs, sameD w x) ∧ ws.Chain' (fun a b => dcmpLt b a))

end Architect.Roots
