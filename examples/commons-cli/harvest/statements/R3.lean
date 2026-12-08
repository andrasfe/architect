/-
Root statement R3. The values of an Option: getValue() is the first value or null; getValue(i)
is the i-th value, null when there is none, IndexOutOfBoundsException for an index outside a
non-empty list; getValue(default) the first value or the default; getValues() the values as an
array or null; getValuesList() the values in order (an empty list or null when there are none,
where the code and its Javadoc disagree). Nothing else changes (E10-E12).
Evidence: E10, E11, E12. SKETCH: see Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Roots
open JVM Architect.Cli

def R3 : (Env → Program) → Prop := fun Q =>
  Root ⟨OPT, "getValue", "()" ++ STRd⟩ (fun P h args o => ∀ x v, args = [x] → Reads P h x v →
    ∃ h', o = .ret (Jopt v.values.head?) h' ∧ Reads P h' x v) Q ∧
  Root ⟨OPT, "getValue", "(I)" ++ STRd⟩ (fun P h args o => ∀ x v i, args = [x, .int i] → Reads P h x v →
    (v.values = [] → ∃ h', o = .ret .null h') ∧
    (v.values ≠ [] → (0 ≤ i ∧ i < v.values.length → ∃ h', o = .ret (Jstr (v.values.get! i.toNat)) h') ∧
                     (i < 0 ∨ v.values.length ≤ i → o.throwsExactly IOOBE))) Q ∧
  Root ⟨OPT, "getValue", "(" ++ STRd ++ ")" ++ STRd⟩ (fun P h args o => ∀ x v d, args = [x, d] → Reads P h x v →
    ∃ h', o = .ret (match v.values with | [] => d | a :: _ => Jstr a) h') Q ∧
  Root ⟨OPT, "getValues", "()[" ++ STRd⟩ (fun P h args o => ∀ x v, args = [x] → Reads P h x v →
    ∃ h' r, o = .ret r h' ∧ (v.values = [] → r = .null) ∧ (v.values ≠ [] → JStrArray P h' r v.values)) Q ∧
  Root ⟨OPT, "getValuesList", "()Ljava/util/List;"⟩ (fun P h args o => ∀ x v, args = [x] → Reads P h x v →
    ∃ h' r, o = .ret r h' ∧ (JStrList P h' r v.values ∨ (v.values = [] ∧ r = .null))) Q

end Architect.Roots
