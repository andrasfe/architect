package org.apache.commons.math3.analysis.polynomials;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of PolynomialFunctionNewtonForm's split (wave W121): the message patterns of the
 * empty-array and size exceptions, worded as the original's (an exception's message is
 * unobservable to the roots, but people read it).
 */
final class NewtonWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final NewtonWording EMPTY = new NewtonWording("empty polynomials coefficients array");

    static final NewtonWording SIZES = new NewtonWording("array sizes should have difference 1 ({0} != {1} + 1)");

    private final String pattern;

    private NewtonWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
