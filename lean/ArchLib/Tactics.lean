/-
  Proof automation for leaf proofs (DESIGN.md §17.18). A proof file may not define tactics
  (gates.forbid), so the ones it needs live here, reviewed once.
-/
import JVM

open JVM

namespace Architect

/-- Run lifted code forward (`JVM.ARun`): stop at a `halt`, take a `jump`, or unfold a block
    with the given lemmas, deciding each branch's condition by `omega` from the hypotheses. -/
macro "arun" "[" ls:Lean.Parser.Tactic.simpLemma,* "]" : tactic =>
  `(tactic| repeat (first | exact ARun.halt | (apply ARun.jump) |
      (simp (disch := omega) only [$ls,*, decide_eq_true, decide_eq_false, decide_true, decide_false,
        Bool.cond_true, Bool.cond_false, Bool.not_true, Bool.not_false])))

/-- `x - c` of 32-bit values is the difference of their integers when it cannot overflow. -/
theorem toInt_sub_small (b c : BitVec 32) (k : Int) (hc : c.toInt = k)
    (hk : -2^31 ≤ b.toInt - k ∧ b.toInt - k < 2^31) :
    (b - c).toInt = b.toInt - k := by
  rw [BitVec.toInt_sub, hc, Int.bmod_def]; split <;> omega

/-- `x + c` of 32-bit values is the sum of their integers when it cannot overflow. -/
theorem toInt_add_small (x c : BitVec 32) (k : Int) (hc : c.toInt = k)
    (hk : -2^31 ≤ x.toInt + k ∧ x.toInt + k < 2^31) :
    (x + c).toInt = x.toInt + k := by
  rw [BitVec.toInt_add, hc, Int.bmod_def]; split <;> omega

/-- A 32-bit value equals a constant iff their integers are equal. -/
theorem eq_const_iff (b c : BitVec 32) : b = c ↔ b.toInt = c.toInt :=
  ⟨fun h => h ▸ rfl, BitVec.eq_of_toInt_eq⟩

end Architect
