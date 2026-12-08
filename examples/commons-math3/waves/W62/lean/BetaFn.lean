/-
Shared definitions of the root statements R306-R307 (wave W62) for Commons Math 3.6.1's
`Beta` (logBeta, regularizedBeta), bit for bit in IEEE double, as the original computes them:
NSWC's DBETLN for log B(p, q) with its helpers DGSMLN (log Γ(a + b) for 1 ≤ a, b ≤ 2), DLGDIV
(log Γ(b) / Γ(a + b) for b ≥ 10) and DBCORR (Δ(p) + Δ(q) - Δ(p + q)) over Didonato and Morris's
Δ series; for a < 1 and b < 10 the original's own variant, log(Γ(a)·Γ(b) / Γ(a + b)) with
Gamma.gamma on (0, 20]; and the regularized beta function I(x, a, b) by ContinuedFraction's
modified Lentz loop with Beta's terms, after the symmetry I(x, a, b) = 1 - I(1 - x, b, a).
Gamma's logGamma, logGamma1p and invGamma1pm1 are wave W61's (Special.lean), FastMath's exp, log
and log1p wave W60's (Expo.lean).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.ExpoTables
import Architect.Expo
import Architect.Special

namespace Architect.BetaFn
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Special

def BETACLS : String := "org.apache.commons.math3.special.Beta"
/-- Not a class the original throws: the marker of a self-call chain longer than the fuel. -/
def DEEP : String := "deep"

/-- FastMath.min and max on doubles: NaN if either is NaN, -0.0 below +0.0. -/
def minF (a b : JDouble) : JDouble :=
  if jlt b a then b else if jlt a b then a else if !jeq a b then JDouble.nan
  else if a.bits = 0x8000000000000000 then a else b
def maxF (a b : JDouble) : JDouble :=
  if jlt b a then a else if jlt a b then b else if !jeq a b then JDouble.nan
  else if a.bits = 0x8000000000000000 then b else a

/-- FastMath.rint: floor, then round half to even. -/
def rintF (x : JDouble) : JDouble :=
  let y := floorF x
  let d := x - y
  if jlt 0.5 d then (if jeq y (-1) then JDouble.ofBits 0x8000000000000000 else y + 1)
  else if jlt d 0.5 then y
  else if JDouble.truncInt y % 2 = 0 then y else y + 1   -- (long) y: |y| < 2^52 here

/-- `(t, prod)` after `while (t > 2.5) { t -= 1; prod *= t; }`, at most `fuel` rounds. -/
def downLoop : Nat → JDouble → JDouble → JDouble × JDouble
  | 0, t, p => (t, p)
  | k + 1, t, p => if jlt 2.5 t then downLoop k (t - 1) (p * (t - 1)) else (t, p)

/-- `(t, prod)` after `while (t < -0.5) { t += 1; prod *= t; }`. -/
def upLoop : Nat → JDouble → JDouble → JDouble × JDouble
  | 0, t, p => (t, p)
  | k + 1, t, p => if jlt t (-0.5) then upLoop k (t + 1) (p * (t + 1)) else (t, p)

/-- Gamma.gamma(x) on the branch |x| ≤ 20 (all logBeta reaches: 0 < x < 11). -/
def gammaSmallF (x : JDouble) : JDouble :=
  if jeq x (rintF x) && jle x 0 then JDouble.nan
  else if jle 1 x then
    let (t, p) := downLoop 32 x 1
    p / (1 + invCore (t - 1))
  else
    let (t, p) := upLoop 32 x x
    1 / (p * (1 + invCore t))

/-- DGSMLN, log Γ(a + b) for 1 ≤ a, b ≤ 2. -/
def logGammaSumF (a b : JDouble) : JDouble :=
  let x := (a - 1) + (b - 1)
  if jle x 0.5 then logG1p (1 + x)
  else if jle x 1.5 then logG1p x + log1pF x
  else logG1p (x - 1) + logF (x * (1 + x))

