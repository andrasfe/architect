package org.apache.commons.math3.util;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N37: the message patterns of the exceptions of MathArrays' argument checks, worded
 * as the original's (an exception's message is unobservable to the roots, but people read it).
 */
final class CheckWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final CheckWording INPUT_ARRAY = new CheckWording("input array");
    static final CheckWording DIFFERENT_ROWS_LENGTHS =
        new CheckWording("some rows have length {0} while others have length {1}");

    private final String pattern;

    private CheckWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
