/-
Root statement R100 (wave W13). Sum.evaluate(values, weights) and evaluate(values, weights, begin, length): NullArgumentException for a null array, DimensionMismatchException for arrays of two lengths, MathIllegalArgumentException for a NaN, infinite or negative weight in a nonempty range or no positive one, otherwise the weighted sum Σ values[i]·weights[i] from 0, left to right (E1203, E1204). An invalid range throws a MathIllegalArgumentException (the class or NotPositiveException or NumberIsTooLargeException) where the original's scan of the weights stays inside the array. Arrays are left as they were. Left open: an invalid range where that scan reads past the array (ArrayIndexOutOfBoundsException in the original), an empty range (the range form's Javadoc says 0, the whole-array form's NaN; the original throws), a null values array in the whole-array form (NullPointerException in the original), and the receiver's state.
SKETCH: see Sums.lean.
-/
import JVM
import Architect.Sums

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums

def R100 : (Env → Program) → Prop := fun Q =>
  OnSum SUM "([D[D)D" (fun P h rest o => ∀ v w xs ws, rest = [v, w] → ArrOpt P h v xs → ArrOpt P h w ws →
    xs.isSome → WRanged0 xs ws 0 (xs.map List.length |>.getD 0) (fun ps => RetD (wsumL ps)) o) Q ∧
  OnSum SUM "([D[DII)D" (fun P h rest o => ∀ v w xs ws b l, rest = [v, w, .int b, .int l] → ArrOpt P h v xs →
    ArrOpt P h w ws → WRanged0 xs ws b l (fun ps => RetD (wsumL ps)) o) Q

end Architect.Roots
