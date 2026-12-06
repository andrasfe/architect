/-
Root statement R133 (wave W28). MathArrays.safeNorm(v): the 2-norm of v as the Javadoc's
reference, MINPACK's enorm, computes it, step for step as the original translates it
(E2701): three sums (large, intermediate and small magnitudes, against rdwarf = 3.834e-20
and rgiant / n with rgiant = 1.304e19), each large or small one scaled by its running
maximum, combined with Math.sqrt; FastMath.abs clears the sign bit. 0 for an empty array.
MathArrays.cosAngle(v1, v2): the cosine of the angle between the vectors (E2702) as the
original computes it, linearCombination(v1, v2) / (safeNorm(v1) * safeNorm(v2)):
DimensionMismatchException (exactly) for two lengths; for one length n >= 1, R114's
accurate sum of the products (Lin.lean: lcArrays, or where every factor is finite and it
is not, the exact sum rounded to a double, as LinOK allows) over the product of the norms.
The arrays are left as they were. Left open: a null array, two empty arrays for cosAngle
(the original throws ArrayIndexOutOfBoundsException from linearCombination), the bits of a
NaN result.
SKETCH: see harvest/waves/W8/lean/Arr.lean and harvest/waves/W19/lean/Lin.lean.
-/
import JVM
import Architect.Lin

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin

/-- The state (s1, s2, s3, x1max, x3max) of enorm's loop. -/
structure SnState where
  s1 : JDouble
  s2 : JDouble
  s3 : JDouble
  x1 : JDouble
  x3 : JDouble

def snAbs (x : JDouble) : JDouble := JDouble.ofBits (x.bits &&& 0x7FFFFFFFFFFFFFFF)

def snStep (agiant : JDouble) (st : SnState) (x : JDouble) : SnState :=
  let rdwarf : JDouble := JDouble.ofBits 0x3BE6A1C6E8D98029  -- 3.834e-20
  let a := snAbs x
  if dlt a rdwarf || dgt a agiant then
    if dgt a rdwarf then
      if dgt a st.x1 then let r := st.x1 / a; { st with s1 := 1 + st.s1 * r * r, x1 := a }
      else let r := a / st.x1; { st with s1 := st.s1 + r * r }
    else
      if dgt a st.x3 then let r := st.x3 / a; { st with s3 := 1 + st.s3 * r * r, x3 := a }
      else if !(deq a 0) then let r := a / st.x3; { st with s3 := st.s3 + r * r } else st
  else { st with s2 := st.s2 + a * a }

def snNorm (xs : List JDouble) : JDouble :=
  -- rgiant = 1.304e19
  let agiant := JDouble.ofBits 0x43E69EEC5D27E300 / JDouble.ofNat xs.length
  let st := xs.foldl (snStep agiant) ⟨0, 0, 0, 0, 0⟩
  if !(deq st.s1 0) then st.x1 * JDouble.sqrt (st.s1 + (st.s2 / st.x1) / st.x1)
  else if deq st.s2 0 then st.x3 * JDouble.sqrt st.s3
  else if dlt st.x3 st.s2 || deq st.s2 st.x3 then JDouble.sqrt (st.s2 * (1 + (st.x3 / st.s2) * (st.x3 * st.s3)))
  else JDouble.sqrt (st.x3 * ((st.s2 / st.x3) + (st.x3 * st.s3)))

def caOK (xs ys : List JDouble) (o : Outcome) : Prop :=
  let ps := xs.zip ys
  let d := snNorm xs * snNorm ys
  let v := lcArrays ps
  if (ps.all (fun p => p.1.isFinite && p.2.isFinite)) && !v.isFinite then RetD (v / d) o ∨ RetD (exactL ps / d) o
  else RetD (v / d) o

def R133 : (Env → Program) → Prop := fun Q =>
  StaticA "safeNorm" "([D)D" (fun P h args o => ∀ u xs, args = [u] → DArr P h u xs → RetD (snNorm xs) o) Q ∧
  StaticA "cosAngle" "([D[D)D" (fun P h args o => ∀ u v xs ys, args = [u, v] → DArr P h u xs → DArr P h v ys →
    SameLen xs ys (fun o => xs ≠ [] → caOK xs ys o) o) Q

end Architect.Roots
