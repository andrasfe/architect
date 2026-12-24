/-
Root statement R13 (wave W1). The queries of a command line: hasOption (by name with up to two
leading hyphens, or by character) (E114); getOptionValue, with and without a default (E115);
getOptionValues (E116); getOptionProperties (E117, E120); getArgs and getArgList (E118);
getOptions; getParsedOptionValue and getOptionObject (E119). Every answer is the original's;
a value getter called with a hyphenated name is left open. Evidence: E114–E120.
SKETCH: see Parse.lean.
-/
import JVM
import Architect.Parse

namespace Architect.Roots
open JVM Architect.Cli Architect.Parse

def R13 : (Env → Program) → Prop := fun Q =>
  ∀ e ∈ CommandLineQueries,
  Root e (fun P h args o => ∀ c name, CmdReadsArgs P h args c name →
    (¬ Hyphenated name ∨ e.name = "hasOption" → OriginalOutcome h args o) ∧ ArgsUnchanged P h args o) Q

end Architect.Roots
