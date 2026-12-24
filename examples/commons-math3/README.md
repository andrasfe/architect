# Commons Math 3.6.1, as one system

A real refactoring with architect: [Apache Commons Math 3.6.1](https://commons.apache.org/proper/commons-math/)
(Apache-2.0, 990 files, 224k lines), re-architected top down as one system run
(`runs/commons-math3`) that grows wave by wave (`architect grow`, `waves/`):

| wave | scope | entries | node |
|---|---|---|---|
| (harvest) | `Fraction`: arithmetic, comparison, formatting | 15 | N0, split: N1 `Rationals.of` |
| W1 | `ArithmeticUtils`: checked add, subtract, multiply, gcd, lcm on int and long | 10 | N2, split: N3 `Exact` |
| W2 | `CombinatoricsUtils` (binomial, factorial, Stirling on long) and `Primes` (test, next, factors) | 6 | N4, split: N5 `Counting`, N6 `IntPrimes` |
| W3 | `BigFraction`: arithmetic with every operand type, negate, abs, reciprocal, reduce, pow, compare, equals, toString | 27 | N7, split: N8 `BigRationals.of` |
| W4 | `Complex`: add, subtract, multiply, divide, negate, conjugate, reciprocal, abs, equals, isNaN, isInfinite | 16 | N9, split: N10 `Scaled` |
| W5 | `StatUtils`: sum, sumSq, product, mean, variance, populationVariance, max, min (whole arrays and ranges), paired differences, normalize | 24 | N11, split: N12 `Moments` |
| W6 | `ArrayRealVector` against any `RealVector`: add, subtract, ebeMultiply, ebeDivide, dotProduct, distances, norms, combine, map*ToSelf, isNaN, isInfinite, equals, append, getEntry | 22 | N13, split: N14 `DenseOps` |
| W7 | `Array2DRowRealMatrix`: add, subtract, multiply, operate, preMultiply, getEntry, setEntry, addToEntry, multiplyEntry, getData, copy, dimensions | 13 | N15, split: N16 `DenseMatrix` |
| W8 | `MathArrays`: scale, element-wise arithmetic, distances on double[] and int[], equals within one ulp, copies, natural, sequence, convolve, concatenate, unique, normalizeArray, checkEqualLength | 24 | N17, split: N18 `ArrayKernels` |
| W9 | `Precision`: equals and equalsIncludingNaN (ulps, eps), equalsWithRelativeTolerance, compareTo, representableDelta; `MathUtils`: equals, reduce, copySign (int, long), checkFinite | 16 | N19, split: N20 `Closeness` |
| W10 | `ArithmeticUtils`: pow on int, long and BigInteger (checked, deprecated wrapping, BigInteger exponents), isPowerOfTwo | 8 | N21, split: N22 `Exponentiation` |
| W11 | `Frequency`: addValue, incrementValue (Comparable, int, long, char), getCount, getPct, getCumFreq, getCumPct, getUniqueCount, getSumFreq, getMode, merge, clear | 29 | N23, split: N24 `Tally` |
| W12 | `Mean` and `Variance`: evaluate on a whole array or a range, weighted and unweighted, and Variance around a given mean | 12 | N25, split: N26 `Spread` |
| W13 | `Sum`, `SumOfSquares` and `Product`: evaluate on a whole array or a range, and Sum's weighted forms | 8 | N27, split: N28 `Totals` |
| W14 | `Max` and `Min`: evaluate on a whole array or a range | 4 | N29, split: N30 `Extremes` |
| W15 | `SemiVariance`: evaluate, downside and upside, against the mean or a cutoff, on a whole array or a range | 6 | N31, split: N32 `Semis` |
| W16 | `Covariance`: covariance of two arrays, bias-corrected or not | 2 | N33, split: N34 `CoMoments` |
| W17 | `Skewness`: evaluate on a whole array or a range | 2 | N35, split: N36 `Skews` |
| W18 | `MathArrays` argument checks: order, sign, NaN, shape, lengths | 12 | N37, split: N38 `Scans` |
| W19 | `MathArrays.linearCombination` on arrays and on 2, 3 or 4 pairs | 4 | N39, split: N40 `Accurate` |
| W20 | `Vector3D`: norms, add and subtract (plain and scaled), negate, scalarMultiply, dot and cross products, distances (instance and static), normalize, isNaN, isInfinite, equals, hashCode | 28 | N41, split: N42 `Triples` |
| W21 | `Vector2D`: norms, add and subtract (plain and scaled), negate, scalarMultiply, dot product, cross product of three points, distances (instance and static), normalize, isNaN, isInfinite, equals, hashCode | 25 | N43, split: N44 `Planar` |
| W22 | `Precision.round` on doubles (all eight `BigDecimal` rounding modes) and `MathUtils.normalizeAngle` | 3 | N45, split: N46 `Decimals` |
| W23 | `Percentile` and `Median` with the defaults: `evaluate` on an array, a slice, or a slice at the stored quantile, and `setQuantile` | 4 | N47, split: N48 `Quantiles` |
| W24 | `Kurtosis`: evaluate on a whole array or a range | 2 | N49, split: N50 `Kurts` |
| W25 | `StandardDeviation`: evaluate on a whole array or a range, around its mean or a given one | 4 | N51, split: N52 `Deviations` |
| W26 | `StatUtils.percentile` on a whole array or a slice | 2 | N53, split: N54 `Pcts` |
| W27 | `StatUtils.mode` on a whole array or a slice | 2 | N55, split: N56 `Modes` |
| W28 | `MathArrays.safeNorm` and `cosAngle` | 2 | N57, split: N58 `Norms` |
| W29 | `MathArrays.verifyValues`, without and with weights | 4 | N59, split: N60 `Weights` |
| W30 | `MathArrays.sortInPlace` (with and without a direction) and `MathUtils.hash` of a double and of a double array | 4 | N61, split: N62 `Orders` and `Hashes` |
| W31 | `Precision` comparisons of floats (within ulps or a tolerance, with and without NaN) and `MathUtils.copySign` on byte and short | 8 | N63, split: N64 `FloatCloseness` and `NarrowSigns` |
| W32 | `AbstractRealMatrix` on an `Array2DRowRealMatrix`: scalarAdd, scalarMultiply, transpose, getNorm, getFrobeniusNorm, getTrace, isSquare, getRow, getColumn | 9 | N65, split: N66 `Grids` |
| W33 | `AbstractRealMatrix` on an `Array2DRowRealMatrix`: getSubMatrix and copySubMatrix by ranges and by selections, getRowMatrix, getColumnMatrix | 6 | N67, split: N68 `Blocks` |
| W34 | `AbstractRealMatrix` on an `Array2DRowRealMatrix`: setRow, setColumn, setRowMatrix, setColumnMatrix | 4 | N69, split: N70 `Writes` |
| W60 | `FastMath`: exp, expm1, log, log1p, log10, log in a base, pow on two doubles, on a double and an int, on a double and a long | 9 | N71, split: N72 `ExpLog` |
| W35 | `AbstractRealMatrix` on an `Array2DRowRealMatrix`: power | 1 | N73, split: N74 `Squarings` |
| W36 | `AbstractRealMatrix` on an `Array2DRowRealMatrix`: add, subtract, multiply, preMultiply by a RealMatrix, equals, hashCode, setRowVector, setColumnVector | 8 | N75, split: N76 `Pairwise` |
| W90 | `UniformRealDistribution` (density, cdf, inverse cdf, mean, variance, support flags) and `UniformIntegerDistribution` (probability, cdf, mean, variance, isSupportConnected) | 13 | N77, split: N78 `Uniforms` |
| W91 | Mean, variance, support bounds and support flags of `NormalDistribution`, `ExponentialDistribution`, `LaplaceDistribution`, `LogisticDistribution`, `GumbelDistribution`, `CauchyDistribution`, `LevyDistribution` | 49 | N79, split: N80 `LawMoments` |
| W120 | `PolynomialFunction`: value, the static evaluate and differentiate, add, subtract, negate, multiply, derivatives, degree, equals, hashCode, toString; `PolynomialFunction.Parametric` value and gradient | 15 | N81, split: N82 `Polys` |
| W121 | `PolynomialFunctionNewtonForm`: the static evaluate and verifyInputArray, value, degree, getNewtonCoefficients, getCenters, getCoefficients | 7 | N83, split: N84 `NewtonPolys` |
| W122 | `UnivariateSolverUtils`: midpoint, isSequence, verifyInterval, verifySequence, isBracketing, verifyBracketing | 6 | N85, split: N86 `Brackets` |
| W61 | `Gamma`: logGamma, logGamma1p, invGamma1pm1, regularizedGammaP and Q (two and four arguments), digamma, trigamma, lanczos; `Erf`: erf, erfc, erf of two values, erfInv, erfcInv | 15 | N87, split: N88 `Specials` |
| W62 | `Beta`: logBeta (two and four arguments), regularizedBeta (three, four with epsilon or iterations, five arguments) | 6 | N89, split: N90 `Betas` |
| W63 | `FastMath`: sin, cos, tan, atan, atan2, asin, acos | 7 | N91, split: N92 `Trigs` |

The first slice is the `Fraction` class of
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
architect approves `roots.lock` itself right after the harvest (the automatic policy).

## Wave W1 (`waves/W1/`, split `scripted/N2-propose/`)

`ArithmeticUtils` re-implements overflow detection by hand in each checked operation (a
binary gcd with special cases for `MIN_VALUE` in two widths, a sign case analysis for long
multiplication, ...). R11–R15 state each operation as exact or `MathArithmeticException`
(Javadoc, E101–E110). The split of N2 rewrites the ten methods onto the JDK's exact
operations and one child, N3 `Exact` (`toInt`, `gcd`), which holds the overflow policy.

## Wave W2 (`waves/W2/`, split `scripted/N4-propose/`)

R16–R21 (Javadoc, E111–E116) pin each count as exact or `MathArithmeticException`, the
exact argument exceptions (`NotPositiveException`, `NumberIsTooLargeException`,
`MathIllegalArgumentException`), primality, the next prime and the factorization (a
`List`, compared by its elements). Two things the original does are left open on purpose:
`stirlingS2` for n ≥ 26 may throw although S(n, k) fits (its alternating sum overflows in
intermediate terms; the Javadoc allows it), and `stirlingS2(n, 2)` for n ≥ 65 returns a
wrapped value (S(65, 2) gives 0), which the Javadoc does not describe.

The split of N4 keeps the argument checks in the glue and moves the arithmetic into two
children with no shared state: N5 `Counting` computes binomial coefficients, factorials and
Stirling numbers exactly on long, with one overflow policy (it replaces three binomial
regimes, a factorial table, a lazily filled shared cache and the alternating sum; Stirling
numbers run along the diagonals with saturating arithmetic, so they are exact wherever they
fit, and fast), and N6 `IntPrimes` decides primes of int by Miller-Rabin with the bases 2,
7 and 61 (exact for every int) and factors by trial division. Where the roots leave
`stirlingS2` open, the refactored code is now exact: no spurious overflow, no wraparound.
One change reaches outside the boundary on purpose: `binomialCoefficient(n, k)` with
k < 0 ≤ n now throws `NotPositiveException` (the Javadoc's precondition is 0 ≤ k ≤ n; the
original returned 1), which the old `binomialCoefficientDouble` and `binomialCoefficientLog`
see for n < 67. The roots leave that region open.

## Wave W3 (`waves/W3/`, split `scripted/N7-propose/`)

R22–R30 (Javadoc, E200–E220) state `BigFraction` as exact rational arithmetic, read
through `getNumerator()` and `getDenominator()` (now boundary observers): every result in
lowest terms with the sign on the numerator, `NullArgumentException` for a null operand,
`MathArithmeticException` for division by zero, `ZeroException` for the reciprocal of zero.
Left open: `getReducedFraction` with a zero denominator (the Javadoc says it throws
`ArithmeticException`; the code throws `ZeroException`, which is not one, or returns 0 for 0/0),
`compareTo(null)`, a zero base with a negative exponent, and exponents beyond 1000.

The original writes each of its sixteen arithmetic operations case by case, with
shortcuts for zero operands, equal denominators and zero results, and two different power
routines. The split of N7 computes every result in the glue as one unreduced pair of
BigIntegers (the textbook formula, no shortcuts), and one child, N8 `BigRationals.of`,
makes the normal form: the single place for reduction, sign and the zero-denominator
policy. N8 still builds its result with the public `BigFraction(BigInteger, BigInteger)`
constructor, which is not in this boundary and reduces again (a no-op on a reduced pair);
that duplication goes when a later wave takes the constructors.

## Wave W4 (`waves/W4/`, split `scripted/N9-propose/`)

R31–R38 (Javadoc, E301–E316) state the arithmetic of `Complex` on doubles, read through
`getReal()` and `getImaginary()` and compared bit for bit: the Javadoc's special-value rules
(a NaN part makes the result NaN, an infinite divisor gives zero, a zero divisor gives NaN,
`abs` of an infinite value is infinity, `equals` treats every NaN alike), and on finite
values the prescaled formulas the class uses (Smith's division, the scaled reciprocal and
modulus). Nothing is left open: on doubles the exact bits are the contract.

The original mixes three things in each operation: that special-value policy, the scaled
numerical kernels that avoid overflow and underflow (Smith's division written out once for
`divide` and again for `reciprocal`, and the scaled modulus), and argument checks through
the library's `MathUtils`. The split of N9 keeps the policy in the glue, one visible rule
per Javadoc sentence, uses the JDK's own null check and `Double` comparison in place of
`MathUtils`, and moves the three kernels into one child, N10 `Scaled`: the modulus and the
reciprocal on finite doubles, and the quotient on any operands that are not NaN (an
infinite receiver still goes through Smith's formula, as in the original). Results are the same bit for bit (4538 cases compared with the original, no
difference).

## Wave W5 (`waves/W5/`, split `scripted/N11-propose/`)

R39–R49 (Javadoc, E401–E424) state the descriptive statistics of `StatUtils` bit for bit:
the argument checks in the order of `MathArrays.verifyValues` (null array, negative begin or
length, a range past the end, each with its exact exception), NaN for an empty range (mean, variance, max, min) and 0
for a single variance value, as the Javadoc says, and the folds the Javadoc points to: left to
right sums and products, `Mean`'s two-pass mean, `Variance`'s corrected two-pass variance,
`Min` and `Max` skipping NaN. Every argument array must be left as it was, and `normalize`
must return a fresh array. Left open: `sum`, `sumSq` and `product` of an empty range
(the Javadoc says NaN, the code returns 0.0 and 1.0), a range whose end overflows int (the original's check
wraps around and computes over nothing), `variance(null, mean)` and
`populationVariance(null, mean)` (the Javadoc says `MathIllegalArgumentException`, the code
throws a `NullPointerException`), and null arrays for the paired differences and
`normalize`, which the Javadoc does not cover. `sumLog` and `geometricMean` use `FastMath`
and come with it; `percentile` and `mode` come with `Percentile` and `Frequency`.

The original is a facade over ten statistic objects in static fields, each checking its
arguments again through `AbstractUnivariateStatistic`, plus a new `Variance` for every
population variance and a whole `DescriptiveStatistics` (a resizable array, and reflection
to find its percentile implementation) for every `normalize`. The split of N11 keeps the
argument policy in the glue, in one place (`Slice`), and moves the arithmetic into one child
with no objects and no state, N12 `Moments`: plain loops with the same arithmetic. Results
are the same bit for bit (6534 cases compared with the original, no difference). Where the
roots leave the outcome open, the refactored code follows the Javadoc for the arguments (the
overflowing range throws `NumberIsTooLargeException`, the null arrays throw
`NullArgumentException`) and keeps the old empty sums (0.0, and 1.0 for the product), which
callers are likelier to rely on than the Javadoc's NaN.

## Wave W6 (`waves/W6/`, split `scripted/N13-propose/`)

R50–R59 (Javadoc of `RealVector`, E501–E522) state the arithmetic of `ArrayRealVector` bit
for bit, against an operand that is another `ArrayRealVector` or any other `RealVector`
(the cases use `OpenMapRealVector` for that path): `DimensionMismatchException` before
anything is computed, element-wise results in a fresh vector, left-to-right sums, norms and
distances with `FastMath.abs` and `FastMath.max`, the `*ToSelf` entries returning the
receiver itself updated, `equals` as the Javadoc describes it (NaN vectors equal one
another, `0.0` equal to `-0.0`), and `OutOfRangeException` from `getEntry`. Operands are left
as they were. Left open: a null operand (the Javadoc does not cover it), and every exception
message (the refactored `getEntry` words its `OutOfRangeException` differently).

The original writes every binary operation twice, one loop for an `ArrayRealVector` operand
and another through `getEntry` or an iterator for any other `RealVector`, each with its own
dimension check. The split of N13 keeps one operand rule in the glue (`Operand`: read any
vector as its elements after one dimension check) and moves the loops into one child with
no objects, N14 `DenseOps`, which works on plain arrays and also reads the elements of a
non-array vector (`elements`, through its `toArray()`), only after the dimension check, so a
huge mismatched operand is rejected without being read. A known limit: the roots read an
operand through `getEntry`, the original's `add` and `subtract` through its iterator and the
child through `toArray()`; they agree for the library's vectors, not for a client subclass
that makes them disagree. `FastMath.abs` and `FastMath.max` are
written out in the child (sign bit cleared, NaN for a NaN argument, `+0.0` above `-0.0`), so
the vector code no longer reaches `FastMath`. Results are the same bit for bit (8084 cases
compared with the original, no difference).

## Wave W7 (`waves/W7/`, split `scripted/N15-propose/`)

R60–R65 (Javadoc of `Array2DRowRealMatrix`, `RealMatrix` and `AnyMatrix`, E601–E613) state
the dense matrix bit for bit, read through its dimensions and `getEntry`:
`MatrixDimensionMismatchException` for `add` and `subtract` of another shape,
`DimensionMismatchException` for `multiply`, `operate` and `preMultiply`, `OutOfRangeException`
for a row or column outside the matrix, element-wise sums, products as
left-to-right sums from 0, and fresh results that share no row with an argument (`getData`
none with the matrix). The entry writers change exactly one entry. Left open: a null
operand, any operation on a matrix built with no data, and the exception messages.

The original checks shapes and indices through `MatrixUtils`, which reads the dimensions
again through the `AnyMatrix` interface. The split of N15 keeps every shape and index rule in
the glue, in the method it guards (one index rule, `Cell`, for the four entry methods), and
moves the loops into one child with no objects, N16 `DenseMatrix`, which takes the shape
explicitly. Results are the same bit for bit (9004 cases compared with the original, no
difference): a product entry is the same left-to-right sum whichever order the entries are
visited in, so the original's column copy is not needed.

## Wave W8 (`waves/W8/`, split `scripted/N17-propose/`)

R66–R76 (Javadoc of `MathArrays` and `Precision`, E701–E725) state the static array helpers
bit for bit: `DimensionMismatchException` for arrays of different lengths, element-wise
results and left-to-right sums from 0, distances with FastMath's `abs` and `max`, equality
within one ulp on the bit patterns (both null counts as equal), copies padded with zeros,
`natural` and `sequence`, the convolution sum with `NullArgumentException` and
`NoDataException`, `concatenate` and `unique` with the `NullPointerException` their Javadoc
names, distinct values in descending `Double.compare` order, and `normalizeArray`'s target,
NaN and zero-sum rules. Every returned array is fresh and no argument changes, except the
one `scaleInPlace` scales. Left open: a null array the Javadoc does not cover, int
distances where a step overflows, `copyOf` with a negative length and `copyOfRange` outside
the source, `natural` and `sequence` with a negative size, start or stride or an entry
outside int, `unique` of data holding both 0.0 and -0.0, and in `normalizeArray` an
infinite entry (the Javadoc names `MathArithmeticException`, the code throws
`MathIllegalArgumentException`) or a zero sum with an infinite or NaN target (two
exceptions, no order).

The original mixes each helper's argument rules with its loop, compares entries through
`Precision`, collects distinct values in a `TreeSet` of boxed doubles, and builds every
message from `LocalizedFormats`. The split of N17 keeps every argument rule in the glue, in
the entry it guards (equal lengths in one place, `ArgPolicy`, which also supplies a plain
message pattern, and throws for null arrays and negative lengths before calling the child),
and moves the loops into one child with no objects and no state, N18 `ArrayKernels`, whose
int kernels are stated in Java's 32-bit arithmetic: the one-ulp comparison written out on the bit patterns, copies with explicit
zero padding, the convolution sum, and the distinct values by sorting a copy. Results are
the same bit for bit (10491 cases compared with the original, no difference).

## Wave W9 (`waves/W9/`, split `scripted/N19-propose/`)

R77–R83 (Javadoc of `Precision` and `MathUtils`, E801–E816) state the comparisons of doubles
bit for bit: within maxUlps when at most maxUlps - 1 doubles lie strictly between (adjacent
doubles and the two zeros count as neighbours; NaN is never equal, except in the
IncludingNaN variants where two NaN are), within an absolute tolerance |y - x| <= eps or a
relative one |(x - y) / max(|x|, |y|)| <= eps, `compareTo` by the sign of its result, and
the formulas of `representableDelta` and `reduce`; `MathUtils.equals` is `Double.equals`,
`copySign` throws `MathArithmeticException` for the minimum value with a non-negative sign,
and `checkFinite` throws `NotFiniteNumberException` for an infinite or NaN value. Left open:
maxUlps = 0 with the same double or the two zeros (the Javadoc counts -1 doubles between,
so false; the code says true) and `checkFinite` of a null array.

The original builds each comparison on another, with the ulp distance computed on raw bits
against private constants, and mixes `MathUtils`' argument rules with its arithmetic. The
split of N19 keeps the rules in the glue, in each entry (the NaN rules of the IncludingNaN
variants, the sign of `compareTo`, the `copySign` overflow, the `checkFinite` throws), and
moves the arithmetic into one child with no state, N20 `Closeness`: the distance in ulps
written out once (for every maxUlps, without overflowing a long), the tolerances,
`representableDelta`, `reduce` and the sign copy. The exception messages keep the
original's wording. Results are the same bit for bit (11661
cases compared with the original, no difference).

