/-
Root statement R85 (wave W10). pow(int k, long e) and pow(long k, long e) (deprecated): NotPositiveException for e < 0, otherwise k^e when it fits in an int (a long) (E902, E904). Left open: a power that does not fit (these versions document no overflow check; the code wraps around).
SKETCH: see Powers.lean.
-/
import JVM
import Architect.Powers

namespace Architect.Roots
open JVM Architect.Fraction Architect.Checked Architect.Powers

def R85 : (Env → Program) → Prop := fun Q =>
  StaticU "pow" "(IJ)I" (fun args o => ∀ k e, args = [.int k, .long e] →
    NonNeg e (fun o => IntRange (k ^ e.toNat) → ∃ h, o = .ret (.int (k ^ e.toNat)) h) o) Q ∧
  StaticU "pow" "(JJ)J" (fun args o => ∀ k e, args = [.long k, .long e] →
    NonNeg e (fun o => LongRange (k ^ e.toNat) → ∃ h, o = .ret (.long (k ^ e.toNat)) h) o) Q

end Architect.Roots
