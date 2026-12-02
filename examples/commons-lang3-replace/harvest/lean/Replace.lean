/-
Shared definitions of the root statements R1–R6 (DESIGN.md §10.2).

SKETCH. This file has not been elaborated: there is no Lean backend in the environment that
wrote it, and it uses names jvm2lean does not have yet (`EntrySig`, `RunsEntry`, `Client`,
`JStr`: jvm2lean issues #1, #2, #8, #9). Its digest is pinned anyway (source-closure-v1), so
nothing in it can change silently; when it elaborates, the digest kind moves to the
elaborated term (DESIGN.md §6.1) through a signed re-approval.

Characters are UTF-16 units, as `String.charAt` returns them. The case-insensitive equality
is the JDK's own (`String.regionMatches(true, …)`, evidence E8), stated through the JDK
method as an observer, so the statement does not re-implement Unicode case mapping.
-/
import JVM

namespace Architect.Replace
open JVM

/-- `s` is what a client reads from the `String` at `v` through `length` and `charAt`. -/
def S (P : Program) (h : Heap) (v : Value) (s : List UInt16) : Prop :=
  ∃ a, v = .ref (.addr a) ∧ JStr P h a s

/-- The character equality of a matching policy: `cs` is equality of UTF-16 units; `ci` is
    whatever `String.regionMatches(true, i, p, 0, p.length())` says, for one region. -/
inductive Policy | cs | ci

def MatchesAt (P : Program) (h : Heap) : Policy → List UInt16 → List UInt16 → Nat → Prop
  | .cs, t, p, i => i + p.length ≤ t.length ∧ ∀ j < p.length, t[i + j]! = p[j]!
  | .ci, t, p, i => i + p.length ≤ t.length ∧
      RegionMatchesCI P h t i p      -- the JDK method as an observer, on fresh copies of t and p

/-- The least `i ≥ from` where `p` matches `t`, if any. -/
def FirstMatch (P h) (pol : Policy) (t p : List UInt16) (from : Nat) (r : Option Nat) : Prop :=
  match r with
  | some i => from ≤ i ∧ MatchesAt P h pol t p i ∧ ∀ j, from ≤ j → j < i → ¬ MatchesAt P h pol t p j
  | none   => ∀ j, from ≤ j → ¬ MatchesAt P h pol t p j

/-- Left-to-right, non-overlapping replacement of the first `m` matches (all if `m < 0`). -/
inductive Rep (P h) (pol : Policy) (t p r : List UInt16) : Int → Nat → List UInt16 → Prop
  | stop_limit  {i} : Rep P h pol t p r 0 i (t.drop i)
  | stop_nomatch {m i} : m ≠ 0 → FirstMatch P h pol t p i none → Rep P h pol t p r m i (t.drop i)
  | step {m i j out} : m ≠ 0 → FirstMatch P h pol t p i (some j) →
      Rep P h pol t p r (if m < 0 then m else m - 1) (j + p.length) out →
      Rep P h pol t p r m i ((t.drop i).take (j - i) ++ r ++ out)

/-- The no-op cases, read literally from E1, E2 and the code path that returns `text`. -/
def Noop (P h) (pol : Policy) (t : List UInt16) (p r : Option (List UInt16)) (m : Int) : Prop :=
  t = [] ∨ p = none ∨ p = some [] ∨ r = none ∨ m = 0 ∨ (∃ ps, p = some ps ∧ FirstMatch P h pol t ps 0 none)

/-- The root statement shape shared by R1–R6: an entry, a policy, and either a fixed `max`
    (`some m`: the 3-argument entries) or the caller's 4th argument (`none`). -/
def ReplaceRoot (e : EntrySig) (pol : Policy) (fixedMax : Option Int) : (Env → Program) → Prop := fun Q =>
  ∀ env h, Client Q env h → ∀ (t p r : Value) (m : Int), StrOrNull (Q env) h [t, p, r] →
    (fixedMax = none → ∃ mi : I32, mi.toInt = m) → (∀ k, fixedMax = some k → m = k) →
    ∃ o, RunsEntry (Q env) e (argsOf fixedMax [t, p, r] m) h o ∧
    match o with
    | .returned (some v) h' =>
        FrameEmpty Q env h h' [t, p, r] ∧
        (t = .ref .null → v = .ref .null) ∧
        (∀ ts ps rs, S (Q env) h t ts → S? (Q env) h p ps → S? (Q env) h r rs →
           Noop (Q env) h pol ts ps rs m → v = t) ∧                                   -- E5: same reference
        (∀ ts ps rs, S (Q env) h t ts → S (Q env) h p ps → S (Q env) h r rs →
           ¬ Noop (Q env) h pol ts (some ps) (some rs) m →
           ∃ a out, v = .ref (.addr a) ∧ fresh h a ∧ S (Q env) h' v out ∧ Rep (Q env) h pol ts ps rs m 0 out)
    | _ => False

end Architect.Replace
