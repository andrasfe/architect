/-
Shared definitions of the root statements R300-R302 (wave W60) for FastMath's exponential,
logarithms and powers, bit for bit in IEEE double, as Commons Math 3.6.1 computes them.

FastMath's Javadoc names no algorithm for these functions and calls its accuracy "a rough
global observed behavior", "not a guarantee for every double" (E5001); exp's own Javadoc
describes the method (a table of exp at the integers, a table of exp at multiples of 1/1024,
a polynomial for the rest) and says the result "should be" correctly rounded for 99.9% of
inputs (E5002). The roots therefore pin the doubles the original computes: every definition
below follows FastMath's code operation for operation (the same IEEE additions,
multiplications and divisions in the same order, with round-to-nearest, as jvm2lean models
`dadd`, `dmul`, `ddiv`), with the tables of ExpoTables.lean. Two places where the original
contradicts its own Javadoc are left open by the statements, not here (see R300, R301).

Java's casts and comparisons are spelled out: `d2i` is `(int)` on a double (NaN to 0,
toward zero, saturating at the int range), `jlt`/`jle`/`jeq` are `<`, `<=`, `==` on doubles
(false when either is NaN; 0.0 == -0.0), and `x.bits` is doubleToRawLongBits.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.ExpoTables

namespace Architect.Expo
open JVM Architect.Fraction Architect.Cx Architect.Stats

def FM : String := "org.apache.commons.math3.util.FastMath"

/-! Java on doubles. -/

def jeq (x y : JDouble) : Bool := !x.isNaN && !y.isNaN && (x.bits = y.bits || ((JDouble.abs x).bits = 0 && (JDouble.abs y).bits = 0))
def jlt (x y : JDouble) : Bool := dlt x y
def jle (x y : JDouble) : Bool := dlt x y || jeq x y
/-- `(int) x`: NaN gives 0; otherwise toward zero, saturating at Integer.MIN_VALUE / MAX_VALUE.
    `JDouble.truncInt` (the integer part, toward zero) is assumed of jvm2lean's model. -/
def d2i (x : JDouble) : Int := if x.isNaN then 0 else max (-2147483648) (min 2147483647 (JDouble.truncInt x))
def i2d (n : Int) : JDouble := JDouble.ofInt n
def NEGINF : JDouble := -JDouble.posInf
/-- A table entry by index (the index is in range wherever the definitions read one). -/
def tab (t : Array UInt64) (i : Int) : JDouble := JDouble.ofBits (t.getD i.toNat 0)
/-- 2^30, FastMath's HEX_40000000 read as a double: `a * HEX + a - (a * HEX)` keeps a's top bits. -/
def HEX : JDouble := JDouble.ofNat 1073741824
/-- Keep the top bits of a (a + a·2^30 - a·2^30), as the original splits a double. -/
def hi30 (a : JDouble) : JDouble := let t := a * HEX; a + t - t

/-! exp -/

/-- The table part of exp for an x whose integer part is in [-709, 709] (after the original's
    adjustments): (result, hiPrec[0], hiPrec[1]); none where tempC overflowed, where the
    original returns +∞ and leaves hiPrec as it was. -/
def expMain (x extra : JDouble) : Option (JDouble × JDouble × JDouble) :=
  let iv0 := d2i x
  let iv := if jlt x 0 then iv0 - 1 else iv0
  let ia := tab expIntA (750 + iv)
  let ib := tab expIntB (750 + iv)
  let fr := d2i ((x - i2d iv) * 1024)
  let fa := tab expFracA fr
  let fb := tab expFracB fr
  let eps := x - (i2d iv + i2d fr / 1024)
  let z0 := JDouble.ofBits 0x3FA5580030B20837  -- 0.04168701738764507
  let z1 := z0 * eps + JDouble.ofBits 0x3FC55555329EE223  -- 0.1666666505023083
  let z2 := z1 * eps + JDouble.ofBits 0x3FE0000000009631  -- 0.5000000000042687
  let z3 := z2 * eps + 1
  let z := z3 * eps + JDouble.ofBits 0xBBE742BB22612B11  -- -3.940510424527919E-20
  let ta := ia * fa
  let tb := ia * fb + ib * fa + ib * fb
  let tc := tb + ta
  if jeq tc JDouble.posInf then none else
  let r := if jeq extra 0 then tc * z + tb + ta else tc * extra * z + tc * extra + tc * z + tb + ta
  some (r, ta, tc * extra * z + tc * extra + tc * z + tb)

