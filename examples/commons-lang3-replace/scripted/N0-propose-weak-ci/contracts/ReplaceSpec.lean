/-
N3's contract, ReplaceSpec (DESIGN.md §10.4). Higher-order: it is stated for ANY matcher
object that satisfies FindSpec for some policy, not for N1 and N2 only. That is what keeps
N3 independent of its siblings. SKETCH, not elaborated (needs jvm2lean #1, #2, #9).
-/
import JVM
import Architect.Find

namespace Architect.N3
open JVM Architect.Replace Architect.Find

def contract : (Env → Program) → Prop := fun Q =>
  ∀ env h pol mobj, GlueInv Q env h → SatisfiesFind Q env pol mobj →
  ∀ t p r ts ps rs (m : I32), S (Q env) h t ts → S (Q env) h p ps → S (Q env) h r rs →
    ps ≠ [] → m ≠ 0 → ¬ FirstMatch (Q env) h pol ts ps 0 none →
    ∃ a h' out, RunsEntry (Q env)
        ⟨"org.apache.commons.lang3.Replacer", "replace",
         "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILorg/apache/commons/lang3/Matcher;)Ljava/lang/String;"⟩
        [t, p, r, .int m, mobj] h (.returned (some (.ref (.addr a))) h') ∧
      fresh h a ∧ S (Q env) h' (.ref (.addr a)) out ∧ Rep (Q env) h pol ts ps rs m.toInt 0 out ∧
      FrameEmpty Q env h h' [t, p, r]

end Architect.N3
