/-
Shared definitions of the root statements R22–R30 (wave W3) for Commons Math's
`BigFraction`: exact rational arithmetic on BigInteger parts, observed only through
`getNumerator()` and `getDenominator()` (the lowest-terms form, sign on the numerator).

SKETCH, like Fraction.lean: not elaborated here; its digest is pinned (source-closure-v1).
It uses `RunsEntry` (jvm2lean #1) and `Client` (#8, open).
-/
import JVM
import Architect.Fraction

namespace Architect.BigFrac
open JVM Architect.Fraction

def BF : String := "org.apache.commons.math3.fraction.BigFraction"
def NAE : String := "org.apache.commons.math3.exception.NullArgumentException"
def ZE : String := "org.apache.commons.math3.exception.ZeroException"

/-- `v` is a BigFraction whose observers give the lowest-terms parts of `q`. -/
def Big (P : Program) (h : Heap) (v : Value) (q : Rat) : Prop :=
  Observes P h v ⟨BF, "getNumerator", "()Ljava/math/BigInteger;"⟩ (.bigint q.num) ∧
  Observes P h v ⟨BF, "getDenominator", "()Ljava/math/BigInteger;"⟩ (.bigint q.den)

/-- Returns a BigFraction of value `q`, leaving the arguments as they were. -/
def RetBig (P : Program) (h : Heap) (args : List Value) (q : Rat) (o : Outcome) : Prop :=
  (∃ v h', o = .ret v h' ∧ Big P h' v q) ∧ FrameKept P h args o

def BFd : String := "Lorg/apache/commons/math3/fraction/BigFraction;"
def BIr : String := "Ljava/math/BigInteger;"

/-- `v`, passed for a parameter of descriptor `d`, has value `x`: a BigFraction, a
    BigInteger, an int or a long. -/
def Arg (P : Program) (h : Heap) (d : String) (v : Value) (x : Rat) : Prop :=
  if d = BFd then Big P h v x
  else if d = BIr then v = .bigint x.num ∧ x.den = 1
  else if d = "I" then v = .int x.num ∧ x.den = 1
  else v = .long x.num ∧ x.den = 1

/-- The four overloads of a binary operation `m` (BigFraction, BigInteger, int, long):
    the value `op q x` exactly, MathArithmeticException where `op` gives none, and
    NullArgumentException for a null BigFraction or BigInteger. -/
def Binary (m : String) (op : Rat → Rat → Option Rat) : (Env → Program) → Prop := fun Q =>
  ∀ d ∈ [BFd, BIr, "I", "J"], Root ⟨BF, m, "(" ++ d ++ ")" ++ BFd⟩ (fun P args h o =>
    ∀ r v q, args = [r, v] → Big P h r q →
      (v = .null → (d = BFd ∨ d = BIr) → o.throwsExactly NAE) ∧
      (∀ x, Arg P h d v x → match op q x with
        | some w => RetBig P h args w o
        | none => o.throwsExactly MAE)) Q

/-- A unary operation `m`: the value `op q`, or the exception `ex` where `op` gives none. -/
def Unary (m : String) (op : Rat → Option Rat) (ex : String) : (Env → Program) → Prop :=
  Root ⟨BF, m, "()" ++ BFd⟩ (fun P args h o => ∀ r q, args = [r] → Big P h r q →
    match op q with
    | some w => RetBig P h args w o
    | none => o.throwsExactly ex)

end Architect.BigFrac
