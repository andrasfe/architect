/-
Root statement R11 (wave W1). Parser.parse (the legacy parsers Basic, Gnu and Posix), all four
overloads: the same as R10 for DefaultParser (E101, E109, E104–E108); the exact command line
or exception is the original's. Evidence: E101, E104–E109. SKETCH: see Parse.lean.
-/
import JVM
import Architect.Parse

namespace Architect.Roots
open JVM Architect.Cli Architect.Parse

def R11 : (Env → Program) → Prop := fun Q =>
  ∀ d ∈ ["(" ++ OPTSd ++ SAd ++ ")" ++ CLd, "(" ++ OPTSd ++ SAd ++ PROPd ++ ")" ++ CLd,
         "(" ++ OPTSd ++ SAd ++ "Z)" ++ CLd, "(" ++ OPTSd ++ SAd ++ PROPd ++ "Z)" ++ CLd],
  Root ⟨PKG ++ "Parser", "parse", d⟩ (fun P h args o =>
    ∀ m toks props, OptsReadsArgs P h args m toks props →
      ParseOutcome P m toks props (OriginalOutcome h args) o ∧ ArgsUnchanged P h args o) Q

end Architect.Roots
