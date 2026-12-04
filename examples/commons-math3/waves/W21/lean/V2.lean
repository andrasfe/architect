/-
Shared definitions of the root statements R120–R124 (wave W21) for Commons Math's
`Vector2D` (geometry.euclidean.twod): norms, sums and products of 2D vectors, bit for bit
in IEEE double. A Vector2D is read through its observers getX and getY (`V2v`).
dotProduct and crossProduct use the accurate linear combination of W19 (Lin.lean: `lcPairs`,
with the exact value rounded allowed too where every factor is finite but the combination is
not: `LinVal`, V3.lean); the scaled add and subtract are the plain x + factor·v.x.

Where the Euclidean norm of a vector with finite components that are not both zero is not
what x·x + y·y suggests (that sum overflows to infinity, or falls below the smallest normal
double, so the original loses the norm: `Lost2`), the Javadoc's norm and the original's
differ; there getNorm and distance only give a double that is not NaN and not below 0
(`NormLike`, V3.lean), normalize returns a Vector2D or throws MathArithmeticException, and
getNormSq and distanceSq may also give the exact sum of the squares rounded (`SqVal2`).
Where a component is -0.0, hashCode may also be the hash of the vector with +0.0 in its
place: Vector2D.equals holds between (0, 0) and (-0, 0), and Object.hashCode's contract asks
equal objects for one hash, which the original breaks.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1), `Client` (#8, open) and `Observes`.
-/
import JVM
import Architect.Fraction
import Architect.Cx
import Architect.Stats
import Architect.Vec
import Architect.Arr
import Architect.Lin
import Architect.V3

namespace Architect.V2
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin Architect.V3

def V2 : String := "org.apache.commons.math3.geometry.euclidean.twod.Vector2D"
def V2d : String := "Lorg/apache/commons/math3/geometry/euclidean/twod/Vector2D;"

structure P2 where
  x : JDouble
  y : JDouble

/-- v is a Vector2D whose observers give t (as Double.equals). -/
def V2v (P : Program) (h : Heap) (v : Value) (t : P2) : Prop :=
  (∃ a, Observes P h v ⟨V2, "getX", "()D"⟩ (.double a) ∧ sameD a t.x) ∧
  (∃ b, Observes P h v ⟨V2, "getY", "()D"⟩ (.double b) ∧ sameD b t.y)

/-- Returns a Vector2D whose components meet p and q. -/
def RetV2 (P : Program) (p q : JDouble → Prop) (o : Outcome) : Prop :=
  ∃ v h' a b, o = .ret v h' ∧ V2v P h' v ⟨a, b⟩ ∧ p a ∧ q b

def anyNaN2 (t : P2) : Bool := t.x.isNaN || t.y.isNaN
def anyInf2 (t : P2) : Bool := !t.x.isFinite && !t.x.isNaN || !t.y.isFinite && !t.y.isNaN

def normSq2 (t : P2) : JDouble := t.x * t.x + t.y * t.y
def norm12 (t : P2) : JDouble := absD t.x + absD t.y
def normInf2 (t : P2) : JDouble := maxD (absD t.x) (absD t.y)
def sub2 (u t : P2) : P2 := ⟨u.x - t.x, u.y - t.y⟩

/-- The original loses the norm of t: finite components, not both zero, and x·x + y·y
    infinite or below the smallest normal double. -/
def Lost2 (t : P2) : Bool :=
  t.x.isFinite && t.y.isFinite && !(isZero t.x && isZero t.y) &&
  (!(normSq2 t).isFinite || dlt (normSq2 t) MINNORMAL)

/-- x·x + y·y as the original computes it, or, where it loses the norm, the exact sum of
    the squares rounded to a double. -/
def SqVal2 (t : P2) : JDouble → Prop := fun r =>
  sameD r (normSq2 t) ∨ (Lost2 t = true ∧ sameD r (exactL [(t.x, t.x), (t.y, t.y)]))

/-- hashCode as the original computes it: 542 for a NaN vector, else
    122 · (76 · hash(x) + hash(y)) in int arithmetic. -/
def hash2 (t : P2) : Int :=
  if t.x.isNaN || t.y.isNaN then 542 else wrap (122 * (76 * hashD t.x + hashD t.y))

def plusZero2 (t : P2) : P2 := ⟨t.x + 0, t.y + 0⟩

/-- The Javadoc's cross product (x2 - x1)(y3 - y1) - (y2 - y1)(x3 - x1) of the points
    p1, p2, p3 computed exactly on finite coordinates, rounded to the nearest double. -/
def exactCross (p3 p1 p2 : P2) : JDouble :=
  JDouble.ofRat ((p2.x.toRat - p1.x.toRat) * (p3.y.toRat - p1.y.toRat) -
                 (p2.y.toRat - p1.y.toRat) * (p3.x.toRat - p1.x.toRat))

def finite2 (t : P2) : Bool := t.x.isFinite && t.y.isFinite

/-- The vectors among the arguments are left as they were. -/
def KeptV2 (P : Program) (h : Heap) (args : List Value) (o : Outcome) : Prop :=
  ∀ w s, w ∈ args → V2v P h w s → ∀ x h', o = .ret x h' → V2v P h' w s

/-- An instance entry m of Vector2D on a receiver t with arguments rest. An argument that is
    not a Vector2D (null, or another Vector) meets no `V2v` and is left open. -/
def OnV2 (m d : String) (spec : Program → Heap → P2 → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨V2, m, d⟩ (fun P args h o => KeptV2 P h args o ∧ ∀ r t rest, args = r :: rest → V2v P h r t → spec P h t rest o)

/-- A static entry m of Vector2D on two vectors (a null one is left open). -/
def StaticV2 (m d : String) (spec : Program → Heap → P2 → P2 → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨V2, m, d⟩ (fun P args h o => KeptV2 P h args o ∧ ∀ u v s t, args = [u, v] → V2v P h u s → V2v P h v t → spec P h s t o)

end Architect.V2
