package org.apache.commons.math3.geometry.euclidean.threed;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N41: the message pattern of normalize's exception, worded as the original's (an
 * exception's message is unobservable to the roots, but people read it).
 */
final class VecWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final VecWording ZERO_NORM_VECTOR = new VecWording("cannot normalize a zero norm vector");

    private final String pattern;

    private VecWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
