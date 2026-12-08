/-
N78's contract (DESIGN.md §3.8), under N77 (FastMath's trigonometric functions, wave W63).
One stateless class, `Trigs`, whose sin, cos, tan, atan, atan2, asin and acos return, bit for
bit (as Double.equals) and for every argument, the doubles of Trig.lean (`sinF`, `cosF`,
`tanF`, `atanF`, `atan2F`, `asinF`, `acosF`). Nothing is thrown, nothing else is observable.
The bits of a NaN result are open.
SKETCH: see harvest/waves/W63/lean/Trig.lean.
-/
import JVM
import Architect.Trig

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Expo Architect.Trig

def TRIGS : String := "org.apache.commons.math3.util.Trigs"

/-- A static method of Trigs on doubles that returns w. -/
def TGives (P : Program) (m d : String) (args : List Value) (w : JDouble) : Prop :=
  ∀ h, ∃ o, RunsEntry P ⟨TRIGS, m, d⟩ args h o ∧ RetD w o

def TrigsAt : Program → Prop := fun P =>
  (∀ x, TGives P "sin" "(D)D" [.double x] (sinF x)) ∧
  (∀ x, TGives P "cos" "(D)D" [.double x] (cosF x)) ∧
  (∀ x, TGives P "tan" "(D)D" [.double x] (tanF x)) ∧
  (∀ x, TGives P "atan" "(D)D" [.double x] (atanF x)) ∧
  (∀ y x, TGives P "atan2" "(DD)D" [.double y, .double x] (atan2F y x)) ∧
  (∀ x, TGives P "asin" "(D)D" [.double x] (asinF x)) ∧
  (∀ x, TGives P "acos" "(D)D" [.double x] (acosF x))

/-- For every environment. -/
def TrigsCC : (Env → Program) → Prop := fun Q => ∀ env, TrigsAt (Q env)

end Architect.Contracts
