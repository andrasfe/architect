package org.apache.commons.math3.analysis.solvers;

import org.apache.commons.math3.analysis.UnivariateFunction;

/**
 * Child of UnivariateSolverUtils' split (wave W122): the value tests behind the interval and
 * bracketing checks, with no state. The function it is given is not null (the glue checks);
 * it is only asked for values.
 */
final class Brackets {
    private Brackets() {
    }

    /** (a + b) * 0.5. */
    static double midpoint(final double a, final double b) {
        return (a + b) * 0.5;
    }

    /** start < mid < end, with Java's comparisons. */
    static boolean sequence(final double start, final double mid, final double end) {
        return start < mid && mid < end;
    }

    /** Whether lower and upper specify an interval: not lower >= upper (so true on NaN). */
    static boolean ordered(final double lower, final double upper) {
        return !(lower >= upper);
    }

    /** f's value at x. */
    static double at(final UnivariateFunction f, final double x) {
        return f.value(x);
    }

    /** Whether f's values at lower and upper bracket a root: one is >= 0 and the other <= 0. */
    static boolean bracketing(final UnivariateFunction f, final double lower, final double upper) {
        final double fLo = f.value(lower);
        final double fHi = f.value(upper);
        return (fLo >= 0 && fHi <= 0) || (fLo <= 0 && fHi >= 0);
    }
}
