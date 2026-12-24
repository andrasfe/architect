/-
  Recorded calls as a statement (DESIGN.md §17.17, §17.18): `architect scaffold --recorded`
  writes, for a wave's root, the calls the original's tests make that observers can state in
  Lean (primitives, strings, byte and char arrays, null, exceptions by class) as a list of
  `Case`s, and the root's body says each of them holds: for every heap a client can be in and
  every set of argument objects with those contents, the call has that outcome.
-/
import ArchLib.Obs

open JVM

namespace Architect

/-- The value of one lower-case hex digit. -/
def hexVal (c : Char) : Nat := if c.toNat < 58 then c.toNat - 48 else c.toNat - 87

/-- Groups of four hex digits as UTF-16 code units (a compact literal for long strings). -/
def hexUnits : List Char → List Nat
  | a :: b :: c :: d :: rest => (((hexVal a * 16 + hexVal b) * 16 + hexVal c) * 16 + hexVal d) :: hexUnits rest
  | _ => []

/-- Pairs of hex digits as bytes, two's complement (a compact literal for long byte arrays). -/
def hexBytes : List Char → List Int
  | a :: b :: rest =>
    (let v := hexVal a * 16 + hexVal b; if v < 128 then (v : Int) else (v : Int) - 256) :: hexBytes rest
  | _ => []

/-- `U "0041"` = [65]: code units written as hex. -/
def U (s : String) : List Nat := hexUnits s.toList

/-- `B "ff01"` = [-1, 1]: bytes written as hex. -/
def B (s : String) : List Int := hexBytes s.toList

/-- An argument of a recorded call, by what a caller can see of it. -/
inductive Arg where
  | int (i : Int)              -- int, boolean (0/1), char, byte, short
  | long (i : Int)
  | null
  | str (us : List Nat)        -- a String's UTF-16 code units
  | bytes (bs : List Int)      -- a byte[]'s elements
  | chars (us : List Nat)      -- a char[]'s elements
deriving Repr

/-- The outcome of a recorded call, by what a caller can see of it. -/
inductive Out where
  | int (i : Int)
  | long (i : Int)
  | null
  | str (us : List Nat)
  | bytes (bs : List Int)
  | chars (us : List Nat)
  | void
  | throws (cls : String)      -- internal form, `java/lang/IllegalArgumentException`
deriving Repr

/-- One recorded call: entry, arguments, outcome. -/
structure Case where
  entry : String
  args : List Arg
  out : Out
deriving Repr

/-- `v` is a value with what argument `a` shows, in heap `h`. -/
def Arg.denotes (h : Heap) : Arg → Value → Prop
  | .int i, v => v = jint i
  | .long i, v => v = jlong i
  | .null, v => IsNull v
  | .str us, v => Str h v us
  | .bytes bs, v => Bytes h v bs
  | .chars us, v => Chars h v us

/-- Values `vs` show the arguments `as`, one for one. -/
def ArgsDenote (h : Heap) : List Arg → List Value → Prop
  | [], [] => True
  | a :: as, v :: vs => a.denotes h v ∧ ArgsDenote h as vs
  | _, _ => False

/-- The call of `e` on `vs` in `h` has outcome `o`, as a caller sees it. -/
def Out.holds (w : World) (e : String) (vs : List Value) (h : Heap) : Out → Prop
  | .int i => ReturnsInt w e vs h i
  | .long i => ReturnsLong w e vs h i
  | .null => ReturnsNull w e vs h
  | .str us => Returns w e vs h fun v h' => Str h' v us
  | .bytes bs => ReturnsBytes w e vs h bs
  | .chars us => Returns w e vs h fun v h' => Chars h' v us
  | .void => ReturnsVoid w e vs h
  | .throws n => Throws w e vs h n

/-- The recorded call holds in heap `h`: on any arguments with its arguments' contents. -/
def Case.holds (w : World) (h : Heap) (c : Case) : Prop :=
  ∀ vs, ArgsDenote h c.args vs → c.out.holds w c.entry vs h

/-- Every recorded call holds in heap `h`. -/
def Recorded (cs : List Case) (w : World) (h : Heap) : Prop :=
  ∀ c ∈ cs, c.holds w h

end Architect
