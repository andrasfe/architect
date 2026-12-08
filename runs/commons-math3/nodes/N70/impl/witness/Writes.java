package org.apache.commons.math3.linear;

/**
 * Leaf of N70 (wave W34): writes a row or a column of doubles into a matrix through its
 * setEntry, in index order. No state.
 */
final class Writes {
    private Writes() {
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
