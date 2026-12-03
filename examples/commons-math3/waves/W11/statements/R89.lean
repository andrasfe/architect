/-
Root statement R89 (wave W11). getCount(v) for a Comparable, int, long or char v is v's count, 0 when v is absent or not comparable; getUniqueCount() is the number of keys; getSumFreq() the sum of the counts (E1004-E1006). The table is left as it was. Left open: a null key; getSumFreq on a table with a zero or negative count or a sum past the long range.
SKETCH: see Freq.lean.
-/
import JVM
import Architect.Freq

namespace Architect.Roots
open JVM Architect.Fraction Architect.Freq

def R89 : (Env → Program) → Prop := fun Q =>
  (∀ a ∈ Overloads, OnF "getCount" (a ++ "J") (fun P h args rev t rest o => ∀ v k, rest = [v] → KeyOf P h v k →
      Now P args rev t o ∧ RetJ (if Comparable rev k t then count rev t k else 0) o) Q) ∧
  OnF "getUniqueCount" "()I" (fun P _ args rev t _ o => Now P args rev t o ∧ RetInt t.length o) Q ∧
  OnF "getSumFreq" "()J" (fun P _ args rev t _ o => (t = [] ∨ Positive t) → Now P args rev t o ∧ RetJ (sumT t) o) Q

end Architect.Roots
