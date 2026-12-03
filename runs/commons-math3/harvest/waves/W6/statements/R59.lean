/-
Root statement R59 (wave W6). append(d): a fresh vector of the elements followed by d (E521); getEntry(i): the element at i, OutOfRangeException when i is not an index (E522).
SKETCH: see Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def R59 : (Env → Program) → Prop := fun Q =>
  OnV "append" ("(D)" ++ RVd) (fun P h args xs rest o => ∀ d, rest = [.double d] → RetFresh P h args (xs ++ [d]) o) Q ∧
  OnV "getEntry" "(I)D" (fun P h args xs rest o => ∀ i, rest = [.int i] → VKept P h args o ∧
    (i < 0 ∨ i ≥ xs.length → o.throwsExactly OUTX) ∧ (∀ hi : 0 ≤ i ∧ i < xs.length, RetD (xs.get ⟨i.toNat, by omega⟩) o)) Q

end Architect.Roots
