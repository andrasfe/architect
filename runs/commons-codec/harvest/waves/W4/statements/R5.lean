/-
Root statement R5 (wave W4, written by `architect scaffold --recorded`): of the calls
the original's own tests make at this wave's entries (cases.json), each one that Lean's observers
can state (2 of 25: primitives, strings, byte and char arrays, null, exceptions
by class) has the original's outcome in every heap a client can be in, on any arguments with
its arguments' contents. The other 23 (objects the tests built, other values, classes with static
state a client may change) are checked by
the oracle alone, which compares every case with the original. Evidence: the entries' Javadoc and
the test classes the recorder ran (E210, E212, E213, ...).
-/
import ArchLib

open JVM Architect

namespace Stmt

/-- The recorded calls Lean's observers can state, with the original's outcomes. -/
def cases0 : List Architect.Case := [
  ⟨"org/apache/commons/codec/digest/DigestUtils.md5:([B)[B", [Architect.Arg.bytes (Architect.B "7468697320697320736f6d6520737472696e672074686174206973206c6f6e676572207468616e2031362063686172616374657273")], Architect.Out.bytes (Architect.B "68a739253385918cb8a8de7e82f873aa")⟩,
  ⟨"org/apache/commons/codec/digest/DigestUtils.md5:([B)[B", [Architect.Arg.bytes (Architect.B "6c656e677468203c203136")], Architect.Out.bytes (Architect.B "2093c2e83c75a945afead6793912db0d")⟩]

def cases : List Architect.Case :=
  cases0

def body (w : World) (h : Heap) : Prop := Recorded cases w h

end Stmt
