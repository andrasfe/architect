/-
Root statement R37 (wave W4). abs: NaN for a NaN part, +Infinity for an infinite value, else |larger| · sqrt(1 + q²) with q the ratio of the smaller part to the larger (E313).
SKETCH: see Cx.lean.
-/
import JVM
import Architect.Cx

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx

def absC (z : C) : JDouble :=
  if z.nan then JDouble.nan else if z.inf then JDouble.posInf
  else if JDouble.abs z.re < JDouble.abs z.im then
    (if deq z.im 0 then JDouble.abs z.re else let q := z.re / z.im; JDouble.abs z.im * JDouble.sqrt (1 + q * q))
  else (if deq z.re 0 then JDouble.abs z.im else let q := z.im / z.re; JDouble.abs z.re * JDouble.sqrt (1 + q * q))

def R37 : (Env → Program) → Prop :=
  OnC "abs" "()D" (fun P h args z _ o => ∃ h', o = .ret (.double (absC z)) h')

end Architect.Roots
