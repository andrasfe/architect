package org.apache.commons.math3.stat.descriptive.moment;

import org.apache.commons.math3.exception.DimensionMismatchException;
import org.apache.commons.math3.exception.MathIllegalArgumentException;
import org.apache.commons.math3.exception.NotPositiveException;
import org.apache.commons.math3.exception.NullArgumentException;
import org.apache.commons.math3.exception.NumberIsTooLargeException;

/**
 * Glue of N25: the argument rules of the evaluate methods of Mean and Variance, in the
 * original's order, written once. The arithmetic is in the child, Spread.
 */
final class MomentArgs {
    private MomentArgs() {
    }

    /**
     * A non-null array (NullArgumentException), a begin and a length that are not negative
     * (NotPositiveException) and a range inside the array (NumberIsTooLargeException, the end
     * computed without overflowing an int). Returns whether the range holds a value.
     */
    static boolean range(final double[] values, final int begin, final int length) {
        if (values == null) {
            throw new NullArgumentException(MomentWording.INPUT_ARRAY);
        }
        if (begin < 0) {
            throw new NotPositiveException(MomentWording.START_POSITION, Integer.valueOf(begin));
        }
        if (length < 0) {
            throw new NotPositiveException(MomentWording.LENGTH, Integer.valueOf(length));
        }
        if ((long) begin + length > values.length) {
            final long end = (long) begin + length;
            // the end as the original reports it (an Integer); a Long only where an int would overflow
            final Number wrong = end <= Integer.MAX_VALUE ? (Number) Integer.valueOf((int) end) : (Number) Long.valueOf(end);
            throw new NumberIsTooLargeException(MomentWording.SUBARRAY_ENDS_AFTER_ARRAY_END,
                wrong, Integer.valueOf(values.length), true);
        }
        return length > 0;
    }

    /**
     * Both arrays non-null (NullArgumentException) and of one length
     * (DimensionMismatchException), the range as in `range`, and the weights in it usable:
     * none NaN, infinite or negative, and one positive (MathIllegalArgumentException).
     */
    static void weighted(final double[] values, final double[] weights, final int begin, final int length) {
        if (weights == null || values == null) {
            throw new NullArgumentException(MomentWording.INPUT_ARRAY);
        }
        if (weights.length != values.length) {
            throw new DimensionMismatchException(weights.length, values.length);
        }
        range(values, begin, length);
        final int i = Spread.weightFault(weights, begin, length);
        if (i == Spread.NO_POSITIVE_WEIGHT) {
            throw new MathIllegalArgumentException(MomentWording.WEIGHT_AT_LEAST_ONE_NON_ZERO);
        }
        if (i >= 0) {
            final double w = weights[i];
            if (Double.isNaN(w)) {
                throw new MathIllegalArgumentException(MomentWording.NAN_ELEMENT_AT_INDEX, Integer.valueOf(i));
            }
            if (Double.isInfinite(w)) {
                throw new MathIllegalArgumentException(MomentWording.INFINITE_ARRAY_ELEMENT, Double.valueOf(w), Integer.valueOf(i));
            }
            throw new MathIllegalArgumentException(MomentWording.NEGATIVE_ELEMENT_AT_INDEX, Integer.valueOf(i), Double.valueOf(w));
        }
    }
}
