/-
Root statement R4 (DESIGN.md §10.2). replace all, case-insensitive.
Evidence: E6, E7, E8, E13. SKETCH: see Replace.lean.
-/
import JVM
import Architect.Replace

namespace Architect.Roots
open JVM Architect.Replace

def R4 : (Env → Program) → Prop :=
  ReplaceRoot ⟨"org.apache.commons.lang3.StringUtils", "replaceIgnoreCase", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"⟩ .ci (some (-1))

end Architect.Roots
