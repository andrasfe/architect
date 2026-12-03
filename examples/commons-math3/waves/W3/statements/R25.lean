/-
Root statement R25 (wave W3). multiply(BigFraction | BigInteger | int | long): the exact product; NullArgumentException for a null argument (E207, E208).
SKETCH: see BigFrac.lean.
-/
import JVM
import Architect.BigFrac

namespace Architect.Roots
open JVM Architect.Fraction Architect.BigFrac

def R25 : (Env → Program) → Prop := Binary "multiply" (fun q x => some (q * x))

end Architect.Roots
