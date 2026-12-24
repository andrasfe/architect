import ArchLib
import Contract
import Table
import ArchH.Lift.org_apache_commons_codec_binary_AsciiBits
open JVM Architect

namespace Proof
namespace AB
open ArchH.org_apache_commons_codec_binary_AsciiBits

theorem digit_any (Q : Program) (b m : I32) (h : Heap) :
    ∃ r : I32, Terminates Q «digit».method (entryFrame «digit».method [.int b, .int m]) h
      (.returned (some (.int r)) h) ∧ r.toInt = Stmt.digit b m := by
  simp only [«digit».correct, AReaches]
  unfold Stmt.digit
  by_cases c : b &&& m = 0#32
  · refine ⟨48#32, ?_, ?_⟩
    · arun [«digit».step, «digit».step_b0, «digit».step_b4, «digit».step_b7, c]
    · rw [if_pos c]; decide
  · refine ⟨49#32, ?_, ?_⟩
    · arun [«digit».step, «digit».step_b0, «digit».step_b6, «digit».step_b7, c]
    · rw [if_neg c]; decide

theorem value_any (Q : Program) (c m : I32) (h : Heap) :
    ∃ r : I32, Terminates Q «value».method (entryFrame «value».method [.int c, .int m]) h
      (.returned (some (.int r)) h) ∧ r.toInt = Stmt.value c.toInt m.toInt := by
  have e49 : c = 49#32 ↔ c.toInt = 49 := eq_const_iff c _
  simp only [«value».correct, AReaches]
  unfold Stmt.value
  by_cases k : c.toInt = 49
  · refine ⟨m, ?_, ?_⟩
    · arun [«value».step, «value».step_b0, «value».step_b3, «value».step_b6, e49, k]
    · rw [if_pos k]
  · refine ⟨0#32, ?_, ?_⟩
    · arun [«value».step, «value».step_b0, «value».step_b5, «value».step_b6, e49, k]
    · rw [if_neg k]; decide

end AB

theorem holds : HoldsOnCode Stmt.body Code.table Code.entries := by
  intro Q w hag h
  refine ⟨fun b m => ?_, fun c m => ?_⟩
  · obtain ⟨r, hr, hv⟩ := AB.digit_any Q b m h
    exact ⟨.int r, h, (hag _ (by simp [Code.entries, Stmt.DIGIT]) _ _ _).2 ⟨_, rfl, hr⟩, r, rfl, hv⟩
  · obtain ⟨r, hr, hv⟩ := AB.value_any Q c m h
    exact ⟨.int r, h, (hag _ (by simp [Code.entries, Stmt.VALUE]) _ _ _).2 ⟨_, rfl, hr⟩, r, rfl, hv⟩
end Proof
