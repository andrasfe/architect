/-
Root statement R96 (wave W12). Mean.evaluate(values, weights) and evaluate(values, weights, begin, length): NullArgumentException for a null array, DimensionMismatchException for arrays of two lengths, MathIllegalArgumentException for a NaN, infinite or negative weight in the range or no positive one, otherwise the weighted two-pass mean (E1103, E1104). An empty range has no positive weight, so it throws MathIllegalArgumentException as the original does (the Javadoc says NaN). Arrays are left as they were. Left open: an invalid range, a null values array in the whole-array form, and the receiver's state.
SKETCH: see Mom.lean.
-/
import JVM
import Architect.Mom

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom

def R96 : (Env → Program) → Prop := fun Q =>
  OnStat MEAN "([D[D)D" (fun P h rest _ o => ∀ v w xs ws, rest = [v, w] → ArrOpt P h v xs → ArrOpt P h w ws →
    xs.isSome → WRanged xs ws 0 (xs.map List.length |>.getD 0) (fun ps => RetD (wmeanL ps)) o) Q ∧
  OnStat MEAN "([D[DII)D" (fun P h rest _ o => ∀ v w xs ws b l, rest = [v, w, .int b, .int l] → ArrOpt P h v xs →
    ArrOpt P h w ws → WRanged xs ws b l (fun ps => RetD (wmeanL ps)) o) Q

end Architect.Roots
