/-
Shared definitions of the root statements R84–R87 (wave W10) for the powers in Commons
Math's `ArithmeticUtils`: k^e on int, long and BigInteger, each exact, NotPositiveException
for a negative exponent, MathArithmeticException where the checked versions overflow; and
isPowerOfTwo.

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open) through `Root`, and `.bigint`
values (as BigFrac.lean).
-/
import JVM
import Architect.Fraction
import Architect.Checked

namespace Architect.Powers
open JVM Architect.Fraction Architect.Checked

def NOTPOS : String := "org.apache.commons.math3.exception.NotPositiveException"

/-- A static entry of ArithmeticUtils whose outcome meets `spec` on its arguments. -/
def StaticU (m d : String) (spec : List Value → Outcome → Prop) : (Env → Program) → Prop :=
  Root ⟨AU, m, d⟩ (fun _ args _ o => spec args o)

/-- A negative exponent gives NotPositiveException; otherwise `spec`. -/
def NonNeg (e : Int) (spec : Outcome → Prop) (o : Outcome) : Prop :=
  (e < 0 → o.throwsExactly NOTPOS) ∧ (0 ≤ e → spec o)

/-- A BigInteger result equal to n. -/
def RetBigInt (n : Int) (o : Outcome) : Prop := ∃ h, o = .ret (.bigint n) h

/-- Where a BigInteger power is left open: |k| ≥ 2 and e · bitLength(|k|) > 2^28. There the
    result has more than 2^28 bits, and the original's square and multiply loop builds
    k^(2^⌊log₂ e⌋) squared, which can pass BigInteger's supported range (ArithmeticException)
    or exhaust memory before k^e itself would. -/
def BigOpen (k e : Int) : Prop := 2 ≤ k.natAbs ∧ 2^28 < e * ((k.natAbs.log2 + 1 : Nat) : Int)

end Architect.Powers
