/-
Shared definitions of the root statements R303-R305 (wave W61) for Commons Math 3.6.1's
`Gamma` (logGamma, logGamma1p, invGamma1pm1, the regularized gamma functions P and Q,
digamma, trigamma, lanczos) and `Erf` (erf, erfc, erf of two values, erfInv, erfcInv), bit
for bit in IEEE double, as the original computes them: the NSWC polynomials of DGAM1 and
DGMLN1, the Lanczos sum, the series of P and the continued fraction of Q (ContinuedFraction's
modified Lentz loop), Bernardo's recurrences for digamma and trigamma, Giles's polynomials for
erfInv; every exp, log and log1p is FastMath's, as wave W60 pins it (Expo.lean: expF, logF,
log1pF). The Javadoc names these algorithms (E5011-E5026); none promises an accuracy that the
roots could state instead, so the doubles are pinned.

A computation may throw: `Res` is a double or the class of the exception the original throws
(MaxCountExceededException when an iteration bound is reached, ConvergenceException when the
continued fraction becomes infinite or NaN, NumberIsTooSmallException/NumberIsTooLargeException
outside [-0.5, 1.5] for invGamma1pm1 and logGamma1p).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.ExpoTables
import Architect.Expo

namespace Architect.Special
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo

def GAMMACLS : String := "org.apache.commons.math3.special.Gamma"
def ERFCLS : String := "org.apache.commons.math3.special.Erf"
def MCE : String := "org.apache.commons.math3.exception.MaxCountExceededException"
def CE : String := "org.apache.commons.math3.exception.ConvergenceException"
def NTS : String := "org.apache.commons.math3.exception.NumberIsTooSmallException"
def NTL : String := "org.apache.commons.math3.exception.NumberIsTooLargeException"

/-- A double, or the class of the exception thrown. -/
inductive Res where
  | val (d : JDouble)
  | exc (cls : String)

def Res.map (f : JDouble → JDouble) : Res → Res
  | .val d => .val (f d)
  | .exc c => .exc c

/-- Two results combined left to right: the first exception wins, as in Java's evaluation order. -/
def Res.map2 (f : JDouble → JDouble → JDouble) : Res → Res → Res
  | .val a, .val b => .val (f a b)
  | .exc c, _ => .exc c
  | .val _, .exc c => .exc c

/-- The outcome is r: its double (as Double.equals), or exactly its exception class. -/
def ResOut (r : Res) (o : Outcome) : Prop :=
  match r with
  | .val d => RetD d o
  | .exc c => o.throwsExactly c