## Wave W10 (`waves/W10/`, split `scripted/N21-propose/`)

R84–R87 (Javadoc of `ArithmeticUtils`, E901–E908) state the integer powers exactly:
`NotPositiveException` for a negative exponent, otherwise k^e (0^0 is 1); the checked int
and long versions throw `MathArithmeticException` when k^e does not fit, the BigInteger
versions always return k^e, and `isPowerOfTwo(n)` is true for the positive powers of two.
Left open: the deprecated `pow(int, long)` and `pow(long, long)` when k^e does not fit (they
document no check; the code wraps around) and a null BigInteger base.

The original writes square and multiply out seven times, finds overflow by catching the
exception of `mulAndCheck` inside the loop and decorating it. The split of N21 keeps the
rules in the glue, in each entry (the negative exponent first, the overflow of the checked
versions, the null base, for which the long and BigInteger exponent versions return 1 at
exponent 0 as the original does), and moves the arithmetic into one child with no state,
N22 `Exponentiation`: whether k^e fits in an int or a long (decided exactly, without
exceptions), k^e wrapped to 32 or 64 bits, and k^e in BigInteger. A checked power is now
"fits, then wrapped". `ArithmeticUtils` was rewritten by N2 in wave W1 already; the glue
gate compares N21's rewrite with the class as N2 left it, so N21 answers only for the
methods it changed. Results are the same bit for bit (12238 cases compared with the
original, no difference).

