/-
Root statement R12 (wave W1). flatten(options, arguments, stopAtNonOption): BasicParser returns
its argument array itself (E113); GnuParser and PosixParser return a new array whose tokens
are pieces of the arguments or a hyphenated long name of the options
(PosixParser completes a partial long name), by the rules their Javadoc lists (E110, E111, E112); the exact
tokens are the original's. Evidence: E110–E113. SKETCH: see Parse.lean.
-/
import JVM
import Architect.Parse

namespace Architect.Roots
open JVM Architect.Cli Architect.Parse

def R12 : (Env → Program) → Prop := fun Q =>
  Root ⟨PKG ++ "BasicParser", "flatten", "(" ++ OPTSd ++ SAd ++ "Z)" ++ SAd⟩ (fun _ _ args o =>
    ∃ p a z h', args = [p, _, a, z] ∧ o = .ret a h') Q ∧
  ∀ c ∈ ["GnuParser", "PosixParser"],
  Root ⟨PKG ++ c, "flatten", "(" ++ OPTSd ++ SAd ++ "Z)" ++ SAd⟩ (fun P h args o =>
    OriginalOutcome h args o ∧ ∀ toks m, ArgTokens P h args toks → OptsArg P h args m →
      ∃ r h' out, o = .ret r h' ∧ JStrArray P h' r out ∧ Fresh h r ∧ ∀ s ∈ out, PieceOf toks s ∨ ∃ l ∈ m.byLong.map Prod.fst, s = "-" ++ l ∨ s = "--" ++ l) Q

end Architect.Roots
