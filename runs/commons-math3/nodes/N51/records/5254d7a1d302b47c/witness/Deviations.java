package org.apache.commons.math3.stat.descriptive.moment;

/**
 * N52: the standard deviation of a range of a double array, in IEEE double, with no state
 * and no checks of its own (the range is valid): NaN for an empty range, 0 for one value,
 * otherwise Math.sqrt of the corrected two-pass variance around the range's two-pass mean (or
 * a given mean), divisor n - 1 when corrected and n otherwise.
 */
final class Deviations {
    private Deviations() {
    }

    /** Around the range's own two-pass mean. */
    static double sd(final double[] values, final int begin, final int length, final boolean corrected) {
        if (length < 2) {
            return length == 0 ? Double.NaN : 0.0;
        }
        final int end = begin + length;
        final double n = length;
        double sum = 0.0;
        for (int i = begin; i < end; i++) {
            sum += values[i];
        }
        final double xbar = sum / n;
        double correction = 0.0;
        for (int i = begin; i < end; i++) {
            correction += values[i] - xbar;
        }
        return around(values, xbar + (correction / n), begin, length, corrected);
    }

    /** Around a given mean. */
    static double around(final double[] values, final double mean, final int begin, final int length,
                         final boolean corrected) {
        if (length < 2) {
            return length == 0 ? Double.NaN : 0.0;
        }
        double squares = 0.0;
        double deviations = 0.0;
        for (int i = begin; i < begin + length; i++) {
            final double d = values[i] - mean;
            squares += d * d;
            deviations += d;
        }
        final double n = length;
        final double spread = squares - (deviations * deviations / n);
        return Math.sqrt(corrected ? spread / (n - 1.0) : spread / n);
    }
}
