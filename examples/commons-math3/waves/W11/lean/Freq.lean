/-
Shared definitions of the root statements R88–R94 (wave W11) for Commons Math's
`Frequency`: a table of keys, in the order of the table's comparator, each with a long
count. A Frequency is read as its table (`Holds`): its keys in order and their counts. Keys
are normalized as the class Javadoc says: an Integer, int or long argument is the Long of
that value, a char the Character. The roots cover tables in natural order and in
`Collections.reverseOrder()`, whose keys compare only within one class (Long, Character,
String, Double, BigInteger), so a key is comparable with a table when it compares with every
key of it.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Fraction

namespace Architect.Freq
open JVM Architect.Fraction

def FQ : String := "org.apache.commons.math3.stat.Frequency"
def FQd : String := "Lorg/apache/commons/math3/stat/Frequency;"
def CMPd : String := "Ljava/lang/Comparable;"
def MIAE : String := EX "MathIllegalArgumentException"
def NULLX : String := EX "NullArgumentException"

/-- A key, by content. -/
inductive Key
  | num (n : Int)       -- Long (an Integer, int or long argument is normalized to it)
  | chr (c : Nat)       -- Character
  | str (s : String)    -- String
  | dbl (d : JDouble)   -- Double
  | big (n : Int)       -- BigInteger
  | intg (n : Int)      -- Integer, as a raw key (the roots normalize an Integer argument to num)

/-- A string's UTF-16 code units, which String.compareTo compares. -/
def utf16 (s : String) : List Nat :=
  s.toList.foldr (fun c acc => (if c.toNat < 0x10000 then [c.toNat]
    else [0xD800 + (c.toNat - 0x10000) / 0x400, 0xDC00 + (c.toNat - 0x10000) % 0x400]) ++ acc) []

/-- The natural order of two keys of one class (Double by Double.compareTo: -0.0 before 0.0,
    NaN last); none for keys of two classes, which do not compare. -/
def natural : Key → Key → Option Ordering
  | .num a, .num b => some (compare a b)
  | .chr a, .chr b => some (compare a b)
  | .str a, .str b => some (compare (utf16 a) (utf16 b))
  | .dbl a, .dbl b => some (compare (JDouble.compareKey a) (JDouble.compareKey b))
  | .big a, .big b => some (compare a b)
  | .intg a, .intg b => some (compare a b)
  | _, _ => none

/-- The table's order: natural, or reversed. -/
def ord (rev : Bool) (a b : Key) : Option Ordering := (natural a b).map (fun o => if rev then o.swap else o)

/-- A table: keys in strictly increasing order with their counts. -/
abbrev Table := List (Key × Int)

def Ordered (rev : Bool) (t : Table) : Prop := t.Pairwise (fun p q => ord rev p.1 q.1 = some .lt)

/-- `v` is a Frequency in order `rev` holding table t (read from its map), every count a long. -/
def Holds (P : Program) (h : Heap) (v : Value) (rev : Bool) (t : Table) : Prop :=
  Ordered rev t ∧ (∀ p ∈ t, -2^63 ≤ p.2 ∧ p.2 < 2^63) ∧ Observes P h v ⟨FQ, "table", "()"⟩ (.table rev t)

/-- Argument `v` denotes key k, normalized as the Javadoc says (null denotes none: a null key is
    left open, and so is a key of any other class: Short, Byte, Float, ...). -/
def KeyOf (P : Program) (h : Heap) (v : Value) (k : Key) : Prop :=
  (∃ n, k = .num n ∧ (v = .int n ∨ v = .long n ∨ Observes P h v ⟨"java.lang.Long", "longValue", "()J"⟩ (.long n)
      ∨ Observes P h v ⟨"java.lang.Integer", "intValue", "()I"⟩ (.int n))) ∨
  (∃ c, k = .chr c ∧ (v = .char c ∨ Observes P h v ⟨"java.lang.Character", "charValue", "()C"⟩ (.char c))) ∨
  (∃ s, k = .str s ∧ Observes P h v ⟨"java.lang.String", "toString", "()Ljava/lang/String;"⟩ (.string s)) ∨
  (∃ d, k = .dbl d ∧ Observes P h v ⟨"java.lang.Double", "doubleValue", "()D"⟩ (.double d)) ∨
  (∃ n, k = .big n ∧ v = .bigint n)

