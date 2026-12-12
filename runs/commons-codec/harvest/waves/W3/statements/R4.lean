/-
Root statement R4 (wave W3, written by `architect scaffold --recorded`): of the calls
the original's own tests make at this wave's entries (cases.json), each one that Lean's observers
can state (4 of 158: primitives, strings, byte and char arrays, null, exceptions
by class) has the original's outcome in every heap a client can be in, on any arguments with
its arguments' contents. The other 154 (objects the tests built, other values) are checked by
the oracle alone, which compares every case with the original. Evidence: the entries' Javadoc and
the test classes the recorder ran (E145, E146, E147, ...).
-/
import ArchLib

open JVM Architect

namespace Stmt

/-- The recorded calls Lean's observers can state, with the original's outcomes. -/
def cases0 : List Architect.Case := [
  ⟨"org/apache/commons/codec/net/QuotedPrintableCodec.encodeQuotedPrintable:(Ljava/util/BitSet;[B)[B", [Architect.Arg.null, Architect.Arg.bytes [49, 43, 49, 32, 61, 32, 50]], Architect.Out.bytes (Architect.B "312b31203d33442032")⟩,
  ⟨"org/apache/commons/codec/net/QuotedPrintableCodec.decodeQuotedPrintable:([B)[B", [Architect.Arg.null], Architect.Out.null⟩,
  ⟨"org/apache/commons/codec/net/URLCodec.encodeUrl:(Ljava/util/BitSet;[B)[B", [Architect.Arg.null, Architect.Arg.bytes (Architect.B "48656c6c6f20746865726521")], Architect.Out.bytes (Architect.B "48656c6c6f2b7468657265253231")⟩,
  ⟨"org/apache/commons/codec/net/URLCodec.decodeUrl:([B)[B", [Architect.Arg.null], Architect.Out.null⟩]

def cases : List Architect.Case :=
  cases0

def body (w : World) (h : Heap) : Prop := Recorded cases w h

end Stmt
