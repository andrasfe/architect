package org.apache.commons.math3.stat.descriptive.moment;

/**
 * N26: the arithmetic of Mean and Variance on a range of a double array, in IEEE double, each
 * sum from 0 left to right: the two-pass mean, the weighted two-pass mean, the corrected
 * two-pass variance around a mean and its weighted form, and the first unusable weight. No
 * state, no checks of its own (the caller passes a valid range).
 */
final class Spread {
    /** weightFault's answer when no weight in the range is positive. */
    static final int NO_POSITIVE_WEIGHT = -2;

    private Spread() {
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

    /** The sum of x*w over the sum of w, corrected likewise (usable weights, one positive). */
    static double weightedMean(double[] x, double[] w, int begin, int length) {
        double sumw = 0.0;
        for (int i = begin; i < begin + length; i++) {
            sumw += w[i];
        }
        double sumxw = 0.0;
        for (int i = begin; i < begin + length; i++) {
            sumxw += x[i] * w[i];
        }
        final double xbarw = sumxw / sumw;
        double correction = 0;
        for (int i = begin; i < begin + length; i++) {
            correction += w[i] * (x[i] - xbarw);
        }
        return xbarw + (correction / sumw);
    }

    /** The corrected two-pass variance around m (length >= 2); divisor n - 1 or n. */
    static double variance(double[] x, double m, int begin, int length, boolean corrected) {
        double accum = 0.0;
        double accum2 = 0.0;
        for (int i = begin; i < begin + length; i++) {
            final double dev = x[i] - m;
            accum += dev * dev;
            accum2 += dev;
        }
        final double n = length;
        return corrected ? (accum - (accum2 * accum2 / n)) / (n - 1.0) : (accum - (accum2 * accum2 / n)) / n;
    }

    /** The weighted form (length >= 2): weights on each term, their sum in place of n. */
    static double weightedVariance(double[] x, double[] w, double m, int begin, int length, boolean corrected) {
        double accum = 0.0;
        double accum2 = 0.0;
        for (int i = begin; i < begin + length; i++) {
            final double dev = x[i] - m;
            accum += w[i] * (dev * dev);
            accum2 += w[i] * dev;
        }
        double sumWts = 0;
        for (int i = begin; i < begin + length; i++) {
            sumWts += w[i];
        }
        return corrected ? (accum - (accum2 * accum2 / sumWts)) / (sumWts - 1.0) : (accum - (accum2 * accum2 / sumWts)) / sumWts;
    }

    /** The index of the first NaN, infinite or negative weight in the range; otherwise
     *  NO_POSITIVE_WEIGHT when none is positive (an empty range), otherwise -1. */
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
        return positive ? -1 : NO_POSITIVE_WEIGHT;
    }
}
