package org.apache.commons.math3.util;

/**
 * N64 (with NarrowSigns): the arithmetic behind Precision's comparisons of floats, on the bit
 * patterns and in Java's float arithmetic. No state, no objects.
 */
final class FloatCloseness {
    private FloatCloseness() {
    }

    /** |d| with the sign bit cleared, as FastMath.abs. */
    private static float abs(float d) {
        return Float.intBitsToFloat(Float.floatToRawIntBits(d) & 0x7FFFFFFF);
    }

    /**
     * Neither is NaN and the distance in ulps is at most n: adjacent floats are 1 apart,
     * -0.0f and +0.0f are 0 apart. Defined for every n (0 and negative ones too). The distance
     * is below 2^32, so a long holds it.
     */
    static boolean withinUlps(float x, float y, int n) {
        if (Float.isNaN(x) || Float.isNaN(y)) {
            return false;
        }
        final int bx = Float.floatToRawIntBits(x);
        final int by = Float.floatToRawIntBits(y);
        final long mx = bx & 0x7FFFFFFFL;
        final long my = by & 0x7FFFFFFFL;
        final long d = (bx < 0) == (by < 0) ? Math.abs(mx - my) : mx + my;
        return d <= n;
    }

    /** |y - x| <= eps in float arithmetic (false when anything is NaN). */
    static boolean absWithin(float x, float y, float eps) {
        return abs(y - x) <= eps;
    }
}
