/-
Shared definitions of the root statements R308-R310 (wave W63) for FastMath's trigonometric
functions sin, cos, tan, atan, atan2, asin and acos, bit for bit in IEEE double, as Commons
Math 3.6.1 computes them: argument reduction by Cody and Waite's three-part π/2 below
3294198 and by Payne and Hanek's 64-bit multiplication with the bits of 2/π above; the first
quadrant by the tables of sin, cos and tan at multiples of 1/8 with short polynomials and
double-double sums; atan by the table of tan at the eighths and a polynomial; asin and acos
through atan with a double-double square root. Every definition follows FastMath's code
operation for operation (Java's dadd, dmul, ddiv, Math.sqrt; long arithmetic wraps as UInt64).
FastMath's Javadoc names no accuracy that the roots could state instead (its class Javadoc
calls 0.5 ulp "a rough global observed behavior", E5001), so the doubles are pinned.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.ExpoTables
import Architect.Expo

namespace Architect.Trig
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo

/-! Tables (raw bits of FastMath's literals). -/

def sinA : Array UInt64 := #[0x0000000000000000, 0x3FBFEAAF00000000, 0x3FCFAAEEC0000000, 0x3FD7710240000000, 0x3FDEAEE880000000, 0x3FE2B91E00000000, 0x3FE5CFFC00000000, 0x3FE88FB780000000, 0x3FEAED5480000000, 0x3FECDF6040000000, 0x3FEE5E1500000000, 0x3FEF6379C0000000, 0x3FEFEB7A80000000, 0x3FEFF3F800000000]
def sinB : Array UInt64 := #[0x0000000000000000, 0xBE317911CA35F965, 0x3E44F31576BA89DF, 0x3E55764213D22A52, 0xBE4769F4202F1368, 0xBE6577BDE27E8DC8, 0x3E66BF8F0D65B2C7, 0xBE6BF4725E52661E, 0x3E5E1219DC0831BA, 0x3E54395B9BA52BDE, 0xBE2EEBE73E0D9BE0, 0x3E6619369D5AC9DE, 0x3E6B2C6D8ADE6D02, 0xBE1166CB2886EA80]
def cosA : Array UInt64 := #[0x3FF0000000000000, 0x3FEFC01540000000, 0x3FEF015480000000, 0x3FEDC6B800000000, 0x3FEC152800000000, 0x3FE9F36900000000, 0x3FE769FEC0000000, 0x3FE4830BC0000000, 0x3FE14A2800000000, 0x3FDB986580000000, 0x3FD42E3DC0000000, 0x3FC8E6F080000000, 0x3FB21BD540000000, 0xBFABBD1B00000000]
def cosB : Array UInt64 := #[0x0000000000000000, 0x3E627D5BD36DA3CD, 0x3E6F7DEEA174F07A, 0xBE6466A6EDF5A64E, 0x3E496DF53E76DEEE, 0xBE626ED07B474808, 0x3E4954847B9F5D96, 0x3E67D4CEB377DE00, 0x3E5F6A0D17247090, 0xBE5C62FA6A64C6FC, 0x3E588BD951D9589E, 0xBE34ACF053F96EFE, 0x3E2F8BF34E87D450, 0x3DEBC96115437580]
def tanA : Array UInt64 := #[0x0000000000000000, 0x3FC01577C0000000, 0x3FD05785C0000000, 0x3FD9312D80000000, 0x3FE17B4F40000000, 0x3FE7166680000000, 0x3FEDCFA380000000, 0x3FF328A380000000, 0x3FF8EB2440000000, 0x4000BD9600000000, 0x4008139940000000, 0x40142AEBC0000000, 0x402C33ED40000000, 0xC0326E4D00000000]
def tanB : Array UInt64 := #[0x0000000000000000, 0xBE40EAEE5B1FBA5F, 0xBE5BC3B3AA19C6C0, 0x3E366FE2BF10B114, 0x3E6BF3474A431796, 0x3E53A83DDF05D806, 0xBE6EEF11141F3C06, 0x3E75115A5DBF6D33, 0x3E7CBEE3A5B8ACC8, 0x3E532451B242AC7C, 0x3E5F118D40A85840, 0x3E953F29E3A7B3E9, 0x3EA0B887775A6A07, 0xBE9685C459B57C10]
def eighthsT : Array UInt64 := #[0x0000000000000000, 0x3FC0000000000000, 0x3FD0000000000000, 0x3FD8000000000000, 0x3FE0000000000000, 0x3FE4000000000000, 0x3FE8000000000000, 0x3FEC000000000000, 0x3FF0000000000000, 0x3FF2000000000000, 0x3FF4000000000000, 0x3FF6000000000000, 0x3FF8000000000000, 0x3FFA000000000000]
def recip2pi : Array UInt64 := #[0x28BE60DB9391054A, 0x7F09D5F47D4D3770, 0x36D8A5664F10E410, 0x7F9458EAF7AEF158, 0x6DC91B8E909374B8, 0x01924BBA82746487, 0x3F877AC72C4A69CF, 0xBA208D7D4BAED121, 0x3A671C09AD17DF90, 0x4E64758E60D4CE7D, 0x272117E2EF7E4A0E, 0xC7FE25FFF7816603, 0xFBCBC462D6829B47, 0xDB4D9FB3C9F2C26D, 0xD3D18FD9A797FA8B, 0x5D49EEB1FAF97C5E, 0xCF41CE7DE294A4BA, 0x9AFED7EC00000000]
def piO4 : Array UInt64 := #[0xC90FDAA22168C234, 0xC4C6628B80DC1CD1]


def tb (t : Array UInt64) (i : Int) : JDouble := tab t i
def PI : JDouble := JDouble.ofBits 0x400921FB54442D18
def PI2A : JDouble := JDouble.ofBits 0x3FF921FB54442D18   -- 1.5707963267948966
def PI2B : JDouble := JDouble.ofBits 0x3C91A62633145C07   -- 6.123233995736766E-17
def TWO52 : JDouble := JDouble.ofBits 0x4330000000000000
def NEGZERO : JDouble := JDouble.ofBits 0x8000000000000000

/-- FastMath.copySign: magnitude with sign's sign bit (raw bits). -/
def copySignF (m s : JDouble) : JDouble := if (m.bits ^^^ s.bits) >>> 63 = 0 then m else -m

/-- FastMath.doubleHighPart: subnormals and zeros as they are, else the low 30 bits cleared. -/
def highPart (d : JDouble) : JDouble :=
  if jlt (-(JDouble.ofBits 0x0010000000000000)) d && jlt d (JDouble.ofBits 0x0010000000000000) then d
  else JDouble.ofBits (d.bits &&& 0xFFFFFFFFC0000000)

/-! First quadrant -/

def polySine (x : JDouble) : JDouble :=
  let x2 := x * x
  let p := JDouble.ofBits 0x3EC71D2322488CDE
  let p := p * x2 + -(JDouble.ofBits 0x3F2A01A01602D6D2)
  let p := p * x2 + JDouble.ofBits 0x3F811111111107C0
  let p := p * x2 + -(JDouble.ofBits 0x3FC5555555555555)
  p * x2 * x

def polyCosine (x : JDouble) : JDouble :=
  let x2 := x * x
  let p := JDouble.ofBits 0x3EFA0097667CF584
  let p := p * x2 + -(JDouble.ofBits 0x3F56C16C11431C20)
  let p := p * x2 + JDouble.ofBits 0x3FA5555555553BB8
  let p := p * x2 + -(JDouble.ofBits 0x3FDFFFFFFFFFFFFF)
  p * x2

/-- One step of the original's compensated sum: (a, b) with t added. -/
def addT (ab : JDouble × JDouble) (t : JDouble) : JDouble × JDouble :=
  let (a, b) := ab
  let c := a + t
  let d := -(c - a - t)
  (c, b + d)

/-- The table entries and split polynomial parts sinQ and tanQ share. -/
structure Q where
  sA : JDouble
  sB : JDouble
  cA : JDouble
  cB : JDouble
  seA : JDouble
  seB : JDouble
  ceB : JDouble

def quarter (xa : JDouble) : Q :=
  let idx := d2i ((xa * 8) + 0.5)
  let eps := xa - tb eighthsT idx
  let seA0 := eps
  let seB0 := polySine eps
  let ceB := polyCosine eps
  let temp := seA0 * HEX
  let temp2 := (seA0 + temp) - temp
  ⟨tb sinA idx, tb sinB idx, tb cosA idx, tb cosB idx, temp2, seB0 + (seA0 - temp2), ceB⟩

/-- FastMath.sinQ(xa, xb). -/
def sinQ (xa xb : JDouble) : JDouble :=
  let q := quarter xa
  let ab := addT (addT (0, 0) q.sA) (q.cA * q.seA)
  let b := ab.2 + q.sA * q.ceB + q.cA * q.seB
  let b := b + q.sB + q.cB * q.seA + q.sB * q.ceB + q.cB * q.seB
  let (a, b) :=
    if !jeq xb 0 then
      addT (ab.1, b) (((q.cA + q.cB) * (1 + q.ceB) - (q.sA + q.sB) * (q.seA + q.seB)) * xb)
    else (ab.1, b)
  a + b

/-- FastMath.cosQ(xa, xb) = sinQ(π/2 - x). -/
def cosQ (xa xb : JDouble) : JDouble :=
  let a := PI2A - xa
  let b := -(a - PI2A + xa)
  sinQ a (b + (PI2B - xb))

/-- FastMath.tanQ(xa, xb, cotanFlag). -/
def tanQ (xa xb : JDouble) (cot : Bool) : JDouble :=
  let q := quarter xa
  let ab := addT (addT (0, 0) q.sA) (q.cA * q.seA)
  let b := ab.2 + (q.sA * q.ceB + q.cA * q.seB)
  let b := b + (q.sB + q.cB * q.seA + q.sB * q.ceB + q.cB * q.seB)
  let sina := ab.1 + b
  let sinb := -(sina - ab.1 - b)
  let cd := addT (addT (0, 0) (q.cA * 1)) (-q.sA * q.seA)
  let b2 := cd.2 + (q.cB * 1 + q.cA * q.ceB + q.cB * q.ceB)
  let b2 := b2 - (q.sB * q.seA + q.sA * q.seB + q.sB * q.seB)
  let cosa := cd.1 + b2
  let cosb := -(cosa - cd.1 - b2)
  let (sina, sinb, cosa, cosb) := if cot then (cosa, cosb, sina, sinb) else (sina, sinb, cosa, cosb)
  let est := sina / cosa
  let esta := hi30 est
  let estb := est - esta
  let cosaa := hi30 cosa
  let cosab := cosa - cosaa
  let err := (sina - esta * cosaa - esta * cosab - estb * cosaa - estb * cosab) / cosa
  let err := err + sinb / cosa
  let err := err + -sina * cosb / cosa / cosa
  let err := if !jeq xb 0 then
      let adj := xb + est * est * xb
      err + (if cot then -adj else adj)
    else err
  est + err

/-! Argument reduction -/

/-- Cody and Waite: (k, remA, remB) with x - k·π/2 = remA + remB, remA > 0 (k lowered until it is). -/
def codyWaite (xa : JDouble) : Int × JDouble × JDouble :=
  let rec go : Nat → Int → Int × JDouble × JDouble
    | 0, k => (k, 0, 0)
    | f + 1, k =>
      let a := i2d (-k) * JDouble.ofBits 0x3FF921FB40000000
      let remA := xa + a
      let remB := -(remA - xa - a)
      let a := i2d (-k) * JDouble.ofBits 0x3E74442D18000000
      let b := remA
      let remA := a + b
      let remB := remB + -(remA - b - a)
      let a := i2d (-k) * PI2B
      let b := remA
      let remA := a + b
      let remB := remB + -(remA - b - a)
      if jlt 0 remA then (k, remA, remB) else go f (k - 1)
  go 8 (d2i (xa * JDouble.ofBits 0x3FE45F306DC9C883))   -- k is lowered at most once (e.g. at π): fuel 8 suffices

/-- The original's carry test after adding two 64-bit halves. -/
def carry (bita bitb bitsum : Bool) : UInt64 := if (bita && bitb) || ((bita || bitb) && !bitsum) then 1 else 0
def top (v : UInt64) : Bool := v >>> 63 = 1
def bit31 (v : UInt64) : Bool := (v &&& 0x80000000) ≠ 0

/-- Payne and Hanek for x > 3294198: (quadrant bits, remA, remB). -/
def payneHanek (x : JDouble) : Int × JDouble × JDouble :=
  let ib0 := x.bits
  let exponent : Int := ((ib0 >>> 52) &&& 0x7ff).toNat - 1023 + 1
  let inbits := ((ib0 &&& 0x000FFFFFFFFFFFFF) ||| 0x0010000000000000) <<< 11
  let idx := exponent / 64
  let shift := exponent - idx * 64
  let R := fun (i : Int) => recip2pi.getD i.toNat 0
  let sh : UInt64 := UInt64.ofNat shift.toNat
  let (shpi0, shpiA, shpiB) :=
    if shift ≠ 0 then
      ((if idx = 0 then 0 else R (idx - 1) <<< sh) ||| (R idx >>> (64 - sh)),
       (R idx <<< sh) ||| (R (idx + 1) >>> (64 - sh)),
       (R (idx + 1) <<< sh) ||| (R (idx + 2) >>> (64 - sh)))
    else ((if idx = 0 then 0 else R (idx - 1)), R idx, R (idx + 1))
  let a := inbits >>> 32
  let b := inbits &&& 0xFFFFFFFF
  -- inbits × shpiA
  let c := shpiA >>> 32
  let d := shpiA &&& 0xFFFFFFFF
  let ac := a * c
  let bd := b * d
  let bc := b * c
  let ad := a * d
  let prodB := bd + (ad <<< 32)
  let prodA := ac + (ad >>> 32) + carry (top bd) (bit31 ad) (top prodB)
  let bita := top prodB
  let bitb := bit31 bc
  let prodB := prodB + (bc <<< 32)
  let prodA := prodA + (bc >>> 32) + carry bita bitb (top prodB)
  -- + inbits × shpiB (high part)
  let c := shpiB >>> 32
  let d := shpiB &&& 0xFFFFFFFF
  let ac := a * c
  let bc := b * c
  let ad := a * d
  let ac := ac + ((bc + ad) >>> 32)
  let bita := top prodB
  let bitb := top ac
  let prodB := prodB + ac
  let prodA := prodA + carry bita bitb (top prodB)
  -- + inbits × shpi0 (low part)
  let c := shpi0 >>> 32
  let d := shpi0 &&& 0xFFFFFFFF
  let bd := b * d
  let bc := b * c
  let ad := a * d
  let prodA := prodA + (bd + ((bc + ad) <<< 32))
  let intPart : Int := (prodA >>> 62).toNat
  let prodA := (prodA <<< 2) ||| (prodB >>> 62)
  let prodB := prodB <<< 2
  -- × π/4
  let a := prodA >>> 32
  let b := prodA &&& 0xFFFFFFFF
  let c := piO4.getD 0 0 >>> 32
  let d := piO4.getD 0 0 &&& 0xFFFFFFFF
  let ac := a * c
  let bd := b * d
  let bc := b * c
  let ad := a * d
  let p2B := bd + (ad <<< 32)
  let p2A := ac + (ad >>> 32) + carry (top bd) (bit31 ad) (top p2B)
  let bita := top p2B
  let bitb := bit31 bc
  let p2B := p2B + (bc <<< 32)
  let p2A := p2A + (bc >>> 32) + carry bita bitb (top p2B)
  let c := piO4.getD 1 0 >>> 32
  let d := piO4.getD 1 0 &&& 0xFFFFFFFF
  let ac := a * c
  let bc := b * c
  let ad := a * d
  let ac := ac + ((bc + ad) >>> 32)
  let bita := top p2B
  let bitb := top ac
  let p2B := p2B + ac
  let p2A := p2A + carry bita bitb (top p2B)
  let a := prodB >>> 32
  let b := prodB &&& 0xFFFFFFFF
  let c := piO4.getD 0 0 >>> 32
  let d := piO4.getD 0 0 &&& 0xFFFFFFFF
  let ac := a * c
  let bc := b * c
  let ad := a * d
  let ac := ac + ((bc + ad) >>> 32)
  let bita := top p2B
  let bitb := top ac
  let p2B := p2B + ac
  let p2A := p2A + carry bita bitb (top p2B)
  let tmpA := JDouble.ofNat (p2A >>> 12).toNat / TWO52
  let tmpB := JDouble.ofNat (((p2A &&& 0xFFF) <<< 40) + (p2B >>> 24)).toNat / TWO52 / TWO52
  let sumA := tmpA + tmpB
  let sumB := -(sumA - tmpA - tmpB)
  (intPart, sumA * 2, sumB * 2)

/-- The reduction sin, cos and tan share: (quadrant, xa, xb) for xa = |x| > 0, finite. -/
def reduce (xa : JDouble) : Int × JDouble × JDouble :=
  if jlt (JDouble.ofBits 0x414921FB00000000) xa then
    let (q, a, b) := payneHanek xa
    (q % 4, a, b)          -- ((int) reduceResults[0]) & 3, intPart in [0, 3]
  else if jlt PI2A xa then
    let (k, a, b) := codyWaite xa
    (k % 4, a, b)          -- k & 3 (k ≥ 0 here)
  else (0, xa, 0)

/-! sin, cos, tan -/

def sinF (x : JDouble) : JDouble :=
  let neg := jlt x 0
  let xa := if neg then -x else x
  if jeq xa 0 then (if x.bits >>> 63 = 1 then NEGZERO else 0)
  else if xa.isNaN || jeq xa JDouble.posInf then JDouble.nan
  else
    let (q, a, b) := reduce xa
    let q := if neg then (q + 2) % 4 else q   -- quadrant ^= 2
    if q = 0 then sinQ a b else if q = 1 then cosQ a b else if q = 2 then -(sinQ a b) else -(cosQ a b)

def cosF (x : JDouble) : JDouble :=
  let xa := if jlt x 0 then -x else x
  if xa.isNaN || jeq xa JDouble.posInf then JDouble.nan
  else
    let (q, a, b) := reduce xa
    if q = 0 then cosQ a b else if q = 1 then -(sinQ a b) else if q = 2 then -(cosQ a b) else sinQ a b

def tanF (x : JDouble) : JDouble :=
  let neg := jlt x 0
  let xa := if neg then -x else x
  if jeq xa 0 then (if x.bits >>> 63 = 1 then NEGZERO else 0)
  else if xa.isNaN || jeq xa JDouble.posInf then JDouble.nan
  else
    let (q, a, b) := reduce xa
    let (q, a, b, neg) :=
      if jlt 1.5 a then
        let a1 := PI2A - a
        let b1 := -(a1 - PI2A + a)
        let b1 := b1 + (PI2B - b)
        let xa' := a1 + b1
        (if q % 2 = 0 then q + 1 else q - 1, xa', -(xa' - a1 - b1), !neg)   -- quadrant ^= 1
      else (q, a, b, neg)
    let r := if q % 2 = 0 then tanQ a b false else -(tanQ a b true)
    if neg then -r else r

