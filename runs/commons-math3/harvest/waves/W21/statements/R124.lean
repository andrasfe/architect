/-
Root statement R124 (wave W21). Vector2D.normalize(): MathArithmeticException (exactly) when the norm is zero, otherwise ((1 / s)·x, (1 / s)·y), s = sqrt(x² + y²) as the original computes it; where the original loses the norm (Lost2) a Vector2D or MathArithmeticException (exactly); isNaN(): some component is NaN; isInfinite(): none is NaN and some is infinite; equals(other): false for null or a non-Vector2D, otherwise, when other has a NaN component, whether this has one, else whether the components are == (0.0 == -0.0); hashCode(): 542 for a vector with a NaN component, otherwise 122·(76·hash(x) + hash(y)) in int arithmetic, or the same with -0.0 components read as +0.0 (equals holds between (0, 0) and (-0, 0), and Object.hashCode asks equal objects for one hash; the original breaks that) (E2021-E2025).
SKETCH: see V2.lean.
-/
import JVM
import Architect.V2

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3 Architect.V2

def R124 : (Env → Program) → Prop := fun Q =>
  OnV2 "normalize" ("()" ++ V2d) (fun P h t rest o =>
    (Lost2 t = true → o.throwsExactly MAE ∨ ∃ v h' u, o = .ret v h' ∧ V2v P h' v u) ∧
    (Lost2 t = false →
      let s := JDouble.sqrt (normSq2 t)
      (eqJ s 0 = true → o.throwsExactly MAE) ∧
      (eqJ s 0 = false → RetV2 P (is ((1 / s) * t.x)) (is ((1 / s) * t.y)) o))) Q ∧
  OnV2 "isNaN" "()Z" (fun P h t rest o => RetZ (anyNaN2 t) o) Q ∧
  OnV2 "isInfinite" "()Z" (fun P h t rest o => RetZ (!anyNaN2 t && anyInf2 t) o) Q ∧
  OnV2 "equals" "(Ljava/lang/Object;)Z" (fun P h t rest o => ∀ v, rest = [v] →
    ∃ h' b, o = .ret (.bool b) h' ∧
      (b = true ↔ ∃ u, V2v P h v u ∧ (if anyNaN2 u then anyNaN2 t else eqJ t.x u.x && eqJ t.y u.y) = true)) Q ∧
  OnV2 "hashCode" "()I" (fun P h t rest o => RetI (hash2 t) o ∨ RetI (hash2 (plusZero2 t)) o) Q

end Architect.Roots
