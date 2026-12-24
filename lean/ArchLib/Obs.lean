/-
  Observers for statements (DESIGN.md §3.4, §3.5, §17.18): what a statement may say about
  values and outcomes, through the model's own decoders and the world's `isA`, never through
  a program's internal classes.
-/
import ArchLib.Basic

open JVM

namespace Architect

/-- The UTF-16 code units of a Lean string of the Basic Multilingual Plane. -/
def units (s : String) : List Nat := s.toList.map Char.toNat

/-- `v` is a reference to a `String` whose UTF-16 code units are `us` (the model's decoder). -/
def Str (h : Heap) (v : Value) (us : List Nat) : Prop :=
  ∃ a, v = .ref (.addr a) ∧ h.strUnits? a = some us

/-- `v` is a reference to a `byte[]` whose elements are `bs` (as signed bytes). -/
def Bytes (h : Heap) (v : Value) (bs : List Int) : Prop :=
  ∃ a data, v = .ref (.addr a) ∧ h.get? a = some (.iarr .byte data) ∧ data.toList.map BitVec.toInt = bs

/-- `v` is a reference to a `char[]` whose elements are `us`. -/
def Chars (h : Heap) (v : Value) (us : List Nat) : Prop :=
  ∃ a data, v = .ref (.addr a) ∧ h.get? a = some (.iarr .char data) ∧ data.toList.map (fun c => c.toNat % 65536) = us

/-- `v` is the null reference. -/
def IsNull (v : Value) : Prop := v = .ref .null

/-- The call returns normally, with a value `p` accepts in the heap it leaves. -/
def Returns (w : World) (e : String) (args : List Value) (h : Heap) (p : Value → Heap → Prop) : Prop :=
  ∃ v h', w.runs e args h (.returned (some v) h') ∧ p v h'

/-- The call returns an `int` (also `boolean`, `char`, `byte`, `short`) whose value is `r`. -/
def ReturnsInt (w : World) (e : String) (args : List Value) (h : Heap) (r : Int) : Prop :=
  Returns w e args h fun v _ => ∃ x : I32, v = .int x ∧ x.toInt = r

/-- The call returns a `long` whose value is `r`. -/
def ReturnsLong (w : World) (e : String) (args : List Value) (h : Heap) (r : Int) : Prop :=
  Returns w e args h fun v _ => ∃ x : I64, v = .long x ∧ x.toInt = r

/-- The call returns from a `void` method. -/
def ReturnsVoid (w : World) (e : String) (args : List Value) (h : Heap) : Prop :=
  ∃ h', w.runs e args h (.returned none h')

/-- The call throws an instance of the class named `n` (or of a subclass). -/
def Throws (w : World) (e : String) (args : List Value) (h : Heap) (n : String) : Prop :=
  ∃ a h', w.runs e args h (.threw a h') ∧ w.isA h' a n

/-- The call returns a `String` with the code units of `s`. -/
def ReturnsStr (w : World) (e : String) (args : List Value) (h : Heap) (s : String) : Prop :=
  Returns w e args h fun v h' => Str h' v (units s)

/-- The call returns a `byte[]` with elements `bs`. -/
def ReturnsBytes (w : World) (e : String) (args : List Value) (h : Heap) (bs : List Int) : Prop :=
  Returns w e args h fun v h' => Bytes h' v bs

/-- The call returns null. -/
def ReturnsNull (w : World) (e : String) (args : List Value) (h : Heap) : Prop :=
  Returns w e args h fun v _ => IsNull v

/-- A Java `boolean` as the JVM passes it. -/
def jbool (b : Bool) : Value := .int (if b then 1#32 else 0#32)

/-- A Java `int` (also `char`, `byte`, `short`) as the JVM passes it. -/
def jint (i : Int) : Value := .int (BitVec.ofInt 32 i)

/-- A Java `long`. -/
def jlong (i : Int) : Value := .long (BitVec.ofInt 64 i)

end Architect
