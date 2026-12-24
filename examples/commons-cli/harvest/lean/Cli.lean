/-
Shared definitions of the root statements of the Commons CLI 1.4 run (harvest: the option
model, R1-R9; the waves add their own files).

SKETCH. Not elaborated (the environment that wrote it has no Lean elaboration of jvm2lean's
`JVM` library against these names); its digest is pinned (source-closure-v1), so nothing in
it can change silently. It uses `RunsEntry` and `Resolves` (jvm2lean #1, #2), `Client` (#8,
still open), and the sketch names `Outcome.heap` and `JStr`.

Every object is read through the boundary's observers, never its fields: an `Option` is the
record its getters return (`OptView`), an `Options` the views of its options in order, its
required keys and groups and its long names (`OptsView`), an `OptionGroup` its member names,
selection and required flag (`GroupView`). Two programs with different representations satisfy
the same statements.
-/
import JVM

namespace Architect.Cli
open JVM

def PKG : String := "org.apache.commons.cli."
def OPT : String := PKG ++ "Option"
def OPTd : String := "Lorg/apache/commons/cli/Option;"
def OPTS : String := PKG ++ "Options"
def GRP : String := PKG ++ "OptionGroup"
def BLD : String := PKG ++ "Option$Builder"
def STRd : String := "Ljava/lang/String;"
def IAE : String := "java.lang.IllegalArgumentException"
def UOE : String := "java.lang.UnsupportedOperationException"
def IOOBE : String := "java.lang.IndexOutOfBoundsException"
def ASE : String := PKG ++ "AlreadySelectedException"

/-- Option.UNINITIALIZED and Option.UNLIMITED_VALUES. -/
def UNINIT : Int := -1
def UNLIMITED : Int := -2

/-- What a client reads of an option through its getters. `type` is the name of the class
    `getType()` returns, or none for null. -/
structure OptView where
  opt : Option String
  lng : Option String
  desc : Option String
  argName : Option String
  args : Int
  required : Bool
  optionalArg : Bool
  sep : Nat
  type : Option String
  values : List String

def OptView.key (v : OptView) : Option String := v.opt.orElse (fun _ => v.lng)
def OptView.hasArg (v : OptView) : Bool := v.args > 0 || v.args == UNLIMITED
def OptView.hasArgs (v : OptView) : Bool := v.args > 1 || v.args == UNLIMITED

/-- `v` is an Option that reads as `o` in heap `h` (every getter, run on it). -/
def Reads (P : Program) (h : Heap) (v : Value) (o : OptView) : Prop :=
  Observes P h v OPT [("getOpt", "()" ++ STRd, Jopt o.opt), ("getLongOpt", "()" ++ STRd, Jopt o.lng),
    ("getDescription", "()" ++ STRd, Jopt o.desc), ("getArgName", "()" ++ STRd, Jopt o.argName),
    ("getArgs", "()I", .int o.args), ("isRequired", "()Z", .bool o.required),
    ("hasOptionalArg", "()Z", .bool o.optionalArg), ("getValueSeparator", "()C", .char o.sep),
    ("getType", "()Ljava/lang/Object;", Jclass o.type), ("getValuesList", "()Ljava/util/List;", Jlist o.values)]

/-- The name rule (OptionValidator): null passes; one character must be a Java identifier
    part, '?' or '@'; a longer name must be Java identifier parts only. -/
def ValidName : Option String → Prop
  | none => True
  | some s => (s.length = 1 ∧ (JavaIdentPart (s.get 0) ∨ s.get 0 = '?' ∨ s.get 0 = '@')) ∨
              (s.length ≠ 1 ∧ ∀ c ∈ s.toList, JavaIdentPart c)

/-- Strip at most two leading hyphens ("--x" → "x", "-x" → "x"). -/
def strip (s : String) : String :=
  if s.startsWith "--" then s.drop 2 else if s.startsWith "-" then s.drop 1 else s

/-- The debugging form of Option.toString. -/
def dump (o : OptView) : String :=
  "[ option: " ++ JNull o.opt ++ (match o.lng with | some l => " " ++ l | none => "") ++ " " ++
  (if o.hasArgs then "[ARG...]" else if o.hasArg then " [ARG]" else "") ++ " :: " ++ JNull o.desc ++
  (match o.type with | some t => " :: " ++ ClassToString t | none => "") ++ " ]"

/-- An OptionGroup as read: member keys in insertion order (a re-added key keeps its place),
    the selected key, and whether it is required. -/
structure GroupView where
  members : List OptView
  selected : Option String
  required : Bool

/-- An Options as read: its options keyed by key in insertion order, long names in order of
    first insertion, the required list (keys and groups), and the group of each key. -/
structure OptsView where
  byKey : List (String × OptView)
  byLong : List (String × OptView)
  required : List (String ⊕ GroupView)
  groups : List (String × GroupView)

def OptsView.lookup (m : OptsView) (s : String) : Option OptView :=
  (m.byKey.lookup (strip s)).orElse (fun _ => m.byLong.lookup (strip s))

/-- Options.addOption(o): the long name maps to o, a required o moves its key to the end of
    the required list, and the key maps to o (in place if present). -/
def OptsView.add (m : OptsView) (o : OptView) (k : String) : OptsView :=
  { m with byKey := upsert m.byKey k o,
           byLong := (match o.lng with | some l => upsert m.byLong l o | none => m.byLong),
           required := if o.required then (m.required.filter (· ≠ .inl k)) ++ [.inl k] else m.required }

/-- Options.getMatchingOptions(s): the long name itself when it is one, else every long name
    with that prefix, in order. -/
def OptsView.matching (m : OptsView) (s : String) : List String :=
  if (m.byLong.lookup (strip s)).isSome then [strip s]
  else (m.byLong.map Prod.fst).filter (·.startsWith (strip s))

/-- For every client state and environment, entry `e` on arguments the client holds as the
    views `pre` terminates with an outcome satisfying `spec`, and every argument the spec does
    not change reads the same afterwards (the frame). -/
def Root (e : EntrySig) (spec : Program → Heap → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  fun Q => ∀ env h args, Client (Q env) h args →
    ∃ o, RunsEntry (Q env) e args h o ∧ spec (Q env) h args o

end Architect.Cli
