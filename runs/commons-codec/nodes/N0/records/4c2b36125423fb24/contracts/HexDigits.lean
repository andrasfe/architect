import ArchLib
open JVM Architect
namespace Stmt

def VALUE := "org/apache/commons/codec/binary/HexDigits.value:(I)I"
def LOWER := "org/apache/commons/codec/binary/HexDigits.lower:(I)I"

/-- The value of an ASCII hex digit, -1 for any other ASCII character, -2 outside ASCII. -/
def value (c : Int) : Int :=
  if 48 ≤ c ∧ c ≤ 57 then c - 48
  else if 97 ≤ c ∧ c ≤ 102 then c - 87
  else if 65 ≤ c ∧ c ≤ 70 then c - 55
  else if 0 ≤ c ∧ c < 128 then -1
  else -2

/-- The lower-case ASCII hex digit of a nibble. -/
def lower (n : Int) : Int := if n < 10 then 48 + n else 87 + n

def body (w : World) (h : Heap) : Prop :=
  (∀ c : I32, ReturnsInt w VALUE [.int c] h (value c.toInt)) ∧
  (∀ n : I32, 0 ≤ n.toInt → n.toInt ≤ 15 → ReturnsInt w LOWER [.int n] h (lower n.toInt))

end Stmt
