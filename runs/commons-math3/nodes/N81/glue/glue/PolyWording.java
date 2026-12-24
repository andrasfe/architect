package org.apache.commons.math3.analysis.polynomials;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of PolynomialFunction's split (wave W120): the message pattern of the empty-array
 * exception, worded as the original's (an exception's message is unobservable to the roots,
 * but people read it).
 */
final class PolyWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final PolyWording EMPTY = new PolyWording("empty polynomials coefficients array");

    private final String pattern;

    private PolyWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