/-- The private exp(x, extra, hiPrec): the result and hiPrec after the call, given hiPrec
    before it (`hp`). With no hiPrec the result is the same; only the pair is unused. -/
def expCore (x extra : JDouble) (hp : JDouble × JDouble) : JDouble × (JDouble × JDouble) :=
  let main (y : JDouble) : JDouble × (JDouble × JDouble) :=
    match expMain y extra with
    | none => (JDouble.posInf, hp)
    | some (r, a, b) => (r, (a, b))
  if jlt x 0 then
    if jlt x (-746) then (0, (0, 0))
    else if d2i x < -709 then
      let (r, a, b) := main (x + JDouble.ofBits 0x4044188000000000)   -- 40.19140625
      let k := JDouble.ofBits 0x438FA553A68E6B40                       -- 285040095144011776
      (r / k, (a / k, b / k))
    else if d2i x = -709 then
      let (r, a, b) := main (x + JDouble.ofBits 0x3FF7E80000000000)   -- 1.494140625
      let k := JDouble.ofBits 0x4011D270274C83AB                       -- 4.455505956692756620
      (r / k, (a / k, b / k))
    else main x
  else if d2i x > 709 then (JDouble.posInf, (JDouble.posInf, 0))
  else main x

/-- FastMath.exp(x). -/
def expF (x : JDouble) : JDouble := (expCore x 0 (0, 0)).1

/-! expm1 -/

/-- expm1 on (0, 1) with x = |x|: the table part plus a polynomial, combined in two parts. -/
def expm1Small (x : JDouble) : JDouble × JDouble :=
  let fr := d2i (x * 1024)
  let a0 := tab expFracA fr - 1
  let b0 := tab expFracB fr
  let t := a0 + b0
  let b1 := -(t - a0 - b0)
  let a1 := t
  let baseA := hi30 a1
  let baseB := b1 + (a1 - baseA)
  let eps := x - i2d fr / 1024
  let zb0 := JDouble.ofBits 0x3F8112DBA54D5643 * eps + JDouble.ofBits 0x3FA555553D639997  -- 0.008336750013465571, 0.041666663879186654
  let zb1 := zb0 * eps + JDouble.ofBits 0x3FC555555555C421                               -- 0.16666666666745392
  let zb2 := zb1 * eps + JDouble.ofBits 0x3FDFFFFFFFFFFFFF                               -- 0.49999999999999994
  let zb3 := zb2 * eps * eps
  let za0 := eps
  let t1 := za0 + zb3
  let zb4 := -(t1 - za0 - zb3)
  let za1 := t1
  let za := hi30 za1
  let zb := zb4 + (za1 - za)
  let ya0 := za * baseA
  let s1 := ya0 + za * baseB
  let yb1 := -(s1 - ya0 - za * baseB)
  let s2 := s1 + zb * baseA
  let yb2 := yb1 + -(s2 - s1 - zb * baseA)
  let s3 := s2 + zb * baseB
  let yb3 := yb2 + -(s3 - s2 - zb * baseB)
  let s4 := s3 + baseA
  let yb4 := yb3 + -(s4 - baseA - s3)
  let s5 := s4 + za
  let yb5 := yb4 + -(s5 - s4 - za)
  let s6 := s5 + baseB
  let yb6 := yb5 + -(s6 - s5 - baseB)
  let s7 := s6 + zb
  let yb7 := yb6 + -(s7 - s6 - zb)
  (s7, yb7)

