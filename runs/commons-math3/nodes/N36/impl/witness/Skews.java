package org.apache.commons.math3.stat.descriptive.moment;

/**
 * N36: the skewness of a range of a double array, in IEEE double: NaN for fewer than three
 * values; otherwise the two-pass mean m, the corrected two-pass variance v around it, the sum
 * of the cubed deviations from m divided by v * sqrt(v), times n / ((n - 1)(n - 2)). No
 * state, no checks of its own (the range is valid).
 */
final class Skews {
    private Skews() {
    }

    static double skewness(final double[] values, final int begin, final int length) {
        if (length < 3) {
            return Double.NaN;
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
        final double m = xbar + (correction / n);
        double squares = 0.0;
        double deviations = 0.0;
        for (int i = begin; i < end; i++) {
            final double d = values[i] - m;
            squares += d * d;
            deviations += d;
        }
        final double variance = (squares - (deviations * deviations / n)) / (n - 1);
        double cubes = 0.0;
        for (int i = begin; i < end; i++) {
            final double d = values[i] - m;
            cubes += d * d * d;
        }
        return (n / ((n - 1) * (n - 2))) * (cubes / (variance * Math.sqrt(variance)));
    }
}
