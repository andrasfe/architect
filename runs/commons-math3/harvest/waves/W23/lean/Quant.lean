/-
Shared definitions of the root statements R127–R128 (wave W23): Commons Math's `Percentile`
(and `Median`, a Percentile of 50) with its defaults, the LEGACY estimation and the REMOVED
NaN strategy, on a slice of a double[].

The class Javadoc gives the algorithm: with n the length of the sorted array, the element
itself for n = 1, else pos = p·(n + 1)/100 and d its fractional part; the smallest element
for pos < 1, the largest for pos ≥ n, else lower + d·(upper − lower) with lower the element
at (1-based) position floor(pos) and upper the next (`legacy`, in IEEE double as the original
computes it: p/100 first, then the product). It orders the data as Double.compareTo does,
NaN above +∞, and works its example with the NaN kept: the median of {0, 1, 2, 3, 4, NaN}
is 2.5. The original's default NaN strategy (REMOVED) drops NaNs first, giving 2, and its
selection compares with `<`, so a zero it picks may have either sign. Both readings are
allowed (`PctVal`); the roots pin the result wherever they agree, that is wherever the slice
has no NaN, up to the sign of a zero result.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open), `Observes` and `StrOf` (a String
object holding that text).
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr

namespace Architect.Quant
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr

def PCT : String := "org.apache.commons.math3.stat.descriptive.rank.Percentile"
def ET : String := "org.apache.commons.math3.stat.descriptive.rank.Percentile$EstimationType"
def NS : String := "org.apache.commons.math3.stat.ranking.NaNStrategy"
def MIAE : String := "org.apache.commons.math3.exception.MathIllegalArgumentException"

/-- Double.compareTo's order: -∞ < … < -0.0 < 0.0 < … < +∞ < NaN (every NaN alike). -/
def cmpLe (a b : JDouble) : Bool :=
  if b.isNaN then true else if a.isNaN then false
  else dlt a b || (a.bits = b.bits) || (deq a b && !(a.bits = 0))

def sortCmp (xs : List JDouble) : List JDouble := xs.mergeSort cmpLe

/-- The LEGACY estimate of the p-th percentile of the sorted list s (n = |s| ≥ 1). -/
def legacy (p : JDouble) (s : List JDouble) : JDouble :=
  let n := s.length
  let q := p / 100
  let pos := if q.bits = 0 then (0 : JDouble) else if deq q 1 then JDouble.ofNat n else q * JDouble.ofNat (n + 1)
  let fpos := JDouble.floor pos
  let dif := pos - fpos
  let at (i : Nat) : JDouble := s.getD i 0
  if dlt pos 1 then at 0
  else if !(dlt pos (JDouble.ofNat n)) then at (n - 1)
  else
    let k := fpos.toNat
    at (k - 1) + dif * (at k - at (k - 1))

/-- r and w are the same double, or both zeros. -/
def sameZ (r w : JDouble) : Prop := sameD r w ∨ (r.isZero ∧ w.isZero)

/-- The allowed results on a slice xs of length ≥ 2: the Javadoc's reading (NaN kept, above
    +∞) or the original's (NaN removed: NaN when nothing is left, a zero of either sign). -/
def PctVal (xs : List JDouble) (p : JDouble) (r : JDouble) : Prop :=
  sameD r (legacy p (sortCmp xs)) ∨
  (let ys := xs.filter (fun x => !x.isNaN)
   if ys = [] then r.isNaN else sameZ r (legacy p (sortCmp ys)))

/-- v is the constant `name` of the enum cls: its name() gives that string. -/
def EnumIs (P : Program) (h : Heap) (v : Value) (cls name : String) : Prop :=
  ∃ s, Observes P h v ⟨cls, "name", "()Ljava/lang/String;"⟩ s ∧ StrOf P h s name

/-- The class name of the object v (v.getClass().getName()) is cls. -/
def ClassIs (P : Program) (h : Heap) (v : Value) (cls : String) : Prop :=
  ∃ c, Observes P h v ⟨"java.lang.Object", "getClass", "()Ljava/lang/Class;"⟩ c ∧
    ∃ s, Observes P h c ⟨"java.lang.Class", "getName", "()Ljava/lang/String;"⟩ s ∧ StrOf P h s cls

