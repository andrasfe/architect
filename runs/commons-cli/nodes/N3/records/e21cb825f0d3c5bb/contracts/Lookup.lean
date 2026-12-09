/-
N6's contract (DESIGN.md §3.8), under N3 (the parsers): options and values in the options of a
command line. For an array a of options (read as `OptView`s) and a name n: `find(a, n)` is the
first element whose short or long name is `strip n`, or null; `values(a, n)` the values of
every element whose short or long name is n (not stripped), concatenated in order, or null
when there are none; `properties(a, n)` maps, for every such element in order, its first value
to its second, or to "true" when it has one value. For a null name: null (empty properties)
when a is empty, NullPointerException otherwise. Nothing changes the options.
Concerns (stated, as the scan finds them reachable through the boundary type CommandLine, not
used here): io:filesystem, io:stderr, network:java.net.URL.<init>. SKETCH: see harvest/lean/Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Contracts
open JVM Architect.Cli

def LOOKUP : String := "org.apache.commons.cli.Lookup"

def named (v : OptView) (n : String) : Bool := v.opt = some n || v.lng = some n

def LookupAt : Program → Prop := fun P => ∀ h av (a : List OptView) n, OptArrayReads P h av a →
  (∃ o, RunsEntry P ⟨LOOKUP, "find", "([" ++ OPTd ++ STRd ++ ")" ++ OPTd⟩ [av, Jstr n] h o ∧
     ∃ r h', o = .ret r h' ∧ ArrayElementOrNull P h av (a.findIdx? (named · (strip n))) r) ∧
  (∃ o, RunsEntry P ⟨LOOKUP, "values", "([" ++ OPTd ++ STRd ++ ")[" ++ STRd⟩ [av, Jstr n] h o ∧
     ∃ r h', o = .ret r h' ∧ JStrArrayOrNull P h' r ((a.filter (named · n)).flatMap (·.values))) ∧
  (∃ o, RunsEntry P ⟨LOOKUP, "properties", "([" ++ OPTd ++ STRd ++ ")Ljava/util/Properties;"⟩ [av, Jstr n] h o ∧
     ∃ r h', o = .ret r h' ∧ JProps P h' r ((a.filter (named · n)).filterMap fun v =>
       match v.values with | k :: w :: _ => some (k, w) | [k] => some (k, "true") | [] => none)) ∧
  (a ≠ [] → ∀ e ∈ ["find", "values", "properties"], ∃ o d, RunsEntry P ⟨LOOKUP, e, d⟩ [av, .null] h o ∧ o.throwsExactly "java.lang.NullPointerException")

def LookupC : (Env → Program) → Prop := fun Q => ∀ env, LookupAt (Q env)

end Architect.Contracts
