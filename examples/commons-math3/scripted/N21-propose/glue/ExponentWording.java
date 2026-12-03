package org.apache.commons.math3.util;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N21: the message patterns of ArithmeticUtils' power exceptions, close to the
 * original's wording (an exception's message is unobservable to the roots, but people read it).
 */
final class ExponentWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final ExponentWording EXPONENT = new ExponentWording("exponent ({0})");
    static final ExponentWording POWER_OVERFLOW = new ExponentWording("overflow: base ({0}): exponent ({1})");

    private final String pattern;

    private ExponentWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
