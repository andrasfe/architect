package org.apache.commons.math3.stat.descriptive.moment;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N31: the message patterns of the argument exceptions of SemiVariance, worded as
 * the original's (an exception's message is unobservable to the roots, but people read it).
 */
final class SemiWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final SemiWording INPUT_ARRAY = new SemiWording("input array");
    static final SemiWording START_POSITION = new SemiWording("start position ({0})");
    static final SemiWording LENGTH = new SemiWording("length ({0})");
    static final SemiWording SUBARRAY_ENDS_AFTER_ARRAY_END = new SemiWording("subarray ends after array end");

    private final String pattern;

    private SemiWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
