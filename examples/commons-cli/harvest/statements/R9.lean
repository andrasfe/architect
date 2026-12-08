/-
Root statement R9. PatternOptionBuilder: getValueClass maps '@' Object, ':' String, '%' Number,
'+' Class, '#' Date, '<' FileInputStream, '>' File, '*' File[], '/' URL, any other character to
null; isValueCode is those characters and '!'; parsePattern(p) reads p left to right: a
character that is not a code starts a new option of that name (one that breaks the name rule
throws IllegalArgumentException), '!' makes it required and a type code gives it that type and
one argument; options are added in order (E31, E32).
Evidence: E31, E32. SKETCH: see Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Roots
open JVM Architect.Cli

def ValueClass : Char → Option String
  | '@' => some "java.lang.Object" | ':' => some "java.lang.String" | '%' => some "java.lang.Number"
  | '+' => some "java.lang.Class" | '#' => some "java.util.Date" | '<' => some "java.io.FileInputStream"
  | '>' => some "java.io.File" | '*' => some "[Ljava.io.File;" | '/' => some "java.net.URL" | _ => none

def IsCode (c : Char) : Bool := (ValueClass c).isSome || c == '!'

def R9 : (Env → Program) → Prop := fun Q =>
  Root ⟨PKG ++ "PatternOptionBuilder", "getValueClass", "(C)Ljava/lang/Object;"⟩ (fun P h args o => ∀ c, args = [.char c.toNat] →
    ∃ h' r, o = .ret r h' ∧ ClassNamed P h' r (ValueClass c)) Q ∧
  Root ⟨PKG ++ "PatternOptionBuilder", "isValueCode", "(C)Z"⟩ (fun _ _ args o => ∀ c, args = [.char c.toNat] →
    ∃ h', o = .ret (.bool (IsCode c)) h') Q ∧
  Root ⟨PKG ++ "PatternOptionBuilder", "parsePattern", "(" ++ STRd ++ ")Lorg/apache/commons/cli/Options;"⟩ (fun P h args o =>
    ∀ p, args = [Jstr p] → (PatternFails p → o.throwsExactly IAE) ∧
      (¬ PatternFails p → ∃ h' r, o = .ret r h' ∧ OptsReads P h' r (PatternOptions p))) Q

end Architect.Roots
