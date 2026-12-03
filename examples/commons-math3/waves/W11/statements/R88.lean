/-
Root statement R88 (wave W11). addValue(v) and incrementValue(v, n) for a Comparable, int, long or char v, and clear(): a key not comparable with the table gives MathIllegalArgumentException and leaves it as it was; otherwise v's count rises by 1 (n), v inserted in order when absent; clear empties the table (E1001-E1003, E1012). Left open: a null key and a count past the long range.
SKETCH: see Freq.lean.
-/
import JVM
import Architect.Freq

namespace Architect.Roots
open JVM Architect.Fraction Architect.Freq

def Adds (m d : String) (inc : List Value → Option Int) : (Env → Program) → Prop :=
  OnF m d (fun P h args rev t rest o =>
    ∀ v k n, rest.head? = some v → KeyOf P h v k → inc rest = some n →
      (¬ Comparable rev k t → o.throwsExactly MIAE ∧ Now P args rev t o) ∧
      (Comparable rev k t → (∀ p ∈ plus rev t k n, p.2 < 2^63 ∧ -2^63 ≤ p.2) → RetVoid o ∧ Now P args rev (plus rev t k n) o))

def R88 : (Env → Program) → Prop := fun Q =>
  (∀ a ∈ Overloads, Adds "addValue" (a ++ "V") (fun _ => some 1) Q) ∧
  (∀ a ∈ ["(" ++ CMPd ++ "J)", "(IJ)", "(JJ)", "(CJ)"], Adds "incrementValue" (a ++ "V") (fun rest => match rest with
      | [_, .long n] => some n | _ => none) Q) ∧
  OnF "clear" "()V" (fun P _ args rev _ _ o => RetVoid o ∧ Now P args rev [] o) Q

end Architect.Roots
