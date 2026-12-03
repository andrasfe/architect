package org.apache.commons.math3.linear;

/**
 * N16: dense matrix arithmetic on row arrays, each result in fresh arrays, with the shape
 * given explicitly (x has `rows` rows of `cols` entries; a matrix with no rows may be null). Sums
 * run left to right from 0, so the products are the same bit for bit whatever order the
 * entries are visited in. Arguments are only read.
 */
final class DenseMatrix {
    private DenseMatrix() {
    }

    static double[][] sum(double[][] x, double[][] y, int rows, int cols) {
        final double[][] out = new double[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                out[r][c] = x[r][c] + y[r][c];
            }
        }
        return out;
    }

    static double[][] difference(double[][] x, double[][] y, int rows, int cols) {
        final double[][] out = new double[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                out[r][c] = x[r][c] - y[r][c];
            }
        }
        return out;
    }

    /** x (rows x inner) times y (inner x cols). */
    static double[][] product(double[][] x, double[][] y, int rows, int inner, int cols) {
        final double[][] out = new double[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double s = 0;
                for (int i = 0; i < inner; i++) {
                    s += x[r][i] * y[i][c];
                }
                out[r][c] = s;
            }
        }
        return out;
    }

    /** x times the column v (cols entries). */
    static double[] operate(double[][] x, double[] v, int rows, int cols) {
        final double[] out = new double[rows];
        for (int r = 0; r < rows; r++) {
            double s = 0;
            for (int i = 0; i < cols; i++) {
                s += x[r][i] * v[i];
            }
            out[r] = s;
        }
        return out;
    }

    /** The row v (rows entries) times x. */
    static double[] preMultiply(double[][] x, double[] v, int rows, int cols) {
        final double[] out = new double[cols];
        for (int c = 0; c < cols; c++) {
            double s = 0;
            for (int i = 0; i < rows; i++) {
                s += x[i][c] * v[i];
            }
            out[c] = s;
        }
        return out;
    }

    static double[][] copy(double[][] x, int rows, int cols) {
        final double[][] out = new double[rows][cols];
        for (int r = 0; r < rows; r++) {
            System.arraycopy(x[r], 0, out[r], 0, cols);
        }
        return out;
    }
}
