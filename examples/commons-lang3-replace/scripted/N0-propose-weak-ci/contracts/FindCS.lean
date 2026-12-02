/- N1's contract: FindSpec for the case-sensitive policy, on Matcher.CASE_SENSITIVE. SKETCH. -/
import JVM
import Architect.Find

namespace Architect.N1
open JVM Architect.Replace Architect.Find

def contract : (Env → Program) → Prop := FindSpec .cs "CASE_SENSITIVE"

end Architect.N1
