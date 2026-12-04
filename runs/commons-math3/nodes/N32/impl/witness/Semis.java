package org.apache.commons.math3.stat.descriptive.moment;

/**
 * N32: the arithmetic of SemiVariance on a range of a double array, in IEEE double, each sum
 * from 0 left to right: the two-pass mean of a nonempty range, and the semivariance of a range
 * against a cutoff as the Javadoc defines it (NaN for no value, 0 for one; otherwise the sum
 * of the squared deviations of the values strictly below the cutoff (downside) or strictly
 * above it (upside), over n - 1 when corrected and n otherwise). No state, no checks of its
 * own (the caller passes a valid range and a direction).
 */
final class Semis {
    private Semis() {
    }

    /** The sum over n, corrected by the mean deviation from it (length >= 1). */
    static double mean(double[] x, int begin, int length) {
        double sum = 0.0;
        for (int i = begin; i < begin + length; i++) {
            sum += x[i];
        }
        final double n = length;
        final double xbar = sum / n;
        double correction = 0;
        for (int i = begin; i < begin + length; i++) {
            correction += x[i] - xbar;
        }
        return xbar + (correction / n);
    }

    static double semi(double[] x, double cutoff, SemiVariance.Direction direction, boolean corrected, int begin, int length) {
        if (length == 0) {
            return Double.NaN;
        }
        if (length == 1) {
            return 0.0;
        }
        final boolean up = direction == SemiVariance.Direction.UPSIDE;
        double sumsq = 0.0;
        for (int i = begin; i < begin + length; i++) {
            final double v = x[i];
            if (up ? v > cutoff : v < cutoff) {
                final double dev = v - cutoff;
                sumsq += dev * dev;
            }
        }
        return corrected ? sumsq / (length - 1.0) : sumsq / length;
    }
}
