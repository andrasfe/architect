/-
Root statement R1. Hex.encodeHex(byte[]) and Hex.decodeHex(char[]): encodeHex returns two
lower-case hex digits per byte, high nibble first, in a new char array twice as long (E1);
decodeHex of an even number of hex digits returns the bytes they spell (E2, E3), and throws
DecoderException for an odd number of characters or a character that is not a hex digit (E2,
E4); the round trip of the tests (E3). Not stated here, and compared with the original by the
harness: null arguments, and non-ASCII characters Java's Character.digit reads as digits.
Evidence: E1, E2, E3, E4.
-/
import ArchLib

open JVM Architect

namespace Stmt

def ENC : String := "org/apache/commons/codec/binary/Hex.encodeHex:([B)[C"
def DEC : String := "org/apache/commons/codec/binary/Hex.decodeHex:([C)[B"
def DECODER_EXCEPTION : String := "org/apache/commons/codec/DecoderException"

/-- The lower-case hex digit of a nibble. -/
def digit (n : Nat) : Nat := if n < 10 then 48 + n else 87 + n

/-- Two hex digits per byte, high nibble first (a byte as Java's signed value). -/
def hexOf (bs : List Int) : List Nat :=
  bs.flatMap fun b => let u := (b % 256).toNat; [digit (u / 16), digit (u % 16)]

/-- The value of an ASCII hex digit (either case). -/
def value (c : Nat) : Option Nat :=
  if 48 ≤ c ∧ c ≤ 57 then some (c - 48)
  else if 97 ≤ c ∧ c ≤ 102 then some (c - 87)
  else if 65 ≤ c ∧ c ≤ 70 then some (c - 55)
  else none

/-- The bytes an even number of ASCII hex digits spell (as signed values). -/
def unhex : List Nat → List Int
  | a :: b :: rest =>
    let n := 16 * (value a).getD 0 + (value b).getD 0
    (if n < 128 then (n : Int) else (n : Int) - 256) :: unhex rest
  | _ => []

def body (w : World) (h : Heap) : Prop :=
  (∀ a bs, Bytes h a bs → Returns w ENC [a] h fun v h' => Chars h' v (hexOf bs)) ∧
  (∀ a us, Chars h a us → us.length % 2 = 0 → (∀ u ∈ us, (value u).isSome) →
    ReturnsBytes w DEC [a] h (unhex us)) ∧
  (∀ a us, Chars h a us → us.length % 2 = 1 → Throws w DEC [a] h DECODER_EXCEPTION) ∧
  (∀ a us, Chars h a us → (∃ u ∈ us, u < 128 ∧ (value u).isNone) → Throws w DEC [a] h DECODER_EXCEPTION)

end Stmt
