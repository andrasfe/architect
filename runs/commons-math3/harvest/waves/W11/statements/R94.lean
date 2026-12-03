/-
Root statement R94 (wave W11). merge(other): NullArgumentException for a null other, leaving the table as it was; otherwise each key of other, in other's order, is added with its count as incrementValue does: the table becomes the sum when every key compares, and MathIllegalArgumentException is thrown when one does not (E1011). other is left as it was. Left open: the receiver after a merge that throws, and a count past the long range.
SKETCH: see Freq.lean.
-/
import JVM
import Architect.Freq

namespace Architect.Roots
open JVM Architect.Fraction Architect.Freq

/-- Adding u's entries in order, or none when a key does not compare. -/
def mergeT (rev : Bool) : Table → Table → Option Table
  | t, [] => some t
  | t, p :: u => if Comparable rev p.1 t then mergeT rev (plus rev t p.1 p.2) u else none

def R94 : (Env → Program) → Prop := fun Q =>
  OnF "merge" ("(" ++ FQd ++ ")V") (fun P h args rev t rest o =>
    (rest = [.null] → o.throwsExactly NULLX ∧ Now P args rev t o) ∧
    (∀ x rv u, rest = [x] → Holds P h x rv u →
      (mergeT rev t u = none → o.throwsExactly MIAE) ∧
      (∀ w, mergeT rev t u = some w → (∀ p ∈ w, p.2 < 2^63 ∧ -2^63 ≤ p.2) → RetVoid o ∧ Now P args rev w o))) Q

end Architect.Roots
