/-
Root statement R7. Lookups in an Options, with up to two leading hyphens of the name ignored
(E23): getOption(s) is the option keyed s, else the one with long name s, else null;
hasOption(s) whether either exists, hasLongOption(s) and hasShortOption(s) each map alone (E27);
getMatchingOptions(s) is [s] when s is a long name and otherwise every long name starting with
s, in order (E24, E25; a null name is left open); getOptionGroup(o) is the group o's key was
added with, or null. Nothing changes. Evidence: E23, E24, E25, E27. SKETCH: see Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Roots
open JVM Architect.Cli

def R7 : (Env → Program) → Prop := fun Q =>
  Root ⟨OPTS, "getOption", "(" ++ STRd ++ ")" ++ OPTd⟩ (fun P h args o => ∀ s x m n, args = [s, x] → OptsReads P h s m → Jstr n = x →
    ∃ h' r, o = .ret r h' ∧ OptsReads P h' s m ∧ (m.lookup n = none → r = .null) ∧ (∀ v, m.lookup n = some v → Reads P h' r v)) Q ∧
  Root ⟨OPTS, "getMatchingOptions", "(" ++ STRd ++ ")Ljava/util/List;"⟩ (fun P h args o => ∀ s x m n, args = [s, x] → OptsReads P h s m → Jstr n = x →
    ∃ h' r, o = .ret r h' ∧ JStrList P h' r (m.matching n)) Q ∧
  Root ⟨OPTS, "hasOption", "(" ++ STRd ++ ")Z"⟩ (fun P h args o => ∀ s x m n, args = [s, x] → OptsReads P h s m → Jstr n = x →
    ∃ h', o = .ret (.bool (m.lookup n).isSome) h') Q ∧
  Root ⟨OPTS, "hasLongOption", "(" ++ STRd ++ ")Z"⟩ (fun P h args o => ∀ s x m n, args = [s, x] → OptsReads P h s m → Jstr n = x →
    ∃ h', o = .ret (.bool (m.byLong.lookup (strip n)).isSome) h') Q ∧
  Root ⟨OPTS, "hasShortOption", "(" ++ STRd ++ ")Z"⟩ (fun P h args o => ∀ s x m n, args = [s, x] → OptsReads P h s m → Jstr n = x →
    ∃ h', o = .ret (.bool (m.byKey.lookup (strip n)).isSome) h') Q ∧
  Root ⟨OPTS, "getOptionGroup", "(" ++ OPTd ++ ")Lorg/apache/commons/cli/OptionGroup;"⟩ (fun P h args o => ∀ s x m v k, args = [s, x] →
    OptsReads P h s m → Reads P h x v → v.key = some k →
    ∃ h' r, o = .ret r h' ∧ (m.groups.lookup k = none → r = .null) ∧ (∀ g, m.groups.lookup k = some g → GroupReads P h' r g)) Q

end Architect.Roots
