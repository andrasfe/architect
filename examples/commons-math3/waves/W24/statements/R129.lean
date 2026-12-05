/-
Root statement R129 (wave W24). Kurtosis.evaluate(values) and evaluate(values, begin, length): NullArgumentException for a null array, NotPositiveException for a negative begin or length, NumberIsTooLargeException for a range past the end; otherwise the kurtosis of the values (of the range) as the original computes it (Kurt.lean: NaN for fewer than four values, else the class Javadoc's formula with Variance's one-pass mean and corrected variance, std = sqrt(v), and fourth powers through FastMath.pow) (E2301, E2302); the whole-array form may instead give the value of the increment path its inherited Javadoc describes (E2303: clear, increment on each value, getResult; Kurt.lean: incKurtL). Arrays are left as they were. Left open: a range end past Integer.MAX_VALUE, the bits of a NaN result, the receiver's state.
SKETCH: see Kurt.lean.
-/
import JVM
import Architect.Kurt

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.Kurt

def R129 : (Env → Program) → Prop := KurtRoot KURT

end Architect.Roots
