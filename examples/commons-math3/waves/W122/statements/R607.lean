/-
Root statement R607 (wave W122). The bracketing checks of UnivariateSolverUtils (E8205,
E8206): for a function f whose values at lower and upper are flo and fhi,
isBracketing(f, lower, upper) is (flo ≥ 0 and fhi ≤ 0) or (flo ≤ 0 and fhi ≥ 0), with
Java's comparisons (false when a value is NaN); verifyBracketing(f, lower, upper) first
checks the interval as verifyInterval does (NumberIsTooLargeException, exactly, when
lower ≥ upper), then throws NoBracketingException (exactly) when isBracketing is false, and
returns otherwise. Both throw NullArgumentException (exactly) for a null f, before anything
else.
SKETCH: see Brk.lean.
-/
import JVM
import Architect.Brk

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Brk

def R607 : (Env → Program) → Prop := fun Q =>
  StaticU "isBracketing" ("(" ++ UFd ++ "DD)Z") (fun P h args o => ∀ f lo hi, args = [f, .double lo, .double hi] →
    (f = .null → o.throwsExactly NAE) ∧
    (∀ flo fhi, FVal P h f lo flo → FVal P h f hi fhi → RetZ (brackets flo fhi) o)) Q ∧
  StaticU "verifyBracketing" ("(" ++ UFd ++ "DD)V") (fun P h args o => ∀ f lo hi, args = [f, .double lo, .double hi] →
    (f = .null → o.throwsExactly NAE) ∧
    (f ≠ .null → dge lo hi = true → o.throwsExactly TOOLARGE) ∧
    (∀ flo fhi, FVal P h f lo flo → FVal P h f hi fhi → dge lo hi = false →
      (brackets flo fhi = false → o.throwsExactly NOBRACKET) ∧ (brackets flo fhi = true → ∃ h', o = .ret .void h'))) Q

end Architect.Roots
