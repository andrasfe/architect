/-
Contract of the child Brackets of UnivariateSolverUtils' split (wave W122, DESIGN.md §3.8),
with no state: `midpoint(a, b)` returns (a + b) · 0.5 (Double.equals; any NaN for a NaN
value); `sequence(s, m, e)` returns s < m and m < e; `ordered(l, u)` returns whether l ≥ u
is false (Java's comparisons); for a function f that is not null and whose values at lo and
hi are flo and fhi (Brk.lean: FVal), `at(f, x)` returns f's value at x and
`bracketing(f, lo, hi)` returns brackets flo fhi. Every method leaves the heap as it
was, so the glue may call the function again afterwards (verifyBracketing does). Nothing else.
SKETCH: see harvest/waves/W122/lean/Brk.lean.
-/
import JVM
import Architect.Brk

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Brk

def BRACKETS : String := "org.apache.commons.math3.analysis.solvers.Brackets"

/-- Returns a double equal to w (Double.equals) and leaves the heap h as it was. -/
def RetDh (h : Heap) (w : JDouble) (o : Outcome) : Prop := ∃ x, o = .ret (.double x) h ∧ sameD x w

/-- Returns the boolean b and leaves the heap h as it was. -/
def RetZh (h : Heap) (b : Bool) (o : Outcome) : Prop := o = .ret (.bool b) h

def Call (P : Program) (m d : String) (args : List Value) (spec : Heap → Outcome → Prop) : Prop :=
  ∀ h, ∃ o, RunsEntry P ⟨BRACKETS, m, d⟩ args h o ∧ spec h o

def BracketsAt : Program → Prop := fun P =>
  (∀ a b, Call P "midpoint" "(DD)D" [.double a, .double b] (fun h => RetDh h ((a + b) * JDouble.ofBits 0x3FE0000000000000))) ∧
  (∀ s m e, Call P "sequence" "(DDD)Z" [.double s, .double m, .double e] (fun h => RetZh h (dlt s m && dlt m e))) ∧
  (∀ l u, Call P "ordered" "(DD)Z" [.double l, .double u] (fun h => RetZh h !(dge l u))) ∧
  (∀ h f x y, FVal P h f x y → ∃ o, RunsEntry P ⟨BRACKETS, "at", "(" ++ UFd ++ "D)D"⟩ [f, .double x] h o ∧ RetDh h y o) ∧
  (∀ h f lo hi flo fhi, FVal P h f lo flo → FVal P h f hi fhi →
    ∃ o, RunsEntry P ⟨BRACKETS, "bracketing", "(" ++ UFd ++ "DD)Z"⟩ [f, .double lo, .double hi] h o ∧ RetZh h (brackets flo fhi) o)

/-- For every environment. -/
def BracketsC : (Env → Program) → Prop := fun Q => ∀ env, BracketsAt (Q env)

end Architect.Contracts
