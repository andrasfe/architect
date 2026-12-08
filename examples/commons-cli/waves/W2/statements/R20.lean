/-
Root statement R20 (wave W2). Usage and help: printUsage(pw, width, app, options) prints the
syntax prefix, the application and every option (`usageItem`; a group as its options joined
by " | ", in brackets unless the group is required), in the comparator's order, wrapped with
later lines indented after the first word (E205, E206); printUsage(pw, width, syntax) prints
the syntax prefix and the syntax, wrapped the same way (E207); printHelp prints the usage line
(either kind), the header when it is not blank, the options (R19) and the footer when it is
not blank, and throws IllegalArgumentException, printing nothing, for an empty or null syntax
(E204). Evidence: E204–E207. SKETCH: see Help.lean.
-/
import JVM
import Architect.Help

namespace Architect.Roots
open JVM Architect.Cli Architect.Help

def R20 : (Env → Program) → Prop := fun Q =>
  ∀ e ∈ UsageEntries, Root e (fun P h args o => WidthAtLeast 2 args →
    (EmptySyntax args → o.throwsExactly IAE ∧ Printed P o (args.get! 1) "") ∧
    (¬ EmptySyntax args → Printed P o (args.get! 1) (HelpText P h e args))) Q

end Architect.Roots
