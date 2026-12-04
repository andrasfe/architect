/-
Root statement R109 (wave W17). Skewness.evaluate(values) and evaluate(values, begin, length): NullArgumentException for a null array, NotPositiveException for a negative begin or length, NumberIsTooLargeException for a range past the end; otherwise the skewness of the values (of the range) as the original computes it (Skew.lean: NaN for fewer than three values, else n / ((n - 1)(n - 2)) times the sum of the cubed deviations from the two-pass mean over v·sqrt(v), v the corrected two-pass variance) (E1601, E1602); the whole-array form may instead give the value of the increment path its inherited Javadoc describes (E1603: clear, increment on each value, getResult; Skew.lean: incSkewL). Arrays are left as they were. Left open: a range end past Integer.MAX_VALUE, the bits of a NaN result, the receiver's state.
SKETCH: see Skew.lean.
-/
import JVM
import Architect.Skew

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.Skew

def R109 : (Env → Program) → Prop := SkewRoot SKEW

end Architect.Roots
