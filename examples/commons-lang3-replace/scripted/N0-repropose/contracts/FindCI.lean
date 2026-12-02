/- N5's contract: FindSpec for the case-insensitive policy (the JDK's, E8), on Matcher.IGNORE_CASE. SKETCH. -/
import JVM
import Architect.Find

namespace Architect.N5
open JVM Architect.Replace Architect.Find

def contract : (Env → Program) → Prop := FindSpec .ci "IGNORE_CASE"

end Architect.N5
