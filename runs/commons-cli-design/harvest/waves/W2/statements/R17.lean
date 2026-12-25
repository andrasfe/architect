/-
Root statement R17 (wave W2). The settings of a HelpFormatter: each getter returns its setting
(the defaults 74, 1, 3, "usage: ", the platform's line separator, "-", "--", " ", "arg" and a
case-insensitive comparator by key) and each setter sets its setting and no other; a null
comparator keeps the options in declaration order (E201, E215, E202, E203). Each getter's value
is the original's. Evidence: E201, E202, E203, E215. SKETCH: see Help.lean.
-/
import JVM
import Architect.Help

namespace Architect.Roots
open JVM Architect.Cli Architect.Help

def R17 : (Env → Program) → Prop := fun Q =>
  ∀ e ∈ SettingSetters, Root e (fun P h args o => ∀ f s v, args = [f, v] → HelpReads P h f s →
    ∃ h', o = .retVoid h' ∧ HelpReads P h' f (s.set e.name v)) Q ∧
  ∀ e ∈ SettingGetters, Root e (fun P h args o => ∀ f s, args = [f] → HelpReads P h f s →
    OriginalOutcome h args o ∧ ∃ h', o = .ret (s.get e.name) h' ∧ HelpReads P h' f s) Q

end Architect.Roots
