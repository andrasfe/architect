import ArchLib
import Contract
import Table
import ArchH.Lift.ex_Bits
open JVM Architect

namespace Proof
open ArchH.ex_Bits.«decodeDigit»

theorem decodeDigit_any (Q : Program) (b : I32) (h : Heap) :
    ∃ r : I32, Terminates Q method (entryFrame method [.int b]) h (.returned (some (.int r)) h) ∧
      r.toInt = Stmt.spec b.toInt := by
  have h65 : (65#32 : I32).toInt = 65 := by decide
  have h90 : (90#32 : I32).toInt = 90 := by decide
  have h97 : (97#32 : I32).toInt = 97 := by decide
  have h122 : (122#32 : I32).toInt = 122 := by decide
  have h48 : (48#32 : I32).toInt = 48 := by decide
  have h57 : (57#32 : I32).toInt = 57 := by decide
  have h26 : (26#32 : I32).toInt = 26 := by decide
  have h52 : (52#32 : I32).toInt = 52 := by decide
  have e43 : b = 43#32 ↔ b.toInt = 43 := eq_const_iff b _
  have e45 : b = 45#32 ↔ b.toInt = 45 := eq_const_iff b _
  have e47 : b = 47#32 ↔ b.toInt = 47 := eq_const_iff b _
  have e95 : b = 95#32 ↔ b.toInt = 95 := eq_const_iff b _
  have lo := BitVec.le_toInt (x := b); have hi := BitVec.toInt_lt (x := b); simp at lo hi
  simp only [correct, AReaches]
  unfold Stmt.spec
  by_cases c1 : 65 ≤ b.toInt ∧ b.toInt ≤ 90
  · refine ⟨b - 65#32, ?_, ?_⟩
    · arun [step, step_b0, step_b3, step_b6, BitVec.slt_eq_decide, h65, h90]
    · rw [if_pos c1]; exact toInt_sub_small b _ 65 h65 (by omega)
  by_cases c2 : 97 ≤ b.toInt ∧ b.toInt ≤ 122
  · refine ⟨b - 97#32 + 26#32, ?_, ?_⟩
    · arun [step, step_b0, step_b3, step_b10, step_b13, step_b16, BitVec.slt_eq_decide, h65, h90, h97, h122]
    · rw [if_neg c1, if_pos c2, toInt_add_small _ _ 26 h26 (by rw [toInt_sub_small b _ 97 h97 (by omega)]; omega),
        toInt_sub_small b _ 97 h97 (by omega)]
  by_cases c3 : 48 ≤ b.toInt ∧ b.toInt ≤ 57
  · refine ⟨b - 48#32 + 52#32, ?_, ?_⟩
    · arun [step, step_b0, step_b3, step_b10, step_b13, step_b22, step_b25, step_b28, BitVec.slt_eq_decide,
        h65, h90, h97, h122, h48, h57]
    · rw [if_neg c1, if_neg c2, if_pos c3, toInt_add_small _ _ 52 h52 (by rw [toInt_sub_small b _ 48 h48 (by omega)]; omega),
        toInt_sub_small b _ 48 h48 (by omega)]
  have n1 : b.toInt < 65 ∨ (90 : Int) < b.toInt := by omega
  have n2 : b.toInt < 97 ∨ (122 : Int) < b.toInt := by omega
  have n3 : b.toInt < 48 ∨ (57 : Int) < b.toInt := by omega
  by_cases c4 : b.toInt = 43 ∨ b.toInt = 45
  · refine ⟨62#32, ?_, ?_⟩
    · rcases n1 with a | a <;> rcases n2 with c | c <;> rcases n3 with d | d <;> rcases c4 with e | e <;>
        (try omega) <;> arun [step, step_b0, step_b3, step_b10, step_b13, step_b22, step_b25, step_b34, step_b37,
          step_b40, BitVec.slt_eq_decide, h65, h90, h97, h122, h48, h57, e43, e45]
    · rw [if_neg c1, if_neg c2, if_neg c3, if_pos c4]; decide
  by_cases c5 : b.toInt = 47 ∨ b.toInt = 95
  · refine ⟨63#32, ?_, ?_⟩
    · rcases n1 with a | a <;> rcases n2 with c | c <;> rcases n3 with d | d <;> rcases c5 with e | e <;>
        (try omega) <;> arun [step, step_b0, step_b3, step_b10, step_b13, step_b22, step_b25, step_b34, step_b37,
          step_b42, step_b45, step_b48, BitVec.slt_eq_decide, h65, h90, h97, h122, h48, h57, e43, e45, e47, e95]
    · rw [if_neg c1, if_neg c2, if_neg c3, if_neg c4, if_pos c5]; decide
  · refine ⟨-1#32, ?_, ?_⟩
    · rcases n1 with a | a <;> rcases n2 with c | c <;> rcases n3 with d | d <;> (try omega) <;>
        arun [step, step_b0, step_b3, step_b10, step_b13, step_b22, step_b25, step_b34, step_b37, step_b42,
          step_b45, step_b50, BitVec.slt_eq_decide, h65, h90, h97, h122, h48, h57, e43, e45, e47, e95]
    · rw [if_neg c1, if_neg c2, if_neg c3, if_neg c4, if_neg c5]; decide

theorem holds : HoldsOnCode Stmt.body Code.table Code.entries := by
  intro Q w hag h b
  obtain ⟨r, hr, hv⟩ := decodeDigit_any Q b h
  exact ⟨.int r, h, (hag _ (by simp [Code.entries]) _ _ _).2 ⟨_, rfl, hr⟩, r, rfl, hv⟩
end Proof