/-- `c_k + t·acc` from the highest coefficient down (the original's Horner steps). -/
def hornerT (t start : JDouble) (cs : List JDouble) : JDouble := cs.foldl (fun acc c => c + t * acc) start

/-- FastMath.floor. -/
def floorF (x : JDouble) : JDouble :=
  if x.isNaN then x
  else if jle (JDouble.ofBits 0x4330000000000000) x || jle x (JDouble.ofBits 0xC330000000000000) then x
  else
    let y0 := JDouble.truncInt x
    let y := if jlt x 0 && !jeq (JDouble.ofInt y0) x then y0 - 1 else y0
    if y = 0 then x * JDouble.ofInt y else JDouble.ofInt y

/-! Lanczos -/

/-- LANCZOS[0 .. 14]. -/
def lanczosC : List JDouble := [JDouble.ofBits 0x3FEFFFFFFFFFFFE6, JDouble.ofBits 0x404C93FF87C1ACCE, JDouble.ofBits 0xC04DCC89F7058930, JDouble.ofBits 0x402C45AEA23D22A1, JDouble.ofBits 0xBFDF7B841625BFE4, JDouble.ofBits 0x3F01D2AF4786183A, JDouble.ofBits 0x3F08644BB7C5E3BD, JDouble.ofBits 0xBF19C9CC9DE574B7, JDouble.ofBits 0x3F24B8939ED4E66D, JDouble.ofBits 0xBF2B8F4DCD2ABE36, JDouble.ofBits 0x3F2C801018E9E826, JDouble.ofBits 0xBF258999C9952640, JDouble.ofBits 0x3F1621360B773D55, JDouble.ofBits 0xBEFB768CB5D1E206, JDouble.ofBits 0x3ECEF40A04FC9810]

def LANCZOS_G : JDouble := JDouble.ofBits 0x4012F80000000000   -- 607 / 128

/-- Gamma.lanczos(x): Σ LANCZOS[i] / (x + i) for i = 14 down to 1, then + LANCZOS[0]. -/
def lanczosF (x : JDouble) : JDouble :=
  ((List.range 14).reverse.map (· + 1)).foldl (fun s i => s + lanczosC.getD i 0 / (x + i2d i)) 0 + lanczosC.getD 0 0

/-- 0.5 · log(2π) with FastMath's log and FastMath.PI (the double nearest π). -/
def HALF_LOG_2_PI : JDouble := 0.5 * logF (2 * JDouble.ofBits 0x400921FB54442D18)

/-! invGamma1pm1 and logGamma1p (NSWC DGAM1, DGMLN1) -/

/-- 1/Γ(1 + x) - 1 for -0.5 ≤ x ≤ 1.5, as the original computes it. -/
def invCore (x : JDouble) : JDouble :=
  let t := if jle x 0.5 then x else (x - 0.5) - 0.5
  let cs := [JDouble.ofBits 0x3EB302509DBC0DE3, JDouble.ofBits 0xBEB4FAD41FC34FBB, JDouble.ofBits 0xBEF51CE8AF47EABE, JDouble.ofBits 0x3F20C8A78CD9F9D2, JDouble.ofBits 0xBF2C364FE6F1563D, JDouble.ofBits 0xBF5317112CE3A2A8, JDouble.ofBits 0x3F7D919C527F60B2, JDouble.ofBits 0xBF83B4AF28483E21, JDouble.ofBits 0xBFA59AF103C34092, JDouble.ofBits 0x3FC5512320B43FBE, JDouble.ofBits 0xBFA5815E8FA27048, JDouble.ofBits 0xBFE4FCF4026AFA2E]
  if jlt t 0 then
    let a := JDouble.ofBits 0x3E3A44B7BA22D629 + t * JDouble.ofBits 0x3E3AD4FCF5652545
    let b := 1 + t * hornerT t (JDouble.ofBits 0x3DEAE78BD35EE299) [JDouble.ofBits 0xBE70508208B5F26A, JDouble.ofBits 0x3EB0A75D3EFC42A1, JDouble.ofBits 0xBEDAF8A5F604F376, JDouble.ofBits 0xBEE1DB05F5257BE9, JDouble.ofBits 0x3F402F82C4280285, JDouble.ofBits 0x3F9B4269DA358438, JDouble.ofBits 0x3FCA0FE7F2C55EC3]
    let c := JDouble.ofBits 0xBFDB0EE6072093CE + t * hornerT t (JDouble.ofBits 0xBE8B9986666C225D + t * (a / b)) cs
    if jlt 0.5 x then t * c / x else x * ((c + 0.5) + 0.5)
  else
    let p := hornerT t (JDouble.ofBits 0x3CF38FBFC319A348) [JDouble.ofBits 0xBD41959672293D67, JDouble.ofBits 0x3D7BAB6905535CF6, JDouble.ofBits 0x3DC9C4254475C671, JDouble.ofBits 0x3E076F13E0A00EE8, JDouble.ofBits 0x3E3D837C4F99AF89, JDouble.ofBits 0x3E3A44B7BA22D629]
    let q := 1 + t * hornerT t (JDouble.ofBits 0x3F31A50BE16F20F5) [JDouble.ofBits 0x3F744D9CF2512520, JDouble.ofBits 0x3FABFA0DAA0EFC58, JDouble.ofBits 0x3FD39086686B07D0]
    let c := JDouble.ofBits 0x3FE2788CFC6FB619 + t * hornerT t (JDouble.ofBits 0xBE8B9986666C225D + (p / q) * t) cs
    if jlt 0.5 x then (t / x) * ((c - 0.5) - 0.5) else x * c

/-- Gamma.invGamma1pm1(x). -/
def invGamma1pm1F (x : JDouble) : Res :=
  if jlt x (-0.5) then .exc NTS else if jlt 1.5 x then .exc NTL else .val (invCore x)

/-- log Γ(1 + x) without the range checks: -log1p(invGamma1pm1(x)). -/
def logG1p (x : JDouble) : JDouble := -(log1pF (invCore x))

/-- Gamma.logGamma1p(x). -/
def logGamma1pF (x : JDouble) : Res :=
  if jlt x (-0.5) then .exc NTS else if jlt 1.5 x then .exc NTL else .val (logG1p x)

/-! logGamma -/

/-- Gamma.logGamma(x): NaN for NaN or x ≤ 0; NSWC DGAMLN up to 8; the Lanczos form above. -/
def logGammaF (x : JDouble) : JDouble :=
  if x.isNaN || jle x 0 then JDouble.nan
  else if jlt x 0.5 then logG1p x - logF x
  else if jle x 2.5 then logG1p ((x - 0.5) - 0.5)
  else if jle x 8 then
    let n := d2i (floorF (x - 1.5))
    let prod := (List.range n.toNat).foldl (fun p i => p * (x - i2d (i + 1))) 1
    logG1p (x - i2d (n + 1)) + logF prod
  else
    let sum := lanczosF x
    let tmp := x + LANCZOS_G + 0.5
    ((x + 0.5) * logF tmp) - tmp + HALF_LOG_2_PI + logF (sum / x)

/-! The regularized gamma functions -/

/-- Precision.equals(x, y, 1): at most one double apart (raw bits; the two zeros adjacent);
    false for NaN. -/
def within1 (x y : JDouble) : Bool :=
  let xi : Int := x.bits.toNat - (if x.bits >>> 63 = 1 then 2 ^ 64 else 0)
  let yi : Int := y.bits.toNat - (if y.bits >>> 63 = 1 then 2 ^ 64 else 0)
  let eq :=
    if (x.bits ^^^ y.bits) >>> 63 = 0 then (xi - yi).natAbs ≤ 1
    else
      let (dp, dm) := if xi < yi then (yi, xi + 2 ^ 63) else (xi, yi + 2 ^ 63)
      if dp > 1 then false else dm ≤ 1 - dp
  eq && !x.isNaN && !y.isNaN

/-- ContinuedFraction's zero test: Precision.equals(x, y, 1) or |y - x| ≤ eps. -/
def near (x y eps : JDouble) : Bool := within1 x y || jle (JDouble.abs (y - x)) eps

def SMALL : JDouble := JDouble.ofBits 0x358DEE7A4AD4B81F   -- 1e-50

/-- P's series from the state (n, a_n, sum), at most `fuel` more terms: while |a_n / sum| > eps,
    n < maxIterations and sum < +∞, add the next term a_n · x / (a + n). -/
def pLoop (a x eps : JDouble) (maxIt : Int) : Nat → JDouble × JDouble × JDouble → JDouble × JDouble × JDouble
  | 0, s => s
  | k + 1, (n, an, sum) =>
    if jlt eps (JDouble.abs (an / sum)) && jlt n (i2d maxIt) && jlt sum JDouble.posInf then
      let n' := n + 1
      let an' := an * (x / (a + n'))
      pLoop a x eps maxIt k (n', an', sum + an')
    else (n, an, sum)

/-- The series branch of regularizedGammaP (0 < x < a + 1). -/
def pSeries (a x eps : JDouble) (maxIt : Int) : Res :=
  let (n, _, sum) := pLoop a x eps maxIt maxIt.toNat (0, 1 / a, 1 / a)
  if jle (i2d maxIt) n then .exc MCE
  else if sum.isInf then .val 1
  else .val (expF (-x + (a * logF x) - logGammaF a) * sum)

/-- ContinuedFraction.evaluate's loop for Q's terms a_n = (2n + 1) - a + x, b_n = n(a - n), from
    n with (hPrev, dPrev, cPrev), at most `fuel` more steps: the value, or the exception. -/
def cfLoop (a x eps : JDouble) (maxIt : Int) : Nat → Int → JDouble → JDouble → JDouble → Res
  | 0, _, _, _, _ => .exc MCE
  | k + 1, n, hPrev, dPrev, cPrev =>
    if n ≥ maxIt then .exc MCE else
    let an := ((2 * i2d n) + 1) - a + x
    let bn := i2d n * (a - i2d n)
    let d0 := an + bn * dPrev
    let d1 := if near d0 0 SMALL then SMALL else d0
    let c0 := an + bn / cPrev
    let c1 := if near c0 0 SMALL then SMALL else c0
    let dN := 1 / d1
    let delta := c1 * dN
    let hN := hPrev * delta
    if hN.isInf || hN.isNaN then .exc CE
    else if jlt (JDouble.abs (delta - 1)) eps then .val hN
    else cfLoop a x eps maxIt k (n + 1) hN dN c1

/-- The continued-fraction branch of regularizedGammaQ (x ≥ a + 1). -/
def qFraction (a x eps : JDouble) (maxIt : Int) : Res :=
  let h0 := ((2 * 0) + 1) - a + x
  let h := if near h0 0 SMALL then SMALL else h0
  (cfLoop a x eps maxIt maxIt.toNat 1 h 0 h).map (fun r => expF (-x + (a * logF x) - logGammaF a) * (1 / r))

/-- Gamma.regularizedGammaP(a, x, epsilon, maxIterations). -/
def gammaPF (a x eps : JDouble) (maxIt : Int) : Res :=
  if a.isNaN || x.isNaN || jle a 0 || jlt x 0 then .val JDouble.nan
  else if jeq x 0 then .val 0
  else if jle (a + 1) x then (qFraction a x eps maxIt).map (fun q => 1 - q)
  else pSeries a x eps maxIt

/-- Gamma.regularizedGammaQ(a, x, epsilon, maxIterations). -/
def gammaQF (a x eps : JDouble) (maxIt : Int) : Res :=
  if a.isNaN || x.isNaN || jle a 0 || jlt x 0 then .val JDouble.nan
  else if jeq x 0 then .val 1
  else if jlt x (a + 1) then (pSeries a x eps maxIt).map (fun p => 1 - p)
  else qFraction a x eps maxIt

/-- The two-argument forms' epsilon, 10e-15 as Java reads it, and Integer.MAX_VALUE. -/
def DEFAULT_EPS : JDouble := JDouble.ofBits 0x3D06849B86A12B9B
def MAXINT : Int := 2147483647

/-! digamma, trigamma (Bernardo AS 103), by recurrence up to x ≥ 49 -/

def GAMMA_E : JDouble := JDouble.ofBits 0x3FE2788CFC6FB619   -- 0.577215664901532860606512090082
def S_LIMIT : JDouble := JDouble.ofBits 0x3EE4F8B588E368F1     -- 1e-5

/-- Gamma.digamma(x), with `fuel` recursions (each adds 1 to x; x ≥ -100000 needs at most 100050). -/
def digammaN : Nat → JDouble → JDouble
  | 0, _ => JDouble.nan
  | k + 1, x =>
    if x.isNaN || x.isInf then x
    else if jlt 0 x && jle x S_LIMIT then -GAMMA_E - 1 / x
    else if jle 49 x then
      let inv := 1 / (x * x)
      logF x - 0.5 / x - inv * ((1 : JDouble) / 12 + inv * ((1 : JDouble) / 120 - inv / 252))
    else digammaN k (x + 1) - 1 / x

/-- Gamma.trigamma(x), the same way. -/
def trigammaN : Nat → JDouble → JDouble
  | 0, _ => JDouble.nan
  | k + 1, x =>
    if x.isNaN || x.isInf then x
    else if jlt 0 x && jle x S_LIMIT then 1 / (x * x)
    else if jle 49 x then
      let inv := 1 / (x * x)
      1 / x + inv / 2 + inv / x * ((1 : JDouble) / 6 - inv * ((1 : JDouble) / 30 + inv / 42))
    else trigammaN k (x + 1) + 1 / (x * x)

def digammaF (x : JDouble) : JDouble := digammaN 100100 x
def trigammaF (x : JDouble) : JDouble := trigammaN 100100 x

/-- Where the statements cover digamma and trigamma: NaN, an infinity, or x ≥ -5000. Below, the
    original's recursion (one call per unit up to 49) can run out of stack: how deep it gets
    depends on the stack size and on whether the JIT has compiled it (about -7800 interpreted on
    a 1 MB stack; with 8 MB, -69000 interpreted, about -150000 compiled by C2). -/
def DigammaDomain (x : JDouble) : Bool := x.isNaN || x.isInf || jle (-5000) x

/-! Erf -/

def X_CRIT : JDouble := JDouble.ofBits 0x3FDE861FBB24C007   -- 0.4769362762044697
def EPS15 : JDouble := JDouble.ofBits 0x3CD203AF9EE75616     -- 1.0e-15

/-- Erf.erf(x): ±1 beyond 40, else ±P(1/2, x²). -/
def erfF (x : JDouble) : Res :=
  if jlt 40 (JDouble.abs x) then .val (if jlt 0 x then 1 else -1)
  else (gammaPF 0.5 (x * x) EPS15 10000).map (fun r => if jlt x 0 then -r else r)

/-- Erf.erfc(x): 0 or 2 beyond 40, else Q(1/2, x²), or 2 - Q for x < 0. -/
def erfcF (x : JDouble) : Res :=
  if jlt 40 (JDouble.abs x) then .val (if jlt 0 x then 0 else 2)
  else (gammaQF 0.5 (x * x) EPS15 10000).map (fun r => if jlt x 0 then 2 - r else r)

/-- Erf.erf(x1, x2) for x1 ≤ x2 (not x1 > x2), choosing erf or erfc around X_CRIT. -/
def erf2Ordered (x1 x2 : JDouble) : Res :=
  if jlt x1 (-X_CRIT) then
    (if jlt x2 0 then (erfcF (-x2)).map2 (· - ·) (erfcF (-x1)) else (erfF x2).map2 (· - ·) (erfF x1))
  else if jlt X_CRIT x2 && jlt 0 x1 then (erfcF x1).map2 (· - ·) (erfcF x2)
  else (erfF x2).map2 (· - ·) (erfF x1)

/-- Erf.erf(x1, x2): -erf(x2, x1) when x1 > x2. -/
def erf2F (x1 x2 : JDouble) : Res :=
  if jlt x2 x1 then (erf2Ordered x2 x1).map (fun r => -r) else erf2Ordered x1 x2

def erfInvP1 : List JDouble := [
  JDouble.ofBits 0xBBB135D2E746E627,  -- -3.6444120640178196996e-21
  JDouble.ofBits 0xBC08DDF93324D327,  -- -1.685059138182016589e-19
  JDouble.ofBits 0x3C37B83EEF0B7C9F,  -- 1.2858480715256400167e-18
  JDouble.ofBits 0x3C69BA72CD589B91,  -- 1.115787767802518096e-17
  JDouble.ofBits 0xBCA33689090A6B96,  -- -1.333171662854620906e-16
  JDouble.ofBits 0x3C782E11898132E0,  -- 2.0972767875968561637e-17
  JDouble.ofBits 0x3CFDE4ACFD9E26BA,  -- 6.6376381343583238325e-15
  JDouble.ofBits 0xBD26D33EED66C487,  -- -4.0545662729752068639e-14
  JDouble.ofBits 0xBD36F2167040D8E2,  -- -8.1519341976054721522e-14
  JDouble.ofBits 0x3D872A22C2D77E20,  -- 2.6335093153082322977e-12
  JDouble.ofBits 0xBDAC8859C4E5C0AF,  -- -1.2975133253453532498e-11
  JDouble.ofBits 0xBDCDC583D118A561,  -- -5.4154120542946279317e-11
  JDouble.ofBits 0x3E120F47CCF46B3C,  -- 1.051212273321532285e-09
  JDouble.ofBits 0xBE31A9E38DC84D60,  -- -4.1126339803469836976e-09
  JDouble.ofBits 0xBE5F36CD6D3D46A9,  -- -2.9070369957882005086e-08
  JDouble.ofBits 0x3E9C6B4F5D03B787,  -- 4.2347877827932403518e-07
  JDouble.ofBits 0xBEB6E8A5434AE8A2,  -- -1.3654692000834678645e-06
  JDouble.ofBits 0xBEED1D1F7B8736F6,  -- -1.3882523362786468719e-05
  JDouble.ofBits 0x3F2879C2A212F024,  -- 0.0001867342080340571352
  JDouble.ofBits 0xBF4845769484FCA8,  -- -0.00074070253416626697512
  JDouble.ofBits 0xBF78B6C33114F909,  -- -0.0060336708714301490533
  JDouble.ofBits 0x3FCEBD80D9B13E28,  -- 0.24015818242558961693
  JDouble.ofBits 0x3FFA755E7C99AE86]  -- 1.6536545626831027356

def erfInvP2 : List JDouble := [
  JDouble.ofBits 0x3E23040F87DBD932,  -- 2.2137376921775787049e-09
  JDouble.ofBits 0x3E785CBE52878635,  -- 9.0756561938885390979e-08
  JDouble.ofBits 0xBE92777453DD3955,  -- -2.7517406297064545428e-07
  JDouble.ofBits 0x3E5395ABCD554C6C,  -- 1.8239629214389227755e-08
  JDouble.ofBits 0x3EB936388A3790AD,  -- 1.5027403968909827627e-06
  JDouble.ofBits 0xBED0D5DB812B5083,  -- -4.013867526981545969e-06
  JDouble.ofBits 0x3EC8860CD5D652F6,  -- 2.9234449089955446044e-06
  JDouble.ofBits 0x3EEA29A0CACDFB23,  -- 1.2475304481671778723e-05
  JDouble.ofBits 0xBF08CEF1F80281F2,  -- -4.7318229009055733981e-05
  JDouble.ofBits 0x3F11E684D0B9188A,  -- 6.8284851459573175448e-05
  JDouble.ofBits 0x3EF932CD54C8A222,  -- 2.4031110387097893999e-05
  JDouble.ofBits 0xBF37448A89EF8AA3,  -- -0.0003550375203628474796
  JDouble.ofBits 0x3F4F3CC55AD40C25,  -- 0.00095328937973738049703
  JDouble.ofBits 0xBF5BA924132F38B1,  -- -0.0016882755560235047313
  JDouble.ofBits 0x3F6468EECA533CF8,  -- 0.0024914420961078508066
  JDouble.ofBits 0xBF6EBADABB891BBD,  -- -0.0037512085075692412107
  JDouble.ofBits 0x3F75FFCFE5B76AFC,  -- 0.005370914553590063617
  JDouble.ofBits 0x3FF0158A6D641D39,  -- 1.0052589676941592334
  JDouble.ofBits 0x4008ABCC380D5A48]  -- 3.0838856104922207635

def erfInvP3 : List JDouble := [
  JDouble.ofBits 0xBDBDCEC3A7785389,  -- -2.7109920616438573243e-11
  JDouble.ofBits 0xBDF18FEEC0E38727,  -- -2.5556418169965252055e-10
  JDouble.ofBits 0x3E19E6BF2DDA45E3,  -- 1.5076572693500548083e-09
  JDouble.ofBits 0xBE30468FB24E2F5F,  -- -3.7894654401267369937e-09
  JDouble.ofBits 0x3E405AC6A8FBA182,  -- 7.6157012080783393804e-09
  JDouble.ofBits 0xBE50102E495FB9C0,  -- -1.4960026627149240478e-08
  JDouble.ofBits 0x3E5F4C20E1334AF8,  -- 2.9147953450901080826e-08
  JDouble.ofBits 0xBE722D220FDF9C3E,  -- -6.7711997758452339498e-08
  JDouble.ofBits 0x3E8EBC8BB824CB54,  -- 2.2900482228026654717e-07
  JDouble.ofBits 0xBEB0A8D40EA372CC,  -- -9.9298272942317002539e-07
  JDouble.ofBits 0x3ED2FBD29D093D2B,  -- 4.5260625972231537039e-06
  JDouble.ofBits 0xBEF4A3497E1E0FAC,  -- -1.9681778105531670567e-05
  JDouble.ofBits 0x3F13EBF4EB00938F,  -- 7.5995277030017761139e-05
  JDouble.ofBits 0xBF2C2F36A8FC5D53,  -- -0.00021503011930044477347
  JDouble.ofBits 0xBF222EA5DF04047C,  -- -0.00013871931833623122026
  JDouble.ofBits 0x3FF02A30D1FBA0DC,  -- 1.0103004648645343977
  JDouble.ofBits 0x4013664DDD1AD7FB]  -- 4.8499064014085844221

/-- Erf.erfInv(x) (Giles): w = -log((1 - x)(1 + x)), one of three polynomials by w, +∞ for an
    infinite w, times x. -/
def erfInvF (x : JDouble) : JDouble :=
  let w := -(logF ((1 - x) * (1 + x)))
  let poly (cs : List JDouble) (v : JDouble) : JDouble :=
    match cs with
    | [] => 0
    | c0 :: rest => rest.foldl (fun p c => c + p * v) c0
  let p :=
    if jlt w 6.25 then poly erfInvP1 (w - 3.125)
    else if jlt w 16 then poly erfInvP2 (JDouble.sqrt w - 3.25)
    else if !w.isInf then poly erfInvP3 (JDouble.sqrt w - 5)
    else JDouble.posInf
  p * x

/-- Erf.erfcInv(x) = erfInv(1 - x). -/
def erfcInvF (x : JDouble) : JDouble := erfInvF (1 - x)

/-! The roots' shape -/

def OnG (cls m d : String) (spec : List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨cls, m, d⟩ (fun _ args _ o => spec args o)

/-- Where the original throws ConvergenceException (undocumented: its Javadoc names only
    MaxCountExceededException), that or any double in [0, 1]. -/
def ResOrUnit (r : Res) (o : Outcome) : Prop :=
  match r with
  | .exc c => if c = CE then o.throwsExactly CE ∨ ∃ d h, o = .ret (.double d) h ∧ jle 0 d ∧ jle d 1 else o.throwsExactly c
  | .val d => RetD d o

end Architect.Special
