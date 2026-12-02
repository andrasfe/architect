/-
Root statement R2 (DESIGN.md §10.2). replace all, case-sensitive.
Evidence: E1, E2, E5. SKETCH: see Replace.lean.
-/
import JVM
import Architect.Replace

namespace Architect.Roots
open JVM Architect.Replace

def R2 : (Env → Program) → Prop :=
  ReplaceRoot ⟨"org.apache.commons.lang3.StringUtils", "replace", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"⟩ .cs (some (-1))

end Architect.Roots
