/-
N88's contract (DESIGN.md §3.8), under N87 (Gamma and Erf, wave W61). One stateless class,
`Specials`, whose methods return, bit for bit (as Double.equals), the doubles of Special.lean,
or throw exactly the exception class it names:
`logGamma`, `lanczos`, `erf`, `erfc`, `erfInv` are `logGammaF`, `lanczosF`, `erfF`, `erfcF`,
`erfInvF`; `invGamma1pm1 x` and `logGamma1p x`, for -0.5 ≤ x ≤ 1.5 or NaN (the range checks
stay in Gamma), are `invCore x` and `logG1p x`; `regularizedGammaP a x e m` and
`regularizedGammaQ a x e m` are `gammaPF` and `gammaQF`, except at x = +Infinity where those
throw ConvergenceException: there P is 1 and Q is 0; `digamma x` and `trigamma x` are
`digammaF x` and `trigammaF x` for NaN, the infinities and x ≥ -100000 (further than the
roots cover), and NaN below. Nothing else is
observable. The bits of a NaN result and the exception messages are open.
SKETCH: see harvest/waves/W61/lean/Special.lean.
-/
import JVM
import Architect.Special

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Special

def SPECIALS : String := "org.apache.commons.math3.special.Specials"

/-- A static method of Specials whose outcome is r. -/
def SGives (P : Program) (m d : String) (args : List Value) (r : Res) : Prop :=
  ∀ h, ∃ o, RunsEntry P ⟨SPECIALS, m, d⟩ args h o ∧ ResOut r o

/-- P and Q where the continued fraction diverged at x = +Infinity: 1 and 0. -/
def atInf (x : JDouble) (w : JDouble) : Res → Res
  | .exc c => if c = CE ∧ jeq x JDouble.posInf then .val w else .exc c
  | r => r

/-- digamma and trigamma: the original's doubles (by Special.lean's recurrence, which needs at
    most 100050 steps from -100000) for NaN, the infinities and x ≥ -100000; NaN below. -/
def lowNaN (x : JDouble) (w : JDouble) : JDouble :=
  if x.isNaN || x.isInf || jle (-100000) x then w else JDouble.nan

def SpecialsAt : Program → Prop := fun P =>
  (∀ x, SGives P "logGamma" "(D)D" [.double x] (.val (logGammaF x))) ∧
  (∀ x, SGives P "lanczos" "(D)D" [.double x] (.val (lanczosF x))) ∧
  (∀ x, SGives P "digamma" "(D)D" [.double x] (.val (lowNaN x (digammaF x)))) ∧
  (∀ x, SGives P "trigamma" "(D)D" [.double x] (.val (lowNaN x (trigammaF x)))) ∧
  (∀ x, ¬ jlt x (-0.5) → ¬ jlt 1.5 x → SGives P "invGamma1pm1" "(D)D" [.double x] (.val (invCore x))) ∧
  (∀ x, ¬ jlt x (-0.5) → ¬ jlt 1.5 x → SGives P "logGamma1p" "(D)D" [.double x] (.val (logG1p x))) ∧
  (∀ a x e m, SGives P "regularizedGammaP" "(DDDI)D" [.double a, .double x, .double e, .int m]
    (atInf x 1 (gammaPF a x e m))) ∧
  (∀ a x e m, SGives P "regularizedGammaQ" "(DDDI)D" [.double a, .double x, .double e, .int m]
    (atInf x 0 (gammaQF a x e m))) ∧
  (∀ x, SGives P "erf" "(D)D" [.double x] (erfF x)) ∧
  (∀ x, SGives P "erfc" "(D)D" [.double x] (erfcF x)) ∧
  (∀ x, SGives P "erfInv" "(D)D" [.double x] (.val (erfInvF x)))

/-- For every environment. -/
def SpecialsCC : (Env → Program) → Prop := fun Q => ∀ env, SpecialsAt (Q env)

end Architect.Contracts
