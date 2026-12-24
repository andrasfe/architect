/-
Root statement R16 (wave W1). TypeHandler.createClass gives the class with that name or
ParseException when there is none; createObject gives a new instance through the empty
constructor or ParseException (E125). Both use reflection on the class name, so their answers
are the original's. Evidence: E125. SKETCH: see Parse.lean.
-/
import JVM
import Architect.Parse

namespace Architect.Roots
open JVM Architect.Cli Architect.Parse

def R16 : (Env → Program) → Prop := fun Q =>
  Root ⟨TH, "createClass", "(" ++ STRd ++ ")Ljava/lang/Class;"⟩ (fun _ h args o =>
    OriginalOutcome h args o ∧ ((∃ v h', o = .ret v h') ∨ o.throwsExactly PE)) Q ∧
  Root ⟨TH, "createObject", "(" ++ STRd ++ ")Ljava/lang/Object;"⟩ (fun _ h args o =>
    OriginalOutcome h args o ∧ ((∃ v h', o = .ret v h') ∨ o.throwsExactly PE)) Q

end Architect.Roots
