/-
Root statement R4. Identity and copies of an Option: equals(x) holds for the option itself and
for an Option (exactly that class) with the same short and long names, null-safe (E14);
hashCode agrees for equal options (its value is left open); clone() returns a new option that
reads the same, with its own list of values (E13, E14); addValue always throws
UnsupportedOperationException (E15); toString is the debugging form
"[ option: OPT[ LONG] [ARG...]|  [ARG] :: DESC[ :: TYPE] ]" (E16).
Evidence: E13, E14, E15, E16. SKETCH: see Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Roots
open JVM Architect.Cli

def R4 : (Env → Program) → Prop := fun Q =>
  Root ⟨OPT, "equals", "(Ljava/lang/Object;)Z"⟩ (fun P h args o => ∀ x y v, args = [x, y] → Reads P h x v →
    ∃ h', o = .ret (.bool (y = x ∨ ∃ w, ExactlyOption P h y ∧ Reads P h y w ∧ w.opt = v.opt ∧ w.lng = v.lng)) h') Q ∧
  Root ⟨OPT, "hashCode", "()I"⟩ (fun P h args o => ∀ x y v w, args = [x] → Reads P h x v → Reads P h y w →
    w.opt = v.opt → w.lng = v.lng → ∃ n h', o = .ret (.int n) h' ∧ RunsEntry P ⟨OPT, "hashCode", "()I"⟩ [y] h (.ret (.int n) h)) Q ∧
  Root ⟨OPT, "clone", "()Ljava/lang/Object;"⟩ (fun P h args o => ∀ x v, args = [x] → Reads P h x v →
    ∃ c h', o = .ret c h' ∧ c ≠ x ∧ Reads P h' c v ∧ ¬ SharesValues P h' c x) Q ∧
  Root ⟨OPT, "addValue", "(" ++ STRd ++ ")Z"⟩ (fun _ _ _ o => o.throwsExactly UOE) Q ∧
  Root ⟨OPT, "toString", "()" ++ STRd⟩ (fun P h args o => ∀ x v, args = [x] → Reads P h x v →
    ∃ h', o = .ret (Jstr (dump v)) h') Q

end Architect.Roots
