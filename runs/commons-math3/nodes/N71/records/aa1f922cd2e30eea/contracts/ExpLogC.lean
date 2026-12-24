/-
N72's contract (DESIGN.md §3.8), under N71 (FastMath's exponential, logarithms and powers,
wave W60). One stateless class, `ExpLog`, whose methods return, bit for bit (as
Double.equals) and for every argument, the doubles of Expo.lean: `exp x` is `expF x`,
`expm1 x` is `expm1F x` except where the original lost an overflow (`expm1Lost x`), where it
is +Infinity; `log`, `log1p`, `log10` are `logF`, `log1pF`, `log10F`; `pow x y` on two
doubles is `powD x y`, and `pow d e` on a double and a long is `powL d e`. Nothing is
thrown, nothing else is observable. The bits of a NaN result are open.
SKETCH: see harvest/waves/W60/lean/Expo.lean.
-/
import JVM
import Architect.Expo

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo

def EXPLOG : String := "org.apache.commons.math3.util.ExpLog"

/-- A static method of ExpLog on doubles (and a long) that returns w. -/
def Gives (P : Program) (m d : String) (args : List Value) (w : JDouble) : Prop :=
  ∀ h, ∃ o, RunsEntry P ⟨EXPLOG, m, d⟩ args h o ∧ RetD w o

def ExpLogAt : Program → Prop := fun P =>
  (∀ x, Gives P "exp" "(D)D" [.double x] (expF x)) ∧
  (∀ x, Gives P "expm1" "(D)D" [.double x] (if expm1Lost x then JDouble.posInf else expm1F x)) ∧
  (∀ x, Gives P "log" "(D)D" [.double x] (logF x)) ∧
  (∀ x, Gives P "log1p" "(D)D" [.double x] (log1pF x)) ∧
  (∀ x, Gives P "log10" "(D)D" [.double x] (log10F x)) ∧
  (∀ x y, Gives P "pow" "(DD)D" [.double x, .double y] (powD x y)) ∧
  (∀ d e, -2^63 ≤ e → e < 2^63 → Gives P "pow" "(DJ)D" [.double d, .long e] (powL d e))

/-- For every environment. -/
def ExpLogCC : (Env → Program) → Prop := fun Q => ∀ env, ExpLogAt (Q env)

end Architect.Contracts
