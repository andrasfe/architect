import Lean
/-!
architect's list of Lean's syntax words (DESIGN.md §17.18), run as `lean --run Syntax.lean
MODULE...` with the trusted modules (ArchLib, which imports the model): every token, and the
first word of every parser of every syntax category (commands, terms, tactics, ...). Statements
and proofs may use only the words in gates.SYNTAX_ALLOWED among them.
-/
open Lean
unsafe def main (args : List String) : IO UInt32 := do
  initSearchPath (← findSysroot)
  enableInitializersExecution
  let env ← importModules (args.toArray.map fun m => { module := m.toName }) {} (loadExts := true)
  let st := Parser.parserExtension.getState env
  for t in st.tokens.values do
    IO.println s!"token {t}"
  for (cat, c) in st.categories.toList do
    for (k, _) in c.tables.leadingTable.toList do
      IO.println s!"lead {cat} {k}"
    for (k, _) in c.tables.trailingTable.toList do
      IO.println s!"trail {cat} {k}"
  return 0
