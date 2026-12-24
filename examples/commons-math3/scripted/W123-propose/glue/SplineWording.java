package org.apache.commons.math3.analysis.interpolation;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of the split of LinearInterpolator and PolynomialSplineFunction (wave W123): the
 * message pattern of the too-few-points exception, worded as the original's (an exception's
 * message is unobservable to the roots, but people read it).
 */
final class SplineWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final SplineWording NUMBER_OF_POINTS = new SplineWording("number of points ({0})");

    private final String pattern;

    private SplineWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
