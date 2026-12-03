package org.apache.commons.math3.stat;

import org.apache.commons.math3.exception.DimensionMismatchException;
import org.apache.commons.math3.exception.NotPositiveException;
import org.apache.commons.math3.exception.NullArgumentException;
import org.apache.commons.math3.exception.NumberIsTooLargeException;

/**
 * Glue of N11: StatUtils' argument policy in one place (the order of MathArrays.verifyValues:
 * null array, negative begin, negative length, a range past the end, here computed in long
 * so that it cannot wrap around), and the policy for short ranges (NaN for none, 0 for a
 * single value) around Moments' kernels.
 */
final class Slice {
    private Slice() {
    }

    /** The length of a whole array, or NullArgumentException. */
    static int whole(double[] values) {
        if (values == null) {
            throw new NullArgumentException();
        }
        return values.length;
    }

    static void range(double[] values, int begin, int length) {
        whole(values);
        if (begin < 0) {
            throw new NotPositiveException(begin);
        }
        if (length < 0) {
            throw new NotPositiveException(length);
        }
        if ((long) begin + length > values.length) {
            throw new NumberIsTooLargeException((long) begin + length, values.length, true);
        }
    }

    /** Two arrays of the same length, or the exception for the first one that fails. */
    static int pair(double[] x, double[] y) {
        whole(x);
        whole(y);
        if (x.length != y.length) {
            throw new DimensionMismatchException(x.length, y.length);
        }
        return x.length;
    }

    static double mean(double[] values, int begin, int length) {
        return length == 0 ? Double.NaN : Moments.mean(values, begin, length);
    }

    static double variance(double[] values, int begin, int length, boolean corrected) {
        return length < 2 ? few(length) : Moments.variance(values, Moments.mean(values, begin, length), begin, length, corrected);
    }

    static double variance(double[] values, double mean, int begin, int length, boolean corrected) {
        return length < 2 ? few(length) : Moments.variance(values, mean, begin, length, corrected);
    }

    private static double few(int length) {
        return length == 0 ? Double.NaN : 0.0;
    }

    static double max(double[] values, int begin, int length) {
        return length == 0 ? Double.NaN : Moments.max(values, begin, length);
    }

    static double min(double[] values, int begin, int length) {
        return length == 0 ? Double.NaN : Moments.min(values, begin, length);
    }
}
