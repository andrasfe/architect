/-
Shared definitions of the root statement R129 (wave W24) for `Kurtosis.evaluate` on a whole
double array or a range (stat.descriptive.moment), bit for bit in IEEE double.

The class Javadoc gives the formula: {[n(n+1) / ((n-1)(n-2)(n-3))] · sum[(x_i - mean)^4] /
std^4} - [3(n-1)^2 / ((n-2)(n-3))], NaN for n < 4. The range form computes it as follows
(`kurtL`): the mean and the corrected variance v from Variance's one-pass moments
(SecondMoment's m1 and m2, `momStep`), std = sqrt(v) (Java's Math.sqrt, correctly rounded),
each fourth power through FastMath.pow(x, 4.0), which for an integral exponent is the
double-double product of FastMath's `Split` (Veltkamp splitting at 27 bits, `powF`), so
neither x·x·x·x nor the correctly rounded power; the sum from 0, left to right, divided by
std^4 the same way, and the two terms in the order the original writes them. Results compare
as Double.equals (`RetD`), so a NaN's bits are open.

The inherited Javadoc of evaluate(values) describes another path: clear, increment on each
value (FourthMoment's one-pass m1 to m4), then getResult, which is 0 where m2 / (n - 1) is
below 10E-20. Kurtosis overrides only the range form, which evaluate(values) calls, so the
two disagree; `incKurtL` is that path, and the whole-array form allows either value (as W17
does for Skewness).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Mom
import Architect.Sums

namespace Architect.Kurt
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums

def KURT : String := "org.apache.commons.math3.stat.descriptive.moment.Kurtosis"

/-- FastMath's Split (full, high, low): high keeps the top 26 bits of the significand. -/
structure Split where
  full : JDouble
  high : JDouble
  low : JDouble

def hiPart (x : JDouble) : JDouble := JDouble.ofBits (x.bits &&& 0xFFFFFFFFF8000000)

/-- Split(x). -/
def split1 (x : JDouble) : Split := ⟨x, hiPart x, x - hiPart x⟩

/-- Split(high, low): full is high + low, but low (or -0.0) when high is a zero. -/
def split2 (h l : JDouble) : Split :=
  ⟨if deq h 0 then (if deq l 0 && h.bits = 0x8000000000000000 then JDouble.ofBits 0x8000000000000000 else l) else h + l, h, l⟩

/-- Split.multiply, in the original's order of operations. -/
def smul (a b : Split) : Split :=
  let mb := split1 (a.full * b.full)
  let err := a.low * b.low - (((mb.full - a.high * b.high) - a.low * b.high) - a.high * b.low)
  split2 mb.high (mb.low + err)

/-- Split.pow's loop: square-and-multiply over the bits of e, lowest first. -/
def spowLoop : Nat → Split → Split → Split
  | 0, r, _ => r
  | p + 1, r, d2p =>
    let r' := if (p + 1) % 2 = 1 then smul r d2p else r
    spowLoop ((p + 1) / 2) r' (smul d2p d2p)
  decreasing_by omega

/-- FastMath.pow(x, (double) e) for an integral e ≥ 1: Split.pow's full part, with its repair
    when an intermediate overflowed (NaN for NaN; a zero with x's sign when |x| < 1; −∞ for a
    negative x and odd e; else +∞). -/
def powF (x : JDouble) (e : Nat) : JDouble :=
  let r := spowLoop e (split1 1) (split1 x)
  if !r.full.isNaN then r.full
  else if x.isNaN then JDouble.nan
  else if dlt (JDouble.abs x) 1 then (if x.bits >>> 63 = 1 then JDouble.ofBits 0x8000000000000000 else 0)
  else if dlt x 0 && e % 2 = 1 then -JDouble.inf
  else JDouble.inf

/-- SecondMoment's state after increment on each value from a cleared state: (n, m1, m2). -/
def momStep (s : Nat × JDouble × JDouble) (d : JDouble) : Nat × JDouble × JDouble :=
  let (n, m1, m2) := s
  let n0 := JDouble.ofNat (n + 1)
  let dev := d - m1
  let nDev := dev / n0
  (n + 1, m1 + nDev, m2 + (n0 - 1) * dev * nDev)

/-- The kurtosis of xs as the range form computes it: NaN for fewer than four values. -/
def kurtL (xs : List JDouble) : JDouble :=
  if xs.length < 4 then JDouble.nan else
  let (_, m, m2) := xs.foldl momStep (0, 0, 0)
  let n := len xs
  let sd := JDouble.sqrt (m2 / (n - 1))
  let acc := xs.foldl (fun s x => s + powF (x - m) 4) 0 / powF sd 4
  let c1 := (n * (n + 1)) / ((n - 1) * (n - 2) * (n - 3))
  let t2 := (3 * powF (n - 1) 2) / ((n - 2) * (n - 3))
  c1 * acc - t2

/-- FourthMoment's state after increment on each value from a cleared state:
    (n, m1, m2, m3, m4), each step as the original orders it. -/
def incStep4 (s : Nat × JDouble × JDouble × JDouble × JDouble) (d : JDouble) : Nat × JDouble × JDouble × JDouble × JDouble :=
  let (n, m1, m2, m3, m4) := s
  let n0 := JDouble.ofNat (n + 1)
  let dev := d - m1
  let nDev := dev / n0
  let nDevSq := nDev * nDev
  let m2' := m2 + (n0 - 1) * dev * nDev
  let m3' := m3 - 3 * nDev * m2 + (n0 - 1) * (n0 - 2) * nDevSq * dev
  let m4' := m4 - 4 * nDev * m3 + 6 * nDevSq * m2 + ((n0 * n0) - 3 * (n0 - 1)) * (nDevSq * nDevSq * (n0 - 1) * n0)
  (n + 1, m1 + nDev, m2', m3', m4')

/-- The increment path's kurtosis (Kurtosis.getResult): NaN for fewer than four values; 0
    when m2 / (n - 1) is below 10E-20; otherwise
    (n(n + 1)·m4 − 3·m2·m2·(n − 1)) / ((n − 1)(n − 2)(n − 3)·v·v). -/
def incKurtL (xs : List JDouble) : JDouble :=
  let (k, _, m2, _, m4) := xs.foldl incStep4 (0, 0, 0, 0, 0)
  if k < 4 then JDouble.nan else
  let n := JDouble.ofNat k
  let v := m2 / (n - 1)
  if dlt v (JDouble.ofBits 0x3BFD83C94FB6D2AC) then 0 else   -- 10E-20 as Java reads it
  (n * (n + 1) * m4 - 3 * m2 * m2 * (n - 1)) / ((n - 1) * (n - 2) * (n - 3) * v * v)

/-- Kurtosis.evaluate on a whole array (the range checks, then the range form's value or the
    increment path's) and on a range (the range form's value). -/
def KurtRoot (cls : String) : (Env → Program) → Prop := fun Q =>
  OnSum cls "([D)D" (fun P h rest o => ∀ v xs, rest = [v] → ArrOpt P h v xs →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys o => RetD (kurtL ys) o ∨ RetD (incKurtL ys) o) o) Q ∧
  OnSum cls "([DII)D" (fun P h rest o => ∀ v xs b l, rest = [v, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys => RetD (kurtL ys)) o) Q

end Architect.Kurt
