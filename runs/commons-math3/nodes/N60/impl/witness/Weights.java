package org.apache.commons.math3.util;

/**
 * N60: the first problem with the weights of a slice the glue has already checked (weights
 * not null, the slice inside the array), with no state: the index of the first weight that is
 * NaN, infinite or negative, or begin + length when the slice holds no positive weight, or -1
 * when every weight is admissible and one is positive. The array is not written.
 */
final class Weights {
    private Weights() {
    }

    static int firstProblem(final double[] weights, final int begin, final int length) {
        boolean positive = false;
        for (int i = begin; i < begin + length; i++) {
            final double w = weights[i];
            if (Double.isNaN(w) || Double.isInfinite(w) || w < 0) {
                return i;
            }
            if (w > 0) {
                positive = true;
            }
        }
        return positive ? -1 : begin + length;
    }
}
