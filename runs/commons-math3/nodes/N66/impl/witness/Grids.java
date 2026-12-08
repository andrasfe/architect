package org.apache.commons.math3.linear;

/**
 * N66: the arithmetic behind AbstractRealMatrix's generic operations, on rectangular double[][]
 * row arrays, in Java's double arithmetic. No state; the only object it touches is the matrix
 * fill() is given to write into.
 */
final class Grids {
    private Grids() {
    }

    /** |d| with the sign bit cleared, as FastMath.abs. */
    private static double abs(double d) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(d) & 0x7FFFFFFFFFFFFFFFL);
    }

    /** FastMath.max: NaN if either is NaN, +0.0 over -0.0. */
    private static double max(double a, double b) {
        if (a > b) {
            return a;
        }
        if (a < b) {
            return b;
        }
        if (a != b) {
            return Double.NaN;
        }
        return Double.doubleToRawLongBits(a) == 0x8000000000000000L ? b : a;
    }

    /** A new array holding x[r][c] + d. */
    static double[][] shifted(final double[][] x, final double d) {
        final double[][] w = new double[x.length][];
        for (int r = 0; r < x.length; r++) {
            w[r] = new double[x[r].length];
            for (int c = 0; c < x[r].length; c++) {
                w[r][c] = x[r][c] + d;
            }
        }
        return w;
    }

    /** A new array holding x[r][c] * d. */
    static double[][] scaled(final double[][] x, final double d) {
        final double[][] w = new double[x.length][];
        for (int r = 0; r < x.length; r++) {
            w[r] = new double[x[r].length];
            for (int c = 0; c < x[r].length; c++) {
                w[r][c] = x[r][c] * d;
            }
        }
        return w;
    }

    /** A new array holding x[c][r] (x has at least one row). */
    static double[][] transposed(final double[][] x) {
        final int rows = x.length;
        final int cols = x[0].length;
        final double[][] w = new double[cols][rows];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                w[c][r] = x[r][c];
            }
        }
        return w;
    }

    /** The largest sum of |x| down a column (rows in order, from 0), starting from 0. */
    static double maxColumnSum(final double[][] x) {
        double m = 0;
        final int cols = x.length == 0 ? 0 : x[0].length;
        for (int c = 0; c < cols; c++) {
            double s = 0;
            for (int r = 0; r < x.length; r++) {
                s += abs(x[r][c]);
            }
            m = max(m, s);
        }
        return m;
    }

    /** The square root of the sum of squares in row order, from 0. */
    static double frobenius(final double[][] x) {
        double s = 0;
        for (final double[] row : x) {
            for (final double e : row) {
                s += e * e;
            }
        }
        return Math.sqrt(s);
    }

    /** The sum of x[i][i] for i in order, from 0 (x square). */
    static double trace(final double[][] x) {
        double t = 0;
        for (int i = 0; i < x.length; i++) {
            t += x[i][i];
        }
        return t;
    }

    /** A new array holding column c of x (0 <= c < the row length). */
    static double[] column(final double[][] x, final int c) {
        final double[] v = new double[x.length];
        for (int r = 0; r < x.length; r++) {
            v[r] = x[r][c];
        }
        return v;
    }

    /** Writes w into out entry by entry (out has w's shape) and returns out. */
    static RealMatrix fill(final RealMatrix out, final double[][] w) {
        for (int r = 0; r < w.length; r++) {
            for (int c = 0; c < w[r].length; c++) {
                out.setEntry(r, c, w[r][c]);
            }
        }
        return out;
    }
}
