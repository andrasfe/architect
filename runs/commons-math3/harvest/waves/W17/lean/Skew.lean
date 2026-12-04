/-
Shared definitions of the root statement R109 (wave W17) for `Skewness.evaluate` on a whole
double array or a range (stat.descriptive.moment), bit for bit in IEEE double: NaN for fewer
than three values; otherwise the two-pass mean m (Stats.lean: `meanL`), the corrected
two-pass variance v around it (`varL`), the sum of the cubes of the deviations from 0, left
to right (each (x - m)·(x - m)·(x - m)), divided by v·sqrt(v) (Java's Math.sqrt, correctly
rounded), times n / ((n - 1)(n - 2)). Results compare as Double.equals (`RetD`), so a NaN's
bits are open.

The inherited Javadoc of evaluate(values) (E1603) describes another path: clear, increment
on each value (ThirdMoment's one-pass m1, m2, m3), then getResult. Skewness overrides only the
range form, which evaluate(values) calls, so the two disagree; `incSkewL` is that path, and
the whole-array form allows either value (as W14 does for Max and Min).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Mom
import Architect.Sums

namespace Architect.Skew
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums

def SKEW : String := "org.apache.commons.math3.stat.descriptive.moment.Skewness"

/-- The sum of the cubed deviations from m, from 0, left to right. -/
def cubesL (xs : List JDouble) (m : JDouble) : JDouble :=
  xs.foldl (fun s x => s + (x - m) * (x - m) * (x - m)) 0

/-- The skewness of xs as the original computes it: NaN for fewer than three values. -/
def skewL (xs : List JDouble) : JDouble :=
  if xs.length < 3 then JDouble.nan else
  let m := meanL xs
  let v := varL xs m true
  let n := len xs
  (n / ((n - 1) * (n - 2))) * (cubesL xs m / (v * JDouble.sqrt v))

/-- ThirdMoment's state after increment on each value from a cleared state: (n, m1, m2, m3),
    each step as the original orders it (prevM2 is m2 before the step). -/
def incStep (s : Nat × JDouble × JDouble × JDouble) (d : JDouble) : Nat × JDouble × JDouble × JDouble :=
  let (n, m1, m2, m3) := s
  let n' := n + 1
  let n0 := JDouble.ofNat n'
  let dev := d - m1
  let nDev := dev / n0
  let m2' := m2 + (n0 - 1) * dev * nDev
  let m3' := m3 - 3 * nDev * m2 + (n0 - 1) * (n0 - 2) * (nDev * nDev) * dev
  (n', m1 + nDev, m2', m3')

/-- The increment path's skewness (Skewness.getResult): NaN for fewer than three values; 0
    when m2 / (n - 1) is below 1e-19 (10E-20); otherwise (n·m3) / ((n - 1)(n - 2)·sqrt(v)·v). -/
def incSkewL (xs : List JDouble) : JDouble :=
  let (k, _, m2, m3) := xs.foldl incStep (0, 0, 0, 0)
  if k < 3 then JDouble.nan else
  let n0 := JDouble.ofNat k
  let v := m2 / (n0 - 1)
  if dlt v (JDouble.ofBits 0x3BFD83C94FB6D2AC) then 0 else   -- 10E-20 as Java reads it
  (n0 * m3) / ((n0 - 1) * (n0 - 2) * JDouble.sqrt v * v)

/-- Skewness.evaluate on a whole array (the range checks, then the range form's value or the
    increment path's) and on a range (the range form's value). -/
def SkewRoot (cls : String) : (Env → Program) → Prop := fun Q =>
  OnSum cls "([D)D" (fun P h rest o => ∀ v xs, rest = [v] → ArrOpt P h v xs →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys o => RetD (skewL ys) o ∨ RetD (incSkewL ys) o) o) Q ∧
  OnSum cls "([DII)D" (fun P h rest o => ∀ v xs b l, rest = [v, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys => RetD (skewL ys)) o) Q

end Architect.Skew
