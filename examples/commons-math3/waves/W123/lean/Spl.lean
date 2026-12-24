/-
Shared definitions of the root statements R608–R609 (wave W123) for Commons Math's
`PolynomialSplineFunction` and `LinearInterpolator`: a spline read through its observers
getKnots and getPolynomials (`Sv`: the knots k[0] < ... < k[n] and, for each segment, the
coefficients of its PolynomialFunction as W120's Poly.lean reads them). The value at v is
segment j's polynomial at v - k[j], where j is the segment holding v (`segJ`, the Javadoc's
"largest knot point that is less than or equal to x", the last segment for v = k[n]); the
original finds the segment with Arrays.binarySearch, which orders -0.0 before 0.0 (`segC`).
Where the two differ (v and a knot are zeros of opposite signs) both values are allowed; where
the original finds no segment (v = -0.0, k[0] = 0.0) it throws ArrayIndexOutOfBoundsException,
which is allowed too, so a split may fix it. With a NaN knot (MathArrays.checkOrder lets NaN
neighbours through, and the binary search then has no order to rely on) the value is left open.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open), `Observes`, `DArr` and `ObjArr`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr
import Architect.Poly

namespace Architect.Spl
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Poly

def PSF : String := "org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction"
def PSFd : String := "Lorg/apache/commons/math3/analysis/polynomials/PolynomialSplineFunction;"
def LI : String := "org.apache.commons.math3.analysis.interpolation.LinearInterpolator"
def NONMONO : String := EX "NonMonotonicSequenceException"
def OUTRANGE : String := EX "OutOfRangeException"

/-- v is a PolynomialSplineFunction whose knots are ks and whose segment polynomials have
    the coefficients pss (one list per segment). -/
def Sv (P : Program) (h : Heap) (v : Value) (ks : List JDouble) (pss : List (List JDouble)) : Prop :=
  (∃ a h', Observes P h v ⟨PSF, "getKnots", "()[D"⟩ a ∧ DArr P h' a ks) ∧
  (∃ a h' ps, Observes P h v ⟨PSF, "getPolynomials", "()[" ++ PFd⟩ a ∧ ObjArr P h' a ps ∧
     ps.length = pss.length ∧ ∀ p ∈ ps.zip pss, Pv P h' p.1 p.2)

/-- Java's <= on doubles. -/
def sle (x y : JDouble) : Bool := dlt x y || deq x y

/-- The Javadoc's segment: the largest j with k[j] ≤ v (Java's ≤), at most n - 1. -/
def segJ (ks : List JDouble) (v : JDouble) : Nat :=
  min ((((List.range ks.length).filter (fun j => sle (ks.getD j 0) v)).getLast?).getD 0) (ks.length - 2)

/-- Double.compare's order: -0.0 before 0.0, otherwise numeric (NaN after everything). -/
def dcmpLe (x y : JDouble) : Bool := dlt x y || (deq x y && !(x.isZero && y.isZero && !x.isNeg && y.isNeg))

/-- The original's segment: the largest j with k[j] ≤ v in Double.compare's order, at most
    n - 1; none when there is none (v = -0.0 and k[0] = 0.0: the original then indexes
    segment -1 and throws ArrayIndexOutOfBoundsException, a bug the Javadoc does not allow). -/
def segC (ks : List JDouble) (v : JDouble) : Option Nat :=
  (((List.range ks.length).filter (fun j => dcmpLe (ks.getD j 0) v)).getLast?).map (fun j => min j (ks.length - 2))

def SEGOOB : String := "java.lang.ArrayIndexOutOfBoundsException"

/-- No knot is NaN. -/
def noNaN (ks : List JDouble) : Bool := ks.all (fun k => !k.isNaN)

/-- Inside the domain: neither v < k[0] nor v > k[n] (so also for NaN). -/
def inside (ks : List JDouble) (v : JDouble) : Bool := !(dlt v (ks.getD 0 0)) && !(dgt v (ks.getD (ks.length - 1) 0))

def segVal (ks : List JDouble) (pss : List (List JDouble)) (j : Nat) (v : JDouble) : JDouble :=
  horner (pss.getD j [0]) (v - ks.getD j 0)

/-- Strictly increasing (Java's <=, so NaN neighbours pass, as MathArrays.checkOrder). -/
def strictlyUp (xs : List JDouble) : Bool := (xs.zip xs.tail).all (fun p => !(sle p.2 p.1))

/-- LinearInterpolator's segment i: the trimmed polynomial y[i] + m·t with m = (y[i+1] - y[i]) / (x[i+1] - x[i]). -/
def lineC (xs ys : List JDouble) (i : Nat) : List JDouble :=
  trim [ys.getD i 0, (ys.getD (i + 1) 0 - ys.getD i 0) / (xs.getD (i + 1) 0 - xs.getD i 0)]

/-- Returns a fresh spline with knots ks and segment coefficients pss. -/
def RetS (P : Program) (args : List Value) (ks : List JDouble) (pss : List (List JDouble)) (o : Outcome) : Prop :=
  ∃ v h', o = .ret v h' ∧ v ∉ args ∧ Sv P h' v ks pss

/-- An instance entry m of PolynomialSplineFunction; the receiver keeps its knots and polynomials. -/
def OnS (m d : String) (spec : Program → Heap → List Value → List JDouble → List (List JDouble) → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨PSF, m, d⟩ (fun P args h o => (∀ w ks pss, w ∈ args → Sv P h w ks pss → Sv P o.heap w ks pss) ∧
    ∀ r ks pss rest, args = r :: rest → Sv P h r ks pss → spec P h args ks pss rest o)

end Architect.Spl