/-! atan, atan2, asin, acos -/

/-- FastMath.atan(xa, xb, leftPlane). -/
def atanP (xa0 xb0 : JDouble) (left : Bool) : JDouble :=
  if jeq xa0 0 then (if left then copySignF PI xa0 else xa0) else
  let negate := jlt xa0 0
  let xa := if negate then -xa0 else xa0
  let xb := if negate then -xb0 else xb0
  if jlt (JDouble.ofBits 0x434D02967C31CDB5) xa then
    (if negate != left then -PI * 0.5 else PI * 0.5)
  else
  let K := JDouble.ofBits 0x3FFB7812AEEF4B9F
  let idx :=
    if jlt xa 1 then d2i (((-K * xa * xa + 8) * xa) + 0.5)
    else let o := 1 / xa; d2i (-((-K * o * o + 8) * o) + JDouble.ofBits 0x402A23D70A3D70A4)
  let ttA := tb tanA idx
  let ttB := tb tanB idx
  let epsA := xa - ttA
  let epsB := -(epsA - xa + ttA)
  let epsB := epsB + (xb - ttB)
  let temp := epsA + epsB
  let epsB := -(temp - epsA - epsB)
  let epsA := temp
  let t := xa * HEX
  let ya := xa + t - t
  let yb := xb + xa - ya
  let xa := ya
  let xb := xb + yb
  let (ya, yb) :=
    if idx = 0 then
      let denom := 1 / (1 + (xa + xb) * (ttA + ttB))
      (epsA * denom, epsB * denom)
    else
      let t2 := xa * ttA
      let za := 1 + t2
      let zb := -(za - 1 - t2)
      let t2 := xb * ttA + xa * ttB
      let tp := za + t2
      let zb := zb + -(tp - za - t2)
      let za := tp
      let zb := zb + xb * ttB
      let ya := epsA / za
      let yaa := hi30 ya
      let yab := ya - yaa
      let zaa := hi30 za
      let zab := za - zaa
      let yb := (epsA - yaa * zaa - yaa * zab - yab * zaa - yab * zab) / za
      let yb := yb + -epsA * zb / za / za
      (ya, yb + epsB / za)
  let epsA := ya
  let epsB := yb
  let e2 := epsA * epsA
  let yb := JDouble.ofBits 0x3FB32D2F6F8219E7
  let yb := yb * e2 - JDouble.ofBits 0x3FB74435086A6A2F
  let yb := yb * e2 + JDouble.ofBits 0x3FBC71C490F31505
  let yb := yb * e2 - JDouble.ofBits 0x3FC24924913C3052
  let yb := yb * e2 + JDouble.ofBits 0x3FC9999999992E0D
  let yb := yb * e2 - JDouble.ofBits 0x3FD555555555554D
  let yb := yb * e2 * epsA
  let ya := epsA
  let temp := ya + yb
  let yb := -(temp - ya - yb)
  let ya := temp
  let yb := yb + epsB / (1 + epsA * epsA)
  let eighths := tb eighthsT idx
  let za := eighths + ya
  let zb := -(za - eighths - ya)
  let temp := za + yb
  let zb := zb + -(temp - za - yb)
  let za := temp
  let result := za + zb
  let result :=
    if left then
      let rb := -(result - za - zb)
      let pia := PI2A * 2
      let pib := PI2B * 2
      let za := pia - result
      let zb := -(za - pia + result)
      za + (zb + (pib - rb))
    else result
  if negate != left then -result else result

