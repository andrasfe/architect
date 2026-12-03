/-
Root statement R71 (wave W8). copyOf(source) returns a fresh copy; copyOf(source, len) a fresh array of len entries, the source's first ones and zeros past its end; copyOfRange(source, from, to) a fresh array of to - from entries, source[from], ... and zeros past its end (E717, E718, E719). Left open: a null source, a negative len, and a range with from < 0, from > source.length or to < from (the Javadoc does not cover them).
SKETCH: see Arr.lean.
-/
import JVM
import Architect.Arr

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def R71 : (Env → Program) → Prop := fun Q =>
  StaticA "copyOf" "([D)[D" (fun P h args o => ∀ v xs, args = [v] → DArr P h v xs → RetDA P h args xs o) Q ∧
  StaticA "copyOf" "([DI)[D" (fun P h args o => ∀ v xs n, args = [v, .int n] → DArr P h v xs → 0 ≤ n →
    RetDA P h args (padTo xs n.toNat) o) Q ∧
  StaticA "copyOfRange" "([DII)[D" (fun P h args o => ∀ v xs a b, args = [v, .int a, .int b] → DArr P h v xs →
    0 ≤ a → a ≤ xs.length → a ≤ b → RetDA P h args (padTo (xs.drop a.toNat) (b - a).toNat) o) Q

end Architect.Roots
