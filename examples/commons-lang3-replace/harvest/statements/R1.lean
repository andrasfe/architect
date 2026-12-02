/-
Root statement R1 (DESIGN.md §10.2). replace with a limit, case-sensitive. Every negative max means no limit (E4).
Evidence: E1, E2, E3, E4, E5. SKETCH: see Replace.lean.
-/
import JVM
import Architect.Replace

namespace Architect.Roots
open JVM Architect.Replace

def R1 : (Env → Program) → Prop :=
  ReplaceRoot ⟨"org.apache.commons.lang3.StringUtils", "replace", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/String;"⟩ .cs none

end Architect.Roots
