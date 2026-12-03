/-
Root statement R34 (wave W4). divide(Complex): NaN when an operand has a NaN part or the divisor is zero; ZERO when the divisor is infinite and this is not; otherwise Smith's prescaled formula (E308). divide(double): NaN for NaN or a zero divisor; for an infinite divisor ZERO, or NaN when this is infinite; else (a / c, b / c) (E309).
SKETCH: see Cx.lean.
-/
import JVM
import Architect.Cx

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx

def divC (z w : C) : C :=
  if z.nan || w.nan then NaNC
  else if deq w.re 0 ∧ deq w.im 0 then NaNC
  else if w.inf && !z.inf then ZEROC
  else smith z.re z.im w.re w.im

def R34 : (Env → Program) → Prop := fun Q =>
  OnC "divide" ("(" ++ CXd ++ ")" ++ CXd) (fun P h args z rest o => ∀ v, rest = [v] →
    (v = .null → o.throwsExactly NAE) ∧ (∀ w, Cv P h v w → RetC P h args (divC z w) o)) Q ∧
  OnC "divide" ("(D)" ++ CXd) (fun P h args z rest o => ∀ c, rest = [.double c] →
    RetC P h args (if z.nan || c.isNaN || decide (deq c 0) then NaNC else if c.isInf then (if z.inf then NaNC else ZEROC)
                   else ⟨z.re / c, z.im / c⟩) o) Q

end Architect.Roots
