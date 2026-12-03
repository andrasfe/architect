package org.apache.commons.math3.stat.descriptive.moment;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N25: the message patterns of the argument exceptions of Mean and Variance, worded
 * as the original's (an exception's message is unobservable to the roots, but people read it).
 */
final class MomentWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final MomentWording INPUT_ARRAY = new MomentWording("input array");
    static final MomentWording START_POSITION = new MomentWording("start position ({0})");
    static final MomentWording LENGTH = new MomentWording("length ({0})");
    static final MomentWording SUBARRAY_ENDS_AFTER_ARRAY_END = new MomentWording("subarray ends after array end");
    static final MomentWording NAN_ELEMENT_AT_INDEX = new MomentWording("element {0} is NaN");
    static final MomentWording INFINITE_ARRAY_ELEMENT = new MomentWording("Array contains an infinite element, {0} at index {1}");
    static final MomentWording NEGATIVE_ELEMENT_AT_INDEX = new MomentWording("element {0} is negative: {1}");
    static final MomentWording WEIGHT_AT_LEAST_ONE_NON_ZERO =
        new MomentWording("weigth array must contain at least one non-zero value");

    private final String pattern;

    private MomentWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
