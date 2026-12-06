package org.apache.commons.math3.util;

/**
 * N58: the 2-norm of a double array the glue has already checked (not null), as MINPACK's
 * enorm computes it, step for step as MathArrays.safeNorm translated it: magnitudes below
 * rdwarf or above rgiant / n are summed scaled by their running maximum, the others plainly,
 * and the three sums are combined with Math.sqrt. The absolute value clears the sign bit, as
 * FastMath.abs does. No state; the array is not written.
 */
final class Norms {
    private static final double RDWARF = 3.834e-20;
    private static final double RGIANT = 1.304e+19;

    private Norms() {
    }

    static double safe(final double[] v) {
        double s1 = 0;
        double s2 = 0;
        double s3 = 0;
        double x1max = 0;
        double x3max = 0;
        final double agiant = RGIANT / v.length;
        for (int i = 0; i < v.length; i++) {
            final double xabs = Double.longBitsToDouble(Double.doubleToRawLongBits(v[i]) & 0x7fffffffffffffffL);
            if (xabs < RDWARF || xabs > agiant) {
                if (xabs > RDWARF) {
                    if (xabs > x1max) {
                        final double r = x1max / xabs;
                        s1 = 1 + s1 * r * r;
                        x1max = xabs;
                    } else {
                        final double r = xabs / x1max;
                        s1 += r * r;
                    }
                } else if (xabs > x3max) {
                    final double r = x3max / xabs;
                    s3 = 1 + s3 * r * r;
                    x3max = xabs;
                } else if (xabs != 0) {
                    final double r = xabs / x3max;
                    s3 += r * r;
                }
            } else {
                s2 += xabs * xabs;
            }
        }
        if (s1 != 0) {
            return x1max * Math.sqrt(s1 + (s2 / x1max) / x1max);
        }
        if (s2 == 0) {
            return x3max * Math.sqrt(s3);
        }
        if (s2 >= x3max) {
            return Math.sqrt(s2 * (1 + (x3max / s2) * (x3max * s3)));
        }
        return Math.sqrt(x3max * ((s2 / x3max) + (x3max * s3)));
    }
}
