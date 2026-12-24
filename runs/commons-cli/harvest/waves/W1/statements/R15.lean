/-
Root statement R15 (wave W1). TypeHandler: createValue dispatches on the type code's class
(String, Object, Number, Date, Class, File, FileInputStream, File[], URL) to the conversion it
names, and gives null for another type (E121); createNumber gives a Double when the text has a
'.', else a Long, and ParseException when it is not a number (E122); createDate and createFiles
always throw UnsupportedOperationException (E123); createURL gives the URL or ParseException,
createFile the File (E124). Every answer is the original's; createValue with a type outside
these is left open. Evidence: E121–E124. SKETCH: see Parse.lean.
-/
import JVM
import Architect.Parse

namespace Architect.Roots
open JVM Architect.Cli Architect.Parse

def R15 : (Env → Program) → Prop := fun Q =>
  ∀ e ∈ TypeHandlerConversions,
  Root e (fun _ h args o => (KnownTypeCode args → OriginalOutcome h args o) ∧
    (e.name = "createDate" ∨ e.name = "createFiles" → o.throwsExactly UOE) ∧
    (e.name = "createNumber" → (∃ v h', o = .ret v h') ∨ o.throwsExactly PE)) Q

end Architect.Roots
