package org.apache.commons.math3.util;

/**
 * N40: the accurate sum of products of Ogita, Rump and Oishi, in IEEE double. Each factor x
 * splits into hi(x), its bits with the low 27 cleared, and x - hi(x); each product keeps its
 * rounded value and its error; the rounded products are summed left to right, keeping each
 * addition's error. No state, no checks of its own (the arrays are of one length).
 */
final class Accurate {
    private Accurate() {
    }

    /**
     * The form on two arrays of length n >= 1: for n = 1 the product; otherwise the rounded
     * sum plus (the product errors summed from 0 plus the addition errors summed from the
     * first); where that is NaN, the plain sum of the products from 0.
     */
    static double dot(final double[] a, final double[] b) {
        final int n = a.length;
        if (n == 1) {
            return a[0] * b[0];
        }
        final double[] high = new double[n];
        double lowSum = 0;
        for (int i = 0; i < n; i++) {
            high[i] = a[i] * b[i];
            lowSum += error(a[i], b[i], high[i]);
        }
        double s = high[0];
        double additions = 0;
        for (int i = 1; i < n; i++) {
            final double h = high[i];
            final double next = s + h;
            final double prime = next - h;
            final double e = (h - (next - prime)) + (s - prime);
            additions = i == 1 ? e : additions + e;
            s = next;
        }
        double result = s + (lowSum + additions);
        if (Double.isNaN(result)) {
            result = 0;
            for (int i = 0; i < n; i++) {
                result += a[i] * b[i];
            }
        }
        return result;
    }

    /**
     * The form on n >= 2 pairs a[i], b[i]: the rounded sum plus (all product errors, then all
     * addition errors, summed left to right from the first); where that is NaN, the plain sum
     * of the products from the first.
     */
    static double terms(final double[] a, final double[] b) {
        final int n = a.length;
        final double[] high = new double[n];
        final double[] low = new double[2 * n - 1];
        for (int i = 0; i < n; i++) {
            high[i] = a[i] * b[i];
            low[i] = error(a[i], b[i], high[i]);
        }
        double s = high[0];
        for (int i = 1; i < n; i++) {
            final double h = high[i];
            final double next = s + h;
            final double prime = next - h;
            low[n + i - 1] = (h - (next - prime)) + (s - prime);
            s = next;
        }
        double errors = low[0];
        for (int i = 1; i < low.length; i++) {
            errors += low[i];
        }
        double result = s + errors;
        if (Double.isNaN(result)) {
            result = a[0] * b[0];
            for (int i = 1; i < n; i++) {
                result += a[i] * b[i];
            }
        }
        return result;
    }

    /** The error of the rounded product p = x * y. */
    private static double error(final double x, final double y, final double p) {
        final double xHigh = Double.longBitsToDouble(Double.doubleToRawLongBits(x) & ((-1L) << 27));
        final double xLow = x - xHigh;
        final double yHigh = Double.longBitsToDouble(Double.doubleToRawLongBits(y) & ((-1L) << 27));
        final double yLow = y - yHigh;
        return xLow * yLow - (((p - xHigh * yHigh) - xLow * yHigh) - xHigh * yLow);
    }
}
