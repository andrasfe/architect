/-
Root statement R6. Adding to an Options: addOption(o) returns this Options; o's long name maps
to o, its key maps to o (in place when present: the last one in wins, E26), and a required o
moves its key to the end of the required list (E21); addOption(opt, desc), addOption(opt, hasArg,
desc), addOption(opt, long, hasArg, desc) add the option those make (IllegalArgumentException for
a name that breaks the rule, nothing added), addRequiredOption the same option set required
(E20); addOptionGroup(g) adds g to the required list when g is required, and adds each member
of g, set not required, mapped to g (E33); getOptions and getRequiredOptions read the options in
key order and the required list (E21, E22); toString lists both maps. An option with neither
name is left open. Evidence: E20, E21, E22, E26, E33. SKETCH: see Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Roots
open JVM Architect.Cli

def AddGroup (m : OptsView) (g : GroupView) : OptsView :=
  let m1 := if g.required then { m with required := m.required ++ [.inr g] } else m
  g.members.foldl (fun acc o => match o.key with
    | some k => { acc.add { o with required := false } k with groups := upsert acc.groups k g }
    | none => acc) m1

def R6 : (Env → Program) → Prop := fun Q =>
  Root ⟨OPTS, "addOption", "(" ++ OPTd ++ ")Lorg/apache/commons/cli/Options;"⟩ (fun P h args o =>
    ∀ s x m v k, args = [s, x] → OptsReads P h s m → Reads P h x v → v.key = some k →
      ∃ h', o = .ret s h' ∧ OptsReads P h' s (m.add v k)) Q ∧
  (∀ d (mk : List Value → OptView), AddByNames d mk →
    Root ⟨OPTS, if RequiredBy d then "addRequiredOption" else "addOption", d⟩ (fun P h args o =>
      ∀ s rest m k, args = s :: rest → OptsReads P h s m → (mk rest).key = some k →
        (¬ ValidName (mk rest).opt → o.throwsExactly IAE ∧ OptsReads P o.heap s m) ∧
        (ValidName (mk rest).opt → ∃ h', o = .ret s h' ∧ OptsReads P h' s (m.add (mk rest) k))) Q) ∧
  Root ⟨OPTS, "addOptionGroup", "(Lorg/apache/commons/cli/OptionGroup;)Lorg/apache/commons/cli/Options;"⟩ (fun P h args o =>
    ∀ s g m gv, args = [s, g] → OptsReads P h s m → GroupReads P h g gv →
      ∃ h', o = .ret s h' ∧ OptsReads P h' s (AddGroup m gv)) Q ∧
  OptsListsRead Q

end Architect.Roots
