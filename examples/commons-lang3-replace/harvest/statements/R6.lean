/-
Root statement R6 (DESIGN.md §10.2). replace the first occurrence, case-insensitive.
Evidence: E8, E11, E12. SKETCH: see Replace.lean.
-/
import JVM
import Architect.Replace

namespace Architect.Roots
open JVM Architect.Replace

def R6 : (Env → Program) → Prop :=
  ReplaceRoot ⟨"org.apache.commons.lang3.StringUtils", "replaceOnceIgnoreCase", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"⟩ .ci (some 1)

end Architect.Roots
