/-
Root statement R18 (wave W2). Wrapping text: renderWrappedText appends the text wrapped at the
width, later lines indented to the tab stop, to the buffer it is given and returns it (E211,
E214); findWrapPos is -1 when the rest fits, else a position after startPos and at most
startPos + width + 1 (E212); createPadding(n) is n spaces for n ≥ 0 and rtrim drops trailing
whitespace (E213); printWrapped prints each line of the text as renderWrappedText renders it,
joined by the formatter's new line, then a line separator (E209). The rendered text and every
result are the original's. A width below 2 is outside the precondition (the original wraps
forever); createPadding of a negative length is left open. Evidence: E209, E211–E214.
SKETCH: see Help.lean.
-/
import JVM
import Architect.Help

namespace Architect.Roots
open JVM Architect.Cli Architect.Help

def R18 : (Env → Program) → Prop := fun Q =>
  ∀ e ∈ TextEntries, Root e (fun P h args o => WidthAtLeast 2 args →
    (¬ NegativePadding e args → OriginalOutcome h args o) ∧ SettingsUnchanged P h args o ∧
    (e.name = "printWrapped" → Printed P o (args.get! 1) (WrappedBlock P h args ++ LineSeparator))) Q

end Architect.Roots