/-- expm1(-x) = -expm1(x) / (expm1(x) + 1), from expm1(x) in two parts (ya, yb). -/
def expm1Neg (ya yb : JDouble) : JDouble × JDouble :=
  let den := 1 + ya
  let denr := 1 / den
  let denb := -(den - 1 - ya) + yb
  let ratio := ya * denr
  let ra := hi30 ratio
  let rb0 := ratio - ra
  let za := hi30 den
  let zb := den - za
  let rb1 := rb0 + (ya - za * ra - za * rb0 - zb * ra - zb * rb0) * denr
  let rb2 := rb1 + yb * denr
  let rb3 := rb2 + -ya * denb * denr * denr
  (-ra, -rb3)

/-- FastMath.expm1(x), as the original computes it. Where exp's tempC overflows (x a little
    below 710) the original reads a hiPrec its exp never wrote and returns -1.0 (see R300). -/
def expm1F (x : JDouble) : JDouble :=
  if x.isNaN || jeq x 0 then x
  else if jle x (-1) || jle 1 x then
    let (_, (h0, h1)) := expCore x 0 (0, 0)
    if jlt 0 x then -1 + h0 + h1
    else
      let ra := -1 + h0
      let rb := -(ra + 1 - h0) + h1
      ra + rb
  else
    let neg := jlt x 0
    let (ya, yb) := expm1Small (if neg then -x else x)
    let (ya', yb') := if neg then expm1Neg ya yb else (ya, yb)
    ya' + yb'

/-- Where expm1F gives -1.0 although e^x - 1 overflows: exp returns +∞ through its tempC
    check, without writing hiPrec (x in the last stretch below 710). -/
def expm1Lost (x : JDouble) : Bool :=
  jle 1 x && d2i x ≤ 709 && (expMain x 0).isNone

/-! log -/

def lnQuick : List (JDouble × JDouble) := [
  (1, JDouble.ofBits 0x3B1B6A1C267A4B13),                                     -- 5.669184079525E-24
  (-0.25, -0.25),
  (JDouble.ofBits 0x3FD5555540000000, JDouble.ofBits 0x3E555555554BC4DF),     -- 0.3333333134651184, 1.986821492305628E-8
  (-0.25, JDouble.ofBits 0xBD32C196B42E1DD8),                                 -- -6.663542893624021E-14
  (JDouble.ofBits 0x3FC9999980000000, JDouble.ofBits 0x3E4999AB97C05F95),     -- 0.19999998807907104, 1.1921056801463227E-8
  (JDouble.ofBits 0xBFC5555540000000, JDouble.ofBits 0xBE40C052C208B46C),     -- -0.1666666567325592, -7.800414592973399E-9
  (JDouble.ofBits 0x3FC2492480000000, JDouble.ofBits 0x3E38443F9CFB0F62),     -- 0.1428571343421936, 5.650007086920087E-9
  (JDouble.ofBits 0xBFC000D440000000, JDouble.ofBits 0xBDD475B22245DDFD),     -- -0.12502530217170715, -7.44321345601866E-11
  (JDouble.ofBits 0x3FBC738B80000000, JDouble.ofBits 0x3E43CC7F8D7F1D27)]     -- 0.11113807559013367, 9.219544613762692E-9

def lnHiPrec : List (JDouble × JDouble) := [
  (1, JDouble.ofBits 0xBB523B2B485A0B6D),                                     -- -6.032174644509064E-23
  (-0.25, -0.25),
  (JDouble.ofBits 0x3FD5555540000000, JDouble.ofBits 0x3E55555197EA2F51),     -- 0.3333333134651184, 1.9868161777724352E-8
  (JDouble.ofBits 0xBFCFFFFFC0000000, JDouble.ofBits 0xBE5FC028D6B7EF77),     -- -0.2499999701976776, -2.957007209750105E-8
  (JDouble.ofBits 0x3FC99995C0000000, JDouble.ofBits 0x3DE5C2091D0952DF),     -- 0.19999954104423523, 1.5830993332061267E-10
  (JDouble.ofBits 0xBFC547A400000000, JDouble.ofBits 0xBE5BF41F86A90827)]     -- -0.16624879837036133, -2.6033824355191673E-8

