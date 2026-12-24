package org.apache.commons.math3.linear;

/**
 * Leaf of N76 (wave W36): reading matrices and vectors into arrays, entry-by-entry sums,
 * differences and products, Java-== comparison, AbstractRealMatrix's hash, and writing arrays
 * back into matrices. No state.
 */
final class Pairwise {
    private Pairwise() {
    }

    /** A fresh array of fresh rows holding m's entries, read with getEntry in row-major order. */
    static double[][] read(final RealMatrix m) {
        final int n = m.getRowDimension();
        final int k = m.getColumnDimension();
        final double[][] x = new double[n][k];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < k; c++) {
                x[r][c] = m.getEntry(r, c);
            }
        }
        return x;
    }

    /** A fresh array holding v's entries, read with getEntry in index order. */
    static double[] readVector(final RealVector v) {
        final double[] a = new double[v.getDimension()];
        for (int i = 0; i < a.length; i++) {
            a[i] = v.getEntry(i);
        }
        return a;
    }

    /** x + y (minus: x - y), entry by entry, for x and y of one shape. */
    static double[][] plus(final double[][] x, final double[][] y) {
        return zip(x, y, true);
    }

    static double[][] minus(final double[][] x, final double[][] y) {
        return zip(x, y, false);
    }

    private static double[][] zip(final double[][] x, final double[][] y, final boolean plus) {
        final double[][] z = new double[x.length][];
        for (int r = 0; r < x.length; r++) {
            z[r] = new double[x[r].length];
            for (int c = 0; c < x[r].length; c++) {
                z[r][c] = plus ? x[r][c] + y[r][c] : x[r][c] - y[r][c];
            }
        }
        return z;
    }

    /** x y, entry (r, c) the sum from 0.0 in index order of x[r][i] * y[i][c]. */
    static double[][] times(final double[][] x, final double[][] y) {
        final int n = x.length;
        final int k = y.length;
        final int m = y[0].length;
        final double[][] z = new double[n][m];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {
                double sum = 0;
                for (int i = 0; i < k; i++) {
                    sum += x[r][i] * y[i][c];
                }
                z[r][c] = sum;
            }
        }
        return z;
    }

    /** Every entry equal by Java's ==, for x and y of one shape. */
    static boolean same(final double[][] x, final double[][] y) {
        for (int r = 0; r < x.length; r++) {
            for (int c = 0; c < x[r].length; c++) {
                if (x[r][c] != y[r][c]) {
                    return false;
                }
            }
        }
        return true;
    }

    /** AbstractRealMatrix.hashCode of an n x k matrix holding x. */
    static int hash(final int n, final int k, final double[][] x) {
        int ret = 7;
        ret = ret * 31 + n;
        ret = ret * 31 + k;
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < k; c++) {
                final long bits = Double.doubleToLongBits(x[r][c]);
                ret = ret * 31 + (11 * (r + 1) + 17 * (c + 1)) * (int) (bits ^ (bits >>> 32));
            }
        }
        return ret;
    }

    /** Sets every entry of out to w's, in row-major order, and returns out. */
    static RealMatrix fill(final RealMatrix out, final double[][] w) {
        for (int r = 0; r < w.length; r++) {
            for (int c = 0; c < w[r].length; c++) {
                out.setEntry(r, c, w[r][c]);
            }
        }
        return out;
    }

    /** Row `row` of m becomes a (a as long as m has columns). */
    static void putRow(final RealMatrix m, final int row, final double[] a) {
        for (int c = 0; c < a.length; c++) {
            m.setEntry(row, c, a[c]);
        }
    }

    /** Column `column` of m becomes a (a as long as m has rows). */
    static void putColumn(final RealMatrix m, final int column, final double[] a) {
        for (int r = 0; r < a.length; r++) {
            m.setEntry(r, column, a[r]);
        }
    }
}
