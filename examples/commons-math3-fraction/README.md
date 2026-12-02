# Commons Math 3.6.1: Fraction

The first slice of a real refactoring with architect: the `Fraction` class of
[Apache Commons Math 3.6.1](https://commons.apache.org/proper/commons-math/) (Apache-2.0).
Its overflow handling is spread over hand-written checks in `addSub`, `multiply`,
`divide` and the constructors, and `add(int)` / `subtract(int)` wrap silently when
`numerator ± i·denominator` leaves int range.

* `boundary.json`: the 15 public entries of the slice, with `getNumerator()` and
  `getDenominator()` as observers, so a rewritten `Fraction` is compared by value, not by
  identity.
* `harvest/statements/R1..R10.lean`: the root statements, from the Javadoc and
  `FractionTest` (`harvest/evidence.json`, E1–E21). They are sketches against the
  definitions in `harvest/lean/Fraction.lean`, which jvm2lean cannot elaborate yet
  (`elaborate_statement` is unavailable at the pin), so every root is graded G1.
* `harvest/oracle/examples/math3/RootOracle.java`: the executable mirror of R1–R10. It
  computes every exact value with `BigInteger`, reads the subject only through the
  observers, and checks that no argument changed during the call.
* `harvest/cases.json`: the literal examples of the tests, the edges where the original
  throws although the result fits or wraps around, and 60 seeded samples per entry around
  the int limits (927 cases).
* `harvest/observations.json`: what the roots pin and what they leave free. Where the
  original throws although the result fits in an int (its 32-bit branch of `add`, dividing
  by a fraction whose numerator is `Integer.MIN_VALUE`, ...), a refactoring may throw or
  return the exact value. The silent wraparound of `add(int)` / `subtract(int)` is free: the
  oracle answers `FREE` there, so those cases are not compared with the original and a
  refactoring may fix the bug.

All ten roots hold on the original program (`tests/test_example.py`, `CommonsMathHarvest`).
The real `roots.lock` needs a person's signed commit; the test approves it under the test
policy only.
