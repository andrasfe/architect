/-
Shared definitions of the root statements R600–R603 (wave W120) for Commons Math's
`PolynomialFunction` (analysis.polynomials): a polynomial read through its observer
getCoefficients (`Pv`: the coefficients, constant term first), and the arithmetic on
coefficient lists bit for bit in IEEE double, as the original computes it: Horner's rule
from the highest coefficient (`horner`), sums and differences term by term, the product as
each coefficient's sum of products from 0.0 in increasing index of the receiver's factor,
the derivative as i · c[i] with i converted to double. A result polynomial is normalised as
the constructor does it (`trim`): trailing coefficients equal to 0 (as Java's ==, so -0.0
too) are dropped while more than one is left.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open), `Observes` and `DArr`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr

namespace Architect.Poly
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def PF : String := "org.apache.commons.math3.analysis.polynomials.PolynomialFunction"
def PFd : String := "Lorg/apache/commons/math3/analysis/polynomials/PolynomialFunction;"
def PAR : String := "org.apache.commons.math3.analysis.polynomials.PolynomialFunction$Parametric"
def UFd : String := "Lorg/apache/commons/math3/analysis/UnivariateFunction;"

/-- v is a PolynomialFunction whose observer getCoefficients returns an array holding cs
    (Double.equals element by element). -/
def Pv (P : Program) (h : Heap) (v : Value) (cs : List JDouble) : Prop :=
  ∃ a h', Observes P h v ⟨PF, "getCoefficients", "()[D"⟩ a ∧ DArr P h' a cs

/-- Returns a fresh PolynomialFunction with coefficients cs. -/
def RetP (P : Program) (args : List Value) (cs : List JDouble) (o : Outcome) : Prop :=
  ∃ v h', o = .ret v h' ∧ v ∉ args ∧ Pv P h' v cs

/-- The constructor's normalisation: drop trailing coefficients that == 0 while more than one
    is left. -/
def trim (cs : List JDouble) : List JDouble :=
  let keep := (cs.reverse.dropWhile (fun c => deq c 0)).reverse
  if cs = [] then [] else if keep = [] then cs.take 1 else keep

/-- Horner's rule: c[n-1], then r · x + c[j] for j = n-2 down to 0. -/
def horner (cs : List JDouble) (x : JDouble) : JDouble :=
  match cs.reverse with
  | [] => 0
  | c :: rest => rest.foldl (fun r cj => x * r + cj) c

/-- Term-by-term combination; the longer list's extra terms pass through `tail`. -/
def zipLong (f : JDouble → JDouble → JDouble) (tail : JDouble → JDouble) : List JDouble → List JDouble → List JDouble
  | [], ys => ys.map tail
  | xs, [] => xs
  | x :: xs, y :: ys => f x y :: zipLong f tail xs ys

def addC (xs ys : List JDouble) : List JDouble := trim (zipLong (· + ·) id xs ys)
def subC (xs ys : List JDouble) : List JDouble := trim (zipLong (· - ·) (fun y => -y) xs ys)
def negC (xs : List JDouble) : List JDouble := trim (xs.map (fun x => -x))

/-- Coefficient i of the product: 0.0 + xs[j]·ys[i-j] + ... for j from max(0, i+1-|ys|) to
    min(|xs|, i+1) - 1, left to right. -/
def mulAt (xs ys : List JDouble) (i : Nat) : JDouble :=
  ((List.range xs.length).filter (fun j => j ≤ i ∧ i - j < ys.length)).foldl
    (fun s j => s + xs.getD j 0 * ys.getD (i - j) 0) 0

def polyMulC (xs ys : List JDouble) : List JDouble :=
  trim ((List.range (xs.length + ys.length - 1)).map (mulAt xs ys))

/-- differentiate's coefficients: [0.0] for one coefficient, else i · c[i] for i = 1..n-1. -/
def derivRaw (cs : List JDouble) : List JDouble :=
  if cs.length = 1 then [0]
  else (List.range (cs.length - 1)).map (fun i => JDouble.ofNat (i + 1) * cs.getD (i + 1) 0)

/-- Parametric.gradient: 1.0, x, x·x, ... (each the previous times x), as many as parameters. -/
def gradC (x : JDouble) (n : Nat) : List JDouble :=
  ((List.range n).foldl (fun (acc : List JDouble × JDouble) _ => (acc.1 ++ [acc.2], acc.2 * x)) ([], 1)).1

