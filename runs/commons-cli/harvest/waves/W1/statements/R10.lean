/-
Root statement R10 (wave W1). DefaultParser.parse, all four overloads (options, arguments,
optional default properties, optional stopAtNonOption): returns a well-formed command line or
throws one of the ParseExceptions the Javadoc names, only under its condition (E101, E102,
E103, E104, E105, E106, E107, E108); the exact command line or exception is the original's.
The arguments array is not changed. What the Options read afterwards is left open.
Evidence: E101–E108. SKETCH: see Parse.lean.
-/
import JVM
import Architect.Parse

namespace Architect.Roots
open JVM Architect.Cli Architect.Parse

def R10 : (Env → Program) → Prop := fun Q =>
  ∀ d ∈ ["(" ++ OPTSd ++ SAd ++ ")" ++ CLd, "(" ++ OPTSd ++ SAd ++ PROPd ++ ")" ++ CLd,
         "(" ++ OPTSd ++ SAd ++ "Z)" ++ CLd, "(" ++ OPTSd ++ SAd ++ PROPd ++ "Z)" ++ CLd],
  Root ⟨PKG ++ "DefaultParser", "parse", d⟩ (fun P h args o =>
    ∀ m toks props, OptsReadsArgs P h args m toks props →
      ParseOutcome P m toks props (OriginalOutcome h args) o ∧ ArgsUnchanged P h args o) Q

end Architect.Roots