## Wave W11 (`waves/W11/`, split `scripted/N23-propose/`)

R88–R94 (Javadoc of `Frequency`, E1001–E1012) state the frequency table: keys in the order of
its comparator (natural or reversed) with a long count each, an Integer, int or long key
being the Long of its value and a char the Character. Adding a key that does not compare
with the table throws `MathIllegalArgumentException` and changes nothing; otherwise its count
rises (the key is inserted in order). `getCount` is the key's count (0 when absent or not
comparable), `getPct` and `getCumPct` are quotients of doubles (NaN on an empty table),
`getCumFreq` sums the counts of the keys at or before the key, `getMode` lists the keys of
the largest count in order, and `merge` adds another table's entries in its order
(`NullArgumentException` for null). Left open: a null key, counts past the long range, the
queries other than `getCount` and `getUniqueCount` on a table holding a zero or negative
count (`incrementValue` accepts any increment; the Javadoc speaks of frequencies), and the
receiver after a merge that throws.

The original repeats its table logic in each query: the Integer-to-Long rule, a lookup
whose `ClassCastException` means "not comparable", a walk with its own comparator and three
early exits for the cumulative count. The split of N23 keeps every rule in the glue, in the
entry it belongs to, and moves the table arithmetic into one child with no state, N24
`Tally`, over the class's own sorted map: add (or report that the key does not compare),
count, total, the counts up to a key (its own count plus those of the head map), and the
keys of the largest count. Results are the same bit for bit (13872 cases compared with the
original, no difference). A null key now throws `NullPointerException` everywhere; the
original returned 0 for `getCount(null)` on an empty reverse-order table (null keys are
open).

## Wave W12 (`waves/W12/`, split `scripted/N25-propose/`)

