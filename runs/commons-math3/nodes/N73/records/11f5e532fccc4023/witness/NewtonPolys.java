package org.apache.commons.math3.analysis.polynomials;

/**
 * Child of PolynomialFunctionNewtonForm's split (wave W121): the arithmetic of a polynomial
 * in Newton form on arrays the glue has checked (n centers, n + 1 coefficients, n >= 1), with
 * no state. Each method returns a value or a new array and writes no argument.
 */
final class NewtonPolys {
    private NewtonPolys() {
    }

    /** Nested multiplication: a[n], then a[i] + (z - c[i]) * value for i = n-1 down to 0. */
    static double nested(final double[] a, final double[] c, final double z) {
        final int n = c.length;
        double value = a[n];
        for (int i = n - 1; i >= 0; i--) {
            value = a[i] + (z - c[i]) * value;
        }
        return value;
    }

    /** The ordinary coefficients, constant term first, by the O(n^2) update of the original. */
    static double[] ordinary(final double[] a, final double[] c) {
        final int n = c.length;
        final double[] k = new double[n + 1];
        k[0] = a[n];
        for (int i = n - 1; i >= 0; i--) {
            for (int j = n - i; j > 0; j--) {
                k[j] = k[j - 1] - c[i] * k[j];
            }
            k[0] = a[i] - c[i] * k[0];
        }
        return k;
    }
}