def atanF (x : JDouble) : JDouble := atanP x 0 false

/-- 1 / y > 0 and 1 / y < 0 as the original tests the sign of a zero. -/
def posOrPZ (y : JDouble) : Bool := jlt 0 y || jlt 0 (1 / y)
def negOrNZ (y : JDouble) : Bool := jlt y 0 || jlt (1 / y) 0

def atan2F (y x : JDouble) : JDouble :=
  if x.isNaN || y.isNaN then JDouble.nan
  else if jeq y 0 then
    let invx := 1 / x
    if jeq invx 0 then (if jlt 0 x then y else copySignF PI y)
    else if jlt x 0 || jlt invx 0 then (if jlt y 0 || jlt (1 / y) 0 then -PI else PI)
    else x * y
  else if jeq y JDouble.posInf then
    (if jeq x JDouble.posInf then PI * 0.25 else if jeq x NEGINF then PI * 0.75 else PI * 0.5)
  else if jeq y NEGINF then
    (if jeq x JDouble.posInf then -PI * 0.25 else if jeq x NEGINF then -PI * 0.75 else -PI * 0.5)
  else if jeq x JDouble.posInf && (posOrPZ y || negOrNZ y) then
    (if posOrPZ y then 0 else NEGZERO)
  else if jeq x NEGINF && (posOrPZ y || negOrNZ y) then
    (if posOrPZ y then PI else -PI)
  else if jeq x 0 && (posOrPZ y || negOrNZ y) then
    (if posOrPZ y then PI * 0.5 else -PI * 0.5)
  else
    let r := y / x
    if r.isInf then atanP r 0 (jlt x 0) else
    let ra := highPart r
    let rb := r - ra
    let xa := highPart x
    let xb := x - xa
    let rb := rb + (y - ra * xa - ra * xb - rb * xa - rb * xb) / x
    let temp := ra + rb
    let rb := -(temp - ra - rb)
    let ra := temp
    let ra := if jeq ra 0 then copySignF 0 y else ra
    atanP ra rb (jlt x 0)

