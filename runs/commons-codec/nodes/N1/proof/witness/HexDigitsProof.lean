import ArchLib
import Contract
import Table
import ArchH.Lift.org_apache_commons_codec_binary_HexDigits
open JVM Architect

namespace Proof
namespace HD
open ArchH.org_apache_commons_codec_binary_HexDigits

theorem value_any (Q : Program) (c : I32) (h : Heap) :
    ∃ r : I32, Terminates Q «value».method (entryFrame «value».method [.int c]) h (.returned (some (.int r)) h) ∧
      r.toInt = Stmt.value c.toInt := by
  have h0 : (0#32 : I32).toInt = 0 := by decide
  have h48 : (48#32 : I32).toInt = 48 := by decide
  have h57 : (57#32 : I32).toInt = 57 := by decide
  have h97 : (97#32 : I32).toInt = 97 := by decide
  have h102 : (102#32 : I32).toInt = 102 := by decide
  have h65 : (65#32 : I32).toInt = 65 := by decide
  have h70 : (70#32 : I32).toInt = 70 := by decide
  have h128 : (128#32 : I32).toInt = 128 := by decide
  have h10 : (10#32 : I32).toInt = 10 := by decide
  have lo := BitVec.le_toInt (x := c); have hi := BitVec.toInt_lt (x := c); simp at lo hi
  simp only [«value».correct, AReaches]
  unfold Stmt.value
  by_cases c1 : 48 ≤ c.toInt ∧ c.toInt ≤ 57
  · refine ⟨c - 48#32, ?_, ?_⟩
    · arun [«value».step, «value».step_b0, «value».step_b3, «value».step_b6, BitVec.slt_eq_decide,
        BitVec.sle_eq_decide, h48, h57]
    · rw [if_pos c1]; exact toInt_sub_small c _ 48 h48 (by omega)
  by_cases c2 : 97 ≤ c.toInt ∧ c.toInt ≤ 102
  · refine ⟨c - 97#32 + 10#32, ?_, ?_⟩
    · arun [«value».step, «value».step_b0, «value».step_b3, «value».step_b10, «value».step_b13,
        «value».step_b16, BitVec.slt_eq_decide, BitVec.sle_eq_decide, h48, h57, h97, h102]
    · rw [if_neg c1, if_pos c2, toInt_add_small _ _ 10 h10 (by rw [toInt_sub_small c _ 97 h97 (by omega)]; omega),
        toInt_sub_small c _ 97 h97 (by omega)]; omega
  by_cases c3 : 65 ≤ c.toInt ∧ c.toInt ≤ 70
  · refine ⟨c - 65#32 + 10#32, ?_, ?_⟩
    · arun [«value».step, «value».step_b0, «value».step_b3, «value».step_b10, «value».step_b22,
        «value».step_b25, «value».step_b28, BitVec.slt_eq_decide, BitVec.sle_eq_decide, h48, h57, h97, h102, h65, h70]
    · rw [if_neg c1, if_neg c2, if_pos c3, toInt_add_small _ _ 10 h10 (by rw [toInt_sub_small c _ 65 h65 (by omega)]; omega),
        toInt_sub_small c _ 65 h65 (by omega)]; omega
  have n1 : c.toInt < 48 ∨ (57 : Int) < c.toInt := by omega
  have n2 : c.toInt < 97 ∨ (102 : Int) < c.toInt := by omega
  have n3 : c.toInt < 65 ∨ (70 : Int) < c.toInt := by omega
  by_cases c4 : 0 ≤ c.toInt ∧ c.toInt < 128
  · refine ⟨-1#32, ?_, ?_⟩
    · rcases n1 with a | a <;> rcases n2 with b | b <;> rcases n3 with d | d <;> (try omega) <;>
        arun [«value».step, «value».step_b0, «value».step_b3, «value».step_b10, «value».step_b13,
          «value».step_b22, «value».step_b25, «value».step_b34, «value».step_b36, «value».step_b39,
          BitVec.slt_eq_decide, BitVec.sle_eq_decide, h0, h48, h57, h97, h102, h65, h70, h128]
    · rw [if_neg c1, if_neg c2, if_neg c3, if_pos c4]; decide
  · refine ⟨-2#32, ?_, ?_⟩
    · rcases n1 with a | a <;> rcases n2 with b | b <;> rcases n3 with d | d <;> (try omega) <;>
        (by_cases z : c.toInt < 0) <;>
        arun [«value».step, «value».step_b0, «value».step_b3, «value».step_b10, «value».step_b13,
          «value».step_b22, «value».step_b25, «value».step_b34, «value».step_b36, «value».step_b41,
          BitVec.slt_eq_decide, BitVec.sle_eq_decide, h0, h48, h57, h97, h102, h65, h70, h128]
    · rw [if_neg c1, if_neg c2, if_neg c3, if_neg c4]; decide

theorem lower_any (Q : Program) (n : I32) (h : Heap) (h0 : 0 ≤ n.toInt) (h15 : n.toInt ≤ 15) :
    ∃ r : I32, Terminates Q «lower».method (entryFrame «lower».method [.int n]) h (.returned (some (.int r)) h) ∧
      r.toInt = Stmt.lower n.toInt := by
  have h10 : (10#32 : I32).toInt = 10 := by decide
  have h48 : (48#32 : I32).toInt = 48 := by decide
  have h97 : (97#32 : I32).toInt = 97 := by decide
  simp only [«lower».correct, AReaches]
  unfold Stmt.lower
  by_cases c1 : n.toInt < 10
  · refine ⟨48#32 + n, ?_, ?_⟩
    · arun [«lower».step, «lower».step_b0, «lower».step_b3, «lower».step_b12, BitVec.slt_eq_decide,
        BitVec.sle_eq_decide, h10]
    · rw [if_pos c1, BitVec.add_comm, toInt_add_small n _ 48 h48 (by omega)]; omega
  · refine ⟨97#32 + n - 10#32, ?_, ?_⟩
    · arun [«lower».step, «lower».step_b0, «lower».step_b7, «lower».step_b12, BitVec.slt_eq_decide,
        BitVec.sle_eq_decide, h10]
    · rw [if_neg c1, toInt_sub_small _ _ 10 h10 (by rw [BitVec.add_comm, toInt_add_small n _ 97 h97 (by omega)]; omega),
        BitVec.add_comm, toInt_add_small n _ 97 h97 (by omega)]; omega

end HD

theorem holds : HoldsOnCode Stmt.body Code.table Code.entries := by
  intro Q w hag h
  refine ⟨fun c => ?_, fun n h0 h15 => ?_⟩
  · obtain ⟨r, hr, hv⟩ := HD.value_any Q c h
    exact ⟨.int r, h, (hag _ (by simp [Code.entries, Stmt.VALUE]) _ _ _).2 ⟨_, rfl, hr⟩, r, rfl, hv⟩
  · obtain ⟨r, hr, hv⟩ := HD.lower_any Q n h h0 h15
    exact ⟨.int r, h, (hag _ (by simp [Code.entries, Stmt.LOWER]) _ _ _).2 ⟨_, rfl, hr⟩, r, rfl, hv⟩
end Proof
