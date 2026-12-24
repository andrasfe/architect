/-
Root statement R5. OptionGroup: addOption returns this group with the option added under its
key (a key already present keeps its place, the new option replaces it) (E17); getNames and
getOptions list the keys and options in that order (E17); setSelected(null) clears the
selection; setSelected(o) selects o's key when nothing or that key is selected, and otherwise
throws AlreadySelectedException and keeps the selection (E18); getSelected reads it;
setRequired/isRequired the flag; toString lists "-OPT DESC" or "--LONG DESC" joined by ", " in
brackets (E19). Evidence: E17, E18, E19. SKETCH: see Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Roots
open JVM Architect.Cli

def GroupDump (g : GroupView) : String :=
  "[" ++ ", ".intercalate (g.members.map fun o =>
    (match o.opt with | some s => "-" ++ s | none => "--" ++ JNull o.lng) ++
    (match o.desc with | some d => " " ++ d | none => "")) ++ "]"

def Select (g : GroupView) (k : Option String) : Option GroupView :=
  match k with
  | none => some { g with selected := none }
  | some k => if g.selected = none ∨ g.selected = some k then some { g with selected := some k } else none

def R5 : (Env → Program) → Prop := fun Q =>
  Root ⟨GRP, "addOption", "(" ++ OPTd ++ ")Lorg/apache/commons/cli/OptionGroup;"⟩ (fun P h args o =>
    ∀ g x gv v k, args = [g, x] → GroupReads P h g gv → Reads P h x v → v.key = some k →
      ∃ h', o = .ret g h' ∧ GroupReads P h' g { gv with members := upsertBy OptView.key gv.members v }) Q ∧
  Root ⟨GRP, "setSelected", "(" ++ OPTd ++ ")V"⟩ (fun P h args o =>
    ∀ g x gv k, args = [g, x] → GroupReads P h g gv → KeyOf P h x k →
      (∀ gv', Select gv k = some gv' → ∃ h', o = .retVoid h' ∧ GroupReads P h' g gv') ∧
      (Select gv k = none → o.throwsExactly ASE ∧ GroupReads P o.heap g gv)) Q ∧
  Root ⟨GRP, "toString", "()" ++ STRd⟩ (fun P h args o => ∀ g gv, args = [g] → GroupReads P h g gv →
    ∃ h', o = .ret (Jstr (GroupDump gv)) h') Q ∧
  GroupGettersRead Q

end Architect.Roots
