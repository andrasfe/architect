package org.apache.commons.math3.util;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N59: the message patterns of MathArrays.verifyValues' exceptions, worded as the
 * original's (an exception's message is unobservable to the roots, but people read it).
 */
final class VerifyWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final VerifyWording INPUT_ARRAY = new VerifyWording("input array");
    static final VerifyWording START_POSITION = new VerifyWording("start position ({0})");
    static final VerifyWording LENGTH = new VerifyWording("length ({0})");
    static final VerifyWording SUBARRAY_ENDS_AFTER_ARRAY_END = new VerifyWording("subarray ends after array end");
    static final VerifyWording NAN_ELEMENT_AT_INDEX = new VerifyWording("element {0} is NaN");
    static final VerifyWording INFINITE_ARRAY_ELEMENT = new VerifyWording("Array contains an infinite element, {0} at index {1}");
    static final VerifyWording NEGATIVE_ELEMENT_AT_INDEX = new VerifyWording("element {0} is negative: {1}");
    static final VerifyWording WEIGHT_AT_LEAST_ONE_NON_ZERO =
        new VerifyWording("weigth array must contain at least one non-zero value");

    private final String pattern;

    private VerifyWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
