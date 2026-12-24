/-
Shared definitions of the root statements R606–R607 (wave W122) for Commons Math's
`UnivariateSolverUtils` (analysis.solvers): the interval and bracketing checks the
solvers share. A function argument is any UnivariateFunction, observed only through what
its value method returns (`FVal`); the cases use the PolynomialFunctions of W120.
Comparisons are Java's on doubles (Stats.lean: dlt, dgt; false when either side is NaN).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr

namespace Architect.Brk
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def USU : String := "org.apache.commons.math3.analysis.solvers.UnivariateSolverUtils"
def UFd : String := "Lorg/apache/commons/math3/analysis/UnivariateFunction;"
def NOBRACKET : String := EX "NoBracketingException"

/-- Calling f.value(x) in heap h returns y and leaves the heap as it was (a pure function). -/
def FVal (P : Program) (h : Heap) (f : Value) (x y : JDouble) : Prop :=
  f ≠ .null ∧ RunsEntry P ⟨"org.apache.commons.math3.analysis.UnivariateFunction", "value", "(D)D"⟩ [f, .double x] h (.ret (.double y) h)

/-- Java's >= and <= on doubles. -/
def dge (x y : JDouble) : Bool := dgt x y || deq x y
def dle (x y : JDouble) : Bool := dlt x y || deq x y

/-- isBracketing's test on the two values: (fLo ≥ 0 and fHi ≤ 0) or (fLo ≤ 0 and fHi ≥ 0). -/
def brackets (flo fhi : JDouble) : Bool := (dge flo 0 && dle fhi 0) || (dle flo 0 && dge fhi 0)

/-- verifyInterval's outcome: NumberIsTooLargeException (exactly) when lower ≥ upper, else a
    normal return (so also when either is NaN). -/
def IntervalOK (lower upper : JDouble) (o : Outcome) : Prop :=
  (dge lower upper = true → o.throwsExactly TOOLARGE) ∧ (dge lower upper = false → ∃ h', o = .ret .void h')

/-- A static entry m of UnivariateSolverUtils. -/
def StaticU (m d : String) (spec : Program → Heap → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨USU, m, d⟩ (fun P args h o => spec P h args o)

end Architect.Brk
