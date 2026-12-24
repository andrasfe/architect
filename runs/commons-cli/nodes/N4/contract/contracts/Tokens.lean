/-
N4's contract (DESIGN.md §3.8), under N3 (the parsers): how the default parser reads one token.
`strip(s)` drops at most two leading hyphens (null for null). `unquote(s)` is the text between
a leading and a trailing '"' when s has length ≥ 2 and no other '"', else s. For non-null
Options m and token t: `isOption m t` holds when t starts with '-', has length ≥ 2 and either
the part before any '=' matches a long name of m (`OptsView.matching`), or t does not start
with "--" and `longPrefix m t` is some name, or the name after the hyphen (before any '=') or
its first character is a short name of m; `isArgument(m, t)` is ¬ isOption m t ∨ t parses as a
double. `longPrefix(m, t)`: the longest prefix p of `strip t` with 2 ≤ |p| ≤ |strip t| − 2 that
is a long name of m, else null. `isJavaProperty(m, t)` for non-empty t: t's first character
names an option of m with getArgs ≥ 2 or UNLIMITED. Nothing changes the Options.
Concerns (stated, as the scan finds them reachable through the boundary type CommandLine, not
used here): io:filesystem, io:stderr, network:java.net.URL.<init>. SKETCH: see harvest/lean/Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Contracts
open JVM Architect.Cli

def TOKENS : String := "org.apache.commons.cli.Tokens"
def OPTSd : String := "Lorg/apache/commons/cli/Options;"

def unquote (s : String) : String :=
  if s.length ≥ 2 ∧ s.startsWith "\"" ∧ s.endsWith "\"" ∧ '"' ∉ ((s.drop 1).dropRight 1).toList
  then (s.drop 1).dropRight 1 else s

def longPrefix (m : OptsView) (t : String) : Option String :=
  let u := strip t
  ((List.range (u.length - 1)).reverse.filter (· ≥ 2)).findSome? fun i =>
    let p := u.take i
    if (m.byLong.lookup p).isSome then some p else none

def isOption (m : OptsView) (t : String) : Bool :=
  let head := (t.splitOn "=").head!
  let name := head.drop 1
  t.startsWith "-" && t.length ≥ 2 &&
  (!(m.matching head).isEmpty || (!t.startsWith "--" && (longPrefix m t).isSome) ||
   (m.byKey.lookup name).isSome || (name ≠ "" && (m.byKey.lookup (name.take 1)).isSome))

def TokensAt : Program → Prop := fun P => ∀ h,
  (∀ s, ∃ o, RunsEntry P ⟨TOKENS, "strip", "(" ++ STRd ++ ")" ++ STRd⟩ [Jopt s] h o ∧ ∃ h', o = .ret (Jopt (s.map strip)) h') ∧
  (∀ s, ∃ o, RunsEntry P ⟨TOKENS, "unquote", "(" ++ STRd ++ ")" ++ STRd⟩ [Jstr s] h o ∧ ∃ h', o = .ret (Jstr (unquote s)) h') ∧
  (∀ mv m t, OptsReads P h mv m → ∃ o, RunsEntry P ⟨TOKENS, "isArgument", "(" ++ OPTSd ++ STRd ++ ")Z"⟩ [mv, Jstr t] h o ∧
     ∃ h', o = .ret (.bool (!isOption m t || ParsesAsDouble t)) h' ∧ OptsReads P h' mv m) ∧
  (∀ mv m t, OptsReads P h mv m → ∃ o, RunsEntry P ⟨TOKENS, "longPrefix", "(" ++ OPTSd ++ STRd ++ ")" ++ STRd⟩ [mv, Jstr t] h o ∧
     ∃ h', o = .ret (Jopt (longPrefix m t)) h' ∧ OptsReads P h' mv m) ∧
  (∀ mv m t, OptsReads P h mv m → t ≠ "" → ∃ o, RunsEntry P ⟨TOKENS, "isJavaProperty", "(" ++ OPTSd ++ STRd ++ ")Z"⟩ [mv, Jstr t] h o ∧
     ∃ h', o = .ret (.bool ((m.byKey.lookup (t.take 1)).any fun v => v.args ≥ 2 || v.args == UNLIMITED)) h' ∧ OptsReads P h' mv m)

def TokensC : (Env → Program) → Prop := fun Q => ∀ env, TokensAt (Q env)

end Architect.Contracts