/-- Δ's coefficients d_0 .. d_14. -/
def deltaC : List JDouble := [JDouble.ofBits 0x3FB5555555555555, JDouble.ofBits 0xBEFD208A5A912E32, JDouble.ofBits 0x3E754DED3DDAD442, JDouble.ofBits 0xBE0473C5082E3C68, JDouble.ofBits 0x3DA282A2CF083A98, JDouble.ofBits 0xBD4AFC9E6A43B60A, JDouble.ofBits 0x3CFCDE85BFE7AB89, JDouble.ofBits 0xBCB54B220ECA5A0C, JDouble.ofBits 0x3C74B6258B42EE9B, JDouble.ofBits 0xBC39AEE6E6F50AC9, JDouble.ofBits 0x3C03BEEDCF2F631E, JDouble.ofBits 0xBBD235CCB26CC64F, JDouble.ofBits 0x3BA2AC241095F5FF, JDouble.ofBits 0xBB71AF7D08780BCA, JDouble.ofBits 0x3B34B6F6D66E9EFA]

def HALF_LOG_TWO_PI : JDouble := JDouble.ofBits 0x3FED67F1C864BEB4   -- .9189385332046727

/-- s_0 = 1, s_i = 1 + (q + q² · s_{i-1}), i < 15. -/
def sList (q : JDouble) : List JDouble :=
  (List.range 14).foldl (fun acc _ => acc ++ [1 + (q + (q * q) * acc.getLast!)]) [1]

/-- Δ(b) - Δ(a + b) for 0 ≤ a ≤ b, b ≥ 10. -/
def dmdsF (a b : JDouble) : JDouble :=
  let h := a / b
  let p := h / (1 + h)
  let q := 1 / (1 + h)
  let s := sList q
  let sq := 10 / b
  let t := sq * sq
  let w := ((List.range 14).reverse).foldl (fun w i => t * w + deltaC.getD i 0 * s.getD i 0)
    (deltaC.getD 14 0 * s.getD 14 0)
  w * p / b

/-- DBCORR, Δ(p) + Δ(q) - Δ(p + q) for p, q ≥ 10. -/
def bcorrF (p q : JDouble) : JDouble :=
  let a := minF p q
  let b := maxF p q
  let sq := 10 / a
  let t := sq * sq
  let z := ((List.range 14).reverse).foldl (fun z i => t * z + deltaC.getD i 0) (deltaC.getD 14 0)
  z / a + dmdsF a b

/-- DLGDIV, log(Γ(b) / Γ(a + b)) for a ≥ 0, b ≥ 10. -/
def lgdivF (a b : JDouble) : JDouble :=
  let (d, w) := if jle a b then (b + (a - 0.5), dmdsF a b) else (a + (b - 0.5), dmdsF b a)
  let u := d * log1pF (a / b)
  let v := a * (logF b - 1)
  if jle u v then (w - u) - v else (w - v) - u

/-- `(ared, prod)` after `while (ared > 2) { ared -= 1; h = ared / b; prod *= h / (1 + h); }`. -/
def redA (b : JDouble) : Nat → JDouble → JDouble → JDouble × JDouble
  | 0, r, p => (r, p)
  | k + 1, r, p => if jlt 2 r then let r' := r - 1; let h := r' / b; redA b k r' (p * (h / (1 + h))) else (r, p)

/-- `(bred, prod)` after `while (bred > 2) { bred -= 1; prod *= bred / (a + bred); }`. -/
def redB (a : JDouble) : Nat → JDouble → JDouble → JDouble × JDouble
  | 0, r, p => (r, p)
  | k + 1, r, p => if jlt 2 r then let r' := r - 1; redB a k r' (p * (r' / (a + r'))) else (r, p)

/-- `(ared, prod)` after n rounds of `ared -= 1; prod *= ared / (1 + ared / b)`. -/
def redN (b : JDouble) : Nat → JDouble → JDouble → JDouble × JDouble
  | 0, r, p => (r, p)
  | k + 1, r, p => let r' := r - 1; redN b k r' (p * (r' / (1 + r' / b)))

