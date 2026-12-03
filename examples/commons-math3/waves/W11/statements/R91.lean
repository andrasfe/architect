/-
Root statement R91 (wave W11). getCumFreq(v) for a Comparable, int, long or char v: the counts of the keys at or before v in the table's order, 0 on an empty table or when v is not comparable (E1008). The table is left as it was. Left open: a null key, and a table with a zero or negative count or a sum past the long range.
SKETCH: see Freq.lean.
-/
import JVM
import Architect.Freq

namespace Architect.Roots
open JVM Architect.Fraction Architect.Freq

def R91 : (Env → Program) → Prop := fun Q =>
  ∀ a ∈ Overloads, OnF "getCumFreq" (a ++ "J") (fun P h args rev t rest o => ∀ v k, rest = [v] → KeyOf P h v k →
    (t = [] ∨ Positive t) → Now P args rev t o ∧ RetJ (if Comparable rev k t then cum rev t k else 0) o) Q

end Architect.Roots
