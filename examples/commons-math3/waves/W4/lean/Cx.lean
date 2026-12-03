/-
Shared definitions of the root statements R31–R38 (wave W4) for Commons Math's `Complex`:
arithmetic in IEEE double, bit for bit, observed through `getReal()` and `getImaginary()`.
Each statement gives the Javadoc's special-value rules (NaN, infinities, zero divisors)
and, for the rest, the formula the Javadoc names, in Java's double arithmetic (`JDouble`:
round-to-nearest binary64, as jvm2lean models `dadd`, `dmul`, `ddiv`, `dneg`).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction

namespace Architect.Cx
open JVM Architect.Fraction

def CX : String := "org.apache.commons.math3.complex.Complex"
def CXd : String := "Lorg/apache/commons/math3/complex/Complex;"
def NAE : String := "org.apache.commons.math3.exception.NullArgumentException"

/-- A Complex as its two parts. -/
structure C where
  re : JDouble
  im : JDouble

def C.nan (z : C) : Bool := z.re.isNaN || z.im.isNaN
def C.inf (z : C) : Bool := !z.nan && (z.re.isInf || z.im.isInf)
def NaNC : C := ⟨JDouble.nan, JDouble.nan⟩
def INFC : C := ⟨JDouble.posInf, JDouble.posInf⟩
def ZEROC : C := ⟨0, 0⟩

/-- Java's `==` on doubles: never true for NaN, and 0.0 == -0.0. -/
def deq (x y : JDouble) : Prop :=
  ¬ x.isNaN ∧ ¬ y.isNaN ∧ (x.bits = y.bits ∨ ((JDouble.abs x).bits = 0 ∧ (JDouble.abs y).bits = 0))

/-- `Double.equals`: equal bits, with every NaN collapsed to one. -/
def sameD (x y : JDouble) : Prop := (x.isNaN ∧ y.isNaN) ∨ x.bits = y.bits

/-- `v` is a Complex whose observers give `z` (parts equal as `Double.equals`). -/
def Cv (P : Program) (h : Heap) (v : Value) (z : C) : Prop :=
  (∃ x, Observes P h v ⟨CX, "getReal", "()D"⟩ (.double x) ∧ sameD x z.re) ∧
  (∃ y, Observes P h v ⟨CX, "getImaginary", "()D"⟩ (.double y) ∧ sameD y z.im)

/-- Returns a Complex `w`, leaving the arguments as they were. -/
def RetC (P : Program) (h : Heap) (args : List Value) (w : C) (o : Outcome) : Prop :=
  (∃ v h', o = .ret v h' ∧ Cv P h' v w) ∧ FrameKept P h args o

/-- An instance entry `m` of Complex on a Complex receiver `z` and arguments `rest`. -/
def OnC (m d : String) (spec : Program → Heap → List Value → C → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨CX, m, d⟩ (fun P args h o => ∀ r z rest, args = r :: rest → Cv P h r z → spec P h args z rest o)

/-- Smith's division (the Javadoc's "prescaling of operands"), as Complex.divide computes it. -/
def smith (a b c d : JDouble) : C :=
  if JDouble.abs c < JDouble.abs d then
    let q := c / d; let den := c * q + d; ⟨(a * q + b) / den, (b * q - a) / den⟩
  else
    let q := d / c; let den := d * q + c; ⟨(b * q + a) / den, (b - a * q) / den⟩

end Architect.Cx
