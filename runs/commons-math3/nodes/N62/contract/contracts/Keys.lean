/-
N62's contract (DESIGN.md §3.8), under N61 (MathArrays.sortInPlace and MathUtils.hash, wave
W30). Two stateless classes.
`Orders.permutation(x, inc)` for a double[] x holding xs returns a new int[] holding
R135's `siPerm xs inc` (the stable order of the indices by Double.compare, increasing or
decreasing), leaving x and every other double[] as it was. `Orders.permute(a, p)` for a double[] a holding ys and an
int[] p holding a permutation of 0 .. ys.length - 1 writes ys[p[i]] to a[i] and changes
nothing else.
`Hashes.of(x)` returns R136's `hsD x` (Double.hashCode), and `Hashes.of(v)` returns 0 for
null and R136's `hsArr xs` (Arrays.hashCode) for a double[] holding xs, leaving it as it was.
Nothing else.
SKETCH: see harvest/waves/W30/statements/R135.lean, R136.lean,
harvest/waves/W23/lean/Quant.lean and harvest/waves/W9/lean/Cmp.lean.
-/
import JVM
import Architect.Quant
import Architect.Cmp

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Vec Architect.Arr Architect.Quant Architect.Cmp

def ORDERS : String := "org.apache.commons.math3.util.Orders"

def oPerm (xs : List JDouble) (inc : Bool) : List Nat :=
  (List.range xs.length).mergeSort (fun i j => if inc then cmpLe (xs.getD i 0) (xs.getD j 0) else cmpLe (xs.getD j 0) (xs.getD i 0))

def OrdersAt : Program → Prop := fun P =>
  (∀ h v xs inc, DArr P h v xs →
    ∃ o, RunsEntry P ⟨ORDERS, "permutation", "([DZ)[I"⟩ [v, .bool inc] h o ∧ Kept P h [v] o ∧
      ∃ r h', o = .ret r h' ∧ Fresh h r ∧ IArr P h' r ((oPerm xs inc).map Int.ofNat) ∧
      (∀ u zs, DArr P h u zs → DArr P h' u zs)) ∧
  (∀ h a q ys ps, DArr P h a ys → IArr P h q ps → ps.length = ys.length →
    (ps.map Int.toNat).Perm (List.range ys.length) → (∀ k ∈ ps, 0 ≤ k) →
    ∃ o, RunsEntry P ⟨ORDERS, "permute", "([D[I)V"⟩ [a, q] h o ∧ (∃ h', o = .ret .void h') ∧
      DArr P o.heap a (ps.map (fun k => ys.getD k.toNat 0)) ∧ IArr P o.heap q ps ∧
      (∀ u zs, u ≠ a → DArr P h u zs → DArr P o.heap u zs))


def HASHES : String := "org.apache.commons.math3.util.Hashes"

def hBits (x : JDouble) : UInt64 := if x.isNaN then 0x7FF8000000000000 else x.bits
def hD (x : JDouble) : Int32 := (hBits x ^^^ (hBits x >>> 32)).toUInt32.toInt32
def hArr (xs : List JDouble) : Int32 := xs.foldl (fun h x => 31 * h + hD x) 1

def HashesAt : Program → Prop := fun P =>
  (∀ h x, ∃ o, RunsEntry P ⟨HASHES, "of", "(D)I"⟩ [.double x] h o ∧ ∃ h', o = .ret (.int (hD x).toInt) h') ∧
  (∀ h, ∃ o, RunsEntry P ⟨HASHES, "of", "([D)I"⟩ [.null] h o ∧ ∃ h', o = .ret (.int 0) h') ∧
  (∀ h v xs, DArr P h v xs → ∃ o, RunsEntry P ⟨HASHES, "of", "([D)I"⟩ [v] h o ∧ Kept P h [v] o ∧
    ∃ h', o = .ret (.int (hArr xs).toInt) h')

def KeysAt : Program → Prop := fun P => OrdersAt P ∧ HashesAt P

/-- For every environment. -/
def KeysC : (Env → Program) → Prop := fun Q => ∀ env, KeysAt (Q env)

end Architect.Contracts
