/-
N22's contract (DESIGN.md §3.8), under N21 (the powers of ArithmeticUtils, wave W10): for any
int or long k and int e, `Exponentiation.fits(k, e)` is true exactly when e ≥ 0 and k^e lies
in the int (long) range; for e ≥ 0, `wrapped(k, e)` is k^e reduced to 32 (64) bit two's
complement, as Java's int (long) multiplication gives it; and for a non-null k and e ≥ 0,
`big(k, e)` is the BigInteger k^e, except in `BigOpen k e` (|k| ≥ 2, more than 2^28 bits),
which is left open as in R86. 0^0 is 1. Nothing else.
SKETCH: see harvest/waves/W10/lean/Powers.lean.
-/
import JVM
import Architect.Powers

namespace Architect.Contracts
open JVM Architect.Fraction Architect.Checked Architect.Powers

def EXPN : String := "org.apache.commons.math3.util.Exponentiation"

/-- n reduced to `bits`-bit two's complement. -/
def twos (bits : Nat) (n : Int) : Int := (n + 2^(bits-1)) % 2^bits - 2^(bits-1)

/-- k^e (e ≥ 0) lies in the `bits`-bit range. -/
def inRange (bits : Nat) (k e : Int) : Bool := decide (0 ≤ e ∧ -2^(bits-1) ≤ k ^ e.toNat ∧ k ^ e.toNat < 2^(bits-1))

/-- Entry m of Exponentiation on args terminates with `spec`. -/
def PowCalls (P : Program) (m d : String) (args : List Value) (h : Heap) (spec : Outcome → Prop) : Prop :=
  ∃ o, RunsEntry P ⟨EXPN, m, d⟩ args h o ∧ spec o

def RetBool (b : Bool) (o : Outcome) : Prop := ∃ h, o = .ret (.bool b) h
def RetInt (n : Int) (o : Outcome) : Prop := ∃ h, o = .ret (.int n) h
def RetLong (n : Int) (o : Outcome) : Prop := ∃ h, o = .ret (.long n) h

def ExponentiationAt : Program → Prop := fun P => ∀ h,
  (∀ k e, PowCalls P "fits" "(II)Z" [.int k, .int e] h (RetBool (inRange 32 k e))) ∧
  (∀ k e, PowCalls P "fits" "(JI)Z" [.long k, .int e] h (RetBool (inRange 64 k e))) ∧
  (∀ k e, 0 ≤ e → PowCalls P "wrapped" "(IJ)I" [.int k, .long e] h (RetInt (twos 32 (k ^ e.toNat)))) ∧
  (∀ k e, 0 ≤ e → PowCalls P "wrapped" "(JJ)J" [.long k, .long e] h (RetLong (twos 64 (k ^ e.toNat)))) ∧
  (∀ k e, 0 ≤ e → PowCalls P "big" "(Ljava/math/BigInteger;Ljava/math/BigInteger;)Ljava/math/BigInteger;"
    [.bigint k, .bigint e] h (fun o => BigOpen k e ∨ RetBigInt (k ^ e.toNat) o))

/-- For every environment. -/
def ExponentiationC : (Env → Program) → Prop := fun Q => ∀ env, ExponentiationAt (Q env)

end Architect.Contracts
