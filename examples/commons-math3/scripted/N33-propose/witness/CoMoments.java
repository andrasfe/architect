package org.apache.commons.math3.stat.correlation;

/**
 * N34: the covariance of two double arrays of one length n >= 2, in IEEE double: the two-pass
 * mean of each array, the running mean of the products of the deviations
 * (r += (dx * dy - r) / (i + 1), from 0), and, bias-corrected, r * (n / (n - 1)). No state,
 * no checks of its own.
 */
final class CoMoments {
    private CoMoments() {
    }

    static double covariance(double[] x, double[] y, boolean biasCorrected) {
        final int n = x.length;
        final double mx = mean(x);
        final double my = mean(y);
        double r = 0d;
        for (int i = 0; i < n; i++) {
            final double dx = x[i] - mx;
            final double dy = y[i] - my;
            r += (dx * dy - r) / (i + 1);
        }
        return biasCorrected ? r * ((double) n / (double) (n - 1)) : r;
    }

    /** The sum over n, corrected by the mean deviation from it (n >= 1). */
    private static double mean(double[] x) {
        double sum = 0.0;
        for (int i = 0; i < x.length; i++) {
            sum += x[i];
        }
        final double n = x.length;
        final double xbar = sum / n;
        double correction = 0;
        for (int i = 0; i < x.length; i++) {
            correction += x[i] - xbar;
        }
        return xbar + (correction / n);
    }
}