R95–R98 (Javadoc of `Mean`, `Variance` and `UnivariateStatistic`, E1101–E1112) state the
evaluate methods bit for bit, reusing W5's formulas and range checks (Stats.lean): the
two-pass mean, the corrected two-pass variance around the range's mean or a given one
(divisor n - 1 or n by `isBiasCorrected`), NaN for an empty range and 0 for one value; and
the weighted forms (Mom.lean), checked in the original's order: a null array, arrays of two
lengths, then a NaN, infinite or negative weight or no positive one. An empty weighted range
throws `MathIllegalArgumentException`, as the code does (the Javadoc says NaN). Left open: a
weighted call on an invalid range (the original reads the weights first and may throw
`ArrayIndexOutOfBoundsException`), a null values array in the whole-array forms that
dereference it, a range end past Integer.MAX_VALUE, and the receiver's state after the call
(the Javadoc says it is unchanged; the original's Variance clears it).

The original checks its arguments through the inherited `test(...)` and
`MathArrays.verifyValues`, builds a `Sum` and a `Mean` inside each call and repeats the
two-pass formulas in every overload. The split of N25 writes the argument rules once in a
glue class, `MomentArgs`, called from each entry, keeps each entry's cases (empty range, one
value, the receiver's divisor) in the entry, and moves the formulas into one child with no
state, N26 `Spread`. Results are the same bit for bit on every pinned case (15319 cases
compared with the original, no difference). Where the roots leave the outcome open, the split
follows the Javadoc: a weighted call checks the range before the weights, Variance no longer
clears the statistic's running state, and a range end past Integer.MAX_VALUE throws
`NumberIsTooLargeException`.

## Wave W13 (`waves/W13/`, split `scripted/N27-propose/`)

R99–R102 (Javadoc of `Sum`, `SumOfSquares`, `Product` and `UnivariateStatistic`,
E1201–E1206) state the evaluate methods bit for bit with W5's folds and range checks
(Stats.lean): the sum and the sum of squares from 0 and the product from 1, left to right;
the sum of an empty range is 0, and the sum of squares and the product of an empty whole
array 0 and 1, as the class Javadoc says. Sum's weighted forms (Sums.lean) are checked in the
original's order: a null array, arrays of two lengths, then on a nonempty range a NaN,
infinite or negative weight or no positive one; an invalid range throws a
`MathIllegalArgumentException` (the class or the range's subclasses of it) wherever the
original's scan of the weights stays inside the array. Left open: the empty-range results of
SumOfSquares and Product in the range form (its Javadoc says both NaN and 0 or 1), a
weighted call on an empty range (the Javadoc says 0 or NaN; the original throws) or on an
invalid range whose scan reads past the array (`ArrayIndexOutOfBoundsException` in the
original), a null values array in the weighted whole-array form (a `NullPointerException` in
the original), an unweighted range end past Integer.MAX_VALUE, and the receiver's state after
the call.

The split of N27 writes the argument rules once in a glue class, `SumArgs`, called from each
entry, and moves the folds into one child with no state, N28 `Totals`. Results are the same
bit for bit on every pinned case (16532 cases compared with the original, no difference).
Where the roots leave the outcome open, the split follows the Javadoc: a weighted call
checks the range before the weights, the weighted sum of an empty range is 0, a null values
array in the weighted whole-array form throws `NullArgumentException`, and an unweighted
range end past Integer.MAX_VALUE throws `NumberIsTooLargeException`.

## Wave W14 (`waves/W14/`, split `scripted/N29-propose/`)

R103–R104 (Javadoc of `Max`, `Min` and `AbstractStorelessUnivariateStatistic`,
E1301–E1303) state the evaluate methods bit for bit with W5's fold (Stats.lean,
`extremeL`): from the first element of the range, skipping NaN (so NaN only when every value
is NaN), the running value replaced by each later value it does not strictly exceed (Max) or
is not strictly below (Min), so a tie between 0.0 and -0.0 goes to the later one; NaN for an
empty range; W5's range checks. Left open: in `evaluate(values)`, that tie (its inherited
Javadoc describes clear, increment and getResult, and increment keeps the earlier zero), a
range end past Integer.MAX_VALUE, and the receiver's state after the call.

The split of N29 writes the argument rules once in a glue class, `RankArgs`, and moves the
fold into one child with no state, N30 `Extremes`. Results are the same bit for bit on every
pinned case (17145 cases compared with the original, no difference). A range end past
Integer.MAX_VALUE now throws `NumberIsTooLargeException`.

## Wave W15 (`waves/W15/`, split `scripted/N31-propose/`)

`SemiVariance` disagrees with its own Javadoc (E1401–E1407): on a range the six-argument
evaluate reads the elements start .. length - 1 and divides by length,
`evaluate(values, start, length)` takes the mean of the range and then the semivariance of
the whole array, the NaN and 0 cases look at the array's length rather than the range's, and
the downside sum also takes values equal to the cutoff (an infinite value against an equal
cutoff gives NaN) and NaN values. R105–R107 (SemiV.lean) state both values, the Javadoc's
(reading its "if the array is empty" and "length 1" cases as the designated range's) and the
original's: where they are the same double the result is pinned (as `Double.equals`, so a
NaN's bits are open), and where they differ either is allowed. The range checks are pinned as
in W5. Left open: a null array in the forms with a cutoff and no range (the Javadoc says
`MathIllegalArgumentException`, the original throws `NullPointerException`), a null
direction once the array and the range have passed their checks, a range end past
Integer.MAX_VALUE, and the receiver's state.

The split of N31 follows the Javadoc everywhere: the glue keeps the argument rules
(`SemiArgs`) and each entry's defaults (the receiver's direction and correction, the range's
mean as the cutoff), and one child with no state, N32 `Semis`, computes the mean of a range
and the semivariance of a range as the Javadoc defines it. Results are the same wherever the
roots pin them (18056 cases compared with the original, no difference); inner ranges now use
their own elements, values equal to the cutoff and NaN no longer enter the downside sum, and a
null array or direction throws `NullArgumentException`.

## Wave W16 (`waves/W16/`, split `scripted/N33-propose/`)

R108 (Javadoc of `Covariance`, E1501–E1503) states `covariance(x, y[, biasCorrected])` bit
for bit as the original computes it (Cov.lean): `MathIllegalArgumentException` for arrays of
two lengths, then for fewer than two values; otherwise the two-pass means, the running mean
of the products of the deviations, and for the bias-corrected form that times n / (n - 1).
Where the running mean overflows although every product of deviations is finite, the class
Javadoc's formula (the sum of the products over n - 1 or n) is allowed too. Left open: a null
array (the Javadoc does not say) and the receiver's state. The split of
N33 keeps the checks in a glue class, `CovArgs`, and moves the arithmetic into one child with
no state, N34 `CoMoments`; nothing changes, and the per-call `Mean` object is gone (18564
cases compared with the original, no difference).

## Wave W17 (`waves/W17/`, split `scripted/N35-propose/`)

R109 (Javadoc of `Skewness` and of the inherited `evaluate(values)`, E1601–E1603) states
`evaluate(values)` and `evaluate(values, begin, length)` bit for bit as the original computes
them (Skew.lean): the range checks of W5 (`NullArgumentException`, `NotPositiveException`,
`NumberIsTooLargeException`), NaN for fewer than three values, otherwise n / ((n - 1)(n - 2))
times the sum of the cubed deviations from the two-pass mean over v·sqrt(v), v the corrected
two-pass variance. The inherited Javadoc of `evaluate(values)` describes another path (clear,
`increment` on each value, `getResult`: ThirdMoment's one-pass moments, 0 below a variance of
10E-20), which differs from the range form in the last bits and on equal values (NaN against
0); there either value is allowed, and pinned where the two agree. Left open besides: a range
end past `Integer.MAX_VALUE`, the bits of a NaN result, the receiver's state. The split of N35 keeps the checks in a glue class, `SkewArgs`, and moves
the arithmetic into one child with no state, N36 `Skews`; nothing changes where R109 pins the
outcome, and the per-call `Mean` object is gone (19074 cases compared with the original, no
difference).

## Wave W18 (`waves/W18/`, split `scripted/N37-propose/`)

R110–R113 (Javadoc of `MathArrays`, E1701–E1712) state its argument checks (Mono.lean):
`checkOrder` and `isMonotonic` give `NonMonotonicSequenceException` when the check aborts
and false when not where two adjacent entries before the first NaN break the order asked,
and on an array without NaN that nothing breaks, true (or nothing); `checkPositive` throws
`NotStrictlyPositiveException` for an entry at or below 0 (on a NaN with none at or below 0,
which the Javadoc rejects and the original lets pass, either is allowed); `checkNotNaN`,
`checkNonNegative` on `long[]` and `long[][]`, `checkRectangular` (`NullArgumentException`
for null) and the `int[]` and void `double[]` forms of `checkEqualLength`. Left open: empty
or null arrays, breaks that involve or follow a NaN and null directions in the order checks,
other null arrays, null rows. The split of N37 keeps every throw in the rewritten methods of
`MathArrays` and moves the scans into one child with no state, N38 `Scans` (first entry out
of order, at or below 0, NaN, or negative); outcomes are the same wherever the roots pin
them (20525 cases compared with the original, no difference).

## Wave W19 (`waves/W19/`, split `scripted/N39-propose/`)