/-- Arrays.hashCode on doubles (Double.hashCode: the int of doubleToLongBits xor its high
    half, NaN canonical), and PolynomialFunction.hashCode = 31 + that, in int arithmetic. -/
def hashD1 (d : JDouble) : Int :=
  let b := (if d.isNaN then 0x7ff8000000000000 else d.bits)
  wrap (b ^^^ (b >>> 32)).toNat
def hashC (cs : List JDouble) : Int := wrap (31 + cs.foldl (fun r d => wrap (31 * r + hashD1 d)) 1)

/-- Arrays.equals on doubles: same length and Double.equals element by element. -/
def eqC (xs ys : List JDouble) : Bool := xs.length = ys.length && (xs.zip ys).all (fun p => sameD p.1 p.2)

/-- s is what the JDK's Double.toString returns for x. -/
def DStr (P : Program) (x : JDouble) (s : String) : Prop :=
  ∀ h, ∃ v h', RunsEntry P ⟨"java.lang.Double", "toString", "(D)Ljava/lang/String;"⟩ [.double x] h (.ret v h') ∧ Str P h' v s

/-- A coefficient as toString writes it: Double.toString without a trailing ".0". -/
def coefStr (P : Program) (x : JDouble) (s : String) : Prop :=
  ∃ t, DStr P x t ∧ s = (if t.endsWith ".0" then (t.dropRight 2) else t)

/-- toString's text for cs, given the text ws[i] of each |c[i]| and t0 of c[0]: "0" for the
    zero constant; otherwise c[0] when it is not == 0, then each later nonzero term
    (NaN counts as nonzero) as " + " / " - " (or a leading "-" when nothing came before),
    the magnitude and a space unless |c[i]| - 1 == 0, then "x", and "^i" for i > 1. -/
def polyText (cs : List JDouble) (t0 : String) (ws : List String) : String :=
  if deq (cs.getD 0 0) 0 && cs.length = 1 then "0" else
  let first := if deq (cs.getD 0 0) 0 then "" else t0
  (List.range cs.length).foldl (fun s i =>
    let c := cs.getD i 0
    if i = 0 || deq c 0 then s else
      let sign := if s.isEmpty then (if dlt c 0 then "-" else "") else (if dlt c 0 then " - " else " + ")
      let mag := if deq (absD c - 1) 0 then "" else ws.getD i "" ++ " "
      s ++ sign ++ mag ++ "x" ++ (if i > 1 then "^" ++ toString i else "")) first

/-- The polynomials and arrays among the arguments are left as they were. -/
def PKept (P : Program) (h : Heap) (args : List Value) (o : Outcome) : Prop :=
  Kept P h args o ∧ ∀ w cs, w ∈ args → Pv P h w cs → Pv P o.heap w cs

/-- An instance entry m of PolynomialFunction on a receiver with coefficients cs. -/
def OnP (m d : String) (spec : Program → Heap → List Value → List JDouble → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨PF, m, d⟩ (fun P args h o => PKept P h args o ∧ ∀ r cs rest, args = r :: rest → Pv P h r cs → spec P h args cs rest o)

/-- A static entry m of PolynomialFunction. -/
def StaticP (m d : String) (spec : Program → Heap → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨PF, m, d⟩ (fun P args h o => PKept P h args o ∧ spec P h args o)

/-- An entry m of PolynomialFunction.Parametric (any receiver of that class). -/
def OnPar (m d : String) (spec : Program → Heap → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨PAR, m, d⟩ (fun P args h o => PKept P h args o ∧ ∀ r rest, args = r :: rest → r ≠ .null → spec P h rest o)

/-- The coefficient-array checks of evaluate and differentiate: NullArgumentException
    (exactly) for null, NoDataException (exactly) for an empty array, else spec. -/
def CoefArr (P : Program) (h : Heap) (v : Value) (spec : List JDouble → Outcome → Prop) (o : Outcome) : Prop :=
  (v = .null → o.throwsExactly NAE) ∧
  (DArr P h v [] → o.throwsExactly NODATA) ∧
  (∀ cs, DArr P h v cs → cs ≠ [] → spec cs o)

end Architect.Poly
