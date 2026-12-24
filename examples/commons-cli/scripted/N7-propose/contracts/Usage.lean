/-
N9's contract (DESIGN.md §3.8), under N7 (the help formatter): the items of a usage line.
`group(g, c, a, sep)`: g's options sorted by c (as listed when c is null), each as
`usageItem` (required), joined by " | ", in brackets unless g is required. `items(m, c, a, sep)`:
m's options sorted by c; for each, `usageItem` (required as the option is) when it has no group,
the group's clause the first time one of the group's options comes up and nothing after that;
the pieces joined by single spaces. Nothing changes.
Concerns (stated, as the scan finds them reachable through the boundary type CommandLine, not
used here): io:filesystem, io:stderr, network:java.net.URL.<init>. SKETCH: see harvest/lean/Cli.lean.
-/
import JVM
import Architect.Cli
import Architect.Help

namespace Architect.Contracts
open JVM Architect.Cli Architect.Help

def USAGE : String := "org.apache.commons.cli.Usage"

def UsageAt : Program → Prop := fun P => ∀ h,
  (∀ gv g c a sep, GroupReads P h gv g → ∃ o, RunsEntry P ⟨USAGE, "group", "(Lorg/apache/commons/cli/OptionGroup;Ljava/util/Comparator;" ++ STRd ++ STRd ++ ")" ++ STRd⟩ [gv, c, Jopt a, Jopt sep] h o ∧
     ∃ h', o = .ret (Jstr (GroupClause P h g c a sep)) h') ∧
  (∀ mv m c a sep, OptsReads P h mv m → ∃ o, RunsEntry P ⟨USAGE, "items", "(Lorg/apache/commons/cli/Options;Ljava/util/Comparator;" ++ STRd ++ STRd ++ ")" ++ STRd⟩ [mv, c, Jopt a, Jopt sep] h o ∧
     ∃ h', o = .ret (Jstr (UsageItems P h m c a sep)) h')

def UsageC : (Env → Program) → Prop := fun Q => ∀ env, UsageAt (Q env)

end Architect.Contracts
