/-
N76's contract (DESIGN.md §3.8), under N75 (Beta, wave W62). One stateless class, `Betas`,
whose `logBeta p q` returns, bit for bit (as Double.equals), `logBetaF p q` of BetaFn.lean, and
whose `regularizedBeta x a b e m` has the outcome `regBetaF x a b e m`: its double, or exactly
MaxCountExceededException or ConvergenceException where the original throws them, wherever the
symmetry step settles (Settles). Nothing else is observable. The bits of a NaN result and the
exception messages are open.
SKETCH: see harvest/waves/W62/lean/BetaFn.lean.
-/
import JVM
import Architect.BetaFn

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Special Architect.BetaFn

def BETAS : String := "org.apache.commons.math3.special.Betas"

/-- A static method of Betas whose outcome is r. -/
def BGives (P : Program) (m d : String) (args : List Value) (r : Res) : Prop :=
  ∀ h, ∃ o, RunsEntry P ⟨BETAS, m, d⟩ args h o ∧ ResOut r o

def BetasAt : Program → Prop := fun P =>
  (∀ p q, BGives P "logBeta" "(DD)D" [.double p, .double q] (.val (logBetaF p q))) ∧
  (∀ x a b e m, Settles x a b e m →
    BGives P "regularizedBeta" "(DDDDI)D" [.double x, .double a, .double b, .double e, .int m] (regBetaF x a b e m))

/-- For every environment. -/
def BetasCC : (Env → Program) → Prop := fun Q => ∀ env, BetasAt (Q env)

end Architect.Contracts