/-- One step of the original's polynomial in two parts: y·x, split at 30 bits, plus (c0, c1),
    split again. -/
def polyStep (xa xb : JDouble) (y : JDouble × JDouble) (c : JDouble × JDouble) : JDouble × JDouble :=
  let aa := y.1 * xa
  let ab := y.1 * xb + y.2 * xa + y.2 * xb
  let ya := hi30 aa
  let yb := aa - ya + ab
  let aa' := ya + c.1
  let ab' := yb + c.2
  let ya' := hi30 aa'
  (ya', aa' - ya' + ab')

/-- The polynomial with coefficients cs (lowest degree first), from the highest one down,
    without the last multiplication by x. -/
def polyHorner (xa xb : JDouble) (cs : List (JDouble × JDouble)) : JDouble × JDouble :=
  match cs.reverse with
  | [] => (0, 0)
  | top :: rest => rest.foldl (polyStep xa xb) top

/-- The original's normalisation of a subnormal: shift left until the implicit bit (bit 52)
    is set, one less exponent for each shift (at most 52). -/
def normSub : Nat → Int → UInt64 → Int × UInt64
  | 0, e, b => (e, b)
  | n + 1, e, b => if b &&& 0x0010000000000000 ≠ 0 then (e, b) else normSub n (e - 1) (b <<< 1)

/-- The exponent and the significand bits of a positive finite nonzero x, as the original
    reads them: `(int) (bits >> 52) - 1023`, and for a subnormal the bits shifted left once
    and then until the implicit bit is set. -/
def expoBits (b : UInt64) : Int × UInt64 :=
  let e : Int := ((b >>> 52).toNat : Int) - 1023
  if b &&& 0x7FF0000000000000 = 0 then normSub 53 e (b <<< 1) else (e, b)

/-- The private log(x, hiPrec): the result, and hiPrec after the call when `hp` (a hiPrec was
    given; only then does the original use its high-precision polynomial, and only without one
    its quick path near 1). -/
def logCore (x : JDouble) (hp : Bool) : JDouble × (JDouble × JDouble) :=
  if jeq x 0 then (NEGINF, (0, 0)) else
  if (x.bits &&& 0x8000000000000000 ≠ 0 || x.isNaN) then (JDouble.nan, (JDouble.nan, 0)) else
  if jeq x JDouble.posInf then (JDouble.posInf, (JDouble.posInf, 0)) else
  let (ex, bits) := expoBits x.bits
  if (ex = -1 || ex = 0) && jlt x (JDouble.ofBits 0x3FF028F5C28F5C29) && jlt (JDouble.ofBits 0x3FEFAE147AE147AE) x && !hp then
    -- 0.99 < x < 1.01, no hiPrec: the quick polynomial in x - 1
    let xa0 := x - 1
    let xa := hi30 xa0
    let xb := xa0 - xa
    let y := polyHorner xa xb lnQuick
    let aa := y.1 * xa
    let ab := y.1 * xb + y.2 * xa + y.2 * xb
    let ya := hi30 aa
    (ya + (aa - ya + ab), (0, 0))
  else
  let idx := ((bits &&& 0x000FFC0000000000) >>> 42).toNat
  let lnm0 := tab lnMantA idx
  let lnm1 := tab lnMantB idx
  let numer := JDouble.ofNat (bits &&& 0x3FFFFFFFFFF).toNat
  let denom := JDouble.ofBits 0x4330000000000000 + JDouble.ofNat (bits &&& 0x000FFC0000000000).toNat  -- 2^52 + ...
  let eps := numer / denom
  let (lnza, lnzb) :=
    if hp then
      let xa := hi30 eps
      let xb0 := eps - xa
      let r := numer - xa * denom - xb0 * denom
      let xb := xb0 + r / denom
      let y := polyHorner xa xb lnHiPrec
      let aa := y.1 * xa
      let ab := y.1 * xb + y.2 * xa + y.2 * xb
      let za := aa + ab
      (za, -(za - aa - ab))
    else
      let p0 := JDouble.ofBits 0xBFC547A437E83F0D * eps + JDouble.ofBits 0x3FC99995C0570824  -- -0.16624882440418567, 0.19999954120254515
      let p1 := p0 * eps + JDouble.ofBits 0xBFCFFFFFFF8051AD                                -- -0.2499999997677497
      let p2 := p1 * eps + JDouble.ofBits 0x3FD5555555555198                                -- 0.3333333333332802
      let p3 := p2 * eps + (-0.5)
      let p4 := p3 * eps + 1
      (p4 * eps, 0)
  let e := i2d ex
  let ln2a := JDouble.ofBits 0x3FE62E42C0000000   -- 0.693147063255310059
  let ln2b := JDouble.ofBits 0x3E7F7D1CF79ABC9E   -- 1.17304635250823482e-7
  -- the five additions in two parts, smallest last
  let add (s : JDouble × JDouble) (t : JDouble) : JDouble × JDouble :=
    let c := s.1 + t
    (c, s.2 + -(c - s.1 - t))
  let (a, b) := [lnm0, lnza, ln2b * e, lnm1, lnzb].foldl add (ln2a * e, 0)
  (a + b, (a, b))

