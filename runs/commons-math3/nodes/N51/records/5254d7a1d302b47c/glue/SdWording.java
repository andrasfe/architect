package org.apache.commons.math3.stat.descriptive.moment;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N51: the message patterns of the argument exceptions of StandardDeviation.evaluate, worded
 * as the original's (an exception's message is unobservable to the roots, but people read it).
 */
final class SdWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final SdWording INPUT_ARRAY = new SdWording("input array");
    static final SdWording START_POSITION = new SdWording("start position ({0})");
    static final SdWording LENGTH = new SdWording("length ({0})");
    static final SdWording SUBARRAY_ENDS_AFTER_ARRAY_END = new SdWording("subarray ends after array end");

    private final String pattern;

    private SdWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
