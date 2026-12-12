import ArchLib
import Contract
import Table
import ArchH.Lift.org_apache_commons_codec_binary_Base64Digits
open JVM Architect

namespace Proof
namespace BD
open ArchH.org_apache_commons_codec_binary_Base64Digits

theorem decode_any (Q : Program) (b : I32) (h : Heap) :
    ∃ r : I32, Terminates Q «decode».method (entryFrame «decode».method [.int b]) h
      (.returned (some (.int r)) h) ∧ r.toInt = Stmt.decode b.toInt := by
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
  simp only [«decode».correct, AReaches]
  unfold Stmt.decode
  by_cases c1 : 65 ≤ b.toInt ∧ b.toInt ≤ 90
  · refine ⟨b - 65#32, ?_, ?_⟩
    · arun [«decode».step, «decode».step_b0, «decode».step_b3, «decode».step_b6, BitVec.slt_eq_decide, h65, h90]
    · rw [if_pos c1]; exact toInt_sub_small b _ 65 h65 (by omega)
  by_cases c2 : 97 ≤ b.toInt ∧ b.toInt ≤ 122
  · refine ⟨b - 97#32 + 26#32, ?_, ?_⟩
    · arun [«decode».step, «decode».step_b0, «decode».step_b3, «decode».step_b10, «decode».step_b13,
        «decode».step_b16, BitVec.slt_eq_decide, h65, h90, h97, h122]
    · rw [if_neg c1, if_pos c2, toInt_add_small _ _ 26 h26 (by rw [toInt_sub_small b _ 97 h97 (by omega)]; omega),
        toInt_sub_small b _ 97 h97 (by omega)]
  by_cases c3 : 48 ≤ b.toInt ∧ b.toInt ≤ 57
  · refine ⟨b - 48#32 + 52#32, ?_, ?_⟩
    · arun [«decode».step, «decode».step_b0, «decode».step_b3, «decode».step_b10, «decode».step_b13,
        «decode».step_b22, «decode».step_b25, «decode».step_b28, BitVec.slt_eq_decide,
        h65, h90, h97, h122, h48, h57]
    · rw [if_neg c1, if_neg c2, if_pos c3, toInt_add_small _ _ 52 h52 (by rw [toInt_sub_small b _ 48 h48 (by omega)]; omega),
        toInt_sub_small b _ 48 h48 (by omega)]
  have n1 : b.toInt < 65 ∨ (90 : Int) < b.toInt := by omega
  have n2 : b.toInt < 97 ∨ (122 : Int) < b.toInt := by omega
  have n3 : b.toInt < 48 ∨ (57 : Int) < b.toInt := by omega
  by_cases c4 : b.toInt = 43 ∨ b.toInt = 45
  · refine ⟨62#32, ?_, ?_⟩
    · rcases n1 with a | a <;> rcases n2 with c | c <;> rcases n3 with d | d <;> rcases c4 with e | e <;>
        (try omega) <;> arun [«decode».step, «decode».step_b0, «decode».step_b3, «decode».step_b10,
          «decode».step_b13, «decode».step_b22, «decode».step_b25, «decode».step_b34, «decode».step_b37,
          «decode».step_b40, BitVec.slt_eq_decide, h65, h90, h97, h122, h48, h57, e43, e45]
    · rw [if_neg c1, if_neg c2, if_neg c3, if_pos c4]; decide
  by_cases c5 : b.toInt = 47 ∨ b.toInt = 95
  · refine ⟨63#32, ?_, ?_⟩
    · rcases n1 with a | a <;> rcases n2 with c | c <;> rcases n3 with d | d <;> rcases c5 with e | e <;>
        (try omega) <;> arun [«decode».step, «decode».step_b0, «decode».step_b3, «decode».step_b10,
          «decode».step_b13, «decode».step_b22, «decode».step_b25, «decode».step_b34, «decode».step_b37,
          «decode».step_b42, «decode».step_b45, «decode».step_b48, BitVec.slt_eq_decide,
          h65, h90, h97, h122, h48, h57, e43, e45, e47, e95]
    · rw [if_neg c1, if_neg c2, if_neg c3, if_neg c4, if_pos c5]; decide
  · refine ⟨-1#32, ?_, ?_⟩
    · rcases n1 with a | a <;> rcases n2 with c | c <;> rcases n3 with d | d <;> (try omega) <;>
        arun [«decode».step, «decode».step_b0, «decode».step_b3, «decode».step_b10, «decode».step_b13,
          «decode».step_b22, «decode».step_b25, «decode».step_b34, «decode».step_b37, «decode».step_b42,
          «decode».step_b45, «decode».step_b50, BitVec.slt_eq_decide, h65, h90, h97, h122, h48, h57,
          e43, e45, e47, e95]
    · rw [if_neg c1, if_neg c2, if_neg c3, if_neg c4, if_neg c5]; decide

