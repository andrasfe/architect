package org.apache.commons.math3.linear;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N71: the message pattern of power's exponent check, in the original's English
 * wording (an exception's message is unobservable to the roots, but people read it). The
 * locale is ignored: getLocalizedMessage gives this English text under every default locale,
 * where the original translated it (French, for example).
 */
final class PowWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final PowWording NOT_POSITIVE_EXPONENT = new PowWording("invalid exponent {0} (must be positive)");

    private final String pattern;

    private PowWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
