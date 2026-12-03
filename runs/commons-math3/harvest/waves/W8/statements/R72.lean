/-
Root statement R72 (wave W8). natural(n) returns the fresh array 0, 1, ..., n - 1; sequence(size, start, stride) the fresh array start, start + stride, ..., start + (size - 1) * stride; empty for size 0 (E720, E721). Left open: a negative size, start or stride (the Javadoc asks for natural numbers), and an entry that is not a 32-bit int (the Java code wraps around).
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def R72 : (Env → Program) → Prop := fun Q =>
  StaticA "natural" "(I)[I" (fun P h args o => ∀ n, args = [.int n] → 0 ≤ n → RetIA P h (seqL n 0 1) o) Q ∧
  StaticA "sequence" "(III)[I" (fun P h args o => ∀ n a d, args = [.int n, .int a, .int d] → 0 ≤ n →
    0 ≤ a → 0 ≤ d → (∀ x ∈ seqL n a d, I32 x) → RetIA P h (seqL n a d) o) Q

end Architect.Roots