theorem encode_any (Q : Program) (v l1 : I32) (u : Bool) (hu : (l1 = 0#32) = (u = false)) (h : Heap)
    (h0 : 0 ≤ v.toInt) (h63 : v.toInt ≤ 63) :
    ∃ r : I32, Terminates Q «encode».method (entryFrame «encode».method [.int v, .int l1]) h
      (.returned (some (.int r)) h) ∧ r.toInt = Stmt.encode v.toInt u := by
  have h26 : (26#32 : I32).toInt = 26 := by decide
  have h52 : (52#32 : I32).toInt = 52 := by decide
  have h62 : (62#32 : I32).toInt = 62 := by decide
  have h65 : (65#32 : I32).toInt = 65 := by decide
  have h71 : (71#32 : I32).toInt = 71 := by decide
  have hm4 : (-4#32 : I32).toInt = -4 := by decide
  have e62 : v = 62#32 ↔ v.toInt = 62 := eq_const_iff v _
  simp only [«encode».correct, AReaches]
  unfold Stmt.encode
  by_cases c1 : v.toInt < 26
  · refine ⟨v + 65#32, ?_, ?_⟩
    · arun [«encode».step, «encode».step_b0, «encode».step_b3, BitVec.sle_eq_decide, h26]
    · rw [if_pos c1]; exact toInt_add_small v _ 65 h65 (by omega)
  by_cases c2 : v.toInt < 52
  · refine ⟨v + 71#32, ?_, ?_⟩
    · arun [«encode».step, «encode».step_b0, «encode».step_b7, «encode».step_b10, BitVec.sle_eq_decide, h26, h52]
    · rw [if_neg c1, if_pos c2]; exact toInt_add_small v _ 71 h71 (by omega)
  by_cases c3 : v.toInt < 62
  · refine ⟨v + (-4#32), ?_, ?_⟩
    · arun [«encode».step, «encode».step_b0, «encode».step_b7, «encode».step_b14, «encode».step_b17,
        BitVec.sle_eq_decide, h26, h52, h62]
    · rw [if_neg c1, if_neg c2, if_pos c3, toInt_add_small v _ (-4) hm4 (by omega)]; omega
  by_cases c4 : v.toInt = 62
  · cases u
    · refine ⟨43#32, ?_, ?_⟩
      · arun [«encode».step, «encode».step_b0, «encode».step_b7, «encode».step_b14, «encode».step_b21,
          «encode».step_b24, «encode».step_b28, «encode».step_b29, BitVec.sle_eq_decide, h26, h52, h62, e62, c4,
          hu, eq_self_iff_true]
      · rw [if_neg c1, if_neg c2, if_neg c3, if_pos c4]; decide
    · refine ⟨45#32, ?_, ?_⟩
      · arun [«encode».step, «encode».step_b0, «encode».step_b7, «encode».step_b14, «encode».step_b21,
          «encode».step_b24, «encode».step_b26, «encode».step_b29, BitVec.sle_eq_decide, h26, h52, h62, e62, c4,
          hu, Bool.true_eq_false]
      · rw [if_neg c1, if_neg c2, if_neg c3, if_pos c4]; decide
  · cases u
    · refine ⟨47#32, ?_, ?_⟩
      · arun [«encode».step, «encode».step_b0, «encode».step_b7, «encode».step_b14, «encode».step_b21,
          «encode».step_b30, «encode».step_b34, «encode».step_b35, BitVec.sle_eq_decide, h26, h52, h62, e62, c4,
          hu, eq_self_iff_true]
      · rw [if_neg c1, if_neg c2, if_neg c3, if_neg c4]; decide
    · refine ⟨95#32, ?_, ?_⟩
      · arun [«encode».step, «encode».step_b0, «encode».step_b7, «encode».step_b14, «encode».step_b21,
          «encode».step_b30, «encode».step_b32, «encode».step_b35, BitVec.sle_eq_decide, h26, h52, h62, e62, c4,
          hu, Bool.true_eq_false]
      · rw [if_neg c1, if_neg c2, if_neg c3, if_neg c4]; decide

end BD

theorem holds : HoldsOnCode Stmt.body Code.table Code.entries := by
  intro Q w hag h
  refine ⟨fun b => ?_, fun v u h0 h63 => ?_⟩
  · obtain ⟨r, hr, hv⟩ := BD.decode_any Q b h
    exact ⟨.int r, h, (hag _ (by simp [Code.entries, Stmt.DECODE]) _ _ _).2 ⟨_, rfl, hr⟩, r, rfl, hv⟩
  · have hu : ((if u then 1#32 else 0#32 : I32) = 0#32) = (u = false) := by cases u <;> decide
    obtain ⟨r, hr, hv⟩ := BD.encode_any Q v _ u hu h h0 h63
    exact ⟨.int r, h, (hag _ (by simp [Code.entries, Stmt.ENCODE]) _ _ _).2 ⟨_, rfl, hr⟩, r, rfl, hv⟩
end Proof
