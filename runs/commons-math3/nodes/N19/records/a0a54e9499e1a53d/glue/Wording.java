package org.apache.commons.math3.util;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N19: the message patterns of MathUtils' exceptions, worded as the original's
 * (an exception's message is unobservable to the roots, but people read it).
 */
final class Wording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final Wording OVERFLOW = new Wording("overflow");
    static final Wording ARRAY_ELEMENT = new Wording("value {0} at index {1}");

    private final String pattern;

    private Wording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
