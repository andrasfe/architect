package org.apache.commons.math3.geometry.euclidean.twod;

/**
 * N44: the arithmetic of Vector2D on two components, in IEEE double, with no state: the
 * three norms, the accurate linear combination of two products (Ogita, Rump and Oishi, as
 * MathArrays.linearCombination computes it), and the hash of two components.
 */
final class Planar {
    private Planar() {
    }

    /** |x| + |y|. */
    static double norm1(final double x, final double y) {
        return Math.abs(x) + Math.abs(y);
    }

    /** x * x + y * y (no cancellation, so the plain formula). */
    static double normSq(final double x, final double y) {
        return x * x + y * y;
    }

    /** The larger of |x| and |y|; NaN when one is NaN. */
    static double normInf(final double x, final double y) {
        final double a = Math.abs(x);
        final double b = Math.abs(y);
        if (a > b) {
            return a;
        }
        if (a < b) {
            return b;
        }
        if (a != b) {
            return Double.NaN;
        }
        return b;
    }

    /**
     * a1 * b1 + a2 * b2, accurately: the rounded sum plus (the two product errors, then the
     * addition error, summed left to right); where that is NaN, the plain sum.
     */
    static double combine2(final double a1, final double b1, final double a2, final double b2) {
        final double p1 = a1 * b1;
        final double p2 = a2 * b2;
        final double s = p1 + p2;
        final double prime = s - p2;
        final double addition = (p2 - (s - prime)) + (p1 - prime);
        final double result = s + (error(a1, b1, p1) + error(a2, b2, p2) + addition);
        return Double.isNaN(result) ? p1 + p2 : result;
    }

    /**
     * 542 when a component is NaN, otherwise 122 * (76 * h(x) + h(y)) with h the hash of a
     * Double, and -0.0 read as +0.0, so that vectors equal under Vector2D.equals (which
     * compares components with ==) share a hash.
     */
    static int hash(final double x, final double y) {
        if (Double.isNaN(x) || Double.isNaN(y)) {
            return 542;
        }
        return 122 * (76 * h(x + 0.0) + h(y + 0.0));
    }

    private static int h(final double d) {
        final long bits = Double.doubleToLongBits(d);
        return (int) (bits ^ (bits >>> 32));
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
