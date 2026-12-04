/-
Shared definitions of the root statements R103–R104 (wave W14) for the evaluate methods of
Commons Math's `Max` and `Min` (stat.descriptive.rank): bit for bit, on a whole array or a
range. The fold is StatUtils' (Stats.lean: `extremeL`, which starts from the first element,
skips NaN and keeps the running value while `keep` holds, so a tie between 0.0 and -0.0 goes
to the later one); the range checks are `Ranged`; `OnSum` is W13's (Sums.lean).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Mom
import Architect.Sums

namespace Architect.Ext
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums

def MAX : String := "org.apache.commons.math3.stat.descriptive.rank.Max"
def MIN : String := "org.apache.commons.math3.stat.descriptive.rank.Min"

/-- Max's fold: keep the running value r over y when r > y (Java's `>`). -/
def maxL : List JDouble → JDouble := extremeL (fun r y => dgt r y)
/-- Min's fold: keep the running value r over y when r < y. -/
def minL : List JDouble → JDouble := extremeL (fun r y => dlt r y)

/-- The path the Javadoc of the inherited evaluate(values) describes (clear, then increment
    each value, then getResult): from NaN, take d when `better d r` or r is NaN. It differs
    from the fold only in which of two equal zeros of opposite sign it keeps. -/
def incL (better : JDouble → JDouble → Bool) (xs : List JDouble) : JDouble :=
  xs.foldl (fun r d => if better d r || r.isNaN then d else r) JDouble.nan

/-- Max and Min on a whole array: the range checks, then the fold's answer or the increment
    path's (they differ only on a tie of signed zeros, which the Javadoc leaves to either);
    on a range: the fold's answer. -/
def Extreme (cls : String) (fold inc : List JDouble → JDouble) : (Env → Program) → Prop := fun Q =>
  OnSum cls "([D)D" (fun P h rest o => ∀ v xs, rest = [v] → ArrOpt P h v xs →
    Ranged xs 0 (xs.map List.length |>.getD 0) (fun ys o => RetD (fold ys) o ∨ RetD (inc ys) o) o) Q ∧
  OnSum cls "([DII)D" (fun P h rest o => ∀ v xs b l, rest = [v, .int b, .int l] → ArrOpt P h v xs →
    Ranged xs b l (fun ys => RetD (fold ys)) o) Q

end Architect.Ext
