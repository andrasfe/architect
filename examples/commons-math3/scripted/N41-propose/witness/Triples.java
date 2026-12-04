package org.apache.commons.math3.geometry.euclidean.threed;

/**
 * N42: the arithmetic of Vector3D on three components, in IEEE double, with no state: the
 * three norms, the accurate linear combination of two and three products (Ogita, Rump and
 * Oishi, as MathArrays.linearCombination computes it), and the hash of three components.
 */
final class Triples {
    private Triples() {
    }

    /** |x| + |y| + |z|. */
    static double norm1(final double x, final double y, final double z) {
        return Math.abs(x) + Math.abs(y) + Math.abs(z);
    }

    /** x * x + y * y + z * z (no cancellation, so the plain formula). */
    static double normSq(final double x, final double y, final double z) {
        return x * x + y * y + z * z;
    }

    /** The largest of |x|, |y|, |z|; NaN when one is NaN. */
    static double normInf(final double x, final double y, final double z) {
        return max(max(Math.abs(x), Math.abs(y)), Math.abs(z));
    }

    /** a1 * b1 + a2 * b2, accurately. */
    static double combine2(final double a1, final double b1, final double a2, final double b2) {
        return terms(new double[] {a1, a2}, new double[] {b1, b2});
    }

    /** a1 * b1 + a2 * b2 + a3 * b3, accurately. */
    static double dot3(final double a1, final double b1, final double a2, final double b2,
                       final double a3, final double b3) {
        return terms(new double[] {a1, a2, a3}, new double[] {b1, b2, b3});
    }

    /**
     * 642 when a component is NaN, otherwise 643 * (164 * h(x) + 3 * h(y) + h(z)) with h the
     * hash of a Double, and -0.0 read as +0.0, so that vectors equal under Vector3D.equals
     * (which compares components with ==) share a hash.
     */
    static int hash(final double x, final double y, final double z) {
        if (Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z)) {
            return 642;
        }
        return 643 * (164 * h(x + 0.0) + 3 * h(y + 0.0) + h(z + 0.0));
    }

    private static int h(final double d) {
        final long bits = Double.doubleToLongBits(d);
        return (int) (bits ^ (bits >>> 32));
    }

    /** The larger of a and b: NaN when either is NaN, +0.0 over -0.0. */
    private static double max(final double a, final double b) {
        if (a > b) {
            return a;
        }
        if (a < b) {
            return b;
        }
        if (a != b) {
            return Double.NaN;
        }
        return Double.doubleToRawLongBits(a) == 0x8000000000000000L ? b : a;
    }

    /**
     * The sum of the n >= 2 products a[i] * b[i]: the rounded sum plus (all product errors,
     * then all addition errors, summed left to right from the first); where that is NaN, the
     * plain sum of the products from the first.
     */
    private static double terms(final double[] a, final double[] b) {
        final int n = a.length;
        final double[] high = new double[n];
        final double[] low = new double[2 * n - 1];
        for (int i = 0; i < n; i++) {
            high[i] = a[i] * b[i];
            low[i] = error(a[i], b[i], high[i]);
        }
        double s = high[0];
        for (int i = 1; i < n; i++) {
            final double hv = high[i];
            final double next = s + hv;
            final double prime = next - hv;
            low[n + i - 1] = (hv - (next - prime)) + (s - prime);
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
