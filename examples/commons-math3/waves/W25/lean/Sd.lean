/-
Shared definitions of the root statement R130 (wave W25) for `StandardDeviation.evaluate`
(stat.descriptive.moment): the square root (Java's Math.sqrt, correctly rounded; FastMath.sqrt
is Math.sqrt) of Variance's value on the same arguments (W12, R97: Stats.lean `varOf` around
the two-pass mean or a given mean, corrected or not by the receiver's isBiasCorrected).
Results compare as Double.equals (`RetD`), so a NaN's bits are open.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Mom

namespace Architect.Sd
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom

def SD : String := "org.apache.commons.math3.stat.descriptive.moment.StandardDeviation"

/-- The standard deviation of xs around m: sqrt of the variance (NaN for no values, 0 for one). -/
def sdOf (xs : List JDouble) (m : JDouble) (corrected : Bool) : JDouble :=
  JDouble.sqrt (varOf xs m corrected)

/-- The class name of the object v (v.getClass().getName()) is cls. -/
def ClassIs (P : Program) (h : Heap) (v : Value) (cls : String) : Prop :=
  ∃ c, Observes P h v ⟨"java.lang.Object", "getClass", "()Ljava/lang/Class;"⟩ c ∧
    ∃ s, Observes P h c ⟨"java.lang.Class", "getName", "()Ljava/lang/String;"⟩ s ∧ StrOf P h s cls

/-- An evaluate method of StandardDeviation on a receiver of exactly that class (a subclass
    could override isBiasCorrected, which the original's arithmetic does not consult) whose
    isBiasCorrected() is c. The argument arrays are left as they were; the receiver's state
    after the call is open (the Javadoc says it is unchanged; the original clears it). -/
def OnSd (d : String) (spec : Program → Heap → List Value → Bool → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨SD, "evaluate", d⟩ (fun P args h o => ∀ r rest c, args = r :: rest →
    ClassIs P h r SD → Observes P h r ⟨SD, "isBiasCorrected", "()Z"⟩ (.bool c) →
    spec P h rest c o ∧ Kept P h rest o)

end Architect.Sd
