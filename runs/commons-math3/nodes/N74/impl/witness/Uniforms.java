package org.apache.commons.math3.distribution;

/**
 * The arithmetic of the uniform distributions on their bounds, with no state: the real law
 * on [l, u] and the integer law on {l, ..., u}. The integer counts are taken in long, so a
 * range of more than Integer.MAX_VALUE values, or bounds whose sum leaves int range, no
 * longer wrap around.
 */
final class Uniforms {
    private Uniforms() {
    }

    /** Density on [l, u]: 0 outside, 1 / (u - l) inside, NaN at NaN. */
    static double densityR(double l, double u, double x) {
        if (x != x) {
            return Double.NaN;
        }
        if (x < l || x > u) {
            return 0.0;
        }
        return 1 / (u - l);
    }

    /** Distribution function on [l, u]. */
    static double cdfR(double l, double u, double x) {
        if (x <= l) {
            return 0.0;
        }
        if (x >= u) {
            return 1.0;
        }
        return (x - l) / (u - l);
    }

    /** Quantile on [l, u]: exactly l at p = 0 and u at p = 1. */
    static double quantileR(double l, double u, double p) {
        if (p == 0.0) {
            return l;
        }
        if (p == 1.0) {
            return u;
        }
        return p * (u - l) + l;
    }

    /** Midpoint of [l, u], without overflow when l and u are finite. */
    static double meanR(double l, double u) {
        final double s = l + u;
        if (s - s != 0.0 && l - l == 0.0 && u - u == 0.0) {
            return 0.5 * l + 0.5 * u;
        }
        return 0.5 * s;
    }

    /** (u - l)^2 / 12. */
    static double varianceR(double l, double u) {
        final double d = u - l;
        return d * d / 12;
    }

    /** P(X = x) on {l, ..., u}. */
    static double probabilityI(int l, int u, int x) {
        if (x < l || x > u) {
            return 0.0;
        }
        return 1.0 / ((long) u - l + 1);
    }

    /** P(X <= x) on {l, ..., u}. */
    static double cdfI(int l, int u, int x) {
        if (x < l) {
            return 0.0;
        }
        if (x > u) {
            return 1.0;
        }
        return ((double) ((long) x - l) + 1.0) / ((double) ((long) u - l) + 1.0);
    }

    /** (l + u) / 2. */
    static double meanI(int l, int u) {
        return 0.5 * (double) ((long) l + u);
    }

    /** (n^2 - 1) / 12 with n = u - l + 1. */
    static double varianceI(int l, int u) {
        final double n = (double) ((long) u - l + 1);
        return (n * n - 1) / 12.0;
    }
}