def KS : String := "org.apache.commons.math3.util.KthSelector"
def MO3 : String := "org.apache.commons.math3.util.MedianOf3PivotingStrategy"
def MEDIAN : String := "org.apache.commons.math3.stat.descriptive.rank.Median"

/-- k is a KthSelector with the default pivoting, a MedianOf3PivotingStrategy (as
    new KthSelector() makes it). -/
def DefaultSel (P : Program) (h : Heap) (k : Value) : Prop :=
  ∃ s, Observes P h k ⟨KS, "getPivotingStrategy", "()Lorg/apache/commons/math3/util/PivotingStrategyInterface;"⟩ s ∧
    ClassIs P h s MO3

/-- v is a Percentile with the defaults, as Percentile(double) and Median() make it (the only
    constructors the boundary reaches): its class is Percentile or Median (no subclass that
    overrides the work array), getEstimationType() is LEGACY, getNaNStrategy() is REMOVED,
    getKthSelector() has the default pivoting, and getQuantile() is q. -/
def DefaultPct (P : Program) (h : Heap) (v : Value) (q : JDouble) : Prop :=
  (ClassIs P h v PCT ∨ ClassIs P h v MEDIAN) ∧
  (∃ e, Observes P h v ⟨PCT, "getEstimationType", "()L" ++ ET.replace "." "/" ++ ";"⟩ e ∧ EnumIs P h e ET "LEGACY") ∧
  (∃ s, Observes P h v ⟨PCT, "getNaNStrategy", "()L" ++ NS.replace "." "/" ++ ";"⟩ s ∧ EnumIs P h s NS "REMOVED") ∧
  (∃ k, Observes P h v ⟨PCT, "getKthSelector", "()L" ++ KS.replace "." "/" ++ ";"⟩ k ∧ DefaultSel P h k) ∧
  (∃ a, Observes P h v ⟨PCT, "getQuantile", "()D"⟩ (.double a) ∧ sameD a q)

/-- The outcome of evaluate on the slice [b, b + l) of the array u holding xs with p: some
    MathIllegalArgumentException for a null array, a negative b or l, b + l past the end, or
    p outside (0, 100] (p not NaN); NaN for l = 0; xs[b] for l = 1; else PctVal. Left open:
    b + l beyond the int range, p NaN. The array is left as it was. -/
def Eval (P : Program) (h : Heap) (u : Value) (b l : Int) (p : JDouble) (o : Outcome) : Prop :=
  (u = .null → o.throws MIAE) ∧
  ∀ xs, DArr P h u xs →
    Kept P h [u] o ∧
    (b + l ≤ 2147483647 → (b < 0 ∨ l < 0 ∨ xs.length < b + l) → o.throws MIAE) ∧
    (0 ≤ b → 0 ≤ l → b + l ≤ xs.length → p.isNaN = false →
      (¬ (dlt 0 p ∧ !(dlt 100 p)) → o.throws MIAE) ∧
      (dlt 0 p ∧ !(dlt 100 p) →
        let sl := (xs.drop b.toNat).take l.toNat
        (l = 0 → RetP (fun r => r.isNaN) o) ∧
        (l = 1 → RetD (xs.getD b.toNat 0) o) ∧
        (2 ≤ l → RetP (PctVal sl p) o)))
  where RetP (f : JDouble → Prop) (o : Outcome) : Prop := ∃ r h', o = .ret (.double r) h' ∧ f r

/-- An entry of Percentile on a receiver with the defaults and quantile q, which it keeps
    (on a return, getQuantile() still gives q, unless the spec says otherwise). -/
def OnPct (m d : String) (spec : Program → Heap → Value → JDouble → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨PCT, m, d⟩ (fun P args h o => ∀ r q rest, args = r :: rest → DefaultPct P h r q → spec P h r q rest o)

end Architect.Quant
