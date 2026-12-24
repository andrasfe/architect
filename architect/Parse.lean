import Lean
/-!
architect's syntax check (DESIGN.md §17.18), run as `lean --run Parse.lean NONCE FILE...`. Lean's
own parser, with only the trusted modules' syntax (ArchLib, which imports the model), reads each
file without elaborating anything, and prints every atom (keyword or symbol), identifier and
syntax kind, every parse error, and every namespace that has scoped syntax (which `open` or
`namespace` would switch on while the file really compiles). architect then decides on what
Lean read, never on its own reading of the text.
-/
open Lean

/-- Every atom, identifier and kind of `stx`; identifiers under an `open` or `namespace` are
also reported as `opens`, since those switch on scoped syntax. -/
partial def walk (stx : Syntax) (out : IO.Ref (Array String)) (opens : Bool := false) : IO Unit := do
  match stx with
  | .atom _ v => out.modify (·.push s!"atom {v}")
  | .ident _ _ n _ =>
    out.modify (·.push s!"ident {n}")
    if opens then out.modify (·.push s!"opens {n}")
  | .node _ k args =>
    out.modify (·.push s!"kind {k}")
    -- a doc comment's text is one atom of prose
    if k == `Lean.Parser.Command.docComment then return
    let o := opens || (k.toString.splitOn "open").length > 1 || (k.toString.splitOn "namespace").length > 1
    for a in args do walk a out o
  | .missing => out.modify (·.push "missing")

unsafe def main (args : List String) : IO UInt32 := do
  let nonce :: files := args | return 2
  initSearchPath (← findSysroot)
  enableInitializersExecution
  let env ← importModules #[{ module := `ArchLib }] {} (loadExts := true)
  for (ns, _) in (Parser.parserExtension.ext.getState env).scopedEntries.map.toList do
    IO.println s!"architect-{nonce}-scoped {ns}"
  for f in files do
    let input ← IO.FS.readFile f
    let ictx := Parser.mkInputContext input f
    let (hdr, mps, msgs) ← Parser.parseHeader ictx
    let out ← IO.mkRef #[]
    walk hdr out
    let mut mps := mps
    let mut msgs := msgs
    let pmctx : Parser.ParserModuleContext := { env, options := {} }
    repeat
      let (stx, mps', msgs') := Parser.parseCommand ictx pmctx mps msgs
      mps := mps'; msgs := msgs'
      walk stx out
      if Parser.isTerminalCommand stx then break
    if msgs.hasErrors then
      for m in msgs.toList do
        IO.println s!"architect-{nonce}-error {f}: {(← m.toString).replace "\n" " "}"
    for l in (← out.get) do
      IO.println s!"architect-{nonce}-{f}|{l}"
  IO.println s!"architect-{nonce}-ok"
  return 0
