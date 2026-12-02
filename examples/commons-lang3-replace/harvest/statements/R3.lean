/-
Root statement R3 (DESIGN.md §10.2). replace with a limit, case-insensitive in the JDK's sense (E8).
Evidence: E6, E7, E8, E13. SKETCH: see Replace.lean.
-/
import JVM
import Architect.Replace

namespace Architect.Roots
open JVM Architect.Replace

def R3 : (Env → Program) → Prop :=
  ReplaceRoot ⟨"org.apache.commons.lang3.StringUtils", "replaceIgnoreCase", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/String;"⟩ .ci none

end Architect.Roots
