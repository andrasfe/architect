/-
N10's contract (DESIGN.md §3.8), under N7 (the help formatter): the left column of the options
table. `prefix(o, op, lp, sep, a)`: "   " ++ lp ++ long for an option without a short name,
else op ++ opt, with "," ++ lp ++ long when it has a long name; then, when o takes a value, " "
for an empty argument name, else (sep when o has a long name, else " ") ++ "<" ++ (o's argument
name, else a) ++ ">". Null strings appear as "null" (Java's string conversion).
Concerns (stated, as the scan finds them reachable through the boundary type CommandLine, not
used here): io:filesystem, io:stderr, network:java.net.URL.<init>. SKETCH: see harvest/lean/Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Contracts
open JVM Architect.Cli

def TABLE : String := "org.apache.commons.cli.Table"

def prefixOf (o : OptView) (op lp sep a : String) : String :=
  (match o.opt with
   | none => "   " ++ lp ++ JNull o.lng
   | some x => op ++ x ++ (match o.lng with | some l => "," ++ lp ++ l | none => "")) ++
  (if o.hasArg then
     (if o.argName = some "" then " "
      else (if o.lng.isSome then sep else " ") ++ "<" ++ o.argName.getD a ++ ">")
   else "")

def TableAt : Program → Prop := fun P => ∀ h ov o op lp sep a, Reads P h ov o →
  ∃ out, RunsEntry P ⟨TABLE, "prefix", "(" ++ OPTd ++ STRd ++ STRd ++ STRd ++ STRd ++ ")" ++ STRd⟩
      [ov, Jopt op, Jopt lp, Jopt sep, Jopt a] h out ∧
    ∃ h', out = .ret (Jstr (prefixOf o (JNull op) (JNull lp) (JNull sep) (JNull a))) h' ∧ Reads P h' ov o

def TableC : (Env → Program) → Prop := fun Q => ∀ env, TableAt (Q env)

end Architect.Contracts
