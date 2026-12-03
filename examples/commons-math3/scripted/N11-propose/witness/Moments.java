package org.apache.commons.math3.stat;

/**
 * N12: the descriptive statistics of a range of a double array as plain loops, left to right,
 * with no objects and no shared state. It replaces the ten statistic objects StatUtils
 * delegated to (Sum, SumOfSquares, Product, Mean, Variance, Min, Max, and the
 * DescriptiveStatistics normalize built), with the same arithmetic: Mean's two-pass estimate
 * and Variance's corrected two-pass formula. Every range is valid (0 <= begin, 0 <= length,
 * begin + length <= values.length); arrays are only read.
 */
final class Moments {
    private Moments() {
    }

    static double sum(double[] values, int begin, int length) {
        double s = 0.0;
        for (int i = begin; i < begin + length; i++) {
            s += values[i];
        }
        return s;
    }

    static double sumSq(double[] values, int begin, int length) {
        double s = 0.0;
        for (int i = begin; i < begin + length; i++) {
            s += values[i] * values[i];
        }
        return s;
    }

    static double product(double[] values, int begin, int length) {
        double p = 1.0;
        for (int i = begin; i < begin + length; i++) {
            p *= values[i];
        }
        return p;
    }

    /** The two-pass mean, for length >= 1. */
    static double mean(double[] values, int begin, int length) {
        final double n = length;
        final double xbar = sum(values, begin, length) / n;
        double correction = 0;
        for (int i = begin; i < begin + length; i++) {
            correction += values[i] - xbar;
        }
        return xbar + (correction / n);
    }

    /** The corrected two-pass variance around mean, for length >= 2; divisor n - 1 or n. */
    static double variance(double[] values, double mean, int begin, int length, boolean corrected) {
        double accum = 0.0;
        double accum2 = 0.0;
        for (int i = begin; i < begin + length; i++) {
            final double dev = values[i] - mean;
            accum += dev * dev;
            accum2 += dev;
        }
        final double n = length;
        return (accum - (accum2 * accum2 / n)) / (corrected ? n - 1.0 : n);
    }

    /** The largest non-NaN value from the first (NaN if all are NaN), for length >= 1. */
    static double max(double[] values, int begin, int length) {
        double max = values[begin];
        for (int i = begin; i < begin + length; i++) {
            if (!Double.isNaN(values[i])) {
                max = (max > values[i]) ? max : values[i];
            }
        }
        return max;
    }

    /** The smallest non-NaN value from the first (NaN if all are NaN), for length >= 1. */
    static double min(double[] values, int begin, int length) {
        double min = values[begin];
        for (int i = begin; i < begin + length; i++) {
            if (!Double.isNaN(values[i])) {
                min = (min < values[i]) ? min : values[i];
            }
        }
        return min;
    }

    /** The sum of x[i] - y[i], for arrays of the same length. */
    static double sumOfDifferences(double[] x, double[] y) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            s += x[i] - y[i];
        }
        return s;
    }

    /** The corrected two-pass variance of x[i] - y[i] around md, for the same length >= 2. */
    static double varianceOfDifferences(double[] x, double[] y, double md) {
        double sum1 = 0d;
        double sum2 = 0d;
        final int n = x.length;
        for (int i = 0; i < n; i++) {
            final double d = x[i] - y[i];
            sum1 += (d - md) * (d - md);
            sum2 += d - md;
        }
        return (sum1 - (sum2 * sum2 / n)) / (n - 1);
    }
}
