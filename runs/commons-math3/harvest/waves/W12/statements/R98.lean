/-
Root statement R98 (wave W12). Variance.evaluate(values, weights[, mean][, begin, length]): the checks of the weighted Mean (NullArgumentException, DimensionMismatchException, MathIllegalArgumentException), then 0 for one value, otherwise the weighted corrected two-pass variance around the range's weighted mean (or the given mean), divisor the sum of the weights minus 1 when bias-corrected and the sum otherwise (E1109-E1112). An empty range has no positive weight, so it throws MathIllegalArgumentException as the original does (the Javadoc says NaN). Arrays are left as they were. Left open: an invalid range, a null values array in the whole-array forms, and the receiver's state.
SKETCH: see Mom.lean.
-/
import JVM
import Architect.Mom

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom

def R98 : (Env → Program) → Prop := fun Q =>
  OnStat VAR "([D[D)D" (fun P h rest c o => ∀ v w xs ws, rest = [v, w] → ArrOpt P h v xs → ArrOpt P h w ws →
    xs.isSome → WRanged xs ws 0 (xs.map List.length |>.getD 0) (fun ps => RetD (wvarOf ps (wmeanL ps) c)) o) Q ∧
  OnStat VAR "([D[DII)D" (fun P h rest c o => ∀ v w xs ws b l, rest = [v, w, .int b, .int l] → ArrOpt P h v xs →
    ArrOpt P h w ws → WRanged xs ws b l (fun ps => RetD (wvarOf ps (wmeanL ps) c)) o) Q ∧
  OnStat VAR "([D[DD)D" (fun P h rest c o => ∀ v w xs ws m, rest = [v, w, .double m] → ArrOpt P h v xs →
    ArrOpt P h w ws → xs.isSome → WRanged xs ws 0 (xs.map List.length |>.getD 0) (fun ps => RetD (wvarOf ps m c)) o) Q ∧
  OnStat VAR "([D[DDII)D" (fun P h rest c o => ∀ v w xs ws m b l, rest = [v, w, .double m, .int b, .int l] →
    ArrOpt P h v xs → ArrOpt P h w ws → WRanged xs ws b l (fun ps => RetD (wvarOf ps m c)) o) Q

end Architect.Roots
