/- N2's contract: FindSomeSpec (any match, not the first: too weak for N0's replace loop; the climb demo, README) for the case-insensitive policy (the JDK's, E8), on Matcher.IGNORE_CASE. SKETCH. -/
import JVM
import Architect.Find

namespace Architect.N2
open JVM Architect.Replace Architect.Find

def contract : (Env → Program) → Prop := FindSomeSpec .ci "IGNORE_CASE"

end Architect.N2