/-- FastMath.log(x). -/
def logF (x : JDouble) : JDouble := (logCore x false).1

/-- FastMath.log1p(x). -/
def log1pF (x : JDouble) : JDouble :=
  if jeq x (-1) then NEGINF
  else if jeq x JDouble.posInf then JDouble.posInf
  else if jlt (JDouble.ofBits 0x3EB0C6F7A0B5ED8D) x || jlt x (JDouble.ofBits 0xBEB0C6F7A0B5ED8D) then   -- 1e-6
    let xpa := 1 + x
    let xpb := -(xpa - 1 - x)
    let (lo, (h0, h1)) := logCore xpa true
    if lo.isInf then lo else
    let fx1 := xpb / xpa
    let eps := 0.5 * fx1 + 1
    eps * fx1 + h1 + h0
  else
    ((x * ((1 : JDouble) / 3) - (1 : JDouble) / 2) * x + 1) * x

/-- FastMath.log10(x). -/
def log10F (x : JDouble) : JDouble :=
  let (lo, (h0, h1)) := logCore x true
  if lo.isInf then lo else
  let lna := hi30 h0
  let lnb := h0 - lna + h1
  let ra := JDouble.ofBits 0x3FDBCB7B00000000     -- 0.4342944622039795
  let rb := JDouble.ofBits 0x3E5526E50E32A6AB     -- 1.9699272335463627E-8
  rb * lnb + rb * lna + ra * lnb + ra * lna

/-- FastMath.log(base, x): log(x) / log(base). -/
def logBaseF (base x : JDouble) : JDouble := logF x / logF base

/-! pow -/

/-- FastMath's Split: (full, high, low), high the top 26 bits of the significand. -/
structure Sp where
  full : JDouble
  high : JDouble
  low : JDouble

def sp1 (x : JDouble) : Sp :=
  let h := JDouble.ofBits (x.bits &&& 0xFFFFFFFFF8000000)
  ⟨x, h, x - h⟩

/-- Split(high, low): full is high + low, but low (or -0.0) when high is a zero. -/
def sp2 (h l : JDouble) : Sp :=
  ⟨if jeq h 0 then (if jeq l 0 && h.bits = 0x8000000000000000 then JDouble.ofBits 0x8000000000000000 else l) else h + l, h, l⟩

def spMul (a b : Sp) : Sp :=
  let m := sp1 (a.full * b.full)
  let err := a.low * b.low - (((m.full - a.high * b.high) - a.low * b.high) - a.high * b.low)
  sp2 m.high (m.low + err)

def spRecip (s : Sp) : Sp :=
  let si := sp1 (1 / s.full)
  let p := spMul s si
  let err := (p.high - 1) + p.low
  if err.isNaN then si else sp2 si.high (si.low - err / s.full)

/-- Split.pow's loop over the bits of e (read unsigned, lowest first), then its repair of an
    intermediate that overflowed. -/
