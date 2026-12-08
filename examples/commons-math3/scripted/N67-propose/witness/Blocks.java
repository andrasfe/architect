package org.apache.commons.math3.linear;

/**
 * N68: blocks of a rectangular double[][] by index ranges or by selected rows and columns,
 * copying a block into a destination, and writing one into a matrix. No state; the only
 * objects it writes are the destination arrays and the matrix it is given.
 */
final class Blocks {
    private Blocks() {
    }

    /** A new array holding rows r0..r1 and columns c0..c1 of x (inclusive, all inside). */
    static double[][] range(final double[][] x, final int r0, final int r1, final int c0, final int c1) {
        final double[][] b = new double[r1 - r0 + 1][c1 - c0 + 1];
        for (int r = r0; r <= r1; r++) {
            System.arraycopy(x[r], c0, b[r - r0], 0, c1 - c0 + 1);
        }
        return b;
    }

    /** A new array whose entry (i, j) is x[rows[i]][cols[j]] (all inside, both nonempty). */
    static double[][] pick(final double[][] x, final int[] rows, final int[] cols) {
        final double[][] b = new double[rows.length][cols.length];
        for (int i = 0; i < rows.length; i++) {
            final double[] src = x[rows[i]];
            for (int j = 0; j < cols.length; j++) {
                b[i][j] = src[cols[j]];
            }
        }
        return b;
    }

    /** Writes b into the upper-left part of dest, row by row (dest has enough long rows). */
    static void copyInto(final double[][] b, final double[][] dest) {
        for (int i = 0; i < b.length; i++) {
            System.arraycopy(b[i], 0, dest[i], 0, b[i].length);
        }
    }

    /** Writes b into out entry by entry (out has b's shape) and returns out. */
    static RealMatrix fill(final RealMatrix out, final double[][] b) {
        for (int r = 0; r < b.length; r++) {
            for (int c = 0; c < b[r].length; c++) {
                out.setEntry(r, c, b[r][c]);
            }
        }
        return out;
    }
}
