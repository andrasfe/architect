package org.apache.commons.math3.linear;

/**
 * Leaf of N74 (wave W35): the power of a square array of doubles by repeated squaring, in
 * the order AbstractRealMatrix.power used, and writing an array into a matrix. No state.
 */
final class Squarings {
    private Squarings() {
    }

    /** x y, entry (r, c) the sum from 0.0 in index order of x[r][i] * y[i][c]. */
    private static double[][] times(final double[][] x, final double[][] y) {
        final int n = x.length;
        final int k = y.length;
        final int m = y[0].length;
        final double[][] z = new double[n][m];
        for (int r = 0; r < n; r++) {
            final double[] xr = x[r];
            for (int c = 0; c < m; c++) {
                double sum = 0;
                for (int i = 0; i < k; i++) {
                    sum += xr[i] * y[i][c];
                }
                z[r][c] = sum;
            }
        }
        return z;
    }

    /**
     * x^p for a square, rectangular x and p >= 0, as fresh rows: the identity for p = 0, a
     * copy for p = 1, else the squares x^(2^i) up to the highest set bit of p - 1, then x
     * times the squares for the set bits of p - 1 from the highest down.
     */
    static double[][] power(final double[][] x, final int p) {
        final int n = x.length;
        if (p == 0) {
            final double[][] e = new double[n][n];
            for (int i = 0; i < n; i++) {
                e[i][i] = 1.0;
            }
            return e;
        }
        final double[][] copy = new double[n][];
        for (int i = 0; i < n; i++) {
            copy[i] = x[i].clone();
        }
        if (p == 1) {
            return copy;
        }
        final int q = p - 1;
        final int top = 31 - Integer.numberOfLeadingZeros(q);
        final double[][][] squares = new double[top + 1][][];
        squares[0] = copy;
        for (int i = 1; i <= top; i++) {
            squares[i] = times(squares[i - 1], squares[i - 1]);
        }
        double[][] result = copy;
        for (int i = top; i >= 0; i--) {
            if (((q >>> i) & 1) != 0) {
                result = times(result, squares[i]);
            }
        }
        return result;
    }

    /** Sets every entry of out to w's and returns out (out has w's shape). */
    static RealMatrix fill(final RealMatrix out, final double[][] w) {
        for (int r = 0; r < w.length; r++) {
            for (int c = 0; c < w[r].length; c++) {
                out.setEntry(r, c, w[r][c]);
            }
        }
        return out;
    }
}
