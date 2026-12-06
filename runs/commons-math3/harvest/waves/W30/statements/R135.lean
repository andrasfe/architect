/-
Root statement R135 (wave W30). MathArrays.sortInPlace(x, dir, yList) and sortInPlace(x,
yList) (increasing) (E2901-E2902): NullArgumentException (exactly) for a null x; then, for
each y of yList in order, NullArgumentException (exactly) for a null y and
DimensionMismatchException (exactly) for a y of another length than x; nothing is changed
when it throws. Otherwise x is sorted, increasing or decreasing as Double.compare orders
(-0.0 before 0.0, NaN last when increasing), stably (equal entries keep their order), and
every y is reordered the same way: afterwards x[i] = x0[p(i)] and y[i] = y0[p(i)] for that
one permutation p; no other double[] changes. It uses `ObjArr` (harvest/waves/W8/lean/Arr.lean)
for the double[][] yList.
Left open: a null yList, a null dir (the original sorts decreasing; with a null x too),
arrays that occur twice among x and yList when nothing throws (the original reorders such
an array twice), every message.
SKETCH: see harvest/waves/W18/lean/Mono.lean (DirIs), harvest/waves/W23/lean/Quant.lean
(cmpLe) and harvest/waves/W8/lean/Arr.lean (ObjArr).
-/
import JVM
import Architect.Mono
import Architect.Quant

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Mono Architect.Quant

/-- The stable order of the indices of xs: increasing (inc) or decreasing as Double.compare. -/
def siPerm (xs : List JDouble) (inc : Bool) : List Nat :=
  (List.range xs.length).mergeSort (fun i j => if inc then cmpLe (xs.getD i 0) (xs.getD j 0) else cmpLe (xs.getD j 0) (xs.getD i 0))

def siApply (p : List Nat) (ys : List JDouble) : List JDouble := p.map (fun i => ys.getD i 0)

/-- The arrays vs (x first) hold the same values after the call as in h. -/
def siSame (P : Program) (h : Heap) (vs : List Value) (o : Outcome) : Prop :=
  ∀ v ∈ vs, ∀ zs, DArr P h v zs → DArr P o.heap v zs

def siSpec (P : Program) (h : Heap) (v : Value) (inc : Bool) (yl : Value) (o : Outcome) : Prop :=
  (v = .null → o.throwsExactly NAEX ∧ ∀ ws, ObjArr P h yl ws → siSame P h ws o) ∧
  ∀ xs ws, DArr P h v xs → ObjArr P h yl ws →
    let firstBad := ws.findIdx? (fun w => w = .null ∨ ∀ ys, DArr P h w ys → ys.length ≠ xs.length)
    match firstBad with
    | some k => (ws.getD k .null = .null → o.throwsExactly NAEX) ∧
                (ws.getD k .null ≠ .null → o.throwsExactly DIMX) ∧ siSame P h (v :: ws) o
    | none => (v :: ws).Nodup →
              RetV o ∧ DArr P o.heap v (siApply (siPerm xs inc) xs) ∧
              (∀ w ∈ ws, ∀ ys, DArr P h w ys → DArr P o.heap w (siApply (siPerm xs inc) ys)) ∧
              (∀ u zs, u ∉ v :: ws → DArr P h u zs → DArr P o.heap u zs)

def R135 : (Env → Program) → Prop := fun Q =>
  Root ⟨MA, "sortInPlace", "([D" ++ ODIRD ++ "[[D)V"⟩ (fun P args h o => ∀ v d inc yl, args = [v, d, yl] →
    DirIs P h d inc → siSpec P h v inc yl o) Q ∧
  Root ⟨MA, "sortInPlace", "([D[[D)V"⟩ (fun P args h o => ∀ v yl, args = [v, yl] → siSpec P h v true yl o) Q

end Architect.Roots
