package org.apache.commons.math3.stat.descriptive.summary;

/**
 * N28: the folds of Sum, SumOfSquares and Product on a range of a double array, in IEEE
 * double, left to right: the sum and the sum of squares from 0, the product from 1, the
 * weighted sum from 0, and the first unusable weight. No state, no checks of its own (the
 * caller passes a valid range).
 */
final class Totals {
    private Totals() {
    }

    static double sum(double[] x, int begin, int length) {
        double s = 0.0;
        for (int i = begin; i < begin + length; i++) {
            s += x[i];
        }
        return s;
    }

    static double sumSq(double[] x, int begin, int length) {
        double s = 0.0;
        for (int i = begin; i < begin + length; i++) {
            s += x[i] * x[i];
        }
        return s;
    }

    static double product(double[] x, int begin, int length) {
        double p = 1.0;
        for (int i = begin; i < begin + length; i++) {
            p *= x[i];
        }
        return p;
    }

    static double weightedSum(double[] x, double[] w, int begin, int length) {
        double s = 0.0;
        for (int i = begin; i < begin + length; i++) {
            s += x[i] * w[i];
        }
        return s;
    }

    /** The index of the first NaN, infinite or negative weight in the range; otherwise
     *  -2 when none is positive, otherwise -1. */
    static int weightFault(double[] w, int begin, int length) {
        boolean positive = false;
        for (int i = begin; i < begin + length; i++) {
            final double v = w[i];
            if (Double.isNaN(v) || Double.isInfinite(v) || v < 0) {
                return i;
            }
            if (v > 0.0) {
                positive = true;
            }
        }
        return positive ? -1 : -2;
    }
}