def spPowLoop : Nat → Sp → Sp → Sp
  | 0, r, _ => r
  | p + 1, r, d => spPowLoop ((p + 1) / 2) (if (p + 1) % 2 = 1 then spMul r d else r) (spMul d d)
  decreasing_by omega

def spPow (s : Sp) (e : Nat) (odd : Bool) : JDouble :=
  let r := spPowLoop e (sp1 1) s
  if !r.full.isNaN then r.full
  else if s.full.isNaN then JDouble.nan
  else if jlt (JDouble.abs s.full) 1 then (sp2 (if s.full.bits >>> 63 = 1 then JDouble.ofBits 0x8000000000000000 else 0) 0).full
  else if jlt s.full 0 && odd then NEGINF
  else JDouble.posInf

/-- FastMath.pow(d, e) for a long e (`e` in the long range): 1 for 0; Split.pow of d, or of
    its reciprocal for a negative e, by |e| (2^63 for Long.MIN_VALUE). -/
def powL (d : JDouble) (e : Int) : JDouble :=
  if e = 0 then 1
  else if 0 < e then spPow (sp1 d) e.toNat (e % 2 = 1)
  else spPow (spRecip (sp1 d)) (-e).toNat ((-e) % 2 = 1)

/-- FastMath.pow(x, y) on doubles. -/
def powD (x y : JDouble) : JDouble :=
  if jeq y 0 then 1 else
  let yRawExp := ((y.bits &&& 0x7FF0000000000000) >>> 52).toNat
  let yMant := y.bits &&& 0x000FFFFFFFFFFFFF
  let xRawExp := ((x.bits &&& 0x7FF0000000000000) >>> 52).toNat
  let xMant := x.bits &&& 0x000FFFFFFFFFFFFF
  if yRawExp > 1085 then
    if (yRawExp = 2047 && yMant ≠ 0) || (xRawExp = 2047 && xMant ≠ 0) then JDouble.nan
    else if xRawExp = 1023 && xMant = 0 then (if yRawExp = 2047 then JDouble.nan else 1)
    else if jlt 0 y != decide (xRawExp < 1023) then JDouble.posInf else 0
  else
  -- an integral y (|y| < 2^63) goes to the long power
  let full := (0x0010000000000000 ||| yMant).toNat
  let integral : Option Int :=
    if yRawExp ≥ 1023 then
      if yRawExp < 1075 then
        (if full % 2 ^ (1075 - yRawExp) = 0 then some (full / 2 ^ (1075 - yRawExp)) else none)
      else some (full * 2 ^ (yRawExp - 1075))
    else none
  match integral with
  | some l => powL x (if jlt y 0 then -l else l)
  | none =>
  if jeq x 0 then (if jlt y 0 then JDouble.posInf else 0)
  else if xRawExp = 2047 then (if xMant = 0 then (if jlt y 0 then 0 else JDouble.posInf) else JDouble.nan)
  else if jlt x 0 then JDouble.nan
  else
    let ya := hi30 y
    let yb := y - ya
    let (lo, (l0, l1)) := logCore x true
    if lo.isInf then lo else
    let lna := hi30 l0
    let lnb := l1 + (l0 - lna)
    let aa := lna * ya
    let ab := lna * yb + lnb * ya + lnb * yb
    let la := aa + ab
    let lb := -(la - aa - ab)
    let z0 := (1 : JDouble) / 120 * lb + (1 : JDouble) / 24
    let z1 := z0 * lb + (1 : JDouble) / 6
    let z2 := z1 * lb + 0.5
    let z3 := z2 * lb + 1
    (expCore la (z3 * lb) (0, 0)).1

/-! The roots' shape: a static entry on doubles (and an int or a long) that returns a double
    equal (as Double.equals) to the given value, or one of the given values. -/

def OnD (m d : String) (spec : List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨FM, m, d⟩ (fun _ args _ o => spec args o)

/-- A double result equal (as Double.equals) to one of ws. -/
def RetAny (ws : List JDouble) (o : Outcome) : Prop := ∃ w ∈ ws, RetD w o

end Architect.Expo
