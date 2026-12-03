/-
N24's contract (DESIGN.md §3.8), under N23 (Frequency, wave W11): for a sorted map m from
keys to Long counts in natural or reverse order whose keys are all of one class (Long,
Character, String, Double or BigInteger), read as the table t of Freq.lean, and a non-null
key k of those classes or an Integer, taken as it is (`RawKeyOf`: an Integer is not
normalized here, so it does not compare with Long keys): `add(m, k, n)` returns false and leaves m as it was when k does not compare with the
keys, otherwise raises k's count by n in Java's long arithmetic (k inserted in order when
absent) and returns true; `count(m, k)` is k's count, 0 when k is absent or does not
compare; `total(m)` is the sum of the counts; `upTo(m, k)` the sum of the counts of the keys
at or before k, 0 when k does not compare; `modes(m)` a fresh list of the keys whose count
equals the largest count, or 0 when every count is below 0, in order. Sums in Java's long
arithmetic. Nothing but `add` changes the map.
SKETCH: see harvest/waves/W11/lean/Freq.lean.
-/
import JVM
import Architect.Freq

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Freq

def TALLY : String := "org.apache.commons.math3.stat.Tally"
def SMd : String := "Ljava/util/SortedMap;"

/-- n reduced to 64-bit two's complement. -/
def wrap64 (n : Int) : Int := (n + 2^63) % 2^64 - 2^63

/-- `m` is a sorted map in order `rev` holding t (keys of one class). -/
def MapHolds (P : Program) (h : Heap) (m : Value) (rev : Bool) (t : Table) : Prop :=
  Ordered rev t ∧ (∀ p ∈ t, ∀ q ∈ t, (natural p.1 q.1).isSome) ∧ Observes P h m ⟨"java.util.SortedMap", "table", "()"⟩ (.table rev t)

def TCalls (P : Program) (m d : String) (args : List Value) (h : Heap) (spec : Outcome → Prop) : Prop :=
  ∃ o, RunsEntry P ⟨TALLY, m, d⟩ args h o ∧ spec o

def TallyAt : Program → Prop := fun P => ∀ h mv rev t, MapHolds P h mv rev t →
  (∀ v k n, RawKeyOf P h v k → TCalls P "add" ("(" ++ SMd ++ CMPd ++ "J)Z") [mv, v, .long n] h (fun o =>
    (¬ Comparable rev k t → (∃ h', o = .ret (.bool false) h') ∧ MapHolds P o.heap mv rev t) ∧
    (Comparable rev k t → (∃ h', o = .ret (.bool true) h') ∧
      MapHolds P o.heap mv rev ((plus rev t k n).map (fun p => (p.1, wrap64 p.2)))))) ∧
  (∀ v k, RawKeyOf P h v k → TCalls P "count" ("(" ++ SMd ++ "Ljava/lang/Object;)J") [mv, v] h (fun o =>
    RetJ (if Comparable rev k t then count rev t k else 0) o ∧ MapHolds P o.heap mv rev t)) ∧
  TCalls P "total" ("(" ++ SMd ++ ")J") [mv] h (fun o => RetJ (wrap64 (sumT t)) o ∧ MapHolds P o.heap mv rev t) ∧
  (∀ v k, RawKeyOf P h v k → TCalls P "upTo" ("(" ++ SMd ++ CMPd ++ ")J") [mv, v] h (fun o =>
    RetJ (if Comparable rev k t then wrap64 (cum rev t k) else 0) o ∧ MapHolds P o.heap mv rev t)) ∧
  TCalls P "modes" ("(" ++ SMd ++ ")Ljava/util/List;") [mv] h (fun o => MapHolds P o.heap mv rev t ∧
    ∃ l h', o = .ret l h' ∧ l ≠ mv ∧ Observes P h' l ⟨"java.util.List", "elements", "()"⟩
      (.keys ((t.filter (fun p => p.2 = (t.map (·.2)).foldl max 0)).map (·.1))))

/-- For every environment. -/
def TallyC : (Env → Program) → Prop := fun Q => ∀ env, TallyAt (Q env)

end Architect.Contracts
