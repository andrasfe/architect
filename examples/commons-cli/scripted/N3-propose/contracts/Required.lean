/-
N5's contract (DESIGN.md §3.8), under N3 (the parsers): what a parse still owes the Options.
`start(m)` clears the selection of every group of m and returns a new list of m's required
keys and groups, in order. `update(m, x, l)`, for an option x read as an option of m (same
names) and a list l: removes x's key from l when x is required and x's group (by identity)
when that group is required; then, when x has a group, selects x's key in it, or throws
AlreadySelectedException, leaving the selection, when another key is selected. `check(l)`
returns when l is empty and otherwise throws MissingOptionException carrying l itself.
`selected(g)` holds when g is not null and has a selection. Nothing else changes.
Concerns (stated, as the scan finds them reachable through the boundary type CommandLine, not
used here): io:filesystem, io:stderr, network:java.net.URL.<init>. SKETCH: see harvest/lean/Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Contracts
open JVM Architect.Cli

def REQUIRED : String := "org.apache.commons.cli.Required"
def MOE : String := "org.apache.commons.cli.MissingOptionException"

def RequiredAt : Program → Prop := fun P => ∀ h,
  (∀ mv m, OptsReads P h mv m → ∃ o, RunsEntry P ⟨REQUIRED, "start", "(" ++ OPTSd ++ ")Ljava/util/List;"⟩ [mv] h o ∧
     ∃ r h', o = .ret r h' ∧ Fresh h r ∧ ReqList P h' r m.required ∧ OptsReads P h' mv (m.clearSelections)) ∧
  (∀ mv m xv x lv l, OptsReads P h mv m → Reads P h xv x → OptionOf m x → ReqList P h lv l →
     ∃ o, RunsEntry P ⟨REQUIRED, "update", "(" ++ OPTSd ++ OPTd ++ "Ljava/util/List;)V"⟩ [mv, xv, lv] h o ∧
     ReqList P o.heap lv (Required.drop m x l) ∧
     (match m.groupOf x with
      | none => ∃ h', o = .retVoid h' ∧ OptsReads P h' mv m
      | some g => ((g.selected = none ∨ g.selected = x.key) → ∃ h', o = .retVoid h' ∧ OptsReads P h' mv (m.select g x.key)) ∧
                  (g.selected ≠ none ∧ g.selected ≠ x.key → o.throwsExactly ASE ∧ OptsReads P o.heap mv m))) ∧
  (∀ lv l, ReqList P h lv l → ∃ o, RunsEntry P ⟨REQUIRED, "check", "(Ljava/util/List;)V"⟩ [lv] h o ∧
     (l = [] → ∃ h', o = .retVoid h') ∧ (l ≠ [] → o.throwsExactly MOE ∧ CarriesList P o lv)) ∧
  (∀ gv g, GroupReadsOpt P h gv g → ∃ o, RunsEntry P ⟨REQUIRED, "selected", "(Lorg/apache/commons/cli/OptionGroup;)Z"⟩ [gv] h o ∧
     ∃ h', o = .ret (.bool (g.any (·.selected.isSome))) h')

def RequiredC : (Env → Program) → Prop := fun Q => ∀ env, RequiredAt (Q env)

end Architect.Contracts
