package org.apache.commons.math3.stat;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N23: the message patterns of Frequency's exceptions, worded as the original's
 * (an exception's message is unobservable to the roots, but people read it).
 */
final class FrequencyWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final FrequencyWording NOT_COMPARABLE =
        new FrequencyWording("instance of class {0} not comparable to existing values");
    static final FrequencyWording NULL_NOT_ALLOWED = new FrequencyWording("null is not allowed");

    private final String pattern;

    private FrequencyWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
