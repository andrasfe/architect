package org.apache.commons.math3.stat.correlation;

import org.apache.commons.math3.exception.MathIllegalArgumentException;

/**
 * Glue of N33: the argument rules of Covariance.covariance on two arrays, in the original's
 * order: arrays of two lengths, then fewer than two values (MathIllegalArgumentException, with
 * the original's arguments). A null array throws NullPointerException, as in the original.
 */
final class CovArgs {
    private CovArgs() {
    }

    static void check(final double[] x, final double[] y) {
        final int length = x.length;
        if (length != y.length) {
            throw new MathIllegalArgumentException(CovWording.DIMENSIONS_MISMATCH_SIMPLE,
                Integer.valueOf(length), Integer.valueOf(y.length));
        }
        if (length < 2) {
            throw new MathIllegalArgumentException(CovWording.INSUFFICIENT_OBSERVED_POINTS_IN_SAMPLE,
                Integer.valueOf(length), Integer.valueOf(2));
        }
    }
}
