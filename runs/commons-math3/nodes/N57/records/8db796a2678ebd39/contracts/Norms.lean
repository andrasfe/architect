/-
N58's contract (DESIGN.md §3.8), under N57 (MathArrays.safeNorm and cosAngle, wave W28): for
a double[] x holding xs, `Norms.safe(x)` returns R133's `snNorm xs` (MINPACK's enorm as the
original translates it), as Double.equals (any NaN for a NaN value). The array is left as it
was. Nothing else.
SKETCH: see harvest/waves/W28/statements/R133.lean; the definitions are repeated here.
-/
import JVM
import Architect.Arr

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def NORMS : String := "org.apache.commons.math3.util.Norms"

structure NState where
  s1 : JDouble
  s2 : JDouble
  s3 : JDouble
  x1 : JDouble
  x3 : JDouble

def nAbs (x : JDouble) : JDouble := JDouble.ofBits (x.bits &&& 0x7FFFFFFFFFFFFFFF)

def nStep (agiant : JDouble) (st : NState) (x : JDouble) : NState :=
  let rdwarf : JDouble := JDouble.ofBits 0x3BE6A1C6E8D98029  -- 3.834e-20
  let a := nAbs x
  if dlt a rdwarf || dgt a agiant then
    if dgt a rdwarf then
      if dgt a st.x1 then let r := st.x1 / a; { st with s1 := 1 + st.s1 * r * r, x1 := a }
      else let r := a / st.x1; { st with s1 := st.s1 + r * r }
    else
      if dgt a st.x3 then let r := st.x3 / a; { st with s3 := 1 + st.s3 * r * r, x3 := a }
      else if !(deq a 0) then let r := a / st.x3; { st with s3 := st.s3 + r * r } else st
  else { st with s2 := st.s2 + a * a }

def nNorm (xs : List JDouble) : JDouble :=
  -- rgiant = 1.304e19
  let agiant := JDouble.ofBits 0x43E69EEC5D27E300 / JDouble.ofNat xs.length
  let st := xs.foldl (nStep agiant) ⟨0, 0, 0, 0, 0⟩
  if !(deq st.s1 0) then st.x1 * JDouble.sqrt (st.s1 + (st.s2 / st.x1) / st.x1)
  else if deq st.s2 0 then st.x3 * JDouble.sqrt st.s3
  else if dlt st.x3 st.s2 || deq st.s2 st.x3 then JDouble.sqrt (st.s2 * (1 + (st.x3 / st.s2) * (st.x3 * st.s3)))
  else JDouble.sqrt (st.x3 * ((st.s2 / st.x3) + (st.x3 * st.s3)))

def NormsAt : Program → Prop := fun P =>
  ∀ h v xs, DArr P h v xs →
    ∃ o, RunsEntry P ⟨NORMS, "safe", "([D)D"⟩ [v] h o ∧ Kept P h [v] o ∧ RetD (nNorm xs) o

/-- For every environment. -/
def NormsC : (Env → Program) → Prop := fun Q => ∀ env, NormsAt (Q env)

end Architect.Contracts
