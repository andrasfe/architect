/-
Root statement R36 (wave W4). reciprocal: NaN for a NaN part, INF for zero, ZERO for an infinite value (ComplexTest, E312), else Smith's formula for 1 / z as Complex computes it.
SKETCH: see Cx.lean.
-/
import JVM
import Architect.Cx

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx

def recC (z : C) : C :=
  if z.nan then NaNC else if deq z.re 0 ∧ deq z.im 0 then INFC else if z.inf then ZEROC
  else if JDouble.abs z.re < JDouble.abs z.im then
    let q := z.re / z.im; let s := 1 / (z.re * q + z.im); ⟨s * q, -s⟩
  else
    let q := z.im / z.re; let s := 1 / (z.im * q + z.re); ⟨s, -s * q⟩

def R36 : (Env → Program) → Prop :=
  OnC "reciprocal" ("()" ++ CXd) (fun P h args z _ o => RetC P h args (recC z) o)

end Architect.Roots
