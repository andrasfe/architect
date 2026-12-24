/-
Root statement R2. The getters and predicates of an Option, and its setters: each getter reads
the property; hasLongOpt is a long name being set, hasArg is getArgs() > 0 or UNLIMITED_VALUES,
hasArgs is getArgs() > 1 or UNLIMITED_VALUES, hasArgName a non-empty argName, hasValueSeparator
a separator above 0 (E6-E9); getId is the first character of the key (left open when the key is
null or empty); each setter changes its own property and no other (setType(Object) with a
non-Class is left open). Evidence: E6, E7, E8, E9. SKETCH: see Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Roots
open JVM Architect.Cli

def R2 : (Env → Program) → Prop := fun Q =>
  (∀ m d (get : OptView → Value), OptionGetter m d get →
    Root ⟨OPT, m, d⟩ (fun P h args o => ∀ x v, args = [x] → Reads P h x v → ∃ h', o = .ret (get v) h' ∧ Reads P h' x v) Q) ∧
  (∀ m d (set : OptView → Value → OptView), OptionSetter m d set →
    Root ⟨OPT, m, d⟩ (fun P h args o => ∀ x y v, args = [x, y] → Reads P h x v → ∃ h', o = .retVoid h' ∧ Reads P h' x (set v y)) Q) ∧
  Root ⟨OPT, "getId", "()I"⟩ (fun P h args o => ∀ x v k, args = [x] → Reads P h x v → v.key = some k → k ≠ "" →
    ∃ h', o = .ret (.int (k.get 0).toNat) h') Q

end Architect.Roots