/-- Argument `v` denotes key k as it is, without normalizing an Integer (for the child's map). -/
def RawKeyOf (P : Program) (h : Heap) (v : Value) (k : Key) : Prop :=
  (∃ n, k = .num n ∧ Observes P h v ⟨"java.lang.Long", "longValue", "()J"⟩ (.long n)) ∨
  (∃ n, k = .intg n ∧ Observes P h v ⟨"java.lang.Integer", "intValue", "()I"⟩ (.int n)) ∨
  (∃ c, k = .chr c ∧ Observes P h v ⟨"java.lang.Character", "charValue", "()C"⟩ (.char c)) ∨
  (∃ s, k = .str s ∧ Observes P h v ⟨"java.lang.String", "toString", "()Ljava/lang/String;"⟩ (.string s)) ∨
  (∃ d, k = .dbl d ∧ Observes P h v ⟨"java.lang.Double", "doubleValue", "()D"⟩ (.double d)) ∨
  (∃ n, k = .big n ∧ v = .bigint n)

/-- k compares with every key of t. -/
def Comparable (rev : Bool) (k : Key) (t : Table) : Prop := ∀ p ∈ t, (ord rev k p.1).isSome

def count (rev : Bool) (t : Table) (k : Key) : Int :=
  (t.filter (fun p => ord rev p.1 k = some .eq)).foldl (fun s p => s + p.2) 0

def sumT (t : Table) : Int := t.foldl (fun s p => s + p.2) 0

/-- The counts of the keys at or before k. -/
def cum (rev : Bool) (t : Table) (k : Key) : Int :=
  (t.filter (fun p => ord rev p.1 k = some .lt ∨ ord rev p.1 k = some .eq)).foldl (fun s p => s + p.2) 0

/-- t with k's count raised by inc, k inserted in order when absent. -/
def plus (rev : Bool) (t : Table) (k : Key) (inc : Int) : Table :=
  if t.any (fun p => ord rev p.1 k = some .eq) then t.map (fun p => if ord rev p.1 k = some .eq then (p.1, p.2 + inc) else p)
  else (t.filter (fun p => ord rev p.1 k = some .lt)) ++ [(k, inc)] ++ (t.filter (fun p => ord rev p.1 k = some .gt))

/-- Every count positive. -/
def AllPositive (t : Table) : Prop := ∀ p ∈ t, 0 < p.2

/-- Where the sums are pinned: every count positive and the sum a long. -/
def Positive (t : Table) : Prop := AllPositive t ∧ sumT t < 2^63

/-- An instance entry of Frequency on a receiver holding t: `spec`, and every other Frequency
    argument (other than the receiver itself) reads the same after the call. -/
def OnF (m d : String) (spec : Program → Heap → List Value → Bool → Table → List Value → Outcome → Prop) :
    (Env → Program) → Prop :=
  Root ⟨FQ, m, d⟩ (fun P args h o => ∀ r rev t rest, args = r :: rest → Holds P h r rev t →
    spec P h args rev t rest o ∧ (∀ x ∈ rest, x ≠ r → ∀ rv u, Holds P h x rv u → Holds P o.heap x rv u))

/-- The receiver reads t' after the call. -/
def Now (P : Program) (args : List Value) (rev : Bool) (t' : Table) (o : Outcome) : Prop :=
  ∃ r rest, args = r :: rest ∧ Holds P o.heap r rev t'

def RetJ (n : Int) (o : Outcome) : Prop := ∃ h, o = .ret (.long n) h
def RetInt (n : Int) (o : Outcome) : Prop := ∃ h, o = .ret (.int n) h
def RetDbl (d : JDouble) (o : Outcome) : Prop := ∃ h, o = .ret (.double d) h ∧ True
def RetVoid (o : Outcome) : Prop := ∃ h, o = .ret .void h

/-- The argument descriptors of the four overloads, and the key each one's argument denotes. -/
def Overloads : List String := ["(" ++ CMPd ++ ")", "(I)", "(J)", "(C)"]

end Architect.Freq
