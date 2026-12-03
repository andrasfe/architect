/-
Root statement R90 (wave W11). getPct(v) for a Comparable, int, long or char v: NaN on an empty table, otherwise v's count over the sum, as doubles (0 when v is not comparable) (E1007). The table is left as it was. Left open: a null key, and a table with a zero or negative count or a sum past the long range.
SKETCH: see Freq.lean.
-/
import JVM
import Architect.Freq

namespace Architect.Roots
open JVM Architect.Fraction Architect.Freq

def R90 : (Env → Program) → Prop := fun Q =>
  ∀ a ∈ Overloads, OnF "getPct" (a ++ "D") (fun P h args rev t rest o => ∀ v k, rest = [v] → KeyOf P h v k →
    (t = [] → Now P args rev t o ∧ RetDbl JDouble.nan o) ∧
    (t ≠ [] → Positive t → Now P args rev t o ∧
      RetDbl (JDouble.ofInt (if Comparable rev k t then count rev t k else 0) / JDouble.ofInt (sumT t)) o)) Q

end Architect.Roots
