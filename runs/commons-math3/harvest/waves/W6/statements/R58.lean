/-
Root statement R58 (wave W6). equals(other): true for the receiver itself; false for null or anything that is not a RealVector, and for a vector of another dimension; when other has a NaN element, whether the receiver has one; otherwise whether every x[i] == y[i] (Java ==, so 0.0 equals -0.0) (E520).
SKETCH: see Vec.lean.
-/
import JVM
import Architect.Vec

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec

def R58 : (Env → Program) → Prop :=
  OnV "equals" "(Ljava/lang/Object;)Z" (fun P h args xs rest o => ∀ w, rest = [w] → VKept P h args o ∧ ∃ b h', o = .ret (.int (if b then 1 else 0)) h' ∧
    (w = args.head! → b = true) ∧
    (w ≠ args.head! → ¬ (∃ ys, Vv P h w ys) → b = false) ∧
    (w ≠ args.head! → ∀ ys, Vv P h w ys →
      b = (ys.length == xs.length &&
           (if ys.any JDouble.isNaN then xs.any JDouble.isNaN else (xs.zip ys).all (fun p => decide (deq p.1 p.2))))))

end Architect.Roots
