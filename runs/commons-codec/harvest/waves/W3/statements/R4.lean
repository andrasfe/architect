/-
Root statement R4 (wave W3, written by `architect scaffold --recorded`): of the calls
the original's own tests make at this wave's entries (cases.json), each one that Lean's observers
can state (0 of 158: primitives, strings, byte and char arrays, null, exceptions
by class) has the original's outcome in every heap a client can be in, on any arguments with
its arguments' contents. The other 158 (objects the tests built, other values, classes with static
state a client may change) are checked by
the oracle alone, which compares every case with the original. Evidence: the entries' Javadoc and
the test classes the recorder ran (E145, E146, E147, ...).
-/
import ArchLib

open JVM Architect

namespace Stmt

/-- The recorded calls Lean's observers can state, with the original's outcomes. -/
def cases : List Architect.Case :=
  []

def body (w : World) (h : Heap) : Prop := Recorded cases w h

end Stmt
