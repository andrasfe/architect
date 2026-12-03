package org.apache.commons.math3.linear;

import org.apache.commons.math3.exception.DimensionMismatchException;

/**
 * Glue of N13: ArrayRealVector's one rule for an operand. Any RealVector is read as its
 * elements (an ArrayRealVector's own array, any other through DenseOps.elements), after the
 * dimension check every binary operation of the original repeated in two branches; the
 * dimension comes first, so a mismatched operand is never read.
 */
final class Operand {
    private Operand() {
    }

    static double[] of(RealVector v, int n) {
        final int dim = v.getDimension();
        if (dim != n) {
            throw new DimensionMismatchException(n, dim);
        }
        return (v instanceof ArrayRealVector) ? ((ArrayRealVector) v).getDataRef() : DenseOps.elements(v);
    }
}
