/-
N10's contract (DESIGN.md §3.8), under N9 (Complex arithmetic, wave W4):
`Scaled.quotient(a, b, c, d)` for doubles that are not NaN, c and d not both zero (infinite
operands included: Complex.divide uses it for an infinite receiver), returns Smith's quotient
{re, im}; for finite doubles, `Scaled.inverse(a, b)` (a, b not both zero) returns the scaled
reciprocal and `Scaled.modulus(a, b)` the scaled modulus; each bit for bit as in Cx.lean
(`smith`, `recC`, `absC`). Zero tests are Java's `==` (`deq`), so -0.0 counts as zero.
Nothing else; the arrays returned are fresh.
SKETCH: see harvest/waves/W4/lean/Cx.lean.
-/
import JVM
import Architect.Cx

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Cx

def SC : String := "org.apache.commons.math3.complex.Scaled"

def RetPair (P : Program) (h : Heap) (z : C) (o : Outcome) : Prop :=
  ∃ v h', o = .ret v h' ∧ DArr P h' v [z.re, z.im] ∧ Fresh h v

def ScaledC : (Env → Program) → Prop := fun Q =>
  (∀ env h a b c d, ¬ a.isNaN → ¬ b.isNaN → ¬ c.isNaN → ¬ d.isNaN → ¬ (deq c 0 ∧ deq d 0) →
    ∃ o, RunsEntry (Q env) ⟨SC, "quotient", "(DDDD)[D"⟩ [.double a, .double b, .double c, .double d] h o ∧
      RetPair (Q env) h (smith a b c d) o) ∧
  (∀ env h a b, a.isFinite → b.isFinite → ¬ (deq a 0 ∧ deq b 0) →
    ∃ o, RunsEntry (Q env) ⟨SC, "inverse", "(DD)[D"⟩ [.double a, .double b] h o ∧ RetPair (Q env) h (recC ⟨a, b⟩) o) ∧
  (∀ env h a b, a.isFinite → b.isFinite →
    ∃ o, RunsEntry (Q env) ⟨SC, "modulus", "(DD)D"⟩ [.double a, .double b] h o ∧ ∃ h', o = .ret (.double (absC ⟨a, b⟩)) h')

end Architect.Contracts
