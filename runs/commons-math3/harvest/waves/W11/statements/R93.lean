/-
Root statement R93 (wave W11). getMode(): a list of the keys whose count is the largest, in the table's order; empty for an empty table (E1010). The table is left as it was. Left open: a table with a zero or negative count.
SKETCH: see Freq.lean.
-/
import JVM
import Architect.Freq

namespace Architect.Roots
open JVM Architect.Fraction Architect.Freq

def R93 : (Env → Program) → Prop := fun Q =>
  OnF "getMode" "()Ljava/util/List;" (fun P _ args rev t _ o => (t = [] ∨ AllPositive t) → Now P args rev t o ∧
    ∃ l h', o = .ret l h' ∧ Observes P h' l ⟨"java.util.List", "elements", "()"⟩
      (.keys ((t.filter (fun p => p.2 = (t.map (·.2)).foldl max 0)).map (·.1)))) Q

end Architect.Roots
