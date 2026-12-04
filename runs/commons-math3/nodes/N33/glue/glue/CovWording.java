package org.apache.commons.math3.stat.correlation;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N33: the message patterns of Covariance's argument exceptions, worded as the
 * original's (an exception's message is unobservable to the roots, but people read it).
 */
final class CovWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final CovWording DIMENSIONS_MISMATCH_SIMPLE = new CovWording("{0} != {1}");
    static final CovWording INSUFFICIENT_OBSERVED_POINTS_IN_SAMPLE =
        new CovWording("sample contains {0} observed points, at least {1} are required");

    private final String pattern;

    private CovWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
