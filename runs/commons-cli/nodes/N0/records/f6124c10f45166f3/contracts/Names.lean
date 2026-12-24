/-
N1's contract (DESIGN.md §3.8), under N0 (the option model): the naming rules.
`valid(s)` holds exactly when s satisfies `ValidName` (null passes; one character must be a
Java identifier part, '?' or '@'; several must all be Java identifier parts). `strip(s)` is
`strip s` of Cli.lean for a non-null s (at most two leading hyphens dropped) and null for null.
`matching(c, n)`, for a collection c of distinct non-null names in its iteration order and a
non-null name n, is [n] when n is one of them and otherwise the names of c that start with n,
in order. Nothing changes the collection.
SKETCH: see harvest/lean/Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Contracts
open JVM Architect.Cli

def NAMES : String := "org.apache.commons.cli.Names"

def NamesAt : Program → Prop := fun P => ∀ h,
  (∀ s, ∃ o, RunsEntry P ⟨NAMES, "valid", "(" ++ STRd ++ ")Z"⟩ [Jopt s] h o ∧ ∃ h', o = .ret (.bool (decide (ValidName s))) h') ∧
  (∀ s, ∃ o, RunsEntry P ⟨NAMES, "strip", "(" ++ STRd ++ ")" ++ STRd⟩ [Jopt s] h o ∧
     ∃ h', o = .ret (Jopt (s.map strip)) h') ∧
  (∀ cv c n, JStrCollection P h cv c → c.Nodup → ∃ o, RunsEntry P ⟨NAMES, "matching", "(Ljava/util/Collection;" ++ STRd ++ ")Ljava/util/List;"⟩ [cv, Jstr n] h o ∧
     ∃ h' r, o = .ret r h' ∧ JStrCollection P h' cv c ∧
       JStrList P h' r (if n ∈ c then [n] else c.filter (·.startsWith n)))

/-- For every environment. -/
def NamesC : (Env → Program) → Prop := fun Q => ∀ env, NamesAt (Q env)

end Architect.Contracts
