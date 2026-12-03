/-
Root statement R63 (wave W7). getEntry(r, c): the entry; setEntry(r, c, d), addToEntry(r, c, d), multiplyEntry(r, c, d): that entry becomes d, x[r][c] + d, x[r][c] * d and no other changes; each OutOfRangeException when r, then c, is outside the matrix (E606-E609).
SKETCH: see Mat.lean.
-/
import JVM
import Architect.Mat

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mat

def Write (m : String) (f : JDouble → JDouble → JDouble) : (Env → Program) → Prop :=
  OnM m "(IID)V" (fun P h args x rest o => ∀ r c d, rest = [.int r, .int c, .double d] →
    (o.threw → MKept P h args o) ∧ Indexed x r c (fun r c o => ∃ h', o = .ret .void h' ∧
      Mv P h' args.head! (x.set r ((x.getD r []).set c (f (at x r c) d)))) o)

def R63 : (Env → Program) → Prop := fun Q =>
  OnM "getEntry" "(II)D" (fun P h args x rest o => ∀ r c, rest = [.int r, .int c] →
    MKept P h args o ∧ Indexed x r c (fun r c o => RetD (at x r c) o) o) Q ∧
  Write "setEntry" (fun _ d => d) Q ∧ Write "addToEntry" (· + ·) Q ∧ Write "multiplyEntry" (· * ·) Q

end Architect.Roots
