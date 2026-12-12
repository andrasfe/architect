import ArchLib
open JVM Architect
namespace Stmt
def spec (b : Int) : Int :=
  if 65 ≤ b ∧ b ≤ 90 then b - 65
  else if 97 ≤ b ∧ b ≤ 122 then b - 97 + 26
  else if 48 ≤ b ∧ b ≤ 57 then b - 48 + 52
  else if b = 43 ∨ b = 45 then 62
  else if b = 47 ∨ b = 95 then 63
  else -1
def body (w : World) (h : Heap) : Prop :=
  ∀ b : I32, ReturnsInt w "ex/Bits.decodeDigit:(I)I" [.int b] h (spec b.toInt)
end Stmt
