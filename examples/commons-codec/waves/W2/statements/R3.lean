/-
Root statement R3 (wave W2, written by `architect scaffold --recorded`): of the calls
the original's own tests make at this wave's entries (cases.json), each one that Lean's observers
can state (0 of 738: primitives, strings, byte and char arrays, null, exceptions
by class) has the original's outcome in every heap a client can be in, on any arguments with
its arguments' contents. The other 738 (objects the tests built, other values, classes with static
state a client may change) are checked by
the oracle alone, which compares every case with the original. Evidence: the entries' Javadoc and
the test classes the recorder ran (E91, E92, E93, ...).
-/
import ArchLib

open JVM Architect

namespace Stmt

/-- The recorded calls Lean's observers can state, with the original's outcomes. -/
def cases : List Architect.Case :=
  []

def body (w : World) (h : Heap) : Prop := Recorded cases w h

end Stmt
