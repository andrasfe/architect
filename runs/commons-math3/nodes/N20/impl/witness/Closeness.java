package org.apache.commons.math3.util;

/**
 * N20: the arithmetic behind Precision's comparisons and MathUtils' scalar helpers, on the
 * bit patterns and in Java's double, int and long arithmetic. No state, no objects.
 */
final class Closeness {
    private Closeness() {
    }

    /** |d| with the sign bit cleared, as FastMath.abs. */
    private static double abs(double d) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(d) & 0x7FFFFFFFFFFFFFFFL);
    }

    /**
     * Neither is NaN and the distance in ulps is at most n: adjacent doubles are 1 apart,
     * -0.0 and +0.0 are 0 apart (any n, so n < 1 too).
     */
    static boolean withinUlps(double x, double y, int n) {
        if (Double.isNaN(x) || Double.isNaN(y)) {
            return false;
        }
        final long bx = Double.doubleToRawLongBits(x);
        final long by = Double.doubleToRawLongBits(y);
        final long mx = bx & 0x7FFFFFFFFFFFFFFFL;
        final long my = by & 0x7FFFFFFFFFFFFFFFL;
        if ((bx < 0) == (by < 0)) {
            final long d = mx - my;
            return (d < 0 ? -d : d) <= n;
        }
        // opposite signs: the distance is mx + my, compared without overflowing a long
        return mx <= n && my <= n - mx;
    }

    /** |y - x| <= eps (false when anything is NaN). */
    static boolean absWithin(double x, double y, double eps) {
        return abs(y - x) <= eps;
    }

    /** |(x - y) / max(|x|, |y|)| <= eps, with FastMath.max's NaN and signed-zero rules. */
    static boolean relWithin(double x, double y, double eps) {
        final double ax = abs(x);
        final double ay = abs(y);
        final double m;
        if (ax > ay) {
            m = ax;
        } else if (ax < ay) {
            m = ay;
        } else if (ax != ay) {
            m = Double.NaN;
        } else {
            m = ax;
        }
        return abs((x - y) / m) <= eps;
    }

    static double shift(double x, double delta) {
        return x + delta - x;
    }

    static double reduce(double a, double period, double offset) {
        final double p = abs(period);
        return a - p * Math.floor((a - offset) / p) - offset;
    }

    /** |m| for s >= 0, -|m| otherwise, in int arithmetic (Integer.MIN_VALUE stays itself). */
    static int signed(int m, int s) {
        final int a = m < 0 ? -m : m;
        return s >= 0 ? a : -a;
    }

    /** |m| for s >= 0, -|m| otherwise, in long arithmetic (Long.MIN_VALUE stays itself). */
    static long signed(long m, long s) {
        final long a = m < 0 ? -m : m;
        return s >= 0 ? a : -a;
    }

    /** The index of the first infinite or NaN entry, or -1. */
    static int firstNonFinite(double[] x) {
        for (int i = 0; i < x.length; i++) {
            if (Double.isInfinite(x[i]) || Double.isNaN(x[i])) {
                return i;
            }
        }
        return -1;
    }
}
