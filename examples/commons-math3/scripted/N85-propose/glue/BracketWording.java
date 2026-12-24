package org.apache.commons.math3.analysis.solvers;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of UnivariateSolverUtils' split (wave W122): the message patterns of the interval and
 * null-function exceptions, worded as the original's (an exception's message is unobservable
 * to the roots, but people read it).
 */
final class BracketWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final BracketWording NOT_INTERVAL = new BracketWording("endpoints do not specify an interval: [{0}, {1}]");

    static final BracketWording FUNCTION = new BracketWording("function");

    private final String pattern;

    private BracketWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
