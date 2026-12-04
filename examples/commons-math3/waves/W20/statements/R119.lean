/-
Root statement R119 (wave W20). Vector3D.normalize(): MathArithmeticException (exactly) when the norm is zero, otherwise (x/‖v‖ as the original computes it: (1 / s)·x, s = sqrt(x² + y² + z²)), where the original loses the norm (Lost) a Vector3D or MathArithmeticException (exactly), as the original may throw although the vector is not zero, or return a vector that is not of norm 1; isNaN(): some component is NaN; isInfinite(): none is NaN and some is infinite; equals(other): false for null or a non-Vector3D, otherwise, when other has a NaN component, whether this has one, else whether the components are == (0.0 == -0.0); hashCode(): 642 for a vector with a NaN component, otherwise 643·(164·hash(x) + 3·hash(y) + hash(z)) in int arithmetic, or the same with -0.0 components read as +0.0 (equals holds between (0, 0, 0) and (-0, 0, 0), and Object.hashCode asks equal objects for one hash; the original breaks that) (E1920-E1924).
SKETCH: see V3.lean.
-/
import JVM
import Architect.V3

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3

def R119 : (Env → Program) → Prop := fun Q =>
  OnV3 "normalize" ("()" ++ V3d) (fun P h t rest o =>
    (Lost t = true → o.throwsExactly MAE ∨ ∃ v h' u, o = .ret v h' ∧ V3v P h' v u) ∧
    (Lost t = false →
      let s := JDouble.sqrt (normSqT t)
      (eqJ s 0 = true → o.throwsExactly MAE) ∧
      (eqJ s 0 = false → RetV3 P (is ((1 / s) * t.x)) (is ((1 / s) * t.y)) (is ((1 / s) * t.z)) o))) Q ∧
  OnV3 "isNaN" "()Z" (fun P h t rest o => RetZ (anyNaN t) o) Q ∧
  OnV3 "isInfinite" "()Z" (fun P h t rest o => RetZ (!anyNaN t && anyInf t) o) Q ∧
  OnV3 "equals" "(Ljava/lang/Object;)Z" (fun P h t rest o => ∀ v, rest = [v] →
    ∃ h' b, o = .ret (.bool b) h' ∧
      (b = true ↔ ∃ u, V3v P h v u ∧ (if anyNaN u then anyNaN t else eqJ t.x u.x && eqJ t.y u.y && eqJ t.z u.z) = true)) Q ∧
  OnV3 "hashCode" "()I" (fun P h t rest o => RetI (hashT t) o ∨ RetI (hashT (plusZero t)) o) Q

end Architect.Roots
