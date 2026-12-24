/-
N2's contract (DESIGN.md §3.8), under N0 (the option model): the type codes of option
patterns. `valueClass(c)` is the class `ValueClass c` of R9 names ('@' Object, ':' String,
'%' Number, '+' Class, '#' Date, '<' FileInputStream, '>' File, '*' File[], '/' URL), null for
any other character; `isCode(c)` holds for those characters and '!'.
SKETCH: see harvest/lean/Cli.lean and R9.
-/
import JVM
import Architect.Cli

namespace Architect.Contracts
open JVM Architect.Cli

def PATTERNS : String := "org.apache.commons.cli.Patterns"

def Code : Char → Option String
  | '@' => some "java.lang.Object" | ':' => some "java.lang.String" | '%' => some "java.lang.Number"
  | '+' => some "java.lang.Class" | '#' => some "java.util.Date" | '<' => some "java.io.FileInputStream"
  | '>' => some "java.io.File" | '*' => some "[Ljava.io.File;" | '/' => some "java.net.URL" | _ => none

def PatternsAt : Program → Prop := fun P => ∀ h c,
  (∃ o, RunsEntry P ⟨PATTERNS, "valueClass", "(C)Ljava/lang/Class;"⟩ [.char c.toNat] h o ∧
     ∃ h' r, o = .ret r h' ∧ ClassNamed P h' r (Code c)) ∧
  (∃ o, RunsEntry P ⟨PATTERNS, "isCode", "(C)Z"⟩ [.char c.toNat] h o ∧
     ∃ h', o = .ret (.bool ((Code c).isSome || c == '!')) h')

/-- For every environment. -/
def PatternsC : (Env → Program) → Prop := fun Q => ∀ env, PatternsAt (Q env)

end Architect.Contracts
