/-
Root statement R14 (wave W1). CommandLine.Builder: addOption and addArg return the builder
with the item added last; build returns the command line built so far (E126).
Evidence: E126. SKETCH: see Parse.lean.
-/
import JVM
import Architect.Parse

namespace Architect.Roots
open JVM Architect.Cli Architect.Parse

def R14 : (Env → Program) → Prop := fun Q =>
  Root ⟨CLB, "addOption", "(" ++ OPTd ++ ")Lorg/apache/commons/cli/CommandLine$Builder;"⟩ (fun P h args o =>
    ∀ b x c v, args = [b, x] → BuilderReads P h b c → Reads P h x v →
      ∃ h', o = .ret b h' ∧ BuilderReads P h' b { c with options := c.options ++ [v] }) Q ∧
  Root ⟨CLB, "addArg", "(" ++ STRd ++ ")Lorg/apache/commons/cli/CommandLine$Builder;"⟩ (fun P h args o =>
    ∀ b s c, args = [b, Jstr s] → BuilderReads P h b c →
      ∃ h', o = .ret b h' ∧ BuilderReads P h' b { c with args := c.args ++ [s] }) Q ∧
  Root ⟨CLB, "build", "()" ++ CLd⟩ (fun P h args o =>
    ∀ b c, args = [b] → BuilderReads P h b c → ∃ v h', o = .ret v h' ∧ CmdReads P h' v c) Q

end Architect.Roots
