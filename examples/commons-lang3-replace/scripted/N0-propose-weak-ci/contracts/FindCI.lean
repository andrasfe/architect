/- N2's contract: FindSomeSpec (any match, not the first: too weak for N0's replace loop; the climb demo, README) for the case-insensitive policy (the JDK's, E8), on Matcher.IGNORE_CASE. SKETCH. -/
import JVM
import Architect.Find

namespace Architect.N2
open JVM Architect.Replace Architect.Find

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


def contract : (Env → Program) → Prop := FindSomeSpec .ci "IGNORE_CASE"

end Architect.N2