/-- 1 - x² as a double-double, and its square root split (asin and acos share it). -/
def rootPart (x : JDouble) : JDouble × JDouble × JDouble × JDouble × JDouble × JDouble :=
  let xa := hi30 x
  let xb := x - xa
  let ya := -(xa * xa)
  let yb := -(xa * xb * 2 + xb * xb)
  let za := 1 + ya
  let zb := -(za - 1 - ya)
  let temp := za + yb
  let zb := zb + -(temp - za - yb)
  let za := temp
  let y := JDouble.sqrt za
  let ya := hi30 y
  let yb := y - ya
  let yb := yb + (za - ya * ya - 2 * ya * yb - yb * yb) / (2 * y)
  (xa, xb, zb, y, ya, yb)

def asinF (x : JDouble) : JDouble :=
  if x.isNaN || jlt 1 x || jlt x (-1) then JDouble.nan
  else if jeq x 1 then PI / 2 else if jeq x (-1) then -PI / 2
  else if jeq x 0 then x
  else
    let (_, _, zb, y, ya, yb) := rootPart x
    let dx := zb / (2 * y)
    let r := x / y
    let ra := hi30 r
    let rb := r - ra
    let rb := rb + (x - ra * ya - ra * yb - rb * ya - rb * yb) / y
    let rb := rb + -x * dx / y / y
    let temp := ra + rb
    atanP temp (-(temp - ra - rb)) false

def acosF (x : JDouble) : JDouble :=
  if x.isNaN || jlt 1 x || jlt x (-1) then JDouble.nan
  else if jeq x (-1) then PI else if jeq x 1 then 0
  else if jeq x 0 then PI / 2
  else
    let (xa, xb, zb, y0, ya, yb) := rootPart x
    let yb := yb + zb / (2 * y0)
    let y := ya + yb
    let yb := -(y - ya - yb)
    let r := y / x
    if r.isInf then PI / 2 else
    let ra := highPart r
    let rb := r - ra
    let rb := rb + (y - ra * xa - ra * xb - rb * xa - rb * xb) / x
    let rb := rb + yb / x
    let temp := ra + rb
    atanP temp (-(temp - ra - rb)) (jlt x 0)

end Architect.Trig
