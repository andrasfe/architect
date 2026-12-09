/-
Root statement R8. OptionBuilder (deprecated): create(opt) returns an option named opt with the
pending settings (long name, description, argName, number of values, optional, required, type,
separator: E30), throws IllegalArgumentException for a name that breaks the rule (E29), and
in both cases leaves no settings pending: the next option created inherits nothing (E29);
create() needs a pending long name and throws IllegalArgumentException without one (E28);
create(char) is create of that one-character name. Evidence: E28, E29, E30. SKETCH: see Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Roots
open JVM Architect.Cli

def R8 : (Env → Program) → Prop := fun Q =>
  ∀ d, d ∈ ["(" ++ STRd ++ ")" ++ OPTd, "(C)" ++ OPTd, "()" ++ OPTd] →
    Root ⟨PKG ++ "OptionBuilder", "create", d⟩ (fun P h args o => ∀ pend name, PendingIn P h pend → NameOf args name →
      (CreateFails pend name → o.throwsExactly IAE ∧ PendingIn P o.heap Pending.none) ∧
      (¬ CreateFails pend name → ∃ h' v, o = .ret v h' ∧ Reads P h' v (pend.option name) ∧ PendingIn P h' Pending.none)) Q

end Architect.Roots
