import Lean
/-!
architect's kernel check (DESIGN.md §17.18), run as `lean --run Kcheck.lean NONCE NAME KIND
TRUSTED... -- CHECKED...`. It imports the compiled modules without running any of their code
(no environment extensions, no initialisers), sends every constant of the CHECKED modules to
the kernel again on top of the TRUSTED ones, and reports NAME's type against the expected one
(KIND `holds`: `Architect.HoldsOnCode Stmt.body Code.table Code.entries`; `body`:
`Architect.World → JVM.Heap → Prop`), the module each name comes from and the axioms NAME uses.
Nothing a checked file did while it compiled (an elaborator that added a declaration unchecked,
say) survives: only what the kernel accepts here counts.
-/
open Lean

partial def axiomsOf (env : Environment) (n : Name) : StateT (NameSet × Array Name) IO Unit := do
  if (← get).1.contains n then return
  modify fun (s, a) => (s.insert n, a)
  let some ci := env.find? n | throw (IO.userError s!"unknown constant {n}")
  if ci matches .axiomInfo _ then modify fun (s, a) => (s, a.push n)
  for m in ci.type.getUsedConstants do axiomsOf env m
  if let some v := ci.value? (allowOpaque := true) then
    for m in v.getUsedConstants do axiomsOf env m

def main (args : List String) : IO UInt32 := do
  -- args: nonce name kind trusted-modules... -- untrusted-modules...
  let nonce :: name :: kind :: rest := args | return 2
  let trustedMods := rest.takeWhile (· != "--")
  let allMods := trustedMods ++ (rest.dropWhile (· != "--")).drop 1
  initSearchPath (← findSysroot)
  let imp (ms : List String) : Array Import := ms.toArray.map fun m => { module := m.toName }
  let trusted ← importModules (imp trustedMods) {} (loadExts := false)
  let full ← importModules (imp allMods) {} (loadExts := false)
  let mut new : Std.HashMap Name ConstantInfo := {}
  for (n, ci) in full.constants.toList do
    if !trusted.contains n then
      -- unsafe and partial constants (also the `_unsafe_rec` copies Lean makes of every
      -- recursive def) are left out, as the kernel's replay leaves them out: a safe theorem
      -- cannot use one, and a partial def is an opaque constant to the kernel
      new := new.insert n ci
  let env ← try (Environment.ofKernelEnv <$> trusted.toKernelEnv.replay new) catch e => do
    IO.println s!"architect-{nonce}-fail kernel {e}"; return 1
  let origin (n : Name) : String := match trusted.getModuleIdxFor? n with
    | some i => (trusted.header.moduleNames[i.toNat]!).toString
    | none => if new.contains n then "(checked)" else "-"
  let some ci := env.find? name.toName | do IO.println s!"architect-{nonce}-fail no {name}"; return 1
  let want : Expr := if kind == "holds" then
      mkApp3 (mkConst `Architect.HoldsOnCode) (mkConst `Stmt.body) (mkConst `Code.table) (mkConst `Code.entries)
    else .forallE `w (mkConst `Architect.World) (.forallE `h (mkConst `JVM.Heap) (mkSort .zero) .default) .default
  match Kernel.isDefEq env {} ci.type want with
  | .ok true => pure ()
  | _ => IO.println s!"architect-{nonce}-fail {name} has type {ci.type}"; return 1
  if kind == "holds" && !(ci matches .thmInfo _) then
    IO.println s!"architect-{nonce}-fail {name} is not a theorem"; return 1
  for n in [name.toName, `Stmt.body, `Code.table, `Code.entries, `Architect.HoldsOnCode, `Architect.World, `JVM.Heap] do
    IO.println s!"architect-{nonce}-origin {n} {origin n}"
  let (_, _, ax) ← (axiomsOf env name.toName).run ({}, #[])
  IO.println s!"architect-{nonce}-axioms {ax.toList}"
  IO.println s!"architect-{nonce}-replayed {new.size}"
  IO.println s!"architect-{nonce}-ok"
  return 0
