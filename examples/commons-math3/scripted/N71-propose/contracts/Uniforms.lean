/-
N72's contract (DESIGN.md §3.8), under N71 (the uniform distributions, wave W90), on any
arguments, bit for bit (as Double.equals):
`Uniforms.densityR(l, u, x)` is NaN at NaN x, else densR l u x; `cdfR(l, u, x)` is cdfR l u x;
`quantileR(l, u, p)` is l where p == 0, u where p == 1, else qR l u p; `meanR(l, u)` is
0.5 · l + 0.5 · u where l and u are finite and l + u is not, else 0.5 · (l + u);
`varianceR(l, u)` is (u - l)² / 12; on ints, `probabilityI(l, u, x)` is probI l u x,
`cdfI(l, u, x)` is cdfI l u x, `meanI(l, u)` is meanI l u and `varianceI(l, u)` is
varI (u - l + 1), the counts taken exactly (Unif.lean). Nothing else.
SKETCH: see harvest/waves/W90/lean/Unif.lean.
-/
import JVM
import Architect.Unif

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Unif

def UNIFORMS : String := "org.apache.commons.math3.distribution.Uniforms"

def Ddd (m : String) (f : JDouble → JDouble → JDouble → JDouble) : Program → Prop := fun P =>
  ∀ h l u x, ∃ o, RunsEntry P ⟨UNIFORMS, m, "(DDD)D"⟩ [.double l, .double u, .double x] h o ∧ RetD (f l u x) o
def Dd (m : String) (f : JDouble → JDouble → JDouble) : Program → Prop := fun P =>
  ∀ h l u, ∃ o, RunsEntry P ⟨UNIFORMS, m, "(DD)D"⟩ [.double l, .double u] h o ∧ RetD (f l u) o
def Iii (m : String) (f : Int → Int → Int → JDouble) : Program → Prop := fun P =>
  ∀ h l u x, IntRange l → IntRange u → IntRange x →
    ∃ o, RunsEntry P ⟨UNIFORMS, m, "(III)D"⟩ [.int l, .int u, .int x] h o ∧ RetD (f l u x) o
def Ii (m : String) (f : Int → Int → JDouble) : Program → Prop := fun P =>
  ∀ h l u, IntRange l → IntRange u → ∃ o, RunsEntry P ⟨UNIFORMS, m, "(II)D"⟩ [.int l, .int u] h o ∧ RetD (f l u) o

def meanRc (l u : JDouble) : JDouble :=
  if fin l && fin u && !fin (l + u) then half * l + half * u else half * (l + u)
def quantRc (l u p : JDouble) : JDouble :=
  if dEq p 0 then l else if dEq p 1 then u else qR l u p

def UniformsAt : Program → Prop := fun P =>
  Ddd "densityR" (fun l u x => if x.isNaN then JDouble.nan else densR l u x) P ∧
  Ddd "cdfR" cdfR P ∧
  Ddd "quantileR" quantRc P ∧
  Dd "meanR" meanRc P ∧
  Dd "varianceR" (fun l u => (u - l) * (u - l) / twelve) P ∧
  Iii "probabilityI" probI P ∧
  Iii "cdfI" cdfI P ∧
  Ii "meanI" meanI P ∧
  Ii "varianceI" (fun l u => varI (JDouble.ofInt (nU l u))) P

/-- For every environment. -/
def UniformsC : (Env → Program) → Prop := fun Q => ∀ env, UniformsAt (Q env)

end Architect.Contracts
