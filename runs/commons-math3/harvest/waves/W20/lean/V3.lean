/-
Shared definitions of the root statements R115–R119 (wave W20) for Commons Math's
`Vector3D` (geometry.euclidean.threed): norms, sums and products of 3D vectors, bit for bit
in IEEE double. A Vector3D is read through its observers getX, getY and getZ (`V3v`).
dotProduct, crossProduct and the scaled add and subtract use the accurate linear
combination of W19 (Lin.lean: `lcPairs`, and `LinOK`, which also allows the exact sum where
the original overflows on finite factors).

Where the Euclidean norm of a vector with finite components that are not all zero is not
what x·x + y·y + z·z suggests (that sum overflows to infinity, or falls below the smallest
normal double, so the original loses the norm: `Lost`), the Javadoc's norm and the
original's differ; there getNorm and distance only give a double that is not NaN and not below 0
(`NormLike`), normalize returns a Vector3D or throws MathArithmeticException, and getNormSq and
distanceSq may also give the exact sum of the squares rounded to a double (`SqVal`). Where a component is
-0.0, hashCode may also be the hash of the vector with +0.0 in its place: Vector3D.equals
holds between (0, 0, 0) and (-0, 0, 0), and Object.hashCode's contract asks equal objects
for one hash, which the original breaks.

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

namespace Architect.V3
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Lin

def V3 : String := "org.apache.commons.math3.geometry.euclidean.threed.Vector3D"
def V3d : String := "Lorg/apache/commons/math3/geometry/euclidean/threed/Vector3D;"
/-- The geometry.Vector interface type in a descriptor. -/
def VECd : String := "Lorg/apache/commons/math3/geometry/Vector;"

structure T where
  x : JDouble
  y : JDouble
  z : JDouble

/-- v is a Vector3D whose observers give t (as Double.equals). -/
def V3v (P : Program) (h : Heap) (v : Value) (t : T) : Prop :=
  (∃ a, Observes P h v ⟨V3, "getX", "()D"⟩ (.double a) ∧ sameD a t.x) ∧
  (∃ b, Observes P h v ⟨V3, "getY", "()D"⟩ (.double b) ∧ sameD b t.y) ∧
  (∃ c, Observes P h v ⟨V3, "getZ", "()D"⟩ (.double c) ∧ sameD c t.z)

/-- Returns a Vector3D whose components meet p, q and r. -/
def RetV3 (P : Program) (p q r : JDouble → Prop) (o : Outcome) : Prop :=
  ∃ v h' a b c, o = .ret v h' ∧ V3v P h' v ⟨a, b, c⟩ ∧ p a ∧ q b ∧ r c

/-- Returns a double that meets p. -/
def RetP (p : JDouble → Prop) (o : Outcome) : Prop := ∃ r h, o = .ret (.double r) h ∧ p r

/-- Java's == on doubles. -/
def eqJ (a b : JDouble) : Bool := !a.isNaN && !b.isNaN && !dlt a b && !dlt b a

def anyNaN (t : T) : Bool := t.x.isNaN || t.y.isNaN || t.z.isNaN
def anyInf (t : T) : Bool := !t.x.isFinite && !t.x.isNaN || !t.y.isFinite && !t.y.isNaN || !t.z.isFinite && !t.z.isNaN

def is (w : JDouble) : JDouble → Prop := fun a => sameD a w

/-- A component that is the accurate combination of the pairs ps as the original computes it
    (lcPairs), or, where every factor is finite but that is not, the exact value rounded to a
    double (as LinOK, Lin.lean). -/
def LinVal (ps : List (JDouble × JDouble)) : JDouble → Prop := fun r =>
  let v := lcPairs ps
  if (ps.all (fun p => p.1.isFinite && p.2.isFinite)) && !v.isFinite then sameD r v ∨ sameD r (exactL ps)
  else sameD r v

def normSqT (t : T) : JDouble := t.x * t.x + t.y * t.y + t.z * t.z
def norm1T (t : T) : JDouble := absD t.x + absD t.y + absD t.z
def normInfT (t : T) : JDouble := maxD (maxD (absD t.x) (absD t.y)) (absD t.z)
def sub (u t : T) : T := ⟨u.x - t.x, u.y - t.y, u.z - t.z⟩

/-- x is 0.0 or -0.0. -/
def isZero (x : JDouble) : Bool := (x.bits &&& 0x7FFFFFFFFFFFFFFF) = 0

def MINNORMAL : JDouble := JDouble.ofBits 0x0010000000000000

/-- The original loses the norm of t: finite components, not all zero, and x·x + y·y + z·z
    infinite or below the smallest normal double. -/
def Lost (t : T) : Bool :=
  t.x.isFinite && t.y.isFinite && t.z.isFinite && !(isZero t.x && isZero t.y && isZero t.z) &&
  (!(normSqT t).isFinite || dlt (normSqT t) MINNORMAL)

/-- x·x + y·y + z·z as the original computes it, or, where the original loses the norm
    (Lost), the exact sum of the squares rounded to a double (the Javadoc's "square of the
    Euclidean norm"). -/
def SqVal (t : T) : JDouble → Prop := fun r =>
  sameD r (normSqT t) ∨ (Lost t = true ∧ sameD r (exactL [(t.x, t.x), (t.y, t.y), (t.z, t.z)]))

/-- MathUtils.hash(d): the int of the bits of Double.doubleToLongBits(d) xor their high half. -/
def hashD (d : JDouble) : Int :=
  let b := (if d.isNaN then 0x7ff8000000000000 else d.bits)
  wrap (b ^^^ (b >>> 32)).toNat

/-- hashCode as the original computes it: 642 for a NaN vector, else
    643 · (164 · hash(x) + 3 · hash(y) + hash(z)) in int arithmetic. -/
def hashT (t : T) : Int :=
  if t.x.isNaN || t.y.isNaN || t.z.isNaN then 642
  else wrap (643 * (164 * hashD t.x + 3 * hashD t.y + hashD t.z))

/-- t with -0.0 components read as +0.0. -/
def plusZero (t : T) : T := ⟨t.x + 0, t.y + 0, t.z + 0⟩

/-- The vectors among the arguments are left as they were: on a return, each still observes
    the components it had (Vector3D is immutable). -/
def KeptV3 (P : Program) (h : Heap) (args : List Value) (o : Outcome) : Prop :=
  ∀ w s, w ∈ args → V3v P h w s → ∀ x h', o = .ret x h' → V3v P h' w s

/-- An instance entry m of Vector3D on a receiver t with arguments rest. An argument that is
    not a Vector3D (null, or another Vector such as a Vector2D) meets no `V3v` and is left
    open. -/
def OnV3 (m d : String) (spec : Program → Heap → T → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨V3, m, d⟩ (fun P args h o => KeptV3 P h args o ∧ ∀ r t rest, args = r :: rest → V3v P h r t → spec P h t rest o)

/-- A static entry m of Vector3D on two vectors (a null one is left open). -/
def StaticV3 (m d : String) (spec : Program → Heap → T → T → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨V3, m, d⟩ (fun P args h o => KeptV3 P h args o ∧ ∀ u v s t, args = [u, v] → V3v P h u s → V3v P h v t → spec P h s t o)

/-- Where the original loses the norm: a double that is not NaN and not below 0. -/
def NormLike : JDouble → Prop := fun r => r.isNaN = false ∧ dlt r 0 = false

end Architect.V3
