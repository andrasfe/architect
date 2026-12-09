/-
Root statement R19 (wave W2). The options table: renderOptions appends, for every option in the
comparator's order, the left padding, "-opt" with ",--long" or the padding and "--long", the
argument name, padded to the widest such column, the description padding and the description
wrapped with later lines indented to that column, joined by the formatter's new line, to the
buffer it is given and returns it (E210); printOptions prints that, then a line separator
(E208). The rendered text is the original's. Evidence: E208, E210. SKETCH: see Help.lean.
-/
import JVM
import Architect.Help

namespace Architect.Roots
open JVM Architect.Cli Architect.Help

def R19 : (Env → Program) → Prop := fun Q =>
  Root ⟨HF, "renderOptions", "(" ++ SBd ++ "I" ++ "Lorg/apache/commons/cli/Options;II)" ++ SBd⟩ (fun _ h args o =>
    WidthAtLeast 2 args → OriginalOutcome h args o ∧ ReturnsArg 1 o) Q ∧
  Root ⟨HF, "printOptions", "(" ++ PWd ++ "ILorg/apache/commons/cli/Options;II)V"⟩ (fun P h args o =>
    WidthAtLeast 2 args → Printed P o (args.get! 1) (RenderedOptions P h args ++ LineSeparator)) Q

end Architect.Roots