R114 (Javadoc of `MathArrays.linearCombination`, E1801–E1804) states the four forms bit for
bit as the original computes them (Lin.lean): each factor split into its high 26 bits and
the rest, each product kept with its rounding error, the rounded products summed left to
right keeping each addition's error, and the result the rounded sum plus all errors (in each
form's own order); where that is NaN, the plain sum of the products. Arrays of two lengths
throw `DimensionMismatchException`; two empty arrays give 0 (the Javadoc's empty sum) or the
original's `ArrayIndexOutOfBoundsException`. Where every factor is finite but that result is
not (a product or a partial sum overflowed; e.g. 1e300·1e10 − 1e300·1e10 + 1·1 gives NaN),
the Javadoc's value, the exact sum rounded to a double, is allowed too. Left open: a null
array, the bits of a NaN result. Elsewhere the Javadoc promises only high accuracy, so
pinning the bits keeps every caller's results exactly as they were. The split of N39 keeps
the length check in the rewritten methods and moves the algorithm, written out four times in
the original, into one child with no state, N40 `Accurate` (`dot` for the array form,
`terms` for the pairs); two empty arrays now give 0 (22135 cases compared with the original,
no difference).

## Wave W20 (`waves/W20/`, split `scripted/N41-propose/`)

R115–R119 (Javadoc of `Vector3D` and of the `Vector` and `Point` interfaces, E1901–E1924)
state `Vector3D` read through `getX`, `getY` and `getZ` (V3.lean): the three norms and the
distances as the original's formulas (`FastMath.max` semantics for the L∞ forms), add,
subtract, negate and scalarMultiply component by component, and dotProduct, crossProduct and
the scaled add and subtract as W19's accurate linear combination (Lin.lean), with the exact
value rounded allowed too where every factor is finite but the combination is not;
normalize gives (1/s)·v or `MathArithmeticException` (exactly) for a zero norm; equals
compares components with `==` under the NaN rule; hashCode is the original's. Two places
where the Javadoc and the code part ways are written as such. Where the sum of squares
overflows or falls below the smallest normal double although the components are finite and
not all zero, the original loses the norm: getNorm and distance then only promise a double
that is not NaN and not below 0, normalize a vector or `MathArithmeticException`, and the
squared forms may also give the exact sum. And since equals holds between (0, 0, 0) and
(−0, 0, 0) while the original hashes them differently (against `Object.hashCode`'s
contract), hashCode may read −0.0 as +0.0. Left open: null vectors, a `Vector` that is not a
`Vector3D`, the bits of NaN components. The split of N41 keeps the casts, the vector shape
and the throw in the rewritten methods of `Vector3D` (with `VecWording` for the original's
message, now in English only) and moves the arithmetic on three components into one child
with no state, N42 `Triples` (norms, the accurate combination of two and three products, the
hash). The combination is carried here, a copy of W19's `Accurate`, because that one lives in
another package and another node. One change, where the root allows it: equal vectors now
share a hash ((0, 0, 0) and (−0, 0, 0)) (29173 cases compared with the original, no
difference).

## Wave W21 (`waves/W21/`, split `scripted/N43-propose/`)

R120–R124 (Javadoc of `Vector2D`, `Vector` and `Point`, E2001–E2025) state `Vector2D` read
through `getX` and `getY` (V2.lean) on W20's pattern: norms and distances as the original's
formulas, dotProduct and the cross product of three points ((p2 − p1) × (this − p1), each
difference rounded first) as W19's accurate linear combination (for finite points the
Javadoc's formula computed exactly is allowed too: where a difference overflows, the
original gives NaN for (MAX, 1), (−MAX, 1), (0, 1) and the formula 0), normalize, equals with the
NaN rule, and the same two places where the Javadoc and the code part ways (the lost norm of
huge or tiny vectors, and the hash of −0.0). Unlike `Vector3D`, the scaled add and subtract
are the plain x ± factor·v.x, so the roots pin that. The split of N43 keeps the vector shape,
the casts and the throw in the rewritten methods of `Vector2D` (with `PlaneWording`) and
moves the arithmetic on two components into one child with no state, N44 `Planar` (norms,
the accurate combination of two products written out for two terms, the hash). Equal
vectors now share a hash ((0, 0) and (−0, 0)) (35464 cases compared with the original, no
difference).

## Wave W22 (`waves/W22/`, split `scripted/N45-propose/`)

R125 (Javadoc of `Precision.round`, E2101–E2102) states decimal rounding with
`BigDecimal`'s eight modes (Dec.lean): NaN for NaN, x for an infinite x,
`IllegalArgumentException` for an invalid mode on a finite x, `ArithmeticException` for
`ROUND_UNNECESSARY` when rounding is needed, and a zero carrying the sign of x (MATH-1089).
The Javadoc rounds "the given value"; the original rounds the decimal `Double.toString`
prints for it. They part ways where x is a decimal tie in print but not in binary (2.675 is
2.67499999999999982236431605997495353221893310546875, so 2 places give 2.68 or 2.67), and
the roots allow both readings, pinning the result wherever they agree. R126 pins
`MathUtils.normalizeAngle` as the original's formula, a − 2π·floor((a + π − center)/2π)
(E2103; the Javadoc names no other algorithm, and its interval does not hold for huge
angles). Left open: |scale| > 400, NaN bits. The split of N45 checks the special cases up
front in the rewritten `Precision.round` (NaN, infinity, the mode range, the sign of a zero)
instead of catching the `NumberFormatException` that `BigDecimal` throws for NaN, and moves
the rounding of a finite value into one child with no state, N46 `Decimals`;
`normalizeAngle` uses `Math.floor` and `Math.PI`, the same doubles. One change, where the
roots leave it open: beyond 400 places either way the glue rounds at 400, which gives the
same result (a double's decimal has at most 341 places, and every double is below 10^309),
where the original could run out of memory or overflow `BigDecimal`'s scale (37304 cases
compared with the original, no difference).

## Wave W23 (`waves/W23/`, split `scripted/N47-propose/`)

R127 (Javadoc of `Percentile`, E2201–E2204) states `evaluate` on a slice for a `Percentile`
or `Median` with the defaults the boundary's constructors give (LEGACY estimation, NaNs
removed, the default `KthSelector`; Quant.lean): some `MathIllegalArgumentException` for a
null array, a bad slice or p outside (0, 100]; NaN for an empty slice; the element itself
for a slice of one; otherwise the class Javadoc's estimate (pos = p(n + 1)/100, then
lower + d·(upper − lower), in the original's IEEE order). The Javadoc's own example keeps
NaN, sorted above +∞ (the median of {0, 1, 2, 3, 4, NaN} is 2.5), while the original's
default drops NaNs first (giving 2); the roots allow both readings and pin the result
wherever they agree, that is on every slice without NaN, up to the sign of a zero (the
original's quickselect may pick either). R128 pins `setQuantile` (E2205). Left open: a slice
end beyond the int range, p NaN, NaN bits. The split of N47 writes the argument checks out
in the rewritten `evaluate`, in the original's order and with its exception types, and moves
the estimate into one child, N48 `Quantiles`, a direct leaf with one straight path for every
configuration: the work array the NaN strategy gives (a plain loop where the original used a
`BitSet`; stored data as it is), the index and interpolation of all ten estimation types
written out in one place instead of ten enum constant bodies, in the original's IEEE
operations, and the order statistics picked by the `KthSelector` it is handed, with the
pivot cache it is handed. The review found that a first version, which sorted with
`Arrays.sort` for the defaults and handed everything else to the old code, changed two
things outside the roots: stored data had its NaNs removed, and the FIXED strategy lost its
pivot cache, which changes what quickselect picks among NaNs. The version here matches the
original on 300,000 random default calls, 3,000 for each of the 50 configurations, and on
stored data. One
change, where the roots leave it open: a slice end beyond the int range now gives
`NumberIsTooLargeException` at once, where the original ran out of memory (40408 cases
compared with the original, no difference).

## Wave W24 (`waves/W24/`, split `scripted/N49-propose/`)

R129 (Javadoc of `Kurtosis`, E2301–E2303) follows W17's Skewness: the range checks, NaN for
fewer than four values, and otherwise the class Javadoc's formula as the original computes
it (Kurt.lean), bit for bit: the mean and corrected variance from `Variance`'s one-pass
updates, std = sqrt(v), and every fourth power through `FastMath.pow(x, 4.0)`, which for an
integral exponent is a double-double square and multiply on Veltkamp splits (neither
x·x·x·x nor the correctly rounded power). The whole-array form may instead give the value of
the increment path its inherited Javadoc describes (`FourthMoment`, then `getResult`).
Left open: a range end past `Integer.MAX_VALUE`, NaN bits. The split of N49 writes the range
checks out in the rewritten `evaluate` and moves the arithmetic into one child with no
state, N50 `Kurts`, which carries its own copy of the double-double power (a leaf may not call
`FastMath`). The review found that the first cases could not tell that power from
`Math.pow`'s correctly rounded one, so arrays where the two differ ({6.13, 13.07, −10.14,
5.78}, {−14.6, −19.7, −12.67, 13.62}) were added to both case files. One change, where the roots leave it open: a range end beyond the int range now
gives `NumberIsTooLargeException` instead of NaN (41021 cases compared with the original, no
difference; 1.5 million random ranges, extreme magnitudes included, give the same doubles).

## Wave W25 (`waves/W25/`, split `scripted/N51-propose/`)

