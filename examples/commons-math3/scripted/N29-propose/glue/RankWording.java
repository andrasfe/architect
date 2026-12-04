package org.apache.commons.math3.stat.descriptive.rank;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N29: the message patterns of the argument exceptions of Max and Min, worded as the
 * original's (an exception's message is unobservable to the roots, but people read it).
 */
final class RankWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final RankWording INPUT_ARRAY = new RankWording("input array");
    static final RankWording START_POSITION = new RankWording("start position ({0})");
    static final RankWording LENGTH = new RankWording("length ({0})");
    static final RankWording SUBARRAY_ENDS_AFTER_ARRAY_END = new RankWording("subarray ends after array end");

    private final String pattern;

    private RankWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
