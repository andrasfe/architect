/-
Shared definitions of the root statement R452 (wave W91): the numerical mean and variance,
the support bounds and the support flags of seven continuous laws of Commons Math's
package distribution: Normal, Exponential, Laplace, Logistic, Gumbel, Cauchy and Levy.
Each receiver is read through its parameter observers (`LawV`: a location m and a scale s;
an Exponential has only its mean m), on a receiver whose class is exactly the one named
(`ClassIs`, as in W25's Sd.lean).

Two values of the original are not those of the law its Javadoc names, so both are allowed:
the Logistic variance, which the original computes as π²/3 · (1 / s²) while the law's is
π²/3 · s² (`logVarOrig`, `logVarLaw`); and the Gumbel mean, which the original computes
with π / (2e) as "an approximation of Euler's constant" while the law's uses Euler's constant
γ = 0.5772156649015329 (`gumMeanOrig`, `gumMeanLaw`). The inclusive flags follow the
Javadoc of RealDistribution (true iff the bound is finite and the density there finite);
where the original and that rule could differ (Exponential's lower bound where 1 / m is not
finite) either boolean is allowed. A Levy receiver whose scale is not positive and finite
(its constructor checks nothing) has no law: its mean and variance may be +∞ (the original)
or NaN (the Javadoc's "NaN if it is not defined"), its lower bound m or NaN.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr

namespace Architect.Laws
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def PKG : String := "org.apache.commons.math3.distribution."

/-- The class name of the object v (v.getClass().getName()) is cls. -/
def ClassIs (P : Program) (h : Heap) (v : Value) (cls : String) : Prop :=
  ∃ c, Observes P h v ⟨"java.lang.Object", "getClass", "()Ljava/lang/Class;"⟩ c ∧
    ∃ s, Observes P h c ⟨"java.lang.Class", "getName", "()Ljava/lang/String;"⟩ s ∧ StrOf P h s cls

/-- The seven laws. -/
inductive Law | normal | exponential | laplace | logistic | gumbel | cauchy | levy

def Law.cls : Law → String
  | .normal => PKG ++ "NormalDistribution" | .exponential => PKG ++ "ExponentialDistribution"
  | .laplace => PKG ++ "LaplaceDistribution" | .logistic => PKG ++ "LogisticDistribution"
  | .gumbel => PKG ++ "GumbelDistribution" | .cauchy => PKG ++ "CauchyDistribution"
  | .levy => PKG ++ "LevyDistribution"

/-- v is a receiver of law k with location (or mean) m and scale s. -/
def LawV (P : Program) (h : Heap) (k : Law) (v : Value) (m s : JDouble) : Prop :=
  ClassIs P h v k.cls ∧
  match k with
  | .normal => Observes P h v ⟨k.cls, "getMean", "()D"⟩ (.double m) ∧
               Observes P h v ⟨k.cls, "getStandardDeviation", "()D"⟩ (.double s)
  | .exponential => Observes P h v ⟨k.cls, "getMean", "()D"⟩ (.double m) ∧ s = 0
  | .cauchy => Observes P h v ⟨k.cls, "getMedian", "()D"⟩ (.double m) ∧
               Observes P h v ⟨k.cls, "getScale", "()D"⟩ (.double s)
  | _ => Observes P h v ⟨k.cls, "getLocation", "()D"⟩ (.double m) ∧
         Observes P h v ⟨k.cls, "getScale", "()D"⟩ (.double s)

def INF : JDouble := JDouble.ofBits 0x7FF0000000000000
def NINF : JDouble := JDouble.ofBits 0xFFF0000000000000
def PI : JDouble := JDouble.ofBits 0x400921FB54442D18
def E : JDouble := JDouble.ofBits 0x4005BF0A8B145769
def PI2 : JDouble := PI * PI
def two : JDouble := JDouble.ofBits 0x4000000000000000
def three : JDouble := JDouble.ofBits 0x4008000000000000
def six : JDouble := JDouble.ofBits 0x4018000000000000
def GAMMA : JDouble := JDouble.ofBits 0x3FE2788CFC6FB619

def logVarOrig (s : JDouble) : JDouble := (PI2 / three) * (1 / (s * s))
def logVarLaw (s : JDouble) : JDouble := (PI2 / three) * (s * s)
def gumMeanOrig (m s : JDouble) : JDouble := m + PI / (two * E) * s
def gumMeanLaw (m s : JDouble) : JDouble := m + GAMMA * s

/-- A Levy law exists for a positive finite scale only (its constructor checks nothing). -/
def levyProper (c : JDouble) : Bool := dlt 0 c && c.isFinite

/-- Returns a double equal (as Double.equals) to w1 or to w2. -/
def RetD2 (w1 w2 : JDouble) (o : Outcome) : Prop := ∃ r h, o = .ret (.double r) h ∧ (sameD r w1 ∨ sameD r w2)
/-- Returns some boolean. -/
def AnyZ (o : Outcome) : Prop := ∃ b h, o = .ret (.bool b) h

/-- The mean of law k. -/
def MeanOK (k : Law) (m s : JDouble) (o : Outcome) : Prop :=
  match k with
  | .gumbel => RetD2 (gumMeanOrig m s) (gumMeanLaw m s) o
  | .cauchy => RetD JDouble.nan o
  | .levy => if levyProper s then RetD INF o else RetD2 INF JDouble.nan o
  | _ => RetD m o

/-- The variance of law k. -/
def VarOK (k : Law) (m s : JDouble) (o : Outcome) : Prop :=
  match k with
  | .normal => RetD (s * s) o
  | .exponential => RetD (m * m) o
  | .laplace => RetD (two * s * s) o
  | .logistic => RetD2 (logVarOrig s) (logVarLaw s) o
  | .gumbel => RetD (PI2 / six * (s * s)) o
  | .cauchy => RetD JDouble.nan o
  | .levy => if levyProper s then RetD INF o else RetD2 INF JDouble.nan o

def lowerOf (k : Law) (m : JDouble) : JDouble :=
  match k with
  | .exponential => JDouble.ofBits 0
  | .levy => m
  | _ => NINF

/-- The lower support bound: lowerOf, or for a Levy receiver without a law also NaN (the
    Javadoc: inverseCumulativeProbability(0), which is NaN there). -/
def LowerOK (k : Law) (m s : JDouble) (o : Outcome) : Prop :=
  match k with
  | .levy => if levyProper s then RetD m o else RetD2 m JDouble.nan o
  | _ => RetD (lowerOf k m) o

/-- Exponential's density 1 / m at its lower bound 0 is finite (m positive with a finite
    reciprocal, or +inf). -/
def expDensFinite (m : JDouble) : Bool := (dlt 0 m && (1 / m).isFinite) || m.bits = INF.bits

def LowerInclOK (k : Law) (m : JDouble) (o : Outcome) : Prop :=
  match k with
  | .exponential => if expDensFinite m then RetZ true o else AnyZ o
  | _ => RetZ false o

/-- An instance entry m of law k's class on a receiver with parameters m and s. -/
def OnLaw (k : Law) (name d : String) (spec : JDouble → JDouble → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨k.cls, name, d⟩ (fun P args h o => ∀ r m s, args = [r] → LawV P h k r m s → spec m s o)

end Architect.Laws
