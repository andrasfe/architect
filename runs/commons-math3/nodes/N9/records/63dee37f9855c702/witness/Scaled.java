package org.apache.commons.math3.complex;

/**
 * N10: Complex's scaled kernels, the parts of its arithmetic that guard
 * against overflow and underflow by scaling with the ratio of the smaller part to the larger
 * (Smith's division, and the same idea for the reciprocal and the modulus). Each returns
 * exactly what Complex computed inline before; the special values (NaN, infinities, zero)
 * stay with the caller.
 */
final class Scaled {
    private Scaled() {
    }

    /** (a + bi) / (c + di) for operands that are not NaN, c and d not both zero (infinities allowed): {real, imaginary}. */
    static double[] quotient(double a, double b, double c, double d) {
        if (Math.abs(c) < Math.abs(d)) {
            final double q = c / d;
            final double den = c * q + d;
            return new double[] {(a * q + b) / den, (b * q - a) / den};
        }
        final double q = d / c;
        final double den = d * q + c;
        return new double[] {(b * q + a) / den, (b - a * q) / den};
    }

    /** 1 / (a + bi) for finite a, b, not both zero: {real, imaginary}. */
    static double[] inverse(double a, double b) {
        if (Math.abs(a) < Math.abs(b)) {
            final double q = a / b;
            final double scale = 1. / (a * q + b);
            return new double[] {scale * q, -scale};
        }
        final double q = b / a;
        final double scale = 1. / (b * q + a);
        return new double[] {scale, -scale * q};
    }

    /** |a + bi| for finite a, b. */
    static double modulus(double a, double b) {
        if (Math.abs(a) < Math.abs(b)) {
            if (b == 0.0) {
                return Math.abs(a);
            }
            final double q = a / b;
            return Math.abs(b) * Math.sqrt(1 + q * q);
        }
        if (a == 0.0) {
            return Math.abs(b);
        }
        final double q = b / a;
        return Math.abs(a) * Math.sqrt(1 + q * q);
    }
}
