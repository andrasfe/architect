/-
Shared definitions of the root statements R17–R20 (wave W2) of the Commons CLI 1.4 run: the
help formatter (`HelpFormatter`), its settings, wrapping text, the options table, usage lines
and the whole help, printed to a given PrintWriter.

SKETCH, like Cli.lean: not elaborated here; its digest is pinned (source-closure-v1). It uses
`RunsEntry` (jvm2lean #1), `Client` (#8, open) and the sketch names `Outcome.heap`, `Jstr`,
`Printed` (what a PrintWriter over a StringWriter received) and `Original` (the original
program's outcome on the same call, which pins a result by comparison).
-/
import JVM
import Architect.Cli

namespace Architect.Help
open JVM Architect.Cli

def HF : String := PKG ++ "HelpFormatter"
def SBd : String := "Ljava/lang/StringBuffer;"
def PWd : String := "Ljava/io/PrintWriter;"

/-- The settings a client reads through the getters. -/
structure Settings where
  width : Int
  leftPad : Int
  descPad : Int
  syntaxPrefix : Option String
  newLine : Option String
  optPrefix : Option String
  longOptPrefix : Option String
  longOptSeparator : Option String
  argName : Option String
  comparator : Value

/-- `v` is a formatter that reads as `s` in heap `h`. -/
def HelpReads (P : Program) (h : Heap) (v : Value) (s : Settings) : Prop :=
  Observes P h v HF [("getWidth", "()I", .int s.width), ("getLeftPadding", "()I", .int s.leftPad),
    ("getDescPadding", "()I", .int s.descPad), ("getSyntaxPrefix", "()" ++ STRd, Jopt s.syntaxPrefix),
    ("getNewLine", "()" ++ STRd, Jopt s.newLine), ("getOptPrefix", "()" ++ STRd, Jopt s.optPrefix),
    ("getLongOptPrefix", "()" ++ STRd, Jopt s.longOptPrefix),
    ("getLongOptSeparator", "()" ++ STRd, Jopt s.longOptSeparator), ("getArgName", "()" ++ STRd, Jopt s.argName),
    ("getOptionComparator", "()Ljava/util/Comparator;", s.comparator)]

/-- One usage item: "-opt" or "--long", with " <arg>" (the long separator for a long-only
    option) when it takes a value and its argument name is not empty; in brackets unless
    required. -/
def usageItem (s : Settings) (o : OptView) (required : Bool) : String :=
  let name := match o.opt with | some x => "-" ++ x | none => "--" ++ JNull o.lng
  let arg := if o.hasArg ∧ o.argName ≠ some "" then
      (if o.opt = none then JNull s.longOptSeparator else " ") ++ "<" ++ (o.argName.getD (JNull s.argName)) ++ ">"
    else ""
  if required then name ++ arg else "[" ++ name ++ arg ++ "]"

end Architect.Help
