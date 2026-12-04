package org.apache.commons.math3.util;

/**
 * N38: scans of an array for the first entry that fails a check, -1 when none does. No
 * state, no checks of its own (the arrays are not null).
 */
final class Scans {
    private Scans() {
    }

    /**
     * The first index i >= 1 whose entry breaks the order after entry i - 1, with Java's
     * comparisons on doubles: increasing, x <= previous (strict) or x < previous; decreasing,
     * x >= previous (strict) or x > previous.
     */
    static int orderBreak(final double[] val, final boolean increasing, final boolean strict) {
        for (int i = 1; i < val.length; i++) {
            final double previous = val[i - 1];
            final double x = val[i];
            final boolean bad = increasing ? (strict ? x <= previous : x < previous)
                                           : (strict ? x >= previous : x > previous);
            if (bad) {
                return i;
            }
        }
        return -1;
    }

    /** The first index whose entry is 0, -0.0 or negative (x <= 0; NaN is not). */
    static int firstNonPositive(final double[] in) {
        for (int i = 0; i < in.length; i++) {
            if (in[i] <= 0) {
                return i;
            }
        }
        return -1;
    }

    /** The first index whose entry is NaN. */
    static int firstNaN(final double[] in) {
        for (int i = 0; i < in.length; i++) {
            if (Double.isNaN(in[i])) {
                return i;
            }
        }
        return -1;
    }

    /** The first index whose entry is negative. */
    static int firstNegative(final long[] in) {
        for (int i = 0; i < in.length; i++) {
            if (in[i] < 0) {
                return i;
            }
        }
        return -1;
    }
}
