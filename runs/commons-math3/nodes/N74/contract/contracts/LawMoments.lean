/-
N74's contract (DESIGN.md §3.8), under N73 (moments and support of seven continuous laws,
wave W91), on any doubles, bit for bit (as Double.equals): `LawMoments.square(x)` is x · x;
`laplaceVariance(b)` is 2 · b · b; `logisticVariance(s)` is logVarLaw s; `gumbelMean(m, b)`
is gumMeanLaw m b; `gumbelVariance(b)` is π²/6 · (b · b) (Laws.lean). Nothing else.
SKETCH: see harvest/waves/W91/lean/Laws.lean.
-/
import JVM
import Architect.Laws

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Laws

def LAWMOMENTS : String := "org.apache.commons.math3.distribution.LawMoments"

def D1 (n : String) (f : JDouble → JDouble) : Program → Prop := fun P =>
  ∀ h x, ∃ o, RunsEntry P ⟨LAWMOMENTS, n, "(D)D"⟩ [.double x] h o ∧ RetD (f x) o

def LawMomentsAt : Program → Prop := fun P =>
  D1 "square" (fun x => x * x) P ∧
  D1 "laplaceVariance" (fun b => two * b * b) P ∧
  D1 "logisticVariance" logVarLaw P ∧
  (∀ h m b, ∃ o, RunsEntry P ⟨LAWMOMENTS, "gumbelMean", "(DD)D"⟩ [.double m, .double b] h o ∧ RetD (gumMeanLaw m b) o) ∧
  D1 "gumbelVariance" (fun b => PI2 / six * (b * b)) P

/-- For every environment. -/
def LawMomentsC : (Env → Program) → Prop := fun Q => ∀ env, LawMomentsAt (Q env)

end Architect.Contracts
