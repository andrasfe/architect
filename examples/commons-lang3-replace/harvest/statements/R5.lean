/-
Root statement R5 (DESIGN.md §10.2). replace the first occurrence, case-sensitive.
Evidence: E9, E10. SKETCH: see Replace.lean.
-/
import JVM
import Architect.Replace

namespace Architect.Roots
open JVM Architect.Replace

def R5 : (Env → Program) → Prop :=
  ReplaceRoot ⟨"org.apache.commons.lang3.StringUtils", "replaceOnce", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"⟩ .cs (some 1)

end Architect.Roots
