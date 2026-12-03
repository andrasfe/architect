/-
Root statement R23 (wave W3). add(BigFraction | BigInteger | int | long): the exact sum in lowest terms; NullArgumentException for a null BigFraction or BigInteger (E202–E204).
SKETCH: see BigFrac.lean.
-/
import JVM
import Architect.BigFrac

namespace Architect.Roots
open JVM Architect.Fraction Architect.BigFrac

def R23 : (Env → Program) → Prop := Binary "add" (fun q x => some (q + x))

end Architect.Roots
