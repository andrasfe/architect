/-
N60's contract (DESIGN.md §3.8), under N59 (MathArrays.verifyValues, wave W29): for a
double[] w holding ws and a slice [b, b + l) inside it, `Weights.firstProblem(w, b, l)`
returns the index of the first weight of the slice that is NaN, infinite or negative; if
there is none, b + l when no weight of the slice is positive, and -1 otherwise. The array is
left as it was. Nothing else.
SKETCH: see harvest/waves/W29/statements/R134.lean (vvBad).
-/
import JVM
import Architect.Arr

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def WEIGHTS : String := "org.apache.commons.math3.util.Weights"

def wBad (w : JDouble) : Bool := w.isNaN || !w.isFinite || dlt w 0

def wProblem (ws : List JDouble) (b l : Nat) : Int :=
  let sl := (ws.drop b).take l
  match sl.findIdx? wBad with
  | some k => b + k
  | none => if sl.any (fun w => dgt w 0) then -1 else b + l

def WeightsAt : Program → Prop := fun P =>
  ∀ h v ws b l, DArr P h v ws → 0 ≤ b → 0 ≤ l → b + l ≤ ws.length →
    ∃ o, RunsEntry P ⟨WEIGHTS, "firstProblem", "([DII)I"⟩ [v, .int b, .int l] h o ∧ Kept P h [v] o ∧
      ∃ h', o = .ret (.int (wProblem ws b.toNat l.toNat)) h'

/-- For every environment. -/
def WeightsC : (Env → Program) → Prop := fun Q => ∀ env, WeightsAt (Q env)

end Architect.Contracts