R130 (Javadoc of `StandardDeviation`, E2401–E2405) pins the four `evaluate` forms as the
square root of what `Variance` gives on the same arguments (W12's R97): the range checks,
NaN for an empty range, 0 for one value, otherwise `Math.sqrt` of the corrected two-pass
variance around the two-pass mean or the given mean, divisor n − 1 or n by the receiver's
`isBiasCorrected()` (Sd.lean). Left open, as for `Variance`: a null array with a given mean,
a range end past `Integer.MAX_VALUE`, NaN bits. The original keeps a `Variance` object and
delegates every call to it; the split of N51 writes the range checks out in the glue
(`SdArgs`, worded by `SdWording`) and moves the arithmetic into one child with no state,
N52 `Deviations`. Three changes, where the roots leave them open: a null array with a given
mean now gives `NullArgumentException` instead of `NullPointerException`; a range end
beyond the int range gives `NumberIsTooLargeException`, where the original's end wrapped
negative and it returned 0; and `evaluate` no longer resets the receiver's own running
state, as its Javadoc says, where the original's `Variance` cleared it. The review also
showed that a subclass overriding `isBiasCorrected()` would get another answer, so R130
speaks of receivers of exactly this class, and the cases now build receivers with every
public constructor (42315 cases compared with the
original, no difference).

## Wave W26 (`waves/W26/`, split `scripted/N53-propose/`)

R131 (Javadoc of `StatUtils.percentile`, E2501–E2502, with `Percentile`'s class Javadoc
E2201) pins both forms as W23's estimate with the defaults (Quant.lean's `Eval`): the slice
checks and the range check on p, NaN for an empty slice, the element of a slice of one,
otherwise the LEGACY estimate. As in W23, NaNs in the data may be kept (the Javadoc's
example) or removed (the original); NaN bits, a NaN p and a slice end past the int range
are left open. The original hands every call to a shared static `Percentile`, with its
pivot cache and quickselect. The split of N53 writes the checks out in the rewritten
`percentile(values, begin, length, p)` in `Percentile`'s order and with its exception
types, and moves the estimate into one child with no state, N54 `Pcts`: the slice without
its NaNs, sorted, and the LEGACY formula in the original's IEEE operations. `StatUtils` no
longer touches the shared object. Two changes, where the roots leave them open: a slice end
beyond the int range now gives `NumberIsTooLargeException` at once, and a NaN p gives
`OutOfRangeException`, where the original returned NaN for an empty slice or one of only NaNs, the
element of a slice of one, and threw `ArrayIndexOutOfBoundsException` otherwise (43900 cases compared with the original, no
difference).

## Wave W27 (`waves/W27/`, split `scripted/N55-propose/`)

R132 (Javadoc of `StatUtils.mode`, E2601–E2602) pins both forms: `NullArgumentException`
for a null array, `NotPositiveException` for a negative begin, then a negative length, and
otherwise a new array of the values that occur most often in the slice, NaN ignored, in
increasing order. Values are told apart as the original's `Frequency` tells them apart
(`Double.compareTo`, so 0.0 and −0.0 are two values); since the Javadoc does not say,
where a slice holds zeros of both signs the zeros may also be counted as one value,
reported as 0.0 or as −0.0. A slice past the end may give a `MathIllegalArgumentException`
(the Javadoc) or what the original does (`ArrayIndexOutOfBoundsException`, or an empty
array for an empty slice); a slice end beyond the int range is left open. The original
builds a `Frequency` table of boxed `Double`s for every call. The split of N55 writes the
checks out in the glue and moves the count into one child with no state, N56 `Modes`: the
slice without its NaNs, sorted with `Arrays.sort` (the order and equality of the original's
`TreeMap`), and the longest runs of equal values, once each. `StatUtils` no longer uses
`Frequency`. Two changes, where the roots leave them open: a slice past the end, or with an
end beyond the int range, now gives `NumberIsTooLargeException`. The review found the first
rules too loose on slices with both zeros (any ascending array of the slice's values was
accepted) and a freshness check that never fired; both were tightened before the split.

## Wave W28 (`waves/W28/`, split `scripted/N57-propose/`)

