/-
Root statement R108 (wave W16). Covariance.covariance(x, y, biasCorrected) and covariance(x, y) (bias-corrected): MathIllegalArgumentException (exactly) for arrays of two lengths, then for fewer than two values; otherwise the covariance as the original computes it: the two-pass means, the running mean of the products of the deviations, and for the bias-corrected form that times n / (n - 1) (E1501-E1503). Where that running mean overflows although every product of deviations is finite, the class Javadoc's formula (the sum of the products over n - 1 or n) is allowed too. Arrays are left as they were. Left open: a null array (the Javadoc does not say; the original throws NullPointerException) and the receiver's state.
SKETCH: see Cov.lean.
-/
import JVM
import Architect.Cov

namespace Architect.Roots
open JVM Architect.Fraction Architect.Cx Architect.Stats Architect.Mom Architect.Sums Architect.Cov

def covSpec (xs ys : List JDouble) (c : Bool) (o : Outcome) : Prop :=
  (xs.length ≠ ys.length → o.throwsExactly MIAE) ∧
  (xs.length = ys.length → xs.length < 2 → o.throwsExactly MIAE) ∧
  (xs.length = ys.length → 2 ≤ xs.length →
    if (covL xs ys c).isFinite || !productsFinite xs ys then RetD (covL xs ys c) o
    else RetD (covL xs ys c) o ∨ RetD (covSumL xs ys c) o)

/-- Covariance.covariance with descriptor d on a receiver; the arrays are left as they were;
    the receiver's state after the call is left open. -/
def OnCov (d : String) (spec : Program → Heap → List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨COV, "covariance", d⟩ (fun P args h o => ∀ r rest, args = r :: rest → spec P h rest o ∧ Kept P h rest o)

def R108 : (Env → Program) → Prop := fun Q =>
  OnCov "([D[DZ)D" (fun P h rest o => ∀ v w xs ys c, rest = [v, w, .bool c] → DArr P h v xs → DArr P h w ys →
    covSpec xs ys c o) Q ∧
  OnCov "([D[D)D" (fun P h rest o => ∀ v w xs ys, rest = [v, w] → DArr P h v xs → DArr P h w ys →
    covSpec xs ys true o) Q

end Architect.Roots
