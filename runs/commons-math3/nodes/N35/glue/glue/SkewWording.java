package org.apache.commons.math3.stat.descriptive.moment;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N35: the message patterns of the argument exceptions of Skewness.evaluate, worded
 * as the original's (an exception's message is unobservable to the roots, but people read it).
 */
final class SkewWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final SkewWording INPUT_ARRAY = new SkewWording("input array");
    static final SkewWording START_POSITION = new SkewWording("start position ({0})");
    static final SkewWording LENGTH = new SkewWording("length ({0})");
    static final SkewWording SUBARRAY_ENDS_AFTER_ARRAY_END = new SkewWording("subarray ends after array end");

    private final String pattern;

    private SkewWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
