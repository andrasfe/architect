/-
Root statement R27 (wave W3). negate, abs and reduce: the exact value; reciprocal: 1/q, and ZeroException (the constructor's, E200) for 0 (E211–E214).
SKETCH: see BigFrac.lean.
-/
import JVM
import Architect.BigFrac

namespace Architect.Roots
open JVM Architect.Fraction Architect.BigFrac

def R27 : (Env → Program) → Prop := fun Q =>
  Unary "negate" (fun q => some (-q)) MAE Q ∧ Unary "abs" (fun q => some |q|) MAE Q ∧
  Unary "reduce" (fun q => some q) MAE Q ∧ Unary "reciprocal" (fun q => if q = 0 then none else some q⁻¹) ZE Q

end Architect.Roots
