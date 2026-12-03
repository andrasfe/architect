/-
Root statement R24 (wave W3). subtract(BigFraction | BigInteger | int | long): the exact difference; NullArgumentException for a null argument (E205, E206).
SKETCH: see BigFrac.lean.
-/
import JVM
import Architect.BigFrac

namespace Architect.Roots
open JVM Architect.Fraction Architect.BigFrac

def R24 : (Env → Program) → Prop := Binary "subtract" (fun q x => some (q - x))

end Architect.Roots
