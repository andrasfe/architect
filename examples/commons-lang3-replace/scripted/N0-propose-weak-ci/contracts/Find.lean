/-
FindSpec (DESIGN.md §10.4): the contract shape of N1 and N2. SKETCH, not elaborated (needs
jvm2lean #1, #2, #9); its digest is pinned when the split is frozen.
-/
import JVM
import Architect.Replace

namespace Architect.Find
open JVM Architect.Replace

/-- `find(t, p, from)` on the matcher `m` returns the first match at or after `from`, and
    leaves the heap exactly as it was (pure). Pre-state: whatever N0's glue can produce. -/
def FindSpec (pol : Policy) (recv : String) : (Env → Program) → Prop := fun Q =>
  ∀ env h, GlueInv Q env h → ∀ m t p (ts ps : List UInt16) (from : I32),
    StaticField (Q env) h "org.apache.commons.lang3.Matcher" recv m →
    S (Q env) h t ts → S (Q env) h p ps → ps ≠ [] → 0 ≤ from.toInt → from.toInt ≤ ts.length →
    ∃ r, FirstMatch (Q env) h pol ts ps from.toInt.toNat r ∧
      RunsEntry (Q env) ⟨"org.apache.commons.lang3.Matcher", "find", "(Ljava/lang/String;Ljava/lang/String;I)I"⟩
        [m, t, p, .int from] h (.returned (some (.int (encodeIndex r))) h)

/-- A weaker shape: `find` returns *some* match at or after `from` (or none if there is
    none), not necessarily the first. Enough for a caller that only asks "is there a match?",
    too weak for N0's replace loop, which skips everything before the returned index. -/
def FindSomeSpec (pol : Policy) (recv : String) : (Env → Program) → Prop := fun Q =>
  ∀ env h, GlueInv Q env h → ∀ m t p (ts ps : List UInt16) (from : I32),
    StaticField (Q env) h "org.apache.commons.lang3.Matcher" recv m →
    S (Q env) h t ts → S (Q env) h p ps → ps ≠ [] → 0 ≤ from.toInt → from.toInt ≤ ts.length →
    ∃ r, (r = none ↔ FirstMatch (Q env) h pol ts ps from.toInt.toNat none) ∧
         (∀ i, r = some i → from.toInt.toNat ≤ i ∧ MatchesAt (Q env) h pol ts ps i) ∧
      RunsEntry (Q env) ⟨"org.apache.commons.lang3.Matcher", "find", "(Ljava/lang/String;Ljava/lang/String;I)I"⟩
        [m, t, p, .int from] h (.returned (some (.int (encodeIndex r))) h)

end Architect.Find