R133 (Javadoc of `MathArrays.safeNorm` and `cosAngle`, E2701–E2702, with W19's E1801) pins
`safeNorm` as the Javadoc's reference, MINPACK's enorm, step for step as the original
translates it: magnitudes below rdwarf = 3.834e-20 or above rgiant / n (rgiant = 1.304e19)
summed scaled by their running maximum, the others plainly, combined with `Math.sqrt`; 0 for
an empty array. `cosAngle` is W19's accurate sum of products over the product of the two
norms, with `DimensionMismatchException` for two lengths; where every factor is finite but
the accurate sum overflows, W19's exact sum is allowed too. Left open: null arrays, two
empty arrays for `cosAngle` (the original throws `ArrayIndexOutOfBoundsException`), NaN bits.
The split of N57 moves the norm into one child with no state, N58 `Norms`, the same
algorithm (the absolute value clears the sign bit, as `FastMath.abs` does); the glue checks
for null, and `cosAngle` takes the sum of products from `MathArrays.linearCombination`
(W19's rewrite) and the norms from N58. Two changes, where the roots leave them open: a null
array gives `NullArgumentException` instead of `NullPointerException`, and two empty arrays
give NaN for `cosAngle` (W19's `linearCombination` now returns 0 for them) where the original
threw `ArrayIndexOutOfBoundsException` (47816 cases compared with the original, no difference).

## Wave W29 (`waves/W29/`, split `scripted/N59-propose/`)

R134 (Javadoc of the four `MathArrays.verifyValues`, E2801–E2804) pins, without weights,
`NullArgumentException`, `NotPositiveException` for a negative begin, then a negative
length, `NumberIsTooLargeException` for a slice past the end (each exactly), and otherwise
true, false for an empty slice unless allowEmpty. With weights: `NullArgumentException`
when either array is null, `DimensionMismatchException` for two lengths, and for a nonempty
slice inside the arrays `MathIllegalArgumentException` (exactly) when a weight is NaN,
infinite or negative or none is positive, true otherwise. Left open: a slice end beyond the
int range; with weights, a slice outside the arrays (the original scans the weights from
begin first) and an empty slice (the Javadoc says false or true; the original finds no
positive weight and throws). The split of N59 writes the slice checks out in the glue, in
the original's order, with its messages (`VerifyWording`) and the end in long arithmetic;
the weighted form refuses a slice outside the arrays through those checks and asks one
child with no state, N60 `Weights`, for the first problem with the weights of the slice
(the index of the first bad weight, or the slice end when none is positive), then throws
the original's exception and message for it. Two changes, where the roots leave them open:
a slice end beyond the int range gives `NumberIsTooLargeException`, and a weighted slice
outside the arrays gives `NotPositiveException` or `NumberIsTooLargeException` instead of
`ArrayIndexOutOfBoundsException` (50780 cases compared with the original, no difference).

## Wave W33 (`waves/W33/`, split `scripted/N67-propose/`)

The sub-matrix operations of `AbstractRealMatrix` on an `Array2DRowRealMatrix`. R143
(E3201–E3203) and R144 (E3204) pin getSubMatrix by ranges and by selections, getRowMatrix
and getColumnMatrix: the first failing index check in the original's order throws its
exception exactly (`OutOfRangeException`, `NumberIsTooSmallException`,
`NullArgumentException`, `NoDataException`), otherwise a fresh matrix holding the block.
R145 (E3205, E3206) pins copySubMatrix: the same checks, then
`MatrixDimensionMismatchException` for a destination with too few rows or a short row among
the first ones, otherwise the block written row by row into its upper-left part and nothing
else changed. Left open: a null or empty destination (the Javadoc's "too small"; the
original throws `ArrayIndexOutOfBoundsException`), a null row among its first rows, and with
selections what the destination holds after the exception (the original has written the rows
before the short one). R145 assumes no destination row is a row of the receiver itself (from
`getDataRef()`), where the original reads rows it has already overwritten. The split writes the index checks out in the glue (`SubWording`),
keeps the destination checks, reads only the rows it needs with `getRow` (getColumnMatrix
its column with `getColumn`), and asks one child with no state, N68 `Blocks`, for the block
(by ranges or selections), to copy it into the destination, and to fill the result matrix.
One change, where the roots leave it open: copySubMatrix by selection checks every
destination row before writing any, so a short or null row no longer leaves the rows before
it written. Under a non-English default locale, `getLocalizedMessage` now gives the English text.
No other change (67170 cases compared with the original, no difference).

## Wave W60 (`waves/W60/`, split `scripted/N71-propose/`)

The first wave of FastMath (area B of the parallel plan, which numbers its waves from W60).
R300 (E5001-E5003) pins `exp` and `expm1`, R301 (E5004-E5007) `log`, `log1p`, `log10` and
`log(base, x)`, R302 (E5008-E5010) the three `pow`s, all bit for bit as the original
computes them (Expo.lean, with the tables of ExpoTables.lean). FastMath's class Javadoc calls
its accuracy a rough observation, not a guarantee, so the doubles are pinned, also near −708
where `exp` misses its own "less than 1 ULP" by a few ulps. Two places where the original
contradicts its Javadoc are left open: `expm1` of an x in [709.7832, 710), where exp's table
product overflows and the original reads a high-precision part that exp never wrote, returns
−1.0 (the roots allow −1.0 or +∞); and `log(base, x)`'s zero rules (a positive base with x = 0
may give the Javadoc's −∞ or the original's +∞/NaN; base 0 with a positive x a zero of either
sign or the original's value). The split of N71 makes FastMath's public methods one-line
delegations to one stateless child, N72 `ExpLog`: the same algorithms operation for
operation, its tables kept as the raw bits of each double (Base64, decoded on first use)
instead of 6000 lines of literals, and the double-double steps through small helpers. It
returns +∞ for the lost `expm1` overflow, and the glue applies `log(base, x)`'s Javadoc rules.
The review compared the leaf with the original on about 47 million inputs: the only
differences are those two. 10114 root cases (79 538 compared with the original in all).
Downstream waves (special functions, distributions) can state their values with Expo.lean's
`expF`, `logF`, `powD`.

## Wave W34 (`waves/W34/`, split `scripted/N69-propose/`)

The setters of `AbstractRealMatrix` on an `Array2DRowRealMatrix`. R146 (E3303, E3304) pins
setRow and setColumn from a double[], R147 (E3301, E3302) setRowMatrix and setColumnMatrix
from a one-row or one-column matrix: `OutOfRangeException` for an index outside the
receiver, then `MatrixDimensionMismatchException` for an argument of the wrong shape (each
exactly, leaving the receiver as it was), otherwise that row or column holds the argument's
entries and no other array changes; the argument (of any class, read through its observers)
is always left as it was. Left open: a null argument once the index check passes (the
original throws `NullPointerException`), an argument sharing row arrays with the receiver,
and a receiver two of whose rows are the same array (there a write to one row shows in the
other, so no implementation could give the stated result). The split writes the index checks out in the glue (`PutWording`), keeps the
shape checks, and asks one child with no state, N70 `Writes`, to write a row or a column
through the matrix's `setEntry`. setRowMatrix and setColumnMatrix read their argument with
`getEntry` into a fresh array before writing. No change where the roots pin behaviour (69522 cases
compared with the original, no difference).

## Wave W35 (`waves/W35/`, split `scripted/N73-propose/`)

`power(p)` of `AbstractRealMatrix` on an `Array2DRowRealMatrix`. R148 (E3401) pins
`NotPositiveException` for p < 0, then `NonSquareMatrixException`, then a fresh matrix
holding the identity (p = 0), a copy (p = 1), or the products in the original's order: the
squares A^(2^i) up to the highest set bit of p - 1, then A times the squares for those bits
from the highest down, each product summed from 0.0 in index order. The Javadoc names no
order, and floating-point products are not associative, so the order is part of the value.
NaN payloads are free (a NaN entry's sign bit depends on which NaN operand IEEE arithmetic
passes on; growing the wave already found 28 cases where the system so far and the
original differ only there). The split keeps both checks in
the glue (`PowWording`), reads the receiver once with `getData()`, and asks one child with
no state, N74 `Squarings`, for the same squarings and products on `double[][]` and to fill
the result matrix (its contract states `fill` as the row-major `setEntry` calls, so it holds
for any matrix class). Changes only for receiver classes the roots leave open (p = 0 now
gives an identity of the receiver's own class; an empty receiver throws from `createMatrix`).
No change where the roots pin behaviour (80972 cases compared with the original, no
difference).

## Wave W36 (`waves/W36/`, split `scripted/N75-propose/`)

The operations `AbstractRealMatrix` gives `Array2DRowRealMatrix` with another matrix or a
vector. R149 (E3501–E3504) pins add, subtract, multiply and preMultiply by a RealMatrix:
`MatrixDimensionMismatchException` or `DimensionMismatchException` for shapes that do not fit,
otherwise a fresh matrix of sums, differences or products (summed from 0.0 in index order),
for an argument of any class (the cases also use `BlockRealMatrix` arguments, except for preMultiply), except that
preMultiply is pinned only for an `Array2DRowRealMatrix` argument: the original runs the
argument's own multiply, and a `DiagonalMatrix` or `OpenMapRealMatrix` skips zero entries. R150
(E3505, E3506) pins equals (Java `==` on every entry, false for null and non-matrices) and
hashCode exactly. R151 (E3507, E3508) pins setRowVector and setColumnVector like W34's
setters. The split writes the checks out in the glue (`PairWording`) and asks one child with
no state, N76 `Pairwise`, to read matrices and vectors with `getEntry`, do the arithmetic,
comparison and hash on arrays, and write results back through `setEntry`; its contract pins
results only for `Array2DRowRealMatrix` targets and otherwise states the `setEntry` calls.
No change where the roots pin behaviour (86272 cases compared with the original, no
difference).

## Wave W32 (`waves/W32/`, split `scripted/N65-propose/`)

The generic operations `AbstractRealMatrix` gives `Array2DRowRealMatrix`, as entries of
`AbstractRealMatrix` called on a receiver of exactly that class. R140 (E3101–E3103) pins
scalarAdd, scalarMultiply and transpose (fresh matrices, element-wise). R141 (E3104–E3107)
covers the norms, trace and isSquare. `RealMatrix`'s Javadoc calls getNorm the "maximum
absolute row sum norm", but the code computes the largest absolute column sum; the root
allows either and pins the value only where the two agree. getFrobeniusNorm is pinned to the
square root of the row-order sum of squares except where a square of finite entries
overflows or underflows (then any double ≥ 0, not NaN). getTrace throws
`NonSquareMatrixException` (exactly) unless square. R142 (E3108, E3109) pins getRow and
getColumn (`OutOfRangeException` outside, else a fresh array). The original builds these on
getEntry/setEntry and three anonymous visitor classes; the split keeps the shape rules in the
glue (index wording through `GridWording`), reads the entries once with `getData()`, and
asks one child with no state, N66 `Grids`, for the arithmetic and to fill the result matrix.
getNorm keeps the column sum. No change in behaviour (63578 cases compared with the original,
no difference), except that the index messages are English in every locale.

This wave also fixed a second false alarm in the glue gate: removing an anonymous class from
a rewritten method renumbers the anonymous classes of the methods after it (`$3` becomes
`$1`), so untouched methods looked rewritten. The gate now reads a reference to an anonymous
class as a digest of that class's code, nested anonymous classes included, and leaves string
constants alone (`hotspot._anon_names`).

## Wave W31 (`waves/W31/`, split `scripted/N63-propose/`)

The float and narrow-integer variants that W9 left for later. R137 (E3001, E3002, E3005,
E3006) pins `Precision.equals(x, y[, maxUlps])` on floats: false if either is NaN, otherwise
true iff at most maxUlps − 1 floats lie strictly between them, and the `IncludingNaN`
variants also true when both are NaN; left open, as R77 for doubles, maxUlps = 0 for the
same float or the two zeros. R138 (E3003, E3004) pins the tolerance forms (|y − x| ≤ eps in
float arithmetic), and R139 (E3007, E3008) `copySign` on byte and short, with
`MathArithmeticException` for the minimum value and a sign ≥ 0. The harness now takes float,
byte and short arguments (`W` with the raw bits in hex, `B` and `H` with the decimal value,
as it already printed byte and short results). The split of N63 keeps the rules in the glue
and moves the arithmetic into one child with no state, N64: `FloatCloseness` (the distance
in ulps, in long, and the tolerance) and `NarrowSigns` (the sign copy in int, which the glue
narrows back). No change in behaviour (58586 cases compared with the original, no
difference).

## Wave W30 (`waves/W30/`, split `scripted/N61-propose/`)

R135 (Javadoc of the two `MathArrays.sortInPlace`, E2901–E2902) pins
`NullArgumentException` for a null x, then for each array of the list in order
`NullArgumentException` for a null one and `DimensionMismatchException` for one of
another length (each exactly, nothing changed), and otherwise a stable sort of x by
`Double.compare` (increasing or decreasing) with every array of the list reordered by the
same permutation, and no other array touched. Left open: a null list, a null direction
(the original sorts decreasing), an array given twice (the original reorders it twice)
and the messages. R136 (E2903–E2904) pins `MathUtils.hash` to `Double.hashCode` and
`Arrays.hashCode`. The original boxes every entry into a private pair class and sorts a
list of them with two anonymous comparators; the split keeps the checks in the rewritten
three-argument `sortInPlace`, in the original's order, and asks one child with no state,
N62, for the stable order of the indices (`Orders.permutation`, a merge sort over int
indices) and to reorder each array by it (`Orders.permute`); its second class `Hashes`
writes the two hash codes out. No change in behaviour (52998 cases compared with the
original, no difference).

This wave also fixed a false alarm in the glue gate: a rewrite that grows a class's
constant pool past 256 entries turns `ldc` into `ldc_w` in its other methods and moves
their byte offsets, so they looked rewritten. The gate now compares bytecode with offsets
replaced by instruction numbers and `ldc_w` read as `ldc` (`hotspot._canonical_offsets`).

## The first split (`scripted/N0-propose/`)

Every operation on two int fractions has an exact result whose numerator and denominator
are sums of products of ints, which always fit in a `long`. So the glue rewrites the 13
arithmetic entries of `Fraction` to compute their result exactly in `long` arithmetic, and
hands it to one child, N1: `Rationals.of(long n, long d)`, which reduces it and throws
`MathArithmeticException` exactly when it does not fit. N1 is the single place for the
overflow policy, where the original had a hand-written check in each method (up to the
old `Fraction(int, int)` constructor it builds its result with, whose own checks can no
longer trigger there).

The split freezes, N1's witness is a direct leaf, and the run is done. All ten roots hold, and
the program behaves as the original wherever the roots pin the outcome. Where they leave it
free, the behaviour changes on purpose. `add(int)` / `subtract(int)` now throw instead of
wrapping around. The operations where the original threw although the result fits now
return it.

What "done" rests on: every gate that ran is a sampled check on HotSpot (927 root cases,
610 cases for N1), so every grade is G1. The Lean gates (composition, model differential,
end-to-end proof) are unavailable at the jvm2lean pin.

Left for later slices: `doubleValue` and `toString` keep their old bodies (they need no
overflow policy), and N1 builds its result with the old `Fraction(int, int)` constructor,
which is not in this boundary.

## Wave W90 (`waves/W90/`, split `scripted/N77-propose/`)

The first wave of the distributions area (ids R450-R599, E65xx-E79xx). The uniform laws,
on receivers made without a random generator (as their Javadoc advises when nothing is
sampled), read through `getSupportLowerBound` and `getSupportUpperBound`. R450 (E6501-E6512)
pins `UniformRealDistribution` on a proper receiver (l, u and u - l finite) to the original's
formulas: density, cdf, quantile p(u - l) + l, mean, variance, both bounds inclusive
(E6522), the support connected, and `OutOfRangeException` for a probability outside [0, 1] on every
receiver. Where the code and the Javadoc differ both are allowed: the density at u (the
constructor calls u exclusive), the quantile at p = 0 and
1 (the infimum l or u), NaN p (a throw or NaN), the mean where l + u overflows, the variance
where (u - l)² overflows or underflows (the exact value rounded once), and the two inclusive
flags where 1 / (u - l) is infinite. An improper receiver (infinite or NaN bound, or u - l
overflowing) has no uniform law and is left open. R451 (E6513-E6521) pins
`UniformIntegerDistribution` where no int arithmetic wraps and allows the exact value where
the original's `upper - lower + 1` or `lower + upper` wraps (more than 2^31 - 1 values). The
split keeps the bounds and the quantile's range check in the glue and moves the arithmetic
into one child with no state, N78 `Uniforms`. Changes, all where the roots allow them: the
integer counts are taken in long (no wraparound), the real mean no longer overflows, the
quantile is exactly l at 0 and u at 1, NaN p throws `OutOfRangeException`, and the density at
NaN is NaN. No change where the roots pin behaviour (compared with the original, no
difference).

## Wave W91 (`waves/W91/`, split `scripted/N79-propose/`)

Mean, variance, support bounds and support flags of seven continuous laws: Normal,
Exponential, Laplace, Logistic, Gumbel, Cauchy and Levy, read through their parameter
observers. R452 (E6601-E6624) pins the original's values except two old bugs, where the
original and the law disagree and both are allowed: the Logistic variance, computed as
π²/3 · (1 / s²) instead of π²/3 · s², and the Gumbel mean, computed with π / (2e) ≈ 0.5779
for Euler's constant (0.5772...). The inclusive flags follow `RealDistribution`'s Javadoc
(true iff the bound and the density there are finite); Exponential's lower flag is open where
1 / m overflows. A Levy receiver whose scale is not positive and finite (its constructor
checks nothing) has no law: its mean and variance may be +∞ or NaN and its lower bound m or
NaN. The split rewrites the five variances and the Gumbel mean to call one child with no
state, N80 `LawMoments`, which uses the law's Logistic variance and Euler's constant itself.
No other change (compared with the original, no difference).

## Waves W120-W122: the analysis package (area D)

Waves W120 and up are numbered by area so that threads working in parallel never collide
(area D, analysis: roots R600-R749, evidence E80xx-E94xx).

**W120** (`waves/W120/`, split `scripted/N81-propose/`): `PolynomialFunction`, observed
through `getCoefficients`. R600 pins value, the static evaluate and Parametric.value as
Horner's rule from the highest coefficient (evaluate: `NullArgumentException`, then
`NoDataException`, each exactly). R601 pins add, subtract, negate and multiply term by term
(each product coefficient summed from 0.0 in the original's order), as new polynomials
trimmed of trailing zeros as the constructor does. R602 pins the derivatives (i · c[i]) and
Parametric.gradient (1, x, x·x, ...); differentiate of one coefficient may return {0.0} (the
code) or null (its Javadoc). R603 pins degree, equals and hashCode (Arrays.equals and
Arrays.hashCode on the coefficients) and the exact text of toString. Left open: a null
polynomial argument (the original throws `NullPointerException`), a null array for gradient,
NaN bits. The split keeps the checks and the construction of results in the glue
(`PolyWording` for the message) and moves the arithmetic and the text into one child with no
state, N82 `Polys`.

**W121** (`waves/W121/`, split `scripted/N83-propose/`): `PolynomialFunctionNewtonForm`. R604
pins the static evaluate and value as nested multiplication from a[n], with verifyInputArray's
checks in the original's order (`NullArgumentException`, `NoDataException`,
`DimensionMismatchException`, each exactly). R605 pins degree, the two getters (fresh copies)
and getCoefficients, the ordinary coefficients by the original's O(n²) update, also on a
second call that returns the cached ones. The split keeps the checks and the caching in the
glue (`NewtonWording`) and moves the arithmetic into N84 `NewtonPolys`.

**W122** (`waves/W122/`, split `scripted/N85-propose/`): the checks every solver uses in
`UnivariateSolverUtils`, with W120's polynomials as functions. R606 pins midpoint ((a + b) ·
0.5), isSequence, verifyInterval (`NumberIsTooLargeException` exactly when lower ≥ upper, so
not on NaN) and verifySequence. R607 pins isBracketing (one value ≥ 0 and the other ≤ 0) and
verifyBracketing (`NullArgumentException` for a null function first, then the interval check,
then `NoBracketingException`). How often and in which order the function is called is left
open. The split keeps which exception is thrown when in the glue (`BracketWording`) and moves
the value tests into N86 `Brackets`, whose contract also says it leaves the heap as it was,
so the glue may ask the function again to build the exception.

No change where the roots pin behaviour (74039 cases compared with the original after W122,
no difference).

## Wave W63 (`waves/W63/`, split `scripted/N91-propose/`)

FastMath's trigonometric functions. R308 (E5034-E5037) pins sin, cos and tan, R309 (E5034,
E5038, E5039) atan and atan2, R310 (E5034, E5040, E5041) asin and acos, all bit for bit as the
original computes them (Trig.lean: Cody and Waite's reduction up to 3294198, Payne and Hanek's
64-bit reduction above, the tables at the eighths, atan's table and polynomial, the
double-double square root of asin and acos). No method promises an accuracy, so the doubles
are pinned, also for atan2 of subnormal ratios, where the original is off by up to about 90
ulps. Every special case (signed zeros, infinities, NaN) matches StrictMath. The split makes the
seven methods delegations to one stateless child, N92 `Trigs`, the same code with its tables;
no change in behaviour (3049 root cases; 5 million fuzzed calls per function, no difference).

## Wave W62 (`waves/W62/`, split `scripted/N89-propose/`)

`Beta`, on top of W60's FastMath and W61's Gamma. R306 (E5027-E5029) pins `logBeta` (and
the deprecated four-argument form, which ignores its last two arguments) bit for bit as the
original computes it (BetaFn.lean: NSWC's DBETLN with DGSMLN, DLGDIV, DBCORR and the Delta
series, and the original's own log(Γ(a)Γ(b)/Γ(a+b)) for a < 1 and b < 10). R307 (E5030-E5033)
pins `regularizedBeta` in all four forms: the symmetry step, then the modified Lentz loop on
Beta's terms, and exactly `MaxCountExceededException` at the iteration bound. Left open: where
a or b is above about 1.3e154 (or infinite) the fraction overflows and the original throws
`ConvergenceException`, which the Javadoc does not mention (that exception or any double in
[0, 1]). The symmetry step chains at most twice; a case reaches the second step. The split
makes Beta's six methods delegations to one stateless child, N90 `Betas`, which carries its
own copies of the Gamma functions it uses and of exp, log and log1p (`BetaExpLog`), since a
leaf may call neither Gamma nor FastMath. No change in behaviour (2698 root cases; the leaf
matched the original on 2 million fuzzed calls).

## Wave W61 (`waves/W61/`, split `scripted/N87-propose/`)

`Gamma` (all but `gamma`, which waits for FastMath's sine) and `Erf`. R303 (E5011-E5016)
pins logGamma, lanczos, digamma, trigamma, invGamma1pm1 and logGamma1p (exactly
`NumberIsTooSmallException`/`NumberIsTooLargeException` outside [-0.5, 1.5]); R304
(E5017-E5020) the regularized gamma functions P and Q in both forms, with exactly
`MaxCountExceededException` at the iteration bound; R305 (E5021-E5026) erf, erfc, erf of two
values, erfInv and erfcInv; all bit for bit as the original computes them (Special.lean, with
W60's exp, log and log1p). Left open: where Q's continued fraction diverges (x = +∞, or a and
x both huge) the original throws an undocumented `ConvergenceException` (that or any double
in [0, 1]). digamma and trigamma are covered from -5000 up: the original recurses once per
unit, and how far down it gets before the stack runs out depends on the stack size and the
JIT. The split makes Gamma's and Erf's boundary methods delegations to one stateless child,
N88 `Specials` (with `SpecialExpLog`, a trimmed copy of W60's exp/log/log1p); invGamma1pm1 and
logGamma1p keep their range checks in Gamma. Two changes, both where the roots are open:
P(a, +∞) = 1 and Q(a, +∞) = 0 instead of the exception, and digamma and trigamma loop instead
of recursing (NaN below -100000). 5212 root cases; the leaf matched the original on 2.8 million
fuzzed calls apart from those two changes.