/-- Beta.logBeta(p, q) (DBETLN). -/
def logBetaF (p q : JDouble) : JDouble :=
  if p.isNaN || q.isNaN || jle p 0 || jle q 0 then JDouble.nan else
  let a := minF p q
  let b := maxF p q
  if jle 10 a then
    let w := bcorrF a b
    let h := a / b
    let c := h / (1 + h)
    let u := -(a - 0.5) * logF c
    let v := b * log1pF h
    if jle u v then (((-0.5 * logF b + HALF_LOG_TWO_PI) + w) - u) - v
    else (((-0.5 * logF b + HALF_LOG_TWO_PI) + w) - v) - u
  else if jlt 2 a then
    if jlt 1000 b then
      let n := d2i (floorF (a - 1))
      let (ared, prod) := redN b n.toNat a 1
      (logF prod - i2d n * logF b) + (logGammaF ared + lgdivF ared b)
    else
      let (ared, prod1) := redA b 16 a 1
      if jlt b 10 then
        let (bred, prod2) := redB ared 16 b 1
        logF prod1 + logF prod2 + (logGammaF ared + (logGammaF bred - logGammaSumF ared bred))
      else logF prod1 + logGammaF ared + lgdivF ared b
  else if jle 1 a then
    if jlt 2 b then
      if jlt b 10 then
        let (bred, prod) := redB a 16 b 1
        logF prod + (logGammaF a + (logGammaF bred - logGammaSumF a bred))
      else logGammaF a + lgdivF a b
    else logGammaF a + logGammaF b - logGammaSumF a b
  else
    if jle 10 b then logGammaF a + lgdivF a b
    else logF (gammaSmallF a * gammaSmallF b / gammaSmallF (a + b))

/-- Beta's continued-fraction terms: a_n = 1; b_n for even n = 2m and odd n = 2m + 1. -/
def betaB (a b x : JDouble) (n : Int) : JDouble :=
  if n % 2 = 0 then
    let m := i2d n / 2
    (m * (b - m) * x) / ((a + (2 * m) - 1) * (a + (2 * m)))
  else
    let m := (i2d n - 1) / 2
    -((a + m) * (a + b + m) * x) / ((a + (2 * m)) * (a + (2 * m) + 1))

/-- ContinuedFraction.evaluate's loop with Beta's terms (as Special.lean's cfLoop for Q's). -/
def bLoop (a b x eps : JDouble) (maxIt : Int) : Nat → Int → JDouble → JDouble → JDouble → Res
  | 0, _, _, _, _ => .exc MCE
  | k + 1, n, hPrev, dPrev, cPrev =>
    if n ≥ maxIt then .exc MCE else
    let bn := betaB a b x n
    let d0 := 1 + bn * dPrev
    let d1 := if near d0 0 SMALL then SMALL else d0
    let c0 := 1 + bn / cPrev
    let c1 := if near c0 0 SMALL then SMALL else c0
    let dN := 1 / d1
    let delta := c1 * dN
    let hN := hPrev * delta
    if hN.isInf || hN.isNaN then .exc CE
    else if jlt (JDouble.abs (delta - 1)) eps then .val hN
    else bLoop a b x eps maxIt k (n + 1) hN dN c1

/-- Beta.regularizedBeta(x, a, b, epsilon, maxIterations), with `fuel` self-calls. -/
def regBetaN (eps : JDouble) (maxIt : Int) : Nat → JDouble → JDouble → JDouble → Res
  | 0, _, _, _ => .exc DEEP
  | k + 1, x, a, b =>
    if x.isNaN || a.isNaN || b.isNaN || jlt x 0 || jlt 1 x || jle a 0 || jle b 0 then .val JDouble.nan
    else if jlt ((a + 1) / (2 + b + a)) x && jle (1 - x) ((b + 1) / (2 + b + a)) then
      (regBetaN eps maxIt k (1 - x) b a).map (fun r => 1 - r)
    else
      (bLoop a b x eps maxIt maxIt.toNat 1 1 0 1).map (fun f =>
        expF ((a * logF x) + (b * log1pF (-x)) - logF a - logBetaF a b) * 1 / f)

def regBetaF (x a b eps : JDouble) (maxIt : Int) : Res := regBetaN eps maxIt 65 x a b

/-- Where the statements cover regularizedBeta: the symmetry step chains at most 64 times. It
    chains at most twice (a second step needs (2 + a) + b to round above (2 + b) + a, and a third
    would then contradict the second's condition), so this excludes nothing; it keeps the
    definition total. -/
def Settles (x a b eps : JDouble) (maxIt : Int) : Prop := regBetaF x a b eps maxIt ≠ .exc DEEP

def OnB (m d : String) (spec : List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨BETACLS, m, d⟩ (fun _ args _ o => spec args o)

end Architect.BetaFn
