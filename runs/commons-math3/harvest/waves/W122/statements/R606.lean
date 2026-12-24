/-
Root statement R606 (wave W122). The value checks of UnivariateSolverUtils (E8201-E8204):
midpoint(a, b) is (a + b) · 0.5 bit for bit (Double.equals; any NaN for a NaN value);
isSequence(start, mid, end) is start < mid and mid < end (Java's <); verifyInterval(lower,
upper) throws NumberIsTooLargeException (exactly) when lower ≥ upper and returns otherwise,
so also when either is NaN; verifySequence(lower, initial, upper) is verifyInterval(lower,
initial), then verifyInterval(initial, upper).
SKETCH: see Brk.lean.
-/
import JVM
import Architect.Brk

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Brk

def R606 : (Env → Program) → Prop := fun Q =>
  StaticU "midpoint" "(DD)D" (fun P h args o => ∀ a b, args = [.double a, .double b] → RetD ((a + b) * JDouble.ofBits 0x3FE0000000000000) o) Q ∧
  StaticU "isSequence" "(DDD)Z" (fun P h args o => ∀ s m e, args = [.double s, .double m, .double e] → RetZ (dlt s m && dlt m e) o) Q ∧
  StaticU "verifyInterval" "(DD)V" (fun P h args o => ∀ l u, args = [.double l, .double u] → IntervalOK l u o) Q ∧
  StaticU "verifySequence" "(DDD)V" (fun P h args o => ∀ l i u, args = [.double l, .double i, .double u] →
    (dge l i = true → o.throwsExactly TOOLARGE) ∧ (dge l i = false → IntervalOK i u o)) Q

end Architect.Roots
