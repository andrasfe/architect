package org.apache.commons.math3.stat.descriptive.rank;

/**
 * N30: the folds of Max and Min on a nonempty range of a double array: from the first element,
 * skipping NaN, the running value replaced by each later value it does not strictly exceed
 * (max) or is not strictly below (min). No state, no checks of its own (the caller passes a
 * valid nonempty range).
 */
final class Extremes {
    private Extremes() {
    }

    static double max(double[] x, int begin, int length) {
        double m = x[begin];
        for (int i = begin; i < begin + length; i++) {
            final double v = x[i];
            if (!Double.isNaN(v) && !(m > v)) {
                m = v;
            }
        }
        return m;
    }

    static double min(double[] x, int begin, int length) {
        double m = x[begin];
        for (int i = begin; i < begin + length; i++) {
            final double v = x[i];
            if (!Double.isNaN(v) && !(m < v)) {
                m = v;
            }
        }
        return m;
    }
}
