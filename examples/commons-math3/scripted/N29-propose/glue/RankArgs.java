package org.apache.commons.math3.stat.descriptive.rank;

import org.apache.commons.math3.exception.NotPositiveException;
import org.apache.commons.math3.exception.NullArgumentException;
import org.apache.commons.math3.exception.NumberIsTooLargeException;

/**
 * Glue of N29: the argument rules of the evaluate methods of Max and Min, in the original's
 * order, written once. The folds are in the child, Extremes.
 */
final class RankArgs {
    private RankArgs() {
    }

    /**
     * A non-null array (NullArgumentException), a begin and a length that are not negative
     * (NotPositiveException) and a range inside the array (NumberIsTooLargeException, the end
     * computed without overflowing an int). Returns whether the range holds a value.
     */
    static boolean range(final double[] values, final int begin, final int length) {
        if (values == null) {
            throw new NullArgumentException(RankWording.INPUT_ARRAY);
        }
        if (begin < 0) {
            throw new NotPositiveException(RankWording.START_POSITION, Integer.valueOf(begin));
        }
        if (length < 0) {
            throw new NotPositiveException(RankWording.LENGTH, Integer.valueOf(length));
        }
        if ((long) begin + length > values.length) {
            final long end = (long) begin + length;
            // the end as the original reports it (an Integer); a Long only where an int would overflow
            final Number wrong = end <= Integer.MAX_VALUE ? (Number) Integer.valueOf((int) end) : (Number) Long.valueOf(end);
            throw new NumberIsTooLargeException(RankWording.SUBARRAY_ENDS_AFTER_ARRAY_END,
                wrong, Integer.valueOf(values.length), true);
        }
        return length > 0;
    }
}
