package org.apache.commons.math3.stat.descriptive.moment;

import org.apache.commons.math3.exception.NotPositiveException;
import org.apache.commons.math3.exception.NullArgumentException;
import org.apache.commons.math3.exception.NumberIsTooLargeException;

/**
 * Glue of N31: the argument rules of the evaluate methods of SemiVariance, in the original's
 * order, written once. The arithmetic is in the child, Semis.
 */
final class SemiArgs {
    private SemiArgs() {
    }

    /**
     * A non-null array (NullArgumentException), a begin and a length that are not negative
     * (NotPositiveException) and a range inside the array (NumberIsTooLargeException, the end
     * computed without overflowing an int). Returns whether the range holds a value.
     */
    static boolean range(final double[] values, final int begin, final int length) {
        if (values == null) {
            throw new NullArgumentException(SemiWording.INPUT_ARRAY);
        }
        if (begin < 0) {
            throw new NotPositiveException(SemiWording.START_POSITION, Integer.valueOf(begin));
        }
        if (length < 0) {
            throw new NotPositiveException(SemiWording.LENGTH, Integer.valueOf(length));
        }
        if ((long) begin + length > values.length) {
            final long end = (long) begin + length;
            // the end as the original reports it (an Integer); a Long only where an int would overflow
            final Number wrong = end <= Integer.MAX_VALUE ? (Number) Integer.valueOf((int) end) : (Number) Long.valueOf(end);
            throw new NumberIsTooLargeException(SemiWording.SUBARRAY_ENDS_AFTER_ARRAY_END,
                wrong, Integer.valueOf(values.length), true);
        }
        return length > 0;
    }

    /** A non-null array and direction (NullArgumentException; the original had no wording for
     *  a null direction, so it gets the exception's default one). */
    static void present(final double[] values, final Object direction) {
        if (values == null) {
            throw new NullArgumentException(SemiWording.INPUT_ARRAY);
        }
        if (direction == null) {
            throw new NullArgumentException();
        }
    }
}
