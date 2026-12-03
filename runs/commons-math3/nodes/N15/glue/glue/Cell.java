package org.apache.commons.math3.linear;

import org.apache.commons.math3.exception.OutOfRangeException;

/** Glue of N15: the one index rule of Array2DRowRealMatrix's entry methods (row first, then column). */
final class Cell {
    private Cell() {
    }

    static void check(Array2DRowRealMatrix m, int row, int column) {
        final int rows = m.getRowDimension();
        if (row < 0 || row >= rows) {
            throw new OutOfRangeException(row, 0, rows - 1);
        }
        final int cols = m.getColumnDimension();
        if (column < 0 || column >= cols) {
            throw new OutOfRangeException(column, 0, cols - 1);
        }
    }
}
