package org.apache.commons.math3.stat.descriptive.summary;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N27: the message patterns of the argument exceptions of Sum, SumOfSquares and
 * Product, worded as the original's (an exception's message is unobservable to the roots, but people read it).
 */
final class SumWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final SumWording INPUT_ARRAY = new SumWording("input array");
    static final SumWording START_POSITION = new SumWording("start position ({0})");
    static final SumWording LENGTH = new SumWording("length ({0})");
    static final SumWording SUBARRAY_ENDS_AFTER_ARRAY_END = new SumWording("subarray ends after array end");
    static final SumWording NAN_ELEMENT_AT_INDEX = new SumWording("element {0} is NaN");
    static final SumWording INFINITE_ARRAY_ELEMENT = new SumWording("Array contains an infinite element, {0} at index {1}");
    static final SumWording NEGATIVE_ELEMENT_AT_INDEX = new SumWording("element {0} is negative: {1}");
    static final SumWording WEIGHT_AT_LEAST_ONE_NON_ZERO =
        new SumWording("weigth array must contain at least one non-zero value");

    private final String pattern;

    private SumWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
