/-
Shared definitions of the root statements R450 and R451 (wave W90) for Commons Math's
uniform distributions (package distribution): `UniformRealDistribution` on [l, u] and
`UniformIntegerDistribution` on {l, ..., u}. A distribution is read through its observers
getSupportLowerBound and getSupportUpperBound (`URv`, `UIv`), on a receiver whose class is
exactly the one named (`ClassIs`, as in W25's Sd.lean): the statements say nothing about
subclasses, which could override those observers.

Real: on a proper receiver (l, u and u - l finite) the original's double formulas are
pinned, with the Javadoc's values allowed too where the two differ: 0 for the density at u
(the constructor's Javadoc calls u exclusive) and NaN at NaN x, the infimum l or u of the
quantile at p = 0 or 1, the mean where l + u overflows, (u - l)² / 12 computed exactly and
rounded once (`varExact`) where (u - l)² overflows or falls below the smallest normal
double, and either boolean for isSupportUpperBoundInclusive, and for the lower flag where
the density 1 / (u - l) is infinite (its Javadoc: true iff the density there is finite). An
improper receiver (an infinite or NaN bound, or u - l overflowing) has no proper uniform
law, so its values are left open. The inverse cdf throws OutOfRangeException for p below 0
or above 1 on every receiver; NaN p has no quantile in the Javadoc, and either that throw
or NaN (the original) is allowed.

Integer: n = u - l + 1 is the number of values, counted exactly (`nU`, up to 2^32). The
counts n, x - l and l + u are taken exactly before the double arithmetic; the original's int arithmetic wraps
on a range of more than 2^31 - 1 values (or where l + u leaves int range), and its value is
allowed too there (`orig*`).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr

namespace Architect.Unif
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def URD : String := "org.apache.commons.math3.distribution.UniformRealDistribution"
def UID : String := "org.apache.commons.math3.distribution.UniformIntegerDistribution"
def OOR : String := "org.apache.commons.math3.exception.OutOfRangeException"

/-- The class name of the object v (v.getClass().getName()) is cls. -/
def ClassIs (P : Program) (h : Heap) (v : Value) (cls : String) : Prop :=
  ∃ c, Observes P h v ⟨"java.lang.Object", "getClass", "()Ljava/lang/Class;"⟩ c ∧
    ∃ s, Observes P h c ⟨"java.lang.Class", "getName", "()Ljava/lang/String;"⟩ s ∧ StrOf P h s cls

/-- v is a UniformRealDistribution with support bounds l and u. -/
def URv (P : Program) (h : Heap) (v : Value) (l u : JDouble) : Prop :=
  ClassIs P h v URD ∧
  Observes P h v ⟨URD, "getSupportLowerBound", "()D"⟩ (.double l) ∧
  Observes P h v ⟨URD, "getSupportUpperBound", "()D"⟩ (.double u)

/-- v is a UniformIntegerDistribution with support bounds l and u. -/
def UIv (P : Program) (h : Heap) (v : Value) (l u : Int) : Prop :=
  ClassIs P h v UID ∧
  Observes P h v ⟨UID, "getSupportLowerBound", "()I"⟩ (.int l) ∧
  Observes P h v ⟨UID, "getSupportUpperBound", "()I"⟩ (.int u)

def fin (x : JDouble) : Bool := x.isFinite
/-- Java's <= and == on doubles (false with a NaN). -/
def dle (x y : JDouble) : Bool := !x.isNaN && !y.isNaN && !dlt y x
def dEq (x y : JDouble) : Bool := dle x y && dle y x
/-- Java's int arithmetic: x reduced to [-2^31, 2^31). -/
def wrapI (x : Int) : Int := (x + 2147483648) % 4294967296 - 2147483648

/-- l, u and u - l are finite: a proper uniform law. -/
def Proper (l u : JDouble) : Bool := fin l && fin u && fin (u - l)

/-- Returns some double. -/
def AnyD (o : Outcome) : Prop := ∃ r h, o = .ret (.double r) h
/-- Returns some boolean. -/
def AnyZ (o : Outcome) : Prop := ∃ b h, o = .ret (.bool b) h
/-- Returns a double equal (as Double.equals) to w1 or to w2. -/
def RetD2 (w1 w2 : JDouble) (o : Outcome) : Prop := ∃ r h, o = .ret (.double r) h ∧ (sameD r w1 ∨ sameD r w2)
/-- (u - l)² / 12 computed exactly and rounded once to a double. -/
def varExact (l u : JDouble) : JDouble := JDouble.ofRat ((u.toRat - l.toRat) * (u.toRat - l.toRat) / 12)

def MINNORMAL : JDouble := JDouble.ofBits 0x0010000000000000

def densR (l u x : JDouble) : JDouble := if dlt x l || dlt u x then 0 else 1 / (u - l)
def cdfR (l u x : JDouble) : JDouble := if dle x l then 0 else if dle u x then 1 else (x - l) / (u - l)
def qR (l u p : JDouble) : JDouble := p * (u - l) + l
def half : JDouble := JDouble.ofBits 0x3FE0000000000000
def twelve : JDouble := JDouble.ofBits 0x4028000000000000

/-- An instance entry m of UniformRealDistribution on a receiver with bounds l and u. -/
def OnUR (m d : String) (spec : JDouble → JDouble → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨URD, m, d⟩ (fun P args h o => ∀ r rest l u, args = r :: rest → URv P h r l u → spec l u rest o)

/-- An instance entry m of UniformIntegerDistribution on a receiver with bounds l and u. -/
def OnUI (m d : String) (spec : Int → Int → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨UID, m, d⟩ (fun P args h o => ∀ r rest l u, args = r :: rest → UIv P h r l u → spec l u rest o)

/-- The number of values u - l + 1, exactly. -/
def nU (l u : Int) : Int := u - l + 1
/-- The double nearest the rational a / b (b > 0). -/
def dOf (a b : Int) : JDouble := JDouble.ofRat ((a : Rat) / b)

def probI (l u x : Int) : JDouble := if x < l ∨ u < x then 0 else dOf 1 (nU l u)
def origProbI (l u x : Int) : JDouble := if x < l ∨ u < x then 0 else 1 / JDouble.ofInt (wrapI (u - l + 1))
def cdfI (l u x : Int) : JDouble :=
  if x < l then 0 else if u < x then 1 else (JDouble.ofInt (x - l) + 1) / (JDouble.ofInt (u - l) + 1)
def origCdfI (l u x : Int) : JDouble :=
  if x < l then 0 else if u < x then 1 else (JDouble.ofInt (wrapI (x - l)) + 1) / (JDouble.ofInt (wrapI (u - l)) + 1)
def meanI (l u : Int) : JDouble := half * JDouble.ofInt (l + u)
def origMeanI (l u : Int) : JDouble := half * JDouble.ofInt (wrapI (l + u))
def varI (n : JDouble) : JDouble := (n * n - 1) / twelve

end Architect.Unif
