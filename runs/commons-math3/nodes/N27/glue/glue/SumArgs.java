package org.apache.commons.math3.stat.descriptive.summary;

import org.apache.commons.math3.exception.DimensionMismatchException;
import org.apache.commons.math3.exception.MathIllegalArgumentException;
import org.apache.commons.math3.exception.NotPositiveException;
import org.apache.commons.math3.exception.NullArgumentException;
import org.apache.commons.math3.exception.NumberIsTooLargeException;

/**
 * Glue of N27: the argument rules of the evaluate methods of Sum, SumOfSquares and Product,
 * in the original's order, written once. The folds are in the child, Totals.
 */
final class SumArgs {
    private SumArgs() {
    }

    /**
     * A non-null array (NullArgumentException), a begin and a length that are not negative
     * (NotPositiveException) and a range inside the array (NumberIsTooLargeException, the end
     * computed without overflowing an int). Returns whether the range holds a value.
     */
    static boolean range(final double[] values, final int begin, final int length) {
        if (values == null) {
            throw new NullArgumentException(SumWording.INPUT_ARRAY);
        }
        if (begin < 0) {
            throw new NotPositiveException(SumWording.START_POSITION, Integer.valueOf(begin));
        }
        if (length < 0) {
            throw new NotPositiveException(SumWording.LENGTH, Integer.valueOf(length));
        }
        if ((long) begin + length > values.length) {
            final long end = (long) begin + length;
            // the end as the original reports it (an Integer); a Long only where an int would overflow
            final Number wrong = end <= Integer.MAX_VALUE ? (Number) Integer.valueOf((int) end) : (Number) Long.valueOf(end);
            throw new NumberIsTooLargeException(SumWording.SUBARRAY_ENDS_AFTER_ARRAY_END,
                wrong, Integer.valueOf(values.length), true);
        }
        return length > 0;
    }

    /**
     * Both arrays non-null (NullArgumentException) and of one length
     * (DimensionMismatchException), the range as in `range`, and, when the range holds a
     * value, the weights in it usable: none NaN, infinite or negative, and one positive
     * (MathIllegalArgumentException). Returns whether the range holds a value.
     */
    static boolean weighted(final double[] values, final double[] weights, final int begin, final int length) {
        if (weights == null || values == null) {
            throw new NullArgumentException(SumWording.INPUT_ARRAY);
        }
        if (weights.length != values.length) {
            throw new DimensionMismatchException(weights.length, values.length);
        }
        if (!range(values, begin, length)) {
            return false;
        }
        final int i = Totals.weightFault(weights, begin, length);
        if (i == -2) {      // no positive weight, as N28's contract answers it
            throw new MathIllegalArgumentException(SumWording.WEIGHT_AT_LEAST_ONE_NON_ZERO);
        }
        if (i >= 0) {
            final double w = weights[i];
            if (Double.isNaN(w)) {
                throw new MathIllegalArgumentException(SumWording.NAN_ELEMENT_AT_INDEX, Integer.valueOf(i));
            }
            if (Double.isInfinite(w)) {
                throw new MathIllegalArgumentException(SumWording.INFINITE_ARRAY_ELEMENT, Double.valueOf(w), Integer.valueOf(i));
            }
            throw new MathIllegalArgumentException(SumWording.NEGATIVE_ELEMENT_AT_INDEX, Integer.valueOf(i), Double.valueOf(w));
        }
        return true;
    }
}
