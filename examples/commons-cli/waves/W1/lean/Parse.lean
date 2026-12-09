/-
Shared definitions of the root statements R10–R16 (wave W1) of the Commons CLI 1.4 run: the
four command-line parsers (DefaultParser and the legacy Parser with Basic, Gnu and Posix
flattening), CommandLine and its Builder, and TypeHandler's conversions.

SKETCH, like Cli.lean: not elaborated here; its digest is pinned (source-closure-v1). It uses
`RunsEntry` (jvm2lean #1), `Client` (#8, open) and the sketch names `Outcome.heap`, `Jstr`,
`Jarr`, `Jlist`, `Jprops`.

A command line is read through its getters only: `getOptions` (the parsed options, in order,
each read as an `OptView` with its values) and `getArgList` (the left-over arguments).
-/
import JVM
import Architect.Cli

namespace Architect.Parse
open JVM Architect.Cli

def CL : String := PKG ++ "CommandLine"
def CLd : String := "Lorg/apache/commons/cli/CommandLine;"
def CLB : String := PKG ++ "CommandLine$Builder"
def OPTSd : String := "Lorg/apache/commons/cli/Options;"
def SAd : String := "[Ljava/lang/String;"
def PROPd : String := "Ljava/util/Properties;"
def TH : String := PKG ++ "TypeHandler"
def PE : String := PKG ++ "ParseException"
def UNREC : String := PKG ++ "UnrecognizedOptionException"
def AMB : String := PKG ++ "AmbiguousOptionException"
def MISSO : String := PKG ++ "MissingOptionException"
def MISSA : String := PKG ++ "MissingArgumentException"

/-- What a client reads of a command line. -/
structure CmdView where
  options : List OptView
  args : List String

/-- `v` is a CommandLine that reads as `c` in heap `h`. -/
def CmdReads (P : Program) (h : Heap) (v : Value) (c : CmdView) : Prop :=
  Observes P h v CL [("getOptions", "()[" ++ OPTd, Jarr (c.options.map OptValue)),
    ("getArgList", "()Ljava/util/List;", Jlist c.args)]

/-- A token piece: a substring of some token of the argument vector. -/
def PieceOf (toks : List String) (s : String) : Prop := ∃ t ∈ toks, s.isInfixOf t

/-- The command line a parse may return for options `m` and tokens `toks`: every parsed
    option is an option of `m` (both names agree) with no more values than it takes, every
    left-over argument is a piece of a token, and every token after the first "--" is one of
    the last left-over arguments, in order. -/
def Wellformed (m : OptsView) (toks : List String) (c : CmdView) : Prop :=
  (∀ o ∈ c.options, ∃ k, m.lookup k = some { o with values := (m.lookup k).get!.values } ∧
     (o.args ≥ 0 → o.values.length ≤ o.args.toNat)) ∧
  (∀ a ∈ c.args, PieceOf toks a) ∧
  (∀ rest, (∃ pre, toks = pre ++ "--" :: rest ∧ "--" ∉ pre) → c.args.drop (c.args.length - rest.length) = rest)

/-- The exception a parse may throw, and only when its condition holds. -/
def ParseFailure (m : OptsView) (toks : List String) (props : List (String × String)) (x : String) : Prop :=
  (x = UNREC → ∃ t ∈ toks ++ props.map Prod.fst, (m.lookup t).isNone) ∧
  (x = AMB → ∃ t ∈ toks, (m.matching t).length ≥ 2) ∧
  (x = MISSO → m.required ≠ []) ∧
  (x = MISSA → ∃ o ∈ m.byKey.map Prod.snd, o.hasArg) ∧
  (x = ASE → m.groups ≠ []) ∧
  x ∈ [UNREC, AMB, MISSO, MISSA, ASE]

/-- The outcome of a parse: the command line the original computes (pinned by comparison,
    `Exact`), well formed, or the original's ParseException, allowed by `ParseFailure`. -/
def ParseOutcome (P : Program) (m : OptsView) (toks : List String) (props : List (String × String))
    (exact : Outcome → Prop) (o : Outcome) : Prop :=
  exact o ∧
  ((∃ v h' c, o = .ret v h' ∧ CmdReads P h' v c ∧ Wellformed m toks c) ∨
   (∃ x, o.throwsExactly x ∧ ParseFailure m toks props x))

end Architect.Parse
